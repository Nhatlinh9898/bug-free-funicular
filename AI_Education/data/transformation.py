import pandas as pd
import numpy as np
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataTransformer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]

    def normalize_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Normalize numerical features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for col in numerical_cols:
            data[col] = (data[col] - data[col].min()) / (data[col].max() - data[col].min())
        return data

    def standardize_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Standardize numerical features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for col in numerical_cols:
            data[col] = (data[col] - data[col].mean()) / data[col].std()
        return data

    def encode_categorical(self, data: pd.DataFrame, method: str = 'one_hot') -> pd.DataFrame:
        """Encode categorical features"""
        if method == 'one_hot':
            return pd.get_dummies(data)
        elif method == 'label':
            for col in data.select_dtypes(include=['object']).columns:
                data[col] = data[col].astype('category').cat.codes
        return data

    def create_interaction_features(self, data: pd.DataFrame) -> pd.DataFrame:
        """Create interaction features between numerical variables"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for i in range(len(numerical_cols)):
            for j in range(i+1, len(numerical_cols)):
                col1 = numerical_cols[i]
                col2 = numerical_cols[j]
                data[f'{col1}_x_{col2}'] = data[col1] * data[col2]
        return data

    def apply_polynomial_features(self, data: pd.DataFrame, degree: int = 2) -> pd.DataFrame:
        """Apply polynomial features"""
        from sklearn.preprocessing import PolynomialFeatures
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        
        # Create polynomial features for numerical columns
        poly = PolynomialFeatures(degree=degree)
        numerical_data = data[numerical_cols]
        poly_features = poly.fit_transform(numerical_data)
        
        # Create new feature names
        new_features = poly.get_feature_names_out(numerical_cols)
        
        # Create new DataFrame with polynomial features
        poly_df = pd.DataFrame(poly_features, columns=new_features)
        
        # Drop original numerical columns and add polynomial features
        data = data.drop(numerical_cols, axis=1)
        data = pd.concat([data, poly_df], axis=1)
        
        return data

    def apply_feature_selection(self, data: pd.DataFrame, method: str = 'correlation', threshold: float = 0.8) -> pd.DataFrame:
        """Apply feature selection"""
        if method == 'correlation':
            # Remove features with high correlation
            corr_matrix = data.corr().abs()
            upper = corr_matrix.where(np.triu(np.ones(corr_matrix.shape), k=1).astype(bool))
            to_drop = [column for column in upper.columns if any(upper[column] > threshold)]
            return data.drop(to_drop, axis=1)
        elif method == 'variance':
            # Remove features with low variance
            variances = data.var()
            return data.loc[:, variances > threshold]
        return data

    def transform(self, data: pd.DataFrame, config: Dict[str, Any]) -> pd.DataFrame:
        """Apply complete transformation pipeline"""
        # Normalize features if configured
        if config.get('normalization', False):
            data = self.normalize_features(data)
        
        # Standardize features if configured
        if config.get('standardization', False):
            data = self.standardize_features(data)
        
        # Encode categorical features if configured
        if config.get('encoding', 'one_hot'):
            data = self.encode_categorical(data, config['encoding'])
        
        # Create interaction features if configured
        if config.get('interaction_features', False):
            data = self.create_interaction_features(data)
        
        # Apply polynomial features if configured
        if config.get('polynomial_features', False):
            data = self.apply_polynomial_features(data, config.get('polynomial_degree', 2))
        
        # Apply feature selection if configured
        if config.get('feature_selection', False):
            data = self.apply_feature_selection(data, 
                                              config.get('selection_method', 'correlation'),
                                              config.get('selection_threshold', 0.8))
        
        return data
