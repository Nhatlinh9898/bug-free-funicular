import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from opacus import PrivacyEngine
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DifferentialPrivacyDataset(Dataset):
    """Dataset for differential privacy"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class DifferentialPrivacyModel(BaseModel):
    """Base class for differential privacy models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'simple_nn'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create differentially private model"""
        if self.model_type == 'simple_nn':
            return nn.Sequential(
                nn.Linear(input_dim, 128),
                nn.ReLU(),
                nn.Linear(128, 64),
                nn.ReLU(),
                nn.Linear(64, output_dim)
            )
        elif self.model_type == 'cnn':
            return nn.Sequential(
                nn.Conv2d(1, 32, kernel_size=3, padding=1),
                nn.ReLU(),
                nn.MaxPool2d(kernel_size=2),
                nn.Conv2d(32, 64, kernel_size=3, padding=1),
                nn.ReLU(),
                nn.MaxPool2d(kernel_size=2),
                nn.Flatten(),
                nn.Linear(64 * 7 * 7, output_dim)
            )
        else:  # lstm
            return nn.Sequential(
                nn.LSTM(input_dim, 128, batch_first=True),
                nn.Linear(128, output_dim)
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train differentially private model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create dataset
        train_dataset = DifferentialPrivacyDataset(X_train, y_train)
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
        
        # Create privacy engine
        privacy_engine = PrivacyEngine(
            self.model,
            sample_rate=self.config['batch_size'] / len(train_dataset),
            target_epsilon=self.config['target_epsilon'],
            target_delta=self.config['target_delta'],
            epochs=self.config['epochs'],
            max_grad_norm=self.config['max_grad_norm']
        )
        
        # Attach privacy engine
        self.model, optimizer, train_loader = privacy_engine.make_private(
            module=self.model,
            optimizer=optimizer,
            data_loader=train_loader,
            noise_multiplier=self.config['noise_multiplier'],
            max_grad_norm=self.config['max_grad_norm']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on batches
            for X_batch, y_batch in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = self.model(X_batch)
                loss = nn.CrossEntropyLoss()(outputs, y_batch)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None:
                val_metrics = self.evaluate(X_val, y_val)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': loss.item(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics,
                'epsilon': privacy_engine.get_epsilon(self.config['target_delta'])
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {loss.item():.4f}, Epsilon = {privacy_engine.get_epsilon(self.config['target_delta']):.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate differentially private model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = DifferentialPrivacyDataset(X, y)
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs.max(1)
                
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
        dataset = DifferentialPrivacyDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict
        all_preds = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs.max(1)
                all_preds.extend(predicted.cpu().numpy())
        
        return np.array(all_preds)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = DifferentialPrivacyDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict probabilities
        all_probs = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                probs = torch.softmax(outputs, dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def calculate_privacy_budget(self, 
                               epochs: int,
                               batch_size: int,
                               noise_multiplier: float,
                               target_delta: float) -> float:
        """Calculate privacy budget (epsilon)"""
        from opacus.accountants import RDPAccountant
        
        accountant = RDPAccountant()
        
        # Calculate sample rate
        sample_rate = batch_size / len(self.training_history[0]['train_metrics']['y'])
        
        # Calculate epsilon
        epsilon = accountant.get_epsilon(
            target_delta=target_delta,
            sample_rate=sample_rate,
            noise_multiplier=noise_multiplier,
            epochs=epochs
        )
        
        return epsilon
        
    def visualize_privacy_tradeoff(self, 
                                  output_path: str = None) -> None:
        """Visualize privacy-utility tradeoff"""
        # Calculate privacy metrics
        epsilons = []
        accuracies = []
        
        for history in self.training_history:
            epsilons.append(history['epsilon'])
            accuracies.append(history['train_metrics']['accuracy'])
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot privacy-utility tradeoff
        plt.plot(epsilons, accuracies, marker='o')
        
        plt.title('Privacy-Utility Tradeoff')
        plt.xlabel('Epsilon')
        plt.ylabel('Accuracy')
        plt.grid(True)
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
