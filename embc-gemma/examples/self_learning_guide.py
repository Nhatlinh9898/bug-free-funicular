"""
Self-Learning Guide for EMBC Gemma
================================

This guide demonstrates how to use the self-learning framework in EMBC Gemma.
It covers the complete workflow from data preparation to model deployment.
"""

import os
import json
import numpy as np
import jax
import jax.numpy as jnp
from pathlib import Path
from typing import Dict, List, Optional, Tuple, Union

from gemma.gm.learning import (
    SelfLearningTrainer,
    SelfLearningConfig,
    ModelConfig,
    TrainingConfig,
    DataConfig,
    get_default_config,
    set_random_seed
)
from gemma.gm.data import DataPipeline, DatasetConfig
from gemma.gm.data.tokenizer import TokenizerWrapper

# Set random seed for reproducibility
set_random_seed(42)

# Set JAX to use CPU (change to 'gpu' if available)
os.environ['JAX_PLATFORM_NAME'] = 'cpu'


class SelfLearningExample:
    """
    Example implementation of self-learning with EMBC Gemma.
    
    This class demonstrates the complete workflow including:
    1. Data preparation
    2. Model initialization
    3. Self-training with pseudo-labeling
    4. Active learning
    5. Model evaluation and deployment
    """
    
    def __init__(self, config: Optional[SelfLearningConfig] = None):
        """Initialize the example with configuration."""
        self.config = config or get_default_config()
        self.trainer = None
        self.tokenizer = None
        self.data_pipeline = None
    
    def prepare_data(self, data_dir: str = "./data"):
        """
        Prepare and load the training data.
        
        Args:
            data_dir: Directory containing the dataset files.
        """
        print("Preparing data...")
        
        # Create data directory if it doesn't exist
        data_path = Path(data_dir)
        data_path.mkdir(parents=True, exist_ok=True)
        
        # Initialize tokenizer
        self.tokenizer = TokenizerWrapper(
            tokenizer_name=self.config.model_config.model_name,
            cache_dir=self.config.cache_dir
        )
        
        # Initialize data pipeline
        self.data_pipeline = DataPipeline(
            dataset_config=DatasetConfig(
                name="custom",
                batch_size=self.config.training_config.batch_size,
                max_length=self.config.data_config.max_seq_length,
                cache_dir=self.config.cache_dir
            ),
            tokenizer=self.tokenizer
        )
        
        # Load or generate sample data
        train_data = self._load_or_generate_data(
            data_path / "train.jsonl",
            num_samples=1000,
            max_length=self.config.data_config.max_seq_length
        )
        
        val_data = self._load_or_generate_data(
            data_path / "val.jsonl",
            num_samples=200,
            max_length=self.config.data_config.max_seq_length
        )
        
        # Create data loaders
        self.train_loader = self.data_pipeline.create_dataloader(train_data, shuffle=True)
        self.val_loader = self.data_pipeline.create_dataloader(val_data, shuffle=False)
        
        print(f"Prepared {len(train_data)} training and {len(val_data)} validation samples")
    
    def _load_or_generate_data(self, file_path: Path, num_samples: int, max_length: int):
        """Load data from file or generate sample data if file doesn't exist."""
        if file_path.exists():
            # Load existing data
            with open(file_path, 'r', encoding='utf-8') as f:
                return [json.loads(line) for line in f]
        else:
            # Generate sample data
            print(f"Generating sample data at {file_path}")
            data = []
            for i in range(num_samples):
                # Generate random tokens (in a real scenario, this would be actual text)
                length = np.random.randint(10, max_length // 2)
                tokens = np.random.randint(
                    4,  # Start after special tokens
                    self.tokenizer.vocab_size,
                    size=length
                ).tolist()
                
                # Add special tokens
                input_ids = [self.tokenizer.bos_token_id] + tokens + [self.tokenizer.eos_token_id]
                attention_mask = [1] * len(input_ids)
                
                # Create example
                example = {
                    'input_ids': input_ids,
                    'attention_mask': attention_mask,
                    'labels': input_ids[1:] + [self.tokenizer.pad_token_id]  # Shifted for language modeling
                }
                data.append(example)
            
            # Save generated data
            with open(file_path, 'w', encoding='utf-8') as f:
                for example in data:
                    f.write(json.dumps(example) + '\n')
            
            return data
    
    def initialize_trainer(self):
        """Initialize the self-learning trainer."""
        print("Initializing trainer...")
        
        # Create output directories
        os.makedirs(self.config.output_dir, exist_ok=True)
        os.makedirs(self.config.logging_dir, exist_ok=True)
        
        # Initialize trainer
        self.trainer = SelfLearningTrainer(
            config=self.config,
            tokenizer=self.tokenizer,
            train_loader=self.train_loader,
            val_loader=self.val_loader
        )
        
        # Print model summary
        total_params = sum(p.size for p in jax.tree_util.tree_leaves(self.trainer.state.params))
        print(f"Model initialized with {total_params:,} parameters")
    
    def train(self, num_epochs: int = 3):
        """Train the model."""
        if self.trainer is None:
            raise RuntimeError("Trainer not initialized. Call initialize_trainer() first.")
        
        print(f"Starting training for {num_epochs} epochs...")
        self.trainer.train(num_epochs=num_epochs)
    
    def evaluate(self) -> Dict[str, float]:
        """Evaluate the model on the validation set."""
        if self.trainer is None:
            raise RuntimeError("Trainer not initialized. Call initialize_trainer() first.")
        
        print("Running evaluation...")
        metrics = self.trainer.evaluate()
        
        print("\nEvaluation Results:")
        for k, v in metrics.items():
            print(f"  {k}: {v:.4f}")
        
        return metrics
    
    def self_train(self, unlabeled_data: List[Dict], confidence_threshold: float = 0.8):
        """
        Perform self-training using unlabeled data.
        
        Args:
            unlabeled_data: List of unlabeled examples.
            confidence_threshold: Minimum confidence score for pseudo-labels.
        """
        if self.trainer is None:
            raise RuntimeError("Trainer not initialized. Call initialize_trainer() first.")
        
        print(f"Generating pseudo-labels for {len(unlabeled_data)} unlabeled examples...")
        pseudo_labeled = self.trainer.generate_pseudo_labels(
            unlabeled_data,
            confidence_threshold=confidence_threshold
        )
        
        if not pseudo_labeled:
            print("No high-confidence pseudo-labels generated.")
            return
        
        print(f"Generated {len(pseudo_labeled)} high-confidence pseudo-labels")
        
        # Continue training with pseudo-labeled data
        print("Continuing training with pseudo-labeled data...")
        self.trainer.continue_learning(pseudo_labeled)
    
    def active_learning_cycle(self, pool_data: List[Dict], num_cycles: int = 3, samples_per_cycle: int = 10):
        """
        Perform active learning cycles.
        
        Args:
            pool_data: Pool of unlabeled data for active learning.
            num_cycles: Number of active learning cycles.
            samples_per_cycle: Number of samples to query per cycle.
        """
        if self.trainer is None:
            raise RuntimeError("Trainer not initialized. Call initialize_trainer() first.")
        
        for cycle in range(num_cycles):
            print(f"\nActive Learning Cycle {cycle + 1}/{num_cycles}")
            
            # Query the most informative samples
            print(f"Querying {samples_per_cycle} informative samples...")
            samples = self.trainer.active_learning_query(
                pool_data,
                num_samples=samples_per_cycle,
                strategy='uncertainty'  # or 'diversity'
            )
            
            # In a real scenario, these samples would be labeled by a human
            print("Labeling samples... (simulated)")
            
            # Add to training data and continue training
            print("Updating training data and continuing training...")
            self.trainer.continue_learning(samples)
            
            # Remove queried samples from pool
            for sample in samples:
                if sample in pool_data:
                    pool_data.remove(sample)
    
    def save_model(self, output_dir: str):
        """Save the trained model and tokenizer."""
        if self.trainer is None:
            raise RuntimeError("Trainer not initialized. Call initialize_trainer() first.")
        
        print(f"Saving model to {output_dir}...")
        self.trainer.save_model(output_dir)
        print("Model saved successfully!")
    
    @classmethod
    def from_pretrained(cls, model_dir: str, config: Optional[SelfLearningConfig] = None):
        """
        Load a pretrained model.
        
        Args:
            model_dir: Directory containing the pretrained model.
            config: Optional configuration (if None, will be loaded from model_dir).
        """
        example = cls(config)
        
        # Load tokenizer
        example.tokenizer = TokenizerWrapper.from_pretrained(model_dir)
        
        # Initialize trainer with loaded model
        example.trainer = SelfLearningTrainer.from_pretrained(
            model_dir=model_dir,
            config=config,
            tokenizer=example.tokenizer
        )
        
        return example


def main():
    """Run the complete self-learning example."""
    # Configuration
    config = get_default_config()
    
    # Customize config
    config.model_config = ModelConfig(
        hidden_size=256,
        num_attention_heads=8,
        num_hidden_layers=6,
        intermediate_size=1024,
        vocab_size=32000,
        max_position_embeddings=2048
    )
    
    config.training_config = TrainingConfig(
        learning_rate=1e-4,
        num_train_epochs=3,
        batch_size=8,
        warmup_steps=100,
        gradient_accumulation_steps=2
    )
    
    config.data_config = DataConfig(
        max_seq_length=512,
        preprocessing_num_workers=2
    )
    
    config.output_dir = "./output"
    config.logging_dir = "./logs"
    
    # Initialize and run the example
    example = SelfLearningExample(config)
    
    try:
        # 1. Prepare data
        example.prepare_data()
        
        # 2. Initialize trainer
        example.initialize_trainer()
        
        # 3. Initial training
        example.train(num_epochs=2)
        
        # 4. Evaluate
        example.evaluate()
        
        # 5. Self-training with unlabeled data
        # In a real scenario, this would be actual unlabeled data
        unlabeled_data = [
            {'input_ids': [1] + list(np.random.randint(4, 100, size=50)) + [2]}
            for _ in range(100)
        ]
        example.self_train(unlabeled_data)
        
        # 6. Active learning
        pool_data = [
            {'input_ids': [1] + list(np.random.randint(4, 100, size=50)) + [2]}
            for _ in range(200)
        ]
        example.active_learning_cycle(pool_data, num_cycles=2, samples_per_cycle=5)
        
        # 7. Final evaluation
        example.evaluate()
        
        # 8. Save the trained model
        example.save_model("./saved_model")
        
        print("\nSelf-learning example completed successfully!")
        
    except Exception as e:
        print(f"Error during self-learning: {e}")
        raise


if __name__ == "__main__":
    main()
