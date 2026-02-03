import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ThemeProvider } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import theme from '../styles/theme';

const Layout = ({ children }) => {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <div className="app-container">
        <header className="app-header">
          <h1>AI Projects</h1>
          <nav>
            <ul>
              <li><a href="/">Home</a></li>
              <li><a href="/projects">Projects</a></li>
              <li><a href="/ai-services">AI Services</a></li>
              <li><a href="/settings">Settings</a></li>
            </ul>
          </nav>
        </header>
        <main className="app-main">
          {children}
        </main>
        <footer className="app-footer">
          <p>&copy; 2025 AI Projects. All rights reserved.</p>
        </footer>
      </div>
    </ThemeProvider>
  );
};

export default Layout;
