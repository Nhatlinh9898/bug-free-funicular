"""
Tests for the self-learning module in EMBC Gemma.
"""

import os
import tempfile
import numpy as np
import jax
import jax.numpy as jnp
from pathlib import Path
from unittest.mock import MagicMock, patch

import pytest
from jax import random

from gemma.gm.learning.self_learning import (
    SelfLearningConfig,
    SelfLearningTrainer,
    OnlineLearningMixin
)


class TestSelfLearningConfig:
    """Tests for SelfLearningConfig class."""
    
    def test_default_config(self):
        """Test default configuration values."""
        config = SelfLearningConfig()
        
        # Check some default values
        assert config.learning_rate == 1e-5
        assert config.batch_size == 32
        assert config.max_sequence_length == 512
        assert config.model_name == "gemma-2b"
        assert config.self_training_ratio == 0.1
        
    def test_custom_config(self):
        """Test custom configuration values."""
        config = SelfLearningConfig(
            learning_rate=2e-5,
            batch_size=16,
            model_name="custom-model"
        )
        
        # Check custom values
        assert config.learning_rate == 2e-5
        assert config.batch_size == 16
        assert config.model_name == "custom-model"
        
        # Check default values
        assert config.max_sequence_length == 512
        assert config.self_training_ratio == 0.1


