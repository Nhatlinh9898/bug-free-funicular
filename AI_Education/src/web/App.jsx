import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import ModelDashboard from './pages/ModelDashboard';
import ModelTraining from './pages/ModelTraining';
import ModelEvaluation from './pages/ModelEvaluation';
import ModelDeployment from './pages/ModelDeployment';
import ModelDocumentation from './pages/ModelDocumentation';
import './App.css';

function App() {
  return (
    <Router>
      <div className="app">
        <Navbar />
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/dashboard" element={<ModelDashboard />} />
          <Route path="/training" element={<ModelTraining />} />
          <Route path="/evaluation" element={<ModelEvaluation />} />
          <Route path="/deployment" element={<ModelDeployment />} />
          <Route path="/documentation" element={<ModelDocumentation />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
