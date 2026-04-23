import os 
import json
import pandas as pd
import numpy as np
import joblib
from datetime import datetime
from sklearn.ensemble import  RandomForestRegressor
from sklearn.model_selection import train_test_split, RandomizedSearchCV
from sklearn.metrics import mean_absolute_error,r2_score, recall_score
from scipy.stats import randint

#Chemins

BASE_DIR        = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATASET_PATH    = os.path.join(BASE_DIR, "dataset", "productivity_dataset.csv")
MODELS_DIR      = os.path.join(BASE_DIR, "saved_models")
MODEL_PATH      = os.path.join(MODELS_DIR, "Productivity_model.pkl")
METADATA_PATH   = os.path.join(MODELS_DIR, "model_metadata.json")
 
os.makedirs(MODELS_DIR, exist_ok=True)

#Features & label

FEATURE_COLS = [
   "experience_level",
    "scenario",
    "tasks_completed",
    "tasks_assigned",
    "completion_rate",
    "tasks_overdue",
    "on_time_delivery_rate",
    "hours_ratio",
    "workload_percent",
    "leave_days",
    "sick_leave_days",
    "days_worked",
    "productivity_trend",
]
LABEL_COL = "productivity_score"

#Charge le dataset et sélectionne les colonnes utiles
def load_data(path: str) -> pd.DataFrame:
    df=pd.read_csv(path)
    df = df[[
    "experience_level",
    "scenario",
    "tasks_completed",
    "tasks_assigned",
    "completion_rate",
    "tasks_overdue",
    "on_time_delivery_rate",
    "hours_ratio",
    "workload_percent",
    "leave_days",
    "sick_leave_days",
    "days_worked",
    "productivity_trend",
    "productivity_score"
]]
    return df 



def split_data(df:pd.DataFrame):
    X = df.drop(LABEL_COL, axis=1)
    y = df[LABEL_COL]
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42
    )
    return X_train, X_test, y_train, y_test

def encoding_cat_date(df: pd.DataFrame) -> pd.DataFrame:
    df = pd.get_dummies(df, columns=[
        "experience_level",
        "scenario",
        "productivity_trend"
    ])
    return df

def fill_missing_values(df: pd.DataFrame) -> pd.DataFrame:
    df["productivity_score"] = df["productivity_score"].fillna(df["productivity_score"].mean())
    return df

def train_model(X_train: pd.DataFrame, y_train: pd.Series) -> RandomForestRegressor:
    model = RandomForestRegressor(
    n_estimators=300,
    max_depth=12,
    random_state=42
)
    model.fit(X_train, y_train)
    return model




def evaluate_model(model: RandomForestRegressor, X_test: pd.DataFrame, y_test: pd.Series) -> dict:
    y_pred = model.predict(X_test)
 
    mae       = mean_absolute_error(y_test, y_pred)
    r2        = r2_score(y_test, y_pred)
 

    print(f"  MAE  : {mae:.4f}")
    print(f"  R²   : {r2:.4f}")
    
    # Importance des features
    importances = dict(zip(FEATURE_COLS, model.feature_importances_.round(4)))
    print("Feature importances :")
    for feat, imp in sorted(importances.items(), key=lambda x: -x[1]):
        bar = "█" * int(imp * 40)
        print(f"  {feat:<25} {imp:.4f}  {bar}")
    print()
 
    return {
        "mae":  round(mae, 4),
        "r2":  round(r2, 4),
        "feature_importances": importances,
    }

# Sauvegarde le modèle (.pkl) et les métadonnées (.json)

def save_artifacts(model: RandomForestRegressor, metrics: dict) -> None:
    # Modèle
    joblib.dump(model, MODEL_PATH)
    print(f"      Modèle sauvegardé → {MODEL_PATH}")
 
    # Métadonnées
    metadata = {
        "model_name":   "productivity_model",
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
    
    print("   ENTRAÎNEMENT — Modèle de productivity")
    print("="*60 + "\n")
 
    df                              = load_data(DATASET_PATH)
    df                              = encoding_cat_date(df)
    df                              = fill_missing_values(df)
    X_train, X_test, y_train, y_test = split_data(df)
    model                           = train_model(X_train, y_train)
    metrics                         = evaluate_model(model, X_test, y_test)
    save_artifacts(model, metrics)
 
    print("\n Entraînement terminé avec succès !")
    print(f"   MAE finale : {metrics['mae']}")
    print(f"   R²        : {metrics['r2']}\n")
 
 
if __name__ == "__main__":
    main()

