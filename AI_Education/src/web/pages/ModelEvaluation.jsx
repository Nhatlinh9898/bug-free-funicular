import React, { useState, useEffect } from 'react';
import './ModelEvaluation.css';
import { Line, Bar, Pie } from 'react-chartjs-2';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

const ModelEvaluation = () => {
  const [selectedModel, setSelectedModel] = useState('');
  const [metrics, setMetrics] = useState({});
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
    // Simulate fetching metrics
    const fetchMetrics = async () => {
      try {
        const response = await fetch('/api/metrics');
        const data = await response.json();
        setMetrics(data);
        setLoading(false);
      } catch (err) {
        setError('Failed to fetch metrics');
        setLoading(false);
      }
    };

    if (selectedModel) {
      fetchMetrics();
    }
  }, [selectedModel]);

  const lineChartData = {
    labels: ['Epoch 1', 'Epoch 2', 'Epoch 3', 'Epoch 4', 'Epoch 5'],
    datasets: [
      {
        label: 'Training Loss',
        data: [1.2, 0.9, 0.7, 0.5, 0.4],
        borderColor: '#e74c3c',
        tension: 0.1
      },
      {
        label: 'Validation Loss',
        data: [1.1, 0.85, 0.65, 0.55, 0.45],
        borderColor: '#3498db',
        tension: 0.1
      }
    ]
  };

  const barChartData = {
    labels: ['Accuracy', 'Precision', 'Recall', 'F1 Score'],
    datasets: [
      {
        label: 'Metrics',
        data: [85, 88, 82, 86],
        backgroundColor: [
          '#2ecc71',
          '#3498db',
          '#9b59b6',
          '#e74c3c'
        ]
      }
    ]
  };

  const pieChartData = {
    labels: ['Correct', 'Incorrect'],
    datasets: [
      {
        data: [85, 15],
        backgroundColor: [
          '#2ecc71',
          '#e74c3c'
        ]
      }
    ]
  };

  return (
    <div className="evaluation-page">
      <h2 className="title">Model Evaluation</h2>
      
      <div className="evaluation-header">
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

      <div className="evaluation-grid">
        <div className="card">
          <h3>Loss Analysis</h3>
          <Line data={lineChartData} options={{
            responsive: true,
            interaction: {
              mode: 'index',
              intersect: false,
            }
          }} />
        </div>

        <div className="card">
          <h3>Performance Metrics</h3>
          <Bar data={barChartData} options={{
            responsive: true,
            scales: {
              y: {
                beginAtZero: true,
                max: 100
              }
            }
          }} />
        </div>

        <div className="card">
          <h3>Classification Accuracy</h3>
          <Pie data={pieChartData} options={{
            responsive: true,
            plugins: {
              legend: {
                position: 'bottom'
              }
            }
          }} />
        </div>

        <div className="card">
          <h3>Evaluation Summary</h3>
          <div className="metrics-list">
            <div className="metric-item">
              <span className="metric-label">Accuracy</span>
              <span className="metric-value">85%</span>
              <div className="metric-bar">
                <div className="metric-progress" style={{ width: '85%' }}></div>
              </div>
            </div>
            <div className="metric-item">
              <span className="metric-label">Precision</span>
              <span className="metric-value">88%</span>
              <div className="metric-bar">
                <div className="metric-progress" style={{ width: '88%' }}></div>
              </div>
            </div>
            <div className="metric-item">
              <span className="metric-label">Recall</span>
              <span className="metric-value">82%</span>
              <div className="metric-bar">
                <div className="metric-progress" style={{ width: '82%' }}></div>
              </div>
            </div>
            <div className="metric-item">
              <span className="metric-label">F1 Score</span>
              <span className="metric-value">86%</span>
              <div className="metric-bar">
                <div className="metric-progress" style={{ width: '86%' }}></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ModelEvaluation;
