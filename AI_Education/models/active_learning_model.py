import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import RandomForestClassifier
from sklearn.svm import SVC
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ActiveLearningDataset(Dataset):
    """Dataset for active learning"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ActiveLearningModel(BaseModel):
    """Base class for active learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'uncertainty'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> Any:
        """Create active learning model"""
        if self.model_type == 'uncertainty':
            return UncertaintyModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        elif self.model_type == 'query_by_committee':
            return QueryByCommittee(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim,
                num_models=self.config['num_models']
            )
        else:  # cost_effective
            return CostEffectiveModel(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_pool: pd.DataFrame,
             num_queries: int = 10,
             batch_size: int = 10) -> Dict[str, Any]:
        """Train active learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        X_pool = self.scaler.transform(X_pool)
        
        # Create model
        self.model = self.create_model(
            X_train.shape[1],
            len(np.unique(y_train))
        )
        
        # Training history
        training_history = []
        
        # Active learning loop
        for query_idx in range(num_queries):
            # Train on current labeled data
            self.model.train(X_train, y_train)
            
            # Select samples to label
            selected_indices = self.select_samples(X_pool, batch_size)
            
            # Add selected samples to training data
            X_train = np.concatenate([X_train, X_pool[selected_indices]])
            y_train = pd.concat([y_train, y_pool[selected_indices]])
            
            # Remove selected samples from pool
            X_pool = np.delete(X_pool, selected_indices, axis=0)
            y_pool = y_pool.drop(selected_indices)
            
            # Calculate metrics
            metrics = self.evaluate(X_train, y_train)
            
            # Store results
            training_history.append({
                'query': query_idx,
                'selected_indices': selected_indices,
                'metrics': metrics,
                'pool_size': len(X_pool)
            })
            
            # Print progress
            print(f"Query {query_idx}: Pool Size = {len(X_pool)}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def select_samples(self, X: np.ndarray, batch_size: int) -> List[int]:
        """Select samples for labeling"""
        if self.model_type == 'uncertainty':
            return self.uncertainty_sampling(X, batch_size)
        elif self.model_type == 'query_by_committee':
            return self.query_by_committee(X, batch_size)
        else:  # cost_effective
            return self.cost_effective_sampling(X, batch_size)
        
    def uncertainty_sampling(self, X: np.ndarray, batch_size: int) -> List[int]:
        """Uncertainty sampling"""
        # Get probabilities
        probs = self.predict_proba(X)
        
        # Calculate uncertainty
        entropy = -np.sum(probs * np.log(probs + 1e-10), axis=1)
        
        # Select samples with highest uncertainty
        return np.argsort(entropy)[-batch_size:]
        
    def query_by_committee(self, X: np.ndarray, batch_size: int) -> List[int]:
        """Query by committee"""
        # Get predictions from committee
        committee_preds = []
        for model in self.model.committee:
            preds = model.predict(X)
            committee_preds.append(preds)
        
        # Calculate disagreement
        disagreement = np.zeros(len(X))
        for i in range(len(X)):
            votes = np.array([preds[i] for preds in committee_preds])
            disagreement[i] = 1 - np.mean(votes == votes[0])
        
        # Select samples with highest disagreement
        return np.argsort(disagreement)[-batch_size:]
        
    def cost_effective_sampling(self, X: np.ndarray, batch_size: int) -> List[int]:
        """Cost-effective sampling"""
        # Get probabilities
        probs = self.predict_proba(X)
        
        # Calculate uncertainty
        entropy = -np.sum(probs * np.log(probs + 1e-10), axis=1)
        
        # Calculate cost
        cost = np.linalg.norm(X, axis=1)
        
        # Calculate score
        score = entropy / (cost + 1e-10)
        
        # Select samples with highest score
        return np.argsort(score)[-batch_size:]
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate active learning model"""
        # Scale features
        X = self.scaler.transform(X)
        
        # Make predictions
        y_pred = self.predict(X)
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(y, y_pred),
            'precision': precision_score(y, y_pred, average='weighted'),
            'recall': recall_score(y, y_pred, average='weighted'),
            'f1_score': f1_score(y, y_pred, average='weighted')
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        # Scale features
        X = self.scaler.transform(X)
        
        return self.model.predict(X)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        # Scale features
        X = self.scaler.transform(X)
        
        return self.model.predict_proba(X)
        
    def visualize_sampling_history(self, 
                                 output_path: str = None) -> None:
        """Visualize sampling history"""
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot accuracy
        accuracies = [h['metrics']['accuracy'] for h in self.training_history]
        plt.plot(range(len(accuracies)), accuracies, label='Accuracy')
        
        # Plot pool size
        pool_sizes = [h['pool_size'] for h in self.training_history]
        plt.plot(range(len(pool_sizes)), pool_sizes, label='Pool Size')
        
        plt.title('Active Learning Progress')
        plt.xlabel('Query')
        plt.ylabel('Value')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def analyze_sample_selection(self, 
                               X: pd.DataFrame,
                               y: pd.Series,
                               output_path: str = None) -> None:
        """Analyze sample selection"""
        # Get selected indices
        selected_indices = []
        for history in self.training_history:
            selected_indices.extend(history['selected_indices'])
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot selected samples
        plt.scatter(range(len(X)), y, label='All Samples')
        plt.scatter(selected_indices, y.iloc[selected_indices],
                   color='red', label='Selected Samples')
        
        plt.title('Sample Selection Analysis')
        plt.xlabel('Sample Index')
        plt.ylabel('Target')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
