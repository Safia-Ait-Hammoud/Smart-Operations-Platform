"""
RiskAlert — Training Script
============================
Mirrors the structure of the AIRecommendation train.py:
  1. load_data()        — charge et valide le dataset
  2. split_data()       — split 80/20 stratifié sur risk_level
  3. train_model()      — XGBoost multi-class avec sample weights
  4. evaluate_model()   — métriques complètes + feature importance
  5. save_artifacts()   — .pkl + metadata.json
  6. main()             — orchestration

Outputs :
  saved_models/riskalert_model.pkl
  saved_models/model_metadata.json
"""

import os
import json
import joblib
import numpy as np
import pandas as pd
from datetime import datetime
from xgboost import XGBClassifier
from sklearn.model_selection import train_test_split, StratifiedKFold, cross_val_score
from sklearn.metrics import (
    accuracy_score, f1_score, precision_score,
    recall_score, confusion_matrix, classification_report,
)

# ── Paths ──────────────────────────────────────────────────────────────────────
BASE_DIR      = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATASET_PATH  = os.path.join(BASE_DIR, "dataset", "riskalert_dataset.csv")
MODELS_DIR    = os.path.join(BASE_DIR, "saved_models")
MODEL_PATH    = os.path.join(MODELS_DIR, "riskalert_model.pkl")
METADATA_PATH = os.path.join(MODELS_DIR, "riskmodel_metadata.json")

os.makedirs(MODELS_DIR, exist_ok=True)

# ── Features & label ───────────────────────────────────────────────────────────
FEATURE_COLS = [
    "experience_level",
    "productivity_score",
    "productivity_trend",
    "tasks_overdue",
    "hours_ratio",
    "consecutive_overdue_weeks",
    "workload_percent",
    "leave_days_3months",
    "sick_leave_days_3months",
]
LABEL_COL   = "risk_level"
LEVEL_NAMES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"]   # 0-3

# Colonnes de traçage — jamais passées au modèle
TRACE_COLS  = ["employee_id", "period_start", "period_end", "scenario"]


def load_data(path: str) -> pd.DataFrame:
    """
    Charge le dataset, vérifie les colonnes requises
    et exclut les colonnes de traçage.
    """
    df = pd.read_csv(path)
    required = FEATURE_COLS + [LABEL_COL]
    missing  = [c for c in required if c not in df.columns]
    if missing:
        raise ValueError(f"Colonnes manquantes dans le dataset : {missing}")

    print(f"  Dataset chargé     : {df.shape[0]:,} lignes × {df.shape[1]} colonnes")
    print(f"  Distribution label :")
    for lvl, cnt in df[LABEL_COL].value_counts().sort_index().items():
        pct = cnt / len(df) * 100
        print(f"    {LEVEL_NAMES[lvl]:>8} ({lvl})  {cnt:5,}  ({pct:.1f}%)")

    return df[FEATURE_COLS + [LABEL_COL]]


def split_data(df: pd.DataFrame):
    """Split 80/20 stratifié sur risk_level pour préserver la distribution des classes."""
    X = df[FEATURE_COLS]
    y = df[LABEL_COL]
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )
    print(f"\n  Train : {len(X_train):,}  |  Test : {len(X_test):,}")
    return X_train, X_test, y_train, y_test


def train_model(X_train: pd.DataFrame, y_train: pd.Series) -> XGBClassifier:
    """
    Entraîne XGBoost multi-class softmax avec sample weights pour
    compenser le déséquilibre des classes :
      CRITICAL (3) → 3×  |  HIGH (2) → 2×  |  MEDIUM/LOW → 1×

    Pas de RandomizedSearchCV ici car XGBoost converge bien avec
    ces hyperparamètres sur ce jeu de données — on garde le même
    esprit que le RandomForest original (reproductible, contrôlé).
    """
    sample_weight = np.where(
        y_train == 3, 3.0,
        np.where(y_train == 2, 2.0, 1.0)
    )

    model = XGBClassifier(
        objective        = "multi:softmax",
        num_class        = 4,
        n_estimators     = 300,
        max_depth        = 6,
        learning_rate    = 0.05,
        subsample        = 0.80,
        colsample_bytree = 0.80,
        eval_metric      = "mlogloss",
        random_state     = 42,
        n_jobs           = -1,
    )

    print("\n  Entraînement XGBoost…")
    model.fit(X_train, y_train, sample_weight=sample_weight)

    # 5-fold cross-validation
    cv        = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
    cv_scores = cross_val_score(model, X_train, y_train, cv=cv, scoring="f1_macro")
    print(f"  CV Macro F1 (5-fold) : {cv_scores.mean():.4f} ± {cv_scores.std():.4f}\n")

    print(f"  Hyperparamètres retenus : {model.get_params()}\n")
    return model


