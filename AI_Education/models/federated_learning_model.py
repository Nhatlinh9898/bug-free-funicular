import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import DataLoader, Dataset
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class FederatedLearningDataset(Dataset):
    """Dataset for federated learning"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class FederatedLearningModel(BaseModel):
    """Base class for federated learning models"""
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
        """Create federated learning model"""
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
        
    def train_federated(self, 
                       clients: List[Dict[str, Any]],
                       global_rounds: int = 10,
                       local_epochs: int = 5) -> Dict[str, Any]:
        """Train federated learning model"""
        # Initialize global model
        self.model = self.create_model(
            clients[0]['X_train'].shape[1],
            len(np.unique(clients[0]['y_train']))
        ).to(self.device)
        
        # Training history
        training_history = []
        
        for round_idx in range(global_rounds):
            # Initialize global weights
            global_weights = self.model.state_dict()
            
            # Train on each client
            client_weights = []
            client_metrics = []
            
            for client_idx, client_data in enumerate(clients):
                # Create local model
                local_model = self.create_model(
                    client_data['X_train'].shape[1],
                    len(np.unique(client_data['y_train']))
                ).to(self.device)
                
                # Load global weights
                local_model.load_state_dict(global_weights)
                
                # Create local dataset
                local_dataset = FederatedLearningDataset(
                    client_data['X_train'],
                    client_data['y_train']
                )
                local_loader = DataLoader(
                    local_dataset,
                    batch_size=self.config['batch_size'],
                    shuffle=True
                )
                
                # Local training
                optimizer = optim.Adam(
                    local_model.parameters(),
                    lr=self.config['learning_rate']
                )
                criterion = nn.CrossEntropyLoss()
                
                for epoch in range(local_epochs):
                    local_model.train()
                    for X_local, y_local in local_loader:
                        X_local, y_local = X_local.to(self.device), y_local.to(self.device)
                        
                        # Forward pass
                        outputs = local_model(X_local)
                        loss = criterion(outputs, y_local)
                        
                        # Backward pass
                        optimizer.zero_grad()
                        loss.backward()
                        optimizer.step()
                
                # Get local weights
                client_weights.append(local_model.state_dict())
                
                # Evaluate local model
                local_metrics = self.evaluate(
                    client_data['X_val'],
                    client_data['y_val']
                )
                client_metrics.append(local_metrics)
                
                print(f"Client {client_idx}: Loss = {loss.item():.4f}")
            
            # Aggregate weights
            global_weights = self.aggregate_weights(client_weights)
            self.model.load_state_dict(global_weights)
            
            # Calculate global metrics
            global_metrics = self.evaluate_global(clients)
            
            # Store results
            training_history.append({
                'round': round_idx,
                'client_metrics': client_metrics,
                'global_metrics': global_metrics,
                'global_weights': global_weights
            })
            
            # Print progress
            print(f"Round {round_idx}: Global Accuracy = {global_metrics['accuracy']:.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def aggregate_weights(self, client_weights: List[Dict[str, torch.Tensor]]) -> Dict[str, torch.Tensor]:
        """Aggregate weights from clients"""
        # Initialize global weights
        global_weights = {}
        
        # Get first client's weights
        first_client_weights = client_weights[0]
        
        # Aggregate weights
        for key in first_client_weights.keys():
            global_weights[key] = torch.mean(
                torch.stack([weights[key] for weights in client_weights]),
                dim=0
            )
            
        return global_weights
        
    def evaluate_global(self, clients: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Evaluate global model on all clients"""
        global_metrics = []
        
        for client_data in clients:
            metrics = self.evaluate(
                client_data['X_val'],
                client_data['y_val']
            )
            global_metrics.append(metrics)
            
        # Calculate average metrics
        avg_metrics = {}
        for metric in global_metrics[0].keys():
            avg_metrics[metric] = np.mean(
                [metrics[metric] for metrics in global_metrics]
            )
            
        return avg_metrics
        
    def evaluate(self, 
                X: np.ndarray, 
                y: np.ndarray) -> Dict[str, Any]:
        """Evaluate federated learning model"""
        self.model.eval()
        
        # Create dataset
        dataset = FederatedLearningDataset(X, y)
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
        
    def predict(self, X: np.ndarray) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        # Create dataset
        dataset = FederatedLearningDataset(X, np.zeros(len(X)))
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
        
    def predict_proba(self, X: np.ndarray) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Create dataset
        dataset = FederatedLearningDataset(X, np.zeros(len(X)))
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
        
    def visualize_client_distributions(self, 
                                     clients: List[Dict[str, Any]],
                                     output_path: str = None) -> None:
        """Visualize data distribution across clients"""
        # Calculate class distribution for each client
        client_distributions = []
        
        for client_data in clients:
            class_counts = np.bincount(client_data['y_train'])
            class_probs = class_counts / len(client_data['y_train'])
            client_distributions.append(class_probs)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot distributions
        for i, dist in enumerate(client_distributions):
            plt.plot(dist, label=f'Client {i}')
        
        plt.title('Class Distribution Across Clients')
        plt.xlabel('Class')
        plt.ylabel('Probability')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