class TestSelfLearningTrainer:
    """Tests for SelfLearningTrainer class."""
    
    @pytest.fixture
    def temp_dir(self):
        """Create a temporary directory for testing."""
        with tempfile.TemporaryDirectory() as tmpdir:
            yield Path(tmpdir)
    
    @pytest.fixture
    def mock_config(self, temp_dir):
        """Create a mock configuration for testing."""
        return SelfLearningConfig(
            model_name="test-model",
            batch_size=2,
            num_train_steps=10,
            save_dir=str(temp_dir / "checkpoints"),
            log_dir=str(temp_dir / "logs"),
            model_config={
                "hidden_size": 32,
                "num_attention_heads": 4,
                "num_hidden_layers": 2,
                "intermediate_size": 128,
                "vocab_size": 1000,
                "max_position_embeddings": 512,
                "rms_norm_eps": 1e-6,
            }
        )
    
    @pytest.fixture
    def mock_tokenizer(self):
        """Create a mock tokenizer for testing."""
        mock = MagicMock()
        mock.vocab_size = 1000
        mock.pad_token_id = 0
        mock.eos_token_id = 1
        mock.bos_token_id = 2
        mock.unk_token_id = 3
        
        # Mock tokenizer methods
        def encode(text, **kwargs):
            return [i % 1000 for i in range(len(text.split()) + 2)]  # +2 for [BOS] and [EOS]
            
        def decode(ids, **kwargs):
            return " ".join([f"token_{i}" for i in ids if i not in [0, 1, 2, 3]])
            
        mock.encode.side_effect = encode
        mock.decode.side_effect = decode
        mock.batch_decode.side_effect = lambda x, **kwargs: [decode(ids) for ids in x]
        
        return mock
    
    @pytest.fixture
    def mock_model(self):
        """Create a mock model for testing."""
        class MockModel:
            def __init__(self, config):
                self.config = config
                
            def init(self, rng, input_ids, training):
                return {'params': {'dummy': jnp.array(0)}}
                
            def apply(self, params, input_ids, attention_mask=None, labels=None, training=False, **kwargs):
                batch_size, seq_len = input_ids.shape
                
                # Create random logits
                rng = random.PRNGKey(0)
                logits = random.normal(rng, (batch_size, seq_len, self.config['vocab_size']))
                
                # Calculate loss if labels are provided
                loss = None
                if labels is not None:
                    loss = jnp.mean(jnp.square(logits[..., :-1, :] - jax.nn.one_hot(labels, self.config['vocab_size'])))
                
                # Calculate accuracy
                accuracy = random.uniform(rng, ())
                
                return {
                    'logits': logits,
                    'loss': loss if loss is not None else jnp.array(0.0),
                    'accuracy': accuracy,
                    'hidden_states': [jnp.zeros((batch_size, seq_len, self.config['hidden_size']))] * 2
                }
                
        return MockModel
    
    @pytest.fixture
    def mock_data_pipeline(self):
        """Create a mock data pipeline for testing."""
        class MockDataPipeline:
            def __init__(self, *args, **kwargs):
                pass
                
            def get_dataloader(self, split):
                def _dataloader():
                    # Generate a small batch of dummy data
                    batch = {
                        'input_ids': jnp.array([[1, 2, 3, 4], [5, 6, 7, 8]]),
                        'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]]),
                        'labels': jnp.array([[2, 3, 4, 0], [6, 7, 8, 0]])
                    }
                    while True:
                        yield batch
                return _dataloader
                
        return MockDataPipeline
    
    @pytest.fixture
    def trainer(self, mock_config, mock_tokenizer, mock_model, mock_data_pipeline, monkeypatch):
        """Create a test instance of SelfLearningTrainer with mocks."""
        # Patch the imports
        monkeypatch.setattr('gemma.gm.learning.self_learning.TokenizerWrapper', lambda *args, **kwargs: mock_tokenizer)
        monkeypatch.setattr('gemma.gm.learning.self_learning.GemmaForCausalLM', mock_model)
        monkeypatch.setattr('gemma.gm.learning.self_learning.DataPipeline', mock_data_pipeline)
        
        # Create trainer
        trainer = SelfLearningTrainer(mock_config)
        return trainer
    
    def test_initialization(self, trainer):
        """Test that the trainer initializes correctly."""
        assert trainer is not None
        assert trainer.step == 0
        assert hasattr(trainer, 'model')
        assert hasattr(trainer, 'tokenizer')
        assert hasattr(trainer, 'state')
        assert hasattr(trainer, 'optimizer')
    
    def test_train_step(self, trainer):
        """Test a single training step."""
        # Create a dummy batch
        batch = {
            'input_ids': jnp.array([[1, 2, 3, 4], [5, 6, 7, 8]]),
            'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]]),
            'labels': jnp.array([[2, 3, 4, 0], [6, 7, 8, 0]])
        }
        
        # Perform training step
        state, metrics = trainer.train_step(batch, trainer.state)
        
        # Check that metrics are returned
        assert 'loss' in metrics
        assert 'accuracy' in metrics
        assert 'learning_rate' in metrics
        
        # Check that state is updated
        assert state is not trainer.state
    
    def test_eval_step(self, trainer):
        """Test a single evaluation step."""
        # Create a dummy batch
        batch = {
            'input_ids': jnp.array([[1, 2, 3, 4], [5, 6, 7, 8]]),
            'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]]),
            'labels': jnp.array([[2, 3, 4, 0], [6, 7, 8, 0]])
        }
        
        # Perform evaluation step
        metrics = trainer.eval_step(batch)
        
        # Check that metrics are returned
        assert 'loss' in metrics
        assert 'accuracy' in metrics
    
    def test_generate_pseudo_labels(self, trainer):
        """Test generating pseudo-labels for unlabeled data."""
        # Create dummy unlabeled data
        unlabeled_data = [
            {
                'input_ids': jnp.array([[1, 2, 3, 4], [5, 6, 7, 8]]),
                'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]])
            },
            {
                'input_ids': jnp.array([[9, 10, 11, 12], [13, 14, 15, 16]]),
                'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]])
            }
        ]
        
        # Generate pseudo-labels
        pseudo_labeled = trainer.generate_pseudo_labels(unlabeled_data, confidence_threshold=0.5)
        
        # Check that pseudo-labels were generated
        assert isinstance(pseudo_labeled, list)
        if pseudo_labeled:  # May be empty if confidence threshold is not met
            assert all('labels' in item for item in pseudo_labeled)
    
    def test_save_and_load_checkpoint(self, trainer, temp_dir):
        """Test saving and loading checkpoints."""
        # Save checkpoint
        checkpoint_dir = Path(temp_dir) / "test_checkpoint"
        trainer.config.save_dir = str(checkpoint_dir)
        trainer.save_checkpoint()
        
        # Check that files were created
        assert (checkpoint_dir / "step_0").exists()
        
        # Load checkpoint
        trainer.step = 10  # Modify step to verify it gets updated
        trainer.load_checkpoint(checkpoint_dir / "step_0")
        
        # Check that step was restored
        assert trainer.step == 0
    
    def test_get_embeddings(self, trainer):
        """Test getting embeddings for input texts."""
        # Test with a single text
        texts = ["This is a test"]
        embeddings = trainer.get_embeddings(texts)
        
        # Check that embeddings have the expected shape
        assert embeddings.shape == (1, trainer.config.model_config['hidden_size'])
        
        # Test with multiple texts
        texts = ["First text", "Second text"]
        embeddings = trainer.get_embeddings(texts)
        assert embeddings.shape == (2, trainer.config.model_config['hidden_size'])
    
    def test_active_learning_query(self, trainer):
        """Test active learning query methods."""
        # Create dummy unlabeled data
        unlabeled_data = [
            {
                'input_ids': jnp.array([[1, 2, 3, 4], [5, 6, 7, 8]]),
                'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]])
            },
            {
                'input_ids': jnp.array([[9, 10, 11, 12], [13, 14, 15, 16]]),
                'attention_mask': jnp.array([[1, 1, 1, 1], [1, 1, 1, 1]])
            }
        ]
        
        # Test uncertainty sampling
        samples = trainer.active_learning_query(
            unlabeled_data, 
            num_samples=2, 
            strategy='uncertainty'
        )
        assert len(samples) <= 2
        
        # Test diversity sampling
        samples = trainer.active_learning_query(
            unlabeled_data, 
            num_samples=2, 
            strategy='diversity'
        )
        assert len(samples) <= 2


