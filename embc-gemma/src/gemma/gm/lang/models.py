"""
Vietnamese Language Models

This module provides pre-trained models and utilities for Vietnamese language processing tasks,
including text classification, named entity recognition, text generation, question answering,
and machine translation.
"""

import os
import json
import logging
import numpy as np
from typing import Any, Dict, List, Optional, Tuple, Union, Type, TypeVar
from dataclasses import dataclass, field, asdict
from pathlib import Path
import torch
from torch import nn
from torch.utils.data import Dataset, DataLoader
from transformers import (
    AutoModel, AutoModelForSequenceClassification, AutoModelForTokenClassification,
    AutoModelForQuestionAnswering, AutoModelForCausalLM, AutoModelForSeq2SeqLM,
    AutoTokenizer, AutoConfig, PreTrainedModel, PreTrainedTokenizer, 
    TrainingArguments, Trainer, EvalPrediction, set_seed
)
from transformers.modeling_utils import unwrap_model
from transformers.trainer_utils import get_last_checkpoint

# Setup logging
logger = logging.getLogger(__name__)

# Type variables for generic model typing
T = TypeVar('T', bound='VietnameseModel')

# Default paths
DEFAULT_CACHE_DIR = os.path.join(str(Path.home()), ".cache", "embc_gemma", "models")
DEFAULT_OUTPUT_DIR = "./results"
DEFAULT_LOGGING_DIR = "./logs"

@dataclass
class ModelConfig:
    """Configuration for Vietnamese language models."""
    model_name_or_path: str = "vinai/phobert-base"
    cache_dir: str = DEFAULT_CACHE_DIR
    output_dir: str = DEFAULT_OUTPUT_DIR
    logging_dir: str = DEFAULT_LOGGING_DIR
    max_length: int = 128
    batch_size: int = 32
    learning_rate: float = 2e-5
    num_train_epochs: int = 3
    weight_decay: float = 0.01
    warmup_ratio: float = 0.1
    logging_steps: int = 100
    save_steps: int = 1000
    eval_steps: int = 1000
    save_total_limit: int = 2
    seed: int = 42
    fp16: bool = torch.cuda.is_available()
    device: str = "cuda" if torch.cuda.is_available() else "cpu"

    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return asdict(self)

    @classmethod
    def from_dict(cls, config_dict: Dict[str, Any]) -> 'ModelConfig':
        """Create config from dictionary."""
        return cls(**config_dict)

    def save_pretrained(self, save_directory: str):
        """Save configuration to a directory."""
        os.makedirs(save_directory, exist_ok=True)
        output_config_file = os.path.join(save_directory, "config.json")
        with open(output_config_file, "w", encoding="utf-8") as f:
            json.dump(self.to_dict(), f, indent=2, ensure_ascii=False)

    @classmethod
    def from_pretrained(cls, model_name_or_path: str, **kwargs) -> 'ModelConfig':
        """Load configuration from a directory or model name."""
        if os.path.isdir(model_name_or_path):
            config_file = os.path.join(model_name_or_path, "config.json")
            if os.path.exists(config_file):
                with open(config_file, "r", encoding="utf-8") as f:
                    config_dict = json.load(f)
                return cls.from_dict(config_dict)
        return cls(model_name_or_path=model_name_or_path, **kwargs)

class VietnameseModel:
    """Base class for Vietnamese language models."""
    
    def __init__(self, config: Optional[ModelConfig] = None):
        self.config = config or ModelConfig()
        self.model = None
        self.tokenizer = None
        self.device = torch.device(self.config.device)
        self._setup_logging()
        self._set_seed()
    
    def _setup_logging(self):
        """Setup basic logging."""
        logging.basicConfig(
            format="%(asctime)s - %(levelname)s - %(name)s - %(message)s",
            datefmt="%m/%d/%Y %H:%M:%S",
            level=logging.INFO,
        )
    
    def _set_seed(self):
        """Set random seed for reproducibility."""
        set_seed(self.config.seed)
        if torch.cuda.is_available():
            torch.cuda.manual_seed_all(self.config.seed)
    
    def save_pretrained(self, save_directory: str):
        """Save model and tokenizer to a directory."""
        if self.model is not None and hasattr(self.model, 'save_pretrained'):
            self.model.save_pretrained(save_directory)
        if self.tokenizer is not None and hasattr(self.tokenizer, 'save_pretrained'):
            self.tokenizer.save_pretrained(save_directory)
        if self.config is not None:
            self.config.save_pretrained(save_directory)
    
    @classmethod
    def from_pretrained(
        cls: Type[T], 
        model_name_or_path: str, 
        config: Optional[ModelConfig] = None,
        **kwargs
    ) -> T:
        """Load a pretrained model from a directory or model name."""
        if config is None:
            config = ModelConfig.from_pretrained(model_name_or_path, **kwargs)
        
        # Create model instance
        model = cls(config)
        
        # Load tokenizer
        model.tokenizer = AutoTokenizer.from_pretrained(
            model_name_or_path,
            cache_dir=config.cache_dir,
            use_fast=True
        )
        
        return model
    
    def to(self, device: str):
        """Move model to the specified device."""
        if self.model is not None:
            self.model = self.model.to(device)
        self.device = torch.device(device)
        return self

