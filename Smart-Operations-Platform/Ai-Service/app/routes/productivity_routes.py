"""
Porte d'entrée HTTP pour les prédictions de productivité.
Reçoit la requête → délègue au service → retourne la réponse.

Imports depuis productivity_schema.py (contrat Spring Boot ↔ FastAPI).
"""

import logging
from datetime import datetime, timezone

from fastapi import APIRouter, HTTPException, status

from app.schemas.productivity_schema import (
    PredictionRequest,
    PredictionResponse,
    ErrorResponse,
)
from app.services.productivity_service import ProductivityService

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/api/v1/Productivity", tags=["Productivity"])

# Service instancié une fois au chargement du module (modèle déjà en cache)
_service = ProductivityService()


@router.post(
    "/predict",
    response_model=PredictionResponse,
    status_code=status.HTTP_200_OK,
    summary="Prédit le score de productivité d'un employé",
    description=(
        "Reçoit les données brutes d'un employé pour une période donnée. "
        "Encodes les variables catégoriques, appelle le modèle RandomForest "
    ),
    responses={
        422: {"model": ErrorResponse, "description": "Données invalides (Pydantic)"},
        500: {"model": ErrorResponse, "description": "Erreur interne du modèle"},
    },
)
async def predict(request: PredictionRequest) -> PredictionResponse:

    logger.info(
        f"POST /predict — employee_id={request.employee_id}, "
        f"period={request.period_start[:10]} to {request.period_end[:10]}"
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
    summary="Vérifie que l'API et le modèle de productivité sont opérationnels",
    status_code=status.HTTP_200_OK,
)
async def health_check() -> dict:
    """
    GET /api/v1/health
    Utilisé par Spring Boot ou un orchestrateur (K8s, Docker) pour le liveness check.
    """
    from app.services.productivity_service import get_model_version
    meta = {
        "version": get_model_version(),
    }
    return {
        "status":         "ok",
        "model_version":  meta.get("version", "unknown"),
        "timestamp":      datetime.now(timezone.utc).isoformat(),
    }
