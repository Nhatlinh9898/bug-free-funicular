import React from 'react';
import './Home.css';

const Home = () => {
  return (
    <div className="home">
      <div className="hero">
        <h1>Welcome to AI Education Platform</h1>
        <p>Your comprehensive solution for AI model development and deployment</p>
        <div className="features">
          <div className="feature-card">
            <h3>Model Training</h3>
            <p>Train and fine-tune your AI models with ease</p>
          </div>
          <div className="feature-card">
            <h3>Model Evaluation</h3>
            <p>Comprehensive evaluation and validation</p>
          </div>
          <div className="feature-card">
            <h3>Model Deployment</h3>
            <p>Deploy models to various environments</p>
          </div>
          <div className="feature-card">
            <h3>Documentation</h3>
            <p>Automated model documentation</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Home;
