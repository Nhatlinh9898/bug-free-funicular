"""
Tests for the data pipeline in EMBC Gemma project.
"""

import os
import tempfile
import pytest
import jax
import jax.numpy as jnp
import numpy as np
from pathlib import Path

from gemma.gm.data.pipeline import (
    DataPipeline,
    DataPipelineConfig,
    DatasetConfig,
    TokenizerConfig,
    TextPreprocessorConfig,
    create_default_pipeline
)
from gemma.gm.data.datasets import DummyDataset


class TestDataPipeline:
    """Test class for the data pipeline."""
    
    @pytest.fixture
    def temp_dir(self):
        """Create a temporary directory for testing."""
        with tempfile.TemporaryDirectory() as tmpdir:
            yield Path(tmpdir)
    
    @pytest.fixture
    def dummy_dataset_config(self):
        """Create a dummy dataset config for testing."""
        return DatasetConfig(
            name="dummy",
            max_length=32,
            batch_size=4,
            seed=42
        )
    
    @pytest.fixture
    def pipeline_config(self, dummy_dataset_config):
        """Create a pipeline config for testing."""
        return DataPipelineConfig(
            dataset_config=dummy_dataset_config,
            tokenizer_config=TokenizerConfig(
                tokenizer_name="gpt2",
                max_length=32
            ),
            preprocessor_config=TextPreprocessorConfig(),
            batch_size=4,
            shuffle=True,
            seed=42
        )
    
    def test_pipeline_initialization(self, pipeline_config):
        """Test pipeline initialization."""
        pipeline = DataPipeline(pipeline_config)
        
        assert pipeline is not None
        assert pipeline.config == pipeline_config
        assert pipeline.dataset is not None
        assert isinstance(pipeline.dataset, DummyDataset)
    
    def test_preprocess_text(self, pipeline_config):
        """Test text preprocessing."""
        pipeline = DataPipeline(pipeline_config)
        
        # Test with a single string
        text = "Hello, World! This is a test."
        processed = pipeline.preprocess_text(text)
        assert isinstance(processed, str)
        assert "hello" in processed
        assert "world" in processed
        assert "!" not in processed  # Punctuation should be removed
        
        # Test with a list of strings
        texts = ["Hello, World!", "Another test"]
        processed_list = pipeline.preprocess_text(texts)
        assert isinstance(processed_list, list)
        assert len(processed_list) == 2
    
    def test_tokenize(self, pipeline_config):
        """Test tokenization."""
        pipeline = DataPipeline(pipeline_config)
        
        # Test with a single string
        text = "Hello, World!"
        tokenized = pipeline.tokenize(text)
        
        assert "input_ids" in tokenized
        assert "attention_mask" in tokenized
        assert len(tokenized["input_ids"]) <= pipeline_config.tokenizer_config.max_length
        
        # Test with a list of strings
        texts = ["Hello, World!", "Another test"]
        batch_tokenized = pipeline.tokenize(texts)
        assert len(batch_tokenized["input_ids"]) == 2
    
    def test_dataloader(self, pipeline_config):
        """Test dataloader creation and iteration."""
        pipeline = DataPipeline(pipeline_config)
        dataloader = pipeline.get_dataloader()()
        
        # Get first batch
        batch = next(iter(dataloader))
        
        # Check batch structure
        assert "input_ids" in batch
        assert "attention_mask" in batch
        assert "labels" in batch
        
        # Check batch dimensions
        assert batch["input_ids"].shape == (pipeline_config.batch_size, pipeline_config.dataset_config.max_length)
        assert batch["attention_mask"].shape == (pipeline_config.batch_size, pipeline_config.dataset_config.max_length)
        assert batch["labels"].shape == (pipeline_config.batch_size, pipeline_config.dataset_config.max_length)
    
    def test_save_and_load(self, pipeline_config, temp_dir):
        """Test saving and loading the pipeline."""
        # Create and save pipeline
        pipeline = DataPipeline(pipeline_config)
        save_dir = temp_dir / "saved_pipeline"
        pipeline.save_pretrained(save_dir)
        
        # Check files were saved
        assert (save_dir / "pipeline_config.json").exists()
        assert (save_dir / "tokenizer").exists()
        
        # Load pipeline
        loaded_pipeline = DataPipeline.from_pretrained(save_dir)
        
        # Check config was loaded correctly
        assert loaded_pipeline.config.dataset_config.name == pipeline.config.dataset_config.name
        assert loaded_pipeline.config.batch_size == pipeline.config.batch_size
        
        # Check tokenizer was loaded
        assert loaded_pipeline.tokenizer is not None
    
    def test_create_default_pipeline(self, temp_dir):
        """Test creating a default pipeline."""
        pipeline = create_default_pipeline(
            dataset_name="dummy",
            batch_size=8,
            max_length=64,
            shuffle=True,
            seed=123,
            cache_dir=temp_dir
        )
        
        assert pipeline is not None
        assert pipeline.config.batch_size == 8
        assert pipeline.config.dataset_config.max_length == 64
        assert pipeline.config.seed == 123
        
        # Test dataloader works with default pipeline
        dataloader = pipeline.get_dataloader()()
        batch = next(iter(dataloader))
        assert "input_ids" in batch
        assert batch["input_ids"].shape == (8, 64)
    
    def test_text_preprocessing(self):
        """Test text preprocessing configuration."""
        config = TextPreprocessorConfig(
            lowercase=True,
            remove_punctuation=True,
            remove_numbers=True,
            remove_extra_whitespace=True,
            remove_urls=True,
            remove_emails=True,
            remove_html_tags=True
        )
        
        text = "  Hello, World!   This is a TEST with numbers 123 and URL: https://example.com  "
        preprocessor = TextPreprocessor(config)
        processed = preprocessor(text)
        
        assert "hello" in processed
        assert "!" not in processed
        assert "123" not in processed
        assert "https://example.com" not in processed
        assert "  " not in processed  # No extra whitespace
    
    def test_dataset_splits(self, pipeline_config):
        """Test getting different dataset splits."""
        pipeline = DataPipeline(pipeline_config)
        
        # Get train and validation dataloaders
        train_loader = pipeline.get_dataloader("train")()
        val_loader = pipeline.get_dataloader("validation")()
        
        # Check both loaders work
        train_batch = next(iter(train_loader))
        val_batch = next(iter(val_loader))
        
        assert "input_ids" in train_batch
        assert "input_ids" in val_batch
        assert train_batch["input_ids"].shape == (pipeline_config.batch_size, pipeline_config.dataset_config.max_length)
        assert val_batch["input_ids"].shape == (pipeline_config.batch_size, pipeline_config.dataset_config.max_length)
