import pandas as pd
import numpy as np
from typing import Dict, Any, List
from scipy import stats
from sklearn.decomposition import PCA
from sklearn.cluster import KMeans
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataAnalyzer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]

    def perform_exploratory_analysis(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Perform exploratory data analysis"""
        analysis = {
            'summary_statistics': data.describe().to_dict(),
            'missing_values': data.isnull().sum().to_dict(),
            'unique_values': {col: data[col].nunique() for col in data.columns},
            'correlations': data.corr().to_dict(),
            'value_counts': {col: data[col].value_counts().to_dict() 
                           for col in data.select_dtypes(include=['object']).columns}
        }
        return analysis

    def perform_dimensionality_reduction(self, data: pd.DataFrame, n_components: int = 2) -> pd.DataFrame:
        """Perform dimensionality reduction using PCA"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        pca = PCA(n_components=n_components)
        reduced_data = pca.fit_transform(data[numerical_cols])
        return pd.DataFrame(reduced_data, columns=[f'PC{i+1}' for i in range(n_components)])

    def perform_clustering(self, data: pd.DataFrame, n_clusters: int = 3) -> pd.DataFrame:
        """Perform clustering analysis"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        kmeans = KMeans(n_clusters=n_clusters)
        clusters = kmeans.fit_predict(data[numerical_cols])
        return pd.DataFrame({'cluster': clusters})

    def detect_outliers(self, data: pd.DataFrame, method: str = 'z_score', threshold: float = 3) -> pd.DataFrame:
        """Detect outliers in the data"""
        if method == 'z_score':
            z_scores = stats.zscore(data)
            outliers = (z_scores > threshold) | (z_scores < -threshold)
            return pd.DataFrame(outliers, columns=data.columns)
        elif method == 'iqr':
            q1 = data.quantile(0.25)
            q3 = data.quantile(0.75)
            iqr = q3 - q1
            lower_bound = q1 - 1.5 * iqr
            upper_bound = q3 + 1.5 * iqr
            outliers = (data < lower_bound) | (data > upper_bound)
            return pd.DataFrame(outliers, columns=data.columns)
        return pd.DataFrame()

    def analyze_relationships(self, data: pd.DataFrame, target: str) -> Dict[str, Any]:
        """Analyze relationships between features and target variable"""
        analysis = {}
        
        # Calculate correlation with target
        if target in data.columns:
            analysis['correlations'] = data.corr()[target].to_dict()
            
        # Calculate statistical significance
        numerical_cols = [col for col in data.columns 
                        if data[col].dtype != 'object' and col != target]
        for col in numerical_cols:
            if data[target].dtype == 'object':
                # For categorical target, use ANOVA
                f_stat, p_value = stats.f_oneway(*[data[data[target] == cat][col] 
                                                 for cat in data[target].unique()])
            else:
                # For numerical target, use Pearson correlation
                corr, p_value = stats.pearsonr(data[col], data[target])
            analysis[col] = {'p_value': p_value, 'statistic': f_stat if data[target].dtype == 'object' else corr}
        
        return analysis

    def create_analysis_report(self, data: pd.DataFrame, target: str = None) -> Dict[str, Any]:
        """Create a comprehensive analysis report"""
        report = {
            'exploratory_analysis': self.perform_exploratory_analysis(data),
            'dimensionality_reduction': self.perform_dimensionality_reduction(data).to_dict(),
            'clustering': self.perform_clustering(data).to_dict(),
            'outlier_detection': self.detect_outliers(data).to_dict(),
            'relationships': self.analyze_relationships(data, target) if target else None,
            'timestamp': pd.Timestamp.now().isoformat(),
            'dataset_type': self.dataset_type,
            'version': self.version
        }
        return report

    def save_analysis_report(self, report: Dict[str, Any], output_path: str) -> None:
        """Save analysis report to file"""
        import json
        with open(output_path, 'w') as f:
            json.dump(report, f, indent=4, default=str)

    def get_insights(self, report: Dict[str, Any]) -> Dict[str, List[str]]:
        """Extract key insights from analysis report"""
        insights = {
            'data_quality': [],
            'patterns': [],
            'relationships': [],
            'warnings': []
        }
        
        # Data quality insights
        for col, count in report['exploratory_analysis']['missing_values'].items():
            if count > 0:
                insights['warnings'].append(f"Column {col} has {count} missing values")
        
        # Pattern insights
        for col, value in report['exploratory_analysis']['unique_values'].items():
            if value < 5:
                insights['patterns'].append(f"Column {col} has only {value} unique values")
        
        # Relationship insights
        if report['relationships']:
            for col, metrics in report['relationships'].items():
                if metrics['p_value'] < 0.05:
                    insights['relationships'].append(f"Column {col} has significant relationship with target")
        
        return insights
