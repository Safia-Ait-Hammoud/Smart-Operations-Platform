"""
Logique métier centrale pour prédictions de productivité.

Pipeline :
  1. Encoder experience_level  : "SENIOR" → int (0-3)
  2. Encoder scenario          : "employe_ideal" → one-hot features
  3. Assembler le DataFrame dans l'ordre exact du modèle
  4. Appeler RandomForest → retourner score + confiance + recommandations

Features attendues par le modèle :
  - experience_level (encoded: 0-3)
  - scenario (one-hot: 7 binary columns)
  - tasks_completed, tasks_assigned, completion_rate
  - tasks_overdue, on_time_delivery_rate
  - hours_ratio, workload_percent
  - leave_days, sick_leave_days, days_worked
  - productivity_trend (numeric)
"""

import logging
import pandas as pd
from datetime import datetime, timezone
import json
import os

from app.utils.experience_encoder import encode_experience
from app.utils.scenario_encoder import encode_scenario
from app.utils.model_loader import load_model, load_metadata, get_model_version

logger = logging.getLogger(__name__)


class ProductivityService:

    def __init__(self) -> None:
        logger.info("Initialisation du ProductivityService…")
        self._model = load_model("productivity")
        logger.info("ProductivityService prêt.")

    def predict(self, request) -> dict:
        """
        Predict productivity score for an employee.

        Args:
            request: PredictionRequest Pydantic with all validated fields

        Returns:
            {
                "productivity_score": float,    # 0-100
                "confidence":        float,    # 0.0-1.0
                "risk_level":        str,      # LOW, MEDIUM, HIGH
                "recommendations":   list[str],
                "model_version":     str,
                "timestamp":         str,
            }

        Raises:
            ValueError: if encoding fails
            RuntimeError: if prediction fails
        """
        logger.info(
            f"Prédiction → employee_id={request.employee_id}, "
            f"period={request.period_start[:10]}"
        )

        try:
            # ── Étape 1 : Encoder experience_level ────────────────────────────
            experience_level_encoded = encode_experience(request.experience_level)

            # ── Étape 2 : Encoder scenario (one-hot) ───────────────────────────
            scenario_encoded = encode_scenario(request.scenario)

            # ── Étape 3 : Assembler les features dans l'ordre du modèle ────────
            features_for_df = {
                "tasks_completed": float(request.tasks_completed),
                "tasks_assigned": float(request.tasks_assigned),
                "completion_rate": float(request.completion_rate),
                "tasks_overdue": float(request.tasks_overdue),
                "on_time_delivery_rate": float(request.on_time_delivery_rate),
                "hours_ratio": float(request.hours_ratio),
                "workload_percent": float(request.workload_percent),
                "leave_days": float(request.leave_days),
                "sick_leave_days": float(request.sick_leave_days),
                "days_worked": float(request.days_worked),
                "productivity_trend": float(request.productivity_trend),
                "experience_level_0": 1 if experience_level_encoded == 0 else 0,
                "experience_level_1": 1 if experience_level_encoded == 1 else 0,
                "experience_level_2": 1 if experience_level_encoded == 2 else 0,
                "experience_level_3": 1 if experience_level_encoded == 3 else 0,
                "scenario_cas_limite": scenario_encoded.get("scenario_cas_limite", 0),
                "scenario_employe_ideal": scenario_encoded.get("scenario_employe_ideal", 0),
                "scenario_employe_moyen": scenario_encoded.get("scenario_employe_moyen", 0),
                "scenario_junior_qui_progresse": scenario_encoded.get("scenario_junior_qui_progresse", 0),
                "scenario_senior_en_difficulté": scenario_encoded.get("scenario_senior_en_difficulté", 0),
                "scenario_surchargé": scenario_encoded.get("scenario_surchargé", 0),
                "scenario_trop_absent": scenario_encoded.get("scenario_trop_absent", 0),
            }

            logger.debug(f"Features assembled: {features_for_df}")

            # Prepare DataFrame with features in the exact order the model expects
            feature_order = [
                "tasks_completed",
                "tasks_assigned",
                "completion_rate",
                "tasks_overdue",
                "on_time_delivery_rate",
                "hours_ratio",
                "workload_percent",
                "leave_days",
                "sick_leave_days",
                "days_worked",
                "productivity_trend",
                "experience_level_0",
                "experience_level_1",
                "experience_level_2",
                "experience_level_3",
                "scenario_cas_limite",
                "scenario_employe_ideal",
                "scenario_employe_moyen",
                "scenario_junior_qui_progresse",
                "scenario_senior_en_difficulté",
                "scenario_surchargé",
                "scenario_trop_absent",
            ]

            X = pd.DataFrame([features_for_df])[feature_order]
            logger.debug(f"DataFrame shape: {X.shape}, columns: {list(X.columns)}")

            # ── Étape 4 : Prédire ─────────────────────────────────────────────
            prediction = self._model.predict(X)[0]
            productivity_score = float(prediction)
            logger.info(
                f"Résultat : score={productivity_score:.2f}, "
                f"(employee={request.employee_id})"
            )

            return {
                "employee_id": request.employee_id,
                "period_start": request.period_start,
                "period_end": request.period_end,
                "productivity_score": round(productivity_score, 2),
                "model_version": get_model_version(),
                "timestamp": datetime.now(timezone.utc).isoformat(),
            }

        except (ValueError, TypeError) as e:
            logger.error(f"Erreur de validation : {e}")
            raise ValueError(f"Erreur dans la prédiction : {e}") from e
        except Exception as e:
            logger.error(f"Erreur RandomForest : {e}")
            raise RuntimeError(f"Erreur lors de la prédiction : {e}") from e



