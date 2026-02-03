import React from 'react';
import './LoadingSpinner.css';

const LoadingSpinner = ({ size = 'medium', color = '#3498db' }) => {
  return (
    <div className={`spinner-container ${size}`}>
      <div className="spinner" style={{ borderColor: color }}></div>
    </div>
  );
};

export default LoadingSpinner;
