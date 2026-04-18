"""
Convertit le niveau d'expérience textuel (depuis Spring Boot / BDD)
en entier utilisable par le modèle RandomForest.

  JUNIOR → 0
  MID    → 1
  SENIOR → 2
  LEAD   → 3
"""

# Mapping officiel — ordre ordinal intentionnel (JUNIOR < MID < SENIOR < LEAD)
EXPERIENCE_MAP: dict[str, int] = {
    "JUNIOR": 0,
    "MID":    1,
    "SENIOR": 2,
    "LEAD":   3,
}

# Inverse : utile pour les logs / debug
EXPERIENCE_MAP_INVERSE: dict[int, str] = {v: k for k, v in EXPERIENCE_MAP.items()}


def encode_experience(level: str) -> int:
    normalized = level.strip().upper()
    if normalized not in EXPERIENCE_MAP:
        raise ValueError(
            f"Niveau d'expérience inconnu : '{level}'. "
            f"Valeurs acceptées : {list(EXPERIENCE_MAP.keys())}"
        )
    return EXPERIENCE_MAP[normalized]


def decode_experience(value: int) -> str:
    if value not in EXPERIENCE_MAP_INVERSE:
        raise ValueError(
            f"Valeur d'expérience inconnue : {value}. "
            f"Valeurs acceptées : {list(EXPERIENCE_MAP_INVERSE.keys())}"
        )
    return EXPERIENCE_MAP_INVERSE[value]