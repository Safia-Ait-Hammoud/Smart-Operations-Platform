"""
Point d'entrée FastAPI — assemble les routes et configure l'application.
Lancement : uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
http://localhost:8000/docs
"""

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routes.recommendation_routes import router as recommendation_router
from app.routes.productivity_routes import router as productivity_router
from app.utils.model_loader   import load_model, load_metadata
from app.utils.skill_similarity import warmup as sbert_warmup
from app.routes.recommendation_routes  import router as recommendation_router
from app.routes.riskalert_routes        import router as riskalert_router

from app.utils.model_loader             import load_model, load_metadata
from app.utils.riskalert_model_loader   import load_model as load_riskalert_model, load_metadata as load_riskalert_metadata
from app.utils.skill_similarity         import warmup as sbert_warmup
from app.utils.productivity_model_loader import load_model as load_productivity_model, load_metadata ,get_model_version
# ─── Logging ───────────────────────────────────────────────────────────────────
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s | %(levelname)-8s | %(name)s | %(message)s",
)
logger = logging.getLogger(__name__)


# ─── Lifespan (startup / shutdown) ────────────────────────────────────────────
@asynccontextmanager
async def lifespan(app: FastAPI):
    """Charge les deux modèles au démarrage — évite le cold start sur le premier appel."""

    # Recommendation model
    logger.info("Chargement du modèle AIRecommendation…")
    load_model()
    sbert_warmup()
    meta_rec = load_metadata()
    logger.info(
        f"AIRecommendation v{meta_rec.get('version', 'N/A')} chargé "
        f"(accuracy={meta_rec.get('accuracy', 'N/A')})"
    )

    # RiskAlert model
    logger.info("Chargement du modèle RiskAlert…")
    load_riskalert_model()
    meta_risk = load_riskalert_metadata()
    logger.info(
        f"RiskAlert v{meta_risk.get('version', 'N/A')} chargé "
        f"(accuracy={meta_risk.get('accuracy', 'N/A')}, "
        f"f1_macro={meta_risk.get('f1_macro', 'N/A')})"
    )
    # Productivity model
    logger.info("Chargement du modèle Productivity…")
    load_productivity_model()
    sbert_warmup()
    meta_prod = load_metadata()
    logger.info(
        f"Productivity v{meta_prod.get('version', 'N/A')} chargé "
        f"(accuracy={meta_prod.get('r2', 'N/A')})"
    )

    yield
    logger.info("Arrêt de l'API.")


# ─── Application ───────────────────────────────────────────────────────────────
app = FastAPI(
    title="AI Service — Smart Ops Platform",
    description=(
        "Microservice Python (FastAPI) exposant deux modèles ML : \n\n"
        "• **AIRecommendation** — prédit si un employé va réussir une tâche.\n"
        "• **RiskAlert** — prédit le niveau de risque hebdomadaire d'un employé "
        "(LOW / MEDIUM / HIGH / CRITICAL)."
    ),
    version="1.0.0",
    lifespan=lifespan,
)

# CORS — autoriser Spring Boot à appeler l'API
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],   # Restreindre en production à l'URL Spring Boot
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)

# Routes
app.include_router(recommendation_router)
app.include_router(productivity_router)   # /api/v1/predict
app.include_router(riskalert_router)        # /api/v1/risk-alert/predict


# ─── Lancement direct ─────────────────────────────────────────────────────────
if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)