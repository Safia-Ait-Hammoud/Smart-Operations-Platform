"""
Contrat entre Spring Boot et FastAPI — RiskAlert.

Responsabilités par côté :
  Spring Boot calcule et envoie :
    - workload_percent          (current_tasks / max_capacity)
    - hours_ratio               (actual_hours / estimated_hours)
    - tasks_overdue             (nombre de tâches en retard cette semaine)
    - consecutive_overdue_weeks (semaines consécutives avec au moins un retard)
    - leave_days_3months        (jours d'absence totaux sur 3 mois, via LeaveRequest APPROVED)
    - sick_leave_days_3months   (jours de maladie sur 3 mois, via LeaveRequest SICK)

  Python calcule :
    - experience_level   encodé int via experience_encoder.py  (JUNIOR→0, MID→1, SENIOR→2, LEAD→3)
    - productivity_score reçu directement (calculé par le modèle ProductivityScore)
    - productivity_trend comparaison semaine N vs N-1 (UP=1, STABLE=0, DOWN=-1)

Flux :
  RiskAlertRequest (Spring Boot)
    → Python encode experience_level
    → XGBoost prédit risk_level (0-3)
    → RiskAlertResponse (Spring Boot)
    → Si HIGH ou CRITICAL → Spring Boot crée RiskAlert + Notification RH
"""

from typing import Literal
from pydantic import BaseModel, Field, field_validator


# ══════════════════════════════════════════════════════════════════════════════
#  REQUÊTE — ce que Spring Boot envoie à FastAPI
# ══════════════════════════════════════════════════════════════════════════════

