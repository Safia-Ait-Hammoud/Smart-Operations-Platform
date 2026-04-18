"""
Charge le modèle RandomForest depuis le disque et le garde en mémoire.
Centralise le chargement : un seul endroit à modifier si le format change.
"""

import os
import json
import logging
import joblib
from sklearn.ensemble import RandomForestClassifier

logger = logging.getLogger(__name__)

# ─── Chemins ───────────────────────────────────────────────────────────────────
BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MODEL_PATH    = os.path.join(BASE_DIR, "saved_models", "recommendation_model.pkl")
METADATA_PATH = os.path.join(BASE_DIR, "saved_models", "model_metadata.json")

# ─── Cache en mémoire (singleton) ─────────────────────────────────────────────
_model_cache:    RandomForestClassifier | None = None
_metadata_cache: dict | None = None


def load_model() -> RandomForestClassifier:
    """
    Returns:
        Instance du RandomForestClassifier entraîné

    Raises:
        FileNotFoundError: si recommendation_model.pkl n'existe pas
        RuntimeError:      si le fichier est corrompu ou incompatible
    """
    global _model_cache

    if _model_cache is not None:
        return _model_cache

    if not os.path.exists(MODEL_PATH):
        raise FileNotFoundError(
            f"Modèle introuvable : {MODEL_PATH}\n"
            "Exécutez training/train_recommendation.py pour générer le modèle."
        )

    try:
        logger.info(f"Chargement du modèle depuis : {MODEL_PATH}")
        _model_cache = joblib.load(MODEL_PATH)
        logger.info("Modèle chargé avec succès et mis en cache.")
        return _model_cache

    except Exception as e:
        raise RuntimeError(
            f"Impossible de charger le modèle ({MODEL_PATH}) : {e}"
        ) from e


def load_metadata() -> dict:
    """
    Charge les métadonnées du modèle (version, accuracy, date d'entraînement…).

    Returns:
        dict des métadonnées, ou {} si le fichier est absent
    """
    global _metadata_cache

    if _metadata_cache is not None:
        return _metadata_cache

    if not os.path.exists(METADATA_PATH):
        logger.warning(f"Métadonnées introuvables : {METADATA_PATH}")
        return {}

    try:
        with open(METADATA_PATH, "r", encoding="utf-8") as f:
            _metadata_cache = json.load(f)
        logger.info(f"Métadonnées chargées — version : {_metadata_cache.get('version', 'N/A')}")
        return _metadata_cache

    except Exception as e:
        logger.warning(f"Impossible de lire les métadonnées : {e}")
        return {}


def get_model_version() -> str:
    """Retourne la version du modèle en production (depuis les métadonnées)."""
    return load_metadata().get("version", "unknown")


def clear_cache() -> None:
    """
    Vide le cache (utile pour les tests ou le rechargement à chaud).
    """
    global _model_cache, _metadata_cache
    _model_cache    = None
    _metadata_cache = None
    logger.info("Cache du modèle vidé.")