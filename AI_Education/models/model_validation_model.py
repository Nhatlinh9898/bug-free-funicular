import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import KFold, StratifiedKFold, train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score, roc_auc_score
from sklearn.calibration import calibration_curve
from scipy.stats import ttest_rel, wilcoxon
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelValidationDataset(Dataset):
    """Dataset for model validation"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelValidationModel(BaseModel):
    """Base class for model validation"""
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
        self.validation_metrics = []
        self.calibration_curves = []
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create validation model"""
        return nn.Sequential(
            nn.Linear(input_dim, 128),
            nn.ReLU(),
            nn.Linear(128, 64),
            nn.ReLU(),
            nn.Linear(64, output_dim)
        )
        
    def cross_validate(self, 
                      X: pd.DataFrame, 
                      y: pd.Series,
                      n_splits: int = 5,
                      stratified: bool = True) -> Dict[str, Any]:
        """Perform cross-validation"""
        # Create splits
        if stratified:
            splitter = StratifiedKFold(n_splits=n_splits, shuffle=True)
        else:
            splitter = KFold(n_splits=n_splits, shuffle=True)
            
        # Store metrics
        metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1_score': [],
            'roc_auc': []
        }
        
        # Perform cross-validation
        for fold, (train_idx, val_idx) in enumerate(splitter.split(X, y)):
            # Split data
            X_train, X_val = X.iloc[train_idx], X.iloc[val_idx]
            y_train, y_val = y.iloc[train_idx], y.iloc[val_idx]
            
            # Scale features
            self.scaler.fit(X_train)
            X_train = self.scaler.transform(X_train)
            X_val = self.scaler.transform(X_val)
            
            # Create model
            model = self.create_model(
                X_train.shape[1],
                len(np.unique(y))
            ).to(self.device)
            
            # Train model
            self.train_model(model, X_train, y_train)
            
            # Evaluate model
            fold_metrics = self.evaluate_model(model, X_val, y_val)
            
            # Store metrics
            for metric, value in fold_metrics.items():
                metrics[metric].append(value)
            
            print(f"Fold {fold + 1}: Accuracy = {fold_metrics['accuracy']:.4f}")
        
        # Calculate mean and std
        for metric in metrics:
            metrics[metric] = {
                'mean': np.mean(metrics[metric]),
                'std': np.std(metrics[metric]),
                'values': metrics[metric]
            }
        
        return metrics
        
    def nested_cross_validate(self, 
                            X: pd.DataFrame, 
                            y: pd.Series,
                            n_outer: int = 5,
                            n_inner: int = 3) -> Dict[str, Any]:
        """Perform nested cross-validation"""
        # Outer loop
        outer_metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1_score': [],
            'roc_auc': []
        }
        
        # Create outer splits
        outer_splitter = StratifiedKFold(n_splits=n_outer, shuffle=True)
        
        for outer_fold, (train_idx, test_idx) in enumerate(outer_splitter.split(X, y)):
            # Split data
            X_train, X_test = X.iloc[train_idx], X.iloc[test_idx]
            y_train, y_test = y.iloc[train_idx], y.iloc[test_idx]
            
            # Inner loop
            inner_metrics = self.cross_validate(X_train, y_train, n_splits=n_inner)
            
            # Select best model
            best_model = self.select_best_model(inner_metrics)
            
            # Evaluate on test set
            test_metrics = self.evaluate_model(best_model, X_test, y_test)
            
            # Store metrics
            for metric, value in test_metrics.items():
                outer_metrics[metric].append(value)
            
            print(f"Outer Fold {outer_fold + 1}: Accuracy = {test_metrics['accuracy']:.4f}")
        
        # Calculate mean and std
        for metric in outer_metrics:
            outer_metrics[metric] = {
                'mean': np.mean(outer_metrics[metric]),
                'std': np.std(outer_metrics[metric]),
                'values': outer_metrics[metric]
            }
        
        return outer_metrics
        
    def train_model(self, 
                   model: nn.Module,
                   X_train: np.ndarray,
                   y_train: np.ndarray) -> None:
        """Train model"""
        # Create dataset
        train_dataset = ModelValidationDataset(X_train, y_train)
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Create optimizer
        optimizer = optim.Adam(
            model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        for epoch in range(self.config['epochs']):
            model.train()
            
            for X_batch, y_batch in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = model(X_batch)
                loss = nn.CrossEntropyLoss()(outputs, y_batch)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
        
    def evaluate_model(self, 
                      model: nn.Module,
                      X: np.ndarray,
                      y: np.ndarray) -> Dict[str, float]:
        """Evaluate model"""
        model.eval()
        
        # Create dataset
        dataset = ModelValidationDataset(X, y)
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_probs = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                outputs = model(X_batch)
                
                # Get predictions and probabilities
                probs = torch.softmax(outputs, dim=1)
                _, preds = outputs.max(1)
                
                all_preds.extend(preds.cpu().numpy())
                all_probs.extend(probs.cpu().numpy())
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(all_labels, all_preds),
            'precision': precision_score(all_labels, all_preds, average='weighted'),
            'recall': recall_score(all_labels, all_preds, average='weighted'),
            'f1_score': f1_score(all_labels, all_preds, average='weighted'),
            'roc_auc': roc_auc_score(all_labels, all_probs, multi_class='ovr')
        }
        
    def compare_models(self, 
                      model1: nn.Module,
                      model2: nn.Module,
                      X: np.ndarray,
                      y: np.ndarray) -> Dict[str, Any]:
        """Compare two models"""
        # Get predictions for both models
        preds1 = self.get_predictions(model1, X)
        preds2 = self.get_predictions(model2, X)
        
        # Calculate metrics for both models
        metrics1 = self.evaluate_model(model1, X, y)
        metrics2 = self.evaluate_model(model2, X, y)
        
        # Calculate statistical significance
        significance = {}
        for metric in metrics1:
            if metric == 'roc_auc':
                continue  # Skip ROC AUC for statistical tests
                
            # Calculate paired t-test
            t_stat, p_value = ttest_rel(
                preds1[:, np.newaxis],
                preds2[:, np.newaxis]
            )
            
            # Calculate Wilcoxon signed-rank test
            _, wilcoxon_p = wilcoxon(
                preds1[:, np.newaxis],
                preds2[:, np.newaxis]
            )
            
            significance[metric] = {
                't_stat': t_stat,
                'p_value': p_value,
                'wilcoxon_p': wilcoxon_p,
                'significant': p_value < self.config['alpha']
            }
        
        return {
            'model1_metrics': metrics1,
            'model2_metrics': metrics2,
            'significance': significance
        }
        
    def get_predictions(self, 
                       model: nn.Module,
                       X: np.ndarray) -> np.ndarray:
        """Get model predictions"""
        model.eval()
        
        # Create dataset
        dataset = ModelValidationDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Get predictions
        all_preds = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = model(X_batch)
                _, preds = outputs.max(1)
                all_preds.extend(preds.cpu().numpy())
        
        return np.array(all_preds)
        
    def visualize_calibration(self, 
                            model: nn.Module,
                            X: np.ndarray,
                            y: np.ndarray,
                            output_path: str = None) -> None:
        """Visualize model calibration"""
        # Get probabilities
        probs = self.get_probabilities(model, X)
        
        # Calculate calibration curve
        fraction_of_positives, mean_predicted_value = calibration_curve(
            y, probs[:, 1], n_bins=10
        )
        
        # Store calibration curve
        self.calibration_curves.append({
            'fraction_of_positives': fraction_of_positives,
            'mean_predicted_value': mean_predicted_value
        })
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot calibration curve
        plt.plot(
            mean_predicted_value,
            fraction_of_positives,
            "s-",
            label="%s" % ("Calibration Curve"),
        )
        
        # Plot perfectly calibrated
        plt.plot([0, 1], [0, 1], "k:", label="Perfectly calibrated")
        
        plt.title("Calibration Curve")
        plt.xlabel("Mean predicted value")
        plt.ylabel("Fraction of positives")
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def get_probabilities(self, 
                        model: nn.Module,
                        X: np.ndarray) -> np.ndarray:
        """Get model probabilities"""
        model.eval()
        
        # Create dataset
        dataset = ModelValidationDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Get probabilities
        all_probs = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = model(X_batch)
                probs = torch.softmax(outputs, dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def generate_validation_report(self, 
                                 validation_metrics: Dict[str, Any]) -> str:
        """Generate validation report"""
        report = f"""
        Model Validation Report
        ======================
        Timestamp: {datetime.now().isoformat()}
        
        Model Type: {self.model_type}
        Dataset Type: {self.dataset_type}
        Version: {self.version}
        
        Validation Metrics:
        ------------------
        """
        
        for metric, values in validation_metrics.items():
            report += f"{metric}:
            - Mean: {values['mean']:.4f}
            - Std: {values['std']:.4f}
            - Values: {values['values']}
            
        return report
