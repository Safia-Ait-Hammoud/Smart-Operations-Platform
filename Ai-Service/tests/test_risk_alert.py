import pytest
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def test_risk_predict_valid():
    payload = {
        "employee_id": 42,
        "task_id": 101,
        "experience_level": "SENIOR",
        "employee_skills": ["Python", "FastAPI", "PostgreSQL", "Docker"],
        "workload_percent": 0.6,
        "tasks_completed": 120,
        "on_time_delivery_rate": 0.88,
        "required_skills": ["Python", "Machine Learning", "FastAPI"],
        "days_until_due": 14.0
    }
    response = client.post("/api/v1/risk/predict", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert "risk" in data
    assert "confidence" in data
    assert "skill_similarity" in data
    assert "model_version" in data
    assert "timestamp" in data

def test_risk_predict_invalid():
    payload = {
        # Missing required fields
        "employee_id": 42
    }
    response = client.post("/api/v1/risk/predict", json=payload)
    assert response.status_code == 422

def test_risk_health():
    response = client.get("/api/v1/risk/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "ok"
    assert "model_version" in data
    assert "timestamp" in data
