"""
Model configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class FaceRecognitionConfig:
    """Configuration for face recognition model"""
    model_name: str = "face_recognition"
    model_path: str = "models/face_recognition_model.h5"
    input_size: Tuple[int, int] = (160, 160)
    embedding_size: int = 128
    confidence_threshold: float = 0.95
    detection_threshold: float = 0.7
    max_faces: int = 10
    use_gpu: bool = True
    batch_size: int = 32
    preprocessing: str = "standardization"
    architecture: str = "inception_resnet_v1"
    dropout_rate: float = 0.2
    l2_regularization: float = 0.0001
    training_config: Optional[Dict] = None
    metrics: List[str] = ("accuracy", "precision", "recall", "f1_score")
    
    def validate(self) -> bool:
        """Validate face recognition configuration"""
        if self.confidence_threshold < 0 or self.confidence_threshold > 1:
            return False
        if self.detection_threshold < 0 or self.detection_threshold > 1:
            return False
        if self.max_faces <= 0:
            return False
        return True

@dataclass
class FaceDetectionConfig:
    """Configuration for face detection model"""
    model_name: str = "face_detection"
    model_path: str = "models/face_detection_model.h5"
    input_size: Tuple[int, int] = (300, 300)
    confidence_threshold: float = 0.7
    nms_threshold: float = 0.4
    max_detections: int = 20
    use_gpu: bool = True
    architecture: str = "ssd_mobilenet"
    num_classes: int = 2
    negative_ratio: float = 3.0
    alpha: float = 1.0
    postprocessing: str = "nms"
    max_size: int = 1024
    min_size: int = 300
    
    def validate(self) -> bool:
        """Validate face detection configuration"""
        if self.confidence_threshold < 0 or self.confidence_threshold > 1:
            return False
        if self.nms_threshold < 0 or self.nms_threshold > 1:
            return False
        if self.max_detections <= 0:
            return False
        return True

@dataclass
class FaceAlignmentConfig:
    """Configuration for face alignment"""
    landmarks_model: str = "models/landmarks_model.h5"
    landmarks_count: int = 68
    alignment_size: Tuple[int, int] = (160, 160)
    normalization: str = "minmax"
    use_gpu: bool = True
    batch_size: int = 16
    feature_extractor: str = "dlib"
    alignment_method: str = "similarity"
    
    def validate(self) -> bool:
        """Validate face alignment configuration"""
        if self.landmarks_count <= 0:
            return False
        if self.batch_size <= 0:
            return False
        return True

@dataclass
class FaceVerificationConfig:
    """Configuration for face verification"""
    threshold: float = 0.6
    verification_attempts: int = 3
    timeout: int = 5  # seconds
    retry_delay: int = 1  # seconds
    distance_metric: str = "euclidean"
    normalization: bool = True
    comparison_method: str = "cosine"
    anti_spoofing: bool = True
    
    def validate(self) -> bool:
        """Validate face verification configuration"""
        if self.threshold < 0 or self.threshold > 1:
            return False
        if self.verification_attempts <= 0:
            return False
        if self.timeout <= 0:
            return False
        return True

@dataclass
class ModelConfig:
    """Main model configuration"""
    face_recognition: FaceRecognitionConfig = FaceRecognitionConfig()
    face_detection: FaceDetectionConfig = FaceDetectionConfig()
    face_alignment: FaceAlignmentConfig = FaceAlignmentConfig()
    face_verification: FaceVerificationConfig = FaceVerificationConfig()
    model_directory: str = "models"
    log_directory: str = "logs"
    
    def validate(self) -> bool:
        """Validate entire configuration"""
        return (self.face_recognition.validate() and
                self.face_detection.validate() and
                self.face_alignment.validate() and
                self.face_verification.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "face_recognition": self.face_recognition.__dict__,
            "face_detection": self.face_detection.__dict__,
            "face_alignment": self.face_alignment.__dict__,
            "face_verification": self.face_verification.__dict__,
            "model_directory": self.model_directory,
            "log_directory": self.log_directory
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'ModelConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        face_recognition = FaceRecognitionConfig(**config_dict["face_recognition"])
        face_detection = FaceDetectionConfig(**config_dict["face_detection"])
        face_alignment = FaceAlignmentConfig(**config_dict["face_alignment"])
        face_verification = FaceVerificationConfig(**config_dict["face_verification"])
        
        return cls(
            face_recognition=face_recognition,
            face_detection=face_detection,
            face_alignment=face_alignment,
            face_verification=face_verification,
            model_directory=config_dict.get("model_directory", "models"),
            log_directory=config_dict.get("log_directory", "logs")
        )
    
    def update(self, updates: Dict[str, Any]) -> None:
        """Update configuration with new values"""
        for key, value in updates.items():
            if hasattr(self, key):
                setattr(self, key, value)
            else:
                raise AttributeError(f"Unknown configuration attribute: {key}")
    
    def create_directories(self) -> None:
        """Create required directories"""
        os.makedirs(self.model_directory, exist_ok=True)
        os.makedirs(self.log_directory, exist_ok=True)

# Default configuration instance
DEFAULT_CONFIG = ModelConfig()

# Predefined model architectures
SUPPORTED_ARCHITECTURES = {
    "face_recognition": ["inception_resnet_v1", "resnet50", "mobilefacenet", "arcface"],
    "face_detection": ["ssd_mobilenet", "yolov5", "retinanet", "mmdetection"],
    "face_alignment": ["pnp", "affine", "similarity", "dlib"],
    "feature_extractor": ["dlib", "mediapipe", "openface"]
}

# Configuration validation
def validate_config(config: ModelConfig) -> bool:
    """
    Validate model configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check model architecture support
    if config.face_recognition.architecture not in SUPPORTED_ARCHITECTURES["face_recognition"]:
        return False
    
    if config.face_detection.architecture not in SUPPORTED_ARCHITECTURES["face_detection"]:
        return False
    
    if config.face_alignment.alignment_method not in SUPPORTED_ARCHITECTURES["face_alignment"]:
        return False
    
    if config.face_alignment.feature_extractor not in SUPPORTED_ARCHITECTURES["feature_extractor"]:
        return False
    
    return True

