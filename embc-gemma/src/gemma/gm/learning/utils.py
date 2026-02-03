"""
Utility functions and classes for self-learning in EMBC Gemma.
"""

import os
import json
import random
import numpy as np
import jax
import jax.numpy as jnp
from typing import Any, Dict, List, Optional, Tuple, Union, Callable, Sequence
from pathlib import Path
from dataclasses import dataclass, field
from tqdm.auto import tqdm
import optax
import flax
from flax import struct
from flax.training import train_state, checkpoints

from ..data.tokenizer import TokenizerWrapper
from ..models.gemma import GemmaForCausalLM
from .config import ModelConfig, TrainingConfig, SelfLearningConfig


@struct.dataclass
class ModelOutput:
    """Structured output from the model."""
    logits: jnp.ndarray
    loss: Optional[jnp.ndarray] = None
    hidden_states: Optional[Tuple[jnp.ndarray, ...]] = None
    attentions: Optional[Tuple[jnp.ndarray, ...]] = None
    accuracy: Optional[float] = None
    perplexity: Optional[float] = None


def create_learning_rate_schedule(
    learning_rate: float,
    warmup_steps: int,
    total_steps: int,
    lr_scheduler_type: str = "cosine"
) -> Callable[[int], jnp.ndarray]:
    """
    Create a learning rate schedule function.
    
    Args:
        learning_rate: Maximum learning rate.
        warmup_steps: Number of warmup steps.
        total_steps: Total number of training steps.
        lr_scheduler_type: Type of learning rate scheduler.
                         Options: "linear", "cosine", "constant".
    
    Returns:
        A function that takes a step and returns the learning rate.
    """
    def linear_warmup(step: int) -> jnp.ndarray:
        return jnp.minimum(1.0, step / warmup_steps)
    
    def cosine_decay(step: int) -> jnp.ndarray:
        progress = jnp.maximum(0.0, (step - warmup_steps) / float(max(1, total_steps - warmup_steps)))
        return 0.5 * (1.0 + jnp.cos(jnp.pi * progress))
    
    if lr_scheduler_type == "linear":
        def schedule(step: int) -> jnp.ndarray:
            lr = learning_rate * jnp.minimum(1.0, step / warmup_steps)
            return lr * jnp.minimum(1.0, (total_steps - step) / (total_steps - warmup_steps))
    
    elif lr_scheduler_type == "cosine":
        def schedule(step: int) -> jnp.ndarray:
            lr = learning_rate * linear_warmup(step)
            return lr * cosine_decay(step)
    
    elif lr_scheduler_type == "constant":
        def schedule(step: int) -> jnp.ndarray:
            return learning_rate * linear_warmup(step)
    
    else:
        raise ValueError(f"Unknown scheduler type: {lr_scheduler_type}")
    
    return schedule


def create_optimizer(
    learning_rate: Union[float, Callable[[int], float]],
    weight_decay: float = 0.01,
    beta1: float = 0.9,
    beta2: float = 0.999,
    eps: float = 1e-8,
    max_grad_norm: Optional[float] = 1.0,
) -> optax.GradientTransformation:
    """
    Create an optimizer with weight decay and gradient clipping.
    
    Args:
        learning_rate: Learning rate or learning rate schedule function.
        weight_decay: Weight decay coefficient.
        beta1: Beta1 for Adam.
        beta2: Beta2 for Adam.
        eps: Epsilon for Adam.
        max_grad_norm: Maximum gradient norm for clipping. If None, no clipping.
    
    Returns:
        An optax optimizer.
    """
    # Create Adam optimizer
    optimizer = optax.chain(
        # Apply weight decay to all parameters except layer norm and bias terms
        optax.add_decayed_weights(
            weight_decay,
            mask=lambda params: jax.tree_util.tree_map(
                lambda x: x.ndim > 1,  # Only apply to 2D+ parameters
                params
            ),
        ),
        optax.adamw(
            learning_rate=learning_rate,
            b1=beta1,
            b2=beta2,
            eps=eps,
            weight_decay=0.0,  # Handled separately
        ),
    )
    
    # Add gradient clipping if specified
    if max_grad_norm is not None and max_grad_norm > 0:
        optimizer = optax.chain(
            optax.clip_by_global_norm(max_grad_norm),
            optimizer
        )
    
    return optimizer


def create_train_state(
    model: nn.Module,
    params: flax.core.FrozenDict,
    learning_rate: Union[float, Callable[[int], float]],
    weight_decay: float = 0.01,
    beta1: float = 0.9,
    beta2: float = 0.999,
    eps: float = 1e-8,
    max_grad_norm: float = 1.0,
) -> train_state.TrainState:
    """
    Create initial training state.
    
    Args:
        model: The model to train.
        params: Initial model parameters.
        learning_rate: Learning rate or schedule function.
        weight_decay: Weight decay coefficient.
        beta1: Beta1 for Adam.
        beta2: Beta2 for Adam.
        eps: Epsilon for Adam.
        max_grad_norm: Maximum gradient norm for clipping.
    
    Returns:
        Initial training state.
    """
    # Create optimizer
    tx = create_optimizer(
        learning_rate=learning_rate,
        weight_decay=weight_decay,
        beta1=beta1,
        beta2=beta2,
        eps=eps,
        max_grad_norm=max_grad_norm,
    )
    
    # Create training state
    state = train_state.TrainState.create(
        apply_fn=model.apply,
        params=params,
        tx=tx
    )
    
    return state


