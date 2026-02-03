import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler, OneHotEncoder
from sklearn.compose import ColumnTransformer
from sklearn.impute import SimpleImputer
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
from sklearn.svm import SVC, SVR
from sklearn.linear_model import LogisticRegression, LinearRegression
from sklearn.neighbors import KNeighborsClassifier, KNeighborsRegressor
from sklearn.neural_network import MLPClassifier, MLPRegressor
from sklearn.tree import DecisionTreeClassifier, DecisionTreeRegressor
from sklearn.model_selection import GridSearchCV
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class AutoMLDataset(Dataset):
    """Dataset for AutoML"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class AutoMLModel(BaseModel):
    """Base class for AutoML models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'ensemble'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_preprocessor(self, X: pd.DataFrame) -> ColumnTransformer:
        """Create data preprocessing pipeline"""
        # Identify numeric and categorical columns
        numeric_features = X.select_dtypes(include=['int64', 'float64']).columns
        categorical_features = X.select_dtypes(include=['object', 'category']).columns
        
        # Create preprocessing for numeric data
        numeric_transformer = Pipeline(steps=[
            ('imputer', SimpleImputer(strategy='median')),
            ('scaler', StandardScaler())
        ])
        
        # Create preprocessing for categorical data
        categorical_transformer = Pipeline(steps=[
            ('imputer', SimpleImputer(strategy='most_frequent')),
            ('onehot', OneHotEncoder(handle_unknown='ignore'))
        ])
        
        # Create preprocessor
        preprocessor = ColumnTransformer(
            transformers=[
                ('num', numeric_transformer, numeric_features),
                ('cat', categorical_transformer, categorical_features)
            ]
        )
        
        return preprocessor
        
    def create_model_pool(self) -> Dict[str, Any]:
        """Create pool of candidate models"""
        if self.model_type == 'classification':
            return {
                'rf': RandomForestClassifier(),
                'svc': SVC(),
                'lr': LogisticRegression(),
                'knn': KNeighborsClassifier(),
                'mlp': MLPClassifier(),
                'dt': DecisionTreeClassifier()
            }
        else:  # regression
            return {
                'rf': RandomForestRegressor(),
                'svr': SVR(),
                'lr': LinearRegression(),
                'knn': KNeighborsRegressor(),
                'mlp': MLPRegressor(),
                'dt': DecisionTreeRegressor()
            }
        
    def create_hyperparameter_grid(self, model_name: str) -> Dict[str, List[Any]]:
        """Create hyperparameter grid for model"""
        if model_name == 'rf':
            return {
                'n_estimators': [50, 100, 200],
                'max_depth': [None, 10, 20, 30],
                'min_samples_split': [2, 5, 10]
            }
        elif model_name == 'svc':
            return {
                'C': [0.1, 1, 10],
                'kernel': ['linear', 'rbf', 'poly']
            }
        elif model_name == 'lr':
            return {
                'C': [0.1, 1, 10],
                'penalty': ['l1', 'l2']
            }
        elif model_name == 'knn':
            return {
                'n_neighbors': [3, 5, 7],
                'weights': ['uniform', 'distance']
            }
        elif model_name == 'mlp':
            return {
                'hidden_layer_sizes': [(100,), (100, 50), (50, 50)],
                'alpha': [0.0001, 0.001, 0.01]
            }
        else:  # dt
            return {
                'max_depth': [None, 10, 20, 30],
                'min_samples_split': [2, 5, 10]
            }
        
    def optimize_model(self, 
                      X: pd.DataFrame,
                      y: pd.Series,
                      model: Any) -> Any:
        """Optimize model using grid search"""
        # Create hyperparameter grid
        param_grid = self.create_hyperparameter_grid(model.__class__.__name__.lower())
        
        # Create grid search
        grid_search = GridSearchCV(
            estimator=model,
            param_grid=param_grid,
            scoring=self.config['scoring_metric'],
            cv=self.config['cv_folds'],
            n_jobs=-1
        )
        
        # Fit grid search
        grid_search.fit(X, y)
        
        return grid_search.best_estimator_
        
    def ensemble_models(self, 
                       models: Dict[str, Any],
                       X: pd.DataFrame,
                       y: pd.Series) -> Any:
        """Create ensemble of models"""
        # Train individual models
        model_predictions = {}
        for name, model in models.items():
            model.fit(X, y)
            model_predictions[name] = model.predict(X)
        
        # Create meta-model
        meta_model = RandomForestClassifier() if self.model_type == 'classification' else RandomForestRegressor()
        
        # Create meta-features
        meta_features = pd.DataFrame(model_predictions)
        
        # Train meta-model
        meta_model.fit(meta_features, y)
        
        return meta_model
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train AutoML model"""
        # Create preprocessor
        preprocessor = self.create_preprocessor(X_train)
        X_train_processed = preprocessor.fit_transform(X_train)
        
        # Create model pool
        model_pool = self.create_model_pool()
        
        # Optimize each model
        optimized_models = {}
        for name, model in model_pool.items():
            optimized_models[name] = self.optimize_model(X_train_processed, y_train, model)
            print(f"Optimized {name}")
        
        # Create ensemble
        self.model = self.ensemble_models(optimized_models, X_train_processed, y_train)
        
        # Calculate metrics
        train_metrics = self.evaluate(X_train, y_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None:
            X_val_processed = preprocessor.transform(X_val)
            val_metrics = self.evaluate(X_val_processed, y_val)
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'best_model': self.model.__class__.__name__
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'best_model': self.model.__class__.__name__
        }
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate AutoML model"""
        # Make predictions
        predictions = self.model.predict(X)
        
        # Calculate metrics
        if self.model_type == 'classification':
            return {
                'accuracy': accuracy_score(y, predictions),
                'precision': precision_score(y, predictions, average='weighted'),
                'recall': recall_score(y, predictions, average='weighted'),
                'f1_score': f1_score(y, predictions, average='weighted')
            }
        else:  # regression
            return {
                'r2': r2_score(y, predictions),
                'mse': mean_squared_error(y, predictions),
                'mae': mean_absolute_error(y, predictions)
            }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        return self.model.predict(X)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        if self.model_type == 'classification':
            return self.model.predict_proba(X)
        else:  # regression
            return self.model.predict(X)
        
    def visualize_model_performance(self, 
                                   X: pd.DataFrame,
                                   y: pd.Series,
                                   output_path: str = None) -> None:
        """Visualize model performance"""
        # Make predictions
        predictions = self.model.predict(X)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        if self.model_type == 'classification':
            # Confusion matrix
            cm = confusion_matrix(y, predictions)
            sns.heatmap(cm, annot=True, fmt='d')
            plt.title('Confusion Matrix')
        else:  # regression
            # Prediction vs actual
            plt.scatter(y, predictions)
            plt.plot([y.min(), y.max()], [y.min(), y.max()], 'k--', lw=2)
            plt.xlabel('Actual')
            plt.ylabel('Predicted')
            plt.title('Prediction vs Actual')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
