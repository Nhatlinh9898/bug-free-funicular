import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import train_test_split
from sklearn.preprocessing import StandardScaler, OneHotEncoder
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import Pipeline
from sklearn.metrics import classification_report, confusion_matrix
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from monitoring import DataMonitor
from real_time_monitoring import RealTimeMonitor

class DataAnalytics:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.monitor = DataMonitor(dataset_type, version)
        self.real_time_monitor = RealTimeMonitor(dataset_type, version)
        self.models = {}
        self.metrics = {}

    def prepare_data(self, data: pd.DataFrame, 
                    target: str, 
                    test_size: float = 0.2) -> Dict[str, Any]:
        """Prepare data for analysis"""
        # Split features and target
        X = data.drop(columns=[target])
        y = data[target]
        
        # Split train/test
        X_train, X_test, y_train, y_test = train_test_split(
            X, y, test_size=test_size, random_state=42
        )
        
        # Identify numerical and categorical features
        numerical_features = [col for col in X_train.columns 
                            if X_train[col].dtype != 'object']
        categorical_features = [col for col in X_train.columns 
                              if X_train[col].dtype == 'object']
        
        # Create preprocessing pipeline
        preprocessor = ColumnTransformer(
            transformers=[
                ('num', StandardScaler(), numerical_features),
                ('cat', OneHotEncoder(), categorical_features)
            ]
        )
        
        # Apply preprocessing
        X_train_prepared = preprocessor.fit_transform(X_train)
        X_test_prepared = preprocessor.transform(X_test)
        
        return {
            'X_train': X_train_prepared,
            'X_test': X_test_prepared,
            'y_train': y_train,
            'y_test': y_test,
            'preprocessor': preprocessor
        }

    def train_model(self, data: pd.DataFrame, 
                   model_type: str, 
                   target: str, 
                   params: Dict[str, Any] = None) -> Any:
        """Train a machine learning model"""
        # Prepare data
        prepared_data = self.prepare_data(data, target)
        
        # Create and train model
        if model_type == 'linear_regression':
            from sklearn.linear_model import LinearRegression
            model = LinearRegression(**(params or {}))
        elif model_type == 'random_forest':
            from sklearn.ensemble import RandomForestClassifier
            model = RandomForestClassifier(**(params or {}))
        elif model_type == 'xgboost':
            from xgboost import XGBClassifier
            model = XGBClassifier(**(params or {}))
        else:
            raise ValueError(f"Unknown model type: {model_type}")
        
        # Train model
        model.fit(prepared_data['X_train'], prepared_data['y_train'])
        
        # Evaluate model
        y_pred = model.predict(prepared_data['X_test'])
        metrics = self.evaluate_model(
            prepared_data['y_test'],
            y_pred,
            model_type
        )
        
        # Store model and metrics
        self.models[model_type] = {
            'model': model,
            'preprocessor': prepared_data['preprocessor'],
            'metrics': metrics,
            'trained_at': datetime.now().isoformat()
        }
        
        return model

    def evaluate_model(self, y_true: np.ndarray, 
                      y_pred: np.ndarray, 
                      model_type: str) -> Dict[str, Any]:
        """Evaluate model performance"""
        if model_type == 'linear_regression':
            from sklearn.metrics import r2_score, mean_squared_error
            return {
                'r2_score': r2_score(y_true, y_pred),
                'mse': mean_squared_error(y_true, y_pred)
            }
        else:  # Classification models
            return {
                'classification_report': classification_report(y_true, y_pred, output_dict=True),
                'confusion_matrix': confusion_matrix(y_true, y_pred).tolist()
            }

    def create_analytics_report(self, model_type: str, 
                              data: pd.DataFrame, 
                              target: str) -> Dict[str, Any]:
        """Create comprehensive analytics report"""
        # Train model if not already trained
        if model_type not in self.models:
            self.train_model(data, model_type, target)
        
        model_info = self.models[model_type]
        
        return {
            'model_type': model_type,
            'metrics': model_info['metrics'],
            'feature_importance': self._get_feature_importance(model_info['model']),
            'data_metrics': self.monitor.monitor_data_quality(data),
            'timestamp': datetime.now().isoformat()
        }

    def _get_feature_importance(self, model: Any) -> Dict[str, Any]:
        """Get feature importance from model"""
        try:
            if hasattr(model, 'feature_importances_'):
                return {'feature_importance': model.feature_importances_.tolist()}
            elif hasattr(model, 'coef_'):
                return {'feature_coefficients': model.coef_.tolist()}
            return {}
        except:
            return {}

    def create_prediction_pipeline(self, model_type: str, 
                                data: pd.DataFrame, 
                                target: str) -> Callable:
        """Create prediction pipeline"""
        def predict(new_data: pd.DataFrame) -> Dict[str, Any]:
            if model_type not in self.models:
                self.train_model(data, model_type, target)
            
            model_info = self.models[model_type]
            
            # Preprocess new data
            X_new = new_data.drop(columns=[target])
            X_new_prepared = model_info['preprocessor'].transform(X_new)
            
            # Make predictions
            predictions = model_info['model'].predict(X_new_prepared)
            
            return {
                'predictions': predictions.tolist(),
                'model_type': model_type,
                'timestamp': datetime.now().isoformat()
            }
        
        return predict

    def create_anomaly_detection(self, data: pd.DataFrame, 
                               target: str, 
                               threshold: float = 3.0) -> Dict[str, Any]:
        """Create anomaly detection system"""
        # Calculate z-scores
        z_scores = (data[target] - data[target].mean()) / data[target].std()
        
        # Detect anomalies
        anomalies = (abs(z_scores) > threshold)
        
        # Create report
        return {
            'anomalies': anomalies.sum(),
            'anomaly_rate': anomalies.mean() * 100,
            'threshold': threshold,
            'timestamp': datetime.now().isoformat()
        }

    def create_time_series_analysis(self, data: pd.DataFrame, 
                                  time_column: str, 
                                  target: str) -> Dict[str, Any]:
        """Create time series analysis"""
        # Resample data
        ts_data = data.set_index(time_column)[target]
        
        # Calculate rolling statistics
        rolling_stats = {
            'mean': ts_data.rolling(window=7).mean().tolist(),
            'std': ts_data.rolling(window=7).std().tolist()
        }
        
        # Detect seasonality
        seasonality = self._detect_seasonality(ts_data)
        
        return {
            'rolling_stats': rolling_stats,
            'seasonality': seasonality,
            'timestamp': datetime.now().isoformat()
        }

    def _detect_seasonality(self, ts_data: pd.Series) -> Dict[str, Any]:
        """Detect seasonality in time series"""
        from statsmodels.tsa.seasonal import seasonal_decompose
        
        try:
            result = seasonal_decompose(ts_data, model='additive', period=7)
            return {
                'seasonal': result.seasonal.tolist(),
                'trend': result.trend.tolist(),
                'residual': result.resid.tolist()
            }
        except:
            return {}

    def create_segmentation_analysis(self, data: pd.DataFrame, 
                                   n_clusters: int = 5) -> Dict[str, Any]:
        """Create customer segmentation analysis"""
        from sklearn.cluster import KMeans
        
        # Prepare data
        X = data.select_dtypes(include=['number'])
        
        # Scale data
        scaler = StandardScaler()
        X_scaled = scaler.fit_transform(X)
        
        # Cluster data
        kmeans = KMeans(n_clusters=n_clusters, random_state=42)
        clusters = kmeans.fit_predict(X_scaled)
        
        # Analyze clusters
        cluster_analysis = {}
        for cluster in range(n_clusters):
            cluster_data = X[clusters == cluster]
            cluster_analysis[cluster] = {
                'size': len(cluster_data),
                'mean': cluster_data.mean().to_dict(),
                'std': cluster_data.std().to_dict()
            }
        
        return {
            'clusters': cluster_analysis,
            'centroids': kmeans.cluster_centers_.tolist(),
            'timestamp': datetime.now().isoformat()
        }

    def create_recommendation_system(self, user_data: pd.DataFrame, 
                                   item_data: pd.DataFrame, 
                                   interactions: pd.DataFrame) -> Dict[str, Any]:
        """Create recommendation system"""
        from surprise import Dataset, Reader, SVD
        from surprise.model_selection import cross_validate
        
        # Prepare data
        reader = Reader(rating_scale=(1, 5))
        data = Dataset.load_from_df(interactions[['user_id', 'item_id', 'rating']], reader)
        
        # Train model
        model = SVD()
        cross_validate(model, data, measures=['RMSE', 'MAE'], cv=5, verbose=True)
        
        # Create recommendations
        recommendations = self._generate_recommendations(model, user_data, item_data)
        
        return {
            'model': model,
            'recommendations': recommendations,
            'timestamp': datetime.now().isoformat()
        }

    def _generate_recommendations(self, model: Any, 
                                user_data: pd.DataFrame, 
                                item_data: pd.DataFrame) -> Dict[str, Any]:
        """Generate recommendations for users"""
        recommendations = {}
        
        for user_id in user_data['user_id'].unique():
            # Get top N recommendations
            top_items = self._get_top_recommendations(model, user_id, item_data)
            recommendations[user_id] = top_items
        
        return recommendations

    def _get_top_recommendations(self, model: Any, 
                                user_id: int, 
                                item_data: pd.DataFrame, 
                                top_n: int = 10) -> List[Dict[str, Any]]:
        """Get top N recommendations for a user"""
        # Get all items
        items = item_data['item_id'].unique()
        
        # Get predictions
        predictions = []
        for item_id in items:
            pred = model.predict(user_id, item_id)
            predictions.append((item_id, pred.est))
        
        # Sort by predicted rating
        predictions.sort(key=lambda x: x[1], reverse=True)
        
        # Get top N
        top_items = predictions[:top_n]
        
        return [
            {
                'item_id': item_id,
                'predicted_rating': rating
            } for item_id, rating in top_items
        ]
