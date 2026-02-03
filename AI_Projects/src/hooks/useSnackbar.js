import { useState } from 'react';

export const useSnackbar = () => {
  const [snackbar, setSnackbar] = useState({
    open: false,
    message: '',
    severity: 'info',
    title: '',
    autoHideDuration: 6000
  });

  const showSnackbar = (message, severity = 'info', title = '', duration = 6000) => {
    setSnackbar({
      open: true,
      message,
      severity,
      title,
      autoHideDuration: duration
    });
  };

  const closeSnackbar = () => {
    setSnackbar({
      ...snackbar,
      open: false
    });
  };

  return {
    snackbar,
    showSnackbar,
    closeSnackbar
  };
};
