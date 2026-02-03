"""Configuration classes for AI models."""
from dataclasses import dataclass, field
from typing import Optional, List, Dict, Any

@dataclass
class ModelConfig:
    """Configuration for loading and initializing AI models."""
    model_name: str = "embc-ai-model"
    model_path: str = "models/embc_model"
    device: str = "cuda"  # or "cpu"
    dtype: str = "float16"  # or "float32", "bfloat16"
    max_sequence_length: int = 8192
    vocab_size: int = 256000
    num_layers: int = 32
    num_heads: int = 32
    head_dim: int = 128
    hidden_size: int = 4096
    intermediate_size: int = 16384
    rope_theta: float = 10000.0
    attention_dropout: float = 0.0
    attention_bias: bool = False
    use_cache: bool = True
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {k: v for k, v in self.__dict__.items() if not k.startswith('_')}

@dataclass
class GenerationConfig:
    """Configuration for text generation."""
    max_length: int = 512
    max_new_tokens: Optional[int] = None
    min_length: int = 1
    temperature: float = 0.7
    top_k: int = 50
    top_p: float = 0.9
    repetition_penalty: float = 1.0
    length_penalty: float = 1.0
    no_repeat_ngram_size: int = 0
    do_sample: bool = True
    num_beams: int = 1
    num_return_sequences: int = 1
    pad_token_id: Optional[int] = None
    eos_token_id: Optional[int] = None
    
    def to_dict(self) -> Dict[str, Any]:
        """Convert config to dictionary."""
        return {k: v for k, v in self.__dict__.items() if v is not None}
