"""
Data preprocessing utilities for EMBC Gemma project.

This module provides data preprocessing and augmentation utilities.
"""

import re
import string
from typing import List, Dict, Any, Optional, Union, Callable
import numpy as np
import jax.numpy as jnp
from functools import partial
from dataclasses import dataclass


@dataclass
class TextPreprocessorConfig:
    """Configuration for text preprocessing."""
    lowercase: bool = True
    remove_punctuation: bool = True
    remove_numbers: bool = False
    remove_extra_whitespace: bool = True
    remove_urls: bool = True
    remove_emails: bool = True
    remove_html_tags: bool = True
    


class TextPreprocessor:
    """Text preprocessing utilities."""
    
    def __init__(self, config: Optional[TextPreprocessorConfig] = None):
        self.config = config or TextPreprocessorConfig()
        self._compile_patterns()
    
    def _compile_patterns(self):
        """Compile regex patterns for text cleaning."""
        # URL pattern
        self.url_pattern = re.compile(r'https?://\S+|www\.\S+')
        
        # Email pattern
        self.email_pattern = re.compile(r'[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+')
        
        # HTML tags pattern
        self.html_pattern = re.compile(r'<[^>]+>')
        
        # Punctuation pattern
        self.punctuation = string.punctuation
    
    def clean_text(self, text: str) -> str:
        """Clean text according to the configuration."""
        if not isinstance(text, str):
            return ""
        
        if self.config.lowercase:
            text = text.lower()
            
        if self.config.remove_urls:
            text = self.url_pattern.sub('', text)
            
        if self.config.remove_emails:
            text = self.email_pattern.sub('', text)
            
        if self.config.remove_html_tags:
            text = self.html_pattern.sub('', text)
            
        if self.config.remove_punctuation:
            text = text.translate(str.maketrans('', '', self.punctuation))
            
        if self.config.remove_extra_whitespace:
            text = ' '.join(text.split())
            
        return text.strip()
    
    def __call__(self, text: str) -> str:
        """Alias for clean_text."""
        return self.clean_text(text)


def pad_sequences(
    sequences: List[np.ndarray],
    max_length: Optional[int] = None,
    padding: str = 'post',
    truncating: str = 'post',
    value: float = 0.0,
    dtype: type = np.int32
) -> np.ndarray:
    """
    Pad sequences to the same length.
    
    Args:
        sequences: List of sequences to pad
        max_length: Maximum length of sequences
        padding: 'pre' or 'post' (default: 'post')
        truncating: 'pre' or 'post' (default: 'post')
        value: Padding value
        dtype: Output data type
        
    Returns:
        Padded sequences as a numpy array
    """
    if not sequences:
        return np.array([], dtype=dtype)
        
    if max_length is None:
        max_length = max(len(seq) for seq in sequences)
    
    result = np.full((len(sequences), max_length), value, dtype=dtype)
    
    for i, seq in enumerate(sequences):
        if len(seq) == 0:
            continue
            
        if truncating == 'pre':
            trunc = seq[-max_length:]
        else:  # 'post'
            trunc = seq[:max_length]
            
        if padding == 'post':
            result[i, :len(trunc)] = trunc
        else:  # 'pre'
            result[i, -len(trunc):] = trunc
            
    return result


def create_data_loader(
    dataset,
    batch_size: int = 32,
    shuffle: bool = True,
    drop_last: bool = False,
    collate_fn: Optional[Callable] = None,
    rng: Optional[jnp.ndarray] = None
):
    """
    Create a data loader for the given dataset.
    
    Args:
        dataset: Dataset to create loader for
        batch_size: Batch size
        shuffle: Whether to shuffle the data
        drop_last: Whether to drop the last incomplete batch
        collate_fn: Function to collate samples into batches
        rng: Random number generator key for shuffling
        
    Returns:
        Data loader iterator
    """
    if collate_fn is None:
        def default_collate(batch):
            if isinstance(batch[0], (np.ndarray, jnp.ndarray)):
                return jnp.stack(batch)
            elif isinstance(batch[0], (tuple, list)):
                return tuple(create_data_loader(samples) for samples in zip(*batch))
            elif isinstance(batch[0], dict):
                return {key: create_data_loader([d[key] for d in batch]) for key in batch[0]}
            else:
                return jnp.array(batch)
        collate_fn = default_collate
    
    indices = jnp.arange(len(dataset))
    
    if shuffle and rng is not None:
        indices = jax.random.permutation(rng, indices)
    
    if drop_last:
        num_batches = len(dataset) // batch_size
        indices = indices[:num_batches * batch_size]
    
    for i in range(0, len(indices), batch_size):
        batch_indices = indices[i:i + batch_size]
        batch = [dataset[int(idx)] for idx in batch_indices]
        yield collate_fn(batch)
