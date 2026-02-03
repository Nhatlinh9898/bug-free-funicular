import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from scipy.stats import ttest_rel, wilcoxon
from unittest import TestCase
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelTestingDataset(Dataset):
    """Dataset for model testing"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelTestingModel(BaseModel):
    """Base class for model testing"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'classification'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        self.test_results = []
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create test model"""
        return nn.Sequential(
            nn.Linear(input_dim, 128),
            nn.ReLU(),
            nn.Linear(128, 64),
            nn.ReLU(),
            nn.Linear(64, output_dim)
        )
        
    def test_model(self, 
                  model: nn.Module,
                  X_test: pd.DataFrame,
                  y_test: pd.Series) -> Dict[str, Any]:
        """Test model performance"""
        # Scale features
        X_test = self.scaler.transform(X_test)
        
        # Create dataset
        test_dataset = ModelTestingDataset(X_test, y_test)
        test_loader = DataLoader(
            test_dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Test model
        model.eval()
        
        # Store metrics
        metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1_score': [],
            'predictions': [],
            'labels': []
        }
        
        with torch.no_grad():
            for X_batch, y_batch in test_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = model(X_batch)
                
                # Get predictions
                _, preds = outputs.max(1)
                
                # Store metrics
                metrics['accuracy'].append(
                    accuracy_score(y_batch.cpu().numpy(), preds.cpu().numpy())
                )
                metrics['precision'].append(
                    precision_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                metrics['recall'].append(
                    recall_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                metrics['f1_score'].append(
                    f1_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                
                # Store predictions and labels
                metrics['predictions'].extend(preds.cpu().numpy())
                metrics['labels'].extend(y_batch.cpu().numpy())
        
        # Calculate mean metrics
        for metric in metrics:
            if isinstance(metrics[metric], list):
                metrics[metric] = np.mean(metrics[metric])
        
        return metrics
        
    def test_model_consistency(self, 
                             model1: nn.Module,
                             model2: nn.Module,
                             X: pd.DataFrame) -> Dict[str, Any]:
        """Test model consistency"""
        # Get predictions from both models
        preds1 = self.get_predictions(model1, X)
        preds2 = self.get_predictions(model2, X)
        
        # Calculate statistical tests
        t_stat, p_value = ttest_rel(preds1, preds2)
        wilcoxon_stat, wilcoxon_p = wilcoxon(preds1, preds2)
        
        # Calculate agreement metrics
        agreement = (preds1 == preds2).mean()
        
        return {
            't_stat': t_stat,
            'p_value': p_value,
            'wilcoxon_stat': wilcoxon_stat,
            'wilcoxon_p': wilcoxon_p,
            'agreement': agreement,
            'consistent': p_value > self.config['alpha']
        }
        
    def test_model_stability(self, 
                           model: nn.Module,
                           X: pd.DataFrame,
                           n_runs: int = 10) -> Dict[str, Any]:
        """Test model stability"""
        # Store metrics
        metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1_score': []
        }
        
        # Run multiple tests
        for _ in range(n_runs):
            # Scale features
            X_test = self.scaler.transform(X)
            
            # Create dataset
            test_dataset = ModelTestingDataset(X_test, np.zeros(len(X)))
            test_loader = DataLoader(
                test_dataset,
                batch_size=self.config['batch_size'],
                shuffle=False
            )
            
            # Test model
            model.eval()
            
            with torch.no_grad():
                for X_batch, _ in test_loader:
                    X_batch = X_batch.to(self.device)
                    
                    # Forward pass
                    outputs = model(X_batch)
                    
                    # Get predictions
                    _, preds = outputs.max(1)
                    
                    # Store metrics
                    metrics['accuracy'].append(
                        accuracy_score(y_batch.cpu().numpy(), preds.cpu().numpy())
                    )
                    metrics['precision'].append(
                        precision_score(
                            y_batch.cpu().numpy(),
                            preds.cpu().numpy(),
                            average='weighted'
                        )
                    )
                    metrics['recall'].append(
                        recall_score(
                            y_batch.cpu().numpy(),
                            preds.cpu().numpy(),
                            average='weighted'
                        )
                    )
                    metrics['f1_score'].append(
                        f1_score(
                            y_batch.cpu().numpy(),
                            preds.cpu().numpy(),
                            average='weighted'
                        )
                    )
        
        # Calculate statistics
        stability = {}
        for metric in metrics:
            values = np.array(metrics[metric])
            stability[metric] = {
                'mean': values.mean(),
                'std': values.std(),
                'min': values.min(),
                'max': values.max(),
                'stable': values.std() < self.config['stability_threshold']
            }
        
        return stability
        
    def test_model_performance(self, 
                             model: nn.Module,
                             X: pd.DataFrame,
                             y: pd.Series) -> Dict[str, Any]:
        """Test model performance"""
        # Test model
        test_metrics = self.test_model(model, X, y)
        
        # Test consistency
        consistency = self.test_model_consistency(model, model, X)
        
        # Test stability
        stability = self.test_model_stability(model, X)
        
        # Test edge cases
        edge_cases = self.test_edge_cases(model, X, y)
        
        return {
            'test_metrics': test_metrics,
            'consistency': consistency,
            'stability': stability,
            'edge_cases': edge_cases
        }
        
    def test_edge_cases(self, 
                       model: nn.Module,
                       X: pd.DataFrame,
                       y: pd.Series) -> Dict[str, Any]:
        """Test model on edge cases"""
        # Create edge case tests
        edge_cases = {
            'outliers': self.test_outliers(model, X, y),
            'missing_values': self.test_missing_values(model, X, y),
            'extreme_values': self.test_extreme_values(model, X, y),
            'boundary_cases': self.test_boundary_cases(model, X, y)
        }
        
        return edge_cases
        
    def test_outliers(self, 
                     model: nn.Module,
                     X: pd.DataFrame,
                     y: pd.Series) -> Dict[str, Any]:
        """Test model on outliers"""
        # Create outlier dataset
        outlier_X = X.copy()
        for col in X.columns:
            outlier_X[col] = outlier_X[col] + 3 * outlier_X[col].std()
            
        # Test model
        outlier_metrics = self.test_model(model, outlier_X, y)
        
        return outlier_metrics
        
    def test_missing_values(self, 
                          model: nn.Module,
                          X: pd.DataFrame,
                          y: pd.Series) -> Dict[str, Any]:
        """Test model with missing values"""
        # Create dataset with missing values
        missing_X = X.copy()
        for col in X.columns:
            missing_X.loc[np.random.choice(missing_X.index, size=int(len(X) * 0.1)), col] = np.nan
            
        # Test model
        missing_metrics = self.test_model(model, missing_X, y)
        
        return missing_metrics
        
    def test_extreme_values(self, 
                          model: nn.Module,
                          X: pd.DataFrame,
                          y: pd.Series) -> Dict[str, Any]:
        """Test model with extreme values"""
        # Create dataset with extreme values
        extreme_X = X.copy()
        for col in X.columns:
            extreme_X[col] = extreme_X[col] * 10
            
        # Test model
        extreme_metrics = self.test_model(model, extreme_X, y)
        
        return extreme_metrics
        
    def test_boundary_cases(self, 
                          model: nn.Module,
                          X: pd.DataFrame,
                          y: pd.Series) -> Dict[str, Any]:
        """Test model with boundary cases"""
        # Create boundary cases
        boundary_X = X.copy()
        for col in X.columns:
            boundary_X[col] = boundary_X[col].apply(
                lambda x: self.config['boundary_values'][col][0] if x < self.config['boundary_values'][col][0] else 
                self.config['boundary_values'][col][1] if x > self.config['boundary_values'][col][1] else x
            )
            
        # Test model
        boundary_metrics = self.test_model(model, boundary_X, y)
        
        return boundary_metrics
