import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from transformers import AutoTokenizer, AutoModel
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ZeroShotLearningModel(BaseModel):
    """Base class for zero-shot learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'clip'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.tokenizer = None
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self) -> Any:
        """Create zero-shot learning model"""
        if self.model_type == 'clip':
            return self.create_clip_model()
        elif self.model_type == 'bert':
            return self.create_bert_model()
        else:  # vision_transformer
            return self.create_vision_transformer_model()
        
    def create_clip_model(self) -> Any:
        """Create CLIP model"""
        from transformers import CLIPModel, CLIPProcessor
        
        model = CLIPModel.from_pretrained(self.config['pretrained_model'])
        processor = CLIPProcessor.from_pretrained(self.config['pretrained_model'])
        
        return {
            'model': model,
            'processor': processor
        }
        
    def create_bert_model(self) -> Any:
        """Create BERT model"""
        self.tokenizer = AutoTokenizer.from_pretrained(self.config['pretrained_model'])
        model = AutoModel.from_pretrained(self.config['pretrained_model'])
        
        return {
            'model': model,
            'tokenizer': self.tokenizer
        }
        
    def create_vision_transformer_model(self) -> Any:
        """Create Vision Transformer model"""
        from transformers import ViTModel, ViTFeatureExtractor
        
        model = ViTModel.from_pretrained(self.config['pretrained_model'])
        feature_extractor = ViTFeatureExtractor.from_pretrained(self.config['pretrained_model'])
        
        return {
            'model': model,
            'feature_extractor': feature_extractor
        }
        
    def encode_text(self, text: str) -> torch.Tensor:
        """Encode text"""
        if self.model_type == 'clip':
            inputs = self.model['processor'](text=text, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'].get_text_features(**inputs)
            return outputs
        elif self.model_type == 'bert':
            inputs = self.tokenizer(text, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'](**inputs)[0]
            return outputs.mean(dim=1)
        else:  # vision_transformer
            inputs = self.tokenizer(text, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'](**inputs)[0]
            return outputs.mean(dim=1)
        
    def encode_image(self, image: Any) -> torch.Tensor:
        """Encode image"""
        if self.model_type == 'clip':
            inputs = self.model['processor'](images=image, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'].get_image_features(**inputs)
            return outputs
        elif self.model_type == 'vision_transformer':
            inputs = self.model['feature_extractor'](image, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'](**inputs)[0]
            return outputs.mean(dim=1)
        else:  # bert
            raise ValueError("Bert model does not support image encoding")
        
    def zero_shot_classification(self, 
                               X: pd.DataFrame,
                               candidate_labels: List[str]) -> Dict[str, Any]:
        """Zero-shot classification"""
        # Encode candidate labels
        label_embeddings = []
        for label in candidate_labels:
            label_embeddings.append(self.encode_text(label))
        label_embeddings = torch.stack(label_embeddings)
        
        # Encode input data
        if self.model_type in ['clip', 'vision_transformer']:
            # For image data
            X_embeddings = []
            for image in X:
                X_embeddings.append(self.encode_image(image))
            X_embeddings = torch.stack(X_embeddings)
        else:  # bert
            # For text data
            X_embeddings = []
            for text in X:
                X_embeddings.append(self.encode_text(text))
            X_embeddings = torch.stack(X_embeddings)
        
        # Calculate similarities
        similarities = torch.matmul(X_embeddings, label_embeddings.T)
        
        # Get predictions
        _, predicted = similarities.max(1)
        
        # Get probabilities
        probs = torch.softmax(similarities, dim=1)
        
        return {
            'predictions': predicted.cpu().numpy(),
            'probabilities': probs.cpu().numpy(),
            'candidate_labels': candidate_labels
        }
        
    def zero_shot_retrieval(self, 
                           query: str,
                           candidates: List[Any]) -> Dict[str, Any]:
        """Zero-shot retrieval"""
        # Encode query
        query_embedding = self.encode_text(query)
        
        # Encode candidates
        candidate_embeddings = []
        for candidate in candidates:
            if self.model_type in ['clip', 'vision_transformer']:
                candidate_embeddings.append(self.encode_image(candidate))
            else:  # bert
                candidate_embeddings.append(self.encode_text(candidate))
        candidate_embeddings = torch.stack(candidate_embeddings)
        
        # Calculate similarities
        similarities = torch.matmul(query_embedding, candidate_embeddings.T)
        
        # Get top-k results
        top_k = similarities.topk(self.config['top_k'])
        
        return {
            'top_k_indices': top_k.indices.cpu().numpy(),
            'top_k_scores': top_k.values.cpu().numpy(),
            'similarities': similarities.cpu().numpy()
        }
        
    def zero_shot_generation(self, 
                           prompt: str,
                           max_length: int = 512) -> str:
        """Zero-shot generation"""
        if self.model_type == 'bert':
            inputs = self.tokenizer(prompt, return_tensors="pt")
            with torch.no_grad():
                outputs = self.model['model'].generate(
                    **inputs,
                    max_length=max_length,
                    num_beams=self.config['num_beams'],
                    temperature=self.config['temperature'],
                    top_p=self.config['top_p'],
                    top_k=self.config['top_k']
                )
            return self.tokenizer.decode(outputs[0], skip_special_tokens=True)
        else:
            raise ValueError("Generation is only supported for BERT model")
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series,
                candidate_labels: List[str]) -> Dict[str, Any]:
        """Evaluate zero-shot learning model"""
        # Get predictions
        predictions = self.zero_shot_classification(X, candidate_labels)['predictions']
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(y, predictions),
            'precision': precision_score(y, predictions, average='weighted'),
            'recall': recall_score(y, predictions, average='weighted'),
            'f1_score': f1_score(y, predictions, average='weighted')
        }
        
    def visualize_embeddings(self, 
                           X: pd.DataFrame,
                           y: pd.Series,
                           candidate_labels: List[str],
                           output_path: str = None) -> None:
        """Visualize embeddings"""
        # Encode data
        if self.model_type in ['clip', 'vision_transformer']:
            # For image data
            X_embeddings = []
            for image in X:
                X_embeddings.append(self.encode_image(image))
            X_embeddings = torch.stack(X_embeddings)
        else:  # bert
            # For text data
            X_embeddings = []
            for text in X:
                X_embeddings.append(self.encode_text(text))
            X_embeddings = torch.stack(X_embeddings)
        
        # Encode labels
        label_embeddings = []
        for label in candidate_labels:
            label_embeddings.append(self.encode_text(label))
        label_embeddings = torch.stack(label_embeddings)
        
        # Apply PCA for visualization
        from sklearn.decomposition import PCA
        
        all_embeddings = torch.cat([X_embeddings, label_embeddings], dim=0)
        all_embeddings = all_embeddings.cpu().numpy()
        
        pca = PCA(n_components=2)
        embeddings_2d = pca.fit_transform(all_embeddings)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot data points
        plt.scatter(
            embeddings_2d[:len(X), 0],
            embeddings_2d[:len(X), 1],
            c=y,
            marker='o',
            label='Data Points'
        )
        
        # Plot label embeddings
        for i, label in enumerate(candidate_labels):
            plt.scatter(
                embeddings_2d[len(X) + i, 0],
                embeddings_2d[len(X) + i, 1],
                marker='x',
                label=f'Label: {label}'
            )
        
        plt.title('Embedding Space')
        plt.xlabel('Principal Component 1')
        plt.ylabel('Principal Component 2')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
