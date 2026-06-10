"""
Charge tous les modèles RandomForest depuis le disque et les garde en mémoire.
Centralise le chargement : un seul endroit à modifier si le format change.
"""

import os
import json
import logging
import joblib
from pathlib import Path

logger = logging.getLogger(__name__)

# ─── Chemins ───────────────────────────────────────────────────────────────────
BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MODELS_DIR = os.path.join(BASE_DIR, "saved_models")

# Model files to load
RECOMMENDATION_MODEL_PATH = os.path.join(MODELS_DIR, "recommendation_model.pkl")
PRODUCTIVITY_MODEL_PATH = os.path.join(MODELS_DIR, "Productivity_model.pkl")
METADATA_PATH = os.path.join(MODELS_DIR, "model_metadata.json")

# ─── Cache en mémoire (singleton) ─────────────────────────────────────────────
_models_cache: dict | None = None
_metadata_cache: dict | None = None


def load_model(model_name: str = None):
    """
    Load a specific model by name, or all models if no name specified.

    Args:
        model_name: Name of specific model ('recommendation', 'productivity', etc.)
                   If None, returns dict of all available models

    Returns:
        If model_name specified: Single model instance
        If model_name is None: Dict of all loaded models {"recommendation": model, "productivity": model, ...}

    Raises:
        FileNotFoundError: if no models found
        RuntimeError: if a model file is corrupted
    """
    global _models_cache

    # Load all models if cache is empty
    if _models_cache is None:
        _models_cache = _load_all_models()

    # Return specific model or all models
    if model_name:
        if model_name not in _models_cache:
            raise KeyError(f"Model '{model_name}' not found. Available: {list(_models_cache.keys())}")
        return _models_cache[model_name]

    return _models_cache


def _load_all_models() -> dict:
    """
    Load all available models from saved_models directory.

    Returns:
        Dict mapping model names to loaded model instances
    """
    models = {}

    # Define models to load
    model_files = {
        "recommendation": RECOMMENDATION_MODEL_PATH,
        "productivity": PRODUCTIVITY_MODEL_PATH,
    }

    for model_name, model_path in model_files.items():
        if os.path.exists(model_path):
            try:
                logger.info(f"Chargement du modèle '{model_name}' depuis : {model_path}")
                models[model_name] = joblib.load(model_path)
                logger.info(f"✓ Modèle '{model_name}' chargé avec succès")
            except Exception as e:
                logger.error(f"✗ Impossible de charger le modèle '{model_name}': {e}")
                raise RuntimeError(
                    f"Impossible de charger le modèle '{model_name}' ({model_path}) : {e}"
                ) from e
        else:
            logger.warning(f"Modèle '{model_name}' introuvable : {model_path}")

    if not models:
        raise FileNotFoundError(
            f"Aucun modèle trouvé dans {MODELS_DIR}\n"
            "Exécutez les scripts d'entraînement pour générer les modèles."
        )

    logger.info(f"Tous les modèles chargés avec succès. Total: {len(models)} modèles")
    return models


def load_metadata() -> dict:
    """
    Load model metadata (version, metrics, training date…).

    Returns:
        dict with metadata, or {} if file is missing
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
        logger.info(
            f"Métadonnées chargées — version : {_metadata_cache.get('version', 'N/A')}"
        )
        return _metadata_cache

    except Exception as e:
        logger.warning(f"Impossible de lire les métadonnées : {e}")
        return {}


def get_model_version() -> str:
    """Return the model version from metadata."""
    return load_metadata().get("version", "unknown")


def get_available_models() -> list:
    """Return list of available model names."""
    try:
        models = load_model()
        return list(models.keys())
    except FileNotFoundError:
        return []


def clear_cache() -> None:
    """
    Clear model cache (useful for tests or hot reload).
    """
    global _models_cache, _metadata_cache
    _models_cache = None
    _metadata_cache = None
    logger.info("Cache des modèles vidé.")