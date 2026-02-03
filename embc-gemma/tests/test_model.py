"""
Test module for Gemma model functionality.
"""

import pytest
import jax.numpy as jnp
from jax import random

# Skip nếu không có GPU
pytestmark = pytest.mark.skipif(
    not any(dev.platform == 'gpu' for dev in jax.devices()),
    reason="Yêu cầu GPU để chạy test mô hình"
)

class TestGemmaModel:
    """Test class cho các chức năng của mô hình Gemma."""
    
    @pytest.fixture
    def model_config(self):
        """Cấu hình mô hình mẫu cho testing."""
        return {
            "hidden_size": 256,
            "num_attention_heads": 4,
            "num_hidden_layers": 2,
            "intermediate_size": 1024,
            "vocab_size": 32000,
            "max_position_embeddings": 2048,
            "rms_norm_eps": 1e-6,
        }
    
    @pytest.fixture
    def input_data(self):
        """Dữ liệu đầu vào mẫu cho testing."""
        return {
            "input_ids": jnp.array([[1, 2, 3, 4, 5]], dtype=jnp.int32),
            "attention_mask": jnp.array([[1, 1, 1, 1, 1]], dtype=jnp.int32),
        }
    
    def test_model_initialization(self, model_config):
        """Kiểm tra khởi tạo mô hình."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Khởi tạo mô hình
        model = GemmaForCausalLM(config=model_config)
        
        # Kiểm tra các thành phần chính
        assert hasattr(model, "model")
        assert hasattr(model, "lm_head")
        assert model.config == model_config
    
    def test_model_forward_pass(self, model_config, input_data):
        """Kiểm tra lượt truyền forward của mô hình."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Khởi tạo mô hình và tham số
        model = GemmaForCausalLM(config=model_config)
        rng = random.PRNGKey(0)
        
        # Khởi tạo tham số
        params = model.init(rng, **input_data)
        
        # Thực hiện forward pass
        outputs = model.apply(params, **input_data)
        
        # Kiểm tra đầu ra
        assert isinstance(outputs, dict)
        assert "logits" in outputs
        assert outputs["logits"].shape == (1, 5, model_config["vocab_size"])
    
    def test_generate_text(self, model_config):
        """Kiểm tra chức năng sinh văn bản."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        from embc_gemma.tokenizer import Tokenizer
        
        # Khởi tạo mô hình và tokenizer
        model = GemmaForCausalLM(config=model_config)
        tokenizer = Tokenizer()
        
        # Dữ liệu đầu vào
        input_text = "Xin chào, "
        input_ids = tokenizer.encode(input_text)
        
        # Sinh văn bản
        generated_ids = model.generate(
            input_ids,
            max_length=20,
            num_return_sequences=1,
            temperature=0.7,
            do_sample=True,
        )
        
        # Giải mã kết quả
        generated_text = tokenizer.decode(generated_ids[0])
        
        # Kiểm tra kết quả
        assert isinstance(generated_text, str)
        assert len(generated_text) > len(input_text)
