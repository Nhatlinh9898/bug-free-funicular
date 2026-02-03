import React, { useState } from 'react';
import './ModelTraining.css';

const ModelTraining = () => {
  const [selectedModel, setSelectedModel] = useState('');
  const [selectedDataset, setSelectedDataset] = useState('');
  const [hyperparameters, setHyperparameters] = useState({
    learning_rate: 0.001,
    batch_size: 32,
    epochs: 10,
    optimizer: 'adam'
  });

  const modelOptions = [
    'Neural Network',
    'Convolutional Neural Network',
    'Recurrent Neural Network',
    'Transformers',
    'Graph Neural Network'
  ];

  const datasetOptions = [
    'MNIST',
    'CIFAR-10',
    'IMDB Reviews',
    'Custom Dataset'
  ];

  const handleHyperparameterChange = (e) => {
    const { name, value } = e.target;
    setHyperparameters(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    // Handle training submission
    console.log('Training started with:', {
      model: selectedModel,
      dataset: selectedDataset,
      hyperparameters
    });
  };

  return (
    <div className="training-page">
      <h2 className="title">Model Training</h2>
      
      <form onSubmit={handleSubmit} className="training-form">
        <div className="form-group">
          <label>Choose Model Type</label>
          <select
            value={selectedModel}
            onChange={(e) => setSelectedModel(e.target.value)}
            required
          >
            <option value="">Select a model</option>
            {modelOptions.map((option) => (
              <option key={option} value={option}>{option}</option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Select Dataset</label>
          <select
            value={selectedDataset}
            onChange={(e) => setSelectedDataset(e.target.value)}
            required
          >
            <option value="">Select a dataset</option>
            {datasetOptions.map((option) => (
              <option key={option} value={option}>{option}</option>
            ))}
          </select>
        </div>

        <div className="form-group">
          <label>Hyperparameters</label>
          <div className="hyperparameters-grid">
            <div className="hyperparameter-field">
              <label>Learning Rate</label>
              <input
                type="number"
                name="learning_rate"
                value={hyperparameters.learning_rate}
                onChange={handleHyperparameterChange}
                step="0.001"
                required
              />
            </div>
            <div className="hyperparameter-field">
              <label>Batch Size</label>
              <input
                type="number"
                name="batch_size"
                value={hyperparameters.batch_size}
                onChange={handleHyperparameterChange}
                required
              />
            </div>
            <div className="hyperparameter-field">
              <label>Epochs</label>
              <input
                type="number"
                name="epochs"
                value={hyperparameters.epochs}
                onChange={handleHyperparameterChange}
                required
              />
            </div>
            <div className="hyperparameter-field">
              <label>Optimizer</label>
              <select
                name="optimizer"
                value={hyperparameters.optimizer}
                onChange={handleHyperparameterChange}
                required
              >
                <option value="adam">Adam</option>
                <option value="sgd">SGD</option>
                <option value="rmsprop">RMSprop</option>
              </select>
            </div>
          </div>
        </div>

        <button type="submit" className="button">
          Start Training
        </button>
      </form>

      <div className="training-status">
        <h3>Training Status</h3>
        <div className="status-grid">
          <div className="status-item">
            <span className="label">Current Epoch:</span>
            <span className="value">0/10</span>
          </div>
          <div className="status-item">
            <span className="label">Loss:</span>
            <span className="value">N/A</span>
          </div>
          <div className="status-item">
            <span className="label">Accuracy:</span>
            <span className="value">N/A</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ModelTraining;
