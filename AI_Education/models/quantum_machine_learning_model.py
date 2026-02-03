import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import Dataset, DataLoader
from sklearn.preprocessing import StandardScaler
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from pennylane import numpy as pnp
import pennylane as qml
from pennylane import qnn

class QuantumDataset(Dataset):
    """Dataset for quantum machine learning"""
    def __init__(self, X: np.ndarray, y: np.ndarray):
        self.X = torch.FloatTensor(X)
        self.y = torch.LongTensor(y)
        
    def __len__(self):
        return len(self.X)
        
    def __getitem__(self, idx):
        return self.X[idx], self.y[idx]

class QuantumMachineLearningModel(BaseModel):
    """Base class for quantum machine learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'variational'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.scaler = StandardScaler()
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def create_quantum_device(self, n_qubits: int) -> qml.Device:
        """Create quantum device"""
        if self.config['device'] == 'default.qubit':
            return qml.device(self.config['device'], wires=n_qubits)
        elif self.config['device'] == 'default.qubit.torch':
            return qml.device(self.config['device'], wires=n_qubits)
        else:  # qiskit.aer
            return qml.device('qiskit.aer', wires=n_qubits)
        
    def create_quantum_circuit(self, n_qubits: int) -> Any:
        """Create quantum circuit"""
        @qml.qnode(self.device)
        def circuit(params, features=None):
            # State preparation
            for i in range(n_qubits):
                qml.RY(features[i], wires=i)
                
            # Variational layers
            for layer in range(self.config['n_layers']):
                for i in range(n_qubits):
                    qml.RY(params[layer, i], wires=i)
                    
                # Entangling gates
                for i in range(n_qubits - 1):
                    qml.CNOT(wires=[i, i + 1])
                qml.CNOT(wires=[n_qubits - 1, 0])
                
            # Measurement
            return [qml.expval(qml.PauliZ(i)) for i in range(n_qubits)]
            
        return circuit
        
    def create_quantum_model(self, 
                           input_dim: int,
                           output_dim: int) -> Any:
        """Create quantum machine learning model"""
        # Create quantum device
        n_qubits = min(input_dim, self.config['max_qubits'])
        self.device = self.create_quantum_device(n_qubits)
        
        # Create quantum circuit
        self.circuit = self.create_quantum_circuit(n_qubits)
        
        # Create quantum neural network
        if self.model_type == 'variational':
            return qnn.TorchLayer(
                self.circuit,
                weight_shapes={'params': (self.config['n_layers'], n_qubits)}
            )
        elif self.model_type == 'hybrid':
            return nn.Sequential(
                nn.Linear(input_dim, n_qubits),
                qnn.TorchLayer(
                    self.circuit,
                    weight_shapes={'params': (self.config['n_layers'], n_qubits)}
                ),
                nn.Linear(n_qubits, output_dim)
            )
        else:  # quantum_embedding
            return nn.Sequential(
                qnn.TorchLayer(
                    self.circuit,
                    weight_shapes={'params': (self.config['n_layers'], n_qubits)}
                ),
                nn.Linear(n_qubits, output_dim)
            )
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series,
             X_val: Optional[pd.DataFrame] = None,
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train quantum machine learning model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create model
        self.model = self.create_quantum_model(
            X_train.shape[1],
            len(np.unique(y_train))
        ).to(self.device)
        
        # Create dataset
        train_dataset = QuantumDataset(X_train, y_train)
        train_loader = DataLoader(
            train_dataset,
            batch_size=self.config['batch_size'],
            shuffle=True
        )
        
        # Create optimizer
        optimizer = optim.Adam(
            self.model.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            
            # Train on batches
            for X_batch, y_batch in train_loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Forward pass
                outputs = self.model(X_batch)
                loss = nn.CrossEntropyLoss()(outputs, y_batch)
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None:
                val_metrics = self.evaluate(X_val, y_val)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': loss.item(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {loss.item():.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate quantum machine learning model"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = QuantumDataset(X, y)
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Evaluate
        all_preds = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs.max(1)
                
                all_preds.extend(predicted.cpu().numpy())
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate metrics
        return {
            'accuracy': accuracy_score(all_labels, all_preds),
            'precision': precision_score(all_labels, all_preds, average='weighted'),
            'recall': recall_score(all_labels, all_preds, average='weighted'),
            'f1_score': f1_score(all_labels, all_preds, average='weighted')
        }
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = QuantumDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict
        all_preds = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                _, predicted = outputs.max(1)
                all_preds.extend(predicted.cpu().numpy())
        
        return np.array(all_preds)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        self.model.eval()
        
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = QuantumDataset(X, np.zeros(len(X)))
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Predict probabilities
        all_probs = []
        
        with torch.no_grad():
            for X_batch, _ in loader:
                X_batch = X_batch.to(self.device)
                outputs = self.model(X_batch)
                probs = torch.softmax(outputs, dim=1)
                all_probs.extend(probs.cpu().numpy())
        
        return np.array(all_probs)
        
    def visualize_quantum_circuit(self, output_path: str = None) -> None:
        """Visualize quantum circuit"""
        from pennylane import draw
        
        # Create random parameters for visualization
        params = pnp.random.random((self.config['n_layers'], self.device.num_wires))
        
        # Draw circuit
        circuit_drawer = draw(self.circuit)
        circuit_text = circuit_drawer(params)
        
        # Save or display
        if output_path:
            with open(output_path, 'w') as f:
                f.write(circuit_text)
        else:
            print(circuit_text)
        
    def calculate_quantum_metrics(self, 
                                 X: pd.DataFrame,
                                 y: pd.Series) -> Dict[str, Any]:
        """Calculate quantum-specific metrics"""
        # Scale features
        X = self.scaler.transform(X)
        
        # Create dataset
        dataset = QuantumDataset(X, y)
        loader = DataLoader(
            dataset,
            batch_size=self.config['batch_size'],
            shuffle=False
        )
        
        # Calculate metrics
        all_circuit_outputs = []
        all_labels = []
        
        with torch.no_grad():
            for X_batch, y_batch in loader:
                X_batch, y_batch = X_batch.to(self.device), y_batch.to(self.device)
                
                # Get circuit outputs
                circuit_outputs = self.circuit(
                    self.model[0].weight.data.numpy(),
                    features=X_batch.numpy()
                )
                
                all_circuit_outputs.extend(circuit_outputs)
                all_labels.extend(y_batch.cpu().numpy())
        
        # Calculate quantum metrics
        return {
            'circuit_outputs': np.array(all_circuit_outputs),
            'labels': np.array(all_labels),
            'quantum_fidelity': self.calculate_fidelity(all_circuit_outputs),
            'quantum_entropy': self.calculate_entropy(all_circuit_outputs)
        }
        
    def calculate_fidelity(self, circuit_outputs: np.ndarray) -> float:
        """Calculate quantum fidelity"""
        # Calculate average fidelity
        n_samples = len(circuit_outputs)
        total_fidelity = 0
        
        for i in range(n_samples):
            for j in range(i + 1, n_samples):
                fidelity = np.abs(np.dot(circuit_outputs[i], circuit_outputs[j])) ** 2
                total_fidelity += fidelity
                
        return total_fidelity / (n_samples * (n_samples - 1) / 2)
        
    def calculate_entropy(self, circuit_outputs: np.ndarray) -> float:
        """Calculate quantum entropy"""
        # Calculate density matrix
        density_matrix = np.zeros((self.device.num_wires, self.device.num_wires))
        
        for output in circuit_outputs:
            density_matrix += np.outer(output, output)
            
        density_matrix /= len(circuit_outputs)
        
        # Calculate eigenvalues
        eigenvalues = np.linalg.eigvalsh(density_matrix)
        
        # Calculate entropy
        entropy = -np.sum(eigenvalues * np.log(eigenvalues + 1e-10))
        
        return entropy
