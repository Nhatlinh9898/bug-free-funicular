import React from 'react';
import {
  Box,
  Typography,
  Grid,
  Card,
  CardContent,
  useTheme,
  useMediaQuery,
  styled
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const StatsCard = styled(Card)(({ theme }) => ({
  height: '100%',
  display: 'flex',
  flexDirection: 'column',
  alignItems: 'center',
  justifyContent: 'center',
  textAlign: 'center',
  transition: 'transform 0.2s ease-in-out',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8]
  }
}));

const AIProjectStats = ({
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projects } = useAIProject();
  const { springProps: statsSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const calculateStats = () => {
    const stats = {
      total: projects.length,
      draft: projects.filter(p => p.status === 'draft').length,
      active: projects.filter(p => p.status === 'active').length,
      completed: projects.filter(p => p.status === 'completed').length,
      archived: projects.filter(p => p.status === 'archived').length,
      image: projects.filter(p => p.type === 'image').length,
      text: projects.filter(p => p.type === 'text').length,
      speech: projects.filter(p => p.type === 'speech').length
    };

    return stats;
  };

  const stats = calculateStats();

  const getStatusColor = (status) => {
    switch (status.toLowerCase()) {
      case 'active':
        return 'success';
      case 'draft':
        return 'warning';
      case 'completed':
        return 'primary';
      case 'archived':
        return 'grey';
      default:
        return 'default';
    }
  };

  return (
    <Box
      sx={{
        p: 3,
        bgcolor: 'background.paper',
        borderRadius: 2,
        ...sx
      }}
      {...props}
    >
      <Typography
        variant="h5"
        sx={{
          mb: 3,
          fontWeight: theme.typography.fontWeightMedium,
          color: theme.palette.text.primary
        }}
      >
        Project Statistics
      </Typography>

      <Grid container spacing={3}>
        {/* Status Stats */}
        <Grid item xs={12} md={4}>
          <Typography variant="h6" sx={{ mb: 2 }}>Status</Typography>
          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color={theme.palette[getStatusColor('active')].main}>
                    {stats.active}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Active
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color={theme.palette[getStatusColor('draft')].main}>
                    {stats.draft}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Draft
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color={theme.palette[getStatusColor('completed')].main}>
                    {stats.completed}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Completed
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color={theme.palette[getStatusColor('archived')].main}>
                    {stats.archived}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Archived
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
          </Grid>
        </Grid>

        {/* Type Stats */}
        <Grid item xs={12} md={4}>
          <Typography variant="h6" sx={{ mb: 2 }}>Types</Typography>
          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color="primary">
                    {stats.image}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Image Projects
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color="secondary">
                    {stats.text}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Text Projects
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
            <Grid item xs={12} sm={6}>
              <StatsCard>
                <CardContent>
                  <Typography variant="h4" color="success">
                    {stats.speech}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Speech Projects
                  </Typography>
                </CardContent>
              </StatsCard>
            </Grid>
          </Grid>
        </Grid>

        {/* Total Stats */}
        <Grid item xs={12} md={4}>
          <StatsCard sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h4" color="primary" sx={{ mb: 2 }}>
                {stats.total}
              </Typography>
              <Typography variant="h6" color="text.secondary">
                Total Projects
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
                Last updated: {new Date().toLocaleDateString()}
              </Typography>
            </CardContent>
          </StatsCard>
        </Grid>
      </Grid>
    </Box>
  );
};

export default AIProjectStats;
