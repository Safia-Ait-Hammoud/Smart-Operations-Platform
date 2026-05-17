"""
Logique métier centrale.

Ce que Python fait ici :
  1. Encoder experience_level  : "SENIOR" → 2  (via experience_encoder.py)
  2. Calculer skill_similarity : SBERT cosinus  (via skill_similarity.py)
  3. Assembler le DataFrame dans l'ordre exact du modèle
  4. Appeler RandomForest → retourner success + confidence

Ce que Spring Boot a déjà calculé et envoie directement :
  - workload_percent  (current_tasks / max_capacity)
  - days_until_due    (jours jusqu'à la deadline)
"""

import logging
import pandas as pd
from datetime import datetime, timezone

from app.utils.model_loader       import load_model, get_model_version
from app.utils.experience_encoder import encode_experience
from app.utils.skill_similarity   import compute_skill_similarity

logger = logging.getLogger(__name__)

# Ordre exact des colonnes attendu par le modèle entraîné
FEATURE_ORDER = [
    "experience_level",
    "skill_similarity",
    "workload_percent",
    "tasks_completed",
    "on_time_delivery_rate",
    "days_until_due",
]


class RecommendationService:

    def __init__(self) -> None:
        logger.info("Initialisation du RecommendationService…")
        self._model = load_model("recommendation")
        logger.info("RecommendationService prêt.")

    def predict(self, request) -> dict:
        """
        Pipeline : PredictionRequest → prédiction du modèle.

        Args:
            request: PredictionRequest Pydantic avec tous les champs validés

        Returns:
            {
                "success":          int,    # 0 ou 1
                "confidence":       float,  # probabilité [0.0-1.0]
                "skill_similarity": float,  # score SBERT calculé ici
                "model_version":    str,
                "timestamp":        str,
            }
        """
        logger.info(
            f"Prédiction → employee_id={request.employee_id}, task_id={request.task_id}"
        )

        # ── Étape 1 : Encoder experience_level ────────────────────────────────
        try:
            experience_level = encode_experience(request.experience_level)
        except ValueError as e:
            raise ValueError(f"experience_level invalide : {e}") from e

        # ── Étape 2 : Calculer skill_similarity (Sentence-BERT) ───────────────
        try:
            skill_similarity = compute_skill_similarity(
                employee_skills=request.employee_skills,
                required_skills=request.required_skills,
            )
        except Exception as e:
            raise ValueError(f"Erreur calcul skill_similarity : {e}") from e

        logger.info(
            f"skill_similarity={skill_similarity} | "
            f"workload_percent={request.workload_percent} | "
            f"days_until_due={request.days_until_due}"
        )

        # ── Étape 3 : Assembler le DataFrame (Spring Boot a déjà calculé le reste)
        features = {
            "experience_level":      experience_level,
            "skill_similarity":      skill_similarity,
            "workload_percent":      request.workload_percent,   # ← vient de Spring Boot
            "tasks_completed":       int(request.tasks_completed),
            "on_time_delivery_rate": float(request.on_time_delivery_rate),
            "days_until_due":        request.days_until_due,     # ← vient de Spring Boot
        }
        X = pd.DataFrame([features])[FEATURE_ORDER]

        logger.debug(f"Features envoyées au modèle : {features}")

        # ── Étape 4 : Prédire ─────────────────────────────────────────────────
        try:
            prediction = int(self._model.predict(X)[0])
            probas     = self._model.predict_proba(X)[0]
            confidence = round(float(probas[prediction]), 4)
        except Exception as e:
            raise RuntimeError(f"Erreur RandomForest : {e}") from e

        logger.info(
            f"Résultat : success={prediction}, confidence={confidence:.2%} "
            f"(employee={request.employee_id}, task={request.task_id})"
        )

        return {
            "success":          prediction,
            "confidence":       confidence,
            "skill_similarity": skill_similarity,
            "model_version":    get_model_version(),
            "timestamp":        datetime.now(timezone.utc).isoformat(),
        }