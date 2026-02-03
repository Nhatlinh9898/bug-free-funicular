"""
Self-learning module for EMBC Gemma.

This module provides tools and utilities for self-supervised learning,
continual learning, and model adaptation in the EMBC Gemma project.
"""

# Core components
from .self_learning import SelfLearningTrainer, OnlineLearningMixin
from .config import (
    ModelConfig,
    TrainingConfig,
    DataConfig,
    SelfLearningConfig,
    get_default_config,
    get_config
)
from .utils import (
    ModelOutput,
    create_learning_rate_schedule,
    create_optimizer,
    create_train_state,
    compute_metrics,
    save_checkpoint,
    load_checkpoint,
    get_parameter_count,
    set_random_seed,
    get_learning_rate
)

__all__ = [
    # Core classes
    'SelfLearningTrainer',
    'OnlineLearningMixin',
    
    # Configuration
    'ModelConfig',
    'TrainingConfig',
    'DataConfig',
    'SelfLearningConfig',
    'get_default_config',
    'get_config',
    
    # Utils
    'ModelOutput',
    'create_learning_rate_schedule',
    'create_optimizer',
    'create_train_state',
    'compute_metrics',
    'save_checkpoint',
    'load_checkpoint',
    'get_parameter_count',
    'set_random_seed',
    'get_learning_rate',
]