def evaluate_model(
    model: XGBClassifier,
    X_test: pd.DataFrame,
    y_test: pd.Series,
) -> dict:
    """
    Évalue le modèle et affiche les métriques complètes.
    Retourne un dict de métriques pour la sauvegarde des métadonnées.
    """
    y_pred = model.predict(X_test)

    acc       = accuracy_score(y_test, y_pred)
    f1_macro  = f1_score(y_test, y_pred, average="macro")
    f1_per    = f1_score(y_test, y_pred, average=None)
    precision = precision_score(y_test, y_pred, average="macro")
    recall    = recall_score(y_test, y_pred, average="macro")
    cm        = confusion_matrix(y_test, y_pred)

    print(f"  Accuracy          : {acc:.4f}")
    print(f"  Macro F1          : {f1_macro:.4f}")
    print(f"  Macro Precision   : {precision:.4f}")
    print(f"  Macro Recall      : {recall:.4f}")
    print(f"  F1 CRITICAL       : {f1_per[3]:.4f}")
    print(f"\nConfusion Matrix :\n{cm}")
    print(f"\nClassification Report :\n"
          f"{classification_report(y_test, y_pred, target_names=LEVEL_NAMES)}")

    # Feature importance
    importances = {feat: round(float(imp), 4) for feat, imp in zip(FEATURE_COLS, model.feature_importances_)}
    print("Feature importances :")
    for feat, imp in sorted(importances.items(), key=lambda x: -x[1]):
        bar = "█" * int(imp * 40)
        print(f"  {feat:<30} {imp:.4f}  {bar}")
    print()

    return {
        "accuracy":            round(acc, 4),
        "f1_macro":            round(f1_macro, 4),
        "precision_macro":     round(precision, 4),
        "recall_macro":        round(recall, 4),
        "f1_per_class": {
            LEVEL_NAMES[i]: round(float(f1_per[i]), 4) for i in range(4)
        },
        "feature_importances": importances,
    }


def save_artifacts(model: XGBClassifier, metrics: dict) -> None:
    """Sauvegarde le modèle (.pkl) et les métadonnées (.json)."""
    # Modèle
    joblib.dump(model, MODEL_PATH)
    print(f"  Modèle sauvegardé     → {MODEL_PATH}")

    # Métadonnées
    metadata = {
        "model_name":      "riskalert_model",
        "version":         "1.0",
        "trained_at":      datetime.now().isoformat(),
        "features":        FEATURE_COLS,
        "label":           LABEL_COL,
        "classes":         LEVEL_NAMES,
        "hyperparameters": {
            k: v for k, v in model.get_params().items()
            if v is not None
        },
        **metrics,
    }
    with open(METADATA_PATH, "w", encoding="utf-8") as f:
        json.dump(metadata, f, indent=2, ensure_ascii=False)
    print(f"  Métadonnées sauvegardées → {METADATA_PATH}")


def main():
    print("\n  ENTRAÎNEMENT — Modèle RiskAlert")
    print("=" * 60 + "\n")

    df                               = load_data(DATASET_PATH)
    X_train, X_test, y_train, y_test = split_data(df)
    model                            = train_model(X_train, y_train)
    metrics                          = evaluate_model(model, X_test, y_test)
    save_artifacts(model, metrics)

    print("\n  Entraînement terminé avec succès !")
    print(f"  Accuracy finale : {metrics['accuracy']}")
    print(f"  Macro F1        : {metrics['f1_macro']}\n")


if __name__ == "__main__":
    main()