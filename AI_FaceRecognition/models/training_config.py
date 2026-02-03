"""
Training configuration for AI Face Recognition models
"""

from dataclasses import dataclass
from typing import Optional, List

@dataclass
class TrainingConfig:
    """Base training configuration"""
    epochs: int = 100
    batch_size: int = 32
    learning_rate: float = 0.001
    validation_split: float = 0.2
    patience: int = 10
    min_delta: float = 0.001
    save_best_only: bool = True
    save_weights_only: bool = False
    monitor_metric: str = "val_loss"
    mode: str = "min"

@dataclass
class FaceRecognitionTrainingConfig(TrainingConfig):
    """Face recognition model training configuration"""
    model_architecture: str = "inception_resnet_v1"
    loss_function: str = "triplet_loss"
    margin: float = 0.2
    embedding_size: int = 128
    dropout_rate: float = 0.2
    l2_regularization: float = 0.0001
    
    def __post_init__(self):
        self.model_name = f"face_recognition_{self.model_architecture}"
        self.model_path = f"models/{self.model_name}.h5"

@dataclass
class FaceDetectionTrainingConfig(TrainingConfig):
    """Face detection model training configuration"""
    model_architecture: str = "ssd_mobilenet"
    loss_function: str = "multibox_loss"
    num_classes: int = 2
    negative_ratio: float = 3.0
    alpha: float = 1.0
    
    def __post_init__(self):
        self.model_name = f"face_detection_{self.model_architecture}"
        self.model_path = f"models/{self.model_name}.h5"

@dataclass
class TrainingConfigurations:
    """Container for all training configurations"""
    face_recognition: FaceRecognitionTrainingConfig = FaceRecognitionTrainingConfig()
    face_detection: FaceDetectionTrainingConfig = FaceDetectionTrainingConfig()
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "face_recognition": self.face_recognition.__dict__,
            "face_detection": self.face_detection.__dict__
        }

# Default training configuration instance
DEFAULT_TRAINING_CONFIG = TrainingConfigurations()