# Configuration utilities
def get_default_config() -> ModelConfig:
    """Get default configuration instance"""
    return DEFAULT_CONFIG

def create_config_from_dict(config_dict: Dict[str, Any]) -> ModelConfig:
    """Create configuration from dictionary"""
    return ModelConfig.from_dict(config_dict)

def save_config(config: ModelConfig, file_path: str) -> None:
    """Save configuration to file"""
    config.to_json(file_path)
    config.create_directories()

def load_config(file_path: str) -> ModelConfig:
    """Load configuration from file"""
    config = ModelConfig.from_json(file_path)
    config.create_directories()
    return config

def get_model_path(config: ModelConfig, model_type: str) -> str:
    """Get model path for specific model type"""
    if model_type == "face_recognition":
        return os.path.join(config.model_directory, config.face_recognition.model_path)
    elif model_type == "face_detection":
        return os.path.join(config.model_directory, config.face_detection.model_path)
    elif model_type == "landmarks":
        return os.path.join(config.model_directory, config.face_alignment.landmarks_model)
    return ""

def get_log_path(config: ModelConfig, log_type: str) -> str:
    """Get log path for specific log type"""
    return os.path.join(config.log_directory, f"{log_type}_log.txt")

def validate_paths(config: ModelConfig) -> bool:
    """Validate all model and log paths"""
    paths = [
        config.model_directory,
        config.log_directory,
        get_model_path(config, "face_recognition"),
        get_model_path(config, "face_detection"),
        get_model_path(config, "landmarks")
    ]
    return all(os.path.exists(path) for path in paths)
