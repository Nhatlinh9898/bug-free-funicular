import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelCompressionDataset(Dataset):
    """Dataset for model compression"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelCompressionModel(BaseModel):
    """Base class for model compression"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'pruning'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_original_model(self, 
                            input_dim: int,
                            output_dim: int) -> nn.Module:
        """Create original model to be compressed"""
        return nn.Sequential(
            nn.Linear(input_dim, 512),
            nn.ReLU(),
            nn.Linear(512, 256),
            nn.ReLU(),
            nn.Linear(256, output_dim)
        )
        
    def create_pruned_model(self, 
                           original_model: nn.Module,
                           pruning_ratio: float = 0.5) -> nn.Module:
        """Create pruned model"""
        pruned_model = nn.Sequential()
        
        for name, module in original_model.named_modules():
            if isinstance(module, nn.Linear):
                # Prune weights
                weight = module.weight.data
                bias = module.bias.data
                
                # Calculate threshold
                threshold = torch.abs(weight).mean() * pruning_ratio
                
                # Create mask
                mask = torch.abs(weight) > threshold
                
                # Apply mask
                pruned_weight = weight * mask
                pruned_bias = bias * mask.sum(dim=1)
                
                # Create new layer
                pruned_layer = nn.Linear(
                    in_features=pruned_weight.shape[1],
                    out_features=pruned_weight.shape[0]
                )
                pruned_layer.weight.data = pruned_weight
                pruned_layer.bias.data = pruned_bias
                
                pruned_model.add_module(name, pruned_layer)
            else:
                pruned_model.add_module(name, module)
        
        return pruned_model
        
    def create_quantized_model(self, 
                             original_model: nn.Module,
                             quantize_bits: int = 8) -> nn.Module:
        """Create quantized model"""
        quantized_model = nn.Sequential()
        
        for name, module in original_model.named_modules():
            if isinstance(module, nn.Linear):
                # Quantize weights
                weight = module.weight.data
                bias = module.bias.data
                
                # Calculate quantization scale
                scale = (weight.max() - weight.min()) / (2 ** quantize_bits - 1)
                
                # Quantize weights
                quantized_weight = torch.round(weight / scale)
                quantized_bias = torch.round(bias / scale)
                
                # Create new layer
                quantized_layer = nn.Linear(
                    in_features=quantized_weight.shape[1],
                    out_features=quantized_weight.shape[0]
                )
                quantized_layer.weight.data = quantized_weight * scale
                quantized_layer.bias.data = quantized_bias * scale
                
                quantized_model.add_module(name, quantized_layer)
            else:
                quantized_model.add_module(name, module)
        
        return quantized_model
        
    def create_distilled_model(self, 
                             original_model: nn.Module,
                             temperature: float = 2.0) -> nn.Module:
        """Create distilled model"""
        distilled_model = nn.Sequential(
            nn.Linear(original_model[0].in_features, 128),
            nn.ReLU(),
            nn.Linear(128, original_model[-1].out_features)
        )
        
        return distilled_model
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train compressed model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create original model
        original_model = self.create_original_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create compressed model
        if self.model_type == 'pruning':
            self.model = self.create_pruned_model(original_model)
        elif self.model_type == 'quantization':
            self.model = self.create_quantized_model(original_model)
        else:  # distillation
            self.model = self.create_distilled_model(original_model)
        
        # Create dataset
        train_dataset = ModelCompressionDataset(X_train, y_train)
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
            for X_batch, y_batch in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = self.model(X_batch)
                
                # Calculate loss
                if self.model_type == 'distillation':
                    # Get teacher predictions
                    with torch.no_grad():
                        teacher_outputs = original_model(X_batch)
                    
                    # Calculate knowledge distillation loss
                    loss = self.calculate_kd_loss(outputs, teacher_outputs)
                else:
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
            
            # Calculate compression metrics
            compression_metrics = self.calculate_compression_metrics(original_model)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': loss.item(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics,
                'compression_metrics': compression_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {loss.item():.4f}, Compression Ratio = {compression_metrics['compression_ratio']:.2f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def calculate_kd_loss(self, 
                         student_outputs: torch.Tensor,
                         teacher_outputs: torch.Tensor,
                         temperature: float = 2.0) -> torch.Tensor:
        """Calculate knowledge distillation loss"""
        student_soft = nn.functional.log_softmax(student_outputs / temperature, dim=1)
        teacher_soft = nn.functional.softmax(teacher_outputs / temperature, dim=1)
        
        return nn.KLDivLoss(reduction='batchmean')(student_soft, teacher_soft)
        
    def calculate_compression_metrics(self, original_model: nn.Module) -> Dict[str, Any]:
        """Calculate compression metrics"""
        # Calculate parameter count
        original_params = sum(p.numel() for p in original_model.parameters())
        compressed_params = sum(p.numel() for p in self.model.parameters())
        
        # Calculate compression ratio
        compression_ratio = original_params / compressed_params
        
        # Calculate sparsity
        sparsity = 0
        for p in self.model.parameters():
            sparsity += (p == 0).sum().item() / p.numel()
        sparsity /= len(list(self.model.parameters()))
        
        return {
            'compression_ratio': compression_ratio,
            'sparsity': sparsity,
            'original_params': original_params,
            'compressed_params': compressed_params
        }
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate compressed model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = ModelCompressionDataset(X, y)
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
        
    def visualize_compression(self, 
                            original_model: nn.Module,
                            output_path: str = None) -> None:
        """Visualize model compression"""
        # Calculate layer-wise compression
        original_sizes = []
        compressed_sizes = []
        layer_names = []
        
        for name, module in original_model.named_modules():
            if isinstance(module, nn.Linear):
                original_sizes.append(module.weight.numel())
                compressed_sizes.append(self.model[name].weight.numel())
                layer_names.append(name)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot original vs compressed sizes
        plt.bar(layer_names, original_sizes, alpha=0.5, label='Original')
        plt.bar(layer_names, compressed_sizes, alpha=0.5, label='Compressed')
        
        plt.title('Model Compression')
        plt.xlabel('Layer')
        plt.ylabel('Number of Parameters')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
