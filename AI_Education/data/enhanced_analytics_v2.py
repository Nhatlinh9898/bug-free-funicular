import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from scipy.stats import ttest_ind, f_oneway, chi2_contingency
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
        self.optimizer = EnhancedModelOptimizer(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.monitor = EnhancedModelMonitor(dataset_type, version)
        self.analytics = {}
        self.metrics = {}

    def analyze_model_performance(self, 
                                model: Any, 
                                data: pd.DataFrame, 
                                target: str) -> Dict[str, Any]:
        """Enhanced model performance analysis"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Calculate metrics
        metrics = self.ai_ml.evaluate_model(y, model.predict(X), self.config['task_type'])
        
        # Calculate statistical significance
        significance = self._test_statistical_significance(y, model.predict(X))
        
        # Calculate feature importance
        feature_importance = self._get_feature_importance(model, X)
        
        # Calculate model stability
        stability = self._analyze_model_stability(model, X, y)
        
        return {
            'metrics': metrics,
            'significance': significance,
            'feature_importance': feature_importance,
            'stability': stability,
            'timestamp': datetime.now().isoformat()
        }

    def analyze_model_stability(self, 
                              model: Any, 
                              data: pd.DataFrame, 
                              target: str) -> Dict[str, Any]:
        """Enhanced model stability analysis"""
        # Split data into multiple folds
        folds = self._split_data_into_folds(data, self.config['stability_folds'])
        
        # Calculate metrics for each fold
        fold_metrics = []
        for fold in folds:
            X_fold = fold.drop(columns=[target])
            y_fold = fold[target]
            
            metrics = self.ai_ml.evaluate_model(
                y_fold,
                model.predict(X_fold),
                self.config['task_type']
            )
            fold_metrics.append(metrics)
        
        # Calculate stability metrics
        stability = self._calculate_stability_metrics(fold_metrics)
        
        return {
            'fold_metrics': fold_metrics,
            'stability_metrics': stability,
            'timestamp': datetime.now().isoformat()
        }

    def analyze_model_fairness(self, 
                             model: Any, 
                             data: pd.DataFrame, 
                             target: str, 
                             protected_feature: str) -> Dict[str, Any]:
        """Enhanced model fairness analysis"""
        # Split data by protected feature
        groups = data.groupby(protected_feature)
        
        # Calculate metrics for each group
        group_metrics = {}
        for group_name, group_data in groups:
            X_group = group_data.drop(columns=[target])
            y_group = group_data[target]
            
            metrics = self.ai_ml.evaluate_model(
                y_group,
                model.predict(X_group),
                self.config['task_type']
            )
            group_metrics[group_name] = metrics
        
        # Calculate fairness metrics
        fairness = self._calculate_fairness_metrics(group_metrics)
        
        return {
            'group_metrics': group_metrics,
            'fairness_metrics': fairness,
            'timestamp': datetime.now().isoformat()
        }

    def analyze_model_drift(self, 
                          current_data: pd.DataFrame, 
                          reference_data: pd.DataFrame) -> Dict[str, Any]:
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
                    
                    # Calculate chi-squared test
                    chi2, p_value = chi2_contingency(
                        pd.crosstab(current_data[col], reference_data[col])
                    )
                    
                    drift_metrics[col] = {
                        'chi2': chi2,
                        'p_value': p_value,
                        'drift_detected': p_value < 0.05,
                        'distribution_shift': current_dist.to_dict()
                    }
        
        return {
            'drift_metrics': drift_metrics,
            'timestamp': datetime.now().isoformat()
        }

    def create_analytics_dashboard(self, 
                                 model: Any, 
                                 data: pd.DataFrame, 
                                 target: str, 
                                 protected_feature: str) -> Dict[str, Any]:
        """Enhanced analytics dashboard"""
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
            protected_feature
        )
        
        # Analyze drift
        drift = self.analyze_model_drift(
            data,
            self.config['reference_data']
        )
        
        return {
            'performance': performance,
            'stability': stability,
            'fairness': fairness,
            'drift': drift,
            'timestamp': datetime.now().isoformat()
        }

    def create_analytics_report(self, 
                              model: Any, 
                              data: pd.DataFrame, 
                              target: str, 
                              protected_feature: str, 
                              format: str = 'json') -> str:
        """Create analytics report in specified format"""
        dashboard = self.create_analytics_dashboard(
            model,
            data,
            target,
            protected_feature
        )
        
        if format == 'json':
            return json.dumps(dashboard, indent=4)
        elif format == 'markdown':
            return self._convert_to_markdown(dashboard)
        elif format == 'html':
            return self._convert_to_html(dashboard)
        else:
            raise ValueError(f"Unknown format: {format}")

    def _convert_to_markdown(self, dashboard: Dict[str, Any]) -> str:
        """Convert dashboard to enhanced markdown format"""
        md = []
        
        # Add performance metrics
        md.append("# Model Analytics Dashboard")
        md.append(f"## Performance Metrics")
        for metric, value in dashboard['performance']['metrics'].items():
            md.append(f"- {metric}: {value}")
        
        # Add stability metrics
        md.append(f"\n## Stability Metrics")
        for metric, value in dashboard['stability']['stability_metrics'].items():
            md.append(f"- {metric}: {value}")
        
        # Add fairness metrics
        md.append(f"\n## Fairness Metrics")
        for group, metrics in dashboard['fairness']['group_metrics'].items():
            md.append(f"\n### Group: {group}")
            for metric, value in metrics.items():
                md.append(f"- {metric}: {value}")
        
        # Add drift metrics
        md.append(f"\n## Data Drift Metrics")
        for feature, metrics in dashboard['drift']['drift_metrics'].items():
            md.append(f"\n### Feature: {feature}")
            for metric, value in metrics.items():
                md.append(f"- {metric}: {value}")
        
        return '\n'.join(md)

    def _convert_to_html(self, dashboard: Dict[str, Any]) -> str:
        """Convert dashboard to enhanced HTML format"""
        html = []
        
        # Add performance metrics
        html.append("<h1>Model Analytics Dashboard</h1>")
        html.append("<h2>Performance Metrics</h2>")
        html.append("<ul>")
        for metric, value in dashboard['performance']['metrics'].items():
            html.append(f"<li>{metric}: {value}</li>")
        html.append("</ul>")
        
        # Add stability metrics
        html.append("<h2>Stability Metrics</h2>")
        html.append("<ul>")
        for metric, value in dashboard['stability']['stability_metrics'].items():
            html.append(f"<li>{metric}: {value}</li>")
        html.append("</ul>")
        
        # Add fairness metrics
        html.append("<h2>Fairness Metrics</h2>")
        for group, metrics in dashboard['fairness']['group_metrics'].items():
            html.append(f"<h3>Group: {group}</h3>")
            html.append("<ul>")
            for metric, value in metrics.items():
                html.append(f"<li>{metric}: {value}</li>")
            html.append("</ul>")
        
        # Add drift metrics
        html.append("<h2>Data Drift Metrics</h2>")
        for feature, metrics in dashboard['drift']['drift_metrics'].items():
            html.append(f"<h3>Feature: {feature}</h3>")
            html.append("<ul>")
            for metric, value in metrics.items():
                html.append(f"<li>{metric}: {value}</li>")
            html.append("</ul>")
        
        return '\n'.join(html)

    def _test_statistical_significance(self, 
                                     y_true: pd.Series, 
                                     y_pred: pd.Series) -> Dict[str, Any]:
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
                    'importance': model.feature_importances_.tolist(),
                    'method': 'feature_importances_',
                    'features': X.columns.tolist()
                }
            elif hasattr(model, 'coef_'):
                return {
                    'importance': np.abs(model.coef_).tolist(),
                    'method': 'coef_',
                    'features': X.columns.tolist()
                }
            else:
                return {}
        except:
            return {}

    def _split_data_into_folds(self, 
                             data: pd.DataFrame, 
                             n_folds: int) -> List[pd.DataFrame]:
        """Enhanced data splitting into folds"""
        folds = []
        fold_size = len(data) // n_folds
        
        for i in range(n_folds):
            start_idx = i * fold_size
            end_idx = (i + 1) * fold_size if i < n_folds - 1 else len(data)
            folds.append(data.iloc[start_idx:end_idx])
        
        return folds

    def _calculate_stability_metrics(self, 
                                   fold_metrics: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Enhanced stability metrics calculation"""
        stability_metrics = {}
        
        # Calculate stability for each metric
        for metric in fold_metrics[0].keys():
            values = [m[metric] for m in fold_metrics]
            
            # Calculate standard deviation
            std = np.std(values)
            
            # Calculate mean
            mean = np.mean(values)
            
            # Calculate stability score
            stability = 1.0 - (std / mean) if mean != 0 else 0.0
            
            stability_metrics[metric] = {
                'std': std,
                'mean': mean,
                'stability': stability,
                'stable': std <= self.config['stability_threshold']
            }
        
        return stability_metrics

    def _calculate_fairness_metrics(self, 
                                  group_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced fairness metrics calculation"""
        fairness_metrics = {}
        
        # Calculate fairness for each metric
        for metric in next(iter(group_metrics.values())).keys():
            values = [m[metric] for m in group_metrics.values()]
            
            # Calculate standard deviation
            std = np.std(values)
            
            # Calculate mean
            mean = np.mean(values)
            
            # Calculate fairness score
            score = 1.0 - (std / mean) if mean != 0 else 0.0
            
            fairness_metrics[metric] = {
                'std': std,
                'mean': mean,
                'score': score,
                'fair': std <= self.config['fairness_threshold']
            }
        
        return fairness_metrics

    def create_comparison_analytics(self, 
                                  model1: Any, 
                                  model2: Any, 
                                  data: pd.DataFrame, 
                                  target: str) -> Dict[str, Any]:
        """Enhanced model comparison analytics"""
        # Get analytics for both models
        analytics1 = self.create_analytics_dashboard(
            model1,
            data,
            target,
            self.config['protected_feature']
        )
        
        analytics2 = self.create_analytics_dashboard(
            model2,
            data,
            target,
            self.config['protected_feature']
        )
        
        # Compare metrics
        comparison = self._compare_metrics(
            analytics1['performance']['metrics'],
            analytics2['performance']['metrics']
        )
        
        return {
            'model1': analytics1,
            'model2': analytics2,
            'comparison': comparison,
            'timestamp': datetime.now().isoformat()
        }

    def _compare_metrics(self, 
                       metrics1: Dict[str, Any], 
                       metrics2: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced metrics comparison"""
        comparison = {}
        
        # Compare each metric
        for metric in metrics1.keys():
            if metric in metrics2:
                # Calculate difference
                diff = metrics2[metric] - metrics1[metric]
                
                # Calculate percentage change
                change = (diff / metrics1[metric]) * 100 if metrics1[metric] != 0 else 0
                
                comparison[metric] = {
                    'model1': metrics1[metric],
                    'model2': metrics2[metric],
                    'difference': diff,
                    'percentage_change': change,
                    'better': metrics2[metric] > metrics1[metric]
                }
        
        return comparison
