import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from captum.attr import IntegratedGradients, Saliency, DeepLift, Lime
from lime.lime_tabular import LimeTabularExplainer
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ExplainabilityDataset(Dataset):
    """Dataset for model explainability"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelExplainabilityModel(BaseModel):
    """Base class for model explainability"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'ig'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_model(self, 
                    input_dim: int,
                    output_dim: int) -> nn.Module:
        """Create model to be explained"""
        return nn.Sequential(
            nn.Linear(input_dim, 128),
            nn.ReLU(),
            nn.Linear(128, 64),
            nn.ReLU(),
            nn.Linear(64, output_dim)
        )
        
    def create_explainer(self, 
                        model: nn.Module,
                        X_train: pd.DataFrame) -> Any:
        """Create explainability method"""
        if self.model_type == 'ig':
            return IntegratedGradients(model)
        elif self.model_type == 'saliency':
            return Saliency(model)
        elif self.model_type == 'deeplift':
            return DeepLift(model)
        else:  # lime
            return LimeTabularExplainer(
                X_train.values,
                feature_names=X_train.columns.tolist(),
                class_names=self.config['class_names'],
                mode=self.config['mode']
            )
        
    def explain_instance(self, 
                       instance: pd.Series,
                       explainer: Any,
                       method: str = 'ig') -> Dict[str, Any]:
        """Explain a single instance"""
        if method == 'ig':
            # Integrated Gradients
            attributions = explainer.attribute(
                torch.FloatTensor(instance.values).unsqueeze(0),
                target=self.config['target_class']
            )
            
            return {
                'attributions': attributions.squeeze().numpy(),
                'method': 'Integrated Gradients'
            }
        elif method == 'saliency':
            # Saliency
            attributions = explainer.attribute(
                torch.FloatTensor(instance.values).unsqueeze(0)
            )
            
            return {
                'attributions': attributions.squeeze().numpy(),
                'method': 'Saliency'
            }
        elif method == 'deeplift':
            # DeepLift
            attributions = explainer.attribute(
                torch.FloatTensor(instance.values).unsqueeze(0),
                baselines=torch.zeros_like(instance.values).unsqueeze(0)
            )
            
            return {
                'attributions': attributions.squeeze().numpy(),
                'method': 'DeepLift'
            }
        else:  # lime
            # LIME
            explanation = explainer.explain_instance(
                instance.values,
                self.model.predict_proba,
                num_features=len(instance)
            )
            
            return {
                'explanation': explanation,
                'method': 'LIME'
            }
        
    def explain_dataset(self, 
                       X: pd.DataFrame,
                       explainer: Any,
                       method: str = 'ig') -> Dict[str, Any]:
        """Explain entire dataset"""
        explanations = []
        
        for _, instance in X.iterrows():
            explanation = self.explain_instance(instance, explainer, method)
            explanations.append(explanation)
            
        return {
            'explanations': explanations,
            'method': method,
            'feature_importance': self.calculate_feature_importance(explanations)
        }
        
    def calculate_feature_importance(self, 
                                    explanations: List[Dict[str, Any]]) -> Dict[str, float]:
        """Calculate feature importance"""
        feature_importance = {}
        
        for explanation in explanations:
            if explanation['method'] in ['ig', 'saliency', 'deeplift']:
                attributions = explanation['attributions']
                for feature_idx, importance in enumerate(attributions):
                    feature_name = X.columns[feature_idx]
                    if feature_name not in feature_importance:
                        feature_importance[feature_name] = []
                    feature_importance[feature_name].append(abs(importance))
            else:  # lime
                for feature_name, importance in explanation['explanation'].as_list():
                    if feature_name not in feature_importance:
                        feature_importance[feature_name] = []
                    feature_importance[feature_name].append(abs(importance))
        
        # Calculate average importance
        for feature_name in feature_importance:
            feature_importance[feature_name] = np.mean(feature_importance[feature_name])
        
        # Sort by importance
        feature_importance = dict(
            sorted(feature_importance.items(), key=lambda item: item[1], reverse=True)
        )
        
        return feature_importance
        
    def visualize_explanation(self, 
                            explanation: Dict[str, Any],
                            instance: pd.Series,
                            output_path: str = None) -> None:
        """Visualize explanation"""
        if explanation['method'] in ['ig', 'saliency', 'deeplift']:
            # Create bar plot
            plt.figure(figsize=(10, 6))
            
            # Sort features by importance
            sorted_features = sorted(
                zip(instance.index, explanation['attributions']),
                key=lambda x: abs(x[1]),
                reverse=True
            )
            
            # Get top features
            top_features = sorted_features[:self.config['top_features']]
            feature_names = [f[0] for f in top_features]
            feature_importance = [f[1] for f in top_features]
            
            # Create bar plot
            plt.barh(feature_names, feature_importance)
            plt.title('Feature Importance')
            plt.xlabel('Importance')
            plt.ylabel('Features')
            
        else:  # lime
            # Create LIME plot
            explanation['explanation'].show_in_notebook()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def evaluate_explanation(self, 
                           explanations: List[Dict[str, Any]],
                           X: pd.DataFrame,
                           y: pd.Series) -> Dict[str, Any]:
        """Evaluate explanation quality"""
        # Calculate feature importance stability
        feature_importance = self.calculate_feature_importance(explanations)
        
        # Calculate explanation consistency
        consistency = self.calculate_consistency(explanations)
        
        # Calculate feature importance correlation with target
        correlation = self.calculate_correlation(feature_importance, X, y)
        
        return {
            'feature_importance': feature_importance,
            'consistency': consistency,
            'correlation': correlation
        }
        
    def calculate_consistency(self, 
                            explanations: List[Dict[str, Any]]) -> float:
        """Calculate explanation consistency"""
        if len(explanations) < 2:
            return 1.0
            
        consistencies = []
        
        for i in range(len(explanations) - 1):
            for j in range(i + 1, len(explanations)):
                if explanations[i]['method'] in ['ig', 'saliency', 'deeplift']:
                    corr = np.corrcoef(
                        explanations[i]['attributions'],
                        explanations[j]['attributions']
                    )[0, 1]
                    consistencies.append(abs(corr))
                else:  # lime
                    # Calculate Jaccard similarity
                    set1 = set(explanations[i]['explanation'].as_list())
                    set2 = set(explanations[j]['explanation'].as_list())
                    jaccard = len(set1.intersection(set2)) / len(set1.union(set2))
                    consistencies.append(jaccard)
        
        return np.mean(consistencies)
        
    def calculate_correlation(self, 
                            feature_importance: Dict[str, float],
                            X: pd.DataFrame,
                            y: pd.Series) -> Dict[str, float]:
        """Calculate correlation between feature importance and target"""
        correlations = {}
        
        for feature_name in feature_importance:
            feature_values = X[feature_name].values
            corr = np.corrcoef(feature_values, y)[0, 1]
            correlations[feature_name] = abs(corr)
        
        return correlations
