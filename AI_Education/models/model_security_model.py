import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from cryptography.fernet import Fernet
from hashlib import sha256, sha512
from base64 import urlsafe_b64encode
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelSecurityDataset(Dataset):
    """Dataset for model security"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelSecurityModel(BaseModel):
    """Base class for model security"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'classification'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        self.security_key = None
        self.security_metrics = []
        
    def create_security_key(self, 
                          length: int = 32) -> bytes:
        """Create security key"""
        self.security_key = Fernet.generate_key()
        return self.security_key
        
    def encrypt_model(self, 
                     model: nn.Module,
                     key: bytes = None) -> bytes:
        """Encrypt model"""
        if key is None:
            key = self.security_key
            
        # Convert model to bytes
        model_bytes = torch.save(model, BytesIO())
        
        # Create Fernet object
        fernet = Fernet(key)
        
        # Encrypt model
        encrypted_model = fernet.encrypt(model_bytes.getvalue())
        
        return encrypted_model
        
    def decrypt_model(self, 
                     encrypted_model: bytes,
                     key: bytes = None) -> nn.Module:
        """Decrypt model"""
        if key is None:
            key = self.security_key
            
        # Create Fernet object
        fernet = Fernet(key)
        
        # Decrypt model
        model_bytes = fernet.decrypt(encrypted_model)
        
        # Load model
        model = torch.load(BytesIO(model_bytes))
        
        return model
        
    def hash_model(self, 
                  model: nn.Module,
                  algorithm: str = 'sha256') -> str:
        """Hash model"""
        # Convert model to bytes
        model_bytes = torch.save(model, BytesIO())
        
        # Create hash
        if algorithm == 'sha256':
            hash_obj = sha256()
        else:  # sha512
            hash_obj = sha512()
            
        hash_obj.update(model_bytes.getvalue())
        return hash_obj.hexdigest()
        
    def verify_model_integrity(self, 
                              model: nn.Module,
                              expected_hash: str,
                              algorithm: str = 'sha256') -> bool:
        """Verify model integrity"""
        # Get current hash
        current_hash = self.hash_model(model, algorithm)
        
        # Compare hashes
        return current_hash == expected_hash
        
    def detect_model_tampering(self, 
                              model: nn.Module,
                              baseline_hash: str,
                              algorithm: str = 'sha256') -> Dict[str, Any]:
        """Detect model tampering"""
        # Get current hash
        current_hash = self.hash_model(model, algorithm)
        
        # Compare hashes
        tampered = current_hash != baseline_hash
        
        # Calculate parameter differences
        if tampered:
            parameter_diffs = self.calculate_parameter_differences(
                model,
                self.baseline_model
            )
        else:
            parameter_diffs = None
            
        return {
            'tampered': tampered,
            'current_hash': current_hash,
            'baseline_hash': baseline_hash,
            'parameter_differences': parameter_diffs
        }
        
    def calculate_parameter_differences(self, 
                                      model1: nn.Module,
                                      model2: nn.Module) -> Dict[str, float]:
        """Calculate parameter differences between models"""
        differences = {}
        
        for name, param1 in model1.named_parameters():
            param2 = model2.get_parameter(name)
            
            # Calculate L2 norm of difference
            diff = torch.norm(param1 - param2, p=2).item()
            differences[name] = diff
            
        return differences
        
    def protect_model(self, 
                     model: nn.Module,
                     protection_level: str = 'high') -> nn.Module:
        """Protect model"""
        if protection_level == 'high':
            # Add multiple layers of protection
            protected_model = self.add_multiple_protection_layers(model)
            
        elif protection_level == 'medium':
            # Add single layer of protection
            protected_model = self.add_single_protection_layer(model)
            
        else:  # low
            # Add basic protection
            protected_model = self.add_basic_protection(model)
            
        return protected_model
        
    def add_multiple_protection_layers(self, model: nn.Module) -> nn.Module:
        """Add multiple layers of protection"""
        # Add encryption
        encrypted_model = self.encrypt_model(model)
        
        # Add hashing
        model_hash = self.hash_model(model)
        
        # Add integrity check
        integrity_check = self.create_integrity_check(model)
        
        # Add watermark
        watermarked_model = self.add_watermark(model)
        
        return {
            'encrypted_model': encrypted_model,
            'model_hash': model_hash,
            'integrity_check': integrity_check,
            'watermarked_model': watermarked_model
        }
        
    def add_single_protection_layer(self, model: nn.Module) -> nn.Module:
        """Add single layer of protection"""
        # Add encryption
        encrypted_model = self.encrypt_model(model)
        
        # Add hashing
        model_hash = self.hash_model(model)
        
        return {
            'encrypted_model': encrypted_model,
            'model_hash': model_hash
        }
        
    def add_basic_protection(self, model: nn.Module) -> nn.Module:
        """Add basic protection"""
        # Add encryption
        encrypted_model = self.encrypt_model(model)
        
        return encrypted_model
        
    def create_integrity_check(self, model: nn.Module) -> Dict[str, Any]:
        """Create integrity check"""
        # Calculate parameter checksums
        checksums = {}
        for name, param in model.named_parameters():
            checksums[name] = self.calculate_checksum(param)
            
        # Create signature
        signature = self.create_signature(checksums)
        
        return {
            'checksums': checksums,
            'signature': signature
        }
        
    def calculate_checksum(self, tensor: torch.Tensor) -> str:
        """Calculate checksum for tensor"""
        # Convert tensor to bytes
        tensor_bytes = torch.save(tensor, BytesIO())
        
        # Create hash
        hash_obj = sha256()
        hash_obj.update(tensor_bytes.getvalue())
        
        return hash_obj.hexdigest()
        
    def create_signature(self, checksums: Dict[str, str]) -> str:
        """Create signature for checksums"""
        # Create message
        message = ''.join(checksums.values())
        
        # Create hash
        hash_obj = sha256()
        hash_obj.update(message.encode())
        
        return hash_obj.hexdigest()
        
    def add_watermark(self, model: nn.Module) -> nn.Module:
        """Add watermark to model"""
        # Create watermark
        watermark = self.create_watermark()
        
        # Add watermark to model
        watermarked_model = self.embed_watermark(model, watermark)
        
        return watermarked_model
        
    def create_watermark(self) -> bytes:
        """Create watermark"""
        # Create random watermark
        watermark = torch.randn(
            self.config['watermark_size'],
            dtype=torch.float32
        )
        
        # Convert to bytes
        watermark_bytes = torch.save(watermark, BytesIO())
        
        return watermark_bytes.getvalue()
        
    def embed_watermark(self, model: nn.Module, watermark: bytes) -> nn.Module:
        """Embed watermark in model"""
        # Convert watermark to tensor
        watermark_tensor = torch.load(BytesIO(watermark))
        
        # Embed watermark in model parameters
        for name, param in model.named_parameters():
            if 'weight' in name:
                # Calculate embedding position
                position = self.calculate_embedding_position(param)
                
                # Embed watermark
                param.data[position] = watermark_tensor
                
        return model
        
    def calculate_embedding_position(self, tensor: torch.Tensor) -> int:
        """Calculate position for watermark embedding"""
        # Calculate position based on tensor size
        position = hash(tensor.shape) % tensor.numel()
        
        return position
