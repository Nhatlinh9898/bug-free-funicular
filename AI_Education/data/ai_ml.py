import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from sklearn.model_selection import GridSearchCV
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import make_scorer
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Dense, LSTM, Dropout
from tensorflow.keras.callbacks import EarlyStopping
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from analytics import DataAnalytics

class AIMLIntegration:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.analytics = DataAnalytics(dataset_type, version)
        self.models = {}
        self.hyperparameters = {}

    def create_ml_pipeline(self, data: pd.DataFrame, 
                         target: str, 
                         model_type: str, 
                         params: Dict[str, Any] = None) -> Pipeline:
        """Create machine learning pipeline"""
        # Create preprocessing pipeline
        preprocessor = self._create_preprocessor(data)
        
        # Create model
        if model_type == 'linear_regression':
            from sklearn.linear_model import LinearRegression
            model = LinearRegression(**(params or {}))
        elif model_type == 'random_forest':
            from sklearn.ensemble import RandomForestClassifier
            model = RandomForestClassifier(**(params or {}))
        elif model_type == 'xgboost':
            from xgboost import XGBClassifier
            model = XGBClassifier(**(params or {}))
        
        # Create full pipeline
        pipeline = Pipeline([
            ('preprocessor', preprocessor),
            ('model', model)
        ])
        
        return pipeline

    def _create_preprocessor(self, data: pd.DataFrame) -> ColumnTransformer:
        """Create data preprocessor"""
        from sklearn.compose import ColumnTransformer
        from sklearn.preprocessing import StandardScaler, OneHotEncoder
        
        # Identify numerical and categorical features
        numerical_features = [col for col in data.columns 
                            if data[col].dtype != 'object']
        categorical_features = [col for col in data.columns 
                              if data[col].dtype == 'object']
        
        # Create preprocessing pipeline
        return ColumnTransformer(
            transformers=[
                ('num', StandardScaler(), numerical_features),
                ('cat', OneHotEncoder(), categorical_features)
            ]
        )

    def optimize_hyperparameters(self, pipeline: Pipeline, 
                               data: pd.DataFrame, 
                               target: str, 
                               param_grid: Dict[str, Any]) -> Dict[str, Any]:
        """Optimize model hyperparameters"""
        # Split data
        X = data.drop(columns=[target])
        y = data[target]
        
        # Create grid search
        grid_search = GridSearchCV(
            pipeline,
            param_grid,
            cv=5,
            scoring='accuracy',
            n_jobs=-1
        )
        
        # Fit grid search
        grid_search.fit(X, y)
        
        return {
            'best_params': grid_search.best_params_,
            'best_score': grid_search.best_score_,
            'cv_results': grid_search.cv_results_
        }

    def create_deep_learning_model(self, input_dim: int, 
                                 layers: List[Dict[str, Any]]) -> Sequential:
        """Create deep learning model"""
        model = Sequential()
        
        # Add layers
        for layer in layers:
            if layer['type'] == 'dense':
                model.add(Dense(
                    layer['units'],
                    activation=layer.get('activation', 'relu'),
                    input_dim=input_dim if len(model.layers) == 0 else None
                ))
            elif layer['type'] == 'lstm':
                model.add(LSTM(
                    layer['units'],
                    return_sequences=layer.get('return_sequences', False),
                    input_shape=(None, input_dim) if len(model.layers) == 0 else None
                ))
            elif layer['type'] == 'dropout':
                model.add(Dropout(layer['rate']))
        
        # Compile model
        model.compile(
            optimizer=layer.get('optimizer', 'adam'),
            loss=layer.get('loss', 'mse'),
            metrics=layer.get('metrics', ['accuracy'])
        )
        
        return model

    def train_deep_learning_model(self, model: Sequential, 
                                X: np.ndarray, 
                                y: np.ndarray, 
                                validation_split: float = 0.2, 
                                epochs: int = 100, 
                                batch_size: int = 32) -> Dict[str, Any]:
        """Train deep learning model"""
        # Create callbacks
        early_stopping = EarlyStopping(
            monitor='val_loss',
            patience=10,
            restore_best_weights=True
        )
        
        # Train model
        history = model.fit(
            X, y,
            validation_split=validation_split,
            epochs=epochs,
            batch_size=batch_size,
            callbacks=[early_stopping]
        )
        
        return {
            'history': history.history,
            'model': model,
            'training_time': history.params['epochs'] * history.params['batch_size']
        }

    def create_time_series_forecast(self, data: pd.DataFrame, 
                                  time_column: str, 
                                  target: str, 
                                  forecast_horizon: int = 7) -> Dict[str, Any]:
        """Create time series forecast"""
        # Prepare data
        ts_data = data.set_index(time_column)[target]
        
        # Create model
        model = self.create_deep_learning_model(
            input_dim=1,
            layers=[
                {'type': 'lstm', 'units': 50, 'return_sequences': True},
                {'type': 'lstm', 'units': 50},
                {'type': 'dense', 'units': forecast_horizon}
            ]
        )
        
        # Prepare training data
        X, y = self._create_time_series_dataset(ts_data, forecast_horizon)
        
        # Train model
        training_result = self.train_deep_learning_model(
            model,
            X,
            y,
            validation_split=0.2,
            epochs=50,
            batch_size=32
        )
        
        # Make forecast
        forecast = self._make_forecast(model, ts_data, forecast_horizon)
        
        return {
            'model': training_result['model'],
            'forecast': forecast,
            'history': training_result['history'],
            'timestamp': datetime.now().isoformat()
        }

    def _create_time_series_dataset(self, ts_data: pd.Series, 
                                  horizon: int) -> Tuple[np.ndarray, np.ndarray]:
        """Create time series dataset"""
        X = []
        y = []
        
        for i in range(len(ts_data) - horizon):
            X.append(ts_data[i:i+horizon].values)
            y.append(ts_data[i+horizon])
        
        return np.array(X), np.array(y)

    def _make_forecast(self, model: Sequential, 
                      ts_data: pd.Series, 
                      horizon: int) -> Dict[str, Any]:
        """Make time series forecast"""
        # Prepare input data
        input_data = ts_data[-horizon:].values.reshape(1, -1, 1)
        
        # Make prediction
        prediction = model.predict(input_data)
        
        return {
            'prediction': prediction[0].tolist(),
            'confidence': self._calculate_confidence(prediction),
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_confidence(self, prediction: np.ndarray) -> float:
        """Calculate prediction confidence"""
        # Simple confidence calculation based on prediction variance
        return 1.0 - np.var(prediction) / np.mean(prediction)

    def create_recommendation_engine(self, user_data: pd.DataFrame, 
                                   item_data: pd.DataFrame, 
                                   interactions: pd.DataFrame) -> Dict[str, Any]:
        """Create recommendation engine"""
        # Create model
        model = self.create_deep_learning_model(
            input_dim=len(user_data.columns) + len(item_data.columns),
            layers=[
                {'type': 'dense', 'units': 128, 'activation': 'relu'},
                {'type': 'dropout', 'rate': 0.2},
                {'type': 'dense', 'units': 64, 'activation': 'relu'},
                {'type': 'dense', 'units': 1, 'activation': 'sigmoid'}
            ]
        )
        
        # Prepare training data
        X, y = self._prepare_recommendation_data(
            user_data,
            item_data,
            interactions
        )
        
        # Train model
        training_result = self.train_deep_learning_model(
            model,
            X,
            y,
            validation_split=0.2,
            epochs=50,
            batch_size=32
        )
        
        # Create recommendation function
        recommend = self._create_recommendation_function(model)
        
        return {
            'model': training_result['model'],
            'recommend': recommend,
            'history': training_result['history'],
            'timestamp': datetime.now().isoformat()
        }

    def _prepare_recommendation_data(self, user_data: pd.DataFrame, 
                                   item_data: pd.DataFrame, 
                                   interactions: pd.DataFrame) -> Tuple[np.ndarray, np.ndarray]:
        """Prepare recommendation training data"""
        # Merge data
        merged = pd.merge(
            interactions,
            user_data,
            on='user_id'
        )
        merged = pd.merge(
            merged,
            item_data,
            on='item_id'
        )
        
        # Prepare features and target
        X = merged.drop(columns=['rating'])
        y = merged['rating']
        
        return X.values, y.values

    def _create_recommendation_function(self, model: Sequential) -> Callable:
        """Create recommendation function"""
        def recommend(user_data: pd.DataFrame, 
                     item_data: pd.DataFrame, 
                     top_n: int = 10) -> List[Dict[str, Any]]:
            # Prepare input data
            X = pd.concat([user_data, item_data], axis=1)
            
            # Make predictions
            predictions = model.predict(X.values)
            
            # Get top N recommendations
            top_indices = np.argsort(predictions.flatten())[-top_n:][::-1]
            
            return [
                {
                    'item_id': item_data.iloc[i]['item_id'],
                    'predicted_rating': float(predictions[i]),
                    'confidence': float(self._calculate_confidence(predictions[i:i+1]))
                } for i in top_indices
            ]
        
        return recommend
