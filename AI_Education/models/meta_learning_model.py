import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torchmeta.datasets import Omniglot, MiniImagenet
from torchmeta.transforms import ClassSplitter, Categorical, Rotation
from torchvision.transforms import Compose, Resize, ToTensor
from torchmeta.utils.data import BatchMetaDataLoader
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class MetaLearningModel(BaseModel):
    """Base class for meta-learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'maml'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create meta-learning model"""
        if self.model_type == 'maml':
            return MAMLModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        elif self.model_type == 'proto':
            return ProtoNet(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        else:  # relation
            return RelationNet(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train meta-learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create optimizer
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Create meta-dataset
        dataset = self.create_meta_dataset(X_train, y_train)
        
        # Create meta-dataloader
        dataloader = BatchMetaDataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=True,
            num_workers=self.config['num_workers']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on meta-batches
            for batch_idx, batch in enumerate(dataloader):
                train_inputs, train_targets = batch['train']
                train_inputs = train_inputs.to(self.device)
                train_targets = train_targets.to(self.device)
                
                test_inputs, test_targets = batch['test']
                test_inputs = test_inputs.to(self.device)
                test_targets = test_targets.to(self.device)
                
                # Meta-update
                meta_loss = self.meta_update(
                    train_inputs, train_targets,
                    test_inputs, test_targets
                )
                
                # Backward pass
                optimizer.zero_grad()
                meta_loss.backward()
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
                'meta_loss': meta_loss.item(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Meta Loss = {meta_loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def meta_update(self,
                   train_inputs: torch.Tensor,
                   train_targets: torch.Tensor,
                   test_inputs: torch.Tensor,
                   test_targets: torch.Tensor) -> torch.Tensor:
        """Perform meta-update"""
        if self.model_type == 'maml':
            return self.maml_update(
                train_inputs, train_targets,
                test_inputs, test_targets
            )
        elif self.model_type == 'proto':
            return self.proto_update(
                train_inputs, train_targets,
                test_inputs, test_targets
            )
        else:  # relation
            return self.relation_update(
                train_inputs, train_targets,
                test_inputs, test_targets
            )
        
    def maml_update(self,
                   train_inputs: torch.Tensor,
                   train_targets: torch.Tensor,
                   test_inputs: torch.Tensor,
                   test_targets: torch.Tensor) -> torch.Tensor:
        """MAML update"""
        # Create fast model
        fast_model = self.model.clone()
        
        # Inner loop
        inner_optimizer = optim.Adam(
            fast_model.parameters(),
            lr=self.config['inner_lr']
        )
        
        # Train fast model
        for _ in range(self.config['inner_steps']):
            outputs = fast_model(train_inputs)
            loss = nn.CrossEntropyLoss()(outputs, train_targets)
            inner_optimizer.zero_grad()
            loss.backward()
            inner_optimizer.step()
        
        # Outer loop
        outputs = fast_model(test_inputs)
        meta_loss = nn.CrossEntropyLoss()(outputs, test_targets)
        
        return meta_loss
        
    def proto_update(self,
                    train_inputs: torch.Tensor,
                    train_targets: torch.Tensor,
                    test_inputs: torch.Tensor,
                    test_targets: torch.Tensor) -> torch.Tensor:
        """ProtoNet update"""
        # Get prototypes
        prototypes = self.get_prototypes(train_inputs, train_targets)
        
        # Calculate distances
        distances = self.calculate_distances(test_inputs, prototypes)
        
        # Calculate loss
        meta_loss = nn.CrossEntropyLoss()(distances, test_targets)
        
        return meta_loss
        
    def relation_update(self,
                       train_inputs: torch.Tensor,
                       train_targets: torch.Tensor,
                       test_inputs: torch.Tensor,
                       test_targets: torch.Tensor) -> torch.Tensor:
        """RelationNet update"""
        # Get relations
        relations = self.get_relations(train_inputs, test_inputs)
        
        # Calculate loss
        meta_loss = nn.CrossEntropyLoss()(relations, test_targets)
        
        return meta_loss
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate meta-learning model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = self.create_meta_dataset(X, y)
        loader = BatchMetaDataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False,
            num_workers=self.config['num_workers']
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for batch in loader:
                train_inputs, train_targets = batch['train']
                test_inputs, test_targets = batch['test']
                
                # Make predictions
                outputs = self.model(test_inputs.to(self.device))
                _, predicted = outputs.max(1)
                
                all_preds.extend(predicted.cpu().numpy())
                all_labels.extend(test_targets.cpu().numpy())
        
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
        dataset = self.create_meta_dataset(X, np.zeros(len(X)))
        loader = BatchMetaDataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False,
            num_workers=self.config['num_workers']
        )
        
        # Predict
        all_preds = []
        
        with torch.no_grad():
            for batch in loader:
                train_inputs, train_targets = batch['train']
                test_inputs, test_targets = batch['test']
                
                # Make predictions
                outputs = self.model(test_inputs.to(self.device))
                _, predicted = outputs.max(1)
                all_preds.extend(predicted.cpu().numpy())
        
        return np.array(all_preds)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = self.create_meta_dataset(X, np.zeros(len(X)))
        loader = BatchMetaDataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False,
            num_workers=self.config['num_workers']
        )
        
        # Predict probabilities
        all_probs = []
        
        with torch.no_grad():
            for batch in loader:
                train_inputs, train_targets = batch['train']
                test_inputs, test_targets = batch['test']
                
                # Get probabilities
                outputs = self.model(test_inputs.to(self.device))
                probs = torch.softmax(outputs, dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def create_meta_dataset(self, 
                          X: pd.DataFrame,
                          y: pd.Series) -> Any:
        """Create meta-dataset"""
        if self.model_type == 'maml':
            return MAMLDataset(X, y)
        elif self.model_type == 'proto':
            return ProtoDataset(X, y)
        else:  # relation
            return RelationDataset(X, y)
        
    def get_prototypes(self, 
                      inputs: torch.Tensor,
                      targets: torch.Tensor) -> torch.Tensor:
        """Get prototypes"""
        # Get embeddings
        embeddings = self.model.encoder(inputs)
        
        # Get unique classes
        classes = torch.unique(targets)
        
        # Calculate prototypes
        prototypes = []
        for c in classes:
            class_embeddings = embeddings[targets == c]
            prototype = torch.mean(class_embeddings, dim=0)
            prototypes.append(prototype)
        
        return torch.stack(prototypes)
        
    def calculate_distances(self, 
                          inputs: torch.Tensor,
                          prototypes: torch.Tensor) -> torch.Tensor:
        """Calculate distances to prototypes"""
        # Get embeddings
        embeddings = self.model.encoder(inputs)
        
        # Calculate distances
        distances = []
        for prototype in prototypes:
            distance = torch.norm(embeddings - prototype, dim=1)
            distances.append(distance)
        
        return torch.stack(distances).T
        
    def get_relations(self, 
                     support_set: torch.Tensor,
                     query_set: torch.Tensor) -> torch.Tensor:
        """Get relations"""
        # Get embeddings
        support_embeddings = self.model.encoder(support_set)
        query_embeddings = self.model.encoder(query_set)
        
        # Get relations
        relations = []
        for query in query_embeddings:
            relation = self.model.relation_module(
                torch.cat([support_embeddings, query.unsqueeze(0).expand_as(support_embeddings)], dim=1)
            )
            relations.append(relation)
        
        return torch.stack(relations)
