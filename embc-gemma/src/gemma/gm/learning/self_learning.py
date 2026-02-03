"""
Self-learning module for EMBC Gemma.

This module implements a self-learning framework that enables continuous learning
and improvement of the EMBC Gemma model through various techniques including
self-training, online learning, and reinforcement learning.
"""

import os
import json
import time
import numpy as np
import jax
import jax.numpy as jnp
from typing import Any, Dict, List, Optional, Tuple, Union, Callable
from pathlib import Path
from dataclasses import dataclass, field
from tqdm.auto import tqdm
import optax
import flax.linen as nn
from flax.training import train_state, checkpoints

from ..data.pipeline import DataPipeline, DatasetConfig
from ..data.tokenizer import TokenizerWrapper
from ..models.gemma import GemmaForCausalLM


@dataclass
class SelfLearningConfig:
    """Configuration for self-learning process."""
    
    # Training parameters
    learning_rate: float = 1e-5
    num_train_steps: int = 1000
    warmup_steps: int = 100
    batch_size: int = 32
    max_sequence_length: int = 512
    
    # Model parameters
    model_name: str = "gemma-2b"
    model_config: Optional[Dict[str, Any]] = None
    
    # Data parameters
    train_data_path: Optional[str] = None
    val_data_path: Optional[str] = None
    cache_dir: Optional[str] = None
    
    # Self-learning specific
    self_training_ratio: float = 0.1  # Ratio of unlabeled data to use for self-training
    confidence_threshold: float = 0.8  # Minimum confidence for pseudo-labeling
    max_self_training_examples: int = 10000  # Maximum number of examples to use for self-training
    
    # Checkpointing
    save_dir: str = "./checkpoints"
    save_every: int = 100  # Save checkpoint every N steps
    eval_every: int = 50    # Evaluate every N steps
    
    # Logging
    log_dir: str = "./logs"
    log_every: int = 10  # Log metrics every N steps
    
    def __post_init__(self):
        """Initialize paths and directories."""
        # Create directories if they don't exist
        os.makedirs(self.save_dir, exist_ok=True)
        os.makedirs(self.log_dir, exist_ok=True)
        
        # Set default model config if not provided
        if self.model_config is None:
            self.model_config = {
                "hidden_size": 768,
                "num_attention_heads": 12,
                "num_hidden_layers": 12,
                "intermediate_size": 3072,
                "vocab_size": 32000,
                "max_position_embeddings": 2048,
                "rms_norm_eps": 1e-6,
            }


