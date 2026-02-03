"""
Test module for the Gemma tokenizer.
"""

import os
import tempfile
from pathlib import Path

import pytest
import numpy as np

class TestGemmaTokenizer:
    """Test class for Gemma tokenizer functionality."""
    
    @pytest.fixture
    def sample_text(self):
        """Mẫu văn bản để test tokenizer."""
        return "Xin chào, đây là một câu tiếng Việt để kiểm tra tokenizer."
    
    @pytest.fixture
    def tokenizer(self):
        """Tạo một instance của tokenizer cho testing."""
        from embc_gemma.tokenizer import Tokenizer
        return Tokenizer()
    
    def test_tokenizer_initialization(self, tokenizer):
        """Kiểm tra khởi tạo tokenizer."""
        assert tokenizer is not None
        assert hasattr(tokenizer, "encode")
        assert hasattr(tokenizer, "decode")
    
    def test_encode_decode(self, tokenizer, sample_text):
        """Kiểm tra encode và decode văn bản."""
        # Encode văn bản
        token_ids = tokenizer.encode(sample_text)
        
        # Kiểm tra kết quả encode
        assert isinstance(token_ids, list)
        assert all(isinstance(token_id, int) for token_id in token_ids)
        assert len(token_ids) > 0
        
        # Decode trở lại văn bản
        decoded_text = tokenizer.decode(token_ids)
        
        # Kiểm tra kết quả decode
        assert isinstance(decoded_text, str)
        assert len(decoded_text) > 0
    
    def test_batch_encode_decode(self, tokenizer):
        """Kiểm tra encode và decode hàng loạt."""
        texts = [
            "Xin chào, tôi là AI.",
            "Đây là câu thứ hai để kiểm tra.",
            "Và đây là câu thứ ba."
        ]
        
        # Encode hàng loạt
        batch_tokens = [tokenizer.encode(text) for text in texts]
        
        # Kiểm tra kết quả encode
        assert len(batch_tokens) == len(texts)
        
        # Decode hàng loạt và kiểm tra
        for i, tokens in enumerate(batch_tokens):
            decoded = tokenizer.decode(tokens)
            assert isinstance(decoded, str)
            assert len(decoded) > 0
    
    def test_special_tokens(self, tokenizer):
        """Kiểm tra xử lý các token đặc biệt."""
        # Kiểm tra các token đặc biệt
        special_text = "<|im_start|>Xin chào<|im_end|>"
        token_ids = tokenizer.encode(special_text)
        decoded_text = tokenizer.decode(token_ids)
        
        assert special_text in decoded_text
    
    def test_save_load_tokenizer(self, tokenizer, tmp_path):
        """Kiểm tra lưu và tải lại tokenizer."""
        # Lưu tokenizer
        save_path = tmp_path / "tokenizer"
        tokenizer.save_pretrained(save_path)
        
        # Kiểm tra file đã lưu
        assert (save_path / "tokenizer.json").exists()
        
        # Tải lại tokenizer
        from embc_gemma.tokenizer import Tokenizer
        loaded_tokenizer = Tokenizer.from_pretrained(save_path)
        
        # Kiểm tra tokenizer đã tải
        assert loaded_tokenizer is not None
        
        # Kiểm tra chức năng encode/decode
        test_text = "Kiểm tra lưu và tải tokenizer"
        assert tokenizer.decode(tokenizer.encode(test_text)) == \
               loaded_tokenizer.decode(loaded_tokenizer.encode(test_text))
