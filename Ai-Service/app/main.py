"""
Point d'entrée FastAPI — assemble les routes et configure l'application.
Lancement : uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
"""

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routes.recommendation_routes import router as recommendation_router
from app.routes.productivity_routes import router as productivity_router
from app.utils.model_loader   import load_model, load_metadata
from app.utils.skill_similarity import warmup as sbert_warmup

# ─── Logging ───────────────────────────────────────────────────────────────────
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s | %(levelname)-8s | %(name)s | %(message)s",
)
logger = logging.getLogger(__name__)


# ─── Lifespan (startup / shutdown) ────────────────────────────────────────────
@asynccontextmanager
async def lifespan(app: FastAPI):
    """Charge le modèle au démarrage — évite le cold start sur le premier appel."""
    logger.info("Démarrage de l'API — chargement du modèle…")
    load_model()
    sbert_warmup()   # précharge Sentence-BERT pour éviter la latence sur le 1er appel
    meta = load_metadata()
    logger.info(
        f"Modèle v{meta.get('version', 'N/A')} chargé "
        f"(accuracy={meta.get('accuracy', 'N/A')})"
    )
    yield
    logger.info("Arrêt de l'API.")


# ─── Application ───────────────────────────────────────────────────────────────
app = FastAPI(
    title="AI Recommendation Service",
    description=(
        "Microservice Python (FastAPI) qui prédit si un employé va réussir une tâche. "
        "Appelé par le backend Spring Boot de Smart_Ops_Platform."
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
app.include_router(productivity_router)


# ─── Lancement direct ─────────────────────────────────────────────────────────
if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)