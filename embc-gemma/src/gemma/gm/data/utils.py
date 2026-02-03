"""
Utility functions for data processing in EMBC Gemma.

This module provides helper functions for common data processing tasks.
"""

import os
import json
import numpy as np
import jax
import jax.numpy as jnp
from typing import Any, Dict, List, Optional, Tuple, Union, Sequence
from pathlib import Path
import tensorflow as tf
import tensorflow_datasets as tfds
from tqdm.auto import tqdm


def to_numpy(x: Any) -> np.ndarray:
    """
    Convert input to numpy array.
    
    Args:
        x: Input data (can be jax.Array, tf.Tensor, list, etc.)
        
    Returns:
        Numpy array
    """
    if isinstance(x, (jax.Array, jnp.ndarray)):
        return np.array(x)
    elif isinstance(x, tf.Tensor):
        return x.numpy()
    elif isinstance(x, (list, tuple)):
        return np.array(x)
    return x


def to_jax(x: Any) -> jnp.ndarray:
    """
    Convert input to JAX array.
    
    Args:
        x: Input data (can be numpy array, tf.Tensor, list, etc.)
        
    Returns:
        JAX array
    """
    if isinstance(x, jnp.ndarray):
        return x
    return jnp.array(to_numpy(x))


def normalize(x: np.ndarray, mean: float = 0.0, std: float = 1.0) -> np.ndarray:
    """
    Normalize data to have zero mean and unit variance.
    
    Args:
        x: Input data
        mean: Target mean
        std: Target standard deviation
        
    Returns:
        Normalized data
    """
    return (x - x.mean()) / (x.std() + 1e-8) * std + mean


def split_dataset(
    dataset: List[Dict[str, Any]], 
    train_ratio: float = 0.8,
    val_ratio: float = 0.1,
    test_ratio: float = 0.1,
    shuffle: bool = True,
    seed: int = 42
) -> Tuple[List[Dict[str, Any]], List[Dict[str, Any]], List[Dict[str, Any]]]:
    """
    Split dataset into train/validation/test sets.
    
    Args:
        dataset: List of data samples
        train_ratio: Ratio of training data
        val_ratio: Ratio of validation data
        test_ratio: Ratio of test data
        shuffle: Whether to shuffle the data before splitting
        seed: Random seed for reproducibility
        
    Returns:
        Tuple of (train_data, val_data, test_data)
    """
    assert abs((train_ratio + val_ratio + test_ratio) - 1.0) < 1e-6, \
        "Ratios must sum to 1.0"
    
    if shuffle:
        rng = np.random.RandomState(seed)
        indices = rng.permutation(len(dataset))
        dataset = [dataset[i] for i in indices]
    
    n = len(dataset)
    train_end = int(n * train_ratio)
    val_end = train_end + int(n * val_ratio)
    
    return (
        dataset[:train_end],
        dataset[train_end:val_end],
        dataset[val_end:]
    )


def load_jsonl(file_path: Union[str, Path]) -> List[Dict[str, Any]]:
    """
    Load data from a JSON Lines file.
    
    Args:
        file_path: Path to the JSONL file
        
    Returns:
        List of dictionaries
    """
    with open(file_path, 'r', encoding='utf-8') as f:
        return [json.loads(line) for line in f]


def save_jsonl(data: List[Dict[str, Any]], file_path: Union[str, Path]):
    """
    Save data to a JSON Lines file.
    
    Args:
        data: List of dictionaries to save
        file_path: Path to save the file
    """
    with open(file_path, 'w', encoding='utf-8') as f:
        for item in data:
            f.write(json.dumps(item, ensure_ascii=False) + '\n')


