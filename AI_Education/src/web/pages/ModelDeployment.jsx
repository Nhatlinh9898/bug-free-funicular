import React, { useState } from 'react';
import './ModelDeployment.css';

const ModelDeployment = () => {
  const [selectedModel, setSelectedModel] = useState('');
  const [selectedEnvironment, setSelectedEnvironment] = useState('');
  const [deploymentStatus, setDeploymentStatus] = useState('idle');
  const [deploymentLogs, setDeploymentLogs] = useState([]);

  const modelOptions = [
    'Neural Network',
    'Convolutional Neural Network',
    'Recurrent Neural Network',
    'Transformers',
    'Graph Neural Network'
  ];

  const environmentOptions = [
    'Local',
    'Cloud',
    'Edge Device',
    'Container',
    'Serverless'
  ];

  const deploymentConfig = {
    local: {
      path: '/models/local',
      format: 'torchscript'
    },
    cloud: {
      provider: 'AWS',
      region: 'us-east-1',
      format: 'onnx'
    },
    edge: {
      device: 'Raspberry Pi',
      format: 'tflite'
    },
    container: {
      image: 'dockerhub/model:latest',
      format: 'torchscript'
    },
    serverless: {
      provider: 'AWS Lambda',
      format: 'onnx'
    }
  };

  const handleDeploy = async () => {
    if (!selectedModel || !selectedEnvironment) return;

    setDeploymentStatus('deploying');
    setDeploymentLogs([]);

    try {
      // Simulate deployment
      const config = deploymentConfig[selectedEnvironment.toLowerCase()];
      
      // Add deployment logs
      addLog('Starting deployment...');
      addLog(`Environment: ${selectedEnvironment}`);
      addLog(`Model: ${selectedModel}`);
      addLog(`Format: ${config.format}`);
      
      // Simulate deployment process
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      addLog('Deployment successful!');
      setDeploymentStatus('success');
    } catch (error) {
      addLog(`Error: ${error.message}`);
      setDeploymentStatus('error');
    }
  };

  const addLog = (message) => {
    setDeploymentLogs(prev => [...prev, message]);
  };

  return (
    <div className="deployment-page">
      <h2 className="title">Model Deployment</h2>
      
      <div className="deployment-form">
        <div className="form-group">
          <label>Choose Model</label>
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
          <label>Deployment Environment</label>
          <select
            value={selectedEnvironment}
            onChange={(e) => setSelectedEnvironment(e.target.value)}
            required
          >
            <option value="">Select environment</option>
            {environmentOptions.map((option) => (
              <option key={option} value={option}>{option}</option>
            ))}
          </select>
        </div>

        <button
          onClick={handleDeploy}
          className={`button ${deploymentStatus === 'deploying' ? 'disabled' : ''}`}
          disabled={deploymentStatus === 'deploying'}
        >
          {deploymentStatus === 'deploying' ? 'Deploying...' : 'Deploy Model'}
        </button>
      </div>

      <div className="deployment-status">
        <h3>Deployment Status</h3>
        <div className="status-indicator">
          <div className={`status-dot ${getStatusClass(deploymentStatus)}`} />
          <span>{getStatusText(deploymentStatus)}</span>
        </div>

        <div className="deployment-logs">
          <h4>Logs</h4>
          <div className="logs-container">
            {deploymentLogs.map((log, index) => (
              <div key={index} className="log-item">
                {log}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );

  const getStatusClass = (status) => {
    switch (status) {
      case 'deploying':
        return 'deploying';
      case 'success':
        return 'success';
      case 'error':
        return 'error';
      default:
        return 'idle';
    }
  };

  const getStatusText = (status) => {
    switch (status) {
      case 'deploying':
        return 'Deploying...';
      case 'success':
        return 'Deployment Successful';
      case 'error':
        return 'Deployment Failed';
      default:
        return 'Idle';
    }
  };
};

export default ModelDeployment;
