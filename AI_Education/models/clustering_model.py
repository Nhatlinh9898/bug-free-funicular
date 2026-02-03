import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.cluster import KMeans, DBSCAN, AgglomerativeClustering
from sklearn.mixture import GaussianMixture
from sklearn.metrics import silhouette_score, calinski_harabasz_score, davies_bouldin_score
from sklearn.decomposition import PCA
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ClusteringModel(BaseModel):
    """Base class for clustering models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'kmeans'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.pca = None
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: Optional[pd.Series] = None, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train clustering model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Initialize model
        if self.model_type == 'kmeans':
            self.model = KMeans(
                n_clusters=self.config['n_clusters'],
                random_state=self.config['random_state']
            )
        elif self.model_type == 'dbscan':
            self.model = DBSCAN(
                eps=self.config['eps'],
                min_samples=self.config['min_samples']
            )
        elif self.model_type == 'hierarchical':
            self.model = AgglomerativeClustering(
                n_clusters=self.config['n_clusters'],
                linkage=self.config['linkage']
            )
        else:  # gaussian_mixture
            self.model = GaussianMixture(
                n_components=self.config['n_clusters'],
                random_state=self.config['random_state']
            )
        
        # Train model
        if self.model_type == 'gaussian_mixture':
            self.model.fit(X_train)
        else:
            self.model.fit(X_train)
        
        # Calculate metrics
        train_metrics = self.evaluate(X_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None:
            val_metrics = self.evaluate(X_val)
        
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
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        
        if self.model_type == 'gaussian_mixture':
            return self.model.predict(X)
        else:
            return self.model.labels_
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        
        if self.model_type == 'gaussian_mixture':
            return self.model.predict_proba(X)
        return None
        
    def evaluate(self, X: pd.DataFrame) -> Dict[str, Any]:
        """Evaluate clustering model"""
        X = self.scaler.transform(X)
        labels = self.predict(X)
        
        # Calculate metrics
        metrics = {
            'silhouette_score': silhouette_score(X, labels),
            'calinski_harabasz_score': calinski_harabasz_score(X, labels),
            'davies_bouldin_score': davies_bouldin_score(X, labels)
        }
        
        # Calculate cluster sizes
        cluster_sizes = {}
        for label in np.unique(labels):
            cluster_sizes[label] = np.sum(labels == label)
        
        metrics['cluster_sizes'] = cluster_sizes
        
        return metrics
        
    def visualize_clusters(self, 
                         X: pd.DataFrame,
                         output_path: str = None) -> None:
        """Visualize clusters"""
        # Apply PCA for visualization
        if self.pca is None:
            self.pca = PCA(n_components=2)
            X_pca = self.pca.fit_transform(X)
        else:
            X_pca = self.pca.transform(X)
        
        # Get cluster labels
        labels = self.predict(X)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        
        # Plot clusters
        unique_labels = np.unique(labels)
        colors = plt.cm.get_cmap('tab20', len(unique_labels))
        
        for label in unique_labels:
            cluster_points = X_pca[labels == label]
            plt.scatter(
                cluster_points[:, 0],
                cluster_points[:, 1],
                color=colors(label),
                label=f'Cluster {label}'
            )
        
        plt.title('Cluster Visualization')
        plt.xlabel('Principal Component 1')
        plt.ylabel('Principal Component 2')
        plt.legend()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def get_cluster_centers(self) -> np.ndarray:
        """Get cluster centers"""
        if self.model_type == 'kmeans':
            return self.model.cluster_centers_
        elif self.model_type == 'gaussian_mixture':
            return self.model.means_
        return None
        
    def get_cluster_features(self, X: pd.DataFrame) -> Dict[int, Dict[str, Any]]:
        """Get features for each cluster"""
        X = self.scaler.transform(X)
        labels = self.predict(X)
        
        cluster_features = {}
        for label in np.unique(labels):
            cluster_data = X[labels == label]
            cluster_features[label] = {
                'mean': np.mean(cluster_data, axis=0),
                'std': np.std(cluster_data, axis=0),
                'size': len(cluster_data),
                'centroid': self.get_cluster_centers()[label] if self.get_cluster_centers() is not None else None
            }
        
        return cluster_features
        
    def find_optimal_clusters(self, 
                            X: pd.DataFrame,
                            max_clusters: int = 10) -> Dict[str, Any]:
        """Find optimal number of clusters"""
        if self.model_type != 'kmeans':
            raise ValueError("Optimal cluster search is only available for KMeans")
            
        X = self.scaler.transform(X)
        
        metrics = []
        for n_clusters in range(2, max_clusters + 1):
            model = KMeans(
                n_clusters=n_clusters,
                random_state=self.config['random_state']
            )
            model.fit(X)
            
            labels = model.labels_
            
            metrics.append({
                'n_clusters': n_clusters,
                'silhouette_score': silhouette_score(X, labels),
                'calinski_harabasz_score': calinski_harabasz_score(X, labels),
                'davies_bouldin_score': davies_bouldin_score(X, labels)
            })
        
        return {
            'metrics': metrics,
            'optimal_clusters': self._find_elbow_point(metrics)
        }
        
    def _find_elbow_point(self, metrics: List[Dict[str, Any]]) -> int:
        """Find elbow point in metrics"""
        scores = [m['silhouette_score'] for m in metrics]
        
        # Calculate second derivative
        second_derivative = np.diff(scores, 2)
        
        # Find maximum second derivative
        elbow_idx = np.argmax(second_derivative) + 1
        
        return metrics[elbow_idx]['n_clusters']
