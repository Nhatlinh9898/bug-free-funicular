import React, { useState, useEffect } from 'react';
import './ModelDashboard.css';
import { Line, Bar } from 'react-chartjs-2';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

const ModelDashboard = () => {
  const [models, setModels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    // Simulate fetching models from API
    const fetchModels = async () => {
      try {
        const response = await fetch('/api/models');
        const data = await response.json();
        setModels(data);
        setLoading(false);
      } catch (err) {
        setError('Failed to fetch models');
        setLoading(false);
      }
    };

    fetchModels();
  }, []);

  const lineChartData = {
    labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
    datasets: [
      {
        label: 'Model Performance',
        data: [65, 59, 80, 81, 56, 55],
        fill: false,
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

  return (
    <div className="dashboard">
      <h2 className="title">Model Dashboard</h2>
      
      {loading && <div className="loading">Loading...</div>}
      {error && <div className="error">{error}</div>}

      <div className="dashboard-grid">
        <div className="card">
          <h3>Active Models</h3>
          <div className="model-list">
            {models.map((model, index) => (
              <div key={index} className="model-card">
                <h4>{model.name}</h4>
                <p>Status: {model.status}</p>
                <p>Version: {model.version}</p>
              </div>
            ))}
          </div>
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
          <h3>Training Progress</h3>
          <Line data={lineChartData} options={{
            responsive: true,
            interaction: {
              mode: 'index',
              intersect: false,
            }
          }} />
        </div>

        <div className="card">
          <h3>Recent Activities</h3>
          <div className="activity-list">
            <div className="activity-item">
              <span className="timestamp">10:30 AM</span>
              <span className="activity">Model training completed</span>
            </div>
            <div className="activity-item">
              <span className="timestamp">10:15 AM</span>
              <span className="activity">New model deployed</span>
            </div>
            <div className="activity-item">
              <span className="timestamp">9:45 AM</span>
              <span className="activity">Data preprocessing completed</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ModelDashboard;
