import React from 'react';
import {
  Box,
  Container,
  Typography,
  Button,
  Link,
  Paper,
  Grid
} from '@mui/material';
import { useNavigate } from 'react-router-dom';

const NotFound = () => {
  const navigate = useNavigate();

  return (
    <Container maxWidth="md" sx={{ mt: 8, mb: 4 }}>
      <Paper elevation={3} sx={{ p: 4 }}>
        <Grid container spacing={2} alignItems="center">
          <Grid item xs={12}>
            <Typography variant="h1" component="h1" align="center">
              404
            </Typography>
          </Grid>
          
          <Grid item xs={12}>
            <Typography variant="h4" component="h2" align="center" gutterBottom>
              Page Not Found
            </Typography>
          </Grid>
          
          <Grid item xs={12}>
            <Typography variant="body1" align="center" paragraph>
              The page you're looking for doesn't exist or has been moved.
            </Typography>
          </Grid>
          
          <Grid item xs={12}>
            <Box sx={{ textAlign: 'center' }}>
              <Button
                variant="contained"
                color="primary"
                onClick={() => navigate(-1)}
                sx={{ mr: 2 }}
              >
                Go Back
              </Button>
              <Button
                variant="outlined"
                color="primary"
                component={Link}
                to="/dashboard"
              >
                Go to Dashboard
              </Button>
            </Box>
          </Grid>
        </Grid>
      </Paper>
    </Container>
  );
};

export default NotFound;
