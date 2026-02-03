import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LinearRegression
from sklearn.tree import DecisionTreeRegressor
from sklearn.ensemble import RandomForestRegressor
from econml.dml import DML
from econml.dr import DRIV
from econml.metalearners import TLearner, SLearner, XLearner
from econml.dowhy import CausalModel
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class CausalInferenceModel(BaseModel):
    """Base class for causal inference models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'dml'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        
    def create_model(self, 
                    treatment_model: str = 'linear',
                    outcome_model: str = 'linear') -> Any:
        """Create causal inference model"""
        if self.model_type == 'dml':
            # Create treatment and outcome models
            if treatment_model == 'linear':
                treatment_model = LinearRegression()
            elif treatment_model == 'tree':
                treatment_model = DecisionTreeRegressor()
            elif treatment_model == 'forest':
                treatment_model = RandomForestRegressor()
            
            if outcome_model == 'linear':
                outcome_model = LinearRegression()
            elif outcome_model == 'tree':
                outcome_model = DecisionTreeRegressor()
            elif outcome_model == 'forest':
                outcome_model = RandomForestRegressor()
            
            return DML(
                model_y=outcome_model,
                model_t=treatment_model,
                model_final=LinearRegression()
            )
        elif self.model_type == 'driv':
            return DRIV(
                model_y=RandomForestRegressor(),
                model_t=RandomForestRegressor(),
                model_final=LinearRegression()
            )
        else:  # metalearner
            if self.model_type == 'tlearner':
                return TLearner(
                    models=RandomForestRegressor()
                )
            elif self.model_type == 'slearner':
                return SLearner(
                    outcome_learner=RandomForestRegressor()
                )
            else:  # xlearner
                return XLearner(
                    models=RandomForestRegressor(),
                    cate_models=RandomForestRegressor()
                )
        
    def train(self, 
             X: pd.DataFrame, 
             treatment: pd.Series,
             y: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             treatment_val: Optional[pd.Series] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train causal inference model"""
        # Scale features
        X = self.scaler.fit_transform(X)
        
        # Create model
        self.model = self.create_model(
            treatment_model=self.config['treatment_model'],
            outcome_model=self.config['outcome_model']
        )
        
        # Train model
        self.model.fit(
            Y=y,
            T=treatment,
            X=X,
            W=None
        )
        
        # Calculate metrics
        train_metrics = self.evaluate(X, treatment, y)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None:
            val_metrics = self.evaluate(X_val, treatment_val, y_val)
        
        # Store metrics
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, X: pd.DataFrame, treatment: pd.Series) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        return self.model.effect(X, T0=0, T1=1)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        return self.model.effect(X, T0=0, T1=1)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                treatment: pd.Series,
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate causal inference model"""
        X = self.scaler.transform(X)
        
        # Calculate causal effects
        causal_effects = self.model.effect(X, T0=0, T1=1)
        
        # Calculate metrics
        return {
            'ate': np.mean(causal_effects),
            'ate_se': self.model.effect_inference(X, T0=0, T1=1).stderr_mean,
            'r2': self.model.score(X, treatment, y)
        }
        
    def calculate_causal_effects(self, 
                               X: pd.DataFrame,
                               treatment: pd.Series,
                               y: pd.Series) -> Dict[str, Any]:
        """Calculate causal effects"""
        X = self.scaler.transform(X)
        
        # Calculate average treatment effect
        ate = self.model.effect(X, T0=0, T1=1)
        
        # Calculate conditional average treatment effect
        cate = self.model.effect(X, T0=0, T1=1)
        
        # Calculate standard errors
        ate_se = self.model.effect_inference(X, T0=0, T1=1).stderr_mean
        cate_se = self.model.effect_inference(X, T0=0, T1=1).stderr
        
        return {
            'ate': ate,
            'ate_se': ate_se,
            'cate': cate,
            'cate_se': cate_se
        }
        
    def visualize_causal_effects(self, 
                               X: pd.DataFrame,
                               treatment: pd.Series,
                               y: pd.Series,
                               output_path: str = None) -> None:
        """Visualize causal effects"""
        X = self.scaler.transform(X)
        
        # Calculate causal effects
        effects = self.calculate_causal_effects(X, treatment, y)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot ATE
        plt.axhline(y=effects['ate'], color='r', linestyle='--', label='ATE')
        
        # Plot CATE
        plt.plot(effects['cate'], label='CATE')
        
        # Add confidence intervals
        plt.fill_between(
            range(len(effects['cate'])),
            effects['cate'] - effects['cate_se'],
            effects['cate'] + effects['cate_se'],
            alpha=0.2
        )
        
        plt.title('Causal Effects')
        plt.xlabel('Sample')
        plt.ylabel('Effect Size')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def do_what_if_analysis(self, 
                           X: pd.DataFrame,
                           treatment: pd.Series,
                           y: pd.Series,
                           treatment_values: List[float]) -> Dict[str, Any]:
        """Perform what-if analysis"""
        X = self.scaler.transform(X)
        
        results = {}
        for value in treatment_values:
            # Calculate counterfactual outcomes
            counterfactual = self.model.const_marginal_effect(X, T0=0, T1=value)
            
            # Calculate metrics
            metrics = {
                'mean': np.mean(counterfactual),
                'std': np.std(counterfactual),
                'min': np.min(counterfactual),
                'max': np.max(counterfactual)
            }
            
            results[value] = metrics
        
        return results
        
    def create_causal_graph(self, 
                           X: pd.DataFrame,
                           treatment: pd.Series,
                           y: pd.Series,
                           output_path: str = None) -> None:
        """Create causal graph"""
        # Create causal model
        causal_model = CausalModel(
            data=pd.concat([X, treatment, y], axis=1),
            treatment=treatment.name,
            outcome=y.name,
            common_causes=X.columns.tolist()
        )
        
        # Create causal graph
        causal_graph = causal_model.view_model()
        
        if output_path:
            causal_graph.savefig(output_path)
        else:
            causal_graph.show()
