import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import seaborn as sns
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataVisualizer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        plt.style.use('seaborn')

    def plot_numerical_distributions(self, data: pd.DataFrame, output_path: str = None) -> None:
        """Plot distributions of numerical features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        
        fig, axes = plt.subplots(len(numerical_cols), 1, figsize=(10, 5 * len(numerical_cols)))
        
        for i, col in enumerate(numerical_cols):
            sns.histplot(data[col], kde=True, ax=axes[i])
            axes[i].set_title(f'Distribution of {col}')
            axes[i].set_xlabel(col)
            axes[i].set_ylabel('Frequency')
        
        plt.tight_layout()
        if output_path:
            plt.savefig(output_path)
        plt.show()

    def plot_categorical_distributions(self, data: pd.DataFrame, output_path: str = None) -> None:
        """Plot distributions of categorical features"""
        categorical_cols = [col for col in data.columns if data[col].dtype == 'object']
        
        fig, axes = plt.subplots(len(categorical_cols), 1, figsize=(10, 5 * len(categorical_cols)))
        
        for i, col in enumerate(categorical_cols):
            value_counts = data[col].value_counts()
            sns.barplot(x=value_counts.index, y=value_counts.values, ax=axes[i])
            axes[i].set_title(f'Distribution of {col}')
            axes[i].set_xlabel(col)
            axes[i].set_ylabel('Count')
            axes[i].tick_params(axis='x', rotation=45)
        
        plt.tight_layout()
        if output_path:
            plt.savefig(output_path)
        plt.show()

    def plot_correlation_matrix(self, data: pd.DataFrame, output_path: str = None) -> None:
        """Plot correlation matrix of numerical features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        corr_matrix = data[numerical_cols].corr()
        
        plt.figure(figsize=(12, 8))
        sns.heatmap(corr_matrix, annot=True, cmap='coolwarm', center=0)
        plt.title('Correlation Matrix')
        
        if output_path:
            plt.savefig(output_path)
        plt.show()

    def plot_time_series(self, data: pd.DataFrame, time_col: str, value_col: str, output_path: str = None) -> None:
        """Plot time series data"""
        plt.figure(figsize=(12, 6))
        data.plot(x=time_col, y=value_col)
        plt.title(f'Time Series of {value_col}')
        plt.xlabel(time_col)
        plt.ylabel(value_col)
        
        if output_path:
            plt.savefig(output_path)
        plt.show()

    def create_dashboard(self, data: pd.DataFrame, output_dir: str) -> None:
        """Create a complete data visualization dashboard"""
        # Create numerical distributions
        self.plot_numerical_distributions(data, os.path.join(output_dir, 'numerical_distributions.png'))
        
        # Create categorical distributions
        self.plot_categorical_distributions(data, os.path.join(output_dir, 'categorical_distributions.png'))
        
        # Create correlation matrix
        self.plot_correlation_matrix(data, os.path.join(output_dir, 'correlation_matrix.png'))
        
        # Create time series plots if time columns exist
        time_cols = [col for col in data.columns if 'time' in col.lower()]
        for time_col in time_cols:
            for col in data.columns:
                if data[col].dtype != 'object':
                    self.plot_time_series(data, time_col, col, 
                                        os.path.join(output_dir, f'timeseries_{time_col}_{col}.png'))

    def generate_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate a visualization report"""
        report = {
            'numerical_stats': {
                'mean': data.select_dtypes(include=[np.number]).mean().to_dict(),
                'std': data.select_dtypes(include=[np.number]).std().to_dict(),
                'min': data.select_dtypes(include=[np.number]).min().to_dict(),
                'max': data.select_dtypes(include=[np.number]).max().to_dict()
            },
            'categorical_stats': {
                'unique_values': {
                    col: len(data[col].unique()) 
                    for col in data.select_dtypes(include=['object']).columns
                },
                'top_values': {
                    col: data[col].value_counts().head(5).to_dict()
                    for col in data.select_dtypes(include=['object']).columns
                }
            },
            'correlations': data.corr().to_dict()
        }
        return report
