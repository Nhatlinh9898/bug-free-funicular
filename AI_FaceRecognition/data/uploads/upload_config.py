"""
Upload configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class UploadLimitsConfig:
    """Configuration for upload limits"""
    max_file_size: int = 10 * 1024 * 1024  # 10MB
    max_request_size: int = 50 * 1024 * 1024  # 50MB
    max_files_per_request: int = 10
    max_concurrent_uploads: int = 5
    timeout: int = 300  # seconds
    
    def validate(self) -> bool:
        """Validate upload limits configuration"""
        if self.max_file_size <= 0:
            return False
        if self.max_request_size <= 0:
            return False
        if self.max_files_per_request <= 0:
            return False
        if self.max_concurrent_uploads <= 0:
            return False
        if self.timeout <= 0:
            return False
        return True

@dataclass
class UploadSecurityConfig:
    """Configuration for upload security"""
    allowed_extensions: List[str] = ("jpg", "jpeg", "png", "gif", "bmp", "tiff")
    antivirus_scan: bool = True
    malware_scan: bool = True
    max_file_age: int = 30  # days
    encryption: bool = True
    
    def validate(self) -> bool:
        """Validate upload security configuration"""
        if self.max_file_age <= 0:
            return False
        return True

@dataclass
class UploadStorageConfig:
    """Configuration for upload storage"""
    base_directory: str = "uploads"
    temp_directory: str = "temp"
    permanent_directory: str = "permanent"
    max_storage: int = 100 * 1024 * 1024 * 1024  # 100GB
    cleanup_threshold: float = 0.8
    cleanup_interval: int = 24  # hours
    
    def validate(self) -> bool:
        """Validate upload storage configuration"""
        if self.max_storage <= 0:
            return False
        if self.cleanup_threshold <= 0 or self.cleanup_threshold >= 1:
            return False
        if self.cleanup_interval <= 0:
            return False
        return True

@dataclass
class UploadProcessingConfig:
    """Configuration for upload processing"""
    max_workers: int = 4
    queue_size: int = 100
    processing_timeout: int = 120  # seconds
    retry_attempts: int = 3
    retry_delay: int = 5  # seconds
    
    def validate(self) -> bool:
        """Validate upload processing configuration"""
        if self.max_workers <= 0:
            return False
        if self.queue_size <= 0:
            return False
        if self.processing_timeout <= 0:
            return False
        if self.retry_attempts < 0:
            return False
        if self.retry_delay <= 0:
            return False
        return True

@dataclass
class UploadConfig:
    """Main upload configuration"""
    limits: UploadLimitsConfig = UploadLimitsConfig()
    security: UploadSecurityConfig = UploadSecurityConfig()
    storage: UploadStorageConfig = UploadStorageConfig()
    processing: UploadProcessingConfig = UploadProcessingConfig()
    
    def validate(self) -> bool:
        """Validate entire upload configuration"""
        return (self.limits.validate() and
                self.security.validate() and
                self.storage.validate() and
                self.processing.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "limits": self.limits.__dict__,
            "security": self.security.__dict__,
            "storage": self.storage.__dict__,
            "processing": self.processing.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'UploadConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        limits = UploadLimitsConfig(**config_dict["limits"])
        security = UploadSecurityConfig(**config_dict["security"])
        storage = UploadStorageConfig(**config_dict["storage"])
        processing = UploadProcessingConfig(**config_dict["processing"])
        
        return cls(
            limits=limits,
            security=security,
            storage=storage,
            processing=processing
        )
    
    def create_directories(self) -> None:
        """Create required upload directories"""
        os.makedirs(self.storage.base_directory, exist_ok=True)
        os.makedirs(os.path.join(self.storage.base_directory, self.storage.temp_directory), exist_ok=True)
        os.makedirs(os.path.join(self.storage.base_directory, self.storage.permanent_directory), exist_ok=True)

# Default upload configuration
DEFAULT_UPLOAD_CONFIG = UploadConfig()

# Supported file extensions
SUPPORTED_EXTENSIONS = {
    "image": ["jpg", "jpeg", "png", "gif", "bmp", "tiff"],
    "video": ["mp4", "avi", "mov", "wmv"],
    "audio": ["mp3", "wav", "aac"],
    "document": ["pdf", "doc", "docx", "txt"]
}

# Upload validation utilities
def validate_config(config: UploadConfig) -> bool:
    """
    Validate upload configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check if all allowed extensions are supported
    for ext in config.security.allowed_extensions:
        if not any(ext in group for group in SUPPORTED_EXTENSIONS.values()):
            return False
    
    return True

def get_upload_path(config: UploadConfig, user_id: str, file_name: str) -> str:
    """Get upload path for specific user and file"""
    return os.path.join(
        config.storage.base_directory,
        config.storage.permanent_directory,
        f"{user_id}_{file_name}"
    )

def get_temp_path(config: UploadConfig, file_name: str) -> str:
    """Get temporary upload path"""
    return os.path.join(
        config.storage.base_directory,
        config.storage.temp_directory,
        file_name
    )

def validate_file_extension(config: UploadConfig, file_extension: str) -> bool:
    """Validate if file extension is allowed"""
    return file_extension.lower() in config.security.allowed_extensions
