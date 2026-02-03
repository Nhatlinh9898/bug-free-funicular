import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.jit
import torch.onnx
import onnx
import onnxruntime
import tensorflow as tf
import tensorflowjs as tfjs
import mlflow
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelDeploymentModel(BaseModel):
    """Base class for model deployment"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'torch'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        self.deployment_config = {}
        
    def optimize_model(self, model: nn.Module) -> nn.Module:
        """Optimize model for deployment"""
        if self.model_type == 'torch':
            # Convert to TorchScript
            scripted_model = torch.jit.script(model)
            
            # Optimize for inference
            optimized_model = torch.jit.optimize_for_inference(scripted_model)
            
            return optimized_model
        elif self.model_type == 'onnx':
            # Export to ONNX
            dummy_input = torch.randn(1, *self.config['input_shape'])
            torch.onnx.export(
                model,
                dummy_input,
                self.config['onnx_path'],
                export_params=True,
                opset_version=11,
                do_constant_folding=True,
                input_names=['input'],
                output_names=['output'],
                dynamic_axes={'input': {0: 'batch_size'}, 'output': {0: 'batch_size'}}
            )
            
            # Optimize ONNX model
            model = onnx.load(self.config['onnx_path'])
            onnx.checker.check_model(model)
            
            return model
        elif self.model_type == 'tensorflow':
            # Convert to TensorFlow
            model = tf.keras.models.clone_model(model)
            model.compile(
                optimizer=self.config['optimizer'],
                loss=self.config['loss'],
                metrics=self.config['metrics']
            )
            
            return model
        else:  # tensorflowjs
            # Convert to TensorFlow.js
            tfjs.converters.save_keras_model(model, self.config['tfjs_path'])
            
            return model
        
    def deploy_model(self, 
                    model: Any,
                    deployment_type: str = 'local') -> Dict[str, Any]:
        """Deploy model"""
        if deployment_type == 'local':
            return self.deploy_local(model)
        elif deployment_type == 'cloud':
            return self.deploy_cloud(model)
        else:  # edge
            return self.deploy_edge(model)
        
    def deploy_local(self, model: Any) -> Dict[str, Any]:
        """Deploy model locally"""
        if self.model_type == 'torch':
            # Save TorchScript model
            torch.jit.save(model, self.config['torch_path'])
            
        elif self.model_type == 'onnx':
            # Save ONNX model
            onnx.save(model, self.config['onnx_path'])
            
        elif self.model_type == 'tensorflow':
            # Save TensorFlow model
            model.save(self.config['tf_path'])
            
        else:  # tensorflowjs
            # Save TensorFlow.js model
            tfjs.converters.save_keras_model(model, self.config['tfjs_path'])
        
        return {
            'deployment_type': 'local',
            'model_path': self.config[f'{self.model_type}_path'],
            'timestamp': datetime.now().isoformat()
        }
        
    def deploy_cloud(self, model: Any) -> Dict[str, Any]:
        """Deploy model to cloud"""
        # Log model with MLflow
        with mlflow.start_run():
            if self.model_type == 'torch':
                mlflow.pytorch.log_model(model, 'model')
            elif self.model_type == 'tensorflow':
                mlflow.tensorflow.log_model(model, 'model')
            
            # Log deployment config
            mlflow.log_params(self.deployment_config)
            
            # Get model URI
            model_uri = mlflow.get_artifact_uri()
            
        return {
            'deployment_type': 'cloud',
            'model_uri': model_uri,
            'timestamp': datetime.now().isoformat()
        }
        
    def deploy_edge(self, model: Any) -> Dict[str, Any]:
        """Deploy model to edge devices"""
        if self.model_type == 'torch':
            # Convert to TorchScript
            scripted_model = torch.jit.script(model)
            
            # Optimize for mobile
            optimized_model = torch.jit.optimize_for_mobile(scripted_model)
            
            # Save optimized model
            optimized_model._save_for_lite_interpreter(self.config['torch_path'])
            
        elif self.model_type == 'tensorflow':
            # Convert to TensorFlow Lite
            converter = tf.lite.TFLiteConverter.from_keras_model(model)
            tflite_model = converter.convert()
            
            # Save TFLite model
            with open(self.config['tflite_path'], 'wb') as f:
                f.write(tflite_model)
        
        return {
            'deployment_type': 'edge',
            'model_path': self.config[f'{self.model_type}_path'],
            'timestamp': datetime.now().isoformat()
        }
        
    def create_api(self, model: Any) -> Any:
        """Create API for deployed model"""
        from fastapi import FastAPI
        from pydantic import BaseModel
        import uvicorn
        
        app = FastAPI()
        
        class PredictionRequest(BaseModel):
            features: List[float]
            
        @app.post("/predict")
        async def predict(request: PredictionRequest):
            # Preprocess input
            input_data = np.array(request.features).reshape(1, -1)
            input_data = self.scaler.transform(input_data)
            
            # Get prediction
            if self.model_type == 'torch':
                input_tensor = torch.FloatTensor(input_data).to(self.device)
                with torch.no_grad():
                    output = model(input_tensor)
                prediction = output.argmax().item()
                
            elif self.model_type == 'tensorflow':
                prediction = model.predict(input_data).argmax()
                
            return {
                'prediction': prediction,
                'timestamp': datetime.now().isoformat()
            }
            
        return app
        
    def create_container(self, model: Any) -> Dict[str, Any]:
        """Create container for deployed model"""
        # Create Dockerfile
        dockerfile = f"""
        FROM python:3.8-slim
        
        WORKDIR /app
        
        RUN pip install torch=={self.config['torch_version']} \
            && pip install tensorflow=={self.config['tensorflow_version']} \
            && pip install fastapi=={self.config['fastapi_version']} \
            && pip install uvicorn=={self.config['uvicorn_version']}
        
        COPY . /app
        
        CMD ["uvicorn", "api:app", "--host", "0.0.0.0", "--port", "8000"]
        """
        
        # Save Dockerfile
        with open('Dockerfile', 'w') as f:
            f.write(dockerfile)
            
        # Build and push container
        import docker
        client = docker.from_env()
        
        image, _ = client.images.build(
            path='.',
            dockerfile='Dockerfile',
            tag=self.config['image_name']
        )
        
        return {
            'image_name': self.config['image_name'],
            'image_id': image.id,
            'timestamp': datetime.now().isoformat()
        }
        
    def monitor_deployment(self, 
                          model: Any,
                          deployment_info: Dict[str, Any]) -> Dict[str, Any]:
        """Monitor deployed model"""
        # Initialize monitoring metrics
        metrics = {
            'latency': [],
            'throughput': [],
            'resource_usage': [],
            'error_rate': []
        }
        
        # Start monitoring
        import time
        start_time = time.time()
        
        for _ in range(self.config['monitoring_duration']):
            # Get metrics
            latency = self.measure_latency(model)
            throughput = self.measure_throughput(model)
            resource_usage = self.measure_resource_usage()
            error_rate = self.measure_error_rate()
            
            # Store metrics
            metrics['latency'].append(latency)
            metrics['throughput'].append(throughput)
            metrics['resource_usage'].append(resource_usage)
            metrics['error_rate'].append(error_rate)
            
            # Check for alerts
            if self.check_alerts(metrics):
                self.send_alert(metrics)
            
            # Wait for next measurement
            time.sleep(self.config['monitoring_interval'])
        
        # Calculate summary statistics
        summary = {
            'avg_latency': np.mean(metrics['latency']),
            'avg_throughput': np.mean(metrics['throughput']),
            'avg_resource_usage': np.mean(metrics['resource_usage']),
            'avg_error_rate': np.mean(metrics['error_rate'])
        }
        
        return {
            'deployment_info': deployment_info,
            'metrics': metrics,
            'summary': summary,
            'timestamp': datetime.now().isoformat()
        }
        
    def measure_latency(self, model: Any) -> float:
        """Measure model latency"""
        import time
        
        # Generate test input
        test_input = self.generate_test_input()
        
        # Measure inference time
        start_time = time.time()
        _ = self.get_prediction(model, test_input)
        end_time = time.time()
        
        return end_time - start_time
        
    def measure_throughput(self, model: Any) -> float:
        """Measure model throughput"""
        import time
        
        # Generate batch of test inputs
        batch_size = self.config['batch_size']
        test_inputs = [self.generate_test_input() for _ in range(batch_size)]
        
        # Measure inference time for batch
        start_time = time.time()
        for input_data in test_inputs:
            _ = self.get_prediction(model, input_data)
        end_time = time.time()
        
        return batch_size / (end_time - start_time)
        
    def measure_resource_usage(self) -> Dict[str, float]:
        """Measure resource usage"""
        import psutil
        import os
        
        # Get process ID
        process = psutil.Process(os.getpid())
        
        return {
            'memory_usage': process.memory_info().rss / 1024 / 1024,  # Convert to MB
            'cpu_usage': process.cpu_percent(interval=0.1),
            'gpu_usage': torch.cuda.memory_allocated() / 1024 / 1024 if torch.cuda.is_available() else 0  # Convert to MB
        }
        
    def measure_error_rate(self) -> float:
        """Measure error rate"""
        # Generate test inputs
        test_inputs = [self.generate_test_input() for _ in range(self.config['error_test_size'])]
        
        # Get predictions
        predictions = [self.get_prediction(self.model, input_data) for input_data in test_inputs]
        
        # Calculate error rate
        errors = sum(1 for pred in predictions if pred is None)
        
        return errors / len(predictions)
        
    def check_alerts(self, metrics: Dict[str, Any]) -> bool:
        """Check for alerts based on metrics"""
        alerts = False
        
        # Check latency
        if np.mean(metrics['latency']) > self.config['latency_threshold']:
            alerts = True
            
        # Check throughput
        if np.mean(metrics['throughput']) < self.config['throughput_threshold']:
            alerts = True
            
        # Check resource usage
        if np.mean(metrics['resource_usage'][0]) > self.config['memory_threshold'] or \
           np.mean(metrics['resource_usage'][1]) > self.config['cpu_threshold'] or \
           np.mean(metrics['resource_usage'][2]) > self.config['gpu_threshold']:
            alerts = True
            
        # Check error rate
        if np.mean(metrics['error_rate']) > self.config['error_threshold']:
            alerts = True
            
        return alerts
        
    def send_alert(self, metrics: Dict[str, Any]) -> None:
        """Send alert based on metrics"""
        # Create alert message
        message = f"""
        Model Deployment Alert
        Timestamp: {datetime.now().isoformat()}
        
        Metrics:
        - Latency: {np.mean(metrics['latency']):.2f} s
        - Throughput: {np.mean(metrics['throughput']):.2f} req/s
        - Memory Usage: {np.mean(metrics['resource_usage'][0]):.2f} MB
        - CPU Usage: {np.mean(metrics['resource_usage'][1]):.2f}%
        - GPU Usage: {np.mean(metrics['resource_usage'][2]):.2f} MB
        - Error Rate: {np.mean(metrics['error_rate']):.2f}%
        """
        
        # Send alert
        import smtplib
        from email.mime.text import MIMEText
        
        msg = MIMEText(message)
        msg['Subject'] = 'Model Deployment Alert'
        msg['From'] = self.config['alert_email_from']
        msg['To'] = self.config['alert_email_to']
        
        with smtplib.SMTP(self.config['smtp_server'], self.config['smtp_port']) as server:
            server.login(self.config['smtp_user'], self.config['smtp_password'])
            server.sendmail(
                self.config['alert_email_from'],
                self.config['alert_email_to'],
                msg.as_string()
            )
