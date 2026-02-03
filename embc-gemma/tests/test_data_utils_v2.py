"""
Tests for data utility functions (v2).

This module contains tests for the data utility functions in the EMBC Gemma project.
"""

import os
import tempfile
import json
import numpy as np
import jax.numpy as jnp
import tensorflow as tf
from pathlib import Path
from typing import Dict, List, Any

import pytest
from jax import random

from gemma.gm.data.utils import (
    to_numpy,
    to_jax,
    normalize,
    split_dataset,
    load_jsonl,
    save_jsonl,
    load_tfds_dataset,
    convert_tfds_to_dicts,
    create_dummy_dataset,
    save_dummy_dataset
)


class TestDataUtilsV2:
    """Test class for data utility functions (v2)."""
    
    @pytest.fixture
    def temp_dir(self):
        """Create a temporary directory for testing."""
        with tempfile.TemporaryDirectory() as tmpdir:
            yield Path(tmpdir)
    
    def test_to_numpy(self):
        """Test converting various types to numpy arrays."""
        # Test with JAX array
        jax_arr = jnp.array([1, 2, 3])
        np_arr = to_numpy(jax_arr)
        assert isinstance(np_arr, np.ndarray)
        assert np.array_equal(np_arr, np.array([1, 2, 3]))
        
        # Test with TensorFlow tensor
        tf_tensor = tf.constant([4, 5, 6])
        np_arr = to_numpy(tf_tensor)
        assert isinstance(np_arr, np.ndarray)
        assert np.array_equal(np_arr, np.array([4, 5, 6]))
        
        # Test with Python list
        py_list = [7, 8, 9]
        np_arr = to_numpy(py_list)
        assert isinstance(np_arr, np.ndarray)
        assert np.array_equal(np_arr, np.array([7, 8, 9]))
    
    def test_to_jax(self):
        """Test converting various types to JAX arrays."""
        # Test with numpy array
        np_arr = np.array([1, 2, 3])
        jax_arr = to_jax(np_arr)
        assert isinstance(jax_arr, jnp.ndarray)
        assert jnp.array_equal(jax_arr, jnp.array([1, 2, 3]))
        
        # Test with TensorFlow tensor
        tf_tensor = tf.constant([4, 5, 6])
        jax_arr = to_jax(tf_tensor)
        assert isinstance(jax_arr, jnp.ndarray)
        assert jnp.array_equal(jax_arr, jnp.array([4, 5, 6]))
        
        # Test with Python list
        py_list = [7, 8, 9]
        jax_arr = to_jax(py_list)
        assert isinstance(jax_arr, jnp.ndarray)
        assert jnp.array_equal(jax_arr, jnp.array([7, 8, 9]))
    
    def test_normalize(self):
        """Test data normalization."""
        data = np.array([1.0, 2.0, 3.0, 4.0, 5.0])
        normalized = normalize(data)
        
        # Check mean and std after normalization
        assert np.isclose(normalized.mean(), 0.0, atol=1e-6)
        assert np.isclose(normalized.std(), 1.0, atol=1e-6)
        
        # Test with custom mean and std
        normalized_custom = normalize(data, mean=2.5, std=0.5)
        assert np.isclose(normalized_custom.mean(), 2.5, atol=1e-6)
        assert np.isclose(normalized_custom.std(), 0.5, atol=1e-6)
    
    def test_split_dataset(self):
        """Test dataset splitting."""
        # Create a dummy dataset
        dataset = [{"id": i, "data": f"sample_{i}"} for i in range(100)]
        
        # Split the dataset
        train, val, test = split_dataset(
            dataset,
            train_ratio=0.7,
            val_ratio=0.2,
            test_ratio=0.1,
            shuffle=True,
            seed=42
        )
        
        # Check sizes
        assert len(train) == 70  # 70% of 100
        assert len(val) == 20    # 20% of 100
        assert len(test) == 10   # 10% of 100
        
        # Check no data leakage
        train_ids = {item["id"] for item in train}
        val_ids = {item["id"] for item in val}
        test_ids = {item["id"] for item in test}
        
        assert train_ids.isdisjoint(val_ids)
        assert train_ids.isdisjoint(test_ids)
        assert val_ids.isdisjoint(test_ids)
    
    def test_jsonl_io(self, temp_dir):
        """Test reading and writing JSONL files."""
        test_data = [
            {"id": 1, "text": "First item"},
            {"id": 2, "text": "Second item"},
            {"id": 3, "text": "Third item"}
        ]
        
        # Save to file
        file_path = temp_dir / "test.jsonl"
        save_jsonl(test_data, file_path)
        
        # Check file exists
        assert file_path.exists()
        
        # Load from file
        loaded_data = load_jsonl(file_path)
        
        # Check data integrity
        assert len(loaded_data) == len(test_data)
        for orig, loaded in zip(test_data, loaded_data):
            assert orig == loaded
    
    @pytest.mark.slow
    def test_load_tfds_dataset(self):
        """Test loading a dataset from TensorFlow Datasets."""
        # Load a small test dataset
        dataset = load_tfds_dataset("mnist:3.*.*", split="train[:10]")
        
        # Check dataset properties
        assert isinstance(dataset, tf.data.Dataset)
        
        # Check first example
        for example in dataset.take(1):
            assert "image" in example
            assert "label" in example
            assert example["image"].shape == (28, 28, 1)
    
    @pytest.mark.slow
    def test_convert_tfds_to_dicts(self):
        """Test converting TFDS dataset to list of dicts."""
        # Load a small test dataset
        dataset = load_tfds_dataset("mnist:3.*.*", split="train[:5]")
        
        # Convert to dicts
        dicts = convert_tfds_to_dicts(dataset)
        
        # Check conversion
        assert len(dicts) == 5
        for item in dicts:
            assert "image" in item
            assert "label" in item
            assert isinstance(item["image"], list)  # Should be converted from numpy array
    
    def test_create_dummy_dataset(self):
        """Test creating a dummy dataset."""
        num_samples = 10
        max_length = 32
        vocab_size = 1000
        
        dataset = create_dummy_dataset(
            num_samples=num_samples,
            max_length=max_length,
            vocab_size=vocab_size,
            seed=42
        )
        
        # Check dataset size
        assert len(dataset) == num_samples
        
        # Check sample structure
        sample = dataset[0]
        assert "input_ids" in sample
        assert "attention_mask" in sample
        assert "labels" in sample
        
        # Check sequence lengths
        assert len(sample["input_ids"]) <= max_length
        assert len(sample["attention_mask"]) == len(sample["input_ids"])
        assert len(sample["labels"]) == len(sample["input_ids"])
        
        # Check token values
        assert all(0 <= x < vocab_size for x in sample["input_ids"])
        assert all(0 <= x < vocab_size for x in sample["labels"])
        assert all(x == 1 for x in sample["attention_mask"])  # All tokens should be valid
    
    def test_save_dummy_dataset(self, temp_dir):
        """Test saving a dummy dataset to disk."""
        output_dir = temp_dir / "dummy_dataset"
        
        # Create and save dataset
        save_dummy_dataset(
            output_dir=output_dir,
            num_samples=20,
            max_length=32,
            vocab_size=1000,
            seed=42
        )
        
        # Check files were created
        assert (output_dir / "train.jsonl").exists()
        assert (output_dir / "validation.jsonl").exists()
        assert (output_dir / "test.jsonl").exists()
        assert (output_dir / "dataset_info.json").exists()
        
        # Check dataset info
        with open(output_dir / "dataset_info.json", 'r') as f:
            info = json.load(f)
        
        assert info["num_samples"] == 20
        assert info["max_length"] == 32
        assert info["vocab_size"] == 1000
        assert "splits" in info
        assert info["splits"]["train"] == 16  # 80% of 20
        assert info["splits"]["validation"] == 2  # 10% of 20
        assert info["splits"]["test"] == 2  # 10% of 20
        
        # Check data files
        train_data = load_jsonl(output_dir / "train.jsonl")
        val_data = load_jsonl(output_dir / "validation.jsonl")
        test_data = load_jsonl(output_dir / "test.jsonl")
        
        assert len(train_data) == 16
        assert len(val_data) == 2
        assert len(test_data) == 2
        
        # Check sample structure
        sample = train_data[0]
        assert "input_ids" in sample
        assert "attention_mask" in sample
        assert "labels" in sample
        assert len(sample["input_ids"]) <= 32