def load_tfds_dataset(
    name: str,
    split: str = "train",
    data_dir: Optional[str] = None,
    **kwargs
) -> tf.data.Dataset:
    """
    Load a dataset from TensorFlow Datasets.
    
    Args:
        name: Name of the dataset
        split: Dataset split (e.g., 'train', 'test', 'train[:80%]')
        data_dir: Directory to store the dataset
        **kwargs: Additional arguments to pass to tfds.load()
        
    Returns:
        tf.data.Dataset
    """
    return tfds.load(name, split=split, data_dir=data_dir, **kwargs)


def convert_tfds_to_dicts(
    dataset: tf.data.Dataset,
    max_samples: Optional[int] = None,
    show_progress: bool = True
) -> List[Dict[str, Any]]:
    """
    Convert a tf.data.Dataset to a list of dictionaries.
    
    Args:
        dataset: Input dataset
        max_samples: Maximum number of samples to convert
        show_progress: Whether to show a progress bar
        
    Returns:
        List of dictionaries
    """
    result = []
    iterator = dataset.as_numpy_iterator()
    
    if show_progress:
        try:
            total = len(dataset)
            if max_samples is not None:
                total = min(total, max_samples)
            iterator = tqdm(iterator, total=total, desc="Converting TFDS dataset")
        except (TypeError, tf.errors.UnknownError):
            # Handle case where len() is not supported
            pass
    
    for i, example in enumerate(iterator):
        if max_samples is not None and i >= max_samples:
            break
            
        # Convert numpy arrays to lists for JSON serialization
        example_dict = {}
        for k, v in example.items():
            if isinstance(v, (np.ndarray, np.generic)):
                example_dict[k] = v.tolist()
            else:
                example_dict[k] = v
                
        result.append(example_dict)
    
    return result


def create_dummy_dataset(
    num_samples: int = 1000,
    max_length: int = 512,
    vocab_size: int = 32000,
    seed: int = 42
) -> List[Dict[str, Any]]:
    """
    Create a dummy dataset for testing.
    
    Args:
        num_samples: Number of samples to generate
        max_length: Maximum sequence length
        vocab_size: Vocabulary size
        seed: Random seed
        
    Returns:
        List of dummy samples
    """
    rng = np.random.RandomState(seed)
    
    dataset = []
    for _ in range(num_samples):
        length = rng.randint(10, max_length + 1)
        input_ids = rng.randint(0, vocab_size, size=length).tolist()
        attention_mask = [1] * length
        labels = input_ids[1:] + [0]  # Shifted by one for language modeling
        
        dataset.append({
            "input_ids": input_ids,
            "attention_mask": attention_mask,
            "labels": labels
        })
    
    return dataset


def save_dummy_dataset(
    output_dir: Union[str, Path],
    num_samples: int = 1000,
    max_length: int = 512,
    vocab_size: int = 32000,
    seed: int = 42
):
    """
    Create and save a dummy dataset to disk.
    
    Args:
        output_dir: Directory to save the dataset
        num_samples: Number of samples to generate
        max_length: Maximum sequence length
        vocab_size: Vocabulary size
        seed: Random seed
    """
    output_dir = Path(output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    
    # Create and save train/val/test splits
    dataset = create_dummy_dataset(num_samples, max_length, vocab_size, seed)
    train, val, test = split_dataset(
        dataset,
        train_ratio=0.8,
        val_ratio=0.1,
        test_ratio=0.1,
        shuffle=True,
        seed=seed
    )
    
    # Save splits
    save_jsonl(train, output_dir / "train.jsonl")
    save_jsonl(val, output_dir / "validation.jsonl")
    save_jsonl(test, output_dir / "test.jsonl")
    
    # Save dataset info
    info = {
        "num_samples": num_samples,
        "max_length": max_length,
        "vocab_size": vocab_size,
        "seed": seed,
        "splits": {
            "train": len(train),
            "validation": len(val),
            "test": len(test)
        }
    }
    
    with open(output_dir / "dataset_info.json", 'w', encoding='utf-8') as f:
        json.dump(info, f, indent=2)
    
    print(f"Saved dummy dataset to {output_dir}")
    return info
