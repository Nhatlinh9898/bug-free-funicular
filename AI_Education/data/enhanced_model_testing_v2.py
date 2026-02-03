import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import train_test_split, cross_val_score
from sklearn.metrics import make_scorer
from scipy.stats import ttest_ind, f_oneway, chi2_contingency
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_documentation import ModelDocumentation
from enhanced_model_deployment import EnhancedModelDeployment
from enhanced_model_monitoring import EnhancedModelMonitor

class EnhancedModelTester:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.documentation = ModelDocumentation(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.monitor = EnhancedModelMonitor(dataset_type, version)
        self.test_results = {}
        self.test_history = []

    def test_model_performance(self, model: Any, 
                             data: pd.DataFrame, 
                             target: str) -> Dict[str, Any]:
        """Enhanced model performance testing"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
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
        metrics = self.ai_ml.evaluate_model(y_test, y_pred, self.config['task_type'])
        
        # Test statistical significance
        significance = self._test_statistical_significance(
            y_test,
            y_pred
        )
        
        # Store test results
        test_result = {
            'metrics': metrics,
            'significance': significance,
            'timestamp': datetime.now().isoformat()
        }
        
        self.test_results[f"test_{datetime.now().strftime('%Y%m%d_%H%M%S')}"] = test_result
        self.test_history.append(test_result)
        
        return test_result

    def _test_statistical_significance(self, 
                                     y_true: np.ndarray, 
                                     y_pred: np.ndarray) -> Dict[str, Any]:
        """Enhanced statistical significance testing"""
        # Calculate t-test
        t_stat, p_value = ttest_ind(y_true, y_pred)
        
        # Calculate effect size
        effect_size = (y_true.mean() - y_pred.mean()) / y_true.std()
        
        # Calculate confidence intervals
        from scipy.stats import norm
        z_score = norm.ppf(0.975)  # 95% confidence interval
        margin_error = z_score * y_true.std() / np.sqrt(len(y_true))
        
        return {
            't_stat': t_stat,
            'p_value': p_value,
            'significant': p_value < self.config['significance_level'],
            'effect_size': effect_size,
            'confidence_interval': {
                'lower': y_true.mean() - margin_error,
                'upper': y_true.mean() + margin_error
            }
        }

    def test_model_stability(self, model: Any, 
                           data: pd.DataFrame, 
                           target: str) -> Dict[str, Any]:
        """Enhanced model stability testing"""
        # Get initial metrics
        initial_metrics = self.test_model_performance(
            model,
            data,
            target
        )
        
        # Add noise to data
        noisy_data = self._add_noise(data)
        
        # Get metrics with noise
        noisy_metrics = self.test_model_performance(
            model,
            noisy_data,
            target
        )
        
        # Calculate stability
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
        """Enhanced noise addition"""
        noisy_data = data.copy()
        
        # Add noise to numerical features
        for col in noisy_data.select_dtypes(include=['number']).columns:
            noise = np.random.normal(
                0,
                noisy_data[col].std() * self.config['noise_level'],
                len(noisy_data)
            )
            noisy_data[col] = noisy_data[col] + noise
        
        # Add missing values
        if self.config['add_missing_values']:
            for col in noisy_data.columns:
                mask = np.random.random(len(noisy_data)) < self.config['missing_value_ratio']
                noisy_data.loc[mask, col] = None
        
        return noisy_data

    def _calculate_stability(self, 
                           initial_metrics: Dict[str, Any], 
                           noisy_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced stability calculation"""
        stability = {}
        
        for metric in initial_metrics.keys():
            if metric in noisy_metrics:
                # Calculate percentage change
                change = ((noisy_metrics[metric] - initial_metrics[metric]) /
                         initial_metrics[metric]) * 100
                
                # Calculate stability score
                score = 1.0 - abs(change) / 100
                
                stability[metric] = {
                    'change': change,
                    'score': score,
                    'stable': abs(change) <= self.config['stability_threshold']
                }
        
        return stability

    def test_model_fairness(self, model: Any, 
                           data: pd.DataFrame, 
                           target: str, 
                           protected_feature: str) -> Dict[str, Any]:
        """Enhanced model fairness testing"""
        # Split data by protected feature
        groups = data.groupby(protected_feature)
        
        # Calculate metrics for each group
        group_metrics = {}
        
        for group_name, group_data in groups:
            group_metrics[group_name] = self.test_model_performance(
                model,
                group_data,
                target
            )
        
        # Calculate fairness metrics
        fairness = self._calculate_fairness(group_metrics)
        
        return {
            'group_metrics': group_metrics,
            'fairness': fairness,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_fairness(self, group_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced fairness calculation"""
        fairness = {}
        
        # Calculate group differences
        for metric in group_metrics[next(iter(group_metrics))]['metrics'].keys():
            values = [group['metrics'][metric] for group in group_metrics.values()]
            
            # Calculate standard deviation
            std = np.std(values)
            
            # Calculate fairness score
            score = 1.0 - std / max(values)
            
            fairness[metric] = {
                'std': std,
                'score': score,
                'fair': std <= self.config['fairness_threshold']
            }
        
        return fairness

    def test_model_explainability(self, model: Any, 
                                data: pd.DataFrame, 
                                target: str) -> Dict[str, Any]:
        """Enhanced model explainability testing"""
        # Get feature importance
        feature_importance = self._get_feature_importance(model, data)
        
        # Test feature importance stability
        stability = self._test_feature_importance_stability(
            model,
            data,
            feature_importance
        )
        
        # Test feature interaction
        interaction = self._test_feature_interaction(model, data)
        
        return {
            'feature_importance': feature_importance,
            'stability': stability,
            'interaction': interaction,
            'timestamp': datetime.now().isoformat()
        }

    def _get_feature_importance(self, model: Any, data: pd.DataFrame) -> Dict[str, Any]:
        """Enhanced feature importance calculation"""
        try:
            if hasattr(model, 'feature_importances_'):
                return {
                    'importance': model.feature_importances_.tolist(),
                    'method': 'feature_importances_',
                    'features': data.columns.tolist()
                }
            elif hasattr(model, 'coef_'):
                return {
                    'importance': model.coef_.tolist(),
                    'method': 'coef_',
                    'features': data.columns.tolist()
                }
            else:
                return {}
        except:
            return {}

    def _test_feature_importance_stability(self, 
                                         model: Any, 
                                         data: pd.DataFrame, 
                                         feature_importance: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced feature importance stability testing"""
        # Add noise to data
        noisy_data = self._add_noise(data)
        
        # Get noisy feature importance
        noisy_importance = self._get_feature_importance(model, noisy_data)
        
        # Calculate stability
        stability = self._calculate_feature_importance_stability(
            feature_importance,
            noisy_importance
        )
        
        return stability

    def _calculate_feature_importance_stability(self, 
                                               initial_importance: Dict[str, Any], 
                                               noisy_importance: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced feature importance stability calculation"""
        stability = {}
        
        if 'importance' in initial_importance and 'importance' in noisy_importance:
            # Calculate correlation
            corr = np.corrcoef(
                initial_importance['importance'],
                noisy_importance['importance']
            )[0, 1]
            
            # Calculate stability score
            score = (corr + 1) / 2  # Normalize to [0, 1]
            
            stability = {
                'correlation': corr,
                'score': score,
                'stable': abs(corr) >= self.config['correlation_threshold']
            }
        
        return stability

    def _test_feature_interaction(self, model: Any, data: pd.DataFrame) -> Dict[str, Any]:
        """Test feature interactions"""
        interactions = {}
        
        # Get feature pairs
        features = data.columns.tolist()
        for i in range(len(features)):
            for j in range(i + 1, len(features)):
                feature1 = features[i]
                feature2 = features[j]
                
                # Calculate interaction strength
                interaction = self._calculate_interaction_strength(
                    data[feature1],
                    data[feature2],
                    model
                )
                
                interactions[f"{feature1}_{feature2}"] = interaction
        
        return interactions

    def _calculate_interaction_strength(self, 
                                      feature1: pd.Series, 
                                      feature2: pd.Series, 
                                      model: Any) -> float:
        """Calculate interaction strength"""
        # Create interaction feature
        interaction = feature1 * feature2
        
        # Calculate importance
        importance = self._get_feature_importance(model, pd.DataFrame({
            'interaction': interaction
        }))
        
        return importance.get('importance', [0])[0]

    def test_model_robustness(self, model: Any, 
                             data: pd.DataFrame, 
                             target: str) -> Dict[str, Any]:
        """Enhanced model robustness testing"""
        results = {}
        
        # Test with different noise levels
        for noise_level in self.config['noise_levels']:
            noisy_data = self._add_noise(data, noise_level)
            metrics = self.test_model_performance(
                model,
                noisy_data,
                target
            )
            results[f'noise_{noise_level}'] = metrics
        
        # Test with different sample sizes
        for sample_size in self.config['sample_sizes']:
            sample_data = data.sample(frac=sample_size, random_state=42)
            metrics = self.test_model_performance(
                model,
                sample_data,
                target
            )
            results[f'sample_{sample_size}'] = metrics
        
        # Test with different feature subsets
        for n_features in self.config['feature_subsets']:
            subset_data = data.sample(n=n_features, axis=1)
            metrics = self.test_model_performance(
                model,
                subset_data,
                target
            )
            results[f'features_{n_features}'] = metrics
        
        return {
            'results': results,
            'timestamp': datetime.now().isoformat()
        }

    def create_test_report(self, model: Any, 
                         data: pd.DataFrame, 
                         target: str) -> Dict[str, Any]:
        """Create comprehensive test report"""
        # Perform multiple tests
        performance = self.test_model_performance(
            model,
            data,
            target
        )
        
        stability = self.test_model_stability(
            model,
            data,
            target
        )
        
        fairness = self.test_model_fairness(
            model,
            data,
            target,
            self.config['protected_feature']
        )
        
        explainability = self.test_model_explainability(
            model,
            data,
            target
        )
        
        robustness = self.test_model_robustness(
            model,
            data,
            target
        )
        
        return {
            'performance': performance,
            'stability': stability,
            'fairness': fairness,
            'explainability': explainability,
            'robustness': robustness,
            'timestamp': datetime.now().isoformat()
        }
