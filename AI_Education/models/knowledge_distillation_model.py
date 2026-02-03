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

class KnowledgeDistillationDataset(Dataset):
    """Dataset for knowledge distillation"""
    def __init__(self, X: np.ndarray, y: np.ndarray, teacher_preds: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        self.teacher_preds = torch.FloatTensor(teacher_preds)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx], self.teacher_preds[idx]

class KnowledgeDistillationModel(BaseModel):
    """Base class for knowledge distillation models"""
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
        
    def create_teacher_model(self, 
                           input_dim: int,
                           output_dim: int) -> nn.Module:
        """Create teacher model"""
        return nn.Sequential(
            nn.Linear(input_dim, 512),
            nn.ReLU(),
            nn.Linear(512, 256),
            nn.ReLU(),
            nn.Linear(256, output_dim)
        )
        
    def create_student_model(self, 
                           input_dim: int,
                           output_dim: int) -> nn.Module:
        """Create student model"""
        return nn.Sequential(
            nn.Linear(input_dim, 128),
            nn.ReLU(),
            nn.Linear(128, 64),
            nn.ReLU(),
            nn.Linear(64, output_dim)
        )
        
    def train_teacher(self, 
                     X_train: pd.DataFrame, 
                     y_train: pd.Series) -> Dict[str, Any]:
        """Train teacher model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create teacher model
        teacher_model = self.create_teacher_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create dataset
        train_dataset = KnowledgeDistillationDataset(
            X_train, y_train, np.zeros((len(X_train), len(np.unique(y_train))))
        )
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Create optimizer
        optimizer = optim.Adam(
            teacher_model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            teacher_model.train()
            
            # Train on batches
            for X_batch, y_batch, _ in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = teacher_model(X_batch)
                loss = nn.CrossEntropyLoss()(outputs, y_batch)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train, teacher_model)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': loss.item(),
                'train_metrics': train_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Teacher Epoch {epoch}: Loss = {loss.item():.4f}")
        
        return {
            'training_history': training_history,
            'teacher_model': teacher_model,
            'timestamp': datetime.now().isoformat()
        }
        
    def train_student(self, 
                     X_train: pd.DataFrame, 
                     y_train: pd.Series,
                     teacher_preds: np.ndarray) -> Dict[str, Any]:
        """Train student model with knowledge distillation"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create student model
        self.model = self.create_student_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create dataset
        train_dataset = KnowledgeDistillationDataset(X_train, y_train, teacher_preds)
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
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on batches
            for X_batch, y_batch, teacher_batch in train_loader:
                X_batch, y_batch, teacher_batch = X_batch.to(self.device), y_batch.to(self.device), teacher_batch.to(self.device)
                
                # Forward pass
                student_outputs = self.model(X_batch)
                
                # Calculate losses
                ce_loss = nn.CrossEntropyLoss()(student_outputs, y_batch)
                kd_loss = self.calculate_kd_loss(student_outputs, teacher_batch)
                
                # Combine losses
                loss = (1 - self.config['alpha']) * ce_loss + self.config['alpha'] * kd_loss
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': loss.item(),
                'ce_loss': ce_loss.item(),
                'kd_loss': kd_loss.item(),
                'train_metrics': train_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Student Epoch {epoch}: Loss = {loss.item():.4f}, KD Loss = {kd_loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def calculate_kd_loss(self, 
                         student_outputs: torch.Tensor,
                         teacher_outputs: torch.Tensor) -> torch.Tensor:
        """Calculate knowledge distillation loss"""
        # Apply temperature scaling
        student_soft = nn.functional.log_softmax(student_outputs / self.config['temperature'], dim=1)
        teacher_soft = nn.functional.softmax(teacher_outputs / self.config['temperature'], dim=1)
        
        # Calculate KL divergence
        return nn.KLDivLoss(reduction='batchmean')(student_soft, teacher_soft)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series,
                model: Optional[nn.Module] = None) -> Dict[str, Any]:
        """Evaluate model"""
        if model is None:
            model = self.model
        
        model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = KnowledgeDistillationDataset(X, y, np.zeros((len(X), len(np.unique(y)))))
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
                outputs = model(X_batch)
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
        dataset = KnowledgeDistillationDataset(X, np.zeros(len(X)), np.zeros((len(X), len(np.unique(y)))))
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
                _, predicted = outputs.max(1)
                all_preds.extend(predicted.cpu().numpy())
        
        return np.array(all_preds)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = KnowledgeDistillationDataset(X, np.zeros(len(X)), np.zeros((len(X), len(np.unique(y)))))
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
                probs = torch.softmax(outputs, dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def visualize_knowledge_transfer(self, 
                                    X: pd.DataFrame,
                                    teacher_preds: np.ndarray,
                                    student_preds: np.ndarray,
                                    output_path: str = None) -> None:
        """Visualize knowledge transfer"""
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot teacher predictions
        plt.plot(teacher_preds, label='Teacher')
        
        # Plot student predictions
        plt.plot(student_preds, label='Student')
        
        plt.title('Knowledge Transfer')
        plt.xlabel('Sample')
        plt.ylabel('Prediction')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
