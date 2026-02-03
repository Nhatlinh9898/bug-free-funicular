import React, { createContext, useContext, useState, useEffect } from 'react';
import { useLocalStorage } from '../../hooks/useLocalStorage';
import { useTheme } from '../../theme/ThemeProvider';

const AppContext = createContext();

export const AppProvider = ({ children }) => {
  // Theme state
  const { theme, toggleTheme } = useTheme();

  // User preferences
  const [preferences, setPreferences] = useLocalStorage('preferences', {
    darkMode: false,
    language: 'en',
    notifications: true,
    fontSize: 'medium'
  });

  // Application state
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Update preferences
  const updatePreferences = (newPreferences) => {
    setPreferences({
      ...preferences,
      ...newPreferences
    });
  };

  // Error handling
  const handleError = (error) => {
    setError(error);
    console.error('Application error:', error);
  };

  // Clear error
  const clearError = () => {
    setError(null);
  };

  // Loading state
  const setLoadingState = (isLoading) => {
    setLoading(isLoading);
  };

  return (
    <AppContext.Provider
      value={{
        theme,
        toggleTheme,
        preferences,
        updatePreferences,
        loading,
        setLoading: setLoadingState,
        error,
        handleError,
        clearError
      }}
    >
      {children}
    </AppContext.Provider>
  );
};

export const useAppContext = () => {
  const context = useContext(AppContext);
  if (!context) {
    throw new Error('useAppContext must be used within an AppProvider');
  }
  return context;
};
