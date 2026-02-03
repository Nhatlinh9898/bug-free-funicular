import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime, timedelta
from scipy.stats import ttest_ind
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataMonitor:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.metrics = {}

    def calculate_numerical_metrics(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Calculate metrics for numerical features"""
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        metrics = {}
        
        for col in numerical_cols:
            metrics[col] = {
                'mean': data[col].mean(),
                'std': data[col].std(),
                'min': data[col].min(),
                'max': data[col].max(),
                'skew': data[col].skew(),
                'kurtosis': data[col].kurtosis(),
                'missing_percentage': data[col].isnull().mean() * 100
            }
        
        return metrics

    def calculate_categorical_metrics(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Calculate metrics for categorical features"""
        categorical_cols = [col for col in data.columns if data[col].dtype == 'object']
        metrics = {}
        
        for col in categorical_cols:
            value_counts = data[col].value_counts()
            metrics[col] = {
                'unique_values': len(value_counts),
                'top_value': value_counts.idxmax(),
                'top_value_percentage': value_counts.max() / len(data) * 100,
                'missing_percentage': data[col].isnull().mean() * 100
            }
        
        return metrics

    def detect_drift(self, current_data: pd.DataFrame, reference_data: pd.DataFrame) -> Dict[str, Any]:
        """Detect data drift between datasets"""
        drift_metrics = {}
        
        for col in current_data.columns:
            if col in reference_data.columns:
                if current_data[col].dtype != 'object':
                    # Calculate statistical tests for numerical features
                    t_stat, p_value = ttest_ind(current_data[col].dropna(), reference_data[col].dropna())
                    drift_metrics[col] = {
                        'p_value': p_value,
                        'drift_detected': p_value < 0.05,
                        'mean_shift': current_data[col].mean() - reference_data[col].mean(),
                        'std_shift': current_data[col].std() - reference_data[col].std()
                    }
                else:
                    # Calculate distribution differences for categorical features
                    current_dist = current_data[col].value_counts(normalize=True)
                    ref_dist = reference_data[col].value_counts(normalize=True)
                    
                    # Calculate KL divergence
                    kl_div = 0
                    for value in set(current_dist.index).union(ref_dist.index):
                        p = current_dist.get(value, 0)
                        q = ref_dist.get(value, 0)
                        if p > 0 and q > 0:
                            kl_div += p * np.log(p / q)
                    
                    drift_metrics[col] = {
                        'kl_divergence': kl_div,
                        'drift_detected': kl_div > 0.1,
                        'distribution_shift': current_dist.to_dict()
                    }
        
        return drift_metrics

    def monitor_data_quality(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Monitor data quality metrics"""
        quality_metrics = {
            'numerical_metrics': self.calculate_numerical_metrics(data),
            'categorical_metrics': self.calculate_categorical_metrics(data),
            'missing_values': data.isnull().sum().to_dict(),
            'duplicate_rows': data.duplicated().sum(),
            'total_rows': len(data),
            'timestamp': datetime.now().isoformat()
        }
        
        return quality_metrics

    def create_monitoring_report(self, data: pd.DataFrame, reference_data: pd.DataFrame = None) -> Dict[str, Any]:
        """Create a comprehensive monitoring report"""
        report = {
            'data_metrics': self.monitor_data_quality(data),
            'drift_metrics': self.detect_drift(data, reference_data) if reference_data is not None else None,
            'timestamp': datetime.now().isoformat(),
            'dataset_type': self.dataset_type,
            'version': self.version
        }
        
        return report

    def save_report(self, report: Dict[str, Any], output_path: str) -> None:
        """Save monitoring report to file"""
        import json
        with open(output_path, 'w') as f:
            json.dump(report, f, indent=4, default=str)

    def alert_on_anomalies(self, report: Dict[str, Any], threshold: float = 0.1) -> List[str]:
        """Generate alerts for significant anomalies"""
        alerts = []
        
        # Check numerical metrics
        for col, metrics in report['data_metrics']['numerical_metrics'].items():
            if metrics['missing_percentage'] > threshold:
                alerts.append(f"High missing values in {col}: {metrics['missing_percentage']}%")
            if abs(metrics['skew']) > threshold:
                alerts.append(f"High skew in {col}: {metrics['skew']}")
            if abs(metrics['kurtosis']) > threshold:
                alerts.append(f"High kurtosis in {col}: {metrics['kurtosis']}")
        
        # Check categorical metrics
        for col, metrics in report['data_metrics']['categorical_metrics'].items():
            if metrics['missing_percentage'] > threshold:
                alerts.append(f"High missing values in {col}: {metrics['missing_percentage']}%")
            if metrics['unique_values'] > threshold:
                alerts.append(f"Too many unique values in {col}: {metrics['unique_values']}")
        
        # Check drift metrics
        if report['drift_metrics']:
            for col, metrics in report['drift_metrics'].items():
                if metrics['drift_detected']:
                    alerts.append(f"Data drift detected in {col}")
        
        return alerts
