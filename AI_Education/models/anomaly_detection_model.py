import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from sklearn.ensemble import IsolationForest
from sklearn.svm import OneClassSVM
from sklearn.metrics import precision_score, recall_score, f1_score, roc_auc_score
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class AnomalyDetectionModel(BaseModel):
    """Base class for anomaly detection models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'autoencoder'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        
    def create_autoencoder(self, 
                          input_dim: int) -> nn.Module:
        """Create autoencoder model"""
        return nn.Sequential(
            # Encoder
            nn.Linear(input_dim, self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], self.config['latent_size']),
            nn.ReLU(),
            
            # Decoder
            nn.Linear(self.config['latent_size'], self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], input_dim),
            nn.Sigmoid()
        )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train anomaly detection model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Initialize model
        if self.model_type == 'autoencoder':
            self.model = self.create_autoencoder(X_train.shape[1])
            self.model = self.model.to(self.device)
            
            # Create optimizer
            optimizer = optim.Adam(
                self.model.parameters(),
                lr=self.config['learning_rate']
            )
            
            # Convert to tensors
            X_train_tensor = torch.FloatTensor(X_train)
            
            # Training loop
            training_history = []
            for epoch in range(self.config['epochs']):
                self.model.train()
                
                # Forward pass
                outputs = self.model(X_train_tensor)
                loss = F.mse_loss(outputs, X_train_tensor)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
                
                # Calculate metrics
                train_metrics = self.evaluate(X_train, y_train)
                
                # Calculate validation metrics if validation data is provided
                val_metrics = None
                if X_val is not None and y_val is not None:
                    val_metrics = self.evaluate(X_val, y_val)
                
                # Store results
                training_history.append({
                    'epoch': epoch,
                    'loss': loss.item(),
                    'train_metrics': train_metrics,
                    'validation_metrics': val_metrics
                })
                
                # Print progress
                if epoch % 10 == 0:
                    print(f"Epoch {epoch}: Loss = {loss.item():.4f}")
        
        elif self.model_type == 'isolation_forest':
            self.model = IsolationForest(
                n_estimators=self.config['n_estimators'],
                contamination=self.config['contamination'],
                random_state=self.config['random_state']
            )
            self.model.fit(X_train)
        
        else:  # one_class_svm
            self.model = OneClassSVM(
                kernel=self.config['kernel'],
                nu=self.config['nu'],
                gamma=self.config['gamma']
            )
            self.model.fit(X_train)
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        
        if self.model_type == 'autoencoder':
            self.model.eval()
            X_tensor = torch.FloatTensor(X)
            
            with torch.no_grad():
                outputs = self.model(X_tensor)
                recon_error = torch.mean((outputs - X_tensor) ** 2, dim=1)
                
            # Threshold for anomaly detection
            threshold = np.percentile(recon_error.numpy(), self.config['threshold_percentile'])
            return (recon_error > threshold).numpy()
        
        elif self.model_type == 'isolation_forest':
            return self.model.predict(X) == -1
        
        else:  # one_class_svm
            return self.model.predict(X) == -1
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        
        if self.model_type == 'autoencoder':
            self.model.eval()
            X_tensor = torch.FloatTensor(X)
            
            with torch.no_grad():
                outputs = self.model(X_tensor)
                recon_error = torch.mean((outputs - X_tensor) ** 2, dim=1)
                
            # Normalize reconstruction error
            error_max = np.max(recon_error.numpy())
            return 1 - (recon_error.numpy() / error_max)
        
        elif self.model_type == 'isolation_forest':
            return self.model.decision_function(X)
        
        else:  # one_class_svm
            return self.model.decision_function(X)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate anomaly detection model"""
        y_pred = self.predict(X)
        
        return {
            'precision': precision_score(y, y_pred),
            'recall': recall_score(y, y_pred),
            'f1_score': f1_score(y, y_pred),
            'roc_auc': roc_auc_score(y, y_pred)
        }
        
    def visualize_anomalies(self, 
                           X: pd.DataFrame,
                           y: pd.Series,
                           output_path: str = None) -> None:
        """Visualize anomalies"""
        # Get predictions
        y_pred = self.predict(X)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot normal points
        normal_idx = np.where(y_pred == 0)[0]
        plt.scatter(
            X.iloc[normal_idx, 0],
            X.iloc[normal_idx, 1],
            c='blue',
            label='Normal'
        )
        
        # Plot anomalies
        anomaly_idx = np.where(y_pred == 1)[0]
        plt.scatter(
            X.iloc[anomaly_idx, 0],
            X.iloc[anomaly_idx, 1],
            c='red',
            label='Anomaly'
        )
        
        plt.title('Anomaly Detection')
        plt.xlabel('Feature 1')
        plt.ylabel('Feature 2')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def get_reconstruction_error(self, X: pd.DataFrame) -> np.ndarray:
        """Get reconstruction error for autoencoder"""
        if self.model_type != 'autoencoder':
            raise ValueError("This method is only available for autoencoder models")
            
        X = self.scaler.transform(X)
        X_tensor = torch.FloatTensor(X)
        
        self.model.eval()
        with torch.no_grad():
            outputs = self.model(X_tensor)
            recon_error = torch.mean((outputs - X_tensor) ** 2, dim=1)
            
        return recon_error.numpy()
