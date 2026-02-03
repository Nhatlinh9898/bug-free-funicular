import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime, timedelta
from scipy.stats import ttest_ind
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_deployment import ModelDeployment

class ModelMonitor:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.deployment = ModelDeployment(dataset_type, version)
        self.metrics = {}
        self.alerts = []

    def monitor_model_performance(self, model_type: str, 
                                data: pd.DataFrame, 
                                target: str) -> Dict[str, Any]:
        """Monitor model performance"""
        # Load current model
        with open(self.deployment.models[model_type]['path'], 'rb') as f:
            model = pickle.load(f)
        
        # Calculate metrics
        metrics = self.ai_ml.evaluate_model(
            model,
            data,
            target
        )
        
        # Compare with previous metrics
        previous_metrics = self.metrics.get(model_type, {})
        
        # Check for performance degradation
        alerts = self._check_performance_degradation(
            metrics,
            previous_metrics
        )
        
        # Store metrics
        self.metrics[model_type] = metrics
        
        return {
            'model_type': model_type,
            'metrics': metrics,
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }

    def _check_performance_degradation(self, 
                                     current_metrics: Dict[str, Any], 
                                     previous_metrics: Dict[str, Any]) -> List[str]:
        """Check for performance degradation"""
        alerts = []
        
        # Compare metrics
        for metric, current_value in current_metrics.items():
            if metric in previous_metrics:
                previous_value = previous_metrics[metric]
                
                # Calculate percentage change
                change = ((current_value - previous_value) / previous_value) * 100
                
                # Check for significant degradation
                if abs(change) > self.config['performance_threshold']:
                    alerts.append(f"Performance degradation in {metric}: {change:.2f}%")
        
        return alerts

    def monitor_model_drift(self, model_type: str, 
                          current_data: pd.DataFrame, 
                          reference_data: pd.DataFrame) -> Dict[str, Any]:
        """Monitor model drift"""
        drift_metrics = {}
        
        # Calculate drift for each feature
        for col in current_data.columns:
            if col in reference_data.columns:
                if current_data[col].dtype != 'object':
                    # Calculate statistical tests for numerical features
                    t_stat, p_value = ttest_ind(
                        current_data[col].dropna(),
                        reference_data[col].dropna()
                    )
                    drift_metrics[col] = {
                        'p_value': p_value,
                        'drift_detected': p_value < 0.05,
                        'mean_shift': current_data[col].mean() - reference_data[col].mean()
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
                        'drift_detected': kl_div > self.config['drift_threshold'],
                        'distribution_shift': current_dist.to_dict()
                    }
        
        return {
            'model_type': model_type,
            'drift_metrics': drift_metrics,
            'timestamp': datetime.now().isoformat()
        }

    def monitor_model_latency(self, model_type: str) -> Dict[str, Any]:
        """Monitor model latency"""
        # Load current model
        with open(self.deployment.models[model_type]['path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type)
        
        # Measure latency
        start_time = datetime.now()
        _ = model.predict(test_data)
        end_time = datetime.now()
        
        latency = (end_time - start_time).total_seconds()
        
        # Check against threshold
        if latency > self.config['latency_threshold']:
            self.alerts.append(f"High latency detected: {latency:.2f}s")
        
        return {
            'model_type': model_type,
            'latency': latency,
            'alerts': self.alerts,
            'timestamp': datetime.now().isoformat()
        }

    def _generate_test_data(self, model_type: str) -> pd.DataFrame:
        """Generate test data for latency measurement"""
        # Get feature names from model
        with open(self.deployment.models[model_type]['path'], 'rb') as f:
            model = pickle.load(f)
        
        feature_names = self.config['feature_names']
        
        # Generate random data
        test_data = pd.DataFrame(
            np.random.rand(1, len(feature_names)),
            columns=feature_names
        )
        
        return test_data

    def monitor_model_throughput(self, model_type: str, 
                               batch_size: int = 1000) -> Dict[str, Any]:
        """Monitor model throughput"""
        # Load current model
        with open(self.deployment.models[model_type]['path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type)
        test_data = pd.concat([test_data] * batch_size)
        
        # Measure throughput
        start_time = datetime.now()
        _ = model.predict(test_data)
        end_time = datetime.now()
        
        duration = (end_time - start_time).total_seconds()
        throughput = batch_size / duration
        
        # Check against threshold
        if throughput < self.config['throughput_threshold']:
            self.alerts.append(f"Low throughput detected: {throughput:.2f} predictions/s")
        
        return {
            'model_type': model_type,
            'throughput': throughput,
            'alerts': self.alerts,
            'timestamp': datetime.now().isoformat()
        }

    def create_monitoring_dashboard(self, model_type: str) -> Dict[str, Any]:
        """Create monitoring dashboard"""
        # Get performance metrics
        performance = self.monitor_model_performance(
            model_type,
            self.config['monitoring_data'],
            self.config['target_column']
        )
        
        # Get drift metrics
        drift = self.monitor_model_drift(
            model_type,
            self.config['current_data'],
            self.config['reference_data']
        )
        
        # Get latency metrics
        latency = self.monitor_model_latency(model_type)
        
        # Get throughput metrics
        throughput = self.monitor_model_throughput(model_type)
        
        return {
            'model_type': model_type,
            'performance': performance,
            'drift': drift,
            'latency': latency,
            'throughput': throughput,
            'timestamp': datetime.now().isoformat()
        }

    def create_alert_dashboard(self) -> Dict[str, Any]:
        """Create alert dashboard"""
        alerts = []
        
        # Get alerts for all models
        for model_type in self.deployment.models.keys():
            alerts.extend(self.monitor_model_performance(model_type)['alerts'])
            alerts.extend(self.monitor_model_drift(model_type)['alerts'])
            alerts.extend(self.monitor_model_latency(model_type)['alerts'])
            alerts.extend(self.monitor_model_throughput(model_type)['alerts'])
        
        return {
            'total_alerts': len(alerts),
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }

    def create_model_health_report(self, model_type: str) -> Dict[str, Any]:
        """Create comprehensive model health report"""
        # Get all metrics
        dashboard = self.create_monitoring_dashboard(model_type)
        
        # Calculate health score
        health_score = self._calculate_health_score(dashboard)
        
        return {
            'model_type': model_type,
            'health_score': health_score,
            'dashboard': dashboard,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_health_score(self, dashboard: Dict[str, Any]) -> float:
        """Calculate model health score"""
        # Calculate weighted score
        score = 0
        
        # Performance score
        perf_score = self._calculate_performance_score(dashboard['performance'])
        score += perf_score * 0.4
        
        # Drift score
        drift_score = self._calculate_drift_score(dashboard['drift'])
        score += drift_score * 0.3
        
        # Latency score
        latency_score = self._calculate_latency_score(dashboard['latency'])
        score += latency_score * 0.2
        
        # Throughput score
        throughput_score = self._calculate_throughput_score(dashboard['throughput'])
        score += throughput_score * 0.1
        
        return score

    def _calculate_performance_score(self, performance: Dict[str, Any]) -> float:
        """Calculate performance score"""
        # Calculate score based on metrics
        return 1.0 - len(performance['alerts']) * 0.1

    def _calculate_drift_score(self, drift: Dict[str, Any]) -> float:
        """Calculate drift score"""
        drift_detected = any(
            metric['drift_detected'] 
            for metric in drift['drift_metrics'].values()
        )
        return 1.0 if not drift_detected else 0.5

    def _calculate_latency_score(self, latency: Dict[str, Any]) -> float:
        """Calculate latency score"""
        return 1.0 if latency['latency'] < self.config['latency_threshold'] else 0.5

    def _calculate_throughput_score(self, throughput: Dict[str, Any]) -> float:
        """Calculate throughput score"""
        return 1.0 if throughput['throughput'] > self.config['throughput_threshold'] else 0.5
