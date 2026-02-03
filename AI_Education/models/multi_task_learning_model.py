import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class MultiTaskLearningDataset(Dataset):
    """Dataset for multi-task learning"""
    def __init__(self, X: np.ndarray, y_tasks: Dict[str, np.ndarray]):
        self.X = torch.FloatTensor(X)
        self.y_tasks = {task: torch.FloatTensor(y) for task, y in y_tasks.items()}
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], {task: y[idx] for task, y in self.y_tasks.items()}

class MultiTaskLearningModel(BaseModel):
    """Base class for multi-task learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'shared_bottom'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    task_dims: Dict[str, int]) -> nn.Module:
        """Create multi-task learning model"""
        if self.model_type == 'shared_bottom':
            return SharedBottomModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                task_dims=task_dims
            )
        elif self.model_type == 'mmoe':
            return MMOEModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                task_dims=task_dims,
                num_experts=self.config['num_experts']
            )
        else:  # ple
            return PLEModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                task_dims=task_dims,
                num_experts=self.config['num_experts']
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_tasks_train: Dict[str, pd.Series],
             X_val: Optional[pd.DataFrame] = None,
             y_tasks_val: Optional[Dict[str, pd.Series]] = None) -> Dict[str, Any]:
        """Train multi-task learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_model(
            X_train.shape[1],
            {task: len(np.unique(y)) for task, y in y_tasks_train.items()}
        ).to(self.device)
        
        # Create dataset
        train_dataset = MultiTaskLearningDataset(X_train, y_tasks_train)
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Create optimizer
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Create loss functions
        loss_fns = {
            task: nn.CrossEntropyLoss() if len(np.unique(y)) > 1 else nn.MSELoss()
            for task, y in y_tasks_train.items()
        }
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on batches
            for X_batch, y_batch in train_loader:
                X_batch = X_batch.to(self.device)
                y_batch = {task: y.to(self.device) for task, y in y_batch.items()}
                
                # Forward pass
                outputs = self.model(X_batch)
                
                # Calculate losses
                losses = {}
                total_loss = 0
                for task in outputs.keys():
                    loss = loss_fns[task](outputs[task], y_batch[task])
                    losses[task] = loss.item()
                    total_loss += loss
                
                # Backward pass
                optimizer.zero_grad()
                total_loss.backward()
                optimizer.step()
                
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_tasks_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None:
                val_metrics = self.evaluate(X_val, y_tasks_val)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'losses': losses,
                'total_loss': total_loss.item(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Total Loss = {total_loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y_tasks: Dict[str, pd.Series]) -> Dict[str, Any]:
        """Evaluate multi-task learning model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = MultiTaskLearningDataset(X, y_tasks)
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = {task: [] for task in y_tasks.keys()}
        all_labels = {task: [] for task in y_tasks.keys()}
        
        with torch.no_grad():
            for X_batch, y_batch in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                
                for task in outputs.keys():
                    _, predicted = outputs[task].max(1)
                    all_preds[task].extend(predicted.cpu().numpy())
                    all_labels[task].extend(y_batch[task].cpu().numpy())
        
        # Calculate metrics
        metrics = {}
        for task in y_tasks.keys():
            metrics[task] = {
                'accuracy': accuracy_score(all_labels[task], all_preds[task]),
                'precision': precision_score(all_labels[task], all_preds[task], average='weighted'),
                'recall': recall_score(all_labels[task], all_preds[task], average='weighted'),
                'f1_score': f1_score(all_labels[task], all_preds[task], average='weighted')
            }
            
        return metrics
        
    def predict(self, X: pd.DataFrame) -> Dict[str, np.ndarray]:
        """Make predictions"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = MultiTaskLearningDataset(X, {task: np.zeros(len(X)) for task in self.model.task_dims.keys()})
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict
        all_preds = {task: [] for task in self.model.task_dims.keys()}
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                
                for task in outputs.keys():
                    _, predicted = outputs[task].max(1)
                    all_preds[task].extend(predicted.cpu().numpy())
        
        return {task: np.array(preds) for task, preds in all_preds.items()}
        
    def predict_proba(self, X: pd.DataFrame) -> Dict[str, np.ndarray]:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = MultiTaskLearningDataset(X, {task: np.zeros(len(X)) for task in self.model.task_dims.keys()})
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict probabilities
        all_probs = {task: [] for task in self.model.task_dims.keys()}
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                
                for task in outputs.keys():
                    probs = torch.softmax(outputs[task], dim=1)
                    all_probs[task].extend(probs.cpu().numpy())
        
        return {task: np.array(probs) for task, probs in all_probs.items()}
        
    def visualize_task_correlations(self, 
                                  X: pd.DataFrame,
                                  y_tasks: Dict[str, pd.Series],
                                  output_path: str = None) -> None:
        """Visualize task correlations"""
        # Calculate predictions
        preds = self.predict(X)
        
        # Create correlation matrix
        corr_matrix = pd.DataFrame()
        for task in y_tasks.keys():
            corr_matrix[task] = pd.Series(preds[task])
        
        # Calculate correlations
        correlations = corr_matrix.corr()
        
        # Create heatmap
        plt.figure(figsize=(10, 8))
        sns.heatmap(correlations, annot=True, cmap='coolwarm')
        plt.title('Task Correlations')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
