import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import GridSearchCV, RandomizedSearchCV
from sklearn.metrics import make_scorer
from scipy.stats import uniform, randint
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator

class ModelOptimizer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.optimized_models = {}

    def optimize_model(self, model: Any, 
                      data: pd.DataFrame, 
                      target: str, 
                      search_type: str = 'grid') -> Dict[str, Any]:
        """Optimize model hyperparameters"""
        if search_type == 'grid':
            return self._grid_search(model, data, target)
        elif search_type == 'random':
            return self._random_search(model, data, target)
        else:
            raise ValueError(f"Unknown search type: {search_type}")

    def _grid_search(self, model: Any, 
                    data: pd.DataFrame, 
                    target: str) -> Dict[str, Any]:
        """Perform grid search optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid
        param_grid = self._get_parameter_grid(model)
        
        # Create grid search
        grid_search = GridSearchCV(
            model,
            param_grid,
            scoring=self.config['scoring_metric'],
            cv=self.config['cv_folds'],
            n_jobs=-1,
            verbose=1
        )
        
        # Perform search
        grid_search.fit(X, y)
        
        return {
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'cv_results': grid_search.cv_results_,
            'timestamp': datetime.now().isoformat()
        }

    def _random_search(self, model: Any, 
                      data: pd.DataFrame, 
                      target: str) -> Dict[str, Any]:
        """Perform random search optimization"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter distributions
        param_distributions = self._get_parameter_distributions(model)
        
        # Create random search
        random_search = RandomizedSearchCV(
            model,
            param_distributions,
            n_iter=self.config['n_iterations'],
            scoring=self.config['scoring_metric'],
            cv=self.config['cv_folds'],
            n_jobs=-1,
            verbose=1,
            random_state=42
        )
        
        # Perform search
        random_search.fit(X, y)
        
        return {
            'best_params': random_search.best_params_,
            'best_score': random_search.best_score_,
            'cv_results': random_search.cv_results_,
            'timestamp': datetime.now().isoformat()
        }

    def _get_parameter_grid(self, model: Any) -> Dict[str, List[Any]]:
        """Get parameter grid for grid search"""
        if hasattr(model, 'get_params'):
            params = model.get_params()
            grid = {}
            
            for param, value in params.items():
                if isinstance(value, (int, float)):
                    grid[param] = [value * 0.5, value, value * 2]
                elif isinstance(value, str):
                    grid[param] = [value]
            
            return grid
        return {}

    def _get_parameter_distributions(self, model: Any) -> Dict[str, Any]:
        """Get parameter distributions for random search"""
        if hasattr(model, 'get_params'):
            params = model.get_params()
            distributions = {}
            
            for param, value in params.items():
                if isinstance(value, int):
                    distributions[param] = randint(value // 2, value * 2)
                elif isinstance(value, float):
                    distributions[param] = uniform(value * 0.5, value * 1.5)
                elif isinstance(value, str):
                    distributions[param] = [value]
            
            return distributions
        return {}

    def optimize_model_pipeline(self, pipeline: Any, 
                              data: pd.DataFrame, 
                              target: str) -> Dict[str, Any]:
        """Optimize entire pipeline"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid for pipeline
        param_grid = self._get_pipeline_parameter_grid(pipeline)
        
        # Create grid search
        grid_search = GridSearchCV(
            pipeline,
            param_grid,
            scoring=self.config['scoring_metric'],
            cv=self.config['cv_folds'],
            n_jobs=-1,
            verbose=1
        )
        
        # Perform search
        grid_search.fit(X, y)
        
        return {
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'cv_results': grid_search.cv_results_,
            'timestamp': datetime.now().isoformat()
        }

    def _get_pipeline_parameter_grid(self, pipeline: Any) -> Dict[str, List[Any]]:
        """Get parameter grid for pipeline optimization"""
        grid = {}
        
        for step_name, step in pipeline.named_steps.items():
            if hasattr(step, 'get_params'):
                params = step.get_params()
                
                for param, value in params.items():
                    if isinstance(value, (int, float)):
                        grid[f"{step_name}__{param}"] = [
                            value * 0.5, value, value * 2
                        ]
                    elif isinstance(value, str):
                        grid[f"{step_name}__{param}"] = [value]
        
        return grid

    def create_ensemble_model(self, models: List[Any], 
                            data: pd.DataFrame, 
                            target: str) -> Dict[str, Any]:
        """Create ensemble model"""
        from sklearn.ensemble import VotingClassifier
        
        # Optimize each model
        optimized_models = []
        
        for model in models:
            optimized = self.optimize_model(model, data, target)
            optimized_models.append((
                model.__class__.__name__,
                model.set_params(**optimized['best_params'])
            ))
        
        # Create ensemble
        ensemble = VotingClassifier(
            estimators=optimized_models,
            voting='soft'
        )
        
        # Train ensemble
        X = data.drop(columns=[target])
        y = data[target]
        ensemble.fit(X, y)
        
        return {
            'ensemble': ensemble,
            'optimized_models': optimized_models,
            'timestamp': datetime.now().isoformat()
        }

    def optimize_feature_selection(self, model: Any, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Optimize feature selection"""
        from sklearn.feature_selection import SelectKBest, f_classif
        
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Create feature selector
        selector = SelectKBest(f_classif, k='all')
        selector.fit(X, y)
        
        # Get feature scores
        scores = selector.scores_
        
        # Select top features
        top_features = X.columns[np.argsort(scores)[-self.config['n_features']:]]
        
        # Optimize model with selected features
        optimized = self.optimize_model(
            model,
            X[top_features],
            y
        )
        
        return {
            'top_features': top_features.tolist(),
            'feature_scores': dict(zip(X.columns, scores)),
            'optimized_model': optimized,
            'timestamp': datetime.now().isoformat()
        }

    def create_hyperparameter_sweep(self, model: Any, 
                                  data: pd.DataFrame, 
                                  target: str) -> Dict[str, Any]:
        """Create hyperparameter sweep"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Get parameter grid
        param_grid = self._get_parameter_grid(model)
        
        # Store results
        results = []
        
        # Perform sweep
        for params in self._generate_param_combinations(param_grid):
            # Set parameters
            model.set_params(**params)
            
            # Evaluate model
            metrics = self.validator.validate_model(
                model,
                data,
                target
            )
            
            results.append({
                'params': params,
                'metrics': metrics,
                'timestamp': datetime.now().isoformat()
            })
        
        return {
            'results': results,
            'timestamp': datetime.now().isoformat()
        }

    def _generate_param_combinations(self, param_grid: Dict[str, List[Any]]) -> List[Dict[str, Any]]:
        """Generate parameter combinations"""
        from itertools import product
        
        keys = param_grid.keys()
        values = param_grid.values()
        
        combinations = []
        
        for combination in product(*values):
            combinations.append(dict(zip(keys, combination)))
        
        return combinations

    def create_optimization_report(self, model: Any, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Create comprehensive optimization report"""
        # Perform optimization
        grid_search = self._grid_search(model, data, target)
        random_search = self._random_search(model, data, target)
        
        # Validate optimized models
        grid_model = model.set_params(**grid_search['best_params'])
        random_model = model.set_params(**random_search['best_params'])
        
        grid_validation = self.validator.validate_model(
            grid_model,
            data,
            target
        )
        
        random_validation = self.validator.validate_model(
            random_model,
            data,
            target
        )
        
        return {
            'grid_search': {
                'results': grid_search,
                'validation': grid_validation
            },
            'random_search': {
                'results': random_search,
                'validation': random_validation
            },
            'timestamp': datetime.now().isoformat()
        }
