import React, { useState, useEffect } from 'react';
import './ModelDocumentation.css';
import { SyntaxHighlighter, Prism } from 'react-syntax-highlighter';
import { tomorrow } from 'react-syntax-highlighter/dist/esm/styles/prism';

const ModelDocumentation = () => {
  const [selectedModel, setSelectedModel] = useState('');
  const [documentation, setDocumentation] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const modelOptions = [
    'Neural Network',
    'Convolutional Neural Network',
    'Recurrent Neural Network',
    'Transformers',
    'Graph Neural Network'
  ];

  useEffect(() => {
    // Simulate fetching documentation
    const fetchDocumentation = async () => {
      try {
        const response = await fetch('/api/documentation');
        const data = await response.json();
        setDocumentation(data);
        setLoading(false);
      } catch (err) {
        setError('Failed to fetch documentation');
        setLoading(false);
      }
    };

    if (selectedModel) {
      fetchDocumentation();
    }
  }, [selectedModel]);

  const exampleCode = `
  // Example usage of Neural Network
  const model = new NeuralNetwork({
    layers: [
      { type: 'dense', units: 128, activation: 'relu' },
      { type: 'dense', units: 64, activation: 'relu' },
      { type: 'dense', units: 10, activation: 'softmax' }
    ]
  });

  // Compile model
  model.compile({
    optimizer: 'adam',
    loss: 'categorical_crossentropy',
    metrics: ['accuracy']
  });

  // Train model
  model.fit(X_train, y_train, {
    epochs: 10,
    batch_size: 32,
    validation_split: 0.2
  });
  `;

  return (
    <div className="documentation-page">
      <h2 className="title">Model Documentation</h2>
      
      <div className="documentation-header">
        <div className="model-selector">
          <label>Select Model:</label>
          <select
            value={selectedModel}
            onChange={(e) => setSelectedModel(e.target.value)}
          >
            <option value="">Select a model</option>
            {modelOptions.map((option) => (
              <option key={option} value={option}>{option}</option>
            ))}
          </select>
        </div>
      </div>

      {loading && <div className="loading">Loading...</div>}
      {error && <div className="error">{error}</div>}

      <div className="documentation-content">
        <div className="card">
          <h3>Model Overview</h3>
          <div className="overview-content">
            <p>{documentation.overview || 'Select a model to view documentation'}</p>
          </div>
        </div>

        <div className="card">
          <h3>Architecture</h3>
          <div className="architecture-content">
            <div className="architecture-diagram">
              {/* Architecture diagram will be added here */}
              <img src="/assets/architecture.png" alt="Model Architecture" />
            </div>
            <div className="architecture-description">
              <p>{documentation.architecture || 'Architecture description will be shown here'}</p>
            </div>
          </div>
        </div>

        <div className="card">
          <h3>Usage Guide</h3>
          <div className="usage-content">
            <div className="example-code">
              <h4>Example Code</h4>
              <SyntaxHighlighter
                language="javascript"
                style={tomorrow}
                showLineNumbers
              >
                {exampleCode}
              </SyntaxHighlighter>
            </div>
            <div className="usage-instructions">
              <h4>Instructions</h4>
              <ol>
                <li>Import the model class</li>
                <li>Initialize with desired parameters</li>
                <li>Compile the model</li>
                <li>Train using your dataset</li>
                <li>Deploy to production</li>
              </ol>
            </div>
          </div>
        </div>

        <div className="card">
          <h3>Performance Metrics</h3>
          <div className="metrics-content">
            <div className="metrics-grid">
              <div className="metric-card">
                <h4>Training</h4>
                <ul>
                  <li>Loss: {documentation.training_loss || 'N/A'}</li>
                  <li>Accuracy: {documentation.training_accuracy || 'N/A'}</li>
                  <li>Time: {documentation.training_time || 'N/A'}</li>
                </ul>
              </div>
              <div className="metric-card">
                <h4>Validation</h4>
                <ul>
                  <li>Loss: {documentation.validation_loss || 'N/A'}</li>
                  <li>Accuracy: {documentation.validation_accuracy || 'N/A'}</li>
                  <li>F1 Score: {documentation.f1_score || 'N/A'}</li>
                </ul>
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <h3>Best Practices</h3>
          <div className="best-practices-content">
            <div className="practice-list">
              <h4>Training</h4>
              <ul>
                <li>Use appropriate batch size</li>
                <li>Monitor learning rate</li>
                <li>Implement early stopping</li>
                <li>Use validation set</li>
              </ul>
            </div>
            <div className="practice-list">
              <h4>Deployment</h4>
              <ul>
                <li>Test in staging environment</li>
                <li>Monitor performance</li>
                <li>Implement rollback strategy</li>
                <li>Document API endpoints</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ModelDocumentation;
