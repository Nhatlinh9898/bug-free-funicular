import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from abc import ABC, abstractmethod
from datetime import datetime
from sklearn.base import BaseEstimator
from sklearn.metrics import make_scorer
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class BaseModel(ABC):
    """Base class for all machine learning models"""
    def __init__(self, model_type: str, 
                dataset_type: str, 
                version: str):
        self.model_type = model_type
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.model = None
        self.metrics = {}
        self.training_history = []
        self.feature_importance = {}
        
    @abstractmethod
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train the model"""
        pass
        
    @abstractmethod
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        pass
        
    @abstractmethod
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate model performance"""
        pass
        
    def get_feature_importance(self) -> Dict[str, Any]:
        """Get feature importance"""
        return self.feature_importance
        
    def get_training_history(self) -> List[Dict[str, Any]]:
        """Get training history"""
        return self.training_history
        
    def save(self, path: str) -> None:
        """Save model to file"""
        import joblib
        joblib.dump(self.model, path)
        
    def load(self, path: str) -> None:
        """Load model from file"""
        import joblib
        self.model = joblib.load(path)
        
    def create_metrics_report(self, 
                            X: pd.DataFrame, 
                            y: pd.Series) -> Dict[str, Any]:
        """Create comprehensive metrics report"""
        # Get predictions
        y_pred = self.predict(X)
        
        # Calculate metrics
        metrics = self.evaluate(X, y)
        
        # Get feature importance
        feature_importance = self.get_feature_importance()
        
        return {
            'metrics': metrics,
            'feature_importance': feature_importance,
            'timestamp': datetime.now().isoformat()
        }
        
    def create_training_report(self) -> Dict[str, Any]:
        """Create training report"""
        return {
            'model_type': self.model_type,
            'dataset_type': self.dataset_type,
            'version': self.version,
            'training_history': self.get_training_history(),
            'metrics': self.metrics,
            'timestamp': datetime.now().isoformat()
        }
