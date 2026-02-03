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
import AIProjectStats from './AIProjectStats';
import AIProjectList from './AIProjectList';
import AIProjectFilter from './AIProjectFilter';
import AIProjectToolbar from './AIProjectToolbar';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const DashboardContainer = styled(Box)(({ theme }) => ({
  minHeight: '100vh',
  bgcolor: theme.palette.background.default,
  p: 3
}));

const AIProjectDashboard = ({
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projects } = useAIProject();
  const { springProps: dashboardSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleFilter = (filters) => {
    // Implement filter logic
  };

  const handleSort = () => {
    // Implement sort logic
  };

  const handleSearch = () => {
    // Implement search logic
  };

  return (
    <DashboardContainer
      sx={{
        ...sx
      }}
      {...props}
    >
      <AIProjectToolbar
        onFilter={handleFilter}
        onSort={handleSort}
        onSearch={handleSearch}
      />

      <Box sx={{ mt: 4 }}>
        <Grid container spacing={3}>
          <Grid item xs={12} md={4}>
            <AIProjectStats />
          </Grid>
          <Grid item xs={12} md={8}>
            <Box sx={{ mb: 3 }}>
              <AIProjectFilter onFilter={handleFilter} />
            </Box>
            <AIProjectList
              onProjectClick={(project) => {
                // Implement project click logic
              }}
              onProjectDelete={(projectId) => {
                // Implement project delete logic
              }}
            />
          </Grid>
        </Grid>
      </Box>
    </DashboardContainer>
  );
};

export default AIProjectDashboard;
