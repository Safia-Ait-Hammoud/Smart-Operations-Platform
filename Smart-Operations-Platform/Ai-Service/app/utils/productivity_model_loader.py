"""
Utilitaire de chargement du modèle et des métadonnées.
Chargement unique au démarrage de l'application (singleton en mémoire).
"""

import os
import json
import joblib
import logging
from sklearn.ensemble import  RandomForestRegressor

logger = logging.getLogger(__name__)

BASE_DIR      = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MODELS_DIR    = os.path.join(BASE_DIR, "saved_models")
MODEL_PATH    = os.path.join(MODELS_DIR, "Productivity_model.pkl")
METADATA_PATH = os.path.join(MODELS_DIR, "Productivity_model_metadata.json")

_model:    RandomForestRegressor | None = None
_metadata: dict                 = {}


def load_model() -> RandomForestRegressor:
    """
    Charge le modèle depuis le .pkl une seule fois (singleton).
    Lève FileNotFoundError si le fichier est absent — relancez train.py.
    """
    global _model
    if _model is None:
        if not os.path.exists(MODEL_PATH):
            raise FileNotFoundError(
                f"Modèle introuvable : {MODEL_PATH}\n"
                "Lancez d'abord : python train.py"
            )
        logger.info(f"Chargement du modèle depuis {MODEL_PATH}…")
        _model = joblib.load(MODEL_PATH)
        logger.info("Modèle chargé en mémoire.")
    return _model


def load_metadata() -> dict:
    """Charge les métadonnées JSON du modèle."""
    global _metadata
    if not _metadata:
        if os.path.exists(METADATA_PATH):
            with open(METADATA_PATH, "r", encoding="utf-8") as f:
                _metadata = json.load(f)
        else:
            logger.warning(f"Métadonnées introuvables : {METADATA_PATH}")
            _metadata = {}
    return _metadata


def get_model_version() -> str:
    """Retourne la version du modèle depuis les métadonnées."""
    return load_metadata().get("version", "unknown")