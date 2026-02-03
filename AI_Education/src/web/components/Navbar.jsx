import React from 'react';
import { Link } from 'react-router-dom';
import './Navbar.css';

const Navbar = () => {
  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <Link to="/" className="brand-link">
          AI Education Platform
        </Link>
      </div>
      <div className="navbar-items">
        <Link to="/dashboard" className="nav-link">Dashboard</Link>
        <Link to="/training" className="nav-link">Training</Link>
        <Link to="/evaluation" className="nav-link">Evaluation</Link>
        <Link to="/deployment" className="nav-link">Deployment</Link>
        <Link to="/documentation" className="nav-link">Documentation</Link>
      </div>
    </nav>
  );
};

export default Navbar;
