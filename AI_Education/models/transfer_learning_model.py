import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
import torchvision.models as models
from transformers import AutoTokenizer, AutoModel
from transformers import pipeline
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class TransferLearningModel(BaseModel):
    """Base class for transfer learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'resnet50'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.tokenizer = None
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create transfer learning model"""
        if self.model_type == 'resnet50':
            model = models.resnet50(pretrained=True)
            num_features = model.fc.in_features
            model.fc = nn.Linear(num_features, output_dim)
        elif self.model_type == 'bert':
            model = AutoModel.from_pretrained(self.config['pretrained_model'])
            self.tokenizer = AutoTokenizer.from_pretrained(self.config['pretrained_model'])
            model.classifier = nn.Linear(model.config.hidden_size, output_dim)
        else:  # custom
            model = self.create_custom_model(input_dim, output_dim)
        
        return model.to(self.device)
        
    def create_custom_model(self, 
                          input_dim: int,
                          output_dim: int) -> nn.Module:
        """Create custom transfer learning model"""
        return nn.Sequential(
            nn.Linear(input_dim, 1024),
            nn.ReLU(),
            nn.Dropout(0.5),
            nn.Linear(1024, 512),
            nn.ReLU(),
            nn.Dropout(0.5),
            nn.Linear(512, output_dim)
        )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train transfer learning model"""
        # Create model
        self.model = self.create_model(X_train.shape[1], len(np.unique(y_train)))
        
        # Freeze layers if specified
        if self.config['freeze_layers']:
            self.freeze_layers()
        
        # Create optimizer
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Create loss function
        criterion = nn.CrossEntropyLoss()
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Forward pass
            outputs = self.model(X_train.to(self.device))
            loss = criterion(outputs, y_train.to(self.device))
            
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
        
    def freeze_layers(self) -> None:
        """Freeze layers of the pre-trained model"""
        if self.model_type == 'resnet50':
            # Freeze all layers except the last one
            for param in self.model.parameters():
                param.requires_grad = False
            
            # Unfreeze the last layer
            for param in self.model.fc.parameters():
                param.requires_grad = True
        elif self.model_type == 'bert':
            # Freeze all layers except the last few
            for param in self.model.base_model.parameters():
                param.requires_grad = False
            
            # Unfreeze the last few layers
            for param in self.model.base_model.encoder.layer[-self.config['num_unfrozen_layers']:].parameters():
                param.requires_grad = True
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        if self.model_type == 'bert':
            # Tokenize input
            inputs = self.tokenizer(
                X[self.config['text_column']].tolist(),
                padding=True,
                truncation=True,
                return_tensors='pt'
            )
            
            # Move to device
            inputs = {k: v.to(self.device) for k, v in inputs.items()}
            
            # Get predictions
            with torch.no_grad():
                outputs = self.model(**inputs)
                _, predicted = outputs.max(1)
            
            return predicted.cpu().numpy()
        else:
            # Convert to tensor
            X = torch.FloatTensor(X.values).to(self.device)
            
            # Get predictions
            with torch.no_grad():
                outputs = self.model(X)
                _, predicted = outputs.max(1)
            
            return predicted.cpu().numpy()
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        if self.model_type == 'bert':
            # Tokenize input
            inputs = self.tokenizer(
                X[self.config['text_column']].tolist(),
                padding=True,
                truncation=True,
                return_tensors='pt'
            )
            
            # Move to device
            inputs = {k: v.to(self.device) for k, v in inputs.items()}
            
            # Get probabilities
            with torch.no_grad():
                outputs = self.model(**inputs)
                probs = torch.softmax(outputs, dim=1)
            
            return probs.cpu().numpy()
        else:
            # Convert to tensor
            X = torch.FloatTensor(X.values).to(self.device)
            
            # Get probabilities
            with torch.no_grad():
                outputs = self.model(X)
                probs = torch.softmax(outputs, dim=1)
            
            return probs.cpu().numpy()
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate transfer learning model"""
        y_pred = self.predict(X)
        
        return {
            'accuracy': accuracy_score(y, y_pred),
            'precision': precision_score(y, y_pred, average='weighted'),
            'recall': recall_score(y, y_pred, average='weighted'),
            'f1_score': f1_score(y, y_pred, average='weighted'),
            'confusion_matrix': confusion_matrix(y, y_pred).tolist()
        }
        
    def visualize_feature_importance(self, 
                                   X: pd.DataFrame,
                                   output_path: str = None) -> None:
        """Visualize feature importance"""
        if self.model_type == 'bert':
            # Create pipeline
            pipe = pipeline(
                'text-classification',
                model=self.model,
                tokenizer=self.tokenizer,
                return_all_scores=True
            )
            
            # Get feature importance
            importance = []
            for text in X[self.config['text_column']]:
                result = pipe(text)
                importance.append(result[0][0]['score'])
            
            # Create plot
            plt.figure(figsize=(10, 6))
            plt.bar(range(len(importance)), importance)
            plt.xlabel('Sample')
            plt.ylabel('Importance')
            plt.title('Feature Importance')
            
            if output_path:
                plt.savefig(output_path)
            else:
                plt.show()
        else:
            # Get feature importance from model weights
            importance = np.abs(self.model.fc.weight.data.cpu().numpy()).sum(axis=0)
            
            # Create plot
            plt.figure(figsize=(10, 6))
            plt.bar(range(len(importance)), importance)
            plt.xlabel('Feature')
            plt.ylabel('Importance')
            plt.title('Feature Importance')
            
            if output_path:
                plt.savefig(output_path)
            else:
                plt.show()
