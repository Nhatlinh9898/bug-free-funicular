import pandas as pd
import numpy as np
from typing import Dict, Any
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class FeatureEngineer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.features_config = PROCESSING_CONFIG['features']

    def extract_time_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Extract time-based features"""
        time_features = self.features_config[self.dataset_type]['time_features']
        for feature in time_features:
            if feature in data.columns:
                # Extract hour, day, week features
                data[f'{feature}_hour'] = pd.to_datetime(data[feature]).dt.hour
                data[f'{feature}_day'] = pd.to_datetime(data[feature]).dt.dayofweek
                data[f'{feature}_week'] = pd.to_datetime(data[feature]).dt.week
        return data

    def create_interaction_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Create interaction features between numerical variables"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for i in range(len(numerical_cols)):
            for j in range(i+1, len(numerical_cols)):
                col1 = numerical_cols[i]
                col2 = numerical_cols[j]
                data[f'{col1}_x_{col2}'] = data[col1] * data[col2]
                data[f'{col1}_div_{col2}'] = data[col1] / (data[col2] + 1e-6)
        return data

    def create_polynomial_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Create polynomial features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for col in numerical_cols:
            data[f'{col}_square'] = data[col] ** 2
            data[f'{col}_cube'] = data[col] ** 3
        return data

    def create_text_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Create features from text data"""
        text_features = self.features_config[self.dataset_type]['text_features']
        for feature in text_features:
            if feature in data.columns:
                # Add text length feature
                data[f'{feature}_length'] = data[feature].apply(lambda x: len(str(x)))
                # Add word count feature
                data[f'{feature}_word_count'] = data[feature].apply(lambda x: len(str(x).split()))
        return data

    def create_behavioral_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Create behavioral features"""
        behavioral_features = self.features_config[self.dataset_type]['behavioral_features']
        for feature in behavioral_features:
            if feature in data.columns:
                # Create rolling averages
                data[f'{feature}_rolling_mean'] = data[feature].rolling(window=5).mean()
                # Create rolling standard deviation
                data[f'{feature}_rolling_std'] = data[feature].rolling(window=5).std()
        return data

    def engineer_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Complete feature engineering pipeline"""
        # Create time-based features
        data = self.extract_time_features(data)
        
        # Create interaction features
        data = self.create_interaction_features(data)
        
        # Create polynomial features
        data = self.create_polynomial_features(data)
        
        # Create text features
        data = self.create_text_features(data)
        
        # Create behavioral features
        data = self.create_behavioral_features(data)
        
        return data
