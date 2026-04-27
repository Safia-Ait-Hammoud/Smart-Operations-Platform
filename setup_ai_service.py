import os

BASE_DIR = "AI-Service"

STRUCTURE = [
    "app/__init__.py",
    "app/main.py",
    "app/models/__init__.py",
    "app/models/recommendation_model.py",
    "app/models/productivity_model.py",
    "app/models/risk_alert_model.py",
    "app/routes/__init__.py",
    "app/routes/recommendation_routes.py",
    "app/routes/productivity_routes.py",
    "app/routes/riskalert_routes.py",
    "app/services/__init__.py",
    "app/services/recommendation_service.py",
    "app/services/productivity_service.py",
    "app/services/risk_service.py",
    "app/schemas/__init__.py",
    "app/schemas/recommendation_schema.py",
    "app/schemas/productivity_schema.py",
    "app/schemas/risk_schema.py",
    "app/utils/__init__.py",
    "app/utils/experience_encoder.py",
    "app/utils/skill_similarity.py",
    "app/utils/model_loader.py",
    "training/train_recommendation.py",
    "training/train_productivity.py",
    "training/train_risk_alert.py",
    "training/generate_synthetic_data.py",
    "saved_models/.gitkeep",
    "tests/test_recommendation.py",
    "tests/test_productivity.py",
    "tests/test_risk_alert.py",
    "notebooks/recommendation_exploration.ipynb",
    "notebooks/productivity_exploration.ipynb",
    "notebooks/risk_alert_exploration.ipynb",
    "requirements.txt",
    ".env",
]

def create_structure():
    for path in STRUCTURE:
        full_path = os.path.join(BASE_DIR, path)
        os.makedirs(os.path.dirname(full_path), exist_ok=True)
        if not os.path.exists(full_path):
            open(full_path, "w").close()

    print("Structure ai-service créée avec succès !")

if __name__ == "__main__":
    create_structure()