"""
Model evaluation configuration for AI Face Recognition models
"""

from dataclasses import dataclass
from typing import Optional, List

@dataclass
class EvaluationConfig:
    """Base evaluation configuration"""
    batch_size: int = 32
    metrics: List[str] = ("accuracy", "precision", "recall", "f1_score")
    evaluation_split: float = 0.2
    shuffle: bool = True
    seed: int = 42
    
@dataclass
class FaceRecognitionEvaluationConfig(EvaluationConfig):
    """Face recognition model evaluation configuration"""
    threshold: float = 0.6
    num_pairs: int = 10000
    distance_metric: str = "euclidean"
    normalization: bool = True
    
@dataclass
class FaceDetectionEvaluationConfig(EvaluationConfig):
    """Face detection model evaluation configuration"""
    iou_threshold: float = 0.5
    confidence_threshold: float = 0.7
    nms_threshold: float = 0.4
    
@dataclass
class EvaluationConfigurations:
    """Container for all evaluation configurations"""
    face_recognition: FaceRecognitionEvaluationConfig = FaceRecognitionEvaluationConfig()
    face_detection: FaceDetectionEvaluationConfig = FaceDetectionEvaluationConfig()
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "face_recognition": self.face_recognition.__dict__,
            "face_detection": self.face_detection.__dict__
        }

# Default evaluation configuration instance
DEFAULT_EVALUATION_CONFIG = EvaluationConfigurations()
