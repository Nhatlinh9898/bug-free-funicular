"""
Vietnamese Language Datasets

This module provides utilities for loading and processing Vietnamese language datasets
for various NLP tasks such as text classification, named entity recognition, and more.
"""

import os
import json
import csv
import random
from typing import List, Dict, Any, Optional, Tuple, Union, Callable
from dataclasses import dataclass, field
from pathlib import Path
import logging
import datasets
from datasets import Dataset, DatasetDict, load_dataset

# Try to import optional dependencies
try:
    import pandas as pd
    PANDAS_AVAILABLE = True
except ImportError:
    PANDAS_AVAILABLE = False
    logging.warning(
        "pandas package not found. Some functionality will be limited. "
        "Install with: pip install pandas"
    )

# Default dataset paths and configurations
DEFAULT_CACHE_DIR = os.path.join(os.path.expanduser("~"), ".cache", "embc_gemma", "datasets")

@dataclass
class DatasetConfig:
    """Configuration for loading and processing datasets."""
    # General settings
    name: str = ""
    cache_dir: str = DEFAULT_CACHE_DIR
    split: str = "train"
    shuffle: bool = False
    seed: int = 42
    
    # Text processing
    text_column: str = "text"
    label_column: str = "label"
    max_length: Optional[int] = None
    truncation: bool = True
    padding: bool = True
    
    # Dataset specific settings
    dataset_kwargs: Dict[str, Any] = field(default_factory=dict)
    
    # For custom datasets
    data_files: Optional[Union[str, List[str], Dict[str, Union[str, List[str]]]]] = None
    data_dir: Optional[str] = None
    
    # For text classification
    label_names: Optional[List[str]] = None
    
    # For sequence labeling
    token_level: bool = False
    tokenizer: Optional[Any] = None
    
    # For data augmentation
    augment: bool = False
    augment_config: Dict[str, Any] = field(default_factory=dict)
    
    # For data balancing
    balance: bool = False
    balance_strategy: str = "oversample"  # 'oversample', 'undersample', 'smote'
    
    # For data splitting
    train_size: float = 0.8
    val_size: float = 0.1
    test_size: float = 0.1

