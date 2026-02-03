"""
Training configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class OptimizerConfig:
    """Configuration for optimizer"""
    name: str = "adam"
    learning_rate: float = 0.001
    beta_1: float = 0.9
    beta_2: float = 0.999
    epsilon: float = 1e-7
    weight_decay: float = 0.0
    momentum: float = 0.9
    nesterov: bool = False
    
    def validate(self) -> bool:
        """Validate optimizer configuration"""
        if self.learning_rate <= 0:
            return False
        if self.beta_1 < 0 or self.beta_1 >= 1:
            return False
        if self.beta_2 < 0 or self.beta_2 >= 1:
            return False
        if self.epsilon <= 0:
            return False
        return True

@dataclass
class LearningRateScheduleConfig:
    """Configuration for learning rate schedule"""
    type: str = "reduce_on_plateau"
    factor: float = 0.1
    patience: int = 10
    min_lr: float = 1e-6
    cooldown: int = 0
    verbose: bool = True
    
    def validate(self) -> bool:
        """Validate learning rate schedule configuration"""
        if self.factor <= 0 or self.factor >= 1:
            return False
        if self.patience < 0:
            return False
        if self.min_lr <= 0:
            return False
        return True

@dataclass
class LossConfig:
    """Configuration for loss function"""
    name: str = "arcface"
    margin: float = 0.5
    scale: float = 64.0
    smooth_labels: bool = False
    label_smoothing: float = 0.1
    
    def validate(self) -> bool:
        """Validate loss configuration"""
        if self.margin <= 0:
            return False
        if self.scale <= 0:
            return False
        if self.label_smoothing < 0 or self.label_smoothing >= 1:
            return False
        return True

@dataclass
class MetricConfig:
    """Configuration for evaluation metrics"""
    metrics: List[str] = ("accuracy", "precision", "recall", "f1_score")
    threshold: float = 0.5
    top_k: int = 5
    
    def validate(self) -> bool:
        """Validate metric configuration"""
        if self.threshold < 0 or self.threshold > 1:
            return False
        if self.top_k <= 0:
            return False
        return True

@dataclass
class TrainingConfig:
    """Main training configuration"""
    epochs: int = 100
    batch_size: int = 32
    validation_split: float = 0.2
    early_stopping: bool = True
    patience: int = 15
    min_delta: float = 0.001
    restore_best_weights: bool = True
    checkpoint_dir: str = "checkpoints"
    tensorboard_dir: str = "logs/tensorboard"
    
    def validate(self) -> bool:
        """Validate training configuration"""
        if self.epochs <= 0:
            return False
        if self.batch_size <= 0:
            return False
        if self.validation_split < 0 or self.validation_split >= 1:
            return False
        if self.patience < 0:
            return False
        if self.min_delta <= 0:
            return False
        return True

@dataclass
class TrainingPipelineConfig:
    """Configuration for the entire training pipeline"""
    optimizer: OptimizerConfig = OptimizerConfig()
    learning_rate: LearningRateScheduleConfig = LearningRateScheduleConfig()
    loss: LossConfig = LossConfig()
    metrics: MetricConfig = MetricConfig()
    training: TrainingConfig = TrainingConfig()
    
    def validate(self) -> bool:
        """Validate entire training pipeline configuration"""
        return (self.optimizer.validate() and
                self.learning_rate.validate() and
                self.loss.validate() and
                self.metrics.validate() and
                self.training.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "optimizer": self.optimizer.__dict__,
            "learning_rate": self.learning_rate.__dict__,
            "loss": self.loss.__dict__,
            "metrics": self.metrics.__dict__,
            "training": self.training.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'TrainingPipelineConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        optimizer = OptimizerConfig(**config_dict["optimizer"])
        learning_rate = LearningRateScheduleConfig(**config_dict["learning_rate"])
        loss = LossConfig(**config_dict["loss"])
        metrics = MetricConfig(**config_dict["metrics"])
        training = TrainingConfig(**config_dict["training"])
        
        return cls(
            optimizer=optimizer,
            learning_rate=learning_rate,
            loss=loss,
            metrics=metrics,
            training=training
        )
    
    def create_directories(self) -> None:
        """Create required directories"""
        os.makedirs(self.training.checkpoint_dir, exist_ok=True)
        os.makedirs(self.training.tensorboard_dir, exist_ok=True)

# Default training configuration
DEFAULT_TRAINING_CONFIG = TrainingPipelineConfig()

# Supported optimizers and losses
SUPPORTED_OPTIMIZERS = {
    "adam": "Adam",
    "sgd": "Stochastic Gradient Descent",
    "rmsprop": "RMSprop",
    "adagrad": "Adagrad",
    "adadelta": "Adadelta"
}

SUPPORTED_LOSSES = {
    "arcface": "ArcFace",
    "softmax": "Softmax",
    "triplet": "Triplet Loss",
    "contrastive": "Contrastive Loss"
}

# Training utilities
def validate_config(config: TrainingPipelineConfig) -> bool:
    """
    Validate training configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check optimizer support
    if config.optimizer.name not in SUPPORTED_OPTIMIZERS:
        return False
    
    # Check loss support
    if config.loss.name not in SUPPORTED_LOSSES:
        return False
    
    return True

def get_checkpoint_path(config: TrainingPipelineConfig, epoch: int) -> str:
    """Get checkpoint path for specific epoch"""
    return os.path.join(config.training.checkpoint_dir, f"model_epoch_{epoch}.h5")

def get_tensorboard_path(config: TrainingPipelineConfig) -> str:
    """Get tensorboard log path"""
    return config.training.tensorboard_dir
