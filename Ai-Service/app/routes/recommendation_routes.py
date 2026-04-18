"""
Porte d'entrée HTTP — aucune logique métier ici.
Reçoit la requête → délègue au service → retourne la réponse.

Imports depuis recommendation_schema.py (fichier unique pour le contrat Java↔Python).
"""

import logging
from datetime import datetime, timezone

from fastapi import APIRouter, HTTPException, status

from app.schemas.recommendation_schema import (
    PredictionRequest,
    PredictionResponse,
    ErrorResponse,
)
from app.services.recommendation_service import RecommendationService

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/api/v1", tags=["Recommendation"])

# Service instancié une fois au chargement du module (modèle déjà en cache)
_service = RecommendationService()


@router.post(
    "/predict",
    response_model=PredictionResponse,
    status_code=status.HTTP_200_OK,
    summary="Prédit si un employé va réussir une tâche",
    description=(
        "Reçoit les données brutes d'un employé et d'une tâche depuis Spring Boot. "
        "Calcule skill_similarity (Sentence-BERT) en Python, "
        "appelle le modèle RandomForest et retourne success (0/1) + confidence."
    ),
    responses={
        422: {"model": ErrorResponse, "description": "Données invalides (Pydantic)"},
        500: {"model": ErrorResponse, "description": "Erreur interne du modèle"},
    },
)
async def predict(request: PredictionRequest) -> PredictionResponse:
    
    logger.info(
        f"POST /predict — employee_id={request.employee_id}, task_id={request.task_id} | "
        f"employee_skills={request.employee_skills} | required_skills={request.required_skills}"
    )

    try:
        # Le service reçoit directement l'objet Pydantic validé
        result = _service.predict(request)

    except ValueError as e:
        logger.warning(f"Données invalides : {e}")
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=str(e),
        )
    except RuntimeError as e:
        logger.error(f"Erreur modèle : {e}", exc_info=True)
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Erreur interne lors de la prédiction.",
        )

    return PredictionResponse(**result)


@router.get(
    "/health",
    summary="Vérifie que l'API et le modèle sont opérationnels",
    status_code=status.HTTP_200_OK,
)
async def health_check() -> dict:
    """
    GET /api/v1/health
    Utilisé par Spring Boot ou un orchestrateur (K8s, Docker) pour le liveness check.
    """
    from app.utils.model_loader import load_metadata
    meta = load_metadata()
    return {
        "status":         "ok",
        "model_version":  meta.get("version", "unknown"),
        "model_accuracy": meta.get("accuracy", "N/A"),
        "timestamp":      datetime.now(timezone.utc).isoformat(),
    }