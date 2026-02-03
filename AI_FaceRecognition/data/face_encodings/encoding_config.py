"""
Face encoding configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class EncodingFormatConfig:
    """Configuration for encoding format"""
    version: str = "1.0"
    encoding_type: str = "float32"
    compression: bool = True
    compression_level: int = 6
    encryption: bool = False
    
    def validate(self) -> bool:
        """Validate encoding format configuration"""
        if self.compression_level < 0 or self.compression_level > 9:
            return False
        return True

@dataclass
class StorageConfig:
    """Configuration for storage"""
    directory: str = "face_encodings"
    max_size: int = 1000000  # Maximum number of encodings
    cleanup_threshold: float = 0.8  # Cleanup when usage exceeds this percentage
    backup_interval: int = 24  # hours
    backup_retention: int = 7  # days
    
    def validate(self) -> bool:
        """Validate storage configuration"""
        if self.max_size <= 0:
            return False
        if self.cleanup_threshold <= 0 or self.cleanup_threshold >= 1:
            return False
        if self.backup_interval <= 0:
            return False
        if self.backup_retention <= 0:
            return False
        return True

@dataclass
class IndexConfig:
    """Configuration for encoding index"""
    index_type: str = "faiss"
    metric: str = "euclidean"
    nlist: int = 100  # Number of clusters
    nprobe: int = 10  # Number of clusters to search
    dimension: int = 128  # Encoding dimension
    
    def validate(self) -> bool:
        """Validate index configuration"""
        if self.nlist <= 0:
            return False
        if self.nprobe <= 0:
            return False
        if self.dimension <= 0:
            return False
        return True

@dataclass
class MetadataConfig:
    """Configuration for encoding metadata"""
    fields: List[str] = ("user_id", "timestamp", "source", "confidence")
    required_fields: List[str] = ("user_id", "timestamp")
    max_age: int = 365  # days
    update_interval: int = 24  # hours
    
    def validate(self) -> bool:
        """Validate metadata configuration"""
        if self.max_age <= 0:
            return False
        if self.update_interval <= 0:
            return False
        return True

@dataclass
class FaceEncodingConfig:
    """Main face encoding configuration"""
    format: EncodingFormatConfig = EncodingFormatConfig()
    storage: StorageConfig = StorageConfig()
    index: IndexConfig = IndexConfig()
    metadata: MetadataConfig = MetadataConfig()
    
    def validate(self) -> bool:
        """Validate entire face encoding configuration"""
        return (self.format.validate() and
                self.storage.validate() and
                self.index.validate() and
                self.metadata.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "format": self.format.__dict__,
            "storage": self.storage.__dict__,
            "index": self.index.__dict__,
            "metadata": self.metadata.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'FaceEncodingConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        format = EncodingFormatConfig(**config_dict["format"])
        storage = StorageConfig(**config_dict["storage"])
        index = IndexConfig(**config_dict["index"])
        metadata = MetadataConfig(**config_dict["metadata"])
        
        return cls(
            format=format,
            storage=storage,
            index=index,
            metadata=metadata
        )

# Default face encoding configuration
DEFAULT_ENCODING_CONFIG = FaceEncodingConfig()

# Supported encoding types
SUPPORTED_ENCODING_TYPES = {
    "float32": "32-bit floating point",
    "float16": "16-bit floating point",
    "int8": "8-bit integer"
}

# Supported index types
SUPPORTED_INDEX_TYPES = {
    "faiss": "FAISS",
    "annoy": "Annoy",
    "hnsw": "HNSW"
}

# Supported metrics
SUPPORTED_METRICS = {
    "euclidean": "Euclidean distance",
    "cosine": "Cosine similarity",
    "manhattan": "Manhattan distance"
}

# Configuration validation utilities
def validate_config(config: FaceEncodingConfig) -> bool:
    """
    Validate face encoding configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check encoding type support
    if config.format.encoding_type not in SUPPORTED_ENCODING_TYPES:
        return False
    
    # Check index type support
    if config.index.index_type not in SUPPORTED_INDEX_TYPES:
        return False
    
    # Check metric support
    if config.index.metric not in SUPPORTED_METRICS:
        return False
    
    return True

def get_encoding_path(config: FaceEncodingConfig, user_id: str) -> str:
    """Get path for specific user's encoding"""
    return os.path.join(config.storage.directory, f"{user_id}.encoding")

def get_backup_path(config: FaceEncodingConfig, timestamp: str) -> str:
    """Get backup path for specific timestamp"""
    return os.path.join(config.storage.directory, "backups", f"backup_{timestamp}.tar.gz")
