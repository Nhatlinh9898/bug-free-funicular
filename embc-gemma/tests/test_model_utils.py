"""
Tests for model utility functions.
"""

import jax
import jax.numpy as jnp
import numpy as np
import pytest
from jax import random

class TestModelUtils:
    """Test class for model utility functions."""
    
    @pytest.fixture
    def model_config(self):
        """Cấu hình mô hình mẫu cho testing."""
        return {
            "hidden_size": 64,
            "num_attention_heads": 2,
            "num_hidden_layers": 2,
            "intermediate_size": 256,
            "vocab_size": 1000,
            "max_position_embeddings": 512,
            "rms_norm_eps": 1e-6,
        }
    
    def test_initialize_model_params(self, model_config):
        """Test khởi tạo tham số mô hình."""
        from embc_gemma.model_utils import initialize_model_params
        
        # Khởi tạo tham số
        rng = random.PRNGKey(0)
        params = initialize_model_params(rng, model_config)
        
        # Kiểm tra cấu trúc tham số
        assert "transformer" in params
        assert "lm_head" in params
        
        # Kiểm tra shape của các tham số
        assert params["lm_head"]["kernel"].shape == (model_config["hidden_size"], model_config["vocab_size"])
        
        # Kiểm tra số lượng layer
        assert len(params["transformer"]["layers"]) == model_config["num_hidden_layers"]
    
    def test_apply_model(self, model_config):
        """Test áp dụng mô hình lên dữ liệu đầu vào."""
        from embc_gemma.model_utils import initialize_model_params, apply_model
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Khởi tạo mô hình và tham số
        model = GemmaForCausalLM(model_config)
        rng = random.PRNGKey(0)
        params = initialize_model_params(rng, model_config)
        
        # Tạo dữ liệu đầu vào
        input_ids = jnp.ones((2, 10), dtype=jnp.int32)  # batch_size=2, seq_len=10
        
        # Áp dụng mô hình
        rng, dropout_rng = random.split(rng)
        output = apply_model(model, params, input_ids, dropout_rng=dropout_rng)
        
        # Kiểm tra kết quả
        assert "logits" in output
        assert output["logits"].shape == (2, 10, model_config["vocab_size"])
    
    def test_generate_text(self, model_config):
        """Test sinh văn bản."""
        from embc_gemma.model_utils import initialize_model_params, generate_text
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Khởi tạo mô hình và tham số
        model = GemmaForCausalLM(model_config)
        rng = random.PRNGKey(0)
        params = initialize_model_params(rng, model_config)
        
        # Tạo dữ liệu đầu vào
        input_ids = jnp.array([[1, 2, 3]], dtype=jnp.int32)  # batch_size=1, seq_len=3
        
        # Sinh văn bản
        rng, generate_rng = random.split(rng)
        generated_ids = generate_text(
            model=model,
            params=params,
            input_ids=input_ids,
            max_length=10,
            temperature=0.7,
            rng=generate_rng,
        )
        
        # Kiểm tra kết quả
        assert generated_ids.shape == (1, 10)  # batch_size=1, max_length=10
        assert jnp.all(generated_ids[:, :3] == input_ids)  # Phần đầu phải giống input
    
    def test_apply_attention_mask(self):
        """Test áp dụng attention mask."""
        from embc_gemma.model_utils import apply_attention_mask
        
        # Tạo dữ liệu đầu vào
        attention_scores = jnp.ones((2, 3, 4, 4))  # [batch_size, num_heads, seq_len, seq_len]
        attention_mask = jnp.array([
            [1, 1, 1, 0],  # Sequence 1: độ dài thực 3
            [1, 1, 0, 0],  # Sequence 2: độ dài thực 2
        ], dtype=jnp.int32)
        
        # Áp dụng mask
        masked_scores = apply_attention_mask(attention_scores, attention_mask)
        
        # Kiểm tra kết quả
        assert masked_scores.shape == attention_scores.shape
        
        # Kiểm tra các vị trí bị mask có giá trị rất nhỏ
        assert jnp.all(masked_scores[0, :, 3, :] < -1e9)  # Padding ở sequence 1
        assert jnp.all(masked_scores[1, :, 2:, :] < -1e9)  # Padding ở sequence 2
    
    def test_apply_rotary_embeddings(self):
        """Test áp dụng rotary position embeddings."""
        from embc_gemma.model_utils import apply_rotary_embeddings
        
        # Tạo dữ liệu đầu vào
        x = jnp.ones((2, 5, 4, 8))  # [batch_size, seq_len, num_heads, head_dim]
        
        # Áp dụng rotary embeddings
        rotated = apply_rotary_embeddings(x)
        
        # Kiểm tra kết quả
        assert rotated.shape == x.shape
        
        # Kiểm tra tính bảo toàn chuẩn
        norms_original = jnp.linalg.norm(x, axis=-1)
        norms_rotated = jnp.linalg.norm(rotated, axis=-1)
        assert jnp.allclose(norms_original, norms_rotated, atol=1e-6)
    
    def test_mlp_forward(self, model_config):
        """Test MLP layer."""
        from embc_gemma.model_utils import MLP, initialize_mlp_params
        
        # Khởi tạo tham số
        rng = random.PRNGKey(0)
        params = initialize_mlp_params(
            rng,
            input_dim=model_config["hidden_size"],
            intermediate_dim=model_config["intermediate_size"],
            output_dim=model_config["hidden_size"]
        )
        
        # Tạo dữ liệu đầu vào
        x = jnp.ones((2, 10, model_config["hidden_size"]))  # [batch_size, seq_len, hidden_size]
        
        # Áp dụng MLP
        mlp = MLP()
        output = mlp.apply({"params": params}, x)
        
        # Kiểm tra kết quả
        assert output.shape == x.shape
    
    def test_attention_forward(self, model_config):
        """Test attention layer."""
        from embc_gemma.model_utils import MultiHeadAttention, initialize_attention_params
        
        # Khởi tạo tham số
        rng = random.PRNGKey(0)
        params = initialize_attention_params(
            rng,
            hidden_size=model_config["hidden_size"],
            num_heads=model_config["num_attention_heads"]
        )
        
        # Tạo dữ liệu đầu vào
        batch_size, seq_len = 2, 10
        x = jnp.ones((batch_size, seq_len, model_config["hidden_size"]))
        attention_mask = jnp.ones((batch_size, seq_len), dtype=jnp.int32)
        
        # Áp dụng attention
        attention = MultiHeadAttention()
        rng, dropout_rng = random.split(rng)
        output = attention.apply(
            {"params": params},
            x,
            attention_mask,
            rngs={"dropout": dropout_rng}
        )
        
        # Kiểm tra kết quả
        assert output["output"].shape == x.shape
        assert "attention_weights" in output
        assert output["attention_weights"].shape == (
            batch_size,
            model_config["num_attention_heads"],
            seq_len,
            seq_len
        )
