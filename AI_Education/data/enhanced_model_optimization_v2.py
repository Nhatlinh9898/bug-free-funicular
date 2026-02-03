import pandas as pd
import numpy as np
from typing import Dict, Any, List
from sklearn.model_selection import GridSearchCV, RandomizedSearchCV
from sklearn.ensemble import VotingClassifier, VotingRegressor
from sklearn.pipeline import Pipeline
from sklearn.base import BaseEstimator, TransformerMixin
from scipy.stats import randint, uniform
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_testing import ModelTester
from enhanced_model_deployment import EnhancedModelDeployment
from enhanced_model_monitoring import EnhancedModelMonitor

class EnhancedModelOptimizer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.tester = ModelTester(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.monitor = EnhancedModelMonitor(dataset_type, version)
        self.optimization_history = []

    def optimize_hyperparameters(self, 
                               model: BaseEstimator, 
                               data: pd.DataFrame, 
                               target: str) -> Dict[str, Any]:
        """Enhanced hyperparameter optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid
        param_grid = self._get_parameter_grid(model)
        
        # Choose optimization method
        if self.config['optimization_method'] == 'grid_search':
            search = GridSearchCV(
                model,
                param_grid,
                scoring=self.config['scoring_metric'],
                cv=self.config['cv_folds'],
                n_jobs=-1,
                verbose=1
            )
        else:
            search = RandomizedSearchCV(
                model,
                param_grid,
                n_iter=self.config['n_iterations'],
                scoring=self.config['scoring_metric'],
                cv=self.config['cv_folds'],
                n_jobs=-1,
                verbose=1
            )
        
        # Perform optimization
        search.fit(X, y)
        
        # Store optimization results
        self.optimization_history.append({
            'model': model.__class__.__name__,
            'best_params': search.best_params_,
            'best_score': search.best_score_,
            'timestamp': datetime.now().isoformat()
        })
        
        return {
            'best_params': search.best_params_,
            'best_score': search.best_score_,
            'cv_results': search.cv_results_,
            'timestamp': datetime.now().isoformat()
        }

    def create_ensemble_model(self, 
                            models: List[BaseEstimator], 
                            data: pd.DataFrame, 
                            target: str) -> Dict[str, Any]:
        """Enhanced ensemble model creation"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Create ensemble
        if self.config['task_type'] == 'classification':
            ensemble = VotingClassifier(
                estimators=[(f'model_{i}', model) for i, model in enumerate(models)],
                voting=self.config['ensemble_voting']
            )
        else:
            ensemble = VotingRegressor(
                estimators=[(f'model_{i}', model) for i, model in enumerate(models)]
            )
        
        # Optimize ensemble
        ensemble_optimized = self.optimize_hyperparameters(
            ensemble,
            data,
            target
        )
        
        return {
            'ensemble': ensemble,
            'optimization': ensemble_optimized,
            'timestamp': datetime.now().isoformat()
        }

    def optimize_pipeline(self, 
                        pipeline: Pipeline, 
                        data: pd.DataFrame, 
                        target: str) -> Dict[str, Any]:
        """Enhanced pipeline optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid for pipeline
        param_grid = self._get_pipeline_parameter_grid(pipeline)
        
        # Perform optimization
        optimized_pipeline = self.optimize_hyperparameters(
            pipeline,
            data,
            target
        )
        
        return {
            'pipeline': pipeline,
            'optimization': optimized_pipeline,
            'timestamp': datetime.now().isoformat()
        }

    def optimize_feature_selection(self, 
                                 model: BaseEstimator, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Enhanced feature selection optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Initialize feature importance
        feature_importance = self._get_feature_importance(model, X, y)
        
        # Select features based on importance
        selected_features = self._select_features(
            feature_importance,
            self.config['feature_selection_threshold']
        )
        
        # Create optimized model with selected features
        X_selected = X[selected_features]
        
        # Optimize model with selected features
        optimized_model = self.optimize_hyperparameters(
            model,
            pd.concat([X_selected, y], axis=1),
            target
        )
        
        return {
            'selected_features': selected_features,
            'feature_importance': feature_importance,
            'optimized_model': optimized_model,
            'timestamp': datetime.now().isoformat()
        }

    def create_optimization_report(self, 
                                 model: BaseEstimator, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Enhanced optimization report"""
        # Perform optimization
        optimization = self.optimize_hyperparameters(
            model,
            data,
            target
        )
        
        # Create ensemble
        ensemble = self.create_ensemble_model(
            [model],
            data,
            target
        )
        
        # Optimize pipeline
        pipeline = self._create_pipeline(model)
        pipeline_opt = self.optimize_pipeline(
            pipeline,
            data,
            target
        )
        
        # Optimize feature selection
        feature_opt = self.optimize_feature_selection(
            model,
            data,
            target
        )
        
        return {
            'hyperparameter_optimization': optimization,
            'ensemble_optimization': ensemble,
            'pipeline_optimization': pipeline_opt,
            'feature_selection': feature_opt,
            'timestamp': datetime.now().isoformat()
        }

    def _get_parameter_grid(self, model: BaseEstimator) -> Dict[str, Any]:
        """Enhanced parameter grid generation"""
        param_grid = {}
        
        # Get model parameters
        params = model.get_params()
        
        # Generate grid for each parameter
        for param, value in params.items():
            if isinstance(value, (int, float)):
                # Numeric parameter
                if isinstance(value, int):
                    param_grid[param] = randint(
                        max(1, value - self.config['param_range']),
                        value + self.config['param_range']
                    )
                else:
                    param_grid[param] = uniform(
                        max(0, value - self.config['param_range']),
                        value + self.config['param_range']
                    )
            elif isinstance(value, bool):
                # Boolean parameter
                param_grid[param] = [True, False]
            elif isinstance(value, str):
                # String parameter
                param_grid[param] = [value, 'default']
        
        return param_grid

    def _get_pipeline_parameter_grid(self, pipeline: Pipeline) -> Dict[str, Any]:
        """Enhanced pipeline parameter grid generation"""
        param_grid = {}
        
        # Get pipeline steps
        for step_name, step in pipeline.named_steps.items():
            # Get step parameters
            step_params = self._get_parameter_grid(step)
            
            # Add to pipeline grid
            for param, values in step_params.items():
                param_grid[f'{step_name}__{param}'] = values
        
        return param_grid

    def _get_feature_importance(self, 
                              model: BaseEstimator, 
                              X: pd.DataFrame, 
                              y: pd.Series) -> Dict[str, Any]:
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

    def _select_features(self, 
                       feature_importance: Dict[str, Any], 
                       threshold: float) -> List[str]:
        """Enhanced feature selection"""
        if not feature_importance:
            return []
            
        # Get feature importance scores
        scores = feature_importance['importance']
        features = feature_importance['features']
        
        # Select features above threshold
        selected = [f for f, s in zip(features, scores) if s >= threshold]
        
        return selected

    def _create_pipeline(self, model: BaseEstimator) -> Pipeline:
        """Enhanced pipeline creation"""
        from sklearn.preprocessing import StandardScaler
        from sklearn.impute import SimpleImputer
        
        return Pipeline([
            ('imputer', SimpleImputer()),
            ('scaler', StandardScaler()),
            ('model', model)
        ])

    def create_optimization_dashboard(self, 
                                    model: BaseEstimator, 
                                    data: pd.DataFrame, 
                                    target: str) -> Dict[str, Any]:
        """Enhanced optimization dashboard"""
        report = self.create_optimization_report(
            model,
            data,
            target
        )
        
        # Create visualization data
        visualization = self._create_optimization_visualization(report)
        
        # Create comparison metrics
        comparison = self._create_optimization_comparison(report)
        
        return {
            'report': report,
            'visualization': visualization,
            'comparison': comparison,
            'timestamp': datetime.now().isoformat()
        }

    def _create_optimization_visualization(self, 
                                         report: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced optimization visualization"""
        visualization = {}
        
        # Hyperparameter optimization
        if 'hyperparameter_optimization' in report:
            opt = report['hyperparameter_optimization']
            visualization['hyperparameters'] = {
                'best_params': opt['best_params'],
                'cv_results': opt['cv_results']
            }
        
        # Feature selection
        if 'feature_selection' in report:
            fs = report['feature_selection']
            visualization['feature_importance'] = {
                'importance': fs['feature_importance']['importance'],
                'features': fs['feature_importance']['features']
            }
        
        return visualization

    def _create_optimization_comparison(self, 
                                      report: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced optimization comparison"""
        comparison = {}
        
        # Compare optimization methods
        if 'hyperparameter_optimization' in report:
            opt = report['hyperparameter_optimization']
            comparison['hyperparameters'] = {
                'score': opt['best_score'],
                'params': opt['best_params']
            }
        
        # Compare ensemble methods
        if 'ensemble_optimization' in report:
            ensemble = report['ensemble_optimization']
            comparison['ensemble'] = {
                'score': ensemble['optimization']['best_score'],
                'params': ensemble['optimization']['best_params']
            }
        
        return comparison
