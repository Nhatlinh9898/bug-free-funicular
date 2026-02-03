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

class FewShotLearningDataset(Dataset):
    """Dataset for few-shot learning"""
    def __init__(self, X: np.ndarray, y: np.ndarray, num_shots: int):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        self.num_shots = num_shots
        
        # Create support and query sets
        self.support_sets = []
        self.query_sets = []
        
        # Split data by class
        class_indices = {}
        for i, label in enumerate(y):
            if label not in class_indices:
                class_indices[label] = []
            class_indices[label].append(i)
        
        # Create episodes
        for label, indices in class_indices.items():
            support_indices = np.random.choice(indices, num_shots, replace=False)
            query_indices = np.setdiff1d(indices, support_indices)
            
            self.support_sets.append({
                'X': X[support_indices],
                'y': y[support_indices]
            })
            self.query_sets.append({
                'X': X[query_indices],
                'y': y[query_indices]
            })
        
    def __len__(self):
        return len(self.support_sets)
        
    def __getitem__(self, idx):
        return self.support_sets[idx], self.query_sets[idx]

class FewShotLearningModel(BaseModel):
    """Base class for few-shot learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'proto'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create few-shot learning model"""
        if self.model_type == 'proto':
            return ProtoNet(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        elif self.model_type == 'relation':
            return RelationNet(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        else:  # maml
            return MAMLNet(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             num_shots: int = 5,
             num_episodes: int = 100) -> Dict[str, Any]:
        """Train few-shot learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create dataset
        train_dataset = FewShotLearningDataset(X_train, y_train, num_shots)
        train_loader = DataLoader(
            train_dataset,
            batch_size=1,
            shuffle=True
        )
        
        # Create optimizer
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for episode in range(num_episodes):
            self.model.train()
            
            # Train on episodes
            for support_set, query_set in train_loader:
                support_X = support_set['X'].to(self.device)
                support_y = support_set['y'].to(self.device)
                query_X = query_set['X'].to(self.device)
                query_y = query_set['y'].to(self.device)
                
                # Forward pass
                if self.model_type == 'proto':
                    loss = self.proto_forward(support_X, support_y, query_X, query_y)
                elif self.model_type == 'relation':
                    loss = self.relation_forward(support_X, support_y, query_X, query_y)
                else:  # maml
                    loss = self.maml_forward(support_X, support_y, query_X, query_y)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train, num_shots)
            
            # Store results
            training_history.append({
                'episode': episode,
                'loss': loss.item(),
                'train_metrics': train_metrics
            })
            
            # Print progress
            if episode % 10 == 0:
                print(f"Episode {episode}: Loss = {loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def proto_forward(self, 
                     support_X: torch.Tensor,
                     support_y: torch.Tensor,
                     query_X: torch.Tensor,
                     query_y: torch.Tensor) -> torch.Tensor:
        """Prototype network forward pass"""
        # Get embeddings
        support_embeddings = self.model.encoder(support_X)
        query_embeddings = self.model.encoder(query_X)
        
        # Calculate prototypes
        prototypes = self.calculate_prototypes(support_embeddings, support_y)
        
        # Calculate distances
        distances = self.calculate_distances(query_embeddings, prototypes)
        
        # Calculate loss
        return nn.CrossEntropyLoss()(distances, query_y)
        
    def relation_forward(self, 
                       support_X: torch.Tensor,
                       support_y: torch.Tensor,
                       query_X: torch.Tensor,
                       query_y: torch.Tensor) -> torch.Tensor:
        """Relation network forward pass"""
        # Get embeddings
        support_embeddings = self.model.encoder(support_X)
        query_embeddings = self.model.encoder(query_X)
        
        # Calculate relations
        relations = self.calculate_relations(support_embeddings, query_embeddings)
        
        # Calculate loss
        return nn.CrossEntropyLoss()(relations, query_y)
        
    def maml_forward(self, 
                    support_X: torch.Tensor,
                    support_y: torch.Tensor,
                    query_X: torch.Tensor,
                    query_y: torch.Tensor) -> torch.Tensor:
        """MAML forward pass"""
        # Create fast model
        fast_model = self.model.clone()
        
        # Inner loop
        inner_optimizer = optim.Adam(
            fast_model.parameters(),
            lr=self.config['inner_lr']
        )
        
        # Train fast model
        for _ in range(self.config['inner_steps']):
            outputs = fast_model(support_X)
            loss = nn.CrossEntropyLoss()(outputs, support_y)
            inner_optimizer.zero_grad()
            loss.backward()
            inner_optimizer.step()
        
        # Outer loop
        outputs = fast_model(query_X)
        return nn.CrossEntropyLoss()(outputs, query_y)
        
    def calculate_prototypes(self, 
                           embeddings: torch.Tensor,
                           labels: torch.Tensor) -> torch.Tensor:
        """Calculate prototypes"""
        unique_labels = torch.unique(labels)
        prototypes = []
        
        for label in unique_labels:
            class_embeddings = embeddings[labels == label]
            prototype = torch.mean(class_embeddings, dim=0)
            prototypes.append(prototype)
        
        return torch.stack(prototypes)
        
    def calculate_distances(self, 
                          embeddings: torch.Tensor,
                          prototypes: torch.Tensor) -> torch.Tensor:
        """Calculate distances to prototypes"""
        distances = []
        for prototype in prototypes:
            distance = torch.norm(embeddings - prototype, dim=1)
            distances.append(distance)
        
        return torch.stack(distances).T
        
    def calculate_relations(self, 
                          support_embeddings: torch.Tensor,
                          query_embeddings: torch.Tensor) -> torch.Tensor:
        """Calculate relations"""
        relations = []
        
        for query in query_embeddings:
            relation = self.model.relation_module(
                torch.cat([support_embeddings, query.unsqueeze(0).expand_as(support_embeddings)], dim=1)
            )
            relations.append(relation)
        
        return torch.stack(relations)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series,
                num_shots: int = 5) -> Dict[str, Any]:
        """Evaluate few-shot learning model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = FewShotLearningDataset(X, y, num_shots)
        loader = DataLoader(
            dataset,
            batch_size=1,
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for support_set, query_set in loader:
                support_X = support_set['X'].to(self.device)
                support_y = support_set['y'].to(self.device)
                query_X = query_set['X'].to(self.device)
                query_y = query_set['y'].to(self.device)
                
                # Make predictions
                if self.model_type == 'proto':
                    outputs = self.proto_predict(support_X, support_y, query_X)
                elif self.model_type == 'relation':
                    outputs = self.relation_predict(support_X, support_y, query_X)
                else:  # maml
                    outputs = self.maml_predict(support_X, support_y, query_X)
                
                _, predicted = outputs.max(1)
                
                all_preds.extend(predicted.cpu().numpy())
                all_labels.extend(query_y.cpu().numpy())
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(all_labels, all_preds),
            'precision': precision_score(all_labels, all_preds, average='weighted'),
            'recall': recall_score(all_labels, all_preds, average='weighted'),
            'f1_score': f1_score(all_labels, all_preds, average='weighted')
        }
        
    def proto_predict(self, 
                     support_X: torch.Tensor,
                     support_y: torch.Tensor,
                     query_X: torch.Tensor) -> torch.Tensor:
        """Prototype network prediction"""
        # Get embeddings
        support_embeddings = self.model.encoder(support_X)
        query_embeddings = self.model.encoder(query_X)
        
        # Calculate prototypes
        prototypes = self.calculate_prototypes(support_embeddings, support_y)
        
        # Calculate distances
        distances = self.calculate_distances(query_embeddings, prototypes)
        
        return distances
        
    def relation_predict(self, 
                       support_X: torch.Tensor,
                       support_y: torch.Tensor,
                       query_X: torch.Tensor) -> torch.Tensor:
        """Relation network prediction"""
        # Get embeddings
        support_embeddings = self.model.encoder(support_X)
        query_embeddings = self.model.encoder(query_X)
        
        # Calculate relations
        relations = self.calculate_relations(support_embeddings, query_embeddings)
        
        return relations
        
    def maml_predict(self, 
                    support_X: torch.Tensor,
                    support_y: torch.Tensor,
                    query_X: torch.Tensor) -> torch.Tensor:
        """MAML prediction"""
        # Create fast model
        fast_model = self.model.clone()
        
        # Inner loop
        inner_optimizer = optim.Adam(
            fast_model.parameters(),
            lr=self.config['inner_lr']
        )
        
        # Train fast model
        for _ in range(self.config['inner_steps']):
            outputs = fast_model(support_X)
            loss = nn.CrossEntropyLoss()(outputs, support_y)
            inner_optimizer.zero_grad()
            loss.backward()
            inner_optimizer.step()
        
        # Make predictions
        return fast_model(query_X)
        
    def visualize_episode(self, 
                        support_set: Dict[str, torch.Tensor],
                        query_set: Dict[str, torch.Tensor],
                        output_path: str = None) -> None:
        """Visualize few-shot episode"""
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot support set
        plt.scatter(
            support_set['X'][:, 0],
            support_set['X'][:, 1],
            c=support_set['y'],
            marker='o',
            label='Support Set'
        )
        
        # Plot query set
        plt.scatter(
            query_set['X'][:, 0],
            query_set['X'][:, 1],
            c=query_set['y'],
            marker='x',
            label='Query Set'
        )
        
        plt.title('Few-Shot Episode')
        plt.xlabel('Feature 1')
        plt.ylabel('Feature 2')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
