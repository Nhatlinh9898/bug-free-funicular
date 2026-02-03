"""
Tests for training utility functions.
"""

import jax
import jax.numpy as jnp
import numpy as np
from jax import random

class TestTrainingUtils:
    """Test class for training utility functions."""
    
    @pytest.fixture
    def model_and_params(self):
        """Tạo mô hình và tham số mẫu cho testing."""
        from embc_gemma.modeling_gemma import GemmaForCausalLM
        
        # Cấu hình mô hình nhỏ
        config = {
            "hidden_size": 64,
            "num_attention_heads": 2,
            "num_hidden_layers": 2,
            "intermediate_size": 256,
            "vocab_size": 1000,
            "max_position_embeddings": 512,
            "rms_norm_eps": 1e-6,
        }
        
        # Khởi tạo mô hình và tham số
        model = GemmaForCausalLM(config)
        rng = random.PRNGKey(0)
        params = model.init(rng, input_ids=jnp.ones((1, 10), dtype=jnp.int32))
        
        return model, params
    
    def test_compute_metrics(self):
        """Test tính toán metrics."""
        from embc_gemma.training_utils import compute_metrics
        
        # Dữ liệu mẫu
        logits = jnp.array([
            [[0.1, 0.2, 0.7], [0.3, 0.4, 0.3], [0.8, 0.1, 0.1]],
            [[0.4, 0.4, 0.2], [0.1, 0.2, 0.7], [0.1, 0.8, 0.1]],
        ])
        labels = jnp.array([
            [2, 0, 0],
            [1, 2, 1],
        ])
        
        # Tính metrics
        metrics = compute_metrics(logits, labels)
        
        # Kiểm tra các metrics
        assert "loss" in metrics
        assert "accuracy" in metrics
        assert 0 <= metrics["accuracy"] <= 1
    
    def test_create_optimizer(self):
        """Test tạo optimizer."""
        from embc_gemma.training_utils import create_optimizer
        
        # Cấu hình optimizer
        optimizer_config = {
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
            "beta1": 0.9,
            "beta2": 0.999,
            "eps": 1e-8,
        }
        
        # Tạo optimizer
        optimizer = create_optimizer(optimizer_config)
        
        # Kiểm tra cấu trúc optimizer
        assert hasattr(optimizer, "init")
        assert hasattr(optimizer, "update")
    
    def test_train_step(self, model_and_params):
        """Test một bước huấn luyện."""
        from embc_gemma.training_utils import train_step, create_optimizer
        
        model, params = model_and_params
        
        # Tạo optimizer
        optimizer = create_optimizer({
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
        })
        optimizer_state = optimizer.init(params)
        
        # Tạo batch dữ liệu mẫu
        batch = {
            "input_ids": jnp.ones((2, 10), dtype=jnp.int32),
            "labels": jnp.ones((2, 10), dtype=jnp.int32) * 2,
        }
        
        # Thực hiện một bước huấn luyện
        rng = random.PRNGKey(0)
        metrics, _ = train_step(optimizer_state, batch, model, rng)
        
        # Kiểm tra metrics
        assert "loss" in metrics
        assert "learning_rate" in metrics
        assert metrics["loss"] > 0
    
    def test_eval_step(self, model_and_params):
        """Test một bước đánh giá."""
        from embc_gemma.training_utils import eval_step
        
        model, params = model_and_params
        
        # Tạo batch dữ liệu mẫu
        batch = {
            "input_ids": jnp.ones((2, 10), dtype=jnp.int32),
            "labels": jnp.ones((2, 10), dtype=jnp.int32) * 2,
        }
        
        # Thực hiện một bước đánh giá
        metrics = eval_step(params, batch, model)
        
        # Kiểm tra metrics
        assert "loss" in metrics
        assert "accuracy" in metrics
        assert 0 <= metrics["accuracy"] <= 1
    
    def test_train_epoch(self, model_and_params):
        """Test một epoch huấn luyện."""
        from embc_gemma.training_utils import train_epoch, create_optimizer
        
        model, params = model_and_params
        
        # Tạo optimizer
        optimizer = create_optimizer({
            "learning_rate": 1e-4,
            "weight_decay": 0.01,
        })
        optimizer_state = optimizer.init(params)
        
        # Tạo dataset mẫu
        dataset = [
            {
                "input_ids": jnp.ones((10,), dtype=jnp.int32),
                "labels": jnp.ones((10,), dtype=jnp.int32) * 2,
            }
            for _ in range(5)  # 5 mẫu
        ]
        
        # Thực hiện một epoch huấn luyện
        rng = random.PRNGKey(0)
        trained_params, metrics = train_epoch(
            model=model,
            dataset=dataset,
            optimizer_state=optimizer_state,
            rng=rng,
            batch_size=2,  # 3 batch (2, 2, 1)
            grad_accum_steps=1,
        )
        
        # Kiểm tra kết quả
        assert "loss" in metrics
        assert metrics["loss"] > 0
        
        # Kiểm tra tham số đã được cập nhật
        for k in trained_params:
            assert not jnp.allclose(trained_params[k], params[k])
    
    def test_evaluate(self, model_and_params):
        """Test đánh giá trên tập validation."""
        from embc_gemma.training_utils import evaluate
        
        model, params = model_and_params
        
        # Tạo dataset mẫu
        dataset = [
            {
                "input_ids": jnp.ones((10,), dtype=jnp.int32),
                "labels": jnp.ones((10,), dtype=jnp.int32) * 2,
            }
            for _ in range(5)  # 5 mẫu
        ]
        
        # Thực hiện đánh giá
        metrics = evaluate(
            model=model,
            dataset=dataset,
            params=params,
            batch_size=2,  # 3 batch (2, 2, 1)
        )
        
        # Kiểm tra metrics
        assert "loss" in metrics
        assert "accuracy" in metrics
        assert 0 <= metrics["accuracy"] <= 1
    
    def test_create_learning_rate_schedule(self):
        """Test tạo lịch trình learning rate."""
        from embc_gemma.training_utils import create_learning_rate_schedule
        
        # Tạo schedule
        schedule_fn = create_learning_rate_schedule(
            init_lr=1e-4,
            num_train_steps=1000,
            warmup_steps=100,
        )
        
        # Kiểm tra learning rate tại các bước khác nhau
        assert schedule_fn(0) == 0.0  # Bước đầu tiên là 0
        assert 0 < schedule_fn(50) < 1e-4  # Trong giai đoạn warmup
        assert schedule_fn(100) == 1e-4  # Kết thúc warmup
        assert schedule_fn(1000) < 1e-4  # Sau warmup, LR giảm dần
    
    def test_evaluate_with_metrics_calculation(self, model_and_params):
        """Test đánh giá với tính toán metrics chi tiết."""
        from embc_gemma.training_utils import evaluate
        
        model, params = model_and_params
        
        # Tạo dataset mẫu với nhiều mẫu hơn để kiểm tra tính ổn định
        dataset = [
            {
                "input_ids": jnp.ones((10,), dtype=jnp.int32) * (i % 10),  # Đa dạng hóa dữ liệu
                "labels": jnp.ones((10,), dtype=jnp.int32) * ((i + 1) % 10),  # Labels khác với input
                "attention_mask": jnp.ones((10,), dtype=jnp.int32),  # Thêm attention_mask
            }
            for i in range(10)  # 10 mẫu
        ]
        
        # Thực hiện đánh giá
        metrics = evaluate(
            model=model,
            dataset=dataset,
            params=params,
            batch_size=3,  # Chia thành nhiều batch
        )
        
        # Kiểm tra metrics
        required_metrics = ["loss", "accuracy", "perplexity"]
        for metric in required_metrics:
            assert metric in metrics
            
        # Kiểm tra giá trị metrics hợp lệ
        assert metrics["loss"] > 0
        assert 0 <= metrics["accuracy"] <= 1
        assert metrics["perplexity"] > 0
        
        # Kiểm tra với dataset rỗng
        empty_metrics = evaluate(
            model=model,
            dataset=[],
            params=params,
            batch_size=3,
        )
        
        # Kiểm tra metrics trả về None cho dataset rỗng
        for metric in required_metrics:
            assert metric in empty_metrics
            assert empty_metrics[metric] is None, f"{metric} should be None for empty dataset"
            
        # Kiểm tra thêm các trường hợp đặc biệt
        # 1. Kiểm tra với batch_size lớn hơn kích thước dataset
        large_batch_metrics = evaluate(
            model=model,
            dataset=dataset[:2],  # Chỉ lấy 2 mẫu
            params=params,
            batch_size=10,  # Batch size lớn hơn số lượng mẫu
        )
        
        # Vẫn phải trả về metrics hợp lệ
        for metric in required_metrics:
            assert metric in large_batch_metrics
            assert large_batch_metrics[metric] is not None
        
        # 2. Kiểm tra với batch_size = 1
        single_batch_metrics = evaluate(
            model=model,
            dataset=dataset[:3],
            params=params,
            batch_size=1,  # Mỗi batch 1 mẫu
        )
        
        # Kiểm tra kết quả vẫn nhất quán
        assert abs(large_batch_metrics["loss"] - single_batch_metrics["loss"]) < 1e-6
        assert abs(large_batch_metrics["accuracy"] - single_batch_metrics["accuracy"]) < 1e-6
        for metric in required_metrics:
            assert metric in empty_metrics
            assert empty_metrics[metric] is None
