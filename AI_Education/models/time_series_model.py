import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
from statsmodels.tsa.arima.model import ARIMA
from statsmodels.tsa.statespace.sarimax import SARIMAX
from statsmodels.tsa.stattools import adfuller
from statsmodels.graphics.tsaplots import plot_acf, plot_pacf
from sklearn.metrics import mean_squared_error, mean_absolute_error
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class TimeSeriesModel(BaseModel):
    """Base class for time series models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'arima'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.seasonal = False
        
    def check_stationarity(self, 
                         y: pd.Series) -> Dict[str, Any]:
        """Check time series stationarity"""
        result = adfuller(y)
        return {
            'adf_statistic': result[0],
            'p_value': result[1],
            'critical_values': result[4],
            'stationary': result[1] < 0.05
        }
        
    def make_stationary(self, 
                       y: pd.Series) -> pd.Series:
        """Make time series stationary"""
        # Apply differencing
        stationary = y.diff().dropna()
        
        # Apply log transformation if needed
        if self.config['log_transform']:
            stationary = np.log(stationary)
        
        return stationary
        
    def find_best_parameters(self, 
                            y: pd.Series) -> Dict[str, int]:
        """Find optimal ARIMA parameters"""
        # Plot ACF and PACF
        plot_acf(y)
        plot_pacf(y)
        
        # Determine parameters
        p = self.config['arima_p']
        d = self.config['arima_d']
        q = self.config['arima_q']
        
        if self.seasonal:
            P = self.config['sarima_P']
            D = self.config['sarima_D']
            Q = self.config['sarima_Q']
            m = self.config['seasonal_period']
            return {'p': p, 'd': d, 'q': q, 'P': P, 'D': D, 'Q': Q, 'm': m}
        
        return {'p': p, 'd': d, 'q': q}
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train time series model"""
        # Check stationarity
        stationarity = self.check_stationarity(y_train)
        
        # Make stationary if needed
        if not stationarity['stationary']:
            y_train = self.make_stationary(y_train)
        
        # Find best parameters
        params = self.find_best_parameters(y_train)
        
        # Train model
        if self.model_type == 'arima':
            self.model = ARIMA(
                y_train,
                order=(params['p'], params['d'], params['q'])
            ).fit()
        else:  # sarima
            self.model = SARIMAX(
                y_train,
                order=(params['p'], params['d'], params['q']),
                seasonal_order=(params['P'], params['D'], params['Q'], params['m'])
            ).fit()
        
        # Calculate training metrics
        train_metrics = self.evaluate(X_train, y_train)
        
        # Calculate validation metrics if validation data is provided
        val_metrics = None
        if X_val is not None and y_val is not None:
            val_metrics = self.evaluate(X_val, y_val)
        
        # Store metrics
        self.metrics = {
            'train': train_metrics,
            'validation': val_metrics
        }
        
        # Store training history
        self.training_history.append({
            'timestamp': datetime.now().isoformat(),
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'parameters': params
        })
        
        return {
            'train_metrics': train_metrics,
            'validation_metrics': val_metrics,
            'parameters': params,
            'timestamp': datetime.now().isoformat()
        }
        
    def predict(self, 
               X: pd.DataFrame,
               steps: int = 1) -> np.ndarray:
        """Make predictions"""
        return self.model.forecast(steps)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate time series model"""
        # Get predictions
        y_pred = self.predict(X, len(y))
        
        # Calculate metrics
        metrics = {
            'mse': mean_squared_error(y, y_pred),
            'mae': mean_absolute_error(y, y_pred),
            'rmse': np.sqrt(mean_squared_error(y, y_pred))
        }
        
        # Calculate rolling metrics
        rolling_metrics = {}
        for window in self.config['rolling_windows']:
            rolling_mse = []
            rolling_mae = []
            rolling_rmse = []
            
            for i in range(len(y) - window):
                rolling_mse.append(
                    mean_squared_error(y[i:i+window], y_pred[i:i+window])
                )
                rolling_mae.append(
                    mean_absolute_error(y[i:i+window], y_pred[i:i+window])
                )
                rolling_rmse.append(
                    np.sqrt(mean_squared_error(y[i:i+window], y_pred[i:i+window]))
                )
            
            rolling_metrics[window] = {
                'mse': np.mean(rolling_mse),
                'mae': np.mean(rolling_mae),
                'rmse': np.mean(rolling_rmse)
            }
        
        return {
            'overall': metrics,
            'rolling': rolling_metrics
        }
        
    def plot_forecast(self, 
                     y: pd.Series,
                     steps: int = 1,
                     output_path: str = None) -> None:
        """Plot forecast"""
        forecast = self.model.forecast(steps)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        plt.plot(y.index, y.values, label='Actual')
        plt.plot(
            pd.date_range(
                start=y.index[-1],
                periods=steps + 1,
                freq=y.index.freq
            )[1:],
            forecast,
            label='Forecast'
        )
        plt.legend()
        plt.title('Time Series Forecast')
        plt.xlabel('Date')
        plt.ylabel('Value')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
