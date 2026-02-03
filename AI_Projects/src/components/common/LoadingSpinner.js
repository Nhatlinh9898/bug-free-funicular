import React from 'react';
import {
  Box,
  CircularProgress,
  Typography,
  Paper,
  useTheme
} from '@mui/material';

const LoadingSpinner = ({ message = 'Loading...' }) => {
  const theme = useTheme();

  return (
    <Paper
      elevation={3}
      sx={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        p: 4,
        minHeight: 200,
        bgcolor: theme.palette.background.paper
      }}
    >
      <Box sx={{ mb: 2 }}>
        <CircularProgress size={40} />
      </Box>
      <Typography variant="subtitle1" color="textSecondary">
        {message}
      </Typography>
    </Paper>
  );
};

export default LoadingSpinner;