class TestOnlineLearningMixin:
    """Tests for OnlineLearningMixin class."""
    
    class TestTrainer(OnlineLearningMixin):
        """Test trainer class with OnlineLearningMixin."""
        def __init__(self):
            self.online_buffer = []
            self.max_online_buffer_size = 1000
            self.step = 0
            self.config = MagicMock()
            self.config.log_every = 10
            
        def _log_metrics(self, metrics, split):
            pass
            
        def train_step(self, batch, state):
            return state, {'loss': 0.1, 'accuracy': 0.9}
            
        def _prepare_online_batch(self, batch):
            return {'input_ids': jnp.array([[1, 2, 3]]), 'labels': jnp.array([[2, 3, 4]])}
    
    def test_online_learning(self):
        """Test online learning functionality."""
        trainer = self.TestTrainer()
        
        # Add examples to buffer
        examples = [{'text': 'Example 1'}, {'text': 'Example 2'}]
        trainer.add_to_online_buffer(examples)
        
        # Check buffer
        assert len(trainer.online_buffer) == 2
        
        # Perform online learning step
        metrics = trainer.online_learning_step(batch_size=1)
        
        # Check that metrics are returned
        assert metrics is not None
        assert 'loss' in metrics
        assert 'accuracy' in metrics
        
        # Check that step was incremented
        assert trainer.step == 1
    
    def test_online_buffer_trimming(self):
        """Test that the online buffer is trimmed when it exceeds max size."""
        trainer = self.TestTrainer()
        trainer.max_online_buffer_size = 5
        
        # Add more examples than max size
        examples = [{'text': f'Example {i}'} for i in range(10)]
        trainer.add_to_online_buffer(examples)
        
        # Check that buffer was trimmed
        assert len(trainer.online_buffer) == trainer.max_online_buffer_size
        assert trainer.online_buffer[0]['text'] == 'Example 5'  # Oldest items removed
