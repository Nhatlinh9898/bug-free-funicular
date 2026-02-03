import pandas as pd
import numpy as np
from typing import Dict, Any
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataPreprocessor:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.preprocessing_config = PROCESSING_CONFIG['preprocessing']

    def clean_text(self, text: str) -> str:
        """Clean text data"""
        if self.preprocessing_config['text_cleaning']:
            # Basic cleaning
            text = text.lower()
            text = ' '.join(text.split())
            # Remove stopwords if configured
            if self.preprocessing_config['remove_stopwords']:
                text = self._remove_stopwords(text)
            # Apply stemming if configured
            if self.preprocessing_config['stemming']:
                text = self._stem_text(text)
            # Apply lemmatization if configured
            if self.preprocessing_config['lemmatization']:
                text = self._lemmatize_text(text)
        return text

    def normalize_numerical(self, data: pd.DataFrame) -> pd.DataFrame:
        """Normalize numerical features"""
        if self.preprocessing_config['numerical']['normalization']:
            numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
            data[numerical_cols] = (data[numerical_cols] - data[numerical_cols].mean()) / data[numerical_cols].std()
        return data

    def encode_categorical(self, data: pd.DataFrame) -> pd.DataFrame:
        """Encode categorical features"""
        encoding_method = self.preprocessing_config['categorical']['encoding']
        if encoding_method == 'one_hot':
            return pd.get_dummies(data)
        elif encoding_method == 'label':
            for col in data.select_dtypes(include=['object']).columns:
                data[col] = data[col].astype('category').cat.codes
        return data

    def handle_missing_values(self, data: pd.DataFrame) -> pd.DataFrame:
        """Handle missing values"""
        for col in data.columns:
            if data[col].dtype == 'object':
                data[col] = data[col].fillna('')
            else:
                if self.preprocessing_config['impute_method'] == 'mean':
                    data[col] = data[col].fillna(data[col].mean())
                elif self.preprocessing_config['impute_method'] == 'median':
                    data[col] = data[col].fillna(data[col].median())
        return data

    def validate_data(self, data: pd.DataFrame) -> bool:
        """Validate data according to rules"""
        validation_rules = PROCESSING_CONFIG['validation']['rules']
        for col, rule in validation_rules.items():
            if col in data.columns:
                if 'min' in rule:
                    if data[col].min() < rule['min']:
                        return False
                if 'max' in rule:
                    if data[col].max() > rule['max']:
                        return False
        return True

    def preprocess(self, data: pd.DataFrame) -> pd.DataFrame:
        """Complete preprocessing pipeline"""
        # Handle missing values
        data = self.handle_missing_values(data)
        
        # Clean text data
        for col in self.config['features']:
            if data[col].dtype == 'object':
                data[col] = data[col].apply(self.clean_text)
        
        # Normalize numerical features
        data = self.normalize_numerical(data)
        
        # Encode categorical features
        data = self.encode_categorical(data)
        
        # Validate data
        if not self.validate_data(data):
            raise ValueError("Data validation failed")
            
        return data

    def _remove_stopwords(self, text: str) -> str:
        """Remove stopwords from text"""
        # Implementation of stopwords removal
        return text

    def _stem_text(self, text: str) -> str:
        """Apply stemming to text"""
        # Implementation of text stemming
        return text

    def _lemmatize_text(self, text: str) -> str:
        """Apply lemmatization to text"""
        # Implementation of text lemmatization
        return text
