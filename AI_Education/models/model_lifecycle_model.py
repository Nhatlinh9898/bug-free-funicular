import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from datetime import datetime
from pathlib import Path
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ModelLifecycleDataset(Dataset):
    """Dataset for model lifecycle management"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class ModelLifecycleModel(BaseModel):
    """Base class for model lifecycle management"""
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
        self.lifecycle_history = []
        
    def create_model_version(self, 
                           model: nn.Module,
                           version: str,
                           metadata: Dict[str, Any]) -> Dict[str, Any]:
        """Create new model version"""
        # Create version directory
        version_dir = Path(self.config['model_dir']) / version
        version_dir.mkdir(exist_ok=True)
        
        # Save model
        torch.save(model.state_dict(), version_dir / 'model.pth')
        
        # Save metadata
        metadata['version'] = version
        metadata['timestamp'] = datetime.now().isoformat()
        metadata['model_type'] = self.model_type
        metadata['dataset_type'] = self.dataset_type
        
        with open(version_dir / 'metadata.json', 'w') as f:
            json.dump(metadata, f, indent=4)
            
        # Save configuration
        with open(version_dir / 'config.json', 'w') as f:
            json.dump(self.config, f, indent=4)
            
        return {
            'version': version,
            'metadata': metadata,
            'model_path': str(version_dir / 'model.pth')
        }
        
    def load_model_version(self, 
                         version: str) -> Dict[str, Any]:
        """Load model version"""
        # Load version directory
        version_dir = Path(self.config['model_dir']) / version
        
        # Load model
        model = self.create_model(
            self.config['input_dim'],
            self.config['output_dim']
        )
        model.load_state_dict(torch.load(version_dir / 'model.pth'))
        
        # Load metadata
        with open(version_dir / 'metadata.json', 'r') as f:
            metadata = json.load(f)
            
        # Load configuration
        with open(version_dir / 'config.json', 'r') as f:
            config = json.load(f)
            
        return {
            'version': version,
            'model': model,
            'metadata': metadata,
            'config': config
        }
        
    def track_model_version(self, 
                          version: str,
                          status: str,
                          metrics: Dict[str, Any]) -> Dict[str, Any]:
        """Track model version"""
        # Create tracking entry
        entry = {
            'version': version,
            'status': status,
            'metrics': metrics,
            'timestamp': datetime.now().isoformat()
        }
        
        # Add to history
        self.lifecycle_history.append(entry)
        
        # Save history
        self.save_history()
        
        return entry
        
    def save_history(self) -> None:
        """Save lifecycle history"""
        # Create history directory
        history_dir = Path(self.config['history_dir'])
        history_dir.mkdir(exist_ok=True)
        
        # Save history
        with open(history_dir / 'lifecycle_history.json', 'w') as f:
            json.dump(self.lifecycle_history, f, indent=4)
            
    def get_model_versions(self) -> List[Dict[str, Any]]:
        """Get all model versions"""
        # Get versions directory
        versions_dir = Path(self.config['model_dir'])
        
        # Get all versions
        versions = []
        for version_dir in versions_dir.iterdir():
            if version_dir.is_dir():
                # Load metadata
                with open(version_dir / 'metadata.json', 'r') as f:
                    metadata = json.load(f)
                    
                versions.append({
                    'version': version_dir.name,
                    'metadata': metadata
                })
                
        return versions
        
    def get_model_status(self, version: str) -> Dict[str, Any]:
        """Get model status"""
        # Get version directory
        version_dir = Path(self.config['model_dir']) / version
        
        # Load metadata
        with open(version_dir / 'metadata.json', 'r') as f:
            metadata = json.load(f)
            
        # Load status
        status = self.get_latest_status(version)
        
        return {
            'version': version,
            'metadata': metadata,
            'status': status
        }
        
    def get_latest_status(self, version: str) -> Dict[str, Any]:
        """Get latest status for version"""
        # Filter history by version
        version_history = [entry for entry in self.lifecycle_history 
                         if entry['version'] == version]
        
        # Get latest entry
        if version_history:
            return version_history[-1]
        else:
            return None
        
    def promote_model_version(self, 
                            version: str,
                            environment: str) -> Dict[str, Any]:
        """Promote model version"""
        # Load version
        model_info = self.load_model_version(version)
        
        # Create deployment directory
        deployment_dir = Path(self.config['deployment_dir']) / environment
        deployment_dir.mkdir(exist_ok=True)
        
        # Copy model and metadata
        version_dir = Path(self.config['model_dir']) / version
        shutil.copytree(version_dir, deployment_dir / version)
        
        # Update status
        status = self.track_model_version(
            version,
            f'deployed_{environment}',
            {
                'environment': environment,
                'deployment_time': datetime.now().isoformat()
            }
        )
        
        return status
        
    def rollback_model_version(self, 
                             version: str,
                             environment: str) -> Dict[str, Any]:
        """Rollback model version"""
        # Get deployment directory
        deployment_dir = Path(self.config['deployment_dir']) / environment
        
        # Remove version directory
        version_dir = deployment_dir / version
        if version_dir.exists():
            shutil.rmtree(version_dir)
            
        # Update status
        status = self.track_model_version(
            version,
            f'rollback_{environment}',
            {
                'environment': environment,
                'rollback_time': datetime.now().isoformat()
            }
        )
        
        return status
        
    def archive_model_version(self, version: str) -> Dict[str, Any]:
        """Archive model version"""
        # Get version directory
        version_dir = Path(self.config['model_dir']) / version
        
        # Create archive directory
        archive_dir = Path(self.config['archive_dir'])
        archive_dir.mkdir(exist_ok=True)
        
        # Move version to archive
        archive_version_dir = archive_dir / version
        shutil.move(version_dir, archive_version_dir)
        
        # Update status
        status = self.track_model_version(
            version,
            'archived',
            {
                'archive_time': datetime.now().isoformat()
            }
        )
        
        return status
        
    def restore_model_version(self, version: str) -> Dict[str, Any]:
        """Restore archived model version"""
        # Get archive directory
        archive_dir = Path(self.config['archive_dir'])
        
        # Get version directory
        version_dir = archive_dir / version
        
        # Create model directory
        model_dir = Path(self.config['model_dir'])
        model_dir.mkdir(exist_ok=True)
        
        # Move version back to model directory
        restored_version_dir = model_dir / version
        shutil.move(version_dir, restored_version_dir)
        
        # Update status
        status = self.track_model_version(
            version,
            'restored',
            {
                'restore_time': datetime.now().isoformat()
            }
        )
        
        return status
        
    def generate_lifecycle_report(self) -> str:
        """Generate lifecycle report"""
        report = f"""
        Model Lifecycle Report
        =====================
        Timestamp: {datetime.now().isoformat()}
        
        Model Type: {self.model_type}
        Dataset Type: {self.dataset_type}
        
        Lifecycle History:
        -----------------
        """
        
        for entry in self.lifecycle_history:
            report += f"\nVersion: {entry['version']}"
            report += f"\nStatus: {entry['status']}"
            report += f"\nTimestamp: {entry['timestamp']}"
            report += f"\nMetrics: {entry['metrics']}\n"
            
        return report
        
    def visualize_lifecycle(self, output_path: str = None) -> None:
        """Visualize model lifecycle"""
        # Create plot
        plt.figure(figsize=(15, 10))
        
        # Create timeline
        versions = []
        timestamps = []
        statuses = []
        
        for entry in self.lifecycle_history:
            versions.append(entry['version'])
            timestamps.append(datetime.fromisoformat(entry['timestamp']))
            statuses.append(entry['status'])
            
        # Plot timeline
        plt.plot(timestamps, versions, marker='o')
        
        # Add status labels
        for i, status in enumerate(statuses):
            plt.text(timestamps[i], versions[i], status, fontsize=8)
            
        plt.title('Model Lifecycle Timeline')
        plt.xlabel('Timestamp')
        plt.ylabel('Version')
        plt.xticks(rotation=45)
        plt.tight_layout()
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def create_model_pipeline(self, 
                            pipeline_name: str,
                            steps: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Create model pipeline"""
        # Create pipeline directory
        pipeline_dir = Path(self.config['pipeline_dir']) / pipeline_name
        pipeline_dir.mkdir(exist_ok=True)
        
        # Save pipeline configuration
        pipeline_config = {
            'name': pipeline_name,
            'steps': steps,
            'timestamp': datetime.now().isoformat()
        }
        
        with open(pipeline_dir / 'pipeline.json', 'w') as f:
            json.dump(pipeline_config, f, indent=4)
            
        return pipeline_config
        
    def run_pipeline(self, pipeline_name: str) -> Dict[str, Any]:
        """Run model pipeline"""
        # Load pipeline configuration
        pipeline_dir = Path(self.config['pipeline_dir']) / pipeline_name
        with open(pipeline_dir / 'pipeline.json', 'r') as f:
            pipeline_config = json.load(f)
            
        # Run pipeline steps
        results = []
        for step in pipeline_config['steps']:
            # Get step function
            step_func = getattr(self, step['function'])
            
            # Run step
            step_result = step_func(**step['args'])
            
            # Track step result
            results.append({
                'step': step['name'],
                'result': step_result,
                'timestamp': datetime.now().isoformat()
            })
            
        return {
            'pipeline': pipeline_name,
            'results': results,
            'timestamp': datetime.now().isoformat()
        }
