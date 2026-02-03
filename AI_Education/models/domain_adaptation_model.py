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

class DomainAdaptationDataset(Dataset):
    """Dataset for domain adaptation"""
    def __init__(self, X: np.ndarray, y: np.ndarray, domain: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        self.domain = torch.LongTensor(domain)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx], self.domain[idx]

class DomainAdaptationModel(BaseModel):
    """Base class for domain adaptation models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'dann'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create domain adaptation model"""
        if self.model_type == 'dann':
            return DANNModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        elif self.model_type == 'mmd':
            return MMDModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        else:  # coral
            return CORALModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        
    def train(self, 
             X_source: pd.DataFrame, 
             y_source: pd.Series,
             X_target: pd.DataFrame,
             y_target: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train domain adaptation model"""
        # Scale features
        X_source = self.scaler.fit_transform(X_source)
        X_target = self.scaler.transform(X_target)
        
        # Create model
        self.model = self.create_model(
            X_source.shape[1],
            len(np.unique(y_source))
        ).to(self.device)
        
        # Create datasets
        source_dataset = DomainAdaptationDataset(
            X_source, y_source, np.zeros(len(X_source))
        )
        target_dataset = DomainAdaptationDataset(
            X_target, 
            np.zeros(len(X_target)) if y_target is None else y_target,
            np.ones(len(X_target))
        )
        
        # Create dataloaders
        source_loader = DataLoader(
            source_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        target_loader = DataLoader(
            target_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Create optimizers
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on source domain
            for source_batch in source_loader:
                X_source, y_source, _ = source_batch
                X_source, y_source = X_source.to(self.device), y_source.to(self.device)
                
                # Forward pass
                source_outputs = self.model(X_source)
                
                # Calculate source loss
                source_loss = self.calculate_source_loss(source_outputs, y_source)
                
                # Backward pass
                optimizer.zero_grad()
                source_loss.backward()
                optimizer.step()
            
            # Train on target domain
            for target_batch in target_loader:
                X_target, _, domain_target = target_batch
                X_target, domain_target = X_target.to(self.device), domain_target.to(self.device)
                
                # Forward pass
                target_outputs = self.model(X_target)
                
                # Calculate domain loss
                domain_loss = self.calculate_domain_loss(target_outputs, domain_target)
                
                # Backward pass
                optimizer.zero_grad()
                domain_loss.backward()
                optimizer.step()
            
            # Calculate metrics
            source_metrics = self.evaluate(X_source, y_source)
            target_metrics = self.evaluate(X_target, y_target)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'source_loss': source_loss.item(),
                'domain_loss': domain_loss.item(),
                'source_metrics': source_metrics,
                'target_metrics': target_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Source Loss = {source_loss.item():.4f}, Domain Loss = {domain_loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def calculate_source_loss(self, 
                            outputs: torch.Tensor,
                            y: torch.Tensor) -> torch.Tensor:
        """Calculate source loss"""
        if self.model_type == 'dann':
            return nn.CrossEntropyLoss()(outputs['classifier'], y)
        elif self.model_type == 'mmd':
            return nn.CrossEntropyLoss()(outputs['classifier'], y) + self.calculate_mmd_loss(outputs['feature'])
        else:  # coral
            return nn.CrossEntropyLoss()(outputs['classifier'], y) + self.calculate_coral_loss(outputs['feature'])
        
    def calculate_domain_loss(self, 
                            outputs: torch.Tensor,
                            domain: torch.Tensor) -> torch.Tensor:
        """Calculate domain loss"""
        if self.model_type == 'dann':
            return nn.CrossEntropyLoss()(outputs['domain'], domain)
        elif self.model_type == 'mmd':
            return self.calculate_mmd_loss(outputs['feature'])
        else:  # coral
            return self.calculate_coral_loss(outputs['feature'])
        
    def calculate_mmd_loss(self, 
                          source_features: torch.Tensor,
                          target_features: torch.Tensor) -> torch.Tensor:
        """Calculate MMD loss"""
        source_mean = torch.mean(source_features, dim=0)
        target_mean = torch.mean(target_features, dim=0)
        
        return torch.norm(source_mean - target_mean)
        
    def calculate_coral_loss(self, 
                            source_features: torch.Tensor,
                            target_features: torch.Tensor) -> torch.Tensor:
        """Calculate CORAL loss"""
        source_cov = torch.cov(source_features.T)
        target_cov = torch.cov(target_features.T)
        
        return torch.norm(source_cov - target_cov)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate domain adaptation model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = DomainAdaptationDataset(X, y, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch, _ in loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs['classifier'].max(1)
                
                all_preds.extend(predicted.cpu().numpy())
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(all_labels, all_preds),
            'precision': precision_score(all_labels, all_preds, average='weighted'),
            'recall': recall_score(all_labels, all_preds, average='weighted'),
            'f1_score': f1_score(all_labels, all_preds, average='weighted')
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = DomainAdaptationDataset(X, np.zeros(len(X)), np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict
        all_preds = []
        
        with torch.no_grad():
            for X_batch, _, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs['classifier'].max(1)
                all_preds.extend(predicted.cpu().numpy())
        
        return np.array(all_preds)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = DomainAdaptationDataset(X, np.zeros(len(X)), np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict probabilities
        all_probs = []
        
        with torch.no_grad():
            for X_batch, _, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                probs = torch.softmax(outputs['classifier'], dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def visualize_domain_distribution(self, 
                                    X_source: pd.DataFrame,
                                    X_target: pd.DataFrame,
                                    output_path: str = None) -> None:
        """Visualize domain distribution"""
        # Scale features
        X_source = self.scaler.transform(X_source)
        X_target = self.scaler.transform(X_target)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot source distribution
        plt.hist(X_source.flatten(),
                bins=50,
                alpha=0.5,
                label='Source')
        
        # Plot target distribution
        plt.hist(X_target.flatten(),
                bins=50,
                alpha=0.5,
                label='Target')
        
        plt.title('Domain Distribution')
        plt.xlabel('Feature Value')
        plt.ylabel('Frequency')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
