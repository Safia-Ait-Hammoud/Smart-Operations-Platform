"""
utils/skill_similarity.py
--------------------------
Calcule le score de similarité cosinus entre les skills d'un employé
et les skills requis par une tâche.

Méthode : Sentence-BERT (modèle 'all-MiniLM-L6-v2')
  - Les deux listes de skills sont jointes en phrases
  - Encodées en vecteurs d'embeddings
  - Le score cosinus entre les deux vecteurs = skill_similarity [0.0 – 1.0]

Pourquoi SBERT et pas du simple matching ?
  - "Machine Learning" et "ML" → matching exact = 0, SBERT ≈ 0.92
  - "Python" et "Django"       → matching exact = 0, SBERT ≈ 0.65 (liés)
  - "Java" et "Cuisine"        → matching exact = 0, SBERT ≈ 0.05 (sans rapport)

Le modèle est chargé UNE SEULE FOIS en mémoire (singleton) pour éviter
le rechargement à chaque requête (~400ms de latence évités).

Prérequis : pip install sentence-transformers torch
"""

import logging
import numpy as np

logger = logging.getLogger(__name__)

# ─── Singleton ────────────────────────────────────────────────────────────────
_sbert_model = None


def _get_sbert_model():
    """
    Charge le modèle Sentence-BERT une seule fois et le garde en mémoire.
    Téléchargement automatique au premier appel (~90MB, mis en cache localement).
    """
    global _sbert_model
    if _sbert_model is None:
        from sentence_transformers import SentenceTransformer
        logger.info("Chargement du modèle Sentence-BERT 'all-MiniLM-L6-v2'…")
        _sbert_model = SentenceTransformer("all-MiniLM-L6-v2")
        logger.info("Modèle Sentence-BERT chargé avec succès.")
    return _sbert_model


# ─── Fonction principale ───────────────────────────────────────────────────────

def compute_skill_similarity(
    employee_skills: list[str],
    required_skills: list[str],
) -> float:
    """
    Calcule le score de similarité cosinus entre deux listes de skills.

    Args:
        employee_skills : compétences de l'employé depuis la BDD
                          ex: ["Python", "FastAPI", "PostgreSQL"]
        required_skills : compétences requises par la tâche depuis la BDD
                          ex: ["Python", "Machine Learning"]

    Returns:
        float entre 0.0 (aucune correspondance) et 1.0 (match parfait)

    Raises:
        ValueError : si l'une des listes est vide
    """
    if not employee_skills:
        raise ValueError("employee_skills ne peut pas être vide.")
    if not required_skills:
        raise ValueError("required_skills ne peut pas être vide.")

    # Joindre les skills en une seule phrase pour l'encodage
    employee_text = ", ".join(s.strip() for s in employee_skills)
    required_text = ", ".join(s.strip() for s in required_skills)

    model = _get_sbert_model()

    # Encoder les deux phrases en vecteurs
    embeddings = model.encode([employee_text, required_text], convert_to_numpy=True)
    emp_vec = embeddings[0]
    req_vec = embeddings[1]

    # Similarité cosinus : produit scalaire / (norme_A × norme_B)
    dot_product = np.dot(emp_vec, req_vec)
    norm_emp    = np.linalg.norm(emp_vec)
    norm_req    = np.linalg.norm(req_vec)

    if norm_emp == 0 or norm_req == 0:
        logger.warning("Vecteur nul détecté — similarité = 0.0")
        return 0.0

    similarity = float(dot_product / (norm_emp * norm_req))

    # Clipper entre 0 et 1 (float peut légèrement dépasser)
    similarity = round(max(0.0, min(1.0, similarity)), 4)

    logger.debug(
        f"skill_similarity={similarity} "
        f"| employee: {employee_text[:60]} "
        f"| required: {required_text[:60]}"
    )

    return similarity


def warmup() -> None:
    """
    Préchauffe le modèle SBERT au démarrage de l'API.
    Appelé dans le lifespan de main.py pour éviter la latence sur le 1er appel.
    """
    logger.info("Préchauffage du modèle Sentence-BERT…")
    compute_skill_similarity(["Python"], ["Python"])
    logger.info("Sentence-BERT prêt.")