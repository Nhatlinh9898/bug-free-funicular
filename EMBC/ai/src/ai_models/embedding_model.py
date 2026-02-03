"""Text embedding module for EMBC AI."""
import torch
import torch.nn.functional as F
from typing import List, Dict, Any, Optional, Union
import numpy as np
from .config import ModelConfig
import logging

logger = logging.getLogger(__name__)

class EmbeddingModel:
    """A class for generating text embeddings."""
    
    def __init__(self, model_config: Optional[ModelConfig] = None):
        """Initialize the embedding model.
        
        Args:
            model_config: Configuration for the model. If None, uses default config.
        """
        self.config = model_config or ModelConfig()
        self.device = torch.device(self.config.device if torch.cuda.is_available() else "cpu")
        self.model = self._load_model()
        self.tokenizer = self._load_tokenizer()
        
    def _load_model(self) -> torch.nn.Module:
        """Load the embedding model."""
        # In a real implementation, this would load the actual model
        # For now, we'll use a dummy model
        class DummyModel(torch.nn.Module):
            def __init__(self, config):
                super().__init__()
                self.embedding_dim = config.hidden_size
                self.dummy = torch.nn.Parameter(torch.zeros(1))
                
            def forward(self, input_ids, attention_mask=None):
                batch_size, seq_len = input_ids.shape
                # Generate random embeddings for demo
                return {
                    'last_hidden_state': torch.randn(
                        batch_size, seq_len, self.embedding_dim,
                        device=input_ids.device
                    )
                }
        
        logger.info(f"Loading embedding model on {self.device}")
        model = DummyModel(self.config)
        return model.to(self.device)
    
    def _load_tokenizer(self):
        """Load the tokenizer."""
        # In a real implementation, this would load the actual tokenizer
        class DummyTokenizer:
            def __init__(self):
                self.pad_token_id = 0
                
            def __call__(self, text, return_tensors=None, **kwargs):
                # Simple tokenization for demo
                if isinstance(text, str):
                    text = [text]
                
                input_ids = []
                attention_mask = []
                
                for t in text:
                    # Simple tokenization: take first 100 characters
                    tokens = [ord(c) for c in t[:100]]
                    input_ids.append(tokens)
                    attention_mask.append([1] * len(tokens))
                
                if return_tensors == 'pt':
                    return {
                        'input_ids': torch.tensor(input_ids),
                        'attention_mask': torch.tensor(attention_mask)
                    }
                return {
                    'input_ids': input_ids,
                    'attention_mask': attention_mask
                }
                
        return DummyTokenizer()
    
    def embed(
        self,
        texts: Union[str, List[str]],
        batch_size: int = 32,
        **kwargs
    ) -> np.ndarray:
        """Generate embeddings for input texts.
        
        Args:
            texts: Input text or list of texts to embed.
            batch_size: Batch size for processing.
            **kwargs: Additional parameters.
            
        Returns:
            Numpy array of embeddings with shape (num_texts, embedding_dim).
        """
        if isinstance(texts, str):
            texts = [texts]
            
        self.model.eval()
        all_embeddings = []
        
        # Process in batches
        for i in range(0, len(texts), batch_size):
            batch_texts = texts[i:i + batch_size]
            
            # Tokenize batch
            inputs = self.tokenizer(
                batch_texts,
                return_tensors="pt",
                padding=True,
                truncation=True,
                max_length=self.config.max_sequence_length
            )
            
            input_ids = inputs["input_ids"].to(self.device)
            attention_mask = inputs["attention_mask"].to(self.device)
            
            # Get embeddings
            with torch.no_grad():
                outputs = self.model(input_ids, attention_mask=attention_mask)
                
                # Mean pooling
                token_embeddings = outputs['last_hidden_state']
                input_mask_expanded = attention_mask.unsqueeze(-1).expand(token_embeddings.size()).float()
                sum_embeddings = torch.sum(token_embeddings * input_mask_expanded, 1)
                sum_mask = torch.clamp(input_mask_expanded.sum(1), min=1e-9)
                embeddings = sum_embeddings / sum_mask
                
                all_embeddings.append(embeddings.cpu().numpy())
        
        # Concatenate all batches
        if len(all_embeddings) == 0:
            return np.array([])
            
        return np.concatenate(all_embeddings, axis=0)
    
    def __call__(self, *args, **kwargs):
        """Alias for embed method."""
        return self.embed(*args, **kwargs)
