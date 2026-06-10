"""
Contrat entre Spring Boot et FastAPI.

Responsabilités par côté :
  Spring Boot calcule et envoie :
    - workload_percent   (current_tasks / max_capacity)
    - days_until_due     (jours entre aujourd'hui et la deadline)
    - employee_skills    (liste brute depuis BDD)
    - required_skills    (liste brute depuis BDD)

  Python calcule :
    - skill_similarity   (cosinus Sentence-BERT entre les deux listes)
    - experience_level   encodé int via experience_encoder.py

Flux :
  PredictionRequest (Spring Boot)
    → Python encode experience_level  (SENIOR → 2)
    → Python calcule skill_similarity (SBERT cosinus)
    → RandomForest prédit
    → PredictionResponse (Spring Boot)
"""

from typing import Literal
from pydantic import BaseModel, Field, field_validator


class PredictionRequest(BaseModel):
    """
    Payload JSON attendu par POST /api/v1/predict.
    Si un champ est manquant, mal typé ou hors contrainte → rejet 422 automatique.
    """

    
    employee_id: int = Field(
        ...,
        description="Identifiant de l'employé (audit/logs uniquement)"
    )
    task_id: int = Field(
        ...,
        description="Identifiant de la tâche (audit/logs uniquement)"
    )

    experience_level: Literal["JUNIOR", "MID", "SENIOR", "LEAD"] = Field(
        ...,
        description="Niveau d'expérience de l'employé — encodé en int par Python"
    )
    employee_skills: list[str] = Field(
        ..., min_length=1,
        description=(
            "Compétences de l'employé depuis la BDD "
            "(ex: ['Python', 'FastAPI', 'PostgreSQL']). "
            "Python calcule skill_similarity à partir de cette liste."
        )
    )
    workload_percent: float = Field(
        ..., ge=0.0,
        description=(
            "Charge actuelle calculée par Spring Boot : current_tasks / max_capacity. "
            "Ex: 3 tâches / 5 capacité = 0.6. Peut dépasser 1.0 si l'employé est surchargé."
        )
    )
    tasks_completed: int = Field(
        ..., ge=0,
        description="Nombre total de tâches DONE dans l'historique de l'employé"
    )
    on_time_delivery_rate: float = Field(
        ..., ge=0.0, le=1.0,
        description="Taux de livraison à temps : tâches DONE avant dueDate / total DONE [0.0–1.0]"
    )

    required_skills: list[str] = Field(
        ..., min_length=1,
        description=(
            "Compétences requises par la tâche depuis la BDD "
            "(ex: ['Python', 'Machine Learning']). "
            "Python calcule skill_similarity à partir de cette liste."
        )
    )
    days_until_due: float = Field(
        ...,
        description=(
            "Nombre de jours entre aujourd'hui et la deadline, calculé par Spring Boot. "
            "Peut être négatif si la deadline est déjà passée."
        )
    )

    # Validation complémentaire
    @field_validator("employee_skills", "required_skills", mode="before")
    @classmethod
    def skills_not_empty_strings(cls, skills: list[str]) -> list[str]:
        """Rejette les listes contenant uniquement des chaînes vides."""
        cleaned = [s.strip() for s in skills if s.strip()]
        if not cleaned:
            raise ValueError(
                "La liste de skills ne peut pas être vide ou ne contenir que des espaces."
            )
        return cleaned

    model_config = {
        "json_schema_extra": {
            "example": {
                "employee_id":           42,
                "task_id":               101,
                "experience_level":      "SENIOR",
                "employee_skills":       ["Python", "FastAPI", "PostgreSQL", "Docker"],
                "workload_percent":      0.6,
                "tasks_completed":       120,
                "on_time_delivery_rate": 0.88,
                "required_skills":       ["Python", "Machine Learning", "FastAPI"],
                "days_until_due":        14.0,
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  RÉPONSE — ce que FastAPI retourne à Spring Boot
# ══════════════════════════════════════════════════════════════════════════════

class PredictionResponse(BaseModel):
    """
    Réponse JSON retournée par POST /api/v1/predict.
    Format stable garanti quelle que soit la version du modèle.
    """

    success: int = Field(
        ..., ge=0, le=1,
        description="1 = l'employé va probablement réussir la tâche | 0 = échec probable"
    )
    confidence: float = Field(
        ..., ge=0.0, le=1.0,
        description="Probabilité associée à la prédiction [0.0–1.0]"
    )
    skill_similarity: float = Field(
        ..., ge=0.0, le=1.0,
        description="Score cosinus Sentence-BERT calculé par Python [0.0–1.0]"
    )
    model_version: str = Field(
        ...,
        description="Version du modèle ayant produit la prédiction"
    )
    timestamp: str = Field(
        ...,
        description="Horodatage UTC de la prédiction (ISO 8601)"
    )

    model_config = {
        "json_schema_extra": {
            "example": {
                "success":          1,
                "confidence":       0.87,
                "skill_similarity": 0.79,
                "model_version":    "1.0",
                "timestamp":        "2025-04-16T14:32:00+00:00",
            }
        }
    }


# ══════════════════════════════════════════════════════════════════════════════
#  ERREUR — retournée en cas de validation ou d'erreur interne
# ══════════════════════════════════════════════════════════════════════════════

class ErrorResponse(BaseModel):
    """Réponse en cas d'erreur (400 / 422 / 500)."""

    detail:     str = Field(..., description="Message d'erreur lisible")
    error_type: str = Field(..., description="Type d'erreur (ValueError, RuntimeError…)")
    timestamp:  str = Field(..., description="Horodatage UTC (ISO 8601)")