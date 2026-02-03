"""
Vietnamese Language Processing Library for Machine Learning.

This module provides comprehensive tools for Vietnamese language processing,
including text preprocessing, tokenization, word embeddings, and common NLP tasks.
"""

__version__ = "0.1.0"

from . import (
    tokenizer,
    preprocess,
    embeddings,
    metrics,
    datasets,
    models,
    utils
)

__all__ = [
    'tokenizer',
    'preprocess',
    'embeddings',
    'metrics',
    'datasets',
    'models',
    'utils'
]
