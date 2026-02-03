import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from pathlib import Path
from datetime import datetime
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelDocumentationDataset(Dataset):
    """Dataset for model documentation"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelDocumentationModel(BaseModel):
    """Base class for model documentation"""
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
        self.documentation = {}
        
    def create_documentation(self, 
                           model: nn.Module,
                           training_history: Dict[str, Any],
                           validation_metrics: Dict[str, Any],
                           output_path: str = None) -> Dict[str, Any]:
        """Create model documentation"""
        # Create documentation directory
        doc_dir = Path(output_path) if output_path else Path('documentation')
        doc_dir.mkdir(exist_ok=True)
        
        # Create documentation
        documentation = {
            'model_info': self.create_model_info(model),
            'training_info': self.create_training_info(training_history),
            'validation_info': self.create_validation_info(validation_metrics),
            'performance_metrics': self.create_performance_metrics(model),
            'architecture': self.create_architecture_info(model),
            'dependencies': self.create_dependencies_info(),
            'usage_examples': self.create_usage_examples(model),
            'limitations': self.create_limitations_info(model),
            'timestamp': datetime.now().isoformat()
        }
        
        # Save documentation
        if output_path:
            self.save_documentation(documentation, output_path)
            
        return documentation
        
    def create_model_info(self, model: nn.Module) -> Dict[str, Any]:
        """Create model information"""
        return {
            'model_type': self.model_type,
            'dataset_type': self.dataset_type,
            'version': self.version,
            'framework': 'PyTorch',
            'framework_version': torch.__version__,
            'input_shape': self.config['input_shape'],
            'output_shape': self.config['output_shape'],
            'num_parameters': sum(p.numel() for p in model.parameters())
        }
        
    def create_training_info(self, 
                           training_history: Dict[str, Any]) -> Dict[str, Any]:
        """Create training information"""
        return {
            'training_time': training_history['training_time'],
            'epochs': training_history['epochs'],
            'batch_size': training_history['batch_size'],
            'learning_rate': training_history['learning_rate'],
            'optimizer': training_history['optimizer'],
            'loss_function': training_history['loss_function'],
            'metrics': training_history['metrics'],
            'training_curve': training_history['training_curve']
        }
        
    def create_validation_info(self, 
                             validation_metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Create validation information"""
        return {
            'accuracy': validation_metrics['accuracy'],
            'precision': validation_metrics['precision'],
            'recall': validation_metrics['recall'],
            'f1_score': validation_metrics['f1_score'],
            'roc_auc': validation_metrics['roc_auc'],
            'confusion_matrix': validation_metrics['confusion_matrix']
        }
        
    def create_performance_metrics(self, model: nn.Module) -> Dict[str, Any]:
        """Create performance metrics"""
        # Get model size
        model_size = sum(p.numel() * p.element_size() for p in model.parameters())
        
        # Get inference time
        inference_time = self.measure_inference_time(model)
        
        # Get memory usage
        memory_usage = self.measure_memory_usage(model)
        
        return {
            'model_size': model_size,
            'inference_time': inference_time,
            'memory_usage': memory_usage,
            'throughput': self.calculate_throughput(model)
        }
        
    def create_architecture_info(self, model: nn.Module) -> Dict[str, Any]:
        """Create architecture information"""
        architecture = {}
        
        for name, module in model.named_modules():
            if isinstance(module, nn.Module):
                architecture[name] = {
                    'type': type(module).__name__,
                    'parameters': sum(p.numel() for p in module.parameters()),
                    'input_shape': self.get_input_shape(module),
                    'output_shape': self.get_output_shape(module)
                }
        
        return architecture
        
    def create_dependencies_info(self) -> Dict[str, Any]:
        """Create dependencies information"""
        return {
            'python_version': sys.version,
            'torch_version': torch.__version__,
            'numpy_version': np.__version__,
            'pandas_version': pd.__version__,
            'scikit_learn_version': sklearn.__version__
        }
        
    def create_usage_examples(self, model: nn.Module) -> Dict[str, Any]:
        """Create usage examples"""
        return {
            'training_example': self.create_training_example(model),
            'prediction_example': self.create_prediction_example(model),
            'evaluation_example': self.create_evaluation_example(model)
        }
        
    def create_limitations_info(self, model: nn.Module) -> Dict[str, Any]:
        """Create limitations information"""
        return {
            'data_requirements': self.get_data_requirements(model),
            'performance_limits': self.get_performance_limits(model),
            'known_issues': self.get_known_issues(model),
            'best_practices': self.get_best_practices(model)
        }
        
    def measure_inference_time(self, model: nn.Module) -> float:
        """Measure inference time"""
        import time
        
        # Generate test input
        test_input = torch.randn(1, *self.config['input_shape']).to(self.device)
        
        # Measure inference time
        start_time = time.time()
        with torch.no_grad():
            _ = model(test_input)
        end_time = time.time()
        
        return end_time - start_time
        
    def measure_memory_usage(self, model: nn.Module) -> float:
        """Measure memory usage"""
        # Get model size
        model_size = sum(p.numel() * p.element_size() for p in model.parameters())
        
        # Get memory usage
        memory_usage = torch.cuda.memory_allocated() if torch.cuda.is_available() else 0
        
        return memory_usage
        
    def calculate_throughput(self, model: nn.Module) -> float:
        """Calculate throughput"""
        # Generate test batch
        batch_size = self.config['batch_size']
        test_input = torch.randn(batch_size, *self.config['input_shape']).to(self.device)
        
        # Measure throughput
        start_time = time.time()
        with torch.no_grad():
            for _ in range(100):
                _ = model(test_input)
        end_time = time.time()
        
        return batch_size / ((end_time - start_time) / 100)
        
    def get_input_shape(self, module: nn.Module) -> List[int]:
        """Get input shape"""
        if hasattr(module, 'in_features'):
            return [module.in_features]
        elif hasattr(module, 'in_channels'):
            return [module.in_channels]
        else:
            return []
        
    def get_output_shape(self, module: nn.Module) -> List[int]:
        """Get output shape"""
        if hasattr(module, 'out_features'):
            return [module.out_features]
        elif hasattr(module, 'out_channels'):
            return [module.out_channels]
        else:
            return []
        
    def create_training_example(self, model: nn.Module) -> str:
        """Create training example"""
        example = f"""
        # Import required libraries
        import torch
        import torch.nn as nn
        import torch.optim as optim
        from torch.utils.data import DataLoader
        from sklearn.preprocessing import StandardScaler
        
        # Create dataset
        scaler = StandardScaler()
        X_train = scaler.fit_transform(X_train)
        
        # Create model
        model = {self.model_type}()
        
        # Create optimizer
        optimizer = optim.Adam(model.parameters(), lr={self.config['learning_rate']})
        
        # Create loss function
        criterion = nn.CrossEntropyLoss()
        
        # Training loop
        for epoch in range({self.config['epochs']}):
            for X_batch, y_batch in train_loader:
                optimizer.zero_grad()
                outputs = model(X_batch)
                loss = criterion(outputs, y_batch)
                loss.backward()
                optimizer.step()
        """
        
        return example
        
    def create_prediction_example(self, model: nn.Module) -> str:
        """Create prediction example"""
        example = f"""
        # Import required libraries
        import torch
        from sklearn.preprocessing import StandardScaler
        
        # Create scaler
        scaler = StandardScaler()
        
        # Load model
        model = {self.model_type}()
        model.load_state_dict(torch.load('model.pth'))
        model.eval()
        
        # Preprocess input
        input_data = scaler.transform(input_data)
        input_tensor = torch.FloatTensor(input_data)
        
        # Get prediction
        with torch.no_grad():
            output = model(input_tensor)
            prediction = output.argmax(dim=1)
        """
        
        return example
        
    def create_evaluation_example(self, model: nn.Module) -> str:
        """Create evaluation example"""
        example = f"""
        # Import required libraries
        import torch
        import torch.nn as nn
        from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
        
        # Create model
        model = {self.model_type}()
        model.load_state_dict(torch.load('model.pth'))
        model.eval()
        
        # Create loss function
        criterion = nn.CrossEntropyLoss()
        
        # Evaluate model
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in test_loader:
                outputs = model(X_batch)
                _, preds = outputs.max(1)
                all_preds.extend(preds.cpu().numpy())
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate metrics
        accuracy = accuracy_score(all_labels, all_preds)
        precision = precision_score(all_labels, all_preds, average='weighted')
        recall = recall_score(all_labels, all_preds, average='weighted')
        f1 = f1_score(all_labels, all_preds, average='weighted')
        """
        
        return example
        
    def get_data_requirements(self, model: nn.Module) -> Dict[str, Any]:
        """Get data requirements"""
        return {
            'input_shape': self.config['input_shape'],
            'output_shape': self.config['output_shape'],
            'data_types': self.config['data_types'],
            'data_ranges': self.config['data_ranges'],
            'required_features': self.config['required_features']
        }
        
    def get_performance_limits(self, model: nn.Module) -> Dict[str, Any]:
        """Get performance limits"""
        return {
            'max_batch_size': self.config['max_batch_size'],
            'min_inference_time': self.config['min_inference_time'],
            'max_memory_usage': self.config['max_memory_usage'],
            'throughput_limit': self.config['throughput_limit']
        }
        
    def get_known_issues(self, model: nn.Module) -> List[str]:
        """Get known issues"""
        return [
            "Model may not perform well with imbalanced datasets",
            "Requires proper data preprocessing",
            "May need fine-tuning for specific use cases"
        ]
        
    def get_best_practices(self, model: nn.Module) -> List[str]:
        """Get best practices"""
        return [
            "Always preprocess data before training",
            "Use appropriate batch size for training",
            "Monitor learning rate during training",
            "Validate model performance regularly",
            "Keep model documentation updated"
        ]
        
    def save_documentation(self, documentation: Dict[str, Any], output_path: str) -> None:
        """Save documentation"""
        # Create output directory
        doc_dir = Path(output_path)
        doc_dir.mkdir(exist_ok=True)
        
        # Save documentation as JSON
        with open(doc_dir / 'documentation.json', 'w') as f:
            json.dump(documentation, f, indent=4)
            
        # Save documentation as Markdown
        with open(doc_dir / 'documentation.md', 'w') as f:
            f.write(self.create_markdown_documentation(documentation))
            
    def create_markdown_documentation(self, documentation: Dict[str, Any]) -> str:
        """Create markdown documentation"""
        md = f"""# Model Documentation
        
        ## Model Information
        - Model Type: {documentation['model_info']['model_type']}
        - Dataset Type: {documentation['model_info']['dataset_type']}
        - Version: {documentation['model_info']['version']}
        - Framework: {documentation['model_info']['framework']}
        - Parameters: {documentation['model_info']['num_parameters']}
        
        ## Training Information
        - Training Time: {documentation['training_info']['training_time']}
        - Epochs: {documentation['training_info']['epochs']}
        - Batch Size: {documentation['training_info']['batch_size']}
        - Learning Rate: {documentation['training_info']['learning_rate']}
        
        ## Validation Metrics
        - Accuracy: {documentation['validation_info']['accuracy']:.4f}
        - Precision: {documentation['validation_info']['precision']:.4f}
        - Recall: {documentation['validation_info']['recall']:.4f}
        - F1 Score: {documentation['validation_info']['f1_score']:.4f}
        
        ## Performance Metrics
        - Model Size: {documentation['performance_metrics']['model_size']} bytes
        - Inference Time: {documentation['performance_metrics']['inference_time']:.4f} s
        - Memory Usage: {documentation['performance_metrics']['memory_usage']} bytes
        - Throughput: {documentation['performance_metrics']['throughput']:.4f} samples/s
        
        ## Architecture
        {self.create_architecture_table(documentation['architecture'])}
        
        ## Dependencies
        - Python: {documentation['dependencies']['python_version']}
        - PyTorch: {documentation['dependencies']['torch_version']}
        - NumPy: {documentation['dependencies']['numpy_version']}
        - Pandas: {documentation['dependencies']['pandas_version']}
        - Scikit-learn: {documentation['dependencies']['scikit_learn_version']}
        
        ## Usage Examples
        {self.create_examples_section(documentation['usage_examples'])}
        
        ## Limitations
        {self.create_limitations_section(documentation['limitations'])}
        
        ## Timestamp
        {documentation['timestamp']}
        """
        
        return md
        
    def create_architecture_table(self, architecture: Dict[str, Any]) -> str:
        """Create architecture table"""
        table = """
        ## Architecture
        
        | Layer | Type | Parameters | Input Shape | Output Shape |
        |-------|------|------------|-------------|--------------|
        """
        
        for name, info in architecture.items():
            table += f"| {name} | {info['type']} | {info['parameters']} | {info['input_shape']} | {info['output_shape']} |\n"
            
        return table
        
    def create_examples_section(self, examples: Dict[str, Any]) -> str:
        """Create examples section"""
        section = """
        ## Usage Examples
        
        ### Training Example
        ```python
        {examples['training_example']}
        ```
        
        ### Prediction Example
        ```python
        {examples['prediction_example']}
        ```
        
        ### Evaluation Example
        ```python
        {examples['evaluation_example']}
        ```
        """
        
        return section
        
    def create_limitations_section(self, limitations: Dict[str, Any]) -> str:
        """Create limitations section"""
        section = """
        ## Limitations
        
        ### Data Requirements
        - Input Shape: {limitations['data_requirements']['input_shape']}
        - Output Shape: {limitations['data_requirements']['output_shape']}
        - Data Types: {limitations['data_requirements']['data_types']}
        - Data Ranges: {limitations['data_requirements']['data_ranges']}
        - Required Features: {limitations['data_requirements']['required_features']}
        
        ### Performance Limits
        - Max Batch Size: {limitations['performance_limits']['max_batch_size']}
        - Min Inference Time: {limitations['performance_limits']['min_inference_time']}
        - Max Memory Usage: {limitations['performance_limits']['max_memory_usage']}
        - Throughput Limit: {limitations['performance_limits']['throughput_limit']}
        
        ### Known Issues
        {self.create_issues_list(limitations['known_issues'])}
        
        ### Best Practices
        {self.create_practices_list(limitations['best_practices'])}
        """
        
        return section
        
    def create_issues_list(self, issues: List[str]) -> str:
        """Create issues list"""
        return "\n".join([f"- {issue}" for issue in issues])
        
    def create_practices_list(self, practices: List[str]) -> str:
        """Create practices list"""
        return "\n".join([f"- {practice}" for practice in practices])
