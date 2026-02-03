"""
Data configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class DatasetConfig:
    """Configuration for dataset"""
    name: str = "face_recognition_dataset"
    path: str = "data/dataset"
    format: str = "jpg"
    split_ratio: Tuple[float, float, float] = (0.7, 0.2, 0.1)  # train/val/test
    class_mode: str = "binary"
    shuffle: bool = True
    seed: int = 42
    
    def validate(self) -> bool:
        """Validate dataset configuration"""
        if not os.path.exists(self.path):
            return False
        if sum(self.split_ratio) != 1.0:
            return False
        return True

@dataclass
class DataAugmentationConfig:
    """Configuration for data augmentation"""
    rotation_range: float = 20
    width_shift_range: float = 0.2
    height_shift_range: float = 0.2
    shear_range: float = 0.2
    zoom_range: float = 0.2
    horizontal_flip: bool = True
    vertical_flip: bool = False
    brightness_range: Tuple[float, float] = (0.8, 1.2)
    channel_shift_range: float = 20.0
    fill_mode: str = "nearest"
    
    def validate(self) -> bool:
        """Validate data augmentation configuration"""
        if self.rotation_range < 0:
            return False
        if self.width_shift_range < 0 or self.height_shift_range < 0:
            return False
        if self.zoom_range < 0:
            return False
        return True

@dataclass
class DataLoaderConfig:
    """Configuration for data loading"""
    batch_size: int = 32
    num_workers: int = 4
    prefetch_factor: int = 2
    pin_memory: bool = True
    persistent_workers: bool = True
    timeout: float = 300.0
    
    def validate(self) -> bool:
        """Validate data loader configuration"""
        if self.batch_size <= 0:
            return False
        if self.num_workers < 0:
            return False
        if self.prefetch_factor < 0:
            return False
        return True

@dataclass
class DataPreprocessingConfig:
    """Configuration for data preprocessing"""
    resize: Tuple[int, int] = (160, 160)
    normalize: bool = True
    mean: Tuple[float, float, float] = (0.485, 0.456, 0.406)
    std: Tuple[float, float, float] = (0.229, 0.224, 0.225)
    grayscale: bool = False
    to_tensor: bool = True
    
    def validate(self) -> bool:
        """Validate data preprocessing configuration"""
        if len(self.mean) != 3 or len(self.std) != 3:
            return False
        if any(x < 0 or x > 1 for x in self.mean):
            return False
        if any(x <= 0 for x in self.std):
            return False
        return True

@dataclass
class DataConfig:
    """Main data configuration"""
    dataset: DatasetConfig = DatasetConfig()
    augmentation: DataAugmentationConfig = DataAugmentationConfig()
    loader: DataLoaderConfig = DataLoaderConfig()
    preprocessing: DataPreprocessingConfig = DataPreprocessingConfig()
    cache_directory: str = "data/cache"
    
    def validate(self) -> bool:
        """Validate entire data configuration"""
        return (self.dataset.validate() and
                self.augmentation.validate() and
                self.loader.validate() and
                self.preprocessing.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "dataset": self.dataset.__dict__,
            "augmentation": self.augmentation.__dict__,
            "loader": self.loader.__dict__,
            "preprocessing": self.preprocessing.__dict__,
            "cache_directory": self.cache_directory
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'DataConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        dataset = DatasetConfig(**config_dict["dataset"])
        augmentation = DataAugmentationConfig(**config_dict["augmentation"])
        loader = DataLoaderConfig(**config_dict["loader"])
        preprocessing = DataPreprocessingConfig(**config_dict["preprocessing"])
        
        return cls(
            dataset=dataset,
            augmentation=augmentation,
            loader=loader,
            preprocessing=preprocessing,
            cache_directory=config_dict.get("cache_directory", "data/cache")
        )
    
    def create_directories(self) -> None:
        """Create required directories"""
        os.makedirs(self.dataset.path, exist_ok=True)
        os.makedirs(self.cache_directory, exist_ok=True)

# Default data configuration
DEFAULT_DATA_CONFIG = DataConfig()

# Supported data formats
SUPPORTED_FORMATS = {
    "image": ["jpg", "jpeg", "png", "bmp", "tiff"],
    "video": ["mp4", "avi", "mov", "wmv"],
    "annotation": ["json", "xml", "yaml", "txt"]
}

# Data validation utilities
def validate_config(config: DataConfig) -> bool:
    """
    Validate data configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check data format support
    if config.dataset.format not in SUPPORTED_FORMATS["image"]:
        return False
    
    return True

def get_dataset_path(config: DataConfig, split: str) -> str:
    """Get dataset path for specific split"""
    if split not in ["train", "val", "test"]:
        raise ValueError(f"Invalid split: {split}")
    return os.path.join(config.dataset.path, split)

def get_cache_path(config: DataConfig, cache_type: str) -> str:
    """Get cache path for specific cache type"""
    return os.path.join(config.cache_directory, f"{cache_type}_cache")
