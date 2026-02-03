import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
import torchvision.transforms as transforms
import torchvision.models as models
from torch.utils.data import Dataset, DataLoader
from PIL import Image
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ComputerVisionDataset(Dataset):
    """Custom dataset for computer vision"""
    def __init__(self, 
                data: pd.DataFrame,
                transform: Optional[transforms.Compose] = None):
        self.data = data
        self.transform = transform
        
    def __len__(self):
        return len(self.data)
        
    def __getitem__(self, idx):
        image_path = self.data.iloc[idx]['image_path']
        label = self.data.iloc[idx]['label']
        
        # Load and transform image
        image = Image.open(image_path)
        if self.transform:
            image = self.transform(image)
        
        return image, label

class ComputerVisionModel(BaseModel):
    """Base class for computer vision models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'resnet50'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.criterion = None
        self.optimizer = None
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self) -> nn.Module:
        """Create computer vision model"""
        if self.model_type == 'resnet50':
            model = models.resnet50(pretrained=True)
            num_features = model.fc.in_features
            model.fc = nn.Linear(num_features, self.config['num_classes'])
        elif self.model_type == 'mobilenet':
            model = models.mobilenet_v2(pretrained=True)
            num_features = model.classifier[1].in_features
            model.classifier[1] = nn.Linear(num_features, self.config['num_classes'])
        else:  # custom
            model = self.create_custom_model()
        
        return model.to(self.device)
        
    def create_custom_model(self) -> nn.Module:
        """Create custom computer vision model"""
        return nn.Sequential(
            nn.Conv2d(3, 32, kernel_size=3, padding=1),
            nn.ReLU(),
            nn.MaxPool2d(kernel_size=2, stride=2),
            nn.Conv2d(32, 64, kernel_size=3, padding=1),
            nn.ReLU(),
            nn.MaxPool2d(kernel_size=2, stride=2),
            nn.Flatten(),
            nn.Linear(64 * 56 * 56, 128),
            nn.ReLU(),
            nn.Linear(128, self.config['num_classes'])
        )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train computer vision model"""
        # Create datasets
        train_data = pd.concat([X_train, y_train], axis=1)
        train_dataset = ComputerVisionDataset(
            train_data,
            transform=transforms.Compose([
                transforms.Resize((224, 224)),
                transforms.RandomHorizontalFlip(),
                transforms.ToTensor(),
                transforms.Normalize(
                    mean=[0.485, 0.456, 0.406],
                    std=[0.229, 0.224, 0.225]
                )
            ])
        )
        
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True,
            num_workers=self.config['num_workers']
        )
        
        # Create model
        self.model = self.create_model()
        
        # Create loss and optimizer
        self.criterion = nn.CrossEntropyLoss()
        self.optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            running_loss = 0.0
            correct = 0
            total = 0
            
            for images, labels in train_loader:
                images, labels = images.to(self.device), labels.to(self.device)
                
                # Forward pass
                outputs = self.model(images)
                loss = self.criterion(outputs, labels)
                
                # Backward pass
                self.optimizer.zero_grad()
                loss.backward()
                self.optimizer.step()
                
                # Track statistics
                running_loss += loss.item()
                _, predicted = outputs.max(1)
                total += labels.size(0)
                correct += predicted.eq(labels).sum().item()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None and y_val is not None:
                val_metrics = self.evaluate(X_val, y_val)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': running_loss / len(train_loader),
                'accuracy': correct / total,
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {running_loss/len(train_loader):.4f}, Accuracy = {correct/total:.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        # Create dataset
        dataset = ComputerVisionDataset(
            X,
            transform=transforms.Compose([
                transforms.Resize((224, 224)),
                transforms.ToTensor(),
                transforms.Normalize(
                    mean=[0.485, 0.456, 0.406],
                    std=[0.229, 0.224, 0.225]
                )
            ])
        )
        
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            num_workers=self.config['num_workers']
        )
        
        predictions = []
        with torch.no_grad():
            for images in loader:
                images = images.to(self.device)
                outputs = self.model(images)
                _, predicted = outputs.max(1)
                predictions.extend(predicted.cpu().numpy())
        
        return np.array(predictions)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Create dataset
        dataset = ComputerVisionDataset(
            X,
            transform=transforms.Compose([
                transforms.Resize((224, 224)),
                transforms.ToTensor(),
                transforms.Normalize(
                    mean=[0.485, 0.456, 0.406],
                    std=[0.229, 0.224, 0.225]
                )
            ])
        )
        
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            num_workers=self.config['num_workers']
        )
        
        probabilities = []
        with torch.no_grad():
            for images in loader:
                images = images.to(self.device)
                outputs = self.model(images)
                probs = torch.softmax(outputs, dim=1)
                probabilities.extend(probs.cpu().numpy())
        
        return np.array(probabilities)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate computer vision model"""
        y_pred = self.predict(X)
        
        return {
            'accuracy': accuracy_score(y, y_pred),
            'precision': precision_score(y, y_pred, average='weighted'),
            'recall': recall_score(y, y_pred, average='weighted'),
            'f1_score': f1_score(y, y_pred, average='weighted'),
            'confusion_matrix': confusion_matrix(y, y_pred).tolist()
        }
        
    def visualize_predictions(self, 
                            X: pd.DataFrame,
                            y: pd.Series,
                            n: int = 5,
                            output_path: str = None) -> None:
        """Visualize model predictions"""
        # Get predictions and probabilities
        y_pred = self.predict(X)
        y_prob = self.predict_proba(X)
        
        # Get top predictions
        top_indices = np.argsort(y_prob.max(axis=1))[-n:]
        
        # Create plot
        fig, axes = plt.subplots(1, n, figsize=(15, 5))
        
        for i, idx in enumerate(top_indices):
            image = Image.open(X.iloc[idx]['image_path'])
            axes[i].imshow(image)
            axes[i].set_title(f"True: {y.iloc[idx]}\nPred: {y_pred[idx]}")
            axes[i].axis('off')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
