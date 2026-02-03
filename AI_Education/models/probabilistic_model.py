import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.distributions as dist
from pyro import poutine
from pyro.infer import MCMC, NUTS
from pyro.infer import SVI, Trace_ELBO
from pyro.optim import Adam
from pyro.nn import PyroModule, PyroSample
from pyro.distributions import Normal, Categorical
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ProbabilisticModule(PyroModule):
    """Pyro module for probabilistic models"""
    def __init__(self, 
                input_dim: int,
                hidden_dim: int,
                output_dim: int):
        super().__init__()
        self.linear1 = PyroModule[nn.Linear](input_dim, hidden_dim)
        self.linear1.weight = PyroSample(
            dist.Normal(0., 1.).expand([hidden_dim, input_dim]).to_event(2)
        )
        self.linear1.bias = PyroSample(
            dist.Normal(0., 1.).expand([hidden_dim]).to_event(1)
        )
        
        self.linear2 = PyroModule[nn.Linear](hidden_dim, output_dim)
        self.linear2.weight = PyroSample(
            dist.Normal(0., 1.).expand([output_dim, hidden_dim]).to_event(2)
        )
        self.linear2.bias = PyroSample(
            dist.Normal(0., 1.).expand([output_dim]).to_event(1)
        )
        
    def forward(self, x, y=None):
        x = F.relu(self.linear1(x))
        x = self.linear2(x)
        mean = x.squeeze(-1)
        sigma = pyro.sample("sigma", dist.Uniform(0., 10.))
        with pyro.plate("data", x.shape[0]):
            obs = pyro.sample("obs", dist.Normal(mean, sigma), obs=y)
        return mean

class ProbabilisticModel(BaseModel):
    """Base class for probabilistic models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'bayesian'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        
    def create_model(self, input_dim: int, output_dim: int) -> PyroModule:
        """Create probabilistic model"""
        if self.model_type == 'bayesian':
            return ProbabilisticModule(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        else:  # variational
            return VariationalModule(
                input_dim=input_dim,
                hidden_dim=self.config['hidden_dim'],
                output_dim=output_dim
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train probabilistic model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_model(X_train.shape[1], 1)
        
        # Convert to tensors
        X_train = torch.tensor(X_train, dtype=torch.float)
        y_train = torch.tensor(y_train.values, dtype=torch.float)
        
        # Training loop
        training_history = []
        
        if self.model_type == 'bayesian':
            # MCMC sampling
            nuts_kernel = NUTS(self.model)
            mcmc = MCMC(nuts_kernel, num_samples=self.config['num_samples'])
            mcmc.run(X_train, y_train)
            
            # Get posterior samples
            posterior = mcmc.get_samples()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None:
                val_metrics = self.evaluate(X_val, y_val)
            
            training_history.append({
                'posterior_samples': posterior,
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
        else:  # variational
            # SVI optimization
            pyro.clear_param_store()
            
            def guide(x, y):
                w_loc = pyro.param('w_loc', torch.randn_like(self.model.linear1.weight))
                w_scale = pyro.param('w_scale', torch.ones_like(self.model.linear1.weight),
                                   constraint=dist.constraints.positive)
                b_loc = pyro.param('b_loc', torch.randn_like(self.model.linear1.bias))
                b_scale = pyro.param('b_scale', torch.ones_like(self.model.linear1.bias),
                                   constraint=dist.constraints.positive)
                
                with pyro.plate("data", x.shape[0]):
                    pyro.sample("w", dist.Normal(w_loc, w_scale))
                    pyro.sample("b", dist.Normal(b_loc, b_scale))
            
            optimizer = Adam({"lr": self.config['learning_rate']})
            svi = SVI(self.model, guide, optimizer, loss=Trace_ELBO())
            
            for step in range(self.config['epochs']):
                loss = svi.step(X_train, y_train)
                
                # Calculate metrics
                train_metrics = self.evaluate(X_train, y_train)
                
                # Calculate validation metrics if validation data is provided
                val_metrics = None
                if X_val is not None:
                    val_metrics = self.evaluate(X_val, y_val)
                
                training_history.append({
                    'step': step,
                    'loss': loss,
                    'train_metrics': train_metrics,
                    'validation_metrics': val_metrics
                })
                
                # Print progress
                if step % 10 == 0:
                    print(f"Step {step}: Loss = {loss:.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        X = torch.tensor(X, dtype=torch.float)
        
        if self.model_type == 'bayesian':
            # Use posterior predictive
            predictive = poutine.condition(self.model, self.training_history[-1]['posterior_samples'])
            predictions = []
            for _ in range(self.config['num_samples']):
                predictions.append(predictive(X).detach().numpy())
            return np.mean(predictions, axis=0)
        else:  # variational
            # Use guide parameters
            w_loc = pyro.param('w_loc')
            b_loc = pyro.param('b_loc')
            
            # Forward pass
            with torch.no_grad():
                predictions = self.model.linear1(X)
                predictions = F.relu(predictions)
                predictions = self.model.linear2(predictions)
            return predictions.numpy()
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        X = torch.tensor(X, dtype=torch.float)
        
        if self.model_type == 'bayesian':
            # Use posterior predictive
            predictive = poutine.condition(self.model, self.training_history[-1]['posterior_samples'])
            predictions = []
            for _ in range(self.config['num_samples']):
                predictions.append(predictive(X).detach().numpy())
            return np.std(predictions, axis=0)
        else:  # variational
            # Use guide parameters
            w_scale = pyro.param('w_scale')
            b_scale = pyro.param('b_scale')
            
            # Calculate uncertainty
            with torch.no_grad():
                predictions = self.model.linear1(X)
                predictions = F.relu(predictions)
                predictions = self.model.linear2(predictions)
                uncertainty = torch.sqrt(torch.sum(w_scale**2, dim=1))
            return uncertainty.numpy()
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate probabilistic model"""
        y_pred = self.predict(X)
        
        if self.model_type == 'bayesian':
            # Calculate uncertainty metrics
            y_prob = self.predict_proba(X)
            
            return {
                'mse': mean_squared_error(y, y_pred),
                'mae': mean_absolute_error(y, y_pred),
                'uncertainty': y_prob.mean(),
                'coverage': self.calculate_coverage(y, y_pred, y_prob)
            }
        else:  # variational
            return {
                'mse': mean_squared_error(y, y_pred),
                'mae': mean_absolute_error(y, y_pred),
                'uncertainty': self.predict_proba(X).mean()
            }
        
    def calculate_coverage(self, 
                         y_true: np.ndarray,
                         y_pred: np.ndarray,
                         y_prob: np.ndarray) -> float:
        """Calculate prediction coverage"""
        # Calculate prediction intervals
        lower = y_pred - self.config['coverage_alpha'] * y_prob
        upper = y_pred + self.config['coverage_alpha'] * y_prob
        
        # Calculate coverage
        coverage = np.mean((y_true >= lower) & (y_true <= upper))
        return coverage
        
    def visualize_posterior(self, 
                           output_path: str = None) -> None:
        """Visualize posterior distribution"""
        if self.model_type != 'bayesian':
            raise ValueError("Posterior visualization is only available for Bayesian models")
            
        # Get posterior samples
        posterior = self.training_history[-1]['posterior_samples']
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot posterior distributions
        for param, samples in posterior.items():
            plt.hist(samples.numpy().flatten(),
                    bins=50,
                    alpha=0.5,
                    label=param)
        
        plt.title('Posterior Distribution')
        plt.xlabel('Parameter Value')
        plt.ylabel('Frequency')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
