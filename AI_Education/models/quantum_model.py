import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import pennylane as qml
from pennylane import numpy as qnp
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class QuantumModel(BaseModel):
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
        self.device = qml.device('default.qubit', wires=self.config['num_qubits'])
        
    def create_quantum_circuit(self, 
                             n_qubits: int,
                             n_layers: int) -> qml.QNode:
        """Create quantum circuit"""
        @qml.qnode(self.device)
        def circuit(params, x):
            # Encode input data
            for i in range(n_qubits):
                qml.RY(x[i], wires=i)
            
            # Variational layers
            for layer in range(n_layers):
                # Entanglement
                for i in range(n_qubits):
                    qml.CNOT(wires=[i, (i+1)%n_qubits])
                
                # Rotation gates
                for i in range(n_qubits):
                    qml.RY(params[layer][i], wires=i)
            
            return qml.expval(qml.PauliZ(0))
        
        return circuit
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train quantum model"""
        # Scale features
        X_train = self.scaler.fit_transform(X_train)
        
        # Create quantum circuit
        self.model = self.create_quantum_circuit(
            n_qubits=self.config['num_qubits'],
            n_layers=self.config['num_layers']
        )
        
        # Initialize parameters
        params = qnp.random.uniform(
            0, 2 * np.pi,
            (self.config['num_layers'], self.config['num_qubits'])
        )
        
        # Training loop
        training_history = []
        optimizer = qml.AdamOptimizer(stepsize=self.config['learning_rate'])
        
        for epoch in range(self.config['epochs']):
            # Update parameters
            params = optimizer.step(
                lambda p: self.cost_function(p, X_train, y_train),
                params
            )
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None:
                val_metrics = self.evaluate(X_val, y_val)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'params': params.tolist(),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {self.cost_function(params, X_train, y_train):.4f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def cost_function(self, 
                     params: np.ndarray,
                     X: np.ndarray,
                     y: np.ndarray) -> float:
        """Cost function for quantum model"""
        predictions = []
        for x in X:
            predictions.append(self.model(params, x))
        
        predictions = np.array(predictions)
        return np.mean((predictions - y) ** 2)
        
    def predict(self, X: pd.DataFrame) -> np.ndarray:
        """Make predictions"""
        X = self.scaler.transform(X)
        
        predictions = []
        for x in X:
            predictions.append(self.model(self.training_history[-1]['params'], x))
        
        return np.array(predictions)
        
    def predict_proba(self, X: pd.DataFrame) -> np.ndarray:
        """Get prediction probabilities"""
        X = self.scaler.transform(X)
        
        probabilities = []
        for x in X:
            probabilities.append(
                self.model(self.training_history[-1]['params'], x)
            )
        
        return np.array(probabilities)
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series) -> Dict[str, Any]:
        """Evaluate quantum model"""
        y_pred = self.predict(X)
        
        return {
            'mse': mean_squared_error(y, y_pred),
            'mae': mean_absolute_error(y, y_pred),
            'r2': r2_score(y, y_pred)
        }
        
    def visualize_circuit(self, 
                         output_path: str = None) -> None:
        """Visualize quantum circuit"""
        # Create circuit diagram
        params = self.training_history[-1]['params']
        circuit = self.model
        
        # Draw circuit
        fig, ax = qml.draw_mpl(circuit)(params, np.zeros(self.config['num_qubits']))
        
        if output_path:
            fig.savefig(output_path)
        else:
            plt.show()
        
    def get_quantum_state(self, X: pd.DataFrame) -> np.ndarray:
        """Get quantum state"""
        X = self.scaler.transform(X)
        
        states = []
        for x in X:
            # Create state preparation circuit
            @qml.qnode(self.device)
            def state_circuit(params):
                # Encode input data
                for i in range(self.config['num_qubits']):
                    qml.RY(x[i], wires=i)
                
                # Variational layers
                for layer in range(self.config['num_layers']):
                    # Entanglement
                    for i in range(self.config['num_qubits']):
                        qml.CNOT(wires=[i, (i+1)%self.config['num_qubits']])
                    
                    # Rotation gates
                    for i in range(self.config['num_qubits']):
                        qml.RY(params[layer][i], wires=i)
                
                return qml.state()
            
            states.append(state_circuit(self.training_history[-1]['params']))
        
        return np.array(states)
        
    def calculate_quantum_metrics(self, 
                                X: pd.DataFrame,
                                y: pd.Series) -> Dict[str, Any]:
        """Calculate quantum metrics"""
        # Get quantum states
        states = self.get_quantum_state(X)
        
        # Calculate quantum metrics
        metrics = {
            'fidelity': self.calculate_fidelity(states),
            'entanglement': self.calculate_entanglement(states),
            'quantum_variance': self.calculate_quantum_variance(states)
        }
        
        return metrics
        
    def calculate_fidelity(self, states: np.ndarray) -> float:
        """Calculate quantum state fidelity"""
        # Calculate average fidelity
        fidelity = 0
        for i in range(len(states)):
            for j in range(i + 1, len(states)):
                fidelity += np.abs(np.vdot(states[i], states[j])) ** 2
        
        return fidelity / (len(states) * (len(states) - 1) / 2)
        
    def calculate_entanglement(self, states: np.ndarray) -> float:
        """Calculate entanglement entropy"""
        # Calculate reduced density matrix
        rho = np.zeros((2**self.config['num_qubits'], 2**self.config['num_qubits']))
        for state in states:
            rho += np.outer(state, state.conj())
        rho /= len(states)
        
        # Calculate entanglement entropy
        eigenvalues = np.linalg.eigvalsh(rho)
        entropy = -np.sum(eigenvalues * np.log(eigenvalues))
        
        return entropy
        
    def calculate_quantum_variance(self, states: np.ndarray) -> float:
        """Calculate quantum variance"""
        # Calculate mean state
        mean_state = np.mean(states, axis=0)
        
        # Calculate variance
        variance = np.mean(np.abs(states - mean_state) ** 2)
        
        return variance
