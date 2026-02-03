import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime, timedelta
from scipy.stats import ttest_ind
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_documentation import ModelDocumentation
from enhanced_model_deployment import EnhancedModelDeployment

class EnhancedModelMonitor:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.documentation = ModelDocumentation(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.metrics = {}
        self.alerts = []
        self.drift_metrics = {}

    def monitor_model_performance(self, model_type: str, 
                                data: pd.DataFrame, 
                                target: str) -> Dict[str, Any]:
        """Enhanced model performance monitoring"""
        # Load current model
        with open(self.deployment.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Calculate metrics
        metrics = self.validator.validate_model(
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
        """Enhanced performance degradation detection"""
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
                    
                    # Check for critical degradation
                    if abs(change) > self.config['critical_threshold']:
                        alerts.append(f"CRITICAL: Severe degradation in {metric}")
        
        return alerts

    def monitor_model_drift(self, model_type: str, 
                          current_data: pd.DataFrame, 
                          reference_data: pd.DataFrame) -> Dict[str, Any]:
        """Enhanced model drift monitoring"""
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
                        'drift_detected': kl_div > self.config['drift_threshold'],
                        'distribution_shift': current_dist.to_dict()
                    }
        
        # Store drift metrics
        self.drift_metrics[model_type] = drift_metrics
        
        return {
            'model_type': model_type,
            'drift_metrics': drift_metrics,
            'timestamp': datetime.now().isoformat()
        }

    def monitor_model_latency(self, model_type: str) -> Dict[str, Any]:
        """Enhanced model latency monitoring"""
        # Load current model
        with open(self.deployment.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type)
        
        # Measure latency
        start_time = datetime.now()
        _ = model.predict(test_data)
        end_time = datetime.now()
        
        latency = (end_time - start_time).total_seconds()
        
        # Check against thresholds
        alerts = []
        if latency > self.config['latency_threshold']:
            alerts.append(f"High latency detected: {latency:.2f}s")
            
            # Check for critical latency
            if latency > self.config['critical_latency_threshold']:
                alerts.append(f"CRITICAL: Severe latency issue: {latency:.2f}s")
        
        return {
            'model_type': model_type,
            'latency': latency,
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }

    def monitor_model_throughput(self, model_type: str, 
                               batch_size: int = 1000) -> Dict[str, Any]:
        """Enhanced model throughput monitoring"""
        # Load current model
        with open(self.deployment.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type, batch_size=batch_size)
        
        # Measure throughput
        start_time = datetime.now()
        _ = model.predict(test_data)
        end_time = datetime.now()
        
        duration = (end_time - start_time).total_seconds()
        throughput = batch_size / duration
        
        # Check against thresholds
        alerts = []
        if throughput < self.config['throughput_threshold']:
            alerts.append(f"Low throughput detected: {throughput:.2f} predictions/s")
            
            # Check for critical throughput
            if throughput < self.config['critical_throughput_threshold']:
                alerts.append(f"CRITICAL: Severe throughput issue: {throughput:.2f} predictions/s")
        
        return {
            'model_type': model_type,
            'throughput': throughput,
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }

    def create_monitoring_dashboard(self, model_type: str) -> Dict[str, Any]:
        """Enhanced monitoring dashboard"""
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
        
        # Get prediction logs
        logs = self._get_prediction_logs(model_type)
        
        return {
            'model_type': model_type,
            'performance': performance,
            'drift': drift,
            'latency': latency,
            'throughput': throughput,
            'prediction_logs': logs,
            'timestamp': datetime.now().isoformat()
        }

    def create_alert_dashboard(self) -> Dict[str, Any]:
        """Enhanced alert dashboard"""
        alerts = []
        
        # Get alerts for all models
        for model_type in self.deployment.models.keys():
            # Get performance alerts
            perf_alerts = self.monitor_model_performance(model_type)['alerts']
            alerts.extend(perf_alerts)
            
            # Get drift alerts
            drift_alerts = self.monitor_model_drift(model_type)['alerts']
            alerts.extend(drift_alerts)
            
            # Get latency alerts
            latency_alerts = self.monitor_model_latency(model_type)['alerts']
            alerts.extend(latency_alerts)
            
            # Get throughput alerts
            throughput_alerts = self.monitor_model_throughput(model_type)['alerts']
            alerts.extend(throughput_alerts)
        
        # Categorize alerts
        categorized_alerts = {
            'performance': [a for a in alerts if 'performance' in a.lower()],
            'drift': [a for a in alerts if 'drift' in a.lower()],
            'latency': [a for a in alerts if 'latency' in a.lower()],
            'throughput': [a for a in alerts if 'throughput' in a.lower()],
            'critical': [a for a in alerts if 'critical' in a.lower()]
        }
        
        return {
            'total_alerts': len(alerts),
            'alerts': categorized_alerts,
            'timestamp': datetime.now().isoformat()
        }

    def create_model_health_report(self, model_type: str) -> Dict[str, Any]:
        """Enhanced model health report"""
        # Get all metrics
        dashboard = self.create_monitoring_dashboard(model_type)
        
        # Calculate health score
        health_score = self._calculate_health_score(dashboard)
        
        # Get model documentation
        doc = self.documentation.create_model_documentation(
            self._load_model(model_type),
            self.config['training_data'],
            self.config['target_column']
        )
        
        return {
            'model_type': model_type,
            'health_score': health_score,
            'dashboard': dashboard,
            'documentation': doc,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_health_score(self, dashboard: Dict[str, Any]) -> float:
        """Enhanced health score calculation"""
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
        """Enhanced performance score calculation"""
        score = 1.0
        
        # Check for alerts
        if performance['alerts']:
            score *= 0.8
            
            # Check for critical alerts
            if any('critical' in a.lower() for a in performance['alerts']):
                score *= 0.5
        
        # Consider metric stability
        if performance['metrics']:
            score *= (1 - len(performance['alerts']) * 0.1)
        
        return max(0.0, min(1.0, score))

    def _calculate_drift_score(self, drift: Dict[str, Any]) -> float:
        """Enhanced drift score calculation"""
        drift_detected = any(
            metric['drift_detected'] 
            for metric in drift['drift_metrics'].values()
        )
        
        score = 1.0 if not drift_detected else 0.5
        
        # Consider drift severity
        if drift_detected:
            kl_divs = [m['kl_divergence'] for m in drift['drift_metrics'].values()]
            score *= (1 - np.mean(kl_divs) * 0.1)
        
        return max(0.0, min(1.0, score))

    def _calculate_latency_score(self, latency: Dict[str, Any]) -> float:
        """Enhanced latency score calculation"""
        score = 1.0 if latency['latency'] < self.config['latency_threshold'] else 0.5
        
        # Consider latency stability
        if latency['alerts']:
            score *= 0.8
            
            # Check for critical alerts
            if any('critical' in a.lower() for a in latency['alerts']):
                score *= 0.5
        
        return max(0.0, min(1.0, score))

    def _calculate_throughput_score(self, throughput: Dict[str, Any]) -> float:
        """Enhanced throughput score calculation"""
        score = 1.0 if throughput['throughput'] > self.config['throughput_threshold'] else 0.5
        
        # Consider throughput stability
        if throughput['alerts']:
            score *= 0.8
            
            # Check for critical alerts
            if any('critical' in a.lower() for a in throughput['alerts']):
                score *= 0.5
        
        return max(0.0, min(1.0, score))

    def _load_model(self, model_type: str) -> Any:
        """Load model safely"""
        try:
            with open(self.deployment.models[model_type]['model_path'], 'rb') as f:
                return pickle.load(f)
        except Exception as e:
            raise ValueError(f"Failed to load model: {str(e)}")

    def _generate_test_data(self, model_type: str, batch_size: int = 1) -> pd.DataFrame:
        """Generate test data"""
        # Get feature names and types
        feature_names = self.config['feature_names'][model_type]
        feature_types = self.config['feature_types'][model_type]
        
        # Generate random data
        data = {}
        for feature in feature_names:
            if feature_types[feature] == 'number':
                data[feature] = np.random.rand(batch_size)
            else:
                data[feature] = [f"test_{i}" for i in range(batch_size)]
        
        return pd.DataFrame(data)

    def _get_prediction_logs(self, model_type: str) -> List[Dict[str, Any]]:
        """Get prediction logs"""
        logs = []
        
        # Get today's log file
        log_dir = os.path.join(
            self.config['log_directory'],
            f"predictions_{datetime.now().strftime('%Y%m%d')}.jsonl"
        )
        
        if os.path.exists(log_dir):
            with open(log_dir, 'r') as f:
                for line in f:
                    log = json.loads(line)
                    if log['model_type'] == model_type:
                        logs.append(log)
        
        return logs
