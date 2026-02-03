import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.base import BaseEstimator
from sklearn.metrics import mean_squared_error, mean_absolute_error, r2_score
from sklearn.model_selection import cross_val_score
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class RegressionModel(BaseModel):
    """Base class for regression models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: BaseEstimator):
        super().__init__(model_type, dataset_type, version)
        self.model = model
        self.scaler = StandardScaler()
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train regression model"""
        # Scale features if needed
        if self.config['scale_features']:
            X_train = self.scaler.fit_transform(X_train)
            if X_val is not None:
                X_val = self.scaler.transform(X_val)
        
        # Train model
        self.model.fit(X_train, y_train)
        
        # Calculate training metrics
        train_metrics = self.evaluate(X_train, y_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None and y_val is not None:
            val_metrics = self.evaluate(X_val, y_val)
        
        # Store metrics
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        # Scale features if needed
        if self.config['scale_features']:
            X = self.scaler.transform(X)
        
        predictions = self.model.predict(X)
        return predictions
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate regression performance"""
        # Get predictions
        y_pred = self.predict(X)
        
        # Calculate metrics
        metrics = {
            'mse': mean_squared_error(y, y_pred),
            'mae': mean_absolute_error(y, y_pred),
            'r2': r2_score(y, y_pred),
            'rmse': np.sqrt(mean_squared_error(y, y_pred))
        }
        
        # Calculate cross-validation scores
        cv_scores = cross_val_score(
            self.model,
            X,
            y,
            cv=self.config['cv_folds'],
            scoring='neg_mean_squared_error'
        )
        
        metrics['cv_scores'] = {
            'mean': -cv_scores.mean(),  # Negate since sklearn returns negative MSE
            'std': cv_scores.std()
        }
        
        return metrics
        
    def get_feature_importance(self) -> Dict[str, Any]:
        """Get feature importance for regression model"""
        if hasattr(self.model, 'feature_importances_'):
            return {
                'importance': self.model.feature_importances_.tolist(),
                'method': 'feature_importances_',
                'features': X.columns.tolist()
            }
        elif hasattr(self.model, 'coef_'):
            return {
                'importance': np.abs(self.model.coef_).tolist(),
                'method': 'coef_',
                'features': X.columns.tolist()
            }
        return {}
