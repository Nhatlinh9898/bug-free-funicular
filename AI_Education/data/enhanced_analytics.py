import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.metrics import make_scorer
from scipy.stats import ttest_ind, f_oneway
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_testing import ModelTester
from enhanced_model_deployment import EnhancedModelDeployment
from enhanced_model_monitoring import EnhancedModelMonitor
from enhanced_model_optimization import EnhancedModelOptimizer

class EnhancedAnalytics:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.tester = ModelTester(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.monitor = EnhancedModelMonitor(dataset_type, version)
        self.optimizer = EnhancedModelOptimizer(dataset_type, version)
        self.analytics_history = []

    def analyze_model_performance(self, 
                                model: Any, 
                                data: pd.DataFrame, 
                                target: str) -> Dict[str, Any]:
        """Enhanced model performance analysis"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get predictions
        y_pred = model.predict(X)
        
        # Calculate metrics
        metrics = self.ai_ml.evaluate_model(y, y_pred, self.config['task_type'])
        
        # Calculate statistical significance
        significance = self._test_statistical_significance(y, y_pred)
        
        # Calculate feature importance
        feature_importance = self._get_feature_importance(model, X)
        
        # Calculate feature interactions
        interactions = self._calculate_feature_interactions(X, y_pred)
        
        return {
            'metrics': metrics,
            'significance': significance,
            'feature_importance': feature_importance,
            'interactions': interactions,
            'timestamp': datetime.now().isoformat()
        }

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

    def _get_feature_importance(self, model: Any, X: pd.DataFrame) -> Dict[str, Any]:
        """Enhanced feature importance calculation"""
        try:
            if hasattr(model, 'feature_importances_'):
                return {
                    'method': 'feature_importances_',
                    'importance': dict(zip(X.columns, model.feature_importances_))
                }
            elif hasattr(model, 'coef_'):
                return {
                    'method': 'coef_',
                    'importance': dict(zip(X.columns, abs(model.coef_)))
                }
            else:
                return {}
        except:
            return {}

    def _calculate_feature_interactions(self, 
                                      X: pd.DataFrame, 
                                      y_pred: np.ndarray) -> Dict[str, Any]:
        """Calculate feature interactions"""
        interactions = {}
        
        # Get feature pairs
        features = X.columns.tolist()
        for i in range(len(features)):
            for j in range(i + 1, len(features)):
                feature1 = features[i]
                feature2 = features[j]
                
                # Calculate interaction strength
                interaction = self._calculate_interaction_strength(
                    X[feature1],
                    X[feature2],
                    y_pred
                )
                
                interactions[f"{feature1}_{feature2}"] = interaction
        
        return interactions

    def _calculate_interaction_strength(self, 
                                      feature1: pd.Series, 
                                      feature2: pd.Series, 
                                      y_pred: np.ndarray) -> float:
        """Calculate interaction strength"""
        # Create interaction feature
        interaction = feature1 * feature2
        
        # Calculate correlation with predictions
        corr = np.corrcoef(interaction, y_pred)[0, 1]
        
        # Calculate significance
        t_stat, p_value = ttest_ind(
            y_pred[interaction > interaction.mean()],
            y_pred[interaction <= interaction.mean()]
        )
        
        return {
            'correlation': corr,
            'p_value': p_value,
            'significant': p_value < self.config['significance_level']
        }

    def analyze_model_stability(self, 
                              model: Any, 
                              data: pd.DataFrame, 
                              target: str) -> Dict[str, Any]:
        """Enhanced model stability analysis"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Create multiple splits
        splits = self._create_multiple_splits(X, y)
        
        # Analyze each split
        results = []
        for train_idx, test_idx in splits:
            X_train, X_test = X.iloc[train_idx], X.iloc[test_idx]
            y_train, y_test = y.iloc[train_idx], y.iloc[test_idx]
            
            # Train model
            model.fit(X_train, y_train)
            
            # Get predictions
            y_pred = model.predict(X_test)
            
            # Calculate metrics
            metrics = self.ai_ml.evaluate_model(y_test, y_pred, self.config['task_type'])
            
            results.append(metrics)
        
        # Calculate stability metrics
        stability = self._calculate_stability_metrics(results)
        
        return {
            'split_results': results,
            'stability_metrics': stability,
            'timestamp': datetime.now().isoformat()
        }

    def _create_multiple_splits(self, X: pd.DataFrame, y: pd.Series) -> List[tuple]:
        """Create multiple data splits"""
        from sklearn.model_selection import StratifiedKFold, KFold
        
        if self.config['task_type'] == 'classification':
            splitter = StratifiedKFold(
                n_splits=self.config['n_splits'],
                shuffle=True,
                random_state=42
            )
        else:
            splitter = KFold(
                n_splits=self.config['n_splits'],
                shuffle=True,
                random_state=42
            )
        
        return list(splitter.split(X, y))

    def _calculate_stability_metrics(self, results: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate stability metrics"""
        stability = {}
        
        # Calculate mean and std for each metric
        for metric in results[0].keys():
            values = [result[metric] for result in results]
            
            stability[metric] = {
                'mean': np.mean(values),
                'std': np.std(values),
                'cv': np.std(values) / np.mean(values),
                'stable': np.std(values) < self.config['stability_threshold']
            }
        
        return stability

    def analyze_model_fairness(self, 
                             model: Any, 
                             data: pd.DataFrame, 
                             target: str, 
                             protected_feature: str) -> Dict[str, Any]:
        """Enhanced model fairness analysis"""
        # Split data by protected feature
        groups = data.groupby(protected_feature)
        
        # Analyze each group
        group_results = {}
        for group_name, group_data in groups:
            # Get predictions
            y_pred = model.predict(group_data.drop(columns=[target]))
            
            # Calculate metrics
            metrics = self.ai_ml.evaluate_model(
                group_data[target],
                y_pred,
                self.config['task_type']
            )
            
            group_results[group_name] = metrics
        
        # Calculate fairness metrics
        fairness = self._calculate_fairness_metrics(group_results)
        
        return {
            'group_results': group_results,
            'fairness_metrics': fairness,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_fairness_metrics(self, group_results: Dict[str, Any]) -> Dict[str, Any]:
        """Calculate fairness metrics"""
        fairness = {}
        
        # Calculate group differences
        for metric in next(iter(group_results.values())).keys():
            values = [group[metric] for group in group_results.values()]
            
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

    def analyze_model_drift(self, 
                          current_data: pd.DataFrame, 
                          reference_data: pd.DataFrame, 
                          target: str) -> Dict[str, Any]:
        """Enhanced model drift analysis"""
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
        
        return {
            'drift_metrics': drift_metrics,
            'timestamp': datetime.now().isoformat()
        }

    def create_analytics_dashboard(self, 
                                 model: Any, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Create comprehensive analytics dashboard"""
        # Analyze performance
        performance = self.analyze_model_performance(
            model,
            data,
            target
        )
        
        # Analyze stability
        stability = self.analyze_model_stability(
            model,
            data,
            target
        )
        
        # Analyze fairness
        fairness = self.analyze_model_fairness(
            model,
            data,
            target,
            self.config['protected_feature']
        )
        
        # Analyze drift
        drift = self.analyze_model_drift(
            data,
            self.config['reference_data'],
            target
        )
        
        return {
            'performance': performance,
            'stability': stability,
            'fairness': fairness,
            'drift': drift,
            'timestamp': datetime.now().isoformat()
        }

    def create_comparison_analysis(self, 
                                 model1: Any, 
                                 model2: Any, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Enhanced model comparison analysis"""
        # Analyze both models
        analysis1 = self.create_analytics_dashboard(model1, data, target)
        analysis2 = self.create_analytics_dashboard(model2, data, target)
        
        # Compare metrics
        comparison = self._compare_metrics(
            analysis1['performance']['metrics'],
            analysis2['performance']['metrics']
        )
        
        # Compare stability
        stability_comparison = self._compare_stability(
            analysis1['stability']['stability_metrics'],
            analysis2['stability']['stability_metrics']
        )
        
        # Compare fairness
        fairness_comparison = self._compare_fairness(
            analysis1['fairness']['fairness_metrics'],
            analysis2['fairness']['fairness_metrics']
        )
        
        return {
            'model1': analysis1,
            'model2': analysis2,
            'comparison': {
                'metrics': comparison,
                'stability': stability_comparison,
                'fairness': fairness_comparison
            },
            'timestamp': datetime.now().isoformat()
        }

    def _compare_metrics(self, 
                       metrics1: Dict[str, Any], 
                       metrics2: Dict[str, Any]) -> Dict[str, Any]:
        """Compare model metrics"""
        comparison = {}
        
        for metric in metrics1.keys():
            if metric in metrics2:
                comparison[metric] = {
                    'model1': metrics1[metric],
                    'model2': metrics2[metric],
                    'difference': metrics2[metric] - metrics1[metric],
                    'better': metrics2[metric] > metrics1[metric],
                    'percentage_change': ((metrics2[metric] - metrics1[metric]) / metrics1[metric]) * 100
                }
        
        return comparison

    def _compare_stability(self, 
                         stability1: Dict[str, Any], 
                         stability2: Dict[str, Any]) -> Dict[str, Any]:
        """Compare model stability"""
        comparison = {}
        
        for metric in stability1.keys():
            if metric in stability2:
                comparison[metric] = {
                    'model1': stability1[metric],
                    'model2': stability2[metric],
                    'std_difference': stability2[metric]['std'] - stability1[metric]['std'],
                    'more_stable': stability2[metric]['std'] < stability1[metric]['std']
                }
        
        return comparison

    def _compare_fairness(self, 
                         fairness1: Dict[str, Any], 
                         fairness2: Dict[str, Any]) -> Dict[str, Any]:
        """Compare model fairness"""
        comparison = {}
        
        for metric in fairness1.keys():
            if metric in fairness2:
                comparison[metric] = {
                    'model1': fairness1[metric],
                    'model2': fairness2[metric],
                    'std_difference': fairness2[metric]['std'] - fairness1[metric]['std'],
                    'more_fair': fairness2[metric]['std'] < fairness1[metric]['std']
                }
        
        return comparison
