"""
Integration tests for the EMBC Gemma project.
"""

import os
import tempfile
from pathlib import Path

import pytest
import jax
import jax.numpy as jnp
from jax import random

class TestEMBCGemmaIntegration:
    """Integration tests for EMBC Gemma components."""
    
    @pytest.fixture
    def model_config(self):
        """Cấu hình mô hình nhỏ cho testing."""
        return {
            "hidden_size": 128,
            "num_attention_heads": 2,
            "num_hidden_layers": 2,
            "intermediate_size": 512,
            "vocab_size": 5000,
            "max_position_embeddings": 1024,
            "rms_norm_eps": 1e-6,
        }
    
    @pytest.fixture
    def tokenizer(self):
        """Tạo một instance của tokenizer cho testing."""
        from embc_gemma.tokenizer import Tokenizer
        return Tokenizer()
    
    def test_end_to_end_training(self, model_config, tokenizer, tmp_path):
        """Kiểm tra quy trình huấn luyện từ đầu đến cuối."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        from embc_gemma.training_utils import (
            create_optimizer,
            compute_metrics,
            train_step,
        )
        from embc_gemma.data_utils import create_dummy_dataset
        
        # Tạo dữ liệu giả lập
        dataset = create_dummy_dataset(
            num_samples=10,
            max_length=32,
            vocab_size=model_config["vocab_size"],
        )
        
        # Khởi tạo mô hình và tham số
        model = GemmaForCausalLM(config=model_config)
        rng = random.PRNGKey(0)
        rng, init_rng = random.split(rng)
        params = model.init(init_rng, input_ids=dataset[0]["input_ids"][None])
        
        # Tạo optimizer
        optimizer = create_optimizer({
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
        })
        optimizer_state = optimizer.init(params)
        
        # Thực hiện một bước huấn luyện
        batch = {
            "input_ids": dataset[0]["input_ids"][None],
            "labels": dataset[0]["labels"][None],
        }
        
        rng, train_rng = random.split(rng)
        metrics, _ = train_step(
            optimizer_state,
            batch,
            model,
            train_rng
        )
        
        # Kiểm tra metrics
        assert "loss" in metrics
        assert "learning_rate" in metrics
        assert metrics["loss"] > 0
    
    def test_model_save_load(self, model_config, tmp_path):
        """Kiểm tra lưu và tải mô hình."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        from embc_gemma.checkpoint_utils import save_checkpoint, load_checkpoint
        
        # Tạo mô hình và tham số
        model = GemmaForCausalLM(config=model_config)
        rng = random.PRNGKey(0)
        params = model.init(rng, input_ids=jnp.ones((1, 10), dtype=jnp.int32))
        
        # Lưu checkpoint
        checkpoint_dir = tmp_path / "checkpoints"
        save_checkpoint(
            checkpoint_dir,
            {"model": params, "step": 0, "rng": rng},
            step=100
        )
        
        # Tải lại checkpoint
        loaded = load_checkpoint(checkpoint_dir, step=100)
        
        # Kiểm tra tham số
        assert "model" in loaded
        assert "step" in loaded
        assert loaded["step"] == 100
        
        # Kiểm tra cấu trúc tham số
        for k, v in params.items():
            assert k in loaded["model"]
            assert jax.tree_util.tree_all(
                jax.tree_map(
                    lambda x, y: x.shape == y.shape,
                    v,
                    loaded["model"][k]
                )
            )
    
    def test_generate_text(self, model_config, tokenizer):
        """Kiểm tra chức năng sinh văn bản."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Khởi tạo mô hình
        model = GemmaForCausalLM(config=model_config)
        
        # Tạo input
        input_text = "Xin chào, "
        input_ids = tokenizer.encode(input_text)
        
        # Sinh văn bản
        rng = random.PRNGKey(0)
        generated_ids = model.generate(
            jnp.array([input_ids]),
            max_length=20,
            rng=rng,
            temperature=0.7,
            top_k=50,
            top_p=0.95,
        )
        
        # Giải mã kết quả
        generated_text = tokenizer.decode(generated_ids[0].tolist())
        
        # Kiểm tra kết quả
        assert isinstance(generated_text, str)
        assert len(generated_text) > len(input_text)
    
    def test_fine_tuning_workflow(self, model_config, tmp_path):
        """Kiểm tra quy trình fine-tuning đầy đủ."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        from embc_gemma.training_utils import (
            create_optimizer,
            train_epoch,
            evaluate,
        )
        from embc_gemma.data_utils import create_dummy_dataset
        
        # Tạo dữ liệu giả lập
        train_dataset = create_dummy_dataset(
            num_samples=20,
            max_length=32,
            vocab_size=model_config["vocab_size"],
        )
        eval_dataset = create_dummy_dataset(
            num_samples=10,
            max_length=32,
            vocab_size=model_config["vocab_size"],
        )
        
        # Khởi tạo mô hình
        model = GemmaForCausalLM(config=model_config)
        rng = random.PRNGKey(0)
        
        # Tạo tham số ban đầu
        rng, init_rng = random.split(rng)
        params = model.init(init_rng, input_ids=train_dataset[0]["input_ids"][None])
        
        # Tạo optimizer
        optimizer = create_optimizer({
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
        })
        optimizer_state = optimizer.init(params)
        
        # Huấn luyện 1 epoch
        rng, train_rng = random.split(rng)
        trained_params, train_metrics = train_epoch(
            model,
            train_dataset,
            optimizer_state,
            train_rng,
            batch_size=4,
            grad_accum_steps=1,
        )
        
        # Đánh giá
        eval_metrics = evaluate(
            model,
            eval_dataset,
            trained_params,
            batch_size=4,
        )
        
        # Kiểm tra metrics
        assert "loss" in train_metrics
        assert "accuracy" in eval_metrics
        assert 0 <= eval_metrics["accuracy"] <= 1
