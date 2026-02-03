"""
Embeddings Module for Vietnamese Text

This module provides functionality for generating word and sentence embeddings
for Vietnamese text using various pre-trained models.
"""

import os
import numpy as np
from typing import List, Dict, Any, Optional, Union, Tuple
from dataclasses import dataclass, field
import logging

# Try to import required libraries
try:
    import torch
    import torch.nn.functional as F
    from transformers import AutoModel, AutoTokenizer, AutoConfig
    TRANSFORMERS_AVAILABLE = True
except ImportError:
    TRANSFORMERS_AVAILABLE = False
    logging.warning("Transformers library not available. Some functionality will be limited.")

try:
    import sentence_transformers
    from sentence_transformers import SentenceTransformer
    SENTENCE_TRANSFORMERS_AVAILABLE = True
except ImportError:
    SENTENCE_TRANSFORMERS_AVAILABLE = False
    logging.warning("Sentence-Transformers library not available. Some functionality will be limited.")

@dataclass
class EmbeddingConfig:
    """Configuration for text embeddings."""
    model_name: str = "vinai/phobert-base"
    max_length: int = 128
    batch_size: int = 32
    device: str = "cuda" if torch.cuda.is_available() else "cpu"
    normalize_embeddings: bool = True
    use_mean_pooling: bool = True
    add_special_tokens: bool = True
    return_tensors: Optional[str] = None  # 'pt', 'np', None
    output_value: str = 'pooler_output'  # 'pooler_output', 'last_hidden_state', 'hidden_states'
    
    # Cache settings
    use_cache: bool = True
    cache_dir: Optional[str] = None
    
    # Sentence-Transformers specific
    use_sentence_transformers: bool = True
    sentence_transformer_name: str = "keepitreal/vietnamese-sbert"

