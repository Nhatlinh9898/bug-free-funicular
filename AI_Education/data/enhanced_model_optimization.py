import numpy as np
import pandas as pd
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import GridSearchCV, RandomizedSearchCV
from sklearn.pipeline import Pipeline
from sklearn.ensemble import VotingClassifier, VotingRegressor
from sklearn.base import BaseEstimator
from scipy.stats import uniform, randint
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
                               target: str, 
                               method: str = 'grid') -> Dict[str, Any]:
        """Enhanced hyperparameter optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid
        param_grid = self._get_param_grid(model)
        
        # Create search object
        if method == 'grid':
            search = GridSearchCV(
                model,
                param_grid,
                scoring=self.config['scoring_metric'],
                cv=self.config['cv_folds'],
                n_jobs=-1
            )
        else:
            search = RandomizedSearchCV(
                model,
                param_grid,
                n_iter=self.config['n_iter'],
                scoring=self.config['scoring_metric'],
                cv=self.config['cv_folds'],
                n_jobs=-1
            )
        
        # Perform search
        search.fit(X, y)
        
        # Get best parameters
        best_params = search.best_params_
        
        # Create optimized model
        optimized_model = model.set_params(**best_params)
        
        # Validate optimized model
        validation = self.validator.validate_model(
            optimized_model,
            self.config['validation_data'],
            target
        )
        
        # Test optimized model
        testing = self.tester.test_model_performance(
            optimized_model,
            self.config['test_data'],
            target
        )
        
        # Create optimization report
        report = {
            'method': method,
            'best_params': best_params,
            'best_score': search.best_score_,
            'validation': validation,
            'testing': testing,
            'timestamp': datetime.now().isoformat()
        }
        
        self.optimization_history.append(report)
        
        return report

    def _get_param_grid(self, model: BaseEstimator) -> Dict[str, Any]:
        """Enhanced parameter grid generation"""
        param_grid = {}
        
        # Get model-specific parameters
        if hasattr(model, 'get_params'):
            params = model.get_params()
            for param in params:
                if param in self.config['param_distributions']:
                    param_grid[param] = self.config['param_distributions'][param]
                else:
                    # Create default distributions
                    if isinstance(params[param], (int, float)):
                        param_grid[param] = uniform(
                            loc=params[param] * 0.5,
                            scale=params[param] * 1.5
                        )
                    elif isinstance(params[param], bool):
                        param_grid[param] = [True, False]
                    elif isinstance(params[param], str):
                        param_grid[param] = ['default', 'auto', 'sqrt']
        
        return param_grid

    def create_ensemble_model(self, 
                            base_models: List[BaseEstimator], 
                            data: pd.DataFrame, 
                            target: str) -> Dict[str, Any]:
        """Enhanced ensemble model creation"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Create ensemble
        if self.config['task_type'] == 'classification':
            ensemble = VotingClassifier(
                estimators=[(f'model_{i}', model) for i, model in enumerate(base_models)],
                voting='soft'
            )
        else:
            ensemble = VotingRegressor(
                estimators=[(f'model_{i}', model) for i, model in enumerate(base_models)]
            )
        
        # Fit ensemble
        ensemble.fit(X, y)
        
        # Validate ensemble
        validation = self.validator.validate_model(
            ensemble,
            self.config['validation_data'],
            target
        )
        
        # Test ensemble
        testing = self.tester.test_model_performance(
            ensemble,
            self.config['test_data'],
            target
        )
        
        # Create ensemble report
        report = {
            'base_models': [type(model).__name__ for model in base_models],
            'validation': validation,
            'testing': testing,
            'timestamp': datetime.now().isoformat()
        }
        
        return report

    def optimize_pipeline(self, 
                         steps: List[Dict[str, Any]], 
                         data: pd.DataFrame, 
                         target: str) -> Dict[str, Any]:
        """Enhanced pipeline optimization"""
        # Create pipeline
        pipeline = Pipeline(
            [(step['name'], step['transformer']) for step in steps]
        )
        
        # Get parameter grid for pipeline
        param_grid = self._get_pipeline_param_grid(steps)
        
        # Create grid search
        search = GridSearchCV(
            pipeline,
            param_grid,
            scoring=self.config['scoring_metric'],
            cv=self.config['cv_folds'],
            n_jobs=-1
        )
        
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Perform search
        search.fit(X, y)
        
        # Get best parameters
        best_params = search.best_params_
        
        # Create optimized pipeline
        optimized_pipeline = pipeline.set_params(**best_params)
        
        # Validate optimized pipeline
        validation = self.validator.validate_model(
            optimized_pipeline,
            self.config['validation_data'],
            target
        )
        
        # Test optimized pipeline
        testing = self.tester.test_model_performance(
            optimized_pipeline,
            self.config['test_data'],
            target
        )
        
        # Create optimization report
        report = {
            'steps': steps,
            'best_params': best_params,
            'best_score': search.best_score_,
            'validation': validation,
            'testing': testing,
            'timestamp': datetime.now().isoformat()
        }
        
        self.optimization_history.append(report)
        
        return report

    def _get_pipeline_param_grid(self, steps: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Enhanced pipeline parameter grid generation"""
        param_grid = {}
        
        for step in steps:
            if step['name'] in self.config['pipeline_params']:
                for param, values in self.config['pipeline_params'][step['name']].items():
                    param_grid[f"{step['name']}__{param}"] = values
            else:
                # Add default parameters
                if hasattr(step['transformer'], 'get_params'):
                    params = step['transformer'].get_params()
                    for param in params:
                        if isinstance(params[param], (int, float)):
                            param_grid[f"{step['name']}__{param}"] = uniform(
                                loc=params[param] * 0.5,
                                scale=params[param] * 1.5
                            )
                        elif isinstance(params[param], bool):
                            param_grid[f"{step['name']}__{param}"] = [True, False]
                        elif isinstance(params[param], str):
                            param_grid[f"{step['name']}__{param}"] = ['default', 'auto', 'sqrt']
        
        return param_grid

    def optimize_feature_selection(self, 
                                 model: BaseEstimator, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Enhanced feature selection optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get feature importance
        feature_importance = self._get_feature_importance(model, X)
        
        # Create feature subsets
        feature_subsets = self._create_feature_subsets(feature_importance)
        
        # Evaluate each subset
        results = {}
        for subset in feature_subsets:
            subset_data = X[subset]
            
            # Train model
            model.fit(subset_data, y)
            
            # Validate
            validation = self.validator.validate_model(
                model,
                subset_data,
                y
            )
            
            # Test
            testing = self.tester.test_model_performance(
                model,
                subset_data,
                y
            )
            
            results[','.join(subset)] = {
                'features': subset,
                'validation': validation,
                'testing': testing
            }
        
        # Find best subset
        best_subset = max(
            results.items(),
            key=lambda x: x[1]['validation']['metrics'][self.config['scoring_metric']]
        )[1]
        
        return {
            'all_results': results,
            'best_subset': best_subset,
            'timestamp': datetime.now().isoformat()
        }

    def _get_feature_importance(self, model: BaseEstimator, X: pd.DataFrame) -> Dict[str, float]:
        """Enhanced feature importance calculation"""
        try:
            if hasattr(model, 'feature_importances_'):
                return dict(zip(X.columns, model.feature_importances_))
            elif hasattr(model, 'coef_'):
                return dict(zip(X.columns, abs(model.coef_)))
            else:
                return {}
        except:
            return {}

    def _create_feature_subsets(self, feature_importance: Dict[str, float]) -> List[List[str]]:
        """Create feature subsets"""
        # Sort features by importance
        sorted_features = sorted(
            feature_importance.items(),
            key=lambda x: x[1],
            reverse=True
        )
        
        # Create subsets
        subsets = []
        for i in range(1, min(len(sorted_features), self.config['max_features']) + 1):
            subsets.append([f[0] for f in sorted_features[:i]])
        
        return subsets

    def create_optimization_report(self, 
                                 model: BaseEstimator, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Create comprehensive optimization report"""
        # Perform hyperparameter optimization
        hyperopt = self.optimize_hyperparameters(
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
        pipeline = self.optimize_pipeline(
            self.config['pipeline_steps'],
            data,
            target
        )
        
        # Optimize feature selection
        feature_selection = self.optimize_feature_selection(
            model,
            data,
            target
        )
        
        return {
            'hyperparameter_optimization': hyperopt,
            'ensemble_optimization': ensemble,
            'pipeline_optimization': pipeline,
            'feature_selection': feature_selection,
            'timestamp': datetime.now().isoformat()
        }