class VietnameseTextClassifier(VietnameseModel):
    """Vietnamese text classification model."""
    
    def __init__(self, config: Optional[ModelConfig] = None):
        super().__init__(config)
        self.num_labels = None
    
    @classmethod
    def from_pretrained(
        cls, 
        model_name_or_path: str, 
        config: Optional[ModelConfig] = None,
        num_labels: Optional[int] = None,
        **kwargs
    ) -> 'VietnameseTextClassifier':
        """Load a pretrained text classification model."""
        instance = super().from_pretrained(model_name_or_path, config, **kwargs)
        
        # Load model
        if num_labels is None:
            try:
                model_config = AutoConfig.from_pretrained(model_name_or_path)
                num_labels = getattr(model_config, 'num_labels', 2)
            except:
                num_labels = 2
        
        instance.num_labels = num_labels
        instance.model = AutoModelForSequenceClassification.from_pretrained(
            model_name_or_path,
            num_labels=num_labels,
            cache_dir=instance.config.cache_dir
        ).to(instance.device)
        
        return instance
    
    def predict(self, texts: Union[str, List[str]], **kwargs) -> Dict[str, Any]:
        """Make predictions on input texts."""
        if not isinstance(texts, list):
            texts = [texts]
        
        # Tokenize inputs
        inputs = self.tokenizer(
            texts,
            padding=True,
            truncation=True,
            max_length=self.config.max_length,
            return_tensors="pt"
        ).to(self.device)
        
        # Make predictions
        self.model.eval()
        with torch.no_grad():
            outputs = self.model(**inputs)
        
        # Process outputs
        logits = outputs.logits
        probs = torch.softmax(logits, dim=-1).cpu().numpy()
        preds = np.argmax(probs, axis=1)
        
        return {
            'predictions': preds,
            'probabilities': probs,
            'logits': logits.cpu().numpy()
        }

class VietnameseNER(VietnameseModel):
    """Vietnamese Named Entity Recognition model."""
    
    def __init__(self, config: Optional[ModelConfig] = None):
        super().__init__(config)
        self.label_list = None
    
    @classmethod
    def from_pretrained(
        cls, 
        model_name_or_path: str, 
        config: Optional[ModelConfig] = None,
        label_list: Optional[List[str]] = None,
        **kwargs
    ) -> 'VietnameseNER':
        """Load a pretrained NER model."""
        instance = super().from_pretrained(model_name_or_path, config, **kwargs)
        
        # Set up label list
        if label_list is None:
            try:
                model_config = AutoConfig.from_pretrained(model_name_or_path)
                label_list = getattr(model_config, 'label_list', 
                    ['O', 'B-PER', 'I-PER', 'B-ORG', 'I-ORG', 'B-LOC', 'I-LOC'])
            except:
                label_list = ['O', 'B-PER', 'I-PER', 'B-ORG', 'I-ORG', 'B-LOC', 'I-LOC']
        
        instance.label_list = label_list
        instance.id2label = {i: label for i, label in enumerate(label_list)}
        instance.label2id = {label: i for i, label in enumerate(label_list)}
        
        # Load model
        instance.model = AutoModelForTokenClassification.from_pretrained(
            model_name_or_path,
            num_labels=len(label_list),
            id2label=instance.id2label,
            label2id=instance.label2id,
            cache_dir=instance.config.cache_dir
        ).to(instance.device)
        
        return instance

# Add more model classes as needed
