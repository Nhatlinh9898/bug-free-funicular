import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import GridSearchCV, RandomizedSearchCV
from scipy.stats import uniform, randint
from bayes_opt import BayesianOptimization
from hyperopt import fmin, tpe, hp, Trials, STATUS_OK
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelOptimizationDataset(Dataset):
    """Dataset for model optimization"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelOptimizationModel(BaseModel):
    """Base class for model optimization"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'classification'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        self.optimization_history = []
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int,
                    params: Dict[str, Any]) -> nn.Module:
        """Create optimized model"""
        return nn.Sequential(
            nn.Linear(input_dim, params['hidden_size']),
            nn.ReLU(),
            nn.Dropout(params['dropout']),
            nn.Linear(params['hidden_size'], params['hidden_size'] // 2),
            nn.ReLU(),
            nn.Dropout(params['dropout']),
            nn.Linear(params['hidden_size'] // 2, output_dim)
        )
        
    def create_optimizer(self, 
                        model: nn.Module,
                        params: Dict[str, Any]) -> optim.Optimizer:
        """Create optimizer"""
        if params['optimizer'] == 'adam':
            return optim.Adam(
                model.parameters(),
                lr=params['learning_rate'],
                weight_decay=params['weight_decay']
            )
        elif params['optimizer'] == 'sgd':
            return optim.SGD(
                model.parameters(),
                lr=params['learning_rate'],
                momentum=params['momentum'],
                weight_decay=params['weight_decay']
            )
        else:  # rmsprop
            return optim.RMSprop(
                model.parameters(),
                lr=params['learning_rate'],
                weight_decay=params['weight_decay']
            )
        
    def create_scheduler(self, 
                        optimizer: optim.Optimizer,
                        params: Dict[str, Any]) -> optim.lr_scheduler._LRScheduler:
        """Create learning rate scheduler"""
        if params['scheduler'] == 'step':
            return optim.lr_scheduler.StepLR(
                optimizer,
                step_size=params['step_size'],
                gamma=params['gamma']
            )
        elif params['scheduler'] == 'reduce':
            return optim.lr_scheduler.ReduceLROnPlateau(
                optimizer,
                mode='min',
                factor=params['factor'],
                patience=params['patience']
            )
        else:  # cosine
            return optim.lr_scheduler.CosineAnnealingLR(
                optimizer,
                T_max=params['T_max']
            )
        
    def optimize_hyperparameters(self, 
                                X: pd.DataFrame, 
                                y: pd.Series,
                                method: str = 'bayesian') -> Dict[str, Any]:
        """Optimize hyperparameters"""
        if method == 'grid':
            return self.grid_search(X, y)
        elif method == 'random':
            return self.random_search(X, y)
        elif method == 'bayesian':
            return self.bayesian_optimization(X, y)
        else:  # hyperopt
            return self.hyperopt_optimization(X, y)
        
    def grid_search(self, X: pd.DataFrame, y: pd.Series) -> Dict[str, Any]:
        """Perform grid search"""
        # Define parameter grid
        param_grid = {
            'hidden_size': [128, 256, 512],
            'dropout': [0.1, 0.2, 0.3],
            'learning_rate': [1e-3, 1e-4, 1e-5],
            'optimizer': ['adam', 'sgd', 'rmsprop'],
            'weight_decay': [0, 1e-5, 1e-4]
        }
        
        # Create model wrapper
        model = self.create_model(X.shape[1], len(np.unique(y)))
        
        # Perform grid search
        grid_search = GridSearchCV(
            model,
            param_grid,
            cv=self.config['cv_folds'],
            scoring=self.config['scoring'],
            n_jobs=self.config['n_jobs']
        )
        
        # Fit grid search
        grid_search.fit(X, y)
        
        return {
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'all_results': grid_search.cv_results_
        }
        
    def random_search(self, X: pd.DataFrame, y: pd.Series) -> Dict[str, Any]:
        """Perform random search"""
        # Define parameter distributions
        param_distributions = {
            'hidden_size': randint(128, 512),
            'dropout': uniform(0.1, 0.3),
            'learning_rate': uniform(1e-5, 1e-3),
            'optimizer': ['adam', 'sgd', 'rmsprop'],
            'weight_decay': uniform(0, 1e-4)
        }
        
        # Create model wrapper
        model = self.create_model(X.shape[1], len(np.unique(y)))
        
        # Perform random search
        random_search = RandomizedSearchCV(
            model,
            param_distributions,
            n_iter=self.config['n_iter'],
            cv=self.config['cv_folds'],
            scoring=self.config['scoring'],
            n_jobs=self.config['n_jobs']
        )
        
        # Fit random search
        random_search.fit(X, y)
        
        return {
            'best_params': random_search.best_params_,
            'best_score': random_search.best_score_,
            'all_results': random_search.cv_results_
        }
        
    def bayesian_optimization(self, X: pd.DataFrame, y: pd.Series) -> Dict[str, Any]:
        """Perform Bayesian optimization"""
        # Define parameter bounds
        pbounds = {
            'hidden_size': (128, 512),
            'dropout': (0.1, 0.3),
            'learning_rate': (1e-5, 1e-3),
            'weight_decay': (0, 1e-4)
        }
        
        # Create optimizer
        optimizer = BayesianOptimization(
            f=self.optimize_function,
            pbounds=pbounds,
            random_state=42
        )
        
        # Perform optimization
        optimizer.maximize(
            init_points=self.config['init_points'],
            n_iter=self.config['n_iter']
        )
        
        return {
            'best_params': optimizer.max['params'],
            'best_score': optimizer.max['target'],
            'all_results': optimizer.res
        }
        
    def optimize_function(self, **params) -> float:
        """Optimization function for Bayesian optimization"""
        # Create model with current parameters
        model = self.create_model(
            self.config['input_dim'],
            self.config['output_dim'],
            params
        )
        
        # Create optimizer
        optimizer = self.create_optimizer(model, params)
        
        # Create scheduler
        scheduler = self.create_scheduler(optimizer, params)
        
        # Train model
        train_loss = self.train_model(model, optimizer, scheduler)
        
        # Evaluate model
        val_score = self.evaluate_model(model)
        
        # Store optimization history
        self.optimization_history.append({
            'params': params,
            'train_loss': train_loss,
            'val_score': val_score
        })
        
        return val_score
        
    def hyperopt_optimization(self, X: pd.DataFrame, y: pd.Series) -> Dict[str, Any]:
        """Perform Hyperopt optimization"""
        # Define search space
        space = {
            'hidden_size': hp.choice('hidden_size', [128, 256, 512]),
            'dropout': hp.uniform('dropout', 0.1, 0.3),
            'learning_rate': hp.loguniform('learning_rate', -5, -3),
            'optimizer': hp.choice('optimizer', ['adam', 'sgd', 'rmsprop']),
            'weight_decay': hp.loguniform('weight_decay', -10, -4)
        }
        
        # Create trials object
        trials = Trials()
        
        # Perform optimization
        best = fmin(
            fn=self.hyperopt_objective,
            space=space,
            algo=tpe.suggest,
            max_evals=self.config['max_evals'],
            trials=trials
        )
        
        return {
            'best_params': best,
            'best_score': -trials.best_trial['result']['loss'],
            'all_results': trials.results
        }
        
    def hyperopt_objective(self, params) -> Dict[str, Any]:
        """Objective function for Hyperopt"""
        # Create model with current parameters
        model = self.create_model(
            self.config['input_dim'],
            self.config['output_dim'],
            params
        )
        
        # Create optimizer
        optimizer = self.create_optimizer(model, params)
        
        # Create scheduler
        scheduler = self.create_scheduler(optimizer, params)
        
        # Train model
        train_loss = self.train_model(model, optimizer, scheduler)
        
        # Evaluate model
        val_score = self.evaluate_model(model)
        
        return {
            'loss': -val_score,
            'status': STATUS_OK,
            'params': params,
            'train_loss': train_loss
        }
        
    def train_model(self, 
                   model: nn.Module,
                   optimizer: optim.Optimizer,
                   scheduler: optim.lr_scheduler._LRScheduler) -> float:
        """Train model"""
        # Create dataset
        train_dataset = ModelOptimizationDataset(
            self.scaler.transform(X_train),
            y_train
        )
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Training loop
        for epoch in range(self.config['epochs']):
            model.train()
            
            for X_batch, y_batch in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = model(X_batch)
                loss = nn.CrossEntropyLoss()(outputs, y_batch)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
                
            # Update learning rate
            scheduler.step()
            
        return loss.item()
        
    def evaluate_model(self, model: nn.Module) -> float:
        """Evaluate model"""
        model.eval()
        
        # Create dataset
        val_dataset = ModelOptimizationDataset(
            self.scaler.transform(X_val),
            y_val
        )
        val_loader = DataLoader(
            val_dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in val_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                outputs = model(X_batch)
                _, preds = outputs.max(1)
                
                all_preds.extend(preds.cpu().numpy())
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate score
        score = accuracy_score(all_labels, all_preds)
        
        return score
        
    def visualize_optimization(self, 
                             optimization_history: List[Dict[str, Any]],
                             output_path: str = None) -> None:
        """Visualize optimization results"""
        # Create plot
        plt.figure(figsize=(15, 10))
        
        # Plot validation scores
        plt.subplot(2, 2, 1)
        scores = [h['val_score'] for h in optimization_history]
        plt.plot(range(len(scores)), scores)
        plt.title('Validation Score Over Time')
        plt.xlabel('Iteration')
        plt.ylabel('Score')
        
        # Plot training loss
        plt.subplot(2, 2, 2)
        losses = [h['train_loss'] for h in optimization_history]
        plt.plot(range(len(losses)), losses)
        plt.title('Training Loss Over Time')
        plt.xlabel('Iteration')
        plt.ylabel('Loss')
        
        # Plot parameter distributions
        plt.subplot(2, 2, 3)
        for param in optimization_history[0]['params'].keys():
            param_values = [h['params'][param] for h in optimization_history]
            plt.hist(param_values, alpha=0.5, label=param)
        plt.title('Parameter Distributions')
        plt.xlabel('Value')
        plt.ylabel('Frequency')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def generate_optimization_report(self, 
                                   optimization_results: Dict[str, Any]) -> str:
        """Generate optimization report"""
        report = f"""
        Model Optimization Report
        =======================
        Timestamp: {datetime.now().isoformat()}
        
        Model Type: {self.model_type}
        Dataset Type: {self.dataset_type}
        Version: {self.version}
        
        Optimization Method: {self.config['optimization_method']}
        
        Best Parameters:
        ---------------
        """
        
        for param, value in optimization_results['best_params'].items():
            report += f"{param}: {value}\n"
            
        report += f"\nBest Score: {optimization_results['best_score']:.4f}\n"
        
        return report