class VietnameseDataset:
    """
    A class to handle Vietnamese language datasets with various formats and tasks.
    
    This class provides utilities for loading, processing, and augmenting
    Vietnamese language datasets for NLP tasks.
    """
    
    # Dictionary of supported datasets and their configurations
    SUPPORTED_DATASETS = {
        # Text Classification
        "vietnamese_news": {
            "hf_name": "vietgpt/vietnamese_news",
            "description": "Vietnamese news articles with categories",
            "text_column": "content",
            "label_column": "category",
            "splits": ["train", "validation", "test"],
            "label_names": [
                "thoi-su", "the-gioi", "kinh-doanh", "giai-tri", 
                "the-thao", "phap-luat", "giao-duc", "suc-khoe"
            ]
        },
        "vietnamese_students_feedback": {
            "hf_name": "wonrax/phobert-base-vietnamese-sentiment",
            "description": "Vietnamese students' feedback with sentiment labels",
            "text_column": "text",
            "label_column": "label",
            "splits": ["train", "validation", "test"],
            "label_names": ["negative", "neutral", "positive"]
        },
        
        # Named Entity Recognition
        "vlsp2016_ner": {
            "hf_name": "vlsp2016_ner",
            "description": "VLSP 2016 Named Entity Recognition dataset",
            "text_column": "tokens",
            "label_column": "ner_tags",
            "splits": ["train", "validation", "test"],
            "token_level": True
        },
        
        # Question Answering
        "vi_quad": {
            "hf_name": "squad_v2",
            "config_name": "vi",
            "description": "Vietnamese Question Answering dataset based on SQuAD 2.0",
            "splits": ["train", "validation"],
            "context_column": "context",
            "question_column": "question",
            "answer_column": "answers"
        },
        
        # Text Summarization
        "vietnews": {
            "hf_name": "vietnews",
            "description": "Vietnamese news articles with summaries",
            "splits": ["train", "validation", "test"],
            "text_column": "document",
            "summary_column": "summary"
        },
        
        # Text Generation
        "open_vietnamese_news": {
            "hf_name": "open_vietnamese_news",
            "description": "Large collection of Vietnamese news articles",
            "splits": ["train", "validation", "test"],
            "text_column": "text"
        }
    }
    
    def __init__(self, config: Optional[DatasetConfig] = None):
        """Initialize the dataset with the given configuration."""
        self.config = config or DatasetConfig()
        self.dataset = None
        self.label_encoder = None
        self.tokenizer = None
        self._is_loaded = False
        
        # Set random seed for reproducibility
        if self.config.seed is not None:
            random.seed(self.config.seed)
            
        # Create cache directory if it doesn't exist
        os.makedirs(self.config.cache_dir, exist_ok=True)
    
    @classmethod
    def list_available_datasets(cls) -> Dict[str, Dict[str, Any]]:
        """
        List all available datasets with their configurations.
        
        Returns:
            Dictionary of dataset names and their configurations
        """
        return cls.SUPPORTED_DATASETS
    
    def load_dataset(self, name: Optional[str] = None, **kwargs) -> 'VietnameseDataset':
        """
        Load a dataset by name or configuration.
        
        Args:
            name: Name of the dataset to load (must be in SUPPORTED_DATASETS)
            **kwargs: Additional arguments to override the config
            
        Returns:
            self for method chaining
        """
        # Update config with any provided kwargs
        for key, value in kwargs.items():
            if hasattr(self.config, key):
                setattr(self.config, value)
        
        # If name is provided, update config
        if name is not None:
            self.config.name = name
            
        # Check if dataset is supported
        if self.config.name not in self.SUPPORTED_DATASETS and not self.config.data_files:
            raise ValueError(
                f"Dataset '{self.config.name}' is not supported. "
                f"Available datasets: {', '.join(self.SUPPORTED_DATASETS.keys())}"
            )
        
        dataset_info = self.SUPPORTED_DATASETS.get(self.config.name, {})
        
        try:
            # Load from Hugging Face datasets
            if self.config.name in self.SUPPORTED_DATASETS:
                hf_name = dataset_info.get("hf_name", self.config.name)
                config_name = dataset_info.get("config_name")
                
                # Load the dataset
                self.dataset = load_dataset(
                    hf_name,
                    config_name,
                    cache_dir=self.config.cache_dir,
                    **self.config.dataset_kwargs
                )
            # Load from local files
            elif self.config.data_files:
                self.dataset = load_dataset(
                    self.config.data_files,
                    data_dir=self.config.data_dir,
                    cache_dir=self.config.cache_dir,
                    **self.config.dataset_kwargs
                )
            else:
                raise ValueError("No dataset name or data files provided.")
            
            # Update config with dataset info
            if not self.config.label_names and "label_names" in dataset_info:
                self.config.label_names = dataset_info["label_names"]
                
            if not self.config.text_column and "text_column" in dataset_info:
                self.config.text_column = dataset_info["text_column"]
                
            if not self.config.label_column and "label_column" in dataset_info:
                self.config.label_column = dataset_info["label_column"]
            
            # Apply dataset transformations
            self._process_dataset()
            
            self._is_loaded = True
            return self
            
        except Exception as e:
            raise RuntimeError(f"Failed to load dataset '{self.config.name}': {str(e)}")
    
    def _process_dataset(self):
        """Process the loaded dataset based on the configuration."""
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
        
        # Filter dataset if needed
        if self.config.split and self.config.split in self.dataset:
            self.dataset = self.dataset[self.config.split]
        
        # Shuffle the dataset if requested
        if self.config.shuffle:
            self.dataset = self.dataset.shuffle(seed=self.config.seed)
        
        # Apply data balancing if requested
        if self.config.balance and self.config.label_column in self.dataset.column_names:
            self._balance_dataset()
        
        # Apply data augmentation if requested
        if self.config.augment:
            self._augment_dataset()
    
    def _balance_dataset(self):
        """Balance the dataset using the specified strategy."""
        if not PANDAS_AVAILABLE:
            raise ImportError("pandas is required for dataset balancing. Install with: pip install pandas")
        
        import pandas as pd
        from collections import Counter
        
        # Convert to pandas DataFrame
        df = pd.DataFrame(self.dataset)
        
        # Get class distribution
        class_counts = Counter(df[self.config.label_column])
        max_count = max(class_counts.values())
        
        # Apply balancing strategy
        if self.config.balance_strategy == "oversample":
            # Oversample minority classes
            balanced_dfs = []
            for class_label, count in class_counts.items():
                class_df = df[df[self.config.label_column] == class_label]
                if count < max_count:
                    # Sample with replacement to match the majority class
                    class_df = class_df.sample(
                        n=max_count,
                        replace=True,
                        random_state=self.config.seed
                    )
                balanced_dfs.append(class_df)
            
            # Combine and shuffle
            balanced_df = pd.concat(balanced_dfs).sample(frac=1, random_state=self.config.seed)
            
        elif self.config.balance_strategy == "undersample":
            # Undersample majority classes
            min_count = min(class_counts.values())
            balanced_dfs = []
            for class_label in class_counts:
                class_df = df[df[self.config.label_column] == class_label]
                if len(class_df) > min_count:
                    # Sample without replacement to match the minority class
                    class_df = class_df.sample(
                        n=min_count,
                        replace=False,
                        random_state=self.config.seed
                    )
                balanced_dfs.append(class_df)
            
            # Combine and shuffle
            balanced_df = pd.concat(balanced_dfs).sample(frac=1, random_state=self.config.seed)
            
        elif self.config.balance_strategy == "smote":
            # Apply SMOTE for oversampling
            try:
                from imblearn.over_sampling import SMOTE
            except ImportError:
                raise ImportError(
                    "imbalanced-learn is required for SMOTE. "
                    "Install with: pip install imbalanced-learn"
                )
            
            # Convert text to numerical features (simple TF-IDF)
            from sklearn.feature_extraction.text import TfidfVectorizer
            
            vectorizer = TfidfVectorizer()
            X = vectorizer.fit_transform(df[self.config.text_column])
            y = df[self.config.label_column]
            
            # Apply SMOTE
            smote = SMOTE(random_state=self.config.seed)
            X_resampled, y_resampled = smote.fit_resample(X, y)
            
            # Convert back to DataFrame
            balanced_df = pd.DataFrame({
                self.config.text_column: [" ".join([f"{word}" for word in doc.split() if word in vectorizer.vocabulary_])
                                        for doc in vectorizer.inverse_transform(X_resampled)],
                self.config.label_column: y_resampled
            })
            
        else:
            raise ValueError(f"Unknown balancing strategy: {self.config.balance_strategy}")
        
        # Convert back to Dataset
        self.dataset = Dataset.from_pandas(balanced_df)
    
    def _augment_dataset(self):
        """Apply data augmentation to the dataset."""
        # TODO: Implement data augmentation for Vietnamese text
        # This could include:
        # - Synonym replacement
        # - Random insertion/deletion
        # - Back-translation
        # - etc.
        pass
    
    def split_train_val_test(
        self,
        train_size: Optional[float] = None,
        val_size: Optional[float] = None,
        test_size: Optional[float] = None,
        shuffle: Optional[bool] = None,
        stratify_by_column: Optional[str] = None,
        seed: Optional[int] = None
    ) -> Dict[str, Dataset]:
        """
        Split the dataset into train, validation, and test sets.
        
        Args:
            train_size: Size of the training set (float between 0 and 1)
            val_size: Size of the validation set (float between 0 and 1)
            test_size: Size of the test set (float between 0 and 1)
            shuffle: Whether to shuffle the data before splitting
            stratify_by_column: Column to use for stratified splitting
            seed: Random seed for reproducibility
            
        Returns:
            Dictionary containing 'train', 'validation', and 'test' datasets
        """
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
            
        # Update config with provided values or use defaults
        train_size = train_size if train_size is not None else self.config.train_size
        val_size = val_size if val_size is not None else self.config.val_size
        test_size = test_size if test_size is not None else self.config.test_size
        shuffle = shuffle if shuffle is not None else self.config.shuffle
        seed = seed if seed is not None else self.config.seed
        
        # Validate split sizes
        total = train_size + val_size + test_size
        if not (0.99 <= total <= 1.01):  # Allow for floating point errors
            # Normalize the sizes
            total = train_size + val_size + test_size
            train_size /= total
            val_size /= total
            test_size /= total
        
        # Convert to DatasetDict
        if isinstance(self.dataset, DatasetDict):
            return self.dataset
            
        # Split the dataset
        if stratify_by_column and stratify_by_column in self.dataset.column_names:
            # Stratified split
            try:
                from sklearn.model_selection import train_test_split
            except ImportError:
                raise ImportError("scikit-learn is required for stratified splitting. Install with: pip install scikit-learn")
            
            # Convert to pandas for easier splitting
            df = self.dataset.to_pandas()
            
            # First split: train vs temp (val + test)
            train_df, temp_df = train_test_split(
                df,
                train_size=train_size,
                stratify=df[stratify_by_column],
                random_state=seed,
                shuffle=shuffle
            )
            
            # Second split: val vs test
            val_ratio = val_size / (val_size + test_size)
            val_df, test_df = train_test_split(
                temp_df,
                train_size=val_ratio,
                stratify=temp_df[stratify_by_column],
                random_state=seed,
                shuffle=shuffle
            )
            
            # Convert back to Dataset
            self.dataset = DatasetDict({
                'train': Dataset.from_pandas(train_df),
                'validation': Dataset.from_pandas(val_df),
                'test': Dataset.from_pandas(test_df)
            })
            
        else:
            # Simple random split
            if shuffle:
                dataset = self.dataset.shuffle(seed=seed)
            else:
                dataset = self.dataset
                
            # Calculate split indices
            total_size = len(dataset)
            train_end = int(train_size * total_size)
            val_end = train_end + int(val_size * total_size)
            
            # Split the dataset
            train_data = dataset.select(range(train_end))
            val_data = dataset.select(range(train_end, val_end))
            test_data = dataset.select(range(val_end, total_size))
            
            self.dataset = DatasetDict({
                'train': train_data,
                'validation': val_data,
                'test': test_data
            })
        
        return self.dataset
    
    def get_class_weights(self) -> Dict[int, float]:
        """
        Calculate class weights for imbalanced datasets.
        
        Returns:
            Dictionary mapping class indices to their weights
        """
        if self.dataset is None or self.config.label_column not in self.dataset.column_names:
            raise ValueError("Dataset not loaded or no label column specified.")
            
        from collections import Counter
        import numpy as np
        
        # Get class counts
        labels = self.dataset[self.config.label_column]
        class_counts = Counter(labels)
        
        # Calculate weights
        total = sum(class_counts.values())
        num_classes = len(class_counts)
        
        # Inverse frequency weighting
        weights = {}
        for label, count in class_counts.items():
            weights[label] = total / (num_classes * count)
            
        return weights
    
    def to_tf_dataset(
        self,
        tokenizer: Any,
        max_length: Optional[int] = None,
        batch_size: int = 32,
        shuffle: bool = False,
        include_labels: bool = True
    ) -> 'tf.data.Dataset':
        """
        Convert the dataset to a TensorFlow Dataset.
        
        Args:
            tokenizer: Tokenizer to use for encoding
            max_length: Maximum sequence length
            batch_size: Batch size
            shuffle: Whether to shuffle the dataset
            include_labels: Whether to include labels in the output
            
        Returns:
            TensorFlow Dataset
        """
        try:
            import tensorflow as tf
        except ImportError:
            raise ImportError("TensorFlow is required. Install with: pip install tensorflow")
            
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
            
        max_length = max_length or self.config.max_length
        
        def encode(examples):
            """Tokenize the examples."""
            return tokenizer(
                examples[self.config.text_column],
                truncation=self.config.truncation,
                padding='max_length' if self.config.padding else False,
                max_length=max_length,
                return_tensors="tf"
            )
        
        # Tokenize the dataset
        tokenized_dataset = self.dataset.map(
            encode,
            batched=True,
            remove_columns=self.dataset.column_names
        )
        
        # Convert to TensorFlow format
        tf_dataset = tokenized_dataset.to_tf_dataset(
            columns=["input_ids", "attention_mask"],
            label_cols=[self.config.label_column] if include_labels and self.config.label_column in self.dataset.column_names else None,
            batch_size=batch_size,
            shuffle=shuffle
        )
        
        return tf_dataset
    
    def to_torch_dataset(
        self,
        tokenizer: Any,
        max_length: Optional[int] = None,
        batch_size: int = 32,
        shuffle: bool = False,
        include_labels: bool = True
    ) -> 'torch.utils.data.DataLoader':
        """
        Convert the dataset to a PyTorch DataLoader.
        
        Args:
            tokenizer: Tokenizer to use for encoding
            max_length: Maximum sequence length
            batch_size: Batch size
            shuffle: Whether to shuffle the dataset
            include_labels: Whether to include labels in the output
            
        Returns:
            PyTorch DataLoader
        """
        try:
            import torch
            from torch.utils.data import DataLoader
        except ImportError:
            raise ImportError("PyTorch is required. Install with: pip install torch")
            
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
            
        max_length = max_length or self.config.max_length
        
        def collate_fn(batch):
            """Collate function for the DataLoader."""
            texts = [item[self.config.text_column] for item in batch]
            
            # Tokenize the batch
            encoded = tokenizer(
                texts,
                truncation=self.config.truncation,
                padding='max_length' if self.config.padding else False,
                max_length=max_length,
                return_tensors="pt"
            )
            
            # Add labels if available
            if include_labels and self.config.label_column in batch[0]:
                labels = [item[self.config.label_column] for item in batch]
                if isinstance(labels[0], (int, float)):
                    labels = torch.tensor(labels, dtype=torch.long if isinstance(labels[0], int) else torch.float)
                encoded['labels'] = labels
            
            return encoded
        
        # Create DataLoader
        dataloader = DataLoader(
            self.dataset,
            batch_size=batch_size,
            shuffle=shuffle,
            collate_fn=collate_fn
        )
        
        return dataloader
    
    def __len__(self) -> int:
        """Return the number of examples in the dataset."""
        if self.dataset is None:
            return 0
        return len(self.dataset)
    
    def __getitem__(self, idx: int) -> Dict[str, Any]:
        """Get an example from the dataset by index."""
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
        return self.dataset[idx]
    
    def __iter__(self):
        """Iterate over the dataset."""
        if self.dataset is None:
            raise ValueError("No dataset loaded. Call load_dataset() first.")
        return iter(self.dataset)

# Default dataset instance for convenience
default_dataset = VietnameseDataset()
