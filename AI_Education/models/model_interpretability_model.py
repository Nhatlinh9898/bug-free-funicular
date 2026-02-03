import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from captum.attr import IntegratedGradients, Saliency, DeepLift, Lime
from lime.lime_tabular import LimeTabularExplainer
from shap import Explainer, KernelExplainer
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelInterpretabilityDataset(Dataset):
    """Dataset for model interpretability"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelInterpretabilityModel(BaseModel):
    """Base class for model interpretability"""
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
        self.explainers = {}
        
    def create_explainer(self, 
                        model: nn.Module,
                        X_train: pd.DataFrame,
                        method: str = 'ig') -> Any:
        """Create explainer"""
        if method == 'ig':
            return IntegratedGradients(model)
        elif method == 'saliency':
            return Saliency(model)
        elif method == 'deeplift':
            return DeepLift(model)
        elif method == 'lime':
            return LimeTabularExplainer(
                X_train.values,
                feature_names=X_train.columns.tolist(),
                class_names=self.config['class_names'],
                mode=self.config['mode']
            )
        else:  # shap
            return Explainer(model)
        
    def explain_instance(self, 
                       instance: pd.Series,
                       explainer: Any,
                       method: str = 'ig') -> Dict[str, Any]:
        """Explain a single instance"""
        if method in ['ig', 'saliency', 'deeplift']:
            # Captum-based explanation
            attributions = explainer.attribute(
                torch.FloatTensor(instance.values).unsqueeze(0),
                target=self.config['target_class']
            )
            
            return {
                'attributions': attributions.squeeze().numpy(),
                'method': method,
                'top_features': self.get_top_features(attributions)
            }
        elif method == 'lime':
            # LIME explanation
            explanation = explainer.explain_instance(
                instance.values,
                self.model.predict_proba,
                num_features=len(instance)
            )
            
            return {
                'explanation': explanation,
                'method': method,
                'top_features': self.get_top_features_from_lime(explanation)
            }
        else:  # shap
            # SHAP explanation
            explainer = KernelExplainer(
                self.model.predict_proba,
                X_train.values
            )
            shap_values = explainer.shap_values(
                instance.values.reshape(1, -1)
            )
            
            return {
                'shap_values': shap_values,
                'method': method,
                'top_features': self.get_top_features_from_shap(shap_values)
            }
        
    def explain_dataset(self, 
                       X: pd.DataFrame,
                       y: pd.Series,
                       method: str = 'ig') -> Dict[str, Any]:
        """Explain entire dataset"""
        explanations = []
        feature_importance = {}
        
        # Create explainer
        explainer = self.create_explainer(self.model, X, method)
        
        # Explain each instance
        for _, instance in X.iterrows():
            explanation = self.explain_instance(instance, explainer, method)
            explanations.append(explanation)
            
            # Update feature importance
            for feature, importance in explanation['top_features'].items():
                if feature not in feature_importance:
                    feature_importance[feature] = []
                feature_importance[feature].append(abs(importance))
        
        # Calculate average importance
        for feature in feature_importance:
            feature_importance[feature] = np.mean(feature_importance[feature])
        
        # Sort by importance
        feature_importance = dict(
            sorted(feature_importance.items(), key=lambda x: x[1], reverse=True)
        )
        
        return {
            'explanations': explanations,
            'feature_importance': feature_importance,
            'method': method
        }
        
    def get_top_features(self, attributions: torch.Tensor) -> Dict[str, float]:
        """Get top features from attributions"""
        # Get feature indices and values
        feature_indices = np.argsort(np.abs(attributions))[-self.config['top_features']:]
        feature_values = attributions[feature_indices]
        
        # Create feature dictionary
        top_features = {}
        for idx, value in zip(feature_indices, feature_values):
            feature_name = X.columns[idx]
            top_features[feature_name] = value.item()
        
        return top_features
        
    def get_top_features_from_lime(self, explanation: Any) -> Dict[str, float]:
        """Get top features from LIME explanation"""
        top_features = {}
        for feature, value in explanation.as_list()[:self.config['top_features']]:
            top_features[feature] = value
        
        return top_features
        
    def get_top_features_from_shap(self, shap_values: np.ndarray) -> Dict[str, float]:
        """Get top features from SHAP values"""
        # Get absolute SHAP values
        abs_shap = np.abs(shap_values)
        
        # Get top feature indices
        top_indices = np.argsort(abs_shap)[-self.config['top_features']:]
        
        # Create feature dictionary
        top_features = {}
        for idx in top_indices:
            feature_name = X.columns[idx]
            top_features[feature_name] = shap_values[idx]
        
        return top_features
        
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
                explanation['top_features'].items(),
                key=lambda x: abs(x[1]),
                reverse=True
            )
            
            # Get top features
            feature_names = [f[0] for f in sorted_features]
            feature_importance = [f[1] for f in sorted_features]
            
            # Create bar plot
            plt.barh(feature_names, feature_importance)
            plt.title('Feature Importance')
            plt.xlabel('Importance')
            plt.ylabel('Features')
            
        elif explanation['method'] == 'lime':
            # Create LIME plot
            explanation['explanation'].show_in_notebook()
        else:  # shap
            # Create SHAP plot
            import shap
            shap.initjs()
            shap.force_plot(
                explanation['shap_values'],
                instance.values,
                feature_names=instance.index.tolist()
            )
        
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
        
        # Calculate explanation accuracy
        accuracy = self.calculate_explanation_accuracy(explanations, X, y)
        
        return {
            'feature_importance': feature_importance,
            'consistency': consistency,
            'correlation': correlation,
            'accuracy': accuracy
        }
        
    def calculate_feature_importance(self, 
                                    explanations: List[Dict[str, Any]]) -> Dict[str, float]:
        """Calculate feature importance"""
        feature_importance = {}
        
        for explanation in explanations:
            for feature, importance in explanation['top_features'].items():
                if feature not in feature_importance:
                    feature_importance[feature] = []
                feature_importance[feature].append(abs(importance))
        
        # Calculate average importance
        for feature in feature_importance:
            feature_importance[feature] = np.mean(feature_importance[feature])
        
        # Sort by importance
        feature_importance = dict(
            sorted(feature_importance.items(), key=lambda x: x[1], reverse=True)
        )
        
        return feature_importance
        
    def calculate_consistency(self, 
                            explanations: List[Dict[str, Any]]) -> float:
        """Calculate explanation consistency"""
        if len(explanations) < 2:
            return 1.0
            
        consistencies = []
        
        for i in range(len(explanations) - 1):
            for j in range(i + 1, len(explanations)):
                if explanations[i]['method'] in ['ig', 'saliency', 'deeplift']:
                    # Calculate correlation
                    corr = np.corrcoef(
                        explanations[i]['attributions'],
                        explanations[j]['attributions']
                    )[0, 1]
                    consistencies.append(abs(corr))
                else:  # lime or shap
                    # Calculate Jaccard similarity
                    set1 = set(explanations[i]['top_features'].keys())
                    set2 = set(explanations[j]['top_features'].keys())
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
        
    def calculate_explanation_accuracy(self, 
                                     explanations: List[Dict[str, Any]],
                                     X: pd.DataFrame,
                                     y: pd.Series) -> float:
        """Calculate explanation accuracy"""
        correct = 0
        total = len(explanations)
        
        for explanation, instance, label in zip(explanations, X.iterrows(), y):
            # Get top feature
            top_feature = list(explanation['top_features'].keys())[0]
            
            # Check if top feature is relevant to target
            if abs(np.corrcoef(
                X[top_feature].values,
                y.values
            )[0, 1]) > self.config['relevance_threshold']:
                correct += 1
        
        return correct / total
