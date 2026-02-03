"""
Configuration module for self-learning in EMBC Gemma.

This module provides configuration classes and utilities for managing self-learning parameters.
"""

from dataclasses import dataclass, field
from typing import Optional, Dict, Any, List, Union
from pathlib import Path
import json
import os


@dataclass
class ModelConfig:
    """Configuration for the language model."""
    
    model_name: str = "gemma-2b"
    hidden_size: int = 2048
    num_attention_heads: int = 16
    num_hidden_layers: int = 24
    intermediate_size: int = 8192
    vocab_size: int = 256000
    max_position_embeddings: int = 8192
    rms_norm_eps: float = 1e-6
    initializer_range: float = 0.02
    use_cache: bool = True
    pad_token_id: int = 0
    bos_token_id: int = 1
    eos_token_id: int = 2
    tie_word_embeddings: bool = False
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {k: v for k, v in self.__dict__.items()}
    
    @classmethod
    def from_dict(cls, config_dict: Dict[str, Any]) -> 'ModelConfig':
        """Create config from dictionary."""
        return cls(**config_dict)


@dataclass
class TrainingConfig:
    """Configuration for training parameters."""
    
    learning_rate: float = 1e-5
    weight_decay: float = 0.01
    adam_beta1: float = 0.9
    adam_beta2: float = 0.999
    adam_epsilon: float = 1e-8
    max_grad_norm: float = 1.0
    num_train_epochs: int = 3
    max_steps: int = -1
    warmup_steps: int = 1000
    lr_scheduler_type: str = "cosine"
    warmup_ratio: float = 0.1
    gradient_accumulation_steps: int = 1
    gradient_checkpointing: bool = True
    fp16: bool = True
    bf16: bool = False
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {k: v for k, v in self.__dict__.items()}


@dataclass
class DataConfig:
    """Configuration for data processing."""
    
    train_file: Optional[str] = None
    validation_file: Optional[str] = None
    test_file: Optional[str] = None
    max_seq_length: int = 1024
    preprocessing_num_workers: int = 4
    overwrite_cache: bool = False
    pad_to_max_length: bool = False
    max_train_samples: Optional[int] = None
    max_eval_samples: Optional[int] = None
    streaming: bool = False
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {k: v for k, v in self.__dict__.items()}


@dataclass
class SelfLearningConfig:
    """Main configuration class for self-learning."""
    
    # Model configuration
    model_config: ModelConfig = field(default_factory=ModelConfig)
    
    # Training configuration
    training_config: TrainingConfig = field(default_factory=TrainingConfig)
    
    # Data configuration
    data_config: DataConfig = field(default_factory=DataConfig)
    
    # Self-learning specific
    self_training_ratio: float = 0.1
    confidence_threshold: float = 0.8
    max_self_training_examples: int = 10000
    active_learning_strategy: str = "uncertainty"  # "uncertainty" or "diversity"
    online_learning_buffer_size: int = 1000
    
    # Paths
    output_dir: str = "./output"
    cache_dir: Optional[str] = None
    logging_dir: str = "./logs"
    
    # Checkpointing
    save_steps: int = 500
    save_total_limit: int = 3
    
    # Logging
    logging_steps: int = 10
    eval_steps: int = 100
    
    # Random seed
    seed: int = 42
    
    def __post_init__(self):
        """Initialize paths and validate configuration."""
        # Create directories if they don't exist
        os.makedirs(self.output_dir, exist_ok=True)
        os.makedirs(self.logging_dir, exist_ok=True)
        
        # Validate configuration
        self._validate()
    
    def _validate(self):
        """Validate configuration values."""
        assert 0 <= self.self_training_ratio <= 1, "self_training_ratio must be between 0 and 1"
        assert 0 <= self.confidence_threshold <= 1, "confidence_threshold must be between 0 and 1"
        assert self.max_self_training_examples > 0, "max_self_training_examples must be positive"
        assert self.active_learning_strategy in ["uncertainty", "diversity"], \
               "active_learning_strategy must be 'uncertainty' or 'diversity'"
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {
            "model_config": self.model_config.to_dict(),
            "training_config": self.training_config.to_dict(),
            "data_config": self.data_config.to_dict(),
            "self_training_ratio": self.self_training_ratio,
            "confidence_threshold": self.confidence_threshold,
            "max_self_training_examples": self.max_self_training_examples,
            "active_learning_strategy": self.active_learning_strategy,
            "online_learning_buffer_size": self.online_learning_buffer_size,
            "output_dir": self.output_dir,
            "cache_dir": self.cache_dir,
            "logging_dir": self.logging_dir,
            "save_steps": self.save_steps,
            "save_total_limit": self.save_total_limit,
            "logging_steps": self.logging_steps,
            "eval_steps": self.eval_steps,
            "seed": self.seed,
        }
    
    def to_json_string(self, indent: Optional[int] = 2) -> str:
        """Serialize this instance to a JSON string."""
        return json.dumps(self.to_dict(), indent=indent)
    
    def to_json_file(self, json_file_path: Union[str, os.PathLike]):
        """Save this instance to a JSON file."""
        with open(json_file_path, "w", encoding="utf-8") as writer:
            writer.write(self.to_json_string())
    
    @classmethod
    def from_dict(cls, config_dict: Dict[str, Any]) -> 'SelfLearningConfig':
        """Create config from dictionary."""
        # Extract nested configs
        model_config = ModelConfig.from_dict(config_dict.pop("model_config", {}))
        training_config = TrainingConfig(**config_dict.pop("training_config", {}))
        data_config = DataConfig(**config_dict.pop("data_config", {}))
        
        # Create main config
        return cls(
            model_config=model_config,
            training_config=training_config,
            data_config=data_config,
            **config_dict
        )
    
    @classmethod
    def from_json_file(cls, json_file: Union[str, os.PathLike]) -> 'SelfLearningConfig':
        """Create config from a JSON file."""
        with open(json_file, "r", encoding="utf-8") as reader:
            config_dict = json.load(reader)
        return cls.from_dict(config_dict)


def get_default_config() -> SelfLearningConfig:
    """Get default configuration."""
    return SelfLearningConfig()


def get_config(config_path: Optional[Union[str, os.PathLike]] = None) -> SelfLearningConfig:
    """
    Get configuration from file or return default if not provided.
    
    Args:
        config_path: Path to configuration file (JSON).
        
    Returns:
        SelfLearningConfig: Configuration object.
    """
    if config_path is not None and os.path.exists(config_path):
        return SelfLearningConfig.from_json_file(config_path)
    return get_default_config()
