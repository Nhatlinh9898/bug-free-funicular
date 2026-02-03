# EMBC Gemma Self-Learning Framework

A comprehensive framework for self-supervised learning, continual learning, and model adaptation in the EMBC Gemma project.

## Table of Contents

- [Features](#features)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Components](#components)
- [Examples](#examples)
- [Advanced Usage](#advanced-usage)
- [API Reference](#api-reference)
- [Contributing](#contributing)
- [License](#license)

## Features

- **Self-Training**: Automatically generate pseudo-labels for unlabeled data
- **Active Learning**: Select the most informative samples for labeling
- **Online Learning**: Continuously update the model with new data
- **Flexible Configuration**: Easily customize model architecture and training parameters
- **Efficient Training**: Optimized for JAX/Flax with support for hardware acceleration
- **Comprehensive Logging**: Track training progress with TensorBoard

## Installation

1. **Prerequisites**:
   - Python 3.8+
   - pip
   - JAX (with appropriate backend: CPU, GPU, or TPU)

2. **Install the package**:
   ```bash
   # Install core dependencies
   pip install -r requirements.txt
   
   # For GPU support (CUDA 11.8)
   pip install --upgrade "jax[cuda11_pip]" -f https://storage.googleapis.com/jax-releases/jax_cuda_releases.html
   ```

## Quick Start

1. **Basic Usage**:
   ```python
   from gemma.gm.learning import SelfLearningTrainer, get_default_config
   
   # Get default configuration
   config = get_default_config()
   
   # Initialize trainer
   trainer = SelfLearningTrainer(config)
   
   # Train the model
   trainer.train(num_epochs=5)
   
   # Generate pseudo-labels
   pseudo_labeled = trainer.generate_pseudo_labels(unlabeled_data)
   
   # Continue training with pseudo-labeled data
   trainer.continue_learning(pseudo_labeled)
   ```

2. **Run the example**:
   ```bash
   python examples/self_learning_guide.py
   ```

## Configuration

The framework is highly configurable through the `SelfLearningConfig` class:

```python
from gemma.gm.learning import SelfLearningConfig, ModelConfig, TrainingConfig, DataConfig

# Custom configuration
config = SelfLearningConfig(
    model_config=ModelConfig(
        hidden_size=768,
        num_attention_heads=12,
        num_hidden_layers=12,
        vocab_size=32000
    ),
    training_config=TrainingConfig(
        learning_rate=2e-5,
        batch_size=32,
        num_train_epochs=3
    ),
    data_config=DataConfig(
        max_seq_length=512,
        preprocessing_num_workers=4
    ),
    output_dir="./output",
    logging_dir="./logs"
)
```

## Components

### 1. Self-Learning Trainer

The main class that orchestrates the self-learning process:
- Handles model training and evaluation
- Manages data loading and preprocessing
- Implements self-training and active learning
- Handles checkpointing and logging

### 2. Data Pipeline

Flexible data processing with support for:
- Multiple input formats (JSONL, CSV, etc.)
- Custom tokenization
- Batching and shuffling
- Data augmentation

### 3. Model Architecture

Based on the Gemma architecture with support for:
- Transformer-based language models
- Mixed precision training
- Gradient checkpointing
- Distributed training

## Examples

### Self-Training

```python
# Initialize trainer
trainer = SelfLearningTrainer(config)

# Generate pseudo-labels for unlabeled data
pseudo_labeled = trainer.generate_pseudo_labels(
    unlabeled_data,
    confidence_threshold=0.8
)

# Continue training with pseudo-labeled data
trainer.continue_learning(pseudo_labeled)
```

### Active Learning

```python
# Initialize active learning pool
pool = ActiveLearningPool(unlabeled_data)

# Active learning loop
for cycle in range(num_cycles):
    # Query most informative samples
    samples = trainer.active_learning_query(
        pool,
        num_samples=10,
        strategy='uncertainty'  # or 'diversity'
    )
    
    # Label samples (in a real scenario, this would be done by a human)
    labeled_samples = label_samples(samples)
    
    # Add to training data and continue training
    trainer.continue_learning(labeled_samples)
    
    # Remove queried samples from pool
    pool.remove(samples)
```

### Online Learning

```python
# Initialize online learning
online_learner = OnlineLearner(trainer)

# Process streaming data
for batch in data_stream:
    # Update model with new data
    metrics = online_learner.update(batch)
    
    # Log metrics
    logger.log_metrics(metrics)
```

## Advanced Usage

### Custom Models

You can use custom models by subclassing `flax.linen.Module`:

```python
import flax.linen as nn

class CustomModel(nn.Module):
    config: dict
    
    def setup(self):
        # Initialize model layers
        self.embed = nn.Embed(
            num_embeddings=self.config['vocab_size'],
            features=self.config['hidden_size']
        )
        # Add more layers...
    
    def __call__(self, input_ids, training=False):
        # Implement forward pass
        x = self.embed(input_ids)
        # Add more layers...
        return x

# Use custom model in trainer
config.model_config = {
    'model_class': CustomModel,
    'hidden_size': 768,
    # Other config parameters...
}
trainer = SelfLearningTrainer(config)
```

### Custom Metrics

Add custom metrics by extending the `compute_metrics` function:

```python
def custom_metrics(logits, labels):
    # Compute standard metrics
    metrics = compute_metrics(logits, labels)
    
    # Add custom metrics
    preds = jnp.argmax(logits, axis=-1)
    f1 = compute_f1_score(preds, labels)
    
    metrics['f1_score'] = f1
    return metrics

# Use custom metrics in trainer
trainer.compute_metrics = custom_metrics
```

## API Reference

### Classes

- `SelfLearningTrainer`: Main class for self-learning
- `SelfLearningConfig`: Configuration for the trainer
- `ModelConfig`: Model architecture configuration
- `TrainingConfig`: Training parameters
- `DataConfig`: Data processing configuration
- `ActiveLearningPool`: Manages unlabeled data pool for active learning
- `OnlineLearner`: Handles online/streaming learning

### Key Methods

- `trainer.train()`: Train the model
- `trainer.evaluate()`: Evaluate on validation data
- `trainer.generate_pseudo_labels()`: Generate pseudo-labels for unlabeled data
- `trainer.active_learning_query()`: Query informative samples for labeling
- `trainer.save_model()`: Save the trained model
- `trainer.load_model()`: Load a trained model

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a pull request

## License

This project is licensed under the Apache 2.0 License - see the [LICENSE](LICENSE) file for details.
