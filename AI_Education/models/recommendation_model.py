import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.preprocessing import StandardScaler
from surprise import Dataset, Reader, SVD, KNNBasic
from surprise.model_selection import cross_validate
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class RecommendationModel(BaseModel):
    """Base class for recommendation models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'svd'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train recommendation model"""
        # Prepare data
        reader = Reader(rating_scale=(1, 5))
        data = Dataset.load_from_df(
            X_train[['user_id', 'item_id', y_train.name]],
            reader
        )
        
        # Initialize model
        if self.model_type == 'svd':
            self.model = SVD(
                n_factors=self.config['svd_factors'],
                n_epochs=self.config['svd_epochs'],
                lr_all=self.config['svd_lr'],
                reg_all=self.config['svd_reg']
            )
        else:  # knn
            self.model = KNNBasic(
                k=self.config['knn_k'],
                sim_options={'name': self.config['knn_similarity']}
            )
        
        # Cross-validate
        cv_results = cross_validate(
            self.model,
            data,
            measures=['RMSE', 'MAE'],
            cv=self.config['cv_folds'],
            verbose=False
        )
        
        # Train on full data
        trainset = data.build_full_trainset()
        self.model.fit(trainset)
        
        # Calculate metrics
        train_metrics = self.evaluate(X_train, y_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None and y_val is not None:
            val_metrics = self.evaluate(X_val, y_val)
        
        # Store metrics
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics,
            'cv_results': cv_results
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'cv_results': cv_results
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'cv_results': cv_results,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, 
               user_id: int,
               item_id: int) -> float:
        """Make rating prediction"""
        return self.model.predict(user_id, item_id).est
        
    def recommend_items(self, 
                       user_id: int,
                       n: int = 10) -> List[Dict[str, Any]]:
        """Recommend items for a user"""
        # Get all items
        items = self.config['item_ids']
        
        # Get predictions for all items
        predictions = []
        for item_id in items:
            pred = self.model.predict(user_id, item_id)
            predictions.append({
                'item_id': item_id,
                'predicted_rating': pred.est,
                'confidence': pred.details['was_impossible']
            })
        
        # Sort by predicted rating
        predictions.sort(key=lambda x: x['predicted_rating'], reverse=True)
        
        return predictions[:n]
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate recommendation model"""
        # Get predictions
        predictions = []
        for user_id, item_id in zip(X['user_id'], X['item_id']):
            pred = self.model.predict(user_id, item_id)
            predictions.append(pred.est)
        
        # Calculate metrics
        metrics = {
            'rmse': np.sqrt(mean_squared_error(y, predictions)),
            'mae': mean_absolute_error(y, predictions),
            'coverage': self.calculate_coverage(),
            'diversity': self.calculate_diversity()
        }
        
        return metrics
        
    def calculate_coverage(self) -> float:
        """Calculate recommendation coverage"""
        # Get all items
        items = self.config['item_ids']
        
        # Get items that can be recommended
        recommendable_items = set()
        for user_id in self.config['user_ids']:
            for item_id in items:
                pred = self.model.predict(user_id, item_id)
                if not pred.details['was_impossible']:
                    recommendable_items.add(item_id)
        
        return len(recommendable_items) / len(items)
        
    def calculate_diversity(self) -> float:
        """Calculate recommendation diversity"""
        # Get item features
        item_features = self.config['item_features']
        
        # Calculate similarity matrix
        similarity = cosine_similarity(item_features)
        
        # Calculate average similarity
        avg_similarity = np.mean(similarity)
        
        # Calculate diversity
        diversity = 1 - avg_similarity
        
        return diversity
        
    def get_user_profile(self, user_id: int) -> Dict[str, Any]:
        """Get user profile"""
        # Get user ratings
        user_ratings = self.config['user_ratings'][user_id]
        
        # Get item features
        item_features = self.config['item_features']
        
        # Calculate user profile
        user_profile = {
            'ratings': user_ratings,
            'preferences': self.calculate_preferences(user_ratings, item_features),
            'recommendations': self.recommend_items(user_id)
        }
        
        return user_profile
        
    def calculate_preferences(self, 
                            ratings: Dict[int, float],
                            item_features: np.ndarray) -> Dict[str, float]:
        """Calculate user preferences"""
        # Get rated items
        rated_items = list(ratings.keys())
        
        # Get features of rated items
        rated_features = item_features[rated_items]
        
        # Calculate weighted average of features
        weights = np.array([ratings[item] for item in rated_items])
        weights = weights / weights.sum()
        
        preferences = np.average(rated_features, axis=0, weights=weights)
        
        return {
            f'feature_{i}': pref
            for i, pref in enumerate(preferences)
        }
