"""
Encode scenario categories into one-hot encoded features.

Scenarios:
  - employe_ideal
  - employe_moyen
  - senior_en_difficulté
  - trop_absent
  - cas_limite
  - junior_qui_progresse
  - surchargé
"""

SCENARIO_CATEGORIES = [
    "cas_limite",
    "employe_ideal",
    "employe_moyen",
    "junior_qui_progresse",
    "senior_en_difficulté",
    "surchargé",
    "trop_absent",
]


def encode_scenario(scenario: str) -> dict[str, int]:
    """
    Convert scenario string to one-hot encoded dict.

    Args:
        scenario: scenario name (must be one of SCENARIO_CATEGORIES)

    Returns:
        dict with keys like "scenario_employe_ideal", "scenario_employe_moyen", etc.
        Only one will be 1, others 0.

    Raises:
        ValueError: if scenario is not recognized
    """
    normalized = scenario.strip().lower()
    if normalized not in SCENARIO_CATEGORIES:
        raise ValueError(
            f"Scénario inconnu : '{scenario}'. "
            f"Valeurs acceptées : {SCENARIO_CATEGORIES}"
        )

    return {
        f"scenario_{cat}": 1 if cat == normalized else 0
        for cat in SCENARIO_CATEGORIES
    }
