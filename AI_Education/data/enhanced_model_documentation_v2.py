import json
import pandas as pd
import numpy as np
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from ai_ml import AIMLIntegration
from model_validation import ModelValidator
from model_testing import ModelTester
from model_optimization import ModelOptimizer
from enhanced_model_deployment import EnhancedModelDeployment
from enhanced_model_monitoring import EnhancedModelMonitor

class EnhancedModelDocumentation:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.ai_ml = AIMLIntegration(dataset_type, version)
        self.validator = ModelValidator(dataset_type, version)
        self.tester = ModelTester(dataset_type, version)
        self.optimizer = ModelOptimizer(dataset_type, version)
        self.deployment = EnhancedModelDeployment(dataset_type, version)
        self.monitor = EnhancedModelMonitor(dataset_type, version)
        self.documents = {}

    def create_model_documentation(self, model: Any, 
                                 data: pd.DataFrame, 
                                 target: str) -> Dict[str, Any]:
        """Enhanced model documentation"""
        # Get model information
        model_info = self._get_model_info(model)
        
        # Get data information
        data_info = self._get_data_info(data)
        
        # Get validation results
        validation = self.validator.create_validation_report(
            model,
            data,
            target
        )
        
        # Get testing results
        testing = self.tester.create_test_report(
            model,
            data,
            target
        )
        
        # Get optimization results
        optimization = self.optimizer.create_optimization_report(
            model,
            data,
            target
        )
        
        # Get deployment information
        deployment = self.deployment.create_deployment_report(
            model.__class__.__name__
        )
        
        # Get monitoring information
        monitoring = self.monitor.create_model_health_report(
            model.__class__.__name__
        )
        
        # Get feature importance
        feature_importance = self._get_feature_importance(model, data)
        
        # Get model architecture
        architecture = self._get_model_architecture(model)
        
        # Get model lineage
        lineage = self._get_model_lineage(model)
        
        return {
            'model_info': model_info,
            'data_info': data_info,
            'validation': validation,
            'testing': testing,
            'optimization': optimization,
            'deployment': deployment,
            'monitoring': monitoring,
            'feature_importance': feature_importance,
            'architecture': architecture,
            'lineage': lineage,
            'timestamp': datetime.now().isoformat()
        }

    def _get_model_info(self, model: Any) -> Dict[str, Any]:
        """Enhanced model information"""
        return {
            'class': model.__class__.__name__,
            'module': model.__module__,
            'version': self.version,
            'parameters': model.get_params(),
            'timestamp': datetime.now().isoformat(),
            'dependencies': self._get_dependencies()
        }

    def _get_dependencies(self) -> Dict[str, str]:
        """Get installed dependencies"""
        import pkg_resources
        return {
            pkg.key: pkg.version
            for pkg in pkg_resources.working_set
        }

    def _get_data_info(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Enhanced data information"""
        return {
            'shape': data.shape,
            'columns': data.columns.tolist(),
            'dtypes': data.dtypes.to_dict(),
            'missing_values': data.isnull().sum().to_dict(),
            'summary_stats': data.describe().to_dict(),
            'correlations': data.corr().to_dict(),
            'timestamp': datetime.now().isoformat()
        }

    def _get_feature_importance(self, model: Any, data: pd.DataFrame) -> Dict[str, Any]:
        """Enhanced feature importance"""
        try:
            if hasattr(model, 'feature_importances_'):
                return {
                    'importance': model.feature_importances_.tolist(),
                    'method': 'feature_importances_',
                    'features': data.columns.tolist(),
                    'timestamp': datetime.now().isoformat()
                }
            elif hasattr(model, 'coef_'):
                return {
                    'importance': model.coef_.tolist(),
                    'method': 'coef_',
                    'features': data.columns.tolist(),
                    'timestamp': datetime.now().isoformat()
                }
            else:
                return {}
        except Exception as e:
            print(f"Error getting feature importance: {str(e)}")
            return {}

    def _get_model_architecture(self, model: Any) -> Dict[str, Any]:
        """Enhanced model architecture"""
        try:
            if hasattr(model, 'summary'):
                # For deep learning models
                summary = []
                model.summary(print_fn=lambda x: summary.append(x))
                return {
                    'architecture': '\n'.join(summary),
                    'layers': len(model.layers),
                    'type': 'deep_learning',
                    'parameters': sum(
                        np.prod(w.shape) for w in model.get_weights()
                    ),
                    'timestamp': datetime.now().isoformat()
                }
            else:
                # For traditional ML models
                return {
                    'type': 'traditional_ml',
                    'parameters': model.get_params(),
                    'methods': dir(model),
                    'timestamp': datetime.now().isoformat()
                }
        except:
            return {}

    def _get_model_lineage(self, model: Any) -> Dict[str, Any]:
        """Get model lineage information"""
        return {
            'training_data': self.config['training_data'],
            'validation_data': self.config['validation_data'],
            'test_data': self.config['test_data'],
            'feature_engineering': self.config['feature_engineering'],
            'hyperparameters': model.get_params(),
            'timestamp': datetime.now().isoformat()
        }

    def create_model_card(self, model: Any, 
                        data: pd.DataFrame, 
                        target: str) -> Dict[str, Any]:
        """Enhanced model card"""
        documentation = self.create_model_documentation(
            model,
            data,
            target
        )
        
        return {
            'model_card': {
                'model_info': documentation['model_info'],
                'performance': {
                    'validation': documentation['validation'],
                    'testing': documentation['testing']
                },
                'fairness': documentation['testing']['fairness'],
                'explainability': documentation['testing']['explainability'],
                'optimization': documentation['optimization'],
                'deployment': documentation['deployment'],
                'monitoring': documentation['monitoring'],
                'timestamp': datetime.now().isoformat()
            }
        }

    def create_model_report(self, model: Any, 
                          data: pd.DataFrame, 
                          target: str, 
                          format: str = 'json') -> str:
        """Create model report in specified format"""
        documentation = self.create_model_documentation(
            model,
            data,
            target
        )
        
        if format == 'json':
            return json.dumps(documentation, indent=4)
        elif format == 'markdown':
            return self._convert_to_markdown(documentation)
        elif format == 'html':
            return self._convert_to_html(documentation)
        else:
            raise ValueError(f"Unknown format: {format}")

    def _convert_to_markdown(self, documentation: Dict[str, Any]) -> str:
        """Convert documentation to enhanced markdown format"""
        md = []
        
        # Add model information
        md.append("# Model Documentation")
        md.append(f"## Model Information")
        md.append(f"- Class: {documentation['model_info']['class']}")
        md.append(f"- Module: {documentation['model_info']['module']}")
        md.append(f"- Version: {documentation['model_info']['version']}")
        
        # Add validation results
        md.append(f"\n## Validation Results")
        for metric, value in documentation['validation']['cross_validation']['metrics'].items():
            md.append(f"- {metric}: {value}")
        
        # Add testing results
        md.append(f"\n## Testing Results")
        for test_type, results in documentation['testing'].items():
            md.append(f"\n### {test_type}")
            for metric, value in results['metrics'].items():
                md.append(f"- {metric}: {value}")
        
        # Add optimization results
        md.append(f"\n## Optimization Results")
        for opt_type, results in documentation['optimization'].items():
            md.append(f"\n### {opt_type}")
            for param, value in results['best_params'].items():
                md.append(f"- {param}: {value}")
        
        # Add deployment information
        md.append(f"\n## Deployment Information")
        for key, value in documentation['deployment'].items():
            md.append(f"- {key}: {value}")
        
        return '\n'.join(md)

    def _convert_to_html(self, documentation: Dict[str, Any]) -> str:
        """Convert documentation to enhanced HTML format"""
        html = []
        
        # Add model information
        html.append("<h1>Model Documentation</h1>")
        html.append("<h2>Model Information</h2>")
        html.append("<ul>")
        html.append(f"<li>Class: {documentation['model_info']['class']}</li>")
        html.append(f"<li>Module: {documentation['model_info']['module']}</li>")
        html.append(f"<li>Version: {documentation['model_info']['version']}</li>")
        html.append("</ul>")
        
        # Add validation results
        html.append("<h2>Validation Results</h2>")
        html.append("<ul>")
        for metric, value in documentation['validation']['cross_validation']['metrics'].items():
            html.append(f"<li>{metric}: {value}</li>")
        html.append("</ul>")
        
        # Add testing results
        html.append("<h2>Testing Results</h2>")
        for test_type, results in documentation['testing'].items():
            html.append(f"<h3>{test_type}</h3>")
            html.append("<ul>")
            for metric, value in results['metrics'].items():
                html.append(f"<li>{metric}: {value}</li>")
            html.append("</ul>")
        
        # Add optimization results
        html.append("<h2>Optimization Results</h2>")
        for opt_type, results in documentation['optimization'].items():
            html.append(f"<h3>{opt_type}</h3>")
            html.append("<ul>")
            for param, value in results['best_params'].items():
                html.append(f"<li>{param}: {value}</li>")
            html.append("</ul>")
        
        # Add deployment information
        html.append("<h2>Deployment Information</h2>")
        html.append("<ul>")
        for key, value in documentation['deployment'].items():
            html.append(f"<li>{key}: {value}</li>")
        html.append("</ul>")
        
        return '\n'.join(html)

    def create_version_history(self, model_type: str) -> Dict[str, Any]:
        """Enhanced version history"""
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
            'current_version': self.config['current_version'],
            'timestamp': datetime.now().isoformat()
        }

    def _get_version_metrics(self, model_file: str) -> Dict[str, Any]:
        """Get metrics for a specific model version"""
        try:
            with open(os.path.join(self.config['model_directory'], model_file), 'rb') as f:
                model = pickle.load(f)
            
            # Calculate metrics
            metrics = self.validator.validate_model(
                model,
                self.config['validation_data'],
                self.config['target_column']
            )
            
            return metrics
        except:
            return {}

    def create_comparison_report(self, 
                               model1: Any, 
                               model2: Any, 
                               data: pd.DataFrame, 
                               target: str) -> Dict[str, Any]:
        """Enhanced comparison report"""
        # Get documentation for both models
        doc1 = self.create_model_documentation(model1, data, target)
        doc2 = self.create_model_documentation(model2, data, target)
        
        # Compare metrics
        comparison = self._compare_metrics(doc1, doc2)
        
        # Compare architectures
        arch_comparison = self._compare_architectures(
            doc1['architecture'],
            doc2['architecture']
        )
        
        return {
            'model1': doc1['model_info'],
            'model2': doc2['model_info'],
            'comparison': comparison,
            'architecture_comparison': arch_comparison,
            'timestamp': datetime.now().isoformat()
        }

    def _compare_metrics(self, 
                       doc1: Dict[str, Any], 
                       doc2: Dict[str, Any]) -> Dict[str, Any]:
        """Enhanced metrics comparison"""
        comparison = {}
        
        # Compare validation metrics
        val1 = doc1['validation']['cross_validation']['metrics']
        val2 = doc2['validation']['cross_validation']['metrics']
        
        for metric in val1.keys():
            if metric in val2:
                comparison[metric] = {
                    'model1': val1[metric],
                    'model2': val2[metric],
                    'difference': val2[metric] - val1[metric],
                    'better': val2[metric] > val1[metric],
                    'percentage_change': ((val2[metric] - val1[metric]) / val1[metric]) * 100
                }
        
        return comparison

    def _compare_architectures(self, 
                             arch1: Dict[str, Any], 
                             arch2: Dict[str, Any]) -> Dict[str, Any]:
        """Compare model architectures"""
        comparison = {}
        
        # Compare model types
        comparison['type'] = {
            'model1': arch1.get('type', 'unknown'),
            'model2': arch2.get('type', 'unknown'),
            'same': arch1.get('type') == arch2.get('type')
        }
        
        # Compare parameters
        if 'parameters' in arch1 and 'parameters' in arch2:
            comparison['parameters'] = {
                'model1': arch1['parameters'],
                'model2': arch2['parameters'],
                'difference': abs(arch2['parameters'] - arch1['parameters'])
            }
        
        return comparison

    def create_audit_trail(self, model: Any, 
                         data: pd.DataFrame, 
                         target: str) -> Dict[str, Any]:
        """Enhanced audit trail"""
        return {
            'model_info': self._get_model_info(model),
            'data_info': self._get_data_info(data),
            'timestamp': datetime.now().isoformat(),
            'environment': {
                'python_version': sys.version,
                'dependencies': self._get_dependencies(),
                'hardware': self._get_hardware_info()
            },
            'training_history': self._get_training_history(model)
        }

    def _get_hardware_info(self) -> Dict[str, Any]:
        """Get hardware information"""
        import psutil
        return {
            'cpu': {
                'count': psutil.cpu_count(),
                'percent': psutil.cpu_percent()
            },
            'memory': {
                'total': psutil.virtual_memory().total,
                'percent': psutil.virtual_memory().percent
            },
            'disk': {
                'total': psutil.disk_usage('/').total,
                'percent': psutil.disk_usage('/').percent
            }
        }

    def _get_training_history(self, model: Any) -> Dict[str, Any]:
        """Get training history"""
        try:
            if hasattr(model, 'history'):
                return {
                    'epochs': len(model.history.history),
                    'metrics': model.history.history,
                    'timestamp': datetime.now().isoformat()
                }
            else:
                return {}
        except Exception as e:
            print(f"Error getting training history: {str(e)}")
            return {}
