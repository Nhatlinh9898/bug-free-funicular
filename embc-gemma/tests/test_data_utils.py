"""
Tests for data utility functions.
"""

import os
import tempfile
from pathlib import Path

import pytest
import numpy as np
import jax.numpy as jnp
from jax import random

class TestDataUtils:
    """Test class for data utility functions."""
    
    @pytest.fixture
    def sample_dataset(self):
        """Tạo dataset mẫu cho testing."""
        return [
            {"input_ids": [1, 2, 3], "labels": [2, 3, 4]},
            {"input_ids": [4, 5, 6, 7], "labels": [5, 6, 7, 8]},
            {"input_ids": [8, 9], "labels": [9, 10]},
        ]
    
    def test_create_dataloader(self, sample_dataset):
        """Test tạo dataloader từ dataset."""
        from embc_gemma.data_utils import create_dataloader
        
        batch_size = 2
        dataloader = create_dataloader(sample_dataset, batch_size=batch_size)
        
        # Kiểm tra số lượng batch
        batches = list(dataloader)
        assert len(batches) == 2  # 3 mẫu / batch_size=2 -> 2 batch
        
        # Kiểm tra kích thước batch
        assert len(batches[0]["input_ids"]) == batch_size
        assert len(batches[1]["input_ids"]) == 1  # Batch cuối chỉ còn 1 mẫu
    
    def test_pad_sequences(self):
        """Test hàm padding chuỗi."""
        from embc_gemma.data_utils import pad_sequences
        
        sequences = [
            [1, 2, 3],
            [4, 5],
            [6, 7, 8, 9],
        ]
        
        padded, mask = pad_sequences(sequences, max_length=5, pad_value=0)
        
        # Kiểm tra kích thước
        assert padded.shape == (3, 5)
        assert mask.shape == (3, 5)
        
        # Kiểm tra giá trị padding
        assert (padded[0] == [1, 2, 3, 0, 0]).all()
        assert (padded[1] == [4, 5, 0, 0, 0]).all()
        assert (padded[2] == [6, 7, 8, 9, 0]).all()
        
        # Kiểm tra mask
        assert (mask[0] == [1, 1, 1, 0, 0]).all()
        assert (mask[1] == [1, 1, 0, 0, 0]).all()
        assert (mask[2] == [1, 1, 1, 1, 0]).all()
    
    def test_tokenize_function(self):
        """Test hàm tokenize."""
        from embc_gemma.data_utils import tokenize_function
        
        examples = {
            "text": ["Xin chào", "Đây là test"],
        }
        
        # Mock tokenizer
        class MockTokenizer:
            def __call__(self, texts, **kwargs):
                return {"input_ids": [[1, 2], [3, 4, 5]]}
        
        tokenizer = MockTokenizer()
        
        # Thực hiện tokenize
        result = tokenize_function(examples, tokenizer=tokenizer, max_length=128)
        
        # Kiểm tra kết quả
        assert "input_ids" in result
        assert len(result["input_ids"]) == 2
    
    def test_preprocess_datasets(self, tmp_path):
        """Test tiền xử lý dataset."""
        from datasets import Dataset
        from embc_gemma.data_utils import preprocess_datasets
        
        # Tạo dataset mẫu
        train_data = [{"text": f"Sample text {i}"} for i in range(10)]
        val_data = [{"text": f"Val text {i}"} for i in range(5)]
        
        train_dataset = Dataset.from_list(train_data)
        val_dataset = Dataset.from_list(val_data)
        
        # Mock tokenizer
        class MockTokenizer:
            def __call__(self, texts, **kwargs):
                return {"input_ids": [[1] * 5] * len(texts)}
            
            def save_pretrained(self, path):
                (Path(path) / "tokenizer.json").write_text("{}")
        
        tokenizer = MockTokenizer()
        
        # Thực hiện tiền xử lý
        processed = preprocess_datasets(
            train_dataset=train_dataset,
            val_dataset=val_dataset,
            tokenizer=tokenizer,
            max_length=128,
            preprocessing_num_workers=1,
            output_dir=tmp_path
        )
        
        # Kiểm tra kết quả
        assert "train" in processed
        assert "validation" in processed
        assert len(processed["train"]) == 10
        assert len(processed["validation"]) == 5
        assert "input_ids" in processed["train"].features
    
    def test_get_dataloaders(self, tmp_path):
        """Test tạo dataloaders cho training."""
        from datasets import Dataset
        from embc_gemma.data_utils import get_dataloaders
        
        # Tạo dataset mẫu
        train_data = [{"input_ids": [1, 2, 3], "labels": [2, 3, 4]} for _ in range(10)]
        val_data = [{"input_ids": [4, 5, 6], "labels": [5, 6, 7]} for _ in range(5)]
        
        train_dataset = Dataset.from_list(train_data)
        val_dataset = Dataset.from_list(val_data)
        
        # Tạo dataloaders
        train_dl, val_dl = get_dataloaders(
            train_dataset=train_dataset,
            val_dataset=val_dataset,
            batch_size=4,
            max_length=128
        )
        
        # Kiểm tra dataloaders
        batch = next(iter(train_dl))
        assert "input_ids" in batch
        assert "labels" in batch
        assert batch["input_ids"].shape[0] == 4  # batch_size
        
        val_batch = next(iter(val_dl))
        assert "input_ids" in val_batch
        assert "labels" in val_batch
    
    def test_create_dummy_dataset(self):
        """Test tạo dataset giả lập."""
        from embc_gemma.data_utils import create_dummy_dataset
        
        num_samples = 5
        max_length = 10
        vocab_size = 1000
        
        dataset = create_dummy_dataset(
            num_samples=num_samples,
            max_length=max_length,
            vocab_size=vocab_size
        )
        
        # Kiểm tra kích thước dataset
        assert len(dataset) == num_samples
        
        # Kiểm tra cấu trúc mỗi mẫu
        sample = dataset[0]
        assert "input_ids" in sample
        assert "labels" in sample
        assert len(sample["input_ids"]) <= max_length
        assert len(sample["labels"]) <= max_length
        
        # Kiểm tra giá trị trong khoảng vocab_size
        assert all(0 <= x < vocab_size for x in sample["input_ids"])
        assert all(0 <= x < vocab_size for x in sample["labels"])
