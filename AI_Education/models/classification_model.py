import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.base import BaseEstimator
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score, roc_auc_score
from sklearn.model_selection import cross_val_score
from sklearn.preprocessing import LabelEncoder
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ClassificationModel(BaseModel):
    """Base class for classification models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: BaseEstimator):
        super().__init__(model_type, dataset_type, version)
        self.model = model
        self.label_encoder = LabelEncoder()
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train classification model"""
        # Encode labels if needed
        if y_train.dtype == 'object':
            y_train = self.label_encoder.fit_transform(y_train)
            if y_val is not None:
                y_val = self.label_encoder.transform(y_val)
        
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
        predictions = self.model.predict(X)
        return predictions
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        if hasattr(self.model, 'predict_proba'):
            return self.model.predict_proba(X)
        return None
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate classification performance"""
        # Get predictions
        y_pred = self.predict(X)
        
        # Calculate metrics
        metrics = {
            'accuracy': accuracy_score(y, y_pred),
            'precision': precision_score(y, y_pred, average='weighted'),
            'recall': recall_score(y, y_pred, average='weighted'),
            'f1_score': f1_score(y, y_pred, average='weighted'),
            'roc_auc': roc_auc_score(y, self.predict_proba(X), multi_class='ovr')
        }
        
        # Calculate cross-validation scores
        cv_scores = cross_val_score(
            self.model,
            X,
            y,
            cv=self.config['cv_folds'],
            scoring='accuracy'
        )
        
        metrics['cv_scores'] = {
            'mean': cv_scores.mean(),
            'std': cv_scores.std()
        }
        
        return metrics
        
    def get_feature_importance(self) -> Dict[str, Any]:
        """Get feature importance for classification model"""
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