class RiskAlertRequest(BaseModel):
    """
    Payload JSON attendu par POST /api/v1/risk-alert/predict.
    Si un champ est manquant, mal typé ou hors contrainte → rejet 422 automatique.
    Déclenché chaque dimanche soir par le pipeline automatique.
    """

    # ── Traçage (audit/logs uniquement — jamais passé au modèle) ──────────────
    employee_id: int = Field(
        ...,
        description="Identifiant de l'employé (audit/logs uniquement)"
    )
    period_start: str = Field(
        ...,
        description="Début de la semaine évaluée (ISO 8601, ex: '2026-04-14')"
    )
    period_end: str = Field(
        ...,
        description="Fin de la semaine évaluée (ISO 8601, ex: '2026-04-20')"
    )

    # ── Features envoyées par Spring Boot ─────────────────────────────────────
    experience_level: Literal["JUNIOR", "MID", "SENIOR", "LEAD"] = Field(
        ...,
        description=(
            "Niveau d'expérience de l'employé. "
            "Encodé en int par Python : JUNIOR=0, MID=1, SENIOR=2, LEAD=3."
        )
    )
    productivity_score: float = Field(
        ..., ge=0.0, le=100.0,
        description=(
            "Score de productivité de la semaine courante [0–100], "
            "calculé par le modèle ProductivityScore et transmis automatiquement."
        )
    )
    productivity_trend: Literal[-1, 0, 1] = Field(
        ...,
        description=(
            "Évolution du score vs semaine précédente : "
            "UP=1, STABLE=0, DOWN=-1. Calculé par Spring Boot."
        )
    )
    tasks_overdue: int = Field(
        ..., ge=0,
        description="Nombre de tâches en retard sur la semaine courante."
    )
    hours_ratio: float = Field(
        ..., ge=0.0,
        description=(
            "actual_hours / estimated_hours. "
            "Ratio > 1.5 = signal de surcharge ou mauvaise planification."
        )
    )
    consecutive_overdue_weeks: int = Field(
        ..., ge=0,
        description=(
            "Nombre de semaines consécutives avec au moins un retard. "
            "Feature temporelle critique — calculé par Spring Boot depuis l'historique."
        )
    )
    workload_percent: float = Field(
        ..., ge=0.0,
        description=(
            "Charge actuelle : tâches IN_PROGRESS / capacité max. "
            "Calculé par Spring Boot. Peut dépasser 1.0 si l'employé est surchargé."
        )
    )
    leave_days_3months: int = Field(
        ..., ge=0,
        description=(
            "Nombre total de jours d'absence sur les 3 derniers mois "
            "(LeaveRequest status=APPROVED, tous types)."
        )
    )
    sick_leave_days_3months: int = Field(
        ..., ge=0,
        description=(
            "Nombre de jours de maladie spécifiquement sur les 3 derniers mois "
            "(LeaveRequest type=SICK). Signal fort de burn-out ou mal-être."
        )
    )

    # ── Validations complémentaires ───────────────────────────────────────────
    @field_validator("hours_ratio")
    @classmethod
    def hours_ratio_reasonable(cls, v: float) -> float:
        if v > 5.0:
            raise ValueError(
                f"hours_ratio={v} semble aberrant (max attendu ~3.0). "
                "Vérifiez le calcul actual_hours / estimated_hours."
            )
        return v

    @field_validator("sick_leave_days_3months")
    @classmethod
    def sick_not_exceed_leave(cls, v: int, info) -> int:
        leave = info.data.get("leave_days_3months")
        if leave is not None and v > leave:
            raise ValueError(
                f"sick_leave_days_3months ({v}) ne peut pas dépasser "
                f"leave_days_3months ({leave})."
            )
        return v

    model_config = {
        "json_schema_extra": {
            "example": {
                "employee_id":               42,
                "period_start":              "2026-04-14",
                "period_end":                "2026-04-20",
                "experience_level":          "MID",
                "productivity_score":        22.0,
                "productivity_trend":        -1,
                "tasks_overdue":             8,
                "hours_ratio":               1.85,
                "consecutive_overdue_weeks": 6,
                "workload_percent":          1.30,
                "leave_days_3months":        10,
                "sick_leave_days_3months":   9,
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  RÉPONSE — ce que FastAPI retourne à Spring Boot
# ══════════════════════════════════════════════════════════════════════════════

class RiskAlertResponse(BaseModel):
    """
    Réponse JSON retournée par POST /api/v1/risk-alert/predict.
    Format stable garanti quelle que soit la version du modèle.
    Si risk_level >= 2 (HIGH ou CRITICAL), Spring Boot crée automatiquement
    une RiskAlert et une Notification RH.
    """

    risk_level: int = Field(
        ..., ge=0, le=3,
        description=(
            "Niveau de risque prédit : LOW=0, MEDIUM=1, HIGH=2, CRITICAL=3. "
            "Si >= 2, Spring Boot déclenche une alerte RH automatique."
        )
    )
    risk_label: str = Field(
        ...,
        description="Libellé du niveau de risque (LOW / MEDIUM / HIGH / CRITICAL)."
    )
    notify_hr: bool = Field(
        ...,
        description=(
            "True si risk_level >= 2. "
            "Indique à Spring Boot de créer RiskAlert + Notification RH."
        )
    )
    confidence: float = Field(
        ..., ge=0.0, le=1.0,
        description="Probabilité associée à la classe prédite [0.0–1.0]."
    )
    probabilities: dict[str, float] = Field(
        ...,
        description=(
            "Probabilités pour chaque classe : "
            "{'LOW': 0.02, 'MEDIUM': 0.05, 'HIGH': 0.11, 'CRITICAL': 0.82}."
        )
    )
    model_version: str = Field(
        ...,
        description="Version du modèle ayant produit la prédiction."
    )
    timestamp: str = Field(
        ...,
        description="Horodatage UTC de la prédiction (ISO 8601)."
    )

    model_config = {
        "json_schema_extra": {
            "example": {
                "risk_level":    3,
                "risk_label":    "CRITICAL",
                "notify_hr":     True,
                "confidence":    0.9999,
                "probabilities": {
                    "LOW": 0.0, "MEDIUM": 0.0, "HIGH": 0.0001, "CRITICAL": 0.9999
                },
                "model_version": "1.0",
                "timestamp":     "2026-04-20T22:00:00+00:00",
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  ERREUR — retournée en cas de validation ou d'erreur interne
# ══════════════════════════════════════════════════════════════════════════════

class ErrorResponse(BaseModel):
    """Réponse en cas d'erreur (400 / 422 / 500)."""

    detail:     str = Field(..., description="Message d'erreur lisible")
    error_type: str = Field(..., description="Type d'erreur (ValueError, RuntimeError…)")
    timestamp:  str = Field(..., description="Horodatage UTC (ISO 8601)")