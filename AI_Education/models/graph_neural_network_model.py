import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.nn.functional as F
from torch_geometric.data import Data
from torch_geometric.nn import GCNConv, GATConv, SAGEConv
from torch_geometric.loader import DataLoader
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class GraphNeuralNetworkModel(BaseModel):
    """Base class for graph neural network models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'gcn'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self) -> nn.Module:
        """Create graph neural network model"""
        if self.model_type == 'gcn':
            return GCNModel(
                in_channels=self.config['in_channels'],
                hidden_channels=self.config['hidden_channels'],
                out_channels=self.config['out_channels']
            )
        elif self.model_type == 'gat':
            return GATModel(
                in_channels=self.config['in_channels'],
                hidden_channels=self.config['hidden_channels'],
                out_channels=self.config['out_channels']
            )
        else:  # graphsage
            return GraphSAGEModel(
                in_channels=self.config['in_channels'],
                hidden_channels=self.config['hidden_channels'],
                out_channels=self.config['out_channels']
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train graph neural network model"""
        # Create graph data
        edge_index = self.create_edge_index(X_train)
        x = self.create_node_features(X_train)
        
        # Create PyTorch Geometric Data object
        data = Data(
            x=x,
            edge_index=edge_index,
            y=torch.tensor(y_train.values, dtype=torch.long)
        )
        
        # Create model
        self.model = self.create_model().to(self.device)
        
        # Create optimizer
        optimizer = torch.optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate'],
            weight_decay=self.config['weight_decay']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            optimizer.zero_grad()
            
            # Forward pass
            out = self.model(data.x.to(self.device), data.edge_index.to(self.device))
            loss = F.cross_entropy(out, data.y.to(self.device))
            
            # Backward pass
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
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def create_edge_index(self, X: pd.DataFrame) -> torch.Tensor:
        """Create edge index from adjacency matrix"""
        if self.config['use_predefined_edges']:
            edge_index = torch.tensor(
                X[self.config['edge_columns']].values.T,
                dtype=torch.long
            )
        else:
            # Create fully connected graph
            num_nodes = len(X)
            edge_index = []
            for i in range(num_nodes):
                for j in range(num_nodes):
                    if i != j:
                        edge_index.append([i, j])
            edge_index = torch.tensor(edge_index, dtype=torch.long).T
        
        return edge_index
        
    def create_node_features(self, X: pd.DataFrame) -> torch.Tensor:
        """Create node features"""
        features = X[self.config['feature_columns']].values
        return torch.tensor(features, dtype=torch.float)
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        # Create graph data
        edge_index = self.create_edge_index(X)
        x = self.create_node_features(X)
        
        # Get predictions
        with torch.no_grad():
            out = self.model(x.to(self.device), edge_index.to(self.device))
            _, pred = out.max(dim=1)
        
        return pred.cpu().numpy()
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Create graph data
        edge_index = self.create_edge_index(X)
        x = self.create_node_features(X)
        
        # Get probabilities
        with torch.no_grad():
            out = self.model(x.to(self.device), edge_index.to(self.device))
            probs = torch.softmax(out, dim=1)
        
        return probs.cpu().numpy()
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate graph neural network model"""
        y_pred = self.predict(X)
        
        return {
            'accuracy': accuracy_score(y, y_pred),
            'precision': precision_score(y, y_pred, average='weighted'),
            'recall': recall_score(y, y_pred, average='weighted'),
            'f1_score': f1_score(y, y_pred, average='weighted'),
            'confusion_matrix': confusion_matrix(y, y_pred).tolist()
        }
        
    def visualize_graph(self, 
                       X: pd.DataFrame,
                       y: pd.Series,
                       output_path: str = None) -> None:
        """Visualize graph structure"""
        # Create graph data
        edge_index = self.create_edge_index(X)
        x = self.create_node_features(X)
        
        # Create plot
        plt.figure(figsize=(10, 10))
        
        # Plot nodes
        for i in range(len(X)):
            plt.scatter(
                x[i, 0],
                x[i, 1],
                color=plt.cm.Set1(y[i]),
                alpha=0.7
            )
        
        # Plot edges
        for i in range(edge_index.shape[1]):
            src = edge_index[0, i]
            dst = edge_index[1, i]
            plt.plot(
                [x[src, 0], x[dst, 0]],
                [x[src, 1], x[dst, 1]],
                'k-',
                alpha=0.1
            )
        
        plt.title('Graph Visualization')
        plt.xlabel('Feature 1')
        plt.ylabel('Feature 2')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()

class GCNModel(nn.Module):
    """GCN model"""
    def __init__(self, 
                in_channels: int,
                hidden_channels: int,
                out_channels: int):
        super().__init__()
        self.conv1 = GCNConv(in_channels, hidden_channels)
        self.conv2 = GCNConv(hidden_channels, out_channels)
        
    def forward(self, x, edge_index):
        x = self.conv1(x, edge_index)
        x = F.relu(x)
        x = self.conv2(x, edge_index)
        return x

class GATModel(nn.Module):
    """GAT model"""
    def __init__(self, 
                in_channels: int,
                hidden_channels: int,
                out_channels: int):
        super().__init__()
        self.conv1 = GATConv(in_channels, hidden_channels)
        self.conv2 = GATConv(hidden_channels, out_channels)
        
    def forward(self, x, edge_index):
        x = self.conv1(x, edge_index)
        x = F.relu(x)
        x = self.conv2(x, edge_index)
        return x

class GraphSAGEModel(nn.Module):
    """GraphSAGE model"""
    def __init__(self, 
                in_channels: int,
                hidden_channels: int,
                out_channels: int):
        super().__init__()
        self.conv1 = SAGEConv(in_channels, hidden_channels)
        self.conv2 = SAGEConv(hidden_channels, out_channels)
        
    def forward(self, x, edge_index):
        x = self.conv1(x, edge_index)
        x = F.relu(x)
        x = self.conv2(x, edge_index)
        return x
