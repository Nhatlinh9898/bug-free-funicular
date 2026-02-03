import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score, roc_auc_score, confusion_matrix
from scipy.stats import ttest_rel, wilcoxon
from sklearn.model_selection import train_test_split
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelEvaluationDataset(Dataset):
    """Dataset for model evaluation"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelEvaluationModel(BaseModel):
    """Base class for model evaluation"""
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
        self.evaluation_metrics = []
        
    def evaluate_model(self, 
                      model: nn.Module,
                      X: pd.DataFrame,
                      y: pd.Series) -> Dict[str, Any]:
        """Evaluate model performance"""
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        eval_dataset = ModelEvaluationDataset(X, y)
        eval_loader = DataLoader(
            eval_dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate model
        model.eval()
        
        # Store metrics
        metrics = {
            'accuracy': [],
            'precision': [],
            'recall': [],
            'f1_score': [],
            'roc_auc': [],
            'predictions': [],
            'labels': [],
            'probabilities': []
        }
        
        with torch.no_grad():
            for X_batch, y_batch in eval_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = model(X_batch)
                
                # Get predictions and probabilities
                probs = torch.softmax(outputs, dim=1)
                _, preds = outputs.max(1)
                
                # Store metrics
                metrics['accuracy'].append(
                    accuracy_score(y_batch.cpu().numpy(), preds.cpu().numpy())
                )
                metrics['precision'].append(
                    precision_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                metrics['recall'].append(
                    recall_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                metrics['f1_score'].append(
                    f1_score(
                        y_batch.cpu().numpy(),
                        preds.cpu().numpy(),
                        average='weighted'
                    )
                )
                metrics['roc_auc'].append(
                    roc_auc_score(
                        y_batch.cpu().numpy(),
                        probs.cpu().numpy(),
                        multi_class='ovr'
                    )
                )
                
                # Store predictions, labels, and probabilities
                metrics['predictions'].extend(preds.cpu().numpy())
                metrics['labels'].extend(y_batch.cpu().numpy())
                metrics['probabilities'].extend(probs.cpu().numpy())
        
        # Calculate mean metrics
        for metric in metrics:
            if isinstance(metrics[metric], list):
                metrics[metric] = np.mean(metrics[metric])
        
        # Calculate confusion matrix
        metrics['confusion_matrix'] = confusion_matrix(
            metrics['labels'],
            metrics['predictions']
        ).tolist()
        
        # Calculate feature importance
        metrics['feature_importance'] = self.calculate_feature_importance(model, X)
        
        # Calculate error analysis
        metrics['error_analysis'] = self.analyze_errors(
            metrics['predictions'],
            metrics['labels']
        )
        
        return metrics
        
    def compare_models(self, 
                      model1: nn.Module,
                      model2: nn.Module,
                      X: pd.DataFrame,
                      y: pd.Series) -> Dict[str, Any]:
        """Compare two models"""
        # Get predictions for both models
        preds1 = self.get_predictions(model1, X)
        preds2 = self.get_predictions(model2, X)
        
        # Calculate metrics for both models
        metrics1 = self.evaluate_model(model1, X, y)
        metrics2 = self.evaluate_model(model2, X, y)
        
        # Calculate statistical significance
        significance = {}
        for metric in metrics1:
            if metric in ['accuracy', 'precision', 'recall', 'f1_score', 'roc_auc']:
                # Calculate paired t-test
                t_stat, p_value = ttest_rel(
                    preds1[:, np.newaxis],
                    preds2[:, np.newaxis]
                )
                
                # Calculate Wilcoxon signed-rank test
                _, wilcoxon_p = wilcoxon(
                    preds1[:, np.newaxis],
                    preds2[:, np.newaxis]
                )
                
                significance[metric] = {
                    't_stat': t_stat,
                    'p_value': p_value,
                    'wilcoxon_p': wilcoxon_p,
                    'significant': p_value < self.config['alpha']
                }
        
        return {
            'model1_metrics': metrics1,
            'model2_metrics': metrics2,
            'significance': significance
        }
        
    def calculate_feature_importance(self, 
                                    model: nn.Module,
                                    X: pd.DataFrame) -> Dict[str, float]:
        """Calculate feature importance"""
        # Get gradients
        gradients = self.get_gradients(model, X)
        
        # Calculate importance
        importance = {}
        for feature, grad in gradients.items():
            importance[feature] = np.abs(grad).mean()
        
        # Sort by importance
        importance = dict(
            sorted(importance.items(), key=lambda x: x[1], reverse=True)
        )
        
        return importance
        
    def get_gradients(self, 
                     model: nn.Module,
                     X: pd.DataFrame) -> Dict[str, np.ndarray]:
        """Get gradients for feature importance"""
        gradients = {}
        
        # Create dataset
        dataset = ModelEvaluationDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Get gradients
        for X_batch, _ in loader:
            X_batch = X_batch.to(self.device)
            X_batch.requires_grad = True
            
            # Forward pass
            outputs = model(X_batch)
            
            # Get gradients
            outputs.backward()
            
            # Store gradients
            for feature_idx, feature in enumerate(X.columns):
                if feature not in gradients:
                    gradients[feature] = []
                gradients[feature].extend(
                    X_batch.grad[:, feature_idx].cpu().numpy()
                )
        
        # Convert to numpy arrays
        for feature in gradients:
            gradients[feature] = np.array(gradients[feature])
        
        return gradients
        
    def analyze_errors(self, 
                      predictions: np.ndarray,
                      labels: np.ndarray) -> Dict[str, Any]:
        """Analyze model errors"""
        # Calculate error metrics
        errors = {
            'total': len(predictions),
            'correct': (predictions == labels).sum(),
            'incorrect': (predictions != labels).sum(),
            'error_rate': (predictions != labels).mean()
        }
        
        # Calculate error distribution
        error_dist = {}
        for label in np.unique(labels):
            mask = labels == label
            error_dist[label] = {
                'total': mask.sum(),
                'correct': ((predictions == labels) & mask).sum(),
                'incorrect': ((predictions != labels) & mask).sum(),
                'error_rate': ((predictions != labels) & mask).sum() / mask.sum()
            }
        
        # Calculate confusion matrix
        conf_matrix = confusion_matrix(labels, predictions)
        
        return {
            'errors': errors,
            'error_distribution': error_dist,
            'confusion_matrix': conf_matrix.tolist()
        }
        
    def generate_evaluation_report(self, 
                                 evaluation_metrics: Dict[str, Any]) -> str:
        """Generate evaluation report"""
        report = f"""
        Model Evaluation Report
        ======================
        Timestamp: {datetime.now().isoformat()}
        
        Model Type: {self.model_type}
        Dataset Type: {self.dataset_type}
        Version: {self.version}
        
        Performance Metrics:
        ------------------
        - Accuracy: {evaluation_metrics['accuracy']:.4f}
        - Precision: {evaluation_metrics['precision']:.4f}
        - Recall: {evaluation_metrics['recall']:.4f}
        - F1 Score: {evaluation_metrics['f1_score']:.4f}
        - ROC AUC: {evaluation_metrics['roc_auc']:.4f}
        
        Feature Importance:
        -----------------
        """
        
        for feature, importance in evaluation_metrics['feature_importance'].items():
            report += f"{feature}: {importance:.4f}\n"
            
        report += f"\nError Analysis:\n"
        for label, stats in evaluation_metrics['error_analysis']['error_distribution'].items():
            report += f"Label {label}:"
            report += f" - Total: {stats['total']}
            report += f" - Correct: {stats['correct']}
            report += f" - Incorrect: {stats['incorrect']}
            report += f" - Error Rate: {stats['error_rate']:.4f}\n"
            
        return report
        
    def visualize_evaluation(self, 
                           evaluation_metrics: Dict[str, Any],
                           output_path: str = None) -> None:
        """Visualize evaluation results"""
        # Create plot
        plt.figure(figsize=(15, 10))
        
        # Plot performance metrics
        plt.subplot(2, 2, 1)
        metrics = ['accuracy', 'precision', 'recall', 'f1_score', 'roc_auc']
        values = [evaluation_metrics[m] for m in metrics]
        plt.bar(metrics, values)
        plt.title('Performance Metrics')
        plt.ylabel('Score')
        
        # Plot feature importance
        plt.subplot(2, 2, 2)
        features = list(evaluation_metrics['feature_importance'].keys())
        importance = list(evaluation_metrics['feature_importance'].values())
        plt.barh(features, importance)
        plt.title('Feature Importance')
        plt.xlabel('Importance')
        
        # Plot confusion matrix
        plt.subplot(2, 2, 3)
        conf_matrix = np.array(evaluation_metrics['confusion_matrix'])
        plt.imshow(conf_matrix, cmap='Blues')
        plt.title('Confusion Matrix')
        plt.colorbar()
        
        # Plot error distribution
        plt.subplot(2, 2, 4)
        error_rates = []
        labels = []
        for label, stats in evaluation_metrics['error_analysis']['error_distribution'].items():
            error_rates.append(stats['error_rate'])
            labels.append(label)
        plt.bar(labels, error_rates)
        plt.title('Error Distribution')
        plt.ylabel('Error Rate')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def evaluate_model_fairness(self, 
                              model: nn.Module,
                              X: pd.DataFrame,
                              y: pd.Series,
                              sensitive_features: List[str]) -> Dict[str, Any]:
        """Evaluate model fairness"""
        # Calculate fairness metrics
        fairness_metrics = {}
        
        for feature in sensitive_features:
            # Split data by sensitive feature
            groups = X.groupby(feature)
            
            # Calculate metrics for each group
            group_metrics = {}
            for group_name, group_data in groups:
                group_idx = group_data.index
                group_X = X.loc[group_idx]
                group_y = y.loc[group_idx]
                
                # Evaluate model for group
                group_metrics[group_name] = self.evaluate_model(model, group_X, group_y)
                
            # Calculate fairness metrics
            fairness_metrics[feature] = self.calculate_fairness_metrics(group_metrics)
            
        return fairness_metrics
        
    def calculate_fairness_metrics(self, 
                                 group_metrics: Dict[str, Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate fairness metrics"""
        # Calculate fairness metrics
        fairness_metrics = {}
        
        # Calculate demographic parity
        fairness_metrics['demographic_parity'] = self.calculate_demographic_parity(group_metrics)
        
        # Calculate equal opportunity
        fairness_metrics['equal_opportunity'] = self.calculate_equal_opportunity(group_metrics)
        
        # Calculate equal odds
        fairness_metrics['equal_odds'] = self.calculate_equal_odds(group_metrics)
        
        return fairness_metrics
        
    def calculate_demographic_parity(self, 
                                    group_metrics: Dict[str, Dict[str, Any]]) -> float:
        """Calculate demographic parity"""
        # Calculate positive prediction rates
        rates = []
        for metrics in group_metrics.values():
            predictions = np.array(metrics['predictions'])
            rate = (predictions == 1).mean()
            rates.append(rate)
            
        # Calculate standard deviation
        return np.std(rates)
        
    def calculate_equal_opportunity(self, 
                                   group_metrics: Dict[str, Dict[str, Any]]) -> float:
        """Calculate equal opportunity"""
        # Calculate true positive rates
        rates = []
        for metrics in group_metrics.values():
            predictions = np.array(metrics['predictions'])
            labels = np.array(metrics['labels'])
            mask = labels == 1
            rate = ((predictions == 1) & mask).sum() / mask.sum()
            rates.append(rate)
            
        # Calculate standard deviation
        return np.std(rates)
        
    def calculate_equal_odds(self, 
                           group_metrics: Dict[str, Dict[str, Any]]) -> float:
        """Calculate equal odds"""
        # Calculate true positive and false positive rates
        rates = []
        for metrics in group_metrics.values():
            predictions = np.array(metrics['predictions'])
            labels = np.array(metrics['labels'])
            
            # True positive rate
            mask = labels == 1
            tpr = ((predictions == 1) & mask).sum() / mask.sum()
            
            # False positive rate
            mask = labels == 0
            fpr = ((predictions == 1) & mask).sum() / mask.sum()
            
            rates.append((tpr, fpr))
            
        # Calculate standard deviation of rates
        tprs = [r[0] for r in rates]
        fprs = [r[1] for r in rates]
        
        return np.std(tprs) + np.std(fprs)
