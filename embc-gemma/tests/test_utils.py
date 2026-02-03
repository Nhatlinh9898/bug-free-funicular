"""
Test module for utility functions.
"""

import os
import tempfile
from pathlib import Path

import pytest
import numpy as np
import jax.numpy as jnp
from jax import random

class TestModelUtils:
    """Test class for model utility functions."""
    
    def test_initialize_model_params(self):
        """Test model parameter initialization."""
        from embc_gemma.model_utils import initialize_model_params
        
        # Test config
        config = {
            "hidden_size": 256,
            "num_attention_heads": 4,
            "num_hidden_layers": 2,
            "intermediate_size": 1024,
            "vocab_size": 32000,
        }
        
        # Initialize parameters
        rng = random.PRNGKey(0)
        params = initialize_model_params(rng, config)
        
        # Check parameter structure
        assert isinstance(params, dict)
        assert "transformer" in params
        assert "lm_head" in params
        
        # Check parameter shapes
        assert params["lm_head"]["kernel"].shape == (config["hidden_size"], config["vocab_size"])
        
    def test_optimizer_creation(self):
        """Test optimizer creation."""
        from embc_gemma.model_utils import create_optimizer
        
        # Test config
        config = {
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
            "beta1": 0.9,
            "beta2": 0.999,
            "eps": 1e-8,
        }
        
        # Create optimizer
        optimizer = create_optimizer(config)
        
        # Check optimizer structure
        assert hasattr(optimizer, "init")
        assert hasattr(optimizer, "update")


class TestDataUtils:
    """Test class for data utility functions."""
    
    def test_create_data_loader(self):
        """Test data loader creation."""
        from embc_gemma.data_utils import create_data_loader
        
        # Create test data
        dataset = [
            {"input_ids": [1, 2, 3], "labels": [2, 3, 4]},
            {"input_ids": [4, 5, 6], "labels": [5, 6, 7]},
            {"input_ids": [7, 8, 9], "labels": [8, 9, 10]},
        ]
        
        # Create data loader
        batch_size = 2
        data_loader = create_data_loader(dataset, batch_size=batch_size, shuffle=True)
        
        # Check data loader
        batches = list(data_loader)
        assert len(batches) == 2  # 3 samples / batch_size=2 -> 2 batches
        
        for batch in batches:
            assert "input_ids" in batch
            assert "labels" in batch
            assert batch["input_ids"].shape[0] <= batch_size
    
    def test_pad_sequences(self):
        """Test sequence padding."""
        from embc_gemma.data_utils import pad_sequences
        
        # Test data
        sequences = [
            [1, 2, 3],
            [4, 5],
            [6, 7, 8, 9],
        ]
        
        # Test padding to max length
        padded, mask = pad_sequences(sequences, max_length=5, pad_value=0)
        
        # Check output shapes
        assert padded.shape == (3, 5)  # 3 sequences, max_length=5
        assert mask.shape == (3, 5)
        
        # Check padding values
        assert (padded[0] == [1, 2, 3, 0, 0]).all()
        assert (padded[1] == [4, 5, 0, 0, 0]).all()
        assert (padded[2] == [6, 7, 8, 9, 0]).all()
        
        # Check mask values
        assert (mask[0] == [1, 1, 1, 0, 0]).all()
        assert (mask[1] == [1, 1, 0, 0, 0]).all()
        assert (mask[2] == [1, 1, 1, 1, 0]).all()


class TestTrainingUtils:
    """Test class for training utility functions."""
    
    def test_compute_metrics(self):
        """Test metrics computation."""
        from embc_gemma.training_utils import compute_metrics
        
        # Test data
        logits = jnp.array([
            [[0.1, 0.2, 0.7], [0.3, 0.4, 0.3], [0.8, 0.1, 0.1]],
            [[0.4, 0.4, 0.2], [0.1, 0.2, 0.7], [0.1, 0.8, 0.1]],
        ])
        labels = jnp.array([
            [2, 0, 0],
            [1, 2, 1],
        ])
        
        # Compute metrics
        metrics = compute_metrics(logits, labels)
        
        # Check metrics
        assert "loss" in metrics
        assert "accuracy" in metrics
        assert 0 <= metrics["accuracy"] <= 1
    
    def test_create_learning_rate_schedule(self):
        """Test learning rate schedule creation."""
        from embc_gemma.training_utils import create_learning_rate_schedule
        
        # Create schedule
        schedule_fn = create_learning_rate_schedule(
            init_lr=1e-4,
            num_train_steps=1000,
            warmup_steps=100,
        )
        
        # Test learning rate at different steps
        assert schedule_fn(0) == 0.0  # First step is 0
        assert schedule_fn(50) > 0.0  # During warmup
        assert schedule_fn(100) == 1e-4  # End of warmup
        assert schedule_fn(1000) < 1e-4  # After warmup, LR decreases


class TestCheckpointUtils:
    """Test class for checkpoint utility functions."""
    
    def test_save_and_load_checkpoint(self, tmp_path):
        """Test saving and loading checkpoints."""
        from embc_gemma.checkpoint_utils import save_checkpoint, load_checkpoint
        
        # Create test data
        test_data = {
            "model": {"params": {"dense": {"kernel": jnp.ones((10, 10))}}},
            "optimizer": {"step": 100},
            "rng": random.PRNGKey(0),
        }
        
        # Save checkpoint
        checkpoint_dir = tmp_path / "checkpoints"
        save_checkpoint(checkpoint_dir, test_data, step=100)
        
        # Check checkpoint files
        assert (checkpoint_dir / "checkpoint_100").exists()
        
        # Load checkpoint
        loaded_data = load_checkpoint(checkpoint_dir, step=100)
        
        # Check loaded data
        assert loaded_data["optimizer"]["step"] == 100
        assert jnp.array_equal(
            loaded_data["model"]["params"]["dense"]["kernel"],
            test_data["model"]["params"]["dense"]["kernel"]
        )
    
    def test_get_latest_checkpoint_step(self, tmp_path):
        """Test getting the latest checkpoint step."""
        from embc_gemma.checkpoint_utils import get_latest_checkpoint_step
        
        # Create test checkpoints
        checkpoint_dir = tmp_path / "checkpoints"
        checkpoint_dir.mkdir()
        
        # Create dummy checkpoint files
        for step in [100, 200, 300]:
            (checkpoint_dir / f"checkpoint_{step}").mkdir()
        
        # Test getting latest step
        latest_step = get_latest_checkpoint_step(checkpoint_dir)
        assert latest_step == 300
