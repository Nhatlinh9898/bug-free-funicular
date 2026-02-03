"""
Data pipeline for EMBC Gemma project.

This module provides a high-level data loading and processing pipeline.
"""

from typing import Dict, List, Optional, Union, Any, Callable, Tuple
import os
import json
from pathlib import Path
import jax
import jax.numpy as jnp
import numpy as np
from dataclasses import dataclass, field
from tqdm.auto import tqdm

from .datasets import DatasetConfig, BaseDataset, TextDataset, DummyDataset, get_dataset
from .tokenizer import TokenizerWrapper, TokenizerConfig
from .preprocessing import TextPreprocessor, TextPreprocessorConfig, pad_sequences, create_data_loader


@dataclass
class DataPipelineConfig:
    """Configuration for the data pipeline."""
    dataset_config: DatasetConfig = field(default_factory=DatasetConfig)
    tokenizer_config: Optional[TokenizerConfig] = None
    preprocessor_config: Optional[TextPreprocessorConfig] = None
    batch_size: int = 32
    shuffle: bool = True
    drop_last: bool = False
    seed: int = 42
    cache_dir: Optional[str] = None
    
    def __post_init__(self):
        if self.tokenizer_config is None:
            self.tokenizer_config = TokenizerConfig()
        if self.preprocessor_config is None:
            self.preprocessor_config = TextPreprocessorConfig()
        if self.cache_dir is None:
            self.cache_dir = os.path.join(os.path.expanduser("~"), ".cache", "embc_gemma", "pipelines")
        os.makedirs(self.cache_dir, exist_ok=True)


class DataPipeline:
    """End-to-end data pipeline for loading and processing data."""
    
    def __init__(self, config: DataPipelineConfig):
        self.config = config
        self.rng = jax.random.PRNGKey(config.seed)
        self._preprocessor = None
        self._tokenizer = None
        self._dataset = None
    
    @property
    def preprocessor(self) -> TextPreprocessor:
        """Get the text preprocessor."""
        if self._preprocessor is None:
            self._preprocessor = TextPreprocessor(self.config.preprocessor_config)
        return self._preprocessor
    
    @property
    def tokenizer(self) -> TokenizerWrapper:
        """Get the tokenizer."""
        if self._tokenizer is None:
            self._tokenizer = TokenizerWrapper(self.config.tokenizer_config)
        return self._tokenizer
    
    @property
    def dataset(self) -> BaseDataset:
        """Get the dataset."""
        if self._dataset is None:
            self._dataset = get_dataset(self.config.dataset_config, tokenizer=self.tokenizer)
        return self._dataset
    
    def preprocess_text(self, text: Union[str, List[str]]) -> Union[str, List[str]]:
        """Preprocess text using the configured preprocessor."""
        if isinstance(text, str):
            return self.preprocessor(text)
        return [self.preprocessor(t) for t in text]
    
    def tokenize(self, text: Union[str, List[str]], **kwargs):
        """Tokenize text using the configured tokenizer."""
        return self.tokenizer.encode(text, **kwargs)
    
    def get_dataloader(self, split: str = None) -> Callable:
        """Get a dataloader for the dataset."""
        if split is not None and split != self.config.dataset_config.split:
            # Create a new dataset with the specified split
            config = self.config.dataset_config.__class__(
                **{**self.config.dataset_config.__dict__, "split": split}
            )
            dataset = get_dataset(config, tokenizer=self.tokenizer)
        else:
            dataset = self.dataset
        
        def dataloader():
            """Create a data loader for the dataset."""
            rng = None
            if self.config.shuffle:
                self.rng, rng = jax.random.split(self.rng)
            
            return create_data_loader(
                dataset,
                batch_size=self.config.batch_size,
                shuffle=self.config.shuffle,
                drop_last=self.config.drop_last,
                rng=rng
            )
        
        return dataloader
    
    def save_pretrained(self, save_directory: str):
        """Save the pipeline to a directory."""
        os.makedirs(save_directory, exist_ok=True)
        
        # Save config
        config_path = os.path.join(save_directory, "pipeline_config.json")
        with open(config_path, 'w', encoding='utf-8') as f:
            json.dump({
                "dataset_config": self.config.dataset_config.__dict__,
                "tokenizer_config": self.config.tokenizer_config.__dict__,
                "preprocessor_config": self.config.preprocessor_config.__dict__,
                "batch_size": self.config.batch_size,
                "shuffle": self.config.shuffle,
                "drop_last": self.config.drop_last,
                "seed": self.config.seed,
            }, f, indent=2)
        
        # Save tokenizer
        if self._tokenizer is not None:
            tokenizer_dir = os.path.join(save_directory, "tokenizer")
            self.tokenizer.save_pretrained(tokenizer_dir)
    
    @classmethod
    def from_pretrained(cls, save_directory: str):
        """Load a pipeline from a directory."""
        # Load config
        config_path = os.path.join(save_directory, "pipeline_config.json")
        if not os.path.exists(config_path):
            raise FileNotFoundError(f"Pipeline config not found at {config_path}")
        
        with open(config_path, 'r', encoding='utf-8') as f:
            config_data = json.load(f)
        
        # Create config objects
        dataset_config = DatasetConfig(**config_data["dataset_config"])
        tokenizer_config = TokenizerConfig(**config_data["tokenizer_config"])
        preprocessor_config = TextPreprocessorConfig(**config_data["preprocessor_config"])
        
        # Create pipeline config
        pipeline_config = DataPipelineConfig(
            dataset_config=dataset_config,
            tokenizer_config=tokenizer_config,
            preprocessor_config=preprocessor_config,
            batch_size=config_data["batch_size"],
            shuffle=config_data["shuffle"],
            drop_last=config_data["drop_last"],
            seed=config_data["seed"],
            cache_dir=os.path.dirname(save_directory)
        )
        
        # Create pipeline
        pipeline = cls(pipeline_config)
        
        # Load tokenizer if it exists
        tokenizer_dir = os.path.join(save_directory, "tokenizer")
        if os.path.exists(tokenizer_dir):
            pipeline._tokenizer = TokenizerWrapper.from_pretrained(tokenizer_dir)
        
        return pipeline


