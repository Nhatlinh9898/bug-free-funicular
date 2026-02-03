import pandas as pd
import numpy as np
from typing import Dict, Any, List, Callable
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from validation import DataValidator
from preprocessing import DataPreprocessor
from feature_engineering import FeatureEngineer

class RealTimeProcessor:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['real_time']
        self.validator = DataValidator()
        self.preprocessor = DataPreprocessor()
        self.engineer = FeatureEngineer()
        self.state = {}
        self.metrics = {}

    def initialize_state(self, state_config: Dict[str, Any]) -> None:
        """Initialize processing state"""
        for metric, config in state_config.items():
            self.state[metric] = {
                'window_size': config.get('window_size', 100),
                'values': [],
                'timestamp': datetime.now()
            }

    def update_state(self, data: Dict[str, Any], metric: str) -> None:
        """Update processing state"""
        if metric not in self.state:
            self.initialize_state({metric: {'window_size': 100}})
        
        state = self.state[metric]
        state['values'].append(data[metric])
        
        # Keep only the last N values
        if len(state['values']) > state['window_size']:
            state['values'].pop(0)
        
        state['timestamp'] = datetime.now()

    def calculate_metrics(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """Calculate real-time metrics"""
        metrics = {}
        
        for metric, state in self.state.items():
            if metric in data:
                values = state['values']
                if values:
                    metrics[metric] = {
                        'current': data[metric],
                        'mean': np.mean(values),
                        'std': np.std(values),
                        'min': min(values),
                        'max': max(values),
                        'count': len(values)
                    }
        
        return metrics

    def detect_anomalies(self, metrics: Dict[str, Any], threshold: float = 3.0) -> Dict[str, bool]:
        """Detect anomalies in real-time metrics"""
        anomalies = {}
        
        for metric, stats in metrics.items():
            if 'std' in stats and 'mean' in stats:
                z_score = (stats['current'] - stats['mean']) / (stats['std'] + 1e-8)
                anomalies[metric] = abs(z_score) > threshold
        
        return anomalies

    def process_real_time_data(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """Process real-time data"""
        try:
            # Validate data
            if not self.validator.validate_data(pd.DataFrame([data])):
                return {'error': 'Invalid data'}
            
            # Preprocess data
            processed = self.preprocessor.preprocess(pd.DataFrame([data]))
            
            # Update state
            for col in processed.columns:
                self.update_state(processed.to_dict('records')[0], col)
            
            # Calculate metrics
            metrics = self.calculate_metrics(processed.to_dict('records')[0])
            
            # Detect anomalies
            anomalies = self.detect_anomalies(metrics)
            
            return {
                'data': processed.to_dict('records')[0],
                'metrics': metrics,
                'anomalies': anomalies,
                'timestamp': datetime.now().isoformat()
            }
        except Exception as e:
            return {'error': str(e)}

    def create_real_time_pipeline(self, data_stream: List[Dict[str, Any]], 
                                processing_functions: List[Callable]) -> List[Dict[str, Any]]:
        """Create a real-time processing pipeline"""
        results = []
        
        for data in data_stream:
            processed = data.copy()
            
            for func in processing_functions:
                try:
                    processed = func(processed)
                except Exception as e:
                    processed['error'] = str(e)
                    break
            
            results.append(processed)
        
        return results

    def create_feature_pipeline(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """Create feature engineering pipeline for real-time data"""
        try:
            # Create base features
            features = self.engineer.create_base_features(data)
            
            # Create time-based features
            features.update(self.engineer.create_time_features(data))
            
            # Create interaction features
            features.update(self.engineer.create_interaction_features(data))
            
            # Create statistical features
            features.update(self.engineer.create_statistical_features(data))
            
            return features
        except Exception as e:
            return {'error': str(e)}

    def create_prediction_pipeline(self, data: Dict[str, Any], 
                                model: Any, 
                                feature_config: Dict[str, Any]) -> Dict[str, Any]:
        """Create prediction pipeline for real-time data"""
        try:
            # Create features
            features = self.create_feature_pipeline(data)
            
            # Prepare input for model
            input_data = pd.DataFrame([features])
            
            # Make prediction
            prediction = model.predict(input_data)
            
            return {
                'prediction': prediction[0],
                'features': features,
                'timestamp': datetime.now().isoformat()
            }
        except Exception as e:
            return {'error': str(e)}

    def create_alert_system(self, data: Dict[str, Any], 
                          alert_config: Dict[str, Any]) -> Dict[str, Any]:
        """Create alert system for real-time data"""
        alerts = {}
        
        for metric, config in alert_config.items():
            if metric in data:
                value = data[metric]
                
                # Check threshold alerts
                if 'threshold' in config:
                    if value > config['threshold']['max']:
                        alerts[f"{metric}_high"] = True
                    elif value < config['threshold']['min']:
                        alerts[f"{metric}_low"] = True
                
                # Check anomaly alerts
                if 'anomaly' in config:
                    if self.detect_anomalies({metric: value}, config['anomaly']['threshold'])[metric]:
                        alerts[f"{metric}_anomaly"] = True
        
        return alerts

    def create_dashboard_data(self, data: Dict[str, Any], 
                            dashboard_config: Dict[str, Any]) -> Dict[str, Any]:
        """Create data for real-time dashboard"""
        dashboard_data = {}
        
        for component, config in dashboard_config.items():
            if component == 'metrics':
                dashboard_data['metrics'] = self.calculate_metrics(data)
            elif component == 'alerts':
                dashboard_data['alerts'] = self.create_alert_system(data, config)
            elif component == 'trends':
                dashboard_data['trends'] = self.get_trends(data, config)
            elif component == 'predictions':
                dashboard_data['predictions'] = self.create_prediction_pipeline(data, config)
        
        return dashboard_data

    def get_trends(self, data: Dict[str, Any], 
                  trend_config: Dict[str, Any]) -> Dict[str, Any]:
        """Calculate real-time trends"""
        trends = {}
        
        for metric, config in trend_config.items():
            if metric in data:
                values = self.state[metric]['values']
                if len(values) > 1:
                    # Calculate trend using linear regression
                    x = np.arange(len(values))
                    y = np.array(values)
                    slope, _ = np.polyfit(x, y, 1)
                    
                    trends[metric] = {
                        'slope': slope,
                        'direction': 'up' if slope > 0 else 'down',
                        'strength': abs(slope)
                    }
        
        return trends