class SelfLearningTrainer:
    """
    A class for self-learning and continuous improvement of the EMBC Gemma model.
    
    This class implements various self-learning techniques including:
    - Self-training with pseudo-labeling
    - Online learning from streaming data
    - Reinforcement learning from human feedback (RLHF)
    - Active learning for data selection
    """
    
    def __init__(self, config: SelfLearningConfig):
        """Initialize the self-learning trainer."""
        self.config = config
        self.rng = jax.random.PRNGKey(42)
        self.step = 0
        self.best_metric = float('-inf')
        
        # Initialize components
        self._init_tokenizer()
        self._init_model()
        self._init_optimizer()
        self._init_data_pipeline()
        self._init_metrics()
    
    def _init_tokenizer(self):
        """Initialize the tokenizer."""
        self.tokenizer = TokenizerWrapper(
            tokenizer_name=self.config.model_name,
            cache_dir=self.config.cache_dir
        )
    
    def _init_model(self):
        """Initialize the model and training state."""
        # Create model
        self.model = GemmaForCausalLM(config=self.config.model_config)
        
        # Initialize model parameters
        self.rng, init_rng = jax.random.split(self.rng)
        dummy_input = jnp.ones((1, self.config.max_sequence_length), dtype=jnp.int32)
        params = self.model.init(init_rng, input_ids=dummy_input, training=False)['params']
        
        # Create training state
        self.state = self.create_train_state(params, self.config.learning_rate)
    
    def _init_optimizer(self):
        """Initialize the optimizer."""
        # Learning rate schedule
        lr_schedule = optax.warmup_cosine_decay_schedule(
            init_value=0.0,
            peak_value=self.config.learning_rate,
            warmup_steps=self.config.warmup_steps,
            decay_steps=self.config.num_train_steps
        )
        
        # Create optimizer
        self.optimizer = optax.adamw(
            learning_rate=lr_schedule,
            weight_decay=0.01,
            b1=0.9,
            b2=0.999,
            eps=1e-8
        )
    
    def _init_data_pipeline(self):
        """Initialize the data pipeline."""
        self.data_pipeline = DataPipeline(
            dataset_config=DatasetConfig(
                name="custom",
                batch_size=self.config.batch_size,
                max_length=self.config.max_sequence_length,
                cache_dir=self.config.cache_dir
            ),
            tokenizer=self.tokenizer
        )
        
        # Load data if paths are provided
        if self.config.train_data_path:
            self.train_data = self._load_data(self.config.train_data_path)
        if self.config.val_data_path:
            self.val_data = self._load_data(self.config.val_data_path)
    
    def _init_metrics(self):
        """Initialize metrics tracking."""
        self.metrics = {
            'train': {
                'loss': [],
                'accuracy': [],
                'learning_rate': []
            },
            'val': {
                'loss': [],
                'accuracy': []
            },
            'self_learning': {
                'pseudo_labels_added': 0,
                'confidence_avg': 0.0,
                'active_learning_queries': 0
            }
        }
    
    def create_train_state(self, params, learning_rate):
        """Create initial training state."""
        tx = self.optimizer
        return train_state.TrainState.create(
            apply_fn=self.model.apply,
            params=params,
            tx=tx
        )
    
    def train_step(self, batch, state):
        """Perform a single training step."""
        def loss_fn(params):
            outputs = self.model.apply(
                {'params': params},
                input_ids=batch['input_ids'],
                attention_mask=batch.get('attention_mask', None),
                labels=batch.get('labels', None),
                training=True,
                rngs={'dropout': jax.random.PRNGKey(0)}
            )
            return outputs['loss'], outputs
        
        grad_fn = jax.value_and_grad(loss_fn, has_aux=True)
        (loss, outputs), grads = grad_fn(state.params)
        state = state.apply_gradients(grads=grads)
        
        # Update metrics
        metrics = {
            'loss': loss,
            'accuracy': outputs.get('accuracy', 0.0),
            'learning_rate': self.optimizer.learning_rate(self.step) if hasattr(self.optimizer, 'learning_rate') else 0.0
        }
        
        return state, metrics
    
    def eval_step(self, batch):
        """Perform evaluation on a batch."""
        outputs = self.model.apply(
            {'params': self.state.params},
            input_ids=batch['input_ids'],
            attention_mask=batch.get('attention_mask', None),
            labels=batch.get('labels', None),
            training=False
        )
        
        return {
            'loss': outputs['loss'],
            'accuracy': outputs.get('accuracy', 0.0)
        }
    
    def generate_pseudo_labels(self, unlabeled_data, confidence_threshold=None):
        """Generate pseudo-labels for unlabeled data."""
        if confidence_threshold is None:
            confidence_threshold = self.config.confidence_threshold
        
        pseudo_labeled = []
        total_confidence = 0.0
        
        for batch in tqdm(unlabeled_data, desc="Generating pseudo-labels"):
            # Get model predictions
            outputs = self.model.apply(
                {'params': self.state.params},
                input_ids=batch['input_ids'],
                attention_mask=batch.get('attention_mask', None),
                training=False
            )
            
            # Get predicted class and confidence
            probs = jax.nn.softmax(outputs['logits'], axis=-1)
            confidence = jnp.max(probs, axis=-1)
            predicted = jnp.argmax(probs, axis=-1)
            
            # Filter by confidence
            mask = confidence >= confidence_threshold
            
            # Add to pseudo-labeled data
            for i in range(len(batch['input_ids'])):
                if mask[i]:
                    pseudo_labeled.append({
                        'input_ids': batch['input_ids'][i],
                        'attention_mask': batch['attention_mask'][i] if 'attention_mask' in batch else None,
                        'labels': predicted[i]
                    })
                    total_confidence += float(confidence[i])
        
        # Update metrics
        if pseudo_labeled:
            self.metrics['self_learning']['pseudo_labels_added'] += len(pseudo_labeled)
            self.metrics['self_learning']['confidence_avg'] = total_confidence / len(pseudo_labeled)
        
        return pseudo_labeled
    
    def train(self, num_epochs=1):
        """Run the training loop."""
        for epoch in range(num_epochs):
            # Training loop
            self.state, metrics = self._train_epoch(epoch)
            
            # Log metrics
            self._log_metrics(metrics, 'train')
            
            # Save checkpoint
            if self.step % self.config.save_every == 0:
                self.save_checkpoint()
            
            # Evaluate
            if self.step % self.config.eval_every == 0 and hasattr(self, 'val_data'):
                val_metrics = self.evaluate()
                self._log_metrics(val_metrics, 'val')
                
                # Save best model
                if val_metrics['accuracy'] > self.best_metric:
                    self.best_metric = val_metrics['accuracy']
                    self.save_checkpoint(best=True)
    
    def _train_epoch(self, epoch):
        """Train for one epoch."""
        metrics = {'loss': 0.0, 'accuracy': 0.0, 'learning_rate': 0.0}
        num_batches = 0
        
        # Get training data loader
        train_loader = self.data_pipeline.get_dataloader('train')()
        
        # Training loop
        for batch in tqdm(train_loader, desc=f"Epoch {epoch + 1}"):
            # Convert batch to JAX arrays
            batch = jax.tree_map(jnp.array, batch)
            
            # Training step
            self.state, step_metrics = self.train_step(batch, self.state)
            
            # Update metrics
            for k in metrics:
                if k in step_metrics:
                    metrics[k] += step_metrics[k]
            num_batches += 1
            
            # Update step counter
            self.step += 1
            
            # Log progress
            if self.step % self.config.log_every == 0:
                self._log_progress(metrics, num_batches, 'train')
        
        # Average metrics
        metrics = {k: v / num_batches for k, v in metrics.items()}
        return self.state, metrics
    
    def evaluate(self):
        """Evaluate the model on the validation set."""
        metrics = {'loss': 0.0, 'accuracy': 0.0}
        num_batches = 0
        
        # Get validation data loader
        val_loader = self.data_pipeline.get_dataloader('validation')()
        
        # Evaluation loop
        for batch in tqdm(val_loader, desc="Evaluating"):
            # Convert batch to JAX arrays
            batch = jax.tree_map(jnp.array, batch)
            
            # Evaluation step
            step_metrics = self.eval_step(batch)
            
            # Update metrics
            for k in metrics:
                if k in step_metrics:
                    metrics[k] += step_metrics[k]
            num_batches += 1
        
        # Average metrics
        metrics = {k: v / num_batches for k, v in metrics.items()}
        return metrics
    
    def save_checkpoint(self, best=False):
        """Save model checkpoint."""
        if best:
            save_path = os.path.join(self.config.save_dir, 'best')
        else:
            save_path = os.path.join(self.config.save_dir, f'step_{self.step}')
        
        # Save model
        checkpoints.save_checkpoint(
            ckpt_dir=save_path,
            target={'params': self.state.params, 'step': self.step},
            step=self.step,
            overwrite=True,
            keep=3  # Keep last 3 checkpoints
        )
        
        # Save tokenizer
        self.tokenizer.save_pretrained(save_path)
        
        # Save config
        with open(os.path.join(save_path, 'config.json'), 'w') as f:
            json.dump(self.config.__dict__, f, indent=2)
        
        print(f"Saved checkpoint to {save_path}")
    
    def load_checkpoint(self, path):
        """Load model checkpoint."""
        # Load model state
        state_dict = checkpoints.restore_checkpoint(ckpt_dir=path, target=None)
        
        # Update model parameters
        self.state = self.state.replace(params=state_dict['params'])
        self.step = state_dict.get('step', 0)
        
        # Load tokenizer
        self.tokenizer = TokenizerWrapper.from_pretrained(path)
        
        print(f"Loaded checkpoint from {path}")
    
    def _log_metrics(self, metrics, split):
        """Log metrics to console and file."""
        # Update metrics
        for k, v in metrics.items():
            if k in self.metrics[split]:
                if isinstance(self.metrics[split][k], list):
                    self.metrics[split][k].append(v)
                else:
                    self.metrics[split][k] = v
        
        # Log to console
        print(f"\n{split.capitalize()} metrics (step {self.step}):")
        for k, v in metrics.items():
            print(f"  {k}: {v:.4f}")
        
        # Log to file
        log_file = os.path.join(self.config.log_dir, f"{split}_metrics.jsonl")
        with open(log_file, 'a') as f:
            log_entry = {'step': self.step, 'timestamp': time.time()}
            log_entry.update(metrics)
            f.write(json.dumps(log_entry) + '\n')
    
    def _log_progress(self, metrics, num_batches, split):
        """Log training progress."""
        avg_metrics = {k: v / num_batches for k, v in metrics.items()}
        print(f"\nStep {self.step} - {split} metrics (last {num_batches} batches):")
        for k, v in avg_metrics.items():
            print(f"  {k}: {v:.4f}")
    
    def _load_data(self, data_path):
        """Load data from file."""
        # This is a placeholder - implement based on your data format
        # Should return a list of examples in the format expected by the data pipeline
        raise NotImplementedError("Data loading not implemented")
    
    def continue_learning(self, new_data, learning_rate=None):
        """Continue learning from new data."""
        # Update learning rate if provided
        if learning_rate is not None:
            self.optimizer.learning_rate = learning_rate
        
        # Add new data to training set
        if hasattr(self, 'train_data'):
            self.train_data.extend(new_data)
        else:
            self.train_data = new_data
        
        # Continue training
        self.train()
    
    def get_embeddings(self, texts):
        """Get embeddings for input texts."""
        # Tokenize input
        inputs = self.tokenizer(
            texts,
            padding=True,
            truncation=True,
            max_length=self.config.max_sequence_length,
            return_tensors='jax'
        )
        
        # Get embeddings
        outputs = self.model.apply(
            {'params': self.state.params},
            input_ids=inputs['input_ids'],
            attention_mask=inputs.get('attention_mask', None),
            output_hidden_states=True,
            training=False
        )
        
        # Use last hidden state as embeddings
        embeddings = outputs['hidden_states'][-1]
        
        # Average over sequence length
        if 'attention_mask' in inputs:
            attention_mask = inputs['attention_mask']
            input_mask_expanded = jnp.expand_dims(attention_mask, -1)
            sum_embeddings = jnp.sum(embeddings * input_mask_expanded, axis=1)
            sum_mask = jnp.clip(jnp.sum(input_mask_expanded, axis=1), a_min=1e-9)
            embeddings = sum_embeddings / sum_mask
        else:
            embeddings = jnp.mean(embeddings, axis=1)
        
        return embeddings
    
    def active_learning_query(self, unlabeled_data, num_samples=10, strategy='uncertainty'):
        """Select the most informative samples for labeling."""
        if strategy == 'uncertainty':
            return self._uncertainty_sampling(unlabeled_data, num_samples)
        elif strategy == 'diversity':
            return self._diversity_sampling(unlabeled_data, num_samples)
        else:
            raise ValueError(f"Unknown sampling strategy: {strategy}")
    
    def _uncertainty_sampling(self, unlabeled_data, num_samples):
        """Select samples with highest prediction uncertainty."""
        uncertainties = []
        
        for batch in unlabeled_data:
            # Get model predictions
            outputs = self.model.apply(
                {'params': self.state.params},
                input_ids=batch['input_ids'],
                attention_mask=batch.get('attention_mask', None),
                training=False
            )
            
            # Calculate uncertainty (entropy)
            probs = jax.nn.softmax(outputs['logits'], axis=-1)
            log_probs = jnp.log(probs + 1e-10)
            entropy = -jnp.sum(probs * log_probs, axis=-1)
            
            # Store uncertainties
            for i in range(len(entropy)):
                uncertainties.append((entropy[i], len(uncertainties), batch[i]))
        
        # Sort by uncertainty (descending)
        uncertainties.sort(reverse=True, key=lambda x: x[0])
        
        # Return top uncertain samples
        return [item[2] for item in uncertainties[:num_samples]]
    
    def _diversity_sampling(self, unlabeled_data, num_samples):
        """Select diverse samples using k-means++ initialization."""
        # Get embeddings for all samples
        all_texts = []
        for batch in unlabeled_data:
            texts = self.tokenizer.batch_decode(
                batch['input_ids'], 
                skip_special_tokens=True
            )
            all_texts.extend(texts)
        
        # Limit to a reasonable number of samples for efficiency
        max_samples = min(1000, len(all_texts))
        if len(all_texts) > max_samples:
            indices = np.random.choice(len(all_texts), max_samples, replace=False)
            all_texts = [all_texts[i] for i in indices]
        
        # Get embeddings
        embeddings = self.get_embeddings(all_texts)
        
        # Initialize with a random sample
        centroids = [embeddings[np.random.randint(len(embeddings))]]
        
        # Select remaining samples using k-means++
        for _ in range(1, min(num_samples, len(embeddings))):
            # Calculate distances to nearest centroid for each point
            dists = np.array([
                min([np.linalg.norm(x - c) ** 2 for c in centroids])
                for x in embeddings
            ])
            
            # Sample next centroid with probability proportional to distance^2
            probs = dists / dists.sum()
            next_idx = np.random.choice(len(embeddings), p=probs)
            centroids.append(embeddings[next_idx])
        
        # Find the closest samples to each centroid
        selected_indices = []
        for c in centroids:
            dists = [np.linalg.norm(e - c) for e in embeddings]
            closest_idx = np.argmin(dists)
            selected_indices.append(closest_idx)
        
        # Return selected samples
        return [unlabeled_data[i] for i in selected_indices]


