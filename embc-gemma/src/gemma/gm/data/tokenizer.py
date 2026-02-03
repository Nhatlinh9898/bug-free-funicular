"""
Tokenizer utilities for EMBC Gemma project.

This module provides tokenization and text processing utilities.
"""

import os
from typing import Dict, List, Optional, Union, Tuple
import json
from pathlib import Path
import numpy as np
import jax.numpy as jnp
from dataclasses import dataclass
from transformers import PreTrainedTokenizer, PreTrainedTokenizerFast


@dataclass
class TokenizerConfig:
    """Configuration for tokenizer."""
    tokenizer_name: str = "gpt2"  # Default tokenizer
    max_length: int = 512
    padding: str = "max_length"
    truncation: bool = True
    return_tensors: str = "np"
    cache_dir: Optional[str] = None
    
    def __post_init__(self):
        if self.cache_dir is None:
            self.cache_dir = os.path.join(os.path.expanduser("~"), ".cache", "embc_gemma", "tokenizers")
        os.makedirs(self.cache_dir, exist_ok=True)


class TokenizerWrapper:
    """Wrapper for tokenizers with additional utilities."""
    
    def __init__(self, config: TokenizerConfig):
        self.config = config
        self.tokenizer = self._load_tokenizer()
        
    def _load_tokenizer(self) -> Union[PreTrainedTokenizer, PreTrainedTokenizerFast]:
        """Load the tokenizer from config."""
        from transformers import AutoTokenizer
        
        try:
            tokenizer = AutoTokenizer.from_pretrained(
                self.config.tokenizer_name,
                cache_dir=self.config.cache_dir
            )
            
            # Add special tokens if they don't exist
            if tokenizer.pad_token is None:
                tokenizer.pad_token = tokenizer.eos_token
                
            return tokenizer
            
        except Exception as e:
            raise ValueError(f"Failed to load tokenizer {self.config.tokenizer_name}: {str(e)}")
    
    def encode(self, text: Union[str, List[str]], **kwargs):
        """Encode text to token IDs."""
        return self.tokenizer(
            text,
            max_length=self.config.max_length,
            padding=self.config.padding,
            truncation=self.config.truncation,
            return_tensors=self.config.return_tensors,
            **kwargs
        )
    
    def decode(self, token_ids, **kwargs):
        """Decode token IDs to text."""
        return self.tokenizer.decode(token_ids, **kwargs)
    
    def batch_encode(self, texts: List[str], **kwargs):
        """Encode a batch of texts."""
        return self.encode(texts, **kwargs)
    
    def batch_decode(self, batch_token_ids, **kwargs):
        """Decode a batch of token IDs."""
        if isinstance(batch_token_ids, (np.ndarray, jnp.ndarray)):
            batch_token_ids = batch_token_ids.tolist()
        return self.tokenizer.batch_decode(batch_token_ids, **kwargs)
    
    @property
    def vocab_size(self) -> int:
        """Get the vocabulary size."""
        return len(self.tokenizer)
    
    @property
    def pad_token_id(self) -> int:
        """Get the padding token ID."""
        return self.tokenizer.pad_token_id
    
    @property
    def eos_token_id(self) -> int:
        """Get the end-of-sequence token ID."""
        return self.tokenizer.eos_token_id
    
    @property
    def bos_token_id(self) -> int:
        """Get the beginning-of-sequence token ID."""
        return self.tokenizer.bos_token_id or self.tokenizer.eos_token_id
    
    def save_pretrained(self, save_directory: str):
        """Save the tokenizer to the specified directory."""
        os.makedirs(save_directory, exist_ok=True)
        self.tokenizer.save_pretrained(save_directory)
        
        # Save the config
        config_path = os.path.join(save_directory, "tokenizer_config.json")
        with open(config_path, 'w', encoding='utf-8') as f:
            json.dump(self.config.__dict__, f, indent=2)
    
    @classmethod
    def from_pretrained(cls, save_directory: str):
        """Load a tokenizer from a directory."""
        from transformers import AutoTokenizer
        
        # Load the config
        config_path = os.path.join(save_directory, "tokenizer_config.json")
        if not os.path.exists(config_path):
            raise FileNotFoundError(f"Tokenizer config not found at {config_path}")
            
        with open(config_path, 'r', encoding='utf-8') as f:
            config_data = json.load(f)
            
        config = TokenizerConfig(**config_data)
        tokenizer = cls(config)
        
        # Load the tokenizer
        tokenizer.tokenizer = AutoTokenizer.from_pretrained(save_directory)
        
        return tokenizer