class TextEmbedder:
    """
    Text embedder for Vietnamese text using pre-trained language models.
    
    This class provides functionality to generate embeddings for Vietnamese text
    using various pre-trained models from Hugging Face Transformers or
    Sentence-Transformers.
    """
    
    def __init__(self, config: Optional[EmbeddingConfig] = None):
        """Initialize the text embedder with optional configuration."""
        self.config = config or EmbeddingConfig()
        self.model = None
        self.tokenizer = None
        self._initialized = False
        
        # Initialize the model and tokenizer
        self._initialize_model()
    
    def _initialize_model(self):
        """Initialize the model and tokenizer based on the configuration."""
        if self._initialized:
            return
            
        if not TRANSFORMERS_AVAILABLE and not SENTENCE_TRANSFORMERS_AVAILABLE:
            raise ImportError(
                "Neither Transformers nor Sentence-Transformers are available. "
                "Please install at least one of them with: pip install transformers sentence-transformers"
            )
        
        try:
            if self.config.use_sentence_transformers and SENTENCE_TRANSFORMERS_AVAILABLE:
                self._initialize_sentence_transformer()
            else:
                self._initialize_transformers()
                
            self._initialized = True
            
        except Exception as e:
            raise RuntimeError(f"Failed to initialize the embedding model: {str(e)}")
    
    def _initialize_transformers(self):
        """Initialize a Hugging Face Transformers model."""
        if not TRANSFORMERS_AVAILABLE:
            raise ImportError("Transformers library is not available. Please install it with: pip install transformers")
        
        # Set cache directory if specified
        cache_dir = self.config.cache_dir
        if cache_dir:
            os.makedirs(cache_dir, exist_ok=True)
        
        # Load tokenizer and model
        self.tokenizer = AutoTokenizer.from_pretrained(
            self.config.model_name,
            cache_dir=cache_dir,
            use_fast=True
        )
        
        self.model = AutoModel.from_pretrained(
            self.config.model_name,
            cache_dir=cache_dir
        ).to(self.config.device)
        
        # Set model to evaluation mode
        self.model.eval()
    
    def _initialize_sentence_transformer(self):
        """Initialize a Sentence-Transformers model."""
        if not SENTENCE_TRANSFORMERS_AVAILABLE:
            raise ImportError(
                "Sentence-Transformers library is not available. "
                "Please install it with: pip install sentence-transformers"
            )
        
        # Set cache directory if specified
        cache_dir = self.config.cache_dir
        if cache_dir:
            os.environ['SENTENCE_TRANSFORMERS_HOME'] = cache_dir
            os.makedirs(cache_dir, exist_ok=True)
        
        # Load the model
        self.model = SentenceTransformer(
            self.config.sentence_transformer_name,
            device=self.config.device
        )
        
        # Set tokenizer for compatibility
        self.tokenizer = self.model.tokenizer
    
    def embed(
        self,
        texts: Union[str, List[str]],
        batch_size: Optional[int] = None,
        **kwargs
    ) -> Union[np.ndarray, torch.Tensor]:
        """
        Generate embeddings for the input text(s).
        
        Args:
            texts: Input text or list of texts to embed
            batch_size: Batch size for processing. If None, uses the config value.
            **kwargs: Additional arguments to override config settings
            
        Returns:
            Embeddings as a numpy array or PyTorch tensor
        """
        if not self._initialized:
            self._initialize_model()
        
        # Handle single string input
        is_single = isinstance(texts, str)
        if is_single:
            texts = [texts]
        
        # Override config with any provided kwargs
        config = self._update_config_from_kwargs(kwargs)
        batch_size = batch_size or config.batch_size
        
        # Generate embeddings in batches
        all_embeddings = []
        
        with torch.no_grad():
            for i in range(0, len(texts), batch_size):
                batch = texts[i:i + batch_size]
                
                if config.use_sentence_transformers and SENTENCE_TRANSFORMERS_AVAILABLE:
                    # Use Sentence-Transformers for embedding
                    batch_embeddings = self.model.encode(
                        batch,
                        convert_to_numpy=config.return_tensors != 'pt',
                        normalize_embeddings=config.normalize_embeddings,
                        batch_size=batch_size,
                        show_progress_bar=False
                    )
                else:
                    # Use standard Transformers for embedding
                    inputs = self.tokenizer(
                        batch,
                        padding=True,
                        truncation=True,
                        max_length=config.max_length,
                        return_tensors='pt',
                        add_special_tokens=config.add_special_tokens
                    ).to(config.device)
                    
                    outputs = self.model(**inputs, return_dict=True)
                    
                    # Get the embeddings
                    if config.output_value == 'pooler_output' and hasattr(outputs, 'pooler_output'):
                        batch_embeddings = outputs.pooler_output
                    elif config.output_value == 'last_hidden_state':
                        # Mean pooling
                        token_embeddings = outputs.last_hidden_state
                        input_mask = inputs['attention_mask'].unsqueeze(-1).expand(token_embeddings.size()).float()
                        batch_embeddings = torch.sum(token_embeddings * input_mask, 1) / torch.clamp(input_mask.sum(1), min=1e-9)
                    else:
                        raise ValueError(f"Unsupported output_value: {config.output_value}")
                    
                    if config.normalize_embeddings:
                        batch_embeddings = F.normalize(batch_embeddings, p=2, dim=1)
                    
                    # Convert to numpy if needed
                    if config.return_tensors == 'np' or config.return_tensors is None:
                        batch_embeddings = batch_embeddings.cpu().numpy()
                
                all_embeddings.append(batch_embeddings)
        
        # Combine all batch results
        if config.use_sentence_transformers and SENTENCE_TRANSFORMERS_AVAILABLE and config.return_tensors != 'pt':
            # Sentence-Transformers already returns a numpy array
            embeddings = np.vstack(all_embeddings) if len(all_embeddings) > 1 else all_embeddings[0]
        else:
            # For PyTorch tensors or when using standard Transformers
            if config.return_tensors == 'pt':
                embeddings = torch.cat(all_embeddings, dim=0)
            else:
                if isinstance(all_embeddings[0], np.ndarray):
                    embeddings = np.vstack(all_embeddings) if len(all_embeddings) > 1 else all_embeddings[0]
                else:
                    embeddings = torch.cat(all_embeddings, dim=0).cpu().numpy()
        
        # Return single embedding for single input
        if is_single:
            return embeddings[0]
            
        return embeddings
    
    def _update_config_from_kwargs(self, kwargs: Dict[str, Any]) -> EmbeddingConfig:
        """Update config with values from kwargs."""
        # Create a copy of the config
        config = EmbeddingConfig(**self.config.__dict__)
        
        # Update with any provided kwargs
        for key, value in kwargs.items():
            if hasattr(config, key):
                setattr(config, key, value)
        
        return config
    
    def get_sentence_embedding_dimension(self) -> int:
        """Get the dimension of the sentence embeddings."""
        if not self._initialized:
            self._initialize_model()
            
        if hasattr(self.model, 'get_sentence_embedding_dimension'):
            return self.model.get_sentence_embedding_dimension()
        
        # For standard Transformers models, return the hidden size
        if hasattr(self.model, 'config'):
            return self.model.config.hidden_size
        
        # Default dimension if cannot determine
        return 768
    
    def save(self, output_path: str):
        """Save the model and tokenizer to the specified path."""
        if not self._initialized:
            raise RuntimeError("Model is not initialized. Call embed() first.")
        
        os.makedirs(output_path, exist_ok=True)
        
        if hasattr(self.model, 'save'):
            self.model.save(output_path)
        elif hasattr(self.model, 'save_pretrained'):
            self.model.save_pretrained(output_path)
            self.tokenizer.save_pretrained(output_path)
        else:
            raise NotImplementedError("Saving is not supported for this model type.")
    
    @classmethod
    def load(cls, model_path: str, **kwargs):
        """Load a saved model from the specified path."""
        config = EmbeddingConfig(**kwargs)
        instance = cls(config)
        
        if os.path.isfile(os.path.join(model_path, 'config.json')):
            # Standard Transformers model
            instance.model = AutoModel.from_pretrained(model_path).to(config.device)
            instance.tokenizer = AutoTokenizer.from_pretrained(model_path)
        else:
            # Try loading as Sentence-Transformers model
            if SENTENCE_TRANSFORMERS_AVAILABLE:
                instance.model = SentenceTransformer(model_path, device=config.device)
                instance.tokenizer = instance.model.tokenizer
            else:
                raise ImportError(
                    "Sentence-Transformers is required to load this model. "
                    "Install with: pip install sentence-transformers"
                )
        
        instance._initialized = True
        return instance

# Default embedder instance for convenience
default_embedder = TextEmbedder()

def embed(
    texts: Union[str, List[str]],
    model_name: Optional[str] = None,
    **kwargs
) -> Union[np.ndarray, torch.Tensor]:
    """
    Convenience function to generate embeddings using the default embedder.
    
    Args:
        texts: Input text or list of texts to embed
        model_name: Name of the pre-trained model to use
        **kwargs: Additional arguments to pass to the embedder
        
    Returns:
        Embeddings as a numpy array or PyTorch tensor
    """
    if model_name is not None:
        kwargs['model_name'] = model_name
    
    if 'config' in kwargs:
        return TextEmbedder(config=kwargs.pop('config')).embed(texts, **kwargs)
    
    return default_embedder.embed(texts, **kwargs)