class OnlineLearningMixin:
    """Mixin for online learning capabilities."""
    
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.online_buffer = []
        self.max_online_buffer_size = 1000
    
    def add_to_online_buffer(self, examples):
        """Add examples to the online learning buffer."""
        self.online_buffer.extend(examples)
        
        # Trim buffer if it exceeds maximum size
        if len(self.online_buffer) > self.max_online_buffer_size:
            self.online_buffer = self.online_buffer[-self.max_online_buffer_size:]
    
    def online_learning_step(self, batch_size=32):
        """Perform a single step of online learning."""
        if not self.online_buffer:
            return
        
        # Sample a batch from the buffer
        batch_indices = np.random.choice(
            len(self.online_buffer),
            size=min(batch_size, len(self.online_buffer)),
            replace=False
        )
        
        batch = [self.online_buffer[i] for i in batch_indices]
        
        # Convert to model input format
        batch = self._prepare_online_batch(batch)
        
        # Perform training step
        self.state, metrics = self.train_step(batch, self.state)
        
        # Update step counter
        self.step += 1
        
        # Log progress
        if self.step % self.config.log_every == 0:
            self._log_metrics(metrics, 'online')
        
        return metrics
    
    def _prepare_online_batch(self, batch):
        """Prepare a batch for online learning."""
        # This method should be implemented by the subclass
        # to convert the batch into the format expected by the model
        raise NotImplementedError("Online batch preparation not implemented")
