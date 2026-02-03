import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Dense, Dropout
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint
from tensorflow.keras.utils import plot_model
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DeepLearningModel(BaseModel):
    """Base class for deep learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: Sequential):
        super().__init__(model_type, dataset_type, version)
        self.model = model
        self.scaler = StandardScaler()
        self.callbacks = []
        self.history = None
        
    def build_model(self, 
                   input_shape: tuple, 
                   layers: List[Dict[str, Any]]) -> Sequential:
        """Build deep learning model architecture"""
        model = Sequential()
        
        # Add layers
        for layer in layers:
            if layer['type'] == 'dense':
                model.add(Dense(
                    layer['units'],
                    activation=layer['activation'],
                    input_shape=input_shape if len(model.layers) == 0 else None
                ))
            elif layer['type'] == 'dropout':
                model.add(Dropout(layer['rate']))
            
        # Add output layer based on task type
        if self.config['task_type'] == 'classification':
            model.add(Dense(
                self.config['num_classes'],
                activation='softmax'
            ))
        else:
            model.add(Dense(1))
        
        return model
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train deep learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        if X_val is not None:
            X_val = self.scaler.transform(X_val)
        
        # Configure callbacks
        self.callbacks = [
            EarlyStopping(
                monitor='val_loss' if X_val is not None else 'loss',
                patience=self.config['early_stopping_patience'],
                restore_best_weights=True
            ),
            ModelCheckpoint(
                self.config['model_checkpoint_path'],
                save_best_only=True,
                monitor='val_loss' if X_val is not None else 'loss'
            )
        ]
        
        # Train model
        self.history = self.model.fit(
            X_train,
            y_train,
            validation_data=(X_val, y_val) if X_val is not None else None,
            epochs=self.config['epochs'],
            batch_size=self.config['batch_size'],
            callbacks=self.callbacks,
            verbose=1
        )
        
        # Calculate metrics
        train_metrics = self.evaluate(X_train, y_train)
        val_metrics = self.evaluate(X_val, y_val) if X_val is not None else None
        
        # Store metrics and history
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics
        }
        self.training_history = self.history.history
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'history': self.history.history,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        predictions = self.model.predict(X)
        
        # For classification, return class predictions
        if self.config['task_type'] == 'classification':
            return predictions.argmax(axis=1)
        return predictions
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        return self.model.predict(X)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate deep learning model"""
        X = self.scaler.transform(X)
        
        # Get predictions
        y_pred = self.predict(X)
        
        # Calculate metrics based on task type
        if self.config['task_type'] == 'classification':
            metrics = {
                'accuracy': accuracy_score(y, y_pred),
                'loss': self.model.evaluate(X, y, verbose=0)[0],
                'f1_score': f1_score(y, y_pred, average='weighted')
            }
        else:
            metrics = {
                'mse': mean_squared_error(y, y_pred),
                'mae': mean_absolute_error(y, y_pred),
                'r2': r2_score(y, y_pred)
            }
        
        return metrics
        
    def visualize_model(self, output_path: str) -> None:
        """Visualize model architecture"""
        plot_model(
            self.model,
            to_file=output_path,
            show_shapes=True,
            show_layer_names=True
        )
        
    def get_feature_importance(self) -> Dict[str, Any]:
        """Get feature importance for deep learning model"""
        # For deep learning, we can use the first layer weights as importance
        if len(self.model.layers) > 0 and hasattr(self.model.layers[0], 'weights'):
            weights = self.model.layers[0].get_weights()[0]
            return {
                'importance': np.abs(weights).sum(axis=1).tolist(),
                'method': 'first_layer_weights',
                'features': X.columns.tolist()
            }
        return {}
