"""
Porte d'entrée HTTP — aucune logique métier ici.
Reçoit la requête → délègue au service → retourne la réponse.

Endpoints :
  POST /api/v1/risk-alert/predict  — prédit le niveau de risque d'un employé
  GET  /api/v1/risk-alert/health   — liveness check (Spring Boot / K8s / Docker)

Déclenché chaque dimanche soir par le pipeline automatique Spring Boot
pour chaque employé actif. Si risk_level >= 2, Spring Boot crée
une RiskAlert + Notification RH sans intervention humaine.
"""

import logging
from datetime import datetime, timezone

from fastapi import APIRouter, HTTPException, status

from app.schemas.risk_schema import (
    RiskAlertRequest,
    RiskAlertResponse,
    ErrorResponse,
)
from app.services.risk_service import RiskAlertService

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/api/v1/risk-alert", tags=["RiskAlert"])

# Service instancié une fois au chargement du module (modèle déjà en cache)
_service = RiskAlertService()


@router.post(
    "/predict",
    response_model=RiskAlertResponse,
    status_code=status.HTTP_200_OK,
    summary="Prédit le niveau de risque d'un employé pour la semaine écoulée",
    description=(
        "Reçoit les features hebdomadaires d'un employé depuis Spring Boot. "
        "Encode experience_level en Python, "
        "appelle le modèle XGBoost et retourne risk_level (0-3), "
        "confidence et le flag notify_hr. "
        "Si notify_hr=True, Spring Boot crée automatiquement une RiskAlert "
        "et une Notification RH."
    ),
    responses={
        422: {"model": ErrorResponse, "description": "Données invalides (Pydantic)"},
        500: {"model": ErrorResponse, "description": "Erreur interne du modèle"},
    },
)
async def predict(request: RiskAlertRequest) -> RiskAlertResponse:

    logger.info(
        f"POST /predict — employee_id={request.employee_id} | "
        f"period={request.period_start} → {request.period_end} | "
        f"experience={request.experience_level} | "
        f"prod_score={request.productivity_score} | "
        f"workload={request.workload_percent}"
    )

    try:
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

    return RiskAlertResponse(**result)


@router.get(
    "/health",
    summary="Vérifie que l'API et le modèle RiskAlert sont opérationnels",
    status_code=status.HTTP_200_OK,
)
async def health_check() -> dict:
    """
    GET /api/v1/risk-alert/health
    Utilisé par Spring Boot ou un orchestrateur (K8s, Docker) pour le liveness check.
    Retourne la version du modèle, l'accuracy et les seuils d'alerte.
    """
    from app.utils.model_loader import load_metadata
    meta = load_metadata()
    return {
        "status":          "ok",
        "model_version":   meta.get("version", "unknown"),
        "model_accuracy":  meta.get("accuracy", "N/A"),
        "model_f1_macro":  meta.get("f1_macro", "N/A"),
        "alert_threshold": "risk_level >= 2 (HIGH ou CRITICAL)",
        "timestamp":       datetime.now(timezone.utc).isoformat(),
    }