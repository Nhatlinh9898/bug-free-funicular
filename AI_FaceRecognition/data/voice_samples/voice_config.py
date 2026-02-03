"""
Voice sample configuration for AI Face Recognition System
"""

from dataclasses import dataclass
from typing import Optional, List, Dict, Any, Tuple
import json
import os
from pathlib import Path

@dataclass
class AudioFormatConfig:
    """Configuration for audio format"""
    sample_rate: int = 16000
    channels: int = 1
    bit_depth: int = 16
    format: str = "wav"
    compression: bool = False
    
    def validate(self) -> bool:
        """Validate audio format configuration"""
        if self.sample_rate <= 0:
            return False
        if self.channels <= 0:
            return False
        if self.bit_depth <= 0:
            return False
        return True

@dataclass
class VoiceSampleConfig:
    """Configuration for voice samples"""
    min_duration: float = 0.5  # seconds
    max_duration: float = 30.0  # seconds
    silence_threshold: float = 0.01
    silence_duration: float = 0.5  # seconds
    noise_reduction: bool = True
    
    def validate(self) -> bool:
        """Validate voice sample configuration"""
        if self.min_duration <= 0:
            return False
        if self.max_duration <= 0:
            return False
        if self.silence_threshold < 0:
            return False
        if self.silence_duration <= 0:
            return False
        return True

@dataclass
class SpeakerConfig:
    """Configuration for speaker identification"""
    min_samples: int = 3
    max_samples: int = 10
    sample_duration: float = 5.0  # seconds
    verification_threshold: float = 0.7
    
    def validate(self) -> bool:
        """Validate speaker configuration"""
        if self.min_samples <= 0:
            return False
        if self.max_samples <= 0:
            return False
        if self.sample_duration <= 0:
            return False
        if self.verification_threshold < 0 or self.verification_threshold > 1:
            return False
        return True

@dataclass
class StorageConfig:
    """Configuration for voice sample storage"""
    base_directory: str = "voice_samples"
    max_samples_per_user: int = 100
    cleanup_threshold: float = 0.8
    backup_interval: int = 24  # hours
    backup_retention: int = 7  # days
    
    def validate(self) -> bool:
        """Validate storage configuration"""
        if self.max_samples_per_user <= 0:
            return False
        if self.cleanup_threshold <= 0 or self.cleanup_threshold >= 1:
            return False
        if self.backup_interval <= 0:
            return False
        if self.backup_retention <= 0:
            return False
        return True

@dataclass
class VoiceConfig:
    """Main voice sample configuration"""
    audio_format: AudioFormatConfig = AudioFormatConfig()
    voice_sample: VoiceSampleConfig = VoiceSampleConfig()
    speaker: SpeakerConfig = SpeakerConfig()
    storage: StorageConfig = StorageConfig()
    
    def validate(self) -> bool:
        """Validate entire voice configuration"""
        return (self.audio_format.validate() and
                self.voice_sample.validate() and
                self.speaker.validate() and
                self.storage.validate())
    
    def to_dict(self) -> dict:
        """Convert configuration to dictionary"""
        return {
            "audio_format": self.audio_format.__dict__,
            "voice_sample": self.voice_sample.__dict__,
            "speaker": self.speaker.__dict__,
            "storage": self.storage.__dict__
        }
    
    def to_json(self, file_path: str) -> None:
        """Save configuration to JSON file"""
        os.makedirs(os.path.dirname(file_path), exist_ok=True)
        with open(file_path, 'w') as f:
            json.dump(self.to_dict(), f, indent=4)
    
    @classmethod
    def from_json(cls, file_path: str) -> 'VoiceConfig':
        """Load configuration from JSON file"""
        with open(file_path, 'r') as f:
            config_dict = json.load(f)
        
        audio_format = AudioFormatConfig(**config_dict["audio_format"])
        voice_sample = VoiceSampleConfig(**config_dict["voice_sample"])
        speaker = SpeakerConfig(**config_dict["speaker"])
        storage = StorageConfig(**config_dict["storage"])
        
        return cls(
            audio_format=audio_format,
            voice_sample=voice_sample,
            speaker=speaker,
            storage=storage
        )
    
    def create_directories(self) -> None:
        """Create required voice sample directories"""
        os.makedirs(self.storage.base_directory, exist_ok=True)

# Default voice configuration
DEFAULT_VOICE_CONFIG = VoiceConfig()

# Supported audio formats
SUPPORTED_FORMATS = {
    "wav": "Waveform Audio",
    "mp3": "MPEG Audio",
    "flac": "Free Lossless Audio Codec",
    "ogg": "Ogg Vorbis"
}

# Supported bit depths
SUPPORTED_BIT_DEPTHS = [8, 16, 24, 32]

# Supported sample rates
SUPPORTED_SAMPLE_RATES = [8000, 16000, 22050, 32000, 44100, 48000]

# Configuration validation utilities
def validate_config(config: VoiceConfig) -> bool:
    """
    Validate voice configuration
    Returns True if configuration is valid, False otherwise
    """
    if not config.validate():
        return False
    
    # Check format support
    if config.audio_format.format not in SUPPORTED_FORMATS:
        return False
    
    # Check bit depth support
    if config.audio_format.bit_depth not in SUPPORTED_BIT_DEPTHS:
        return False
    
    # Check sample rate support
    if config.audio_format.sample_rate not in SUPPORTED_SAMPLE_RATES:
        return False
    
    return True

def get_sample_path(config: VoiceConfig, user_id: str, sample_id: str) -> str:
    """Get path for specific voice sample"""
    return os.path.join(
        config.storage.base_directory,
        user_id,
        f"{sample_id}.{config.audio_format.format}"
    )

def get_backup_path(config: VoiceConfig, timestamp: str) -> str:
    """Get backup path for voice samples"""
    return os.path.join(
        config.storage.base_directory,
        "backups",
        f"backup_{timestamp}.tar.gz"
    )