def create_default_pipeline(
    dataset_name: str = "dummy",
    batch_size: int = 32,
    max_length: int = 512,
    shuffle: bool = True,
    seed: int = 42,
    cache_dir: Optional[str] = None
) -> DataPipeline:
    """
    Create a default data pipeline with sensible defaults.
    
    Args:
        dataset_name: Name of the dataset to use ('dummy', 'wikitext', etc.)
        batch_size: Batch size
        max_length: Maximum sequence length
        shuffle: Whether to shuffle the data
        seed: Random seed
        cache_dir: Directory to cache datasets and models
        
    Returns:
        Configured DataPipeline instance
    """
    # Dataset config
    dataset_config = DatasetConfig(
        name=dataset_name,
        max_length=max_length,
        batch_size=batch_size,
        shuffle=shuffle,
        seed=seed,
        cache_dir=os.path.join(cache_dir, "datasets") if cache_dir else None
    )
    
    # Tokenizer config
    tokenizer_config = TokenizerConfig(
        tokenizer_name="gpt2",
        max_length=max_length,
        cache_dir=os.path.join(cache_dir, "tokenizers") if cache_dir else None
    )
    
    # Preprocessor config
    preprocessor_config = TextPreprocessorConfig(
        lowercase=True,
        remove_punctuation=True,
        remove_extra_whitespace=True,
        remove_urls=True,
        remove_emails=True,
        remove_html_tags=True
    )
    
    # Pipeline config
    pipeline_config = DataPipelineConfig(
        dataset_config=dataset_config,
        tokenizer_config=tokenizer_config,
        preprocessor_config=preprocessor_config,
        batch_size=batch_size,
        shuffle=shuffle,
        seed=seed,
        cache_dir=cache_dir
    )
    
    return DataPipeline(pipeline_config)
