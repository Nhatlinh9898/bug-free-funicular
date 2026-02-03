import json
import pickle
import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_testing import ModelTester
from enhanced_model_optimization import EnhancedModelOptimizer
from enhanced_analytics import EnhancedAnalytics

class EnhancedModelDeployment:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.tester = ModelTester(dataset_type, version)
        self.optimizer = EnhancedModelOptimizer(dataset_type, version)
        self.analytics = EnhancedAnalytics(dataset_type, version)
        self.models = {}
        self.endpoints = {}
        self.app = FastAPI()
        self.deployment_history = []
        self.model_metrics = {}

    def deploy_model(self, model: Any, 
                    model_type: str, 
                    endpoint: str, 
                    validate: bool = True) -> Dict[str, Any]:
        """Enhanced model deployment with validation"""
        # Validate model if requested
        if validate:
            validation = self.validator.validate_model(
                model,
                self.config['validation_data'],
                self.config['target_column']
            )
            if not self._check_validation_thresholds(validation):
                raise ValueError("Model validation failed")

        # Optimize model
        optimization = self.optimizer.optimize_hyperparameters(
            model,
            self.config['training_data'],
            self.config['target_column']
        )
        
        # Create documentation
        doc = self.analytics.create_analytics_dashboard(
            model,
            self.config['training_data'],
            self.config['target_column']
        )

        # Save model and documentation
        model_path = self._save_model(model, model_type)
        doc_path = self._save_documentation(doc, model_type)

        # Create endpoint
        self._create_endpoint(endpoint, model_type)

        # Register deployment
        deployment_info = {
            'model_type': model_type,
            'endpoint': endpoint,
            'model_path': model_path,
            'doc_path': doc_path,
            'deployed_at': datetime.now().isoformat(),
            'validation': validation if validate else None,
            'optimization': optimization,
            'status': 'active'
        }
        
        self.models[model_type] = deployment_info
        self.deployment_history.append(deployment_info)

        return {
            'deployment_info': deployment_info,
            'timestamp': datetime.now().isoformat()
        }

    def _save_model(self, model: Any, model_type: str) -> str:
        """Enhanced model saving with versioning"""
        model_dir = os.path.join(
            self.config['model_directory'],
            f"{model_type}_{datetime.now().strftime('%Y%m%d_%H%M%S')}.pkl"
        )
        
        with open(model_dir, 'wb') as f:
            pickle.dump(model, f)
        
        return model_dir

    def _save_documentation(self, doc: Dict[str, Any], model_type: str) -> str:
        """Enhanced documentation saving"""
        doc_dir = os.path.join(
            self.config['doc_directory'],
            f"{model_type}_{datetime.now().strftime('%Y%m%d_%H%M%S')}.json"
        )
        
        with open(doc_dir, 'w') as f:
            json.dump(doc, f, indent=4)
        
        return doc_dir

    def _create_endpoint(self, endpoint: str, model_type: str) -> None:
        """Enhanced endpoint creation"""
        @self.app.post(f"/{endpoint}")
        async def predict(request: Dict[str, Any]) -> Dict[str, Any]:
            try:
                # Load model
                with open(self.models[model_type]['model_path'], 'rb') as f:
                    model = pickle.load(f)
                
                # Prepare data
                data = pd.DataFrame([request])
                
                # Validate input
                if not self._validate_input(data, model_type):
                    raise HTTPException(
                        status_code=400,
                        detail="Invalid input data"
                    )
                
                # Make prediction
                prediction = model.predict(data)
                
                # Log prediction
                self._log_prediction(model_type, request, prediction)
                
                # Update metrics
                self._update_metrics(model_type, prediction)
                
                return {
                    'prediction': prediction.tolist(),
                    'model_type': model_type,
                    'timestamp': datetime.now().isoformat()
                }
            except Exception as e:
                raise HTTPException(
                    status_code=500,
                    detail=str(e)
                )

    def _validate_input(self, data: pd.DataFrame, model_type: str) -> bool:
        """Enhanced input validation"""
        # Check required features
        required_features = self.config['required_features'][model_type]
        missing_features = [f for f in required_features if f not in data.columns]
        
        if missing_features:
            return False
        
        # Check data types
        for col, dtype in self.config['feature_types'][model_type].items():
            if col in data.columns:
                if data[col].dtype != dtype:
                    return False
        
        # Check for outliers
        outliers = self._detect_outliers(data)
        if outliers:
            return False
        
        return True

    def _detect_outliers(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Detect outliers in input data"""
        outliers = {}
        
        for col in data.select_dtypes(include=['number']).columns:
            # Calculate IQR
            Q1 = data[col].quantile(0.25)
            Q3 = data[col].quantile(0.75)
            IQR = Q3 - Q1
            
            # Define bounds
            lower_bound = Q1 - 1.5 * IQR
            upper_bound = Q3 + 1.5 * IQR
            
            # Find outliers
            outliers[col] = {
                'lower': lower_bound,
                'upper': upper_bound,
                'outliers': data[(data[col] < lower_bound) | (data[col] > upper_bound)].index.tolist()
            }
        
        return outliers

    def _log_prediction(self, model_type: str, 
                       request: Dict[str, Any], 
                       prediction: Any) -> None:
        """Enhanced prediction logging"""
        log_entry = {
            'model_type': model_type,
            'request': request,
            'prediction': prediction.tolist(),
            'timestamp': datetime.now().isoformat()
        }
        
        # Save to prediction log
        log_dir = os.path.join(
            self.config['log_directory'],
            f"predictions_{datetime.now().strftime('%Y%m%d')}.jsonl"
        )
        
        with open(log_dir, 'a') as f:
            f.write(json.dumps(log_entry) + '\n')

    def _update_metrics(self, model_type: str, prediction: Any) -> None:
        """Update model metrics"""
        if model_type not in self.model_metrics:
            self.model_metrics[model_type] = {
                'predictions': [],
                'latency': [],
                'throughput': [],
                'timestamp': datetime.now().isoformat()
            }
        
        self.model_metrics[model_type]['predictions'].append(prediction)
        
        # Calculate metrics
        metrics = self._calculate_metrics(model_type)
        
        # Update metrics
        self.model_metrics[model_type].update(metrics)

    def _calculate_metrics(self, model_type: str) -> Dict[str, Any]:
        """Calculate model metrics"""
        predictions = self.model_metrics[model_type]['predictions']
        
        if not predictions:
            return {}

        # Calculate prediction statistics
        stats = {
            'mean': np.mean(predictions),
            'std': np.std(predictions),
            'min': np.min(predictions),
            'max': np.max(predictions),
            'count': len(predictions)
        }

        # Calculate performance metrics
        performance = self.analytics.analyze_model_performance(
            self._load_model(model_type),
            self.config['monitoring_data'],
            self.config['target_column']
        )

        return {
            'stats': stats,
            'performance': performance,
            'timestamp': datetime.now().isoformat()
        }

    def create_batch_endpoint(self, model_type: str) -> None:
        """Enhanced batch prediction endpoint"""
        @self.app.post(f"/{model_type}/batch")
        async def batch_predict(request: List[Dict[str, Any]]) -> Dict[str, Any]:
            try:
                # Load model
                with open(self.models[model_type]['model_path'], 'rb') as f:
                    model = pickle.load(f)
                
                # Prepare data
                data = pd.DataFrame(request)
                
                # Validate input
                if not self._validate_input(data, model_type):
                    raise HTTPException(
                        status_code=400,
                        detail="Invalid input data"
                    )
                
                # Make predictions
                predictions = model.predict(data)
                
                # Log predictions
                for req, pred in zip(request, predictions):
                    self._log_prediction(model_type, req, pred)
                
                # Update metrics
                self._update_metrics(model_type, predictions)
                
                return {
                    'predictions': predictions.tolist(),
                    'model_type': model_type,
                    'timestamp': datetime.now().isoformat()
                }
            except Exception as e:
                raise HTTPException(
                    status_code=500,
                    detail=str(e)
                )

    def create_model_versioning(self, model_type: str) -> Dict[str, Any]:
        """Enhanced model versioning"""
        versions = []
        
        # Get all model versions
        model_dir = self.config['model_directory']
        for file in os.listdir(model_dir):
            if file.startswith(f"{model_type}_") and file.endswith('.pkl'):
                version = {
                    'filename': file,
                    'timestamp': file.split('_')[1].split('.')[0],
                    'size': os.path.getsize(os.path.join(model_dir, file)),
                    'metrics': self._get_version_metrics(file)
                }
                versions.append(version)
        
        return {
            'model_type': model_type,
            'versions': versions,
            'current_version': self.models.get(model_type, {}).get('model_path', '').split('/')[-1],
            'timestamp': datetime.now().isoformat()
        }

    def _get_version_metrics(self, model_file: str) -> Dict[str, Any]:
        """Get metrics for a specific model version"""
        try:
            with open(os.path.join(self.config['model_directory'], model_file), 'rb') as f:
                model = pickle.load(f)
            
            # Calculate metrics
            metrics = self.analytics.analyze_model_performance(
                model,
                self.config['validation_data'],
                self.config['target_column']
            )
            
            return metrics
        except:
            return {}

    def create_model_monitoring(self, model_type: str) -> Dict[str, Any]:
        """Enhanced model monitoring"""
        # Load current model
        with open(self.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Get model metrics
        metrics = self.analytics.analyze_model_performance(
            model,
            self.config['monitoring_data'],
            self.config['target_column']
        )
        
        # Get prediction latency
        latency = self._measure_latency(model_type)
        
        # Get throughput
        throughput = self._measure_throughput(model_type)
        
        return {
            'model_type': model_type,
            'metrics': metrics,
            'latency': latency,
            'throughput': throughput,
            'status': 'active',
            'timestamp': datetime.now().isoformat()
        }

    def _measure_latency(self, model_type: str) -> float:
        """Enhanced latency measurement"""
        import time
        
        # Load model
        with open(self.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type)
        
        # Measure latency
        start_time = time.time()
        _ = model.predict(test_data)
        end_time = time.time()
        
        return end_time - start_time

    def _measure_throughput(self, model_type: str) -> float:
        """Enhanced throughput measurement"""
        import time
        
        # Load model
        with open(self.models[model_type]['model_path'], 'rb') as f:
            model = pickle.load(f)
        
        # Generate test data
        test_data = self._generate_test_data(model_type, batch_size=1000)
        
        # Measure throughput
        start_time = time.time()
        _ = model.predict(test_data)
        end_time = time.time()
        
        return len(test_data) / (end_time - start_time)

    def _generate_test_data(self, model_type: str, batch_size: int = 1) -> pd.DataFrame:
        """Enhanced test data generation"""
        # Get feature names and types
        feature_names = self.config['feature_names'][model_type]
        feature_types = self.config['feature_types'][model_type]
        
        # Generate random data
        data = {}
        for feature in feature_names:
            if feature_types[feature] == 'number':
                data[feature] = np.random.rand(batch_size)
            else:
                data[feature] = [f"test_{i}" for i in range(batch_size)]
        
        return pd.DataFrame(data)

    def create_deployment_dashboard(self) -> Dict[str, Any]:
        """Enhanced deployment dashboard"""
        dashboard = {
            'models': {},
            'metrics': {},
            'history': {},
            'timestamp': datetime.now().isoformat()
        }
        
        # Add model information
        for model_type, info in self.models.items():
            dashboard['models'][model_type] = {
                'status': info['status'],
                'endpoint': info['endpoint'],
                'deployed_at': info['deployed_at']
            }
        
        # Add metrics
        for model_type in self.models.keys():
            metrics = self.create_model_monitoring(model_type)
            dashboard['metrics'][model_type] = metrics
        
        # Add deployment history
        dashboard['history'] = self.deployment_history
        
        return dashboard

    def create_deployment_report(self, model_type: str) -> Dict[str, Any]:
        """Enhanced deployment report"""
        # Get deployment info
        deployment = self.models.get(model_type, {})
        
        # Get validation results
        validation = deployment.get('validation', None)
        
        # Get optimization results
        optimization = deployment.get('optimization', None)
        
        # Get monitoring metrics
        monitoring = self.create_model_monitoring(model_type)
        
        # Get prediction logs
        logs = self._get_prediction_logs(model_type)
        
        # Get model metrics
        metrics = self.model_metrics.get(model_type, {})
        
        return {
            'deployment_info': deployment,
            'validation': validation,
            'optimization': optimization,
            'monitoring': monitoring,
            'prediction_logs': logs,
            'metrics': metrics,
            'timestamp': datetime.now().isoformat()
        }

    def _get_prediction_logs(self, model_type: str) -> List[Dict[str, Any]]:
        """Enhanced prediction log retrieval"""
        logs = []
        
        # Get today's log file
        log_dir = os.path.join(
            self.config['log_directory'],
            f"predictions_{datetime.now().strftime('%Y%m%d')}.jsonl"
        )
        
        if os.path.exists(log_dir):
            with open(log_dir, 'r') as f:
                for line in f:
                    log = json.loads(line)
                    if log['model_type'] == model_type:
                        logs.append(log)
        
        return logs
