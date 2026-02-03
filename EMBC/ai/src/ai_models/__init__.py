"""
AI Models Module

This module provides AI model implementations for the EMBC project.
It includes text generation, embedding, and other AI capabilities.
"""

from .text_generator import TextGenerator
from .embedding_model import EmbeddingModel
from .config import ModelConfig, GenerationConfig

__all__ = [
    'TextGenerator',
    'EmbeddingModel',
    'ModelConfig',
    'GenerationConfig',
]
