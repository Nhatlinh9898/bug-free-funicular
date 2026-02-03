import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import cross_val_score, cross_validate
from sklearn.metrics import make_scorer
from scipy.stats import ttest_ind
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_monitoring import ModelMonitor

class ModelValidator:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.monitor = ModelMonitor(dataset_type, version)
        self.validation_results = {}

    def validate_model(self, model: Any, 
                      data: pd.DataFrame, 
                      target: str, 
                      validation_type: str = 'cross_validation') -> Dict[str, Any]:
        """Validate model performance"""
        if validation_type == 'cross_validation':
            return self._cross_validation(model, data, target)
        elif validation_type == 'holdout':
            return self._holdout_validation(model, data, target)
        elif validation_type == 'bootstrap':
            return self._bootstrap_validation(model, data, target)
        else:
            raise ValueError(f"Unknown validation type: {validation_type}")

    def _cross_validation(self, model: Any, 
                         data: pd.DataFrame, 
                         target: str) -> Dict[str, Any]:
        """Perform cross-validation"""
        X = data.drop(columns=[target])
        y = data[target]
        
        # Define scoring metrics
        scoring = {
            'accuracy': 'accuracy',
            'precision': 'precision_weighted',
            'recall': 'recall_weighted',
            'f1': 'f1_weighted'
        }
        
        # Perform cross-validation
        results = cross_validate(
            model,
            X,
            y,
            cv=self.config['cv_folds'],
            scoring=scoring,
            return_train_score=True
        )
        
        return {
            'validation_type': 'cross_validation',
            'metrics': {
                'accuracy': results['test_accuracy'].mean(),
                'precision': results['test_precision'].mean(),
                'recall': results['test_recall'].mean(),
                'f1': results['test_f1'].mean(),
                'std': {
                    'accuracy': results['test_accuracy'].std(),
                    'precision': results['test_precision'].std(),
                    'recall': results['test_recall'].std(),
                    'f1': results['test_f1'].std()
                }
            },
            'timestamp': datetime.now().isoformat()
        }

    def _holdout_validation(self, model: Any, 
                           data: pd.DataFrame, 
                           target: str) -> Dict[str, Any]:
        """Perform holdout validation"""
        from sklearn.model_selection import train_test_split
        
        X = data.drop(columns=[target])
        y = data[target]
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(
            X, y,
            test_size=self.config['test_size'],
            random_state=42
        )
        
        # Train model
        model.fit(X_train, y_train)
        
        # Make predictions
        y_pred = model.predict(X_test)
        
        # Calculate metrics
        metrics = self.ai_ml.evaluate_model(y_test, y_pred, 'classification')
        
        return {
            'validation_type': 'holdout',
            'metrics': metrics,
            'timestamp': datetime.now().isoformat()
        }

    def _bootstrap_validation(self, model: Any, 
                            data: pd.DataFrame, 
                            target: str) -> Dict[str, Any]:
        """Perform bootstrap validation"""
        X = data.drop(columns=[target])
        y = data[target]
        
        # Initialize metrics
        metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1': []
        }
        
        # Perform bootstrap
        for _ in range(self.config['bootstrap_samples']):
            # Sample with replacement
            indices = np.random.choice(
                range(len(X)),
                size=len(X),
                replace=True
            )
            
            X_sample = X.iloc[indices]
            y_sample = y.iloc[indices]
            
            # Train model
            model.fit(X_sample, y_sample)
            
            # Make predictions
            y_pred = model.predict(X_sample)
            
            # Calculate metrics
            sample_metrics = self.ai_ml.evaluate_model(
                y_sample,
                y_pred,
                'classification'
            )
            
            # Store metrics
            for metric in metrics.keys():
                metrics[metric].append(sample_metrics[metric])
        
        # Calculate mean and std
        results = {
            metric: {
                'mean': np.mean(values),
                'std': np.std(values)
            } for metric, values in metrics.items()
        }
        
        return {
            'validation_type': 'bootstrap',
            'metrics': results,
            'timestamp': datetime.now().isoformat()
        }

    def validate_model_stability(self, model: Any, 
                               data: pd.DataFrame, 
                               target: str) -> Dict[str, Any]:
        """Validate model stability"""
        # Get initial metrics
        initial_metrics = self.validate_model(
            model,
            data,
            target,
            validation_type='cross_validation'
        )
        
        # Add noise to data
        noisy_data = self._add_noise(data)
        
        # Get metrics with noise
        noisy_metrics = self.validate_model(
            model,
            noisy_data,
            target,
            validation_type='cross_validation'
        )
        
        # Calculate stability metrics
        stability = self._calculate_stability(
            initial_metrics['metrics'],
            noisy_metrics['metrics']
        )
        
        return {
            'initial_metrics': initial_metrics,
            'noisy_metrics': noisy_metrics,
            'stability': stability,
            'timestamp': datetime.now().isoformat()
        }

    def _add_noise(self, data: pd.DataFrame) -> pd.DataFrame:
        """Add noise to data"""
        noisy_data = data.copy()
        
        # Add noise to numerical features
        for col in noisy_data.select_dtypes(include=['number']).columns:
            noise = np.random.normal(
                0,
                noisy_data[col].std() * self.config['noise_level'],
                len(noisy_data)
            )
            noisy_data[col] = noisy_data[col] + noise
        
        return noisy_data

    def _calculate_stability(self, 
                           initial_metrics: Dict[str, Any], 
                           noisy_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Calculate model stability"""
        stability = {}
        
        for metric in initial_metrics.keys():
            if metric in noisy_metrics:
                # Calculate percentage change
                change = ((noisy_metrics[metric] - initial_metrics[metric]) /
                         initial_metrics[metric]) * 100
                
                stability[metric] = {
                    'change': change,
                    'stable': abs(change) <= self.config['stability_threshold']
                }
        
        return stability

    def validate_model_fairness(self, model: Any, 
                              data: pd.DataFrame, 
                              target: str, 
                              protected_feature: str) -> Dict[str, Any]:
        """Validate model fairness"""
        # Split data by protected feature
        groups = data.groupby(protected_feature)
        
        # Calculate metrics for each group
        group_metrics = {}
        
        for group_name, group_data in groups:
            group_metrics[group_name] = self.validate_model(
                model,
                group_data,
                target,
                validation_type='holdout'
            )
        
        # Calculate fairness metrics
        fairness = self._calculate_fairness(group_metrics)
        
        return {
            'group_metrics': group_metrics,
            'fairness': fairness,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_fairness(self, group_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Calculate fairness metrics"""
        fairness = {}
        
        # Calculate group differences
        for metric in group_metrics[next(iter(group_metrics))]['metrics'].keys():
            values = [group['metrics'][metric] for group in group_metrics.values()]
            
            # Calculate standard deviation
            std = np.std(values)
            
            fairness[metric] = {
                'std': std,
                'fair': std <= self.config['fairness_threshold']
            }
        
        return fairness

    def create_validation_report(self, model: Any, 
                               data: pd.DataFrame, 
                               target: str) -> Dict[str, Any]:
        """Create comprehensive validation report"""
        # Perform multiple validations
        cross_val = self.validate_model(
            model,
            data,
            target,
            validation_type='cross_validation'
        )
        
        holdout = self.validate_model(
            model,
            data,
            target,
            validation_type='holdout'
        )
        
        bootstrap = self.validate_model(
            model,
            data,
            target,
            validation_type='bootstrap'
        )
        
        stability = self.validate_model_stability(
            model,
            data,
            target
        )
        
        fairness = self.validate_model_fairness(
            model,
            data,
            target,
            self.config['protected_feature']
        )
        
        return {
            'cross_validation': cross_val,
            'holdout': holdout,
            'bootstrap': bootstrap,
            'stability': stability,
            'fairness': fairness,
            'timestamp': datetime.now().isoformat()
        }
