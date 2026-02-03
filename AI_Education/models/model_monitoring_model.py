import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from statsmodels.tsa.stattools import adfuller
from scipy.stats import chi2_contingency
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelMonitoringDataset(Dataset):
    """Dataset for model monitoring"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelMonitoringModel(BaseModel):
    """Base class for model monitoring"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'drift'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        self.drift_metrics = []
        self.performance_metrics = []
        self.alerts = []
        
    def create_drift_detector(self, 
                            reference_data: pd.DataFrame) -> Any:
        """Create drift detector"""
        if self.model_type == 'ks':
            from scipy.stats import kstest
            return kstest
        elif self.model_type == 'chi2':
            return chi2_contingency
        elif self.model_type == 'adfuller':
            return adfuller
        else:  # mmd
            from sklearn.metrics.pairwise import pairwise_distances
            return pairwise_distances
        
    def detect_drift(self, 
                    current_data: pd.DataFrame,
                    reference_data: pd.DataFrame,
                    detector: Any) -> Dict[str, Any]:
        """Detect data drift"""
        drift_metrics = {}
        
        for feature in current_data.columns:
            if self.model_type == 'ks':
                stat, p_value = detector(
                    current_data[feature].values,
                    reference_data[feature].values
                )
                drift_metrics[feature] = {
                    'statistic': stat,
                    'p_value': p_value,
                    'drift_detected': p_value < self.config['alpha']
                }
            elif self.model_type == 'chi2':
                contingency = pd.crosstab(
                    current_data[feature],
                    reference_data[feature]
                )
                chi2, p, _, _ = detector(contingency)
                drift_metrics[feature] = {
                    'chi2': chi2,
                    'p_value': p,
                    'drift_detected': p < self.config['alpha']
                }
            elif self.model_type == 'adfuller':
                stat, p_value = detector(
                    current_data[feature].values
                )[:2]
                drift_metrics[feature] = {
                    'statistic': stat,
                    'p_value': p_value,
                    'drift_detected': p_value < self.config['alpha']
                }
            else:  # mmd
                distances = detector(
                    current_data[feature].values.reshape(-1, 1),
                    reference_data[feature].values.reshape(-1, 1)
                )
                drift_metrics[feature] = {
                    'distance': distances.mean(),
                    'drift_detected': distances.mean() > self.config['threshold']
                }
        
        return drift_metrics
        
    def monitor_performance(self, 
                          X: pd.DataFrame,
                          y: pd.Series,
                          predictions: np.ndarray) -> Dict[str, Any]:
        """Monitor model performance"""
        # Calculate metrics
        metrics = {
            'accuracy': accuracy_score(y, predictions),
            'precision': precision_score(y, predictions, average='weighted'),
            'recall': recall_score(y, predictions, average='weighted'),
            'f1_score': f1_score(y, predictions, average='weighted'),
            'confusion_matrix': confusion_matrix(y, predictions).tolist()
        }
        
        # Calculate drift in performance
        if len(self.performance_metrics) > 0:
            prev_metrics = self.performance_metrics[-1]
            performance_drift = {}
            
            for metric in metrics:
                if isinstance(metrics[metric], (int, float)):
                    diff = abs(metrics[metric] - prev_metrics[metric])
                    performance_drift[metric] = {
                        'difference': diff,
                        'alert': diff > self.config['performance_threshold']
                    }
            
            metrics['performance_drift'] = performance_drift
        
        return metrics
        
    def monitor_resources(self, 
                        model: nn.Module,
                        X: pd.DataFrame) -> Dict[str, Any]:
        """Monitor resource usage"""
        import psutil
        import os
        
        # Get process ID
        process = psutil.Process(os.getpid())
        
        # Get memory usage
        memory_usage = process.memory_info().rss / 1024 / 1024  # Convert to MB
        
        # Get CPU usage
        cpu_usage = process.cpu_percent(interval=0.1)
        
        # Get GPU usage if available
        gpu_usage = 0
        if torch.cuda.is_available():
            gpu_usage = torch.cuda.memory_allocated() / 1024 / 1024  # Convert to MB
        
        return {
            'memory_usage': memory_usage,
            'cpu_usage': cpu_usage,
            'gpu_usage': gpu_usage,
            'alert': {
                'memory': memory_usage > self.config['memory_threshold'],
                'cpu': cpu_usage > self.config['cpu_threshold'],
                'gpu': gpu_usage > self.config['gpu_threshold']
            }
        }
        
    def detect_anomalies(self, 
                        predictions: np.ndarray,
                        confidence_scores: np.ndarray) -> Dict[str, Any]:
        """Detect prediction anomalies"""
        # Calculate prediction distribution
        pred_mean = predictions.mean()
        pred_std = predictions.std()
        
        # Calculate confidence distribution
        conf_mean = confidence_scores.mean()
        conf_std = confidence_scores.std()
        
        # Detect anomalies
        anomalies = []
        for i, (pred, conf) in enumerate(zip(predictions, confidence_scores)):
            if (abs(pred - pred_mean) > self.config['pred_threshold'] * pred_std) or \
               (abs(conf - conf_mean) < self.config['conf_threshold'] * conf_std):
                anomalies.append({
                    'index': i,
                    'prediction': pred,
                    'confidence': conf,
                    'type': 'prediction' if abs(pred - pred_mean) > self.config['pred_threshold'] * pred_std else 'confidence'
                })
        
        return {
            'anomalies': anomalies,
            'alert': len(anomalies) > self.config['anomaly_threshold']
        }
        
    def visualize_metrics(self, 
                        metrics: Dict[str, Any],
                        output_path: str = None) -> None:
        """Visualize monitoring metrics"""
        # Create plot
        plt.figure(figsize=(15, 10))
        
        # Plot performance metrics
        plt.subplot(2, 2, 1)
        metrics_df = pd.DataFrame(self.performance_metrics)
        metrics_df.plot(ax=plt.gca())
        plt.title('Performance Metrics Over Time')
        
        # Plot drift metrics
        plt.subplot(2, 2, 2)
        drift_df = pd.DataFrame(self.drift_metrics)
        drift_df.plot(ax=plt.gca())
        plt.title('Data Drift Over Time')
        
        # Plot resource usage
        plt.subplot(2, 2, 3)
        resources_df = pd.DataFrame(self.resource_metrics)
        resources_df.plot(ax=plt.gca())
        plt.title('Resource Usage Over Time')
        
        # Plot anomalies
        plt.subplot(2, 2, 4)
        anomalies_df = pd.DataFrame(self.anomalies)
        anomalies_df.plot(ax=plt.gca())
        plt.title('Anomalies Over Time')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def generate_alerts(self, 
                       drift_metrics: Dict[str, Any],
                       performance_metrics: Dict[str, Any],
                       resource_metrics: Dict[str, Any],
                       anomaly_metrics: Dict[str, Any]) -> List[Dict[str, Any]]:
        """Generate alerts based on monitoring metrics"""
        alerts = []
        
        # Check drift alerts
        for feature, metrics in drift_metrics.items():
            if metrics['drift_detected']:
                alerts.append({
                    'type': 'drift',
                    'feature': feature,
                    'severity': 'high' if metrics['p_value'] < 0.01 else 'medium',
                    'timestamp': datetime.now().isoformat()
                })
        
        # Check performance alerts
        if 'performance_drift' in performance_metrics:
            for metric, drift in performance_metrics['performance_drift'].items():
                if drift['alert']:
                    alerts.append({
                        'type': 'performance',
                        'metric': metric,
                        'severity': 'high',
                        'timestamp': datetime.now().isoformat()
                    })
        
        # Check resource alerts
        for resource, alert in resource_metrics['alert'].items():
            if alert:
                alerts.append({
                    'type': 'resource',
                    'resource': resource,
                    'severity': 'high',
                    'timestamp': datetime.now().isoformat()
                })
        
        # Check anomaly alerts
        if anomaly_metrics['alert']:
            alerts.append({
                'type': 'anomaly',
                'count': len(anomaly_metrics['anomalies']),
                'severity': 'high',
                'timestamp': datetime.now().isoformat()
            })
        
        return alerts
