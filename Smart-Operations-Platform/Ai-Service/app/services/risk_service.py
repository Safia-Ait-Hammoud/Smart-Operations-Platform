"""
Logique métier centrale — RiskAlert.

Ce que Python fait ici :
  1. Encoder experience_level  : "SENIOR" → 2  (via experience_encoder.py)
  2. Assembler le DataFrame dans l'ordre exact du modèle (FEATURE_ORDER)
  3. Appeler XGBoost → retourner risk_level (0-3) + confidence + probabilities

Ce que Spring Boot a déjà calculé et envoie directement :
  - productivity_score          (issu du modèle ProductivityScore)
  - productivity_trend          (comparaison semaine N vs N-1 : UP/STABLE/DOWN)
  - workload_percent            (current_tasks / max_capacity)
  - hours_ratio                 (actual_hours / estimated_hours)
  - tasks_overdue               (retards de la semaine)
  - consecutive_overdue_weeks   (semaines consécutives avec retard)
  - leave_days_3months          (absences sur 3 mois, LeaveRequest APPROVED)
  - sick_leave_days_3months     (maladie sur 3 mois, LeaveRequest SICK)

Règle métier post-prédiction :
  Si risk_level >= 2 (HIGH ou CRITICAL) → notify_hr = True
  Spring Boot crée alors une RiskAlert + Notification RH automatiquement.
"""

import logging
import pandas as pd
from datetime import datetime, timezone

# in riskalert_service.py — update this line
from app.utils.riskalert_model_loader import load_model, get_model_version
from app.utils.experience_encoder import encode_experience

logger = logging.getLogger(__name__)

# Ordre exact des colonnes attendu par le modèle entraîné
FEATURE_ORDER = [
    "experience_level",
    "productivity_score",
    "productivity_trend",
    "tasks_overdue",
    "hours_ratio",
    "consecutive_overdue_weeks",
    "workload_percent",
    "leave_days_3months",
    "sick_leave_days_3months",
]

LEVEL_NAMES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"]


class RiskAlertService:

    def __init__(self) -> None:
        logger.info("Initialisation du RiskAlertService…")
        self._model = load_model()
        logger.info("RiskAlertService prêt.")

    def predict(self, request) -> dict:
        """
        Pipeline : RiskAlertRequest → prédiction du modèle.

        Args:
            request: RiskAlertRequest Pydantic avec tous les champs validés.

        Returns:
            {
                "risk_level":    int,         # 0=LOW 1=MEDIUM 2=HIGH 3=CRITICAL
                "risk_label":    str,         # libellé lisible
                "notify_hr":     bool,        # True si HIGH ou CRITICAL
                "confidence":    float,       # probabilité de la classe prédite [0.0-1.0]
                "probabilities": dict,        # prob par classe
                "model_version": str,
                "timestamp":     str,         # ISO 8601 UTC
            }
        """
        logger.info(
            f"Prédiction → employee_id={request.employee_id} | "
            f"period={request.period_start} → {request.period_end}"
        )

        # ── Étape 1 : Encoder experience_level ────────────────────────────────
        try:
            experience_level = encode_experience(request.experience_level)
        except ValueError as e:
            raise ValueError(f"experience_level invalide : {e}") from e

        # ── Étape 2 : Assembler les features ──────────────────────────────────
        # Toutes les autres features viennent directement de Spring Boot
        features = {
            "experience_level":        experience_level,
            "productivity_score":      float(request.productivity_score),
            "productivity_trend":      int(request.productivity_trend),
            "tasks_overdue":           int(request.tasks_overdue),
            "hours_ratio":             float(request.hours_ratio),
            "consecutive_overdue_weeks": int(request.consecutive_overdue_weeks),
            "workload_percent":        float(request.workload_percent),
            "leave_days_3months":      int(request.leave_days_3months),
            "sick_leave_days_3months": int(request.sick_leave_days_3months),
        }

        X = pd.DataFrame([features])[FEATURE_ORDER]

        logger.debug(
            f"Features envoyées au modèle : "
            f"exp={experience_level} | prod_score={request.productivity_score} | "
            f"trend={request.productivity_trend} | workload={request.workload_percent} | "
            f"sick_leave={request.sick_leave_days_3months}"
        )

        # ── Étape 3 : Prédire ─────────────────────────────────────────────────
        try:
            risk_level = int(self._model.predict(X)[0])
            probas     = self._model.predict_proba(X)[0]
            confidence = round(float(probas[risk_level]), 4)
        except Exception as e:
            raise RuntimeError(f"Erreur XGBoost : {e}") from e

        risk_label = LEVEL_NAMES[risk_level]
        notify_hr  = risk_level >= 2

        logger.info(
            f"Résultat : risk_level={risk_level} ({risk_label}) | "
            f"confidence={confidence:.2%} | notify_hr={notify_hr} | "
            f"employee_id={request.employee_id}"
        )

        return {
            "risk_level":    risk_level,
            "risk_label":    risk_label,
            "notify_hr":     notify_hr,
            "confidence":    confidence,
            "probabilities": {
                name: round(float(p), 4)
                for name, p in zip(LEVEL_NAMES, probas)
            },
            "model_version": get_model_version(),
            "timestamp":     datetime.now(timezone.utc).isoformat(),
        }