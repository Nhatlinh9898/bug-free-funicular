import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.base import BaseEstimator
from sklearn.ensemble import VotingClassifier, VotingRegressor
from sklearn.model_selection import cross_val_score
from sklearn.metrics import make_scorer
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class EnsembleModel(BaseModel):
    """Base class for ensemble models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                models: List[BaseEstimator],
                voting: str = 'hard'):
        super().__init__(model_type, dataset_type, version)
        self.models = models
        self.voting = voting
        self.ensemble = None
        
    def build_ensemble(self) -> BaseEstimator:
        """Build ensemble model"""
        if self.config['task_type'] == 'classification':
            self.ensemble = VotingClassifier(
                estimators=[(f'model_{i}', model) for i, model in enumerate(self.models)],
                voting=self.voting
            )
        else:
            self.ensemble = VotingRegressor(
                estimators=[(f'model_{i}', model) for i, model in enumerate(self.models)]
            )
        return self.ensemble
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train ensemble model"""
        # Build ensemble
        self.build_ensemble()
        
        # Train individual models
        individual_metrics = []
        for i, model in enumerate(self.models):
            metrics = self._train_individual_model(
                model,
                X_train,
                y_train,
                X_val,
                y_val
            )
            individual_metrics.append({
                f'model_{i}': metrics
            })
        
        # Train ensemble
        self.ensemble.fit(X_train, y_train)
        
        # Calculate ensemble metrics
        ensemble_metrics = self.evaluate(X_train, y_train)
        
        # Store metrics
        self.metrics = {
            'individual': individual_metrics,
            'ensemble': ensemble_metrics
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'individual_metrics': individual_metrics,
            'ensemble_metrics': ensemble_metrics
        })
        
        return {
            'individual_metrics': individual_metrics,
            'ensemble_metrics': ensemble_metrics,
            'timestamp': datetime.now().isoformat()
        }
        
    def _train_individual_model(self, 
                              model: BaseEstimator,
                              X_train: pd.DataFrame,
                              y_train: pd.Series,
                              X_val: Optional[pd.DataFrame],
                              y_val: Optional[pd.Series]) -> Dict[str, Any]:
        """Train individual model"""
        model.fit(X_train, y_train)
        
        # Calculate metrics
        train_metrics = self._evaluate_individual_model(
            model,
            X_train,
            y_train
        )
        
        val_metrics = None
        if X_val is not None and y_val is not None:
            val_metrics = self._evaluate_individual_model(
                model,
                X_val,
                y_val
            )
        
        return {
            'train': train_metrics,
            'validation': val_metrics
        }
        
    def _evaluate_individual_model(self, 
                                 model: BaseEstimator,
                                 X: pd.DataFrame,
                                 y: pd.Series) -> Dict[str, Any]:
        """Evaluate individual model"""
        y_pred = model.predict(X)
        
        if self.config['task_type'] == 'classification':
            return {
                'accuracy': accuracy_score(y, y_pred),
                'precision': precision_score(y, y_pred, average='weighted'),
                'recall': recall_score(y, y_pred, average='weighted'),
                'f1_score': f1_score(y, y_pred, average='weighted')
            }
        else:
            return {
                'mse': mean_squared_error(y, y_pred),
                'mae': mean_absolute_error(y, y_pred),
                'r2': r2_score(y, y_pred)
            }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions using ensemble"""
        return self.ensemble.predict(X)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        if hasattr(self.ensemble, 'predict_proba'):
            return self.ensemble.predict_proba(X)
        return None
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate ensemble model"""
        # Get ensemble predictions
        y_pred = self.predict(X)
        
        # Calculate ensemble metrics
        if self.config['task_type'] == 'classification':
            metrics = {
                'accuracy': accuracy_score(y, y_pred),
                'precision': precision_score(y, y_pred, average='weighted'),
                'recall': recall_score(y, y_pred, average='weighted'),
                'f1_score': f1_score(y, y_pred, average='weighted')
            }
        else:
            metrics = {
                'mse': mean_squared_error(y, y_pred),
                'mae': mean_absolute_error(y, y_pred),
                'r2': r2_score(y, y_pred)
            }
        
        # Calculate individual model metrics
        individual_metrics = []
        for i, model in enumerate(self.models):
            model_metrics = self._evaluate_individual_model(model, X, y)
            individual_metrics.append({
                f'model_{i}': model_metrics
            })
        
        return {
            'ensemble': metrics,
            'individual': individual_metrics
        }
        
    def get_feature_importance(self) -> Dict[str, Any]:
        """Get feature importance for ensemble model"""
        importances = []
        methods = []
        features = X.columns.tolist()
        
        for model in self.models:
            if hasattr(model, 'feature_importances_'):
                importances.append(model.feature_importances_)
                methods.append('feature_importances_')
            elif hasattr(model, 'coef_'):
                importances.append(np.abs(model.coef_))
                methods.append('coef_')
        
        if importances:
            # Calculate average importance across models
            avg_importance = np.mean(importances, axis=0)
            return {
                'importance': avg_importance.tolist(),
                'method': 'ensemble_average',
                'features': features
            }
        return {}