def compute_metrics(logits: jnp.ndarray, labels: jnp.ndarray) -> Dict[str, float]:
    """
    Compute metrics for evaluation.
    
    Args:
        logits: Model logits of shape [batch_size, seq_len, vocab_size].
        labels: Ground truth labels of shape [batch_size, seq_len].
    
    Returns:
        Dictionary of metrics.
    """
    # Calculate loss (cross-entropy)
    loss = optax.softmax_cross_entropy_with_integer_labels(
        logits=logits[..., :-1, :],
        labels=labels[..., 1:]
    )
    
    # Mask out padding tokens
    mask = (labels[..., 1:] != 0).astype(jnp.float32)
    loss = jnp.sum(loss * mask) / jnp.maximum(jnp.sum(mask), 1.0)
    
    # Calculate accuracy
    preds = jnp.argmax(logits, axis=-1)
    correct = (preds[..., :-1] == labels[..., 1:]) * (labels[..., 1:] != 0)
    accuracy = jnp.sum(correct) / jnp.maximum(jnp.sum(labels[..., 1:] != 0), 1.0)
    
    # Calculate perplexity
    perplexity = jnp.exp(loss)
    
    return {
        'loss': float(loss),
        'accuracy': float(accuracy),
        'perplexity': float(perplexity)
    }


def save_checkpoint(
    state: train_state.TrainState,
    save_dir: Union[str, os.PathLike],
    step: int,
    keep: int = 3,
    overwrite: bool = True,
) -> str:
    """
    Save training state as a checkpoint.
    
    Args:
        state: Training state to save.
        save_dir: Directory to save checkpoint in.
        step: Current training step.
        keep: Number of checkpoints to keep.
        overwrite: Whether to overwrite existing checkpoints.
    
    Returns:
        Path to the saved checkpoint.
    """
    # Create save directory if it doesn't exist
    save_dir = Path(save_dir)
    save_dir.mkdir(parents=True, exist_ok=True)
    
    # Save checkpoint
    checkpoint_path = checkpoints.save_checkpoint(
        ckpt_dir=str(save_dir),
        target=state,
        step=step,
        keep=keep,
        overwrite=overwrite,
    )
    
    return str(checkpoint_path)


def load_checkpoint(
    state: train_state.TrainState,
    checkpoint_path: Union[str, os.PathLike],
) -> Tuple[train_state.TrainState, int]:
    """
    Load training state from a checkpoint.
    
    Args:
        state: Initial training state (for shape information).
        checkpoint_path: Path to the checkpoint.
    
    Returns:
        Tuple of (restored_state, step).
    """
    return checkpoints.restore_checkpoint(
        ckpt_dir=checkpoint_path,
        target=state,
    )


def get_parameter_count(params: flax.core.FrozenDict) -> Dict[str, int]:
    """
    Count the number of parameters in the model.
    
    Args:
        params: Model parameters.
    
    Returns:
        Dictionary with total parameter count and trainable parameter count.
    """
    def count_params(p):
        return jax.tree_util.tree_reduce(
            lambda x, y: x + y,
            jax.tree_util.tree_map(lambda x: x.size, p)
        )
    
    total_params = count_params(params)
    
    # Count only trainable parameters (exclude frozen parameters)
    trainable_params = count_params(
        jax.tree_util.tree_map(
            lambda x: x if isinstance(x, jnp.ndarray) and x.dtype != jnp.bool_ else 0,
            params
        )
    )
    
    return {
        'total_params': total_params,
        'trainable_params': trainable_params,
        'non_trainable_params': total_params - trainable_params
    }


def set_random_seed(seed: int):
    """
    Set random seed for reproducibility.
    
    Args:
        seed: Random seed.
    """
    random.seed(seed)
    np.random.seed(seed)
    jax.random.PRNGKey(seed)


def get_learning_rate(state: train_state.TrainState) -> float:
    """
    Get the current learning rate from the optimizer state.
    
    Args:
        state: Training state.
    
    Returns:
        Current learning rate.
    """
    if hasattr(state.opt_state, 'hyperparams'):
        return state.opt_state.hyperparams['learning_rate']
    elif hasattr(state.opt_state, 'inner_opt_state'):
        return state.opt_state.inner_opt_state.hyperparams['learning_rate']
    else:
        raise ValueError("Could not determine learning rate from optimizer state")
