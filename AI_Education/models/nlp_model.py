import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.svm import SVC
from sklearn.metrics import classification_report, confusion_matrix
from transformers import AutoTokenizer, AutoModelForSequenceClassification
from transformers import pipeline
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class NLPModel(BaseModel):
    """Base class for NLP models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'svm'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.vectorizer = None
        self.tokenizer = None
        self.pipeline = None
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train NLP model"""
        # Initialize model
        if self.model_type == 'svm':
            self.model = SVC(
                kernel=self.config['svm_kernel'],
                C=self.config['svm_c'],
                probability=True
            )
            self.vectorizer = TfidfVectorizer(
                max_features=self.config['max_features'],
                ngram_range=self.config['ngram_range']
            )
            
            # Vectorize text
            X_train_vec = self.vectorizer.fit_transform(X_train[self.config['text_column']])
            
            # Train model
            self.model.fit(X_train_vec, y_train)
            
        else:  # transformer
            # Initialize transformer
            self.tokenizer = AutoTokenizer.from_pretrained(
                self.config['transformer_model']
            )
            self.model = AutoModelForSequenceClassification.from_pretrained(
                self.config['transformer_model'],
                num_labels=len(self.config['labels'])
            )
            
            # Create pipeline
            self.pipeline = pipeline(
                'text-classification',
                model=self.model,
                tokenizer=self.tokenizer,
                return_all_scores=True
            )
            
            # Fine-tune transformer
            self._fine_tune_transformer(X_train, y_train)
        
        # Calculate metrics
        train_metrics = self.evaluate(X_train, y_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None and y_val is not None:
            val_metrics = self.evaluate(X_val, y_val)
        
        # Store metrics
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'timestamp': datetime.now().isoformat()
        }
        
    def _fine_tune_transformer(self, 
                             X_train: pd.DataFrame, 
                             y_train: pd.Series) -> None:
        """Fine-tune transformer model"""
        # Convert data to format expected by transformers
        train_data = [
            {
                'text': text,
                'label': label
            }
            for text, label in zip(X_train[self.config['text_column']], y_train)
        ]
        
        # Train transformer
        self.model.train()
        for epoch in range(self.config['transformer_epochs']):
            for item in train_data:
                inputs = self.tokenizer(
                    item['text'],
                    return_tensors='pt',
                    padding=True,
                    truncation=True
                )
                
                outputs = self.model(**inputs)
                loss = outputs.loss
                loss.backward()
                
                # Update weights
                self.model.optimizer.step()
                self.model.optimizer.zero_grad()
        
        self.model.eval()
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        if self.model_type == 'svm':
            X_vec = self.vectorizer.transform(X[self.config['text_column']])
            return self.model.predict(X_vec)
        else:  # transformer
            predictions = []
            for text in X[self.config['text_column']]:
                result = self.pipeline(text)[0]
                predictions.append(result['label'])
            return np.array(predictions)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        if self.model_type == 'svm':
            X_vec = self.vectorizer.transform(X[self.config['text_column']])
            return self.model.predict_proba(X_vec)
        else:  # transformer
            probabilities = []
            for text in X[self.config['text_column']]:
                result = self.pipeline(text)[0]
                probabilities.append(result['score'])
            return np.array(probabilities)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate NLP model"""
        # Get predictions
        y_pred = self.predict(X)
        
        # Calculate metrics
        metrics = {
            'classification_report': classification_report(
                y,
                y_pred,
                output_dict=True
            ),
            'confusion_matrix': confusion_matrix(y, y_pred).tolist(),
            'accuracy': accuracy_score(y, y_pred),
            'f1_score': f1_score(y, y_pred, average='weighted'),
            'top_k_accuracy': self.calculate_top_k_accuracy(X, y)
        }
        
        return metrics
        
    def calculate_top_k_accuracy(self, 
                               X: pd.DataFrame, 
                               y: pd.Series, 
                               k: int = 3) -> float:
        """Calculate top-k accuracy"""
        if self.model_type == 'svm':
            X_vec = self.vectorizer.transform(X[self.config['text_column']])
            probas = self.model.predict_proba(X_vec)
        else:  # transformer
            probas = []
            for text in X[self.config['text_column']]:
                result = self.pipeline(text)[0]
                probas.append(result['score'])
        
        top_k_correct = 0
        for i, true_label in enumerate(y):
            top_k = np.argsort(probas[i])[-k:]
            if true_label in top_k:
                top_k_correct += 1
        
        return top_k_correct / len(y)
        
    def extract_features(self, X: pd.DataFrame) -> np.ndarray:
        """Extract features from text"""
        if self.model_type == 'svm':
            return self.vectorizer.transform(X[self.config['text_column']]).toarray()
        else:  # transformer
            features = []
            for text in X[self.config['text_column']]:
                inputs = self.tokenizer(
                    text,
                    return_tensors='pt',
                    padding=True,
                    truncation=True
                )
                
                with torch.no_grad():
                    outputs = self.model(**inputs)
                    features.append(outputs.hidden_states[-1].mean(dim=1).numpy())
            
            return np.vstack(features)
        
    def get_keywords(self, X: pd.DataFrame, n: int = 10) -> List[str]:
        """Get important keywords from text"""
        if self.model_type == 'svm':
            feature_names = self.vectorizer.get_feature_names_out()
            feature_importance = self.model.coef_[0]
            
            # Get top keywords
            top_indices = np.argsort(np.abs(feature_importance))[-n:]
            return [feature_names[i] for i in top_indices]
        else:  # transformer
            # Use feature extraction to get important tokens
            features = self.extract_features(X)
            token_importance = np.abs(features).mean(axis=0)
            
            # Get top tokens
            top_indices = np.argsort(token_importance)[-n:]
            return [self.tokenizer.convert_ids_to_tokens(i) for i in top_indices]
