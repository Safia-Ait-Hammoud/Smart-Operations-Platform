import os 
import json
import pandas as pd
import numpy as np
import joblib
from datetime import datetime
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split, RandomizedSearchCV
from sklearn.metrics import (
    accuracy_score, f1_score, precision_score,
    recall_score, confusion_matrix, classification_report
)
from scipy.stats import randint

#Chemins

BASE_DIR        = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATASET_PATH    = os.path.join(BASE_DIR, "dataset", "AIrecommandation.csv")
MODELS_DIR      = os.path.join(BASE_DIR, "saved_models")
MODEL_PATH      = os.path.join(MODELS_DIR, "recommendation_model.pkl")
METADATA_PATH   = os.path.join(MODELS_DIR, "model_metadata.json")
 
os.makedirs(MODELS_DIR, exist_ok=True)

#Features & label

FEATURE_COLS = [
    "experience_level",
    "skill_similarity",
    "workload_percent",
    "tasks_completed",
    "on_time_delivery_rate",
    "days_until_due",
]
LABEL_COL = "success"

#Charge le dataset et sélectionne les colonnes utiles
def load_data(path: str) -> pd.DataFrame:
    df=pd.read_csv(path)
    df=df.iloc[:,2:9]
    return df 

#Split 80/20 stratifié sur le label

def split_data(df:pd.DataFrame):
    X = df[FEATURE_COLS]
    y = df[LABEL_COL]
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )
    return X_train, X_test, y_train, y_test

#Entraîne un RandomForest avec RandomizedSearchCV pour le tuning

def train_model(X_train: pd.DataFrame, y_train: pd.Series) -> RandomForestClassifier:
    param_dist = {
        "n_estimators":      randint(100, 500),
        "max_depth":         randint(3, 15),
        "min_samples_split": randint(2, 10),
        "min_samples_leaf":  randint(1, 5),
    }
 
    rf = RandomForestClassifier(random_state=42, n_jobs=-1)
    rand_search = RandomizedSearchCV(
        rf,
        param_distributions=param_dist,
        n_iter=20,
        cv=5,
        scoring="f1",
        n_jobs=-1,
        random_state=42,
        verbose=1,
    )
    rand_search.fit(X_train, y_train)
 
    best_rf = rand_search.best_estimator_
    print(f"      Meilleurs hyperparamètres : {rand_search.best_params_}\n")
    return best_rf


#Évalue le modèle et affiche les métriques complètes

def evaluate_model(model: RandomForestClassifier, X_test: pd.DataFrame, y_test: pd.Series) -> dict:
    y_pred = model.predict(X_test)
 
    acc       = accuracy_score(y_test, y_pred)
    f1        = f1_score(y_test, y_pred)
    precision = precision_score(y_test, y_pred)
    recall    = recall_score(y_test, y_pred)
    cm        = confusion_matrix(y_test, y_pred)
 

    print(f"  Accuracy  : {acc:.4f}")
    print(f"  F1-score  : {f1:.4f}")
    print(f"  Precision : {precision:.4f}")
    print(f"  Recall    : {recall:.4f}")
    print(f"\nConfusion Matrix :\n{cm}")
    print(f"\nClassification Report :\n{classification_report(y_test, y_pred)}")
    

    # Importance des features
    importances = dict(zip(FEATURE_COLS, model.feature_importances_.round(4)))
    print("Feature importances :")
    for feat, imp in sorted(importances.items(), key=lambda x: -x[1]):
        bar = "█" * int(imp * 40)
        print(f"  {feat:<25} {imp:.4f}  {bar}")
    print()
 
    return {
        "accuracy":  round(acc, 4),
        "f1_score":  round(f1, 4),
        "precision": round(precision, 4),
        "recall":    round(recall, 4),
        "feature_importances": importances,
    }

# Sauvegarde le modèle (.pkl) et les métadonnées (.json)

def save_artifacts(model: RandomForestClassifier, metrics: dict) -> None:
    # Modèle
    joblib.dump(model, MODEL_PATH)
    print(f"      Modèle sauvegardé → {MODEL_PATH}")
 
    # Métadonnées
    metadata = {
        "model_name":   "recommendation_model",
        "version":      "1.0",
        "trained_at":   datetime.now().isoformat(),
        "features":     FEATURE_COLS,
        "label":        LABEL_COL,
        "hyperparameters": model.get_params(),
        **metrics,
    }
    with open(METADATA_PATH, "w", encoding="utf-8") as f:
        json.dump(metadata, f, indent=2, ensure_ascii=False)
    print(f"      Métadonnées sauvegardées → {METADATA_PATH}")


def main():
    
    print("   ENTRAÎNEMENT — Modèle de recommandation")
    print("="*60 + "\n")
 
    df                              = load_data(DATASET_PATH)
    X_train, X_test, y_train, y_test = split_data(df)
    model                           = train_model(X_train, y_train)
    metrics                         = evaluate_model(model, X_test, y_test)
    save_artifacts(model, metrics)
 
    print("\n Entraînement terminé avec succès !")
    print(f"   Accuracy finale : {metrics['accuracy']}")
    print(f"   F1-score        : {metrics['f1_score']}\n")
 
 
if __name__ == "__main__":
    main()

