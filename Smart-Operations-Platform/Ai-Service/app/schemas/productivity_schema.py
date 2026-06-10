"""
Contrat entre Spring Boot et FastAPI pour prédictions de productivité.

Responsabilités par côté :
  Spring Boot calcule et envoie :
    - experience_level     (encodé en int : JUNIOR=0, MID=1, SENIOR=2, LEAD=3)
    - scenario             (type de situation : "employe_ideal", "employe_moyen", etc.)
    - tasks_completed      (nombre de tâches complétées)
    - tasks_assigned       (nombre total de tâches assignées)
    - completion_rate      (ratio de tâches complétées)
    - tasks_overdue        (nombre de tâches en retard)
    - on_time_delivery_rate (taux de livraison à temps [0.0-1.0])
    - hours_ratio          (heures travaillées / heures attendues)
    - workload_percent     (charge de travail actuelle)
    - leave_days           (nombre de jours de congé)
    - sick_leave_days      (nombre de jours de maladie)
    - days_worked          (nombre de jours travaillés)
    - productivity_trend   (tendance de productivité en %)

  Python calcule :
    - Encodage des variables catégoriques (experience_level, scenario, productivity_trend)
    - Normalisation des features si nécessaire

Flux :
  PredictionRequest (Spring Boot)
    → Python encode experience_level et scenario
    → RandomForest prédit
    → PredictionResponse (Spring Boot)
"""

from typing import Literal
from pydantic import BaseModel, Field, field_validator


class PredictionRequest(BaseModel):
    """
    Payload JSON attendu par POST /api/v1/predict.
    Si un champ est manquant, mal typé ou hors contrainte → rejet 422 automatique.
    """

    employee_id: int = Field(
        ...,
        description="Identifiant unique de l'employé (audit/logs uniquement)"
    )

    period_start: str = Field(
        ...,
        description="Date de début de la période d'évaluation (ISO 8601)"
    )

    period_end: str = Field(
        ...,
        description="Date de fin de la période d'évaluation (ISO 8601)"
    )

    experience_level: Literal["JUNIOR", "MID", "SENIOR", "LEAD"] = Field(
        ...,
        description=(
            "Niveau d'expérience de l'employé "
            "(JUNIOR=0, MID=1, SENIOR=2, LEAD=3 après encodage)"
        )
    )

    scenario: Literal[
        "employe_ideal",
        "employe_moyen",
        "senior_en_difficulté",
        "trop_absent",
        "cas_limite",
        "junior_qui_progresse",
        "surchargé"
    ] = Field(
        ...,
        description="Catégorie/profil de l'employé pour contextualiser la prédiction"
    )

    tasks_completed: int = Field(
        ..., ge=0,
        description="Nombre total de tâches complétées dans la période"
    )

    tasks_assigned: int = Field(
        ..., ge=0,
        description="Nombre total de tâches assignées dans la période"
    )

    completion_rate: float = Field(
        ..., ge=0.0, le=1.0,
        description="Taux de complétude : tasks_completed / tasks_assigned [0.0–1.0]"
    )

    tasks_overdue: int = Field(
        ..., ge=0,
        description="Nombre de tâches non complétées à la date d'évaluation"
    )

    on_time_delivery_rate: float = Field(
        ..., ge=0.0, le=1.0,
        description="Taux de livraison à temps : tâches complétées dans les délais [0.0–1.0]"
    )

    hours_ratio: float = Field(
        ..., ge=0.0,
        description="Ratio d'heures : heures réelles / heures attendues (peut dépasser 1.0)"
    )

    workload_percent: float = Field(
        ..., ge=0.0,
        description="Charge de travail en pourcentage (peut dépasser 1.0 si surchargé)"
    )

    leave_days: int = Field(
        ..., ge=0,
        description="Nombre de jours de congé dans la période"
    )

    sick_leave_days: int = Field(
        ..., ge=0,
        description="Nombre de jours de maladie dans la période"
    )

    days_worked: int = Field(
        ..., ge=0,
        description="Nombre de jours réellement travaillés dans la période"
    )

    productivity_trend: float = Field(
        ...,
        description="Tendance de productivité en pourcentage (positif=amélioration, négatif=régression)"
    )

    # Validation complémentaire
    @field_validator("tasks_completed", "tasks_assigned", mode="before")
    @classmethod
    def tasks_consistency(cls, value: int) -> int:
        """Vérifie que les nombres de tâches sont cohérents."""
        if value < 0:
            raise ValueError("Le nombre de tâches ne peut pas être négatif")
        return value

    @field_validator("leave_days", "sick_leave_days", "days_worked", mode="before")
    @classmethod
    def days_consistency(cls, value: int) -> int:
        """Vérifie que les jours sont cohérents."""
        if value < 0:
            raise ValueError("Le nombre de jours ne peut pas être négatif")
        return value

    model_config = {
        "json_schema_extra": {
            "example": {
                "employee_id":           106382,
                "period_start":          "2025-04-28T00:00:00",
                "period_end":            "2025-05-04T00:00:00",
                "experience_level":      "SENIOR",
                "scenario":              "senior_en_difficulté",
                "tasks_completed":       7,
                "tasks_assigned":        14,
                "completion_rate":       0.56,
                "tasks_overdue":         7,
                "on_time_delivery_rate": 0.66,
                "hours_ratio":           1.35,
                "workload_percent":      1.19,
                "leave_days":            4,
                "sick_leave_days":       3,
                "days_worked":           0,
                "productivity_trend":    -7.89,
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  RÉPONSE — ce que FastAPI retourne à Spring Boot
# ══════════════════════════════════════════════════════════════════════════════

class PredictionResponse(BaseModel):
    """
    Réponse JSON retournée par POST /api/v1/predict.
    Format stable garanti quelle que soit la version du modèle.
    """

    employee_id: int = Field(
        ...,
        description="Identifiant de l'employé (pour audit/logs)"
    )

    period_start: str = Field(
        ...,
        description="Début de la période d'évaluation (ISO 8601)"
    )

    period_end: str = Field(
        ...,
        description="Fin de la période d'évaluation (ISO 8601)"
    )

    productivity_score: float = Field(
        ..., ge=0.0, le=100.0,
        description="Score de productivité prédit [0.0–100.0] (+ = meilleur)"
    )

   

    model_version: str = Field(
        ...,
        description="Version du modèle ayant produit la prédiction"
    )

    timestamp: str = Field(
        ...,
        description="Horodatage UTC de la prédiction (ISO 8601)"
    )

    model_config = {
        "json_schema_extra": {
            "example": {
                "employee_id":       106382,
                "period_start":      "2025-04-28T00:00:00",
                "period_end":        "2025-05-04T00:00:00",
                "productivity_score": 33.09,
                "model_version":    "1.0",
                "timestamp":        "2025-04-23T14:32:00+00:00",
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  ERREUR — retournée en cas de validation ou d'erreur interne
# ══════════════════════════════════════════════════════════════════════════════

class ErrorResponse(BaseModel):
    """Réponse en cas d'erreur (400 / 422 / 500)."""

    detail: str = Field(
        ...,
        description="Message d'erreur lisible"
    )

    error_type: str = Field(
        ...,
        description="Type d'erreur (ValueError, RuntimeError, ValidationError…)"
    )

    timestamp: str = Field(
        ...,
        description="Horodatage UTC de l'erreur (ISO 8601)"
    )
