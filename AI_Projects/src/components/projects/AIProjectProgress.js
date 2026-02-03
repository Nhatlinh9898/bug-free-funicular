import React from 'react';
import {
  Box,
  Typography,
  LinearProgress,
  useTheme,
  useMediaQuery,
  styled
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const ProgressContainer = styled(Box)(({ theme }) => ({
  p: 2,
  bgcolor: 'background.paper',
  borderRadius: 2,
  transition: 'transform 0.2s ease-in-out',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8]
  }
}));

const AIProjectProgress = ({
  project,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: progressSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const calculateProgress = () => {
    const statusProgress = {
      draft: 0,
      active: 50,
      completed: 100,
      archived: 100
    };
    return statusProgress[project.status.toLowerCase()] || 0;
  };

  const getStatusText = () => {
    switch (project.status.toLowerCase()) {
      case 'draft':
        return 'Project is in draft phase';
      case 'active':
        return 'Project is actively being worked on';
      case 'completed':
        return 'Project has been completed';
      case 'archived':
        return 'Project has been archived';
      default:
        return 'Project status unknown';
    }
  };

  const progress = calculateProgress();
  const statusText = getStatusText();

  return (
    <ProgressContainer
      sx={{
        ...sx
      }}
      {...props}
    >
      <Typography
        variant="h6"
        sx={{
          mb: 2,
          fontWeight: theme.typography.fontWeightMedium,
          color: theme.palette.text.primary
        }}
      >
        Project Progress
      </Typography>

      <Box sx={{ mb: 2 }}>
        <Typography
          variant="body2"
          color="text.secondary"
          sx={{ mb: 1 }}
        >
          {statusText}
        </Typography>
        <LinearProgress
          variant="determinate"
          value={progress}
          sx={{
            height: 10,
            borderRadius: 5,
            bgcolor: 'grey.200',
            '& .MuiLinearProgress-bar': {
              borderRadius: 5,
              bgcolor: theme.palette.primary.main
            }
          }}
        />
      </Box>

      <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
        <Typography variant="body2" color="text.secondary">
          {project.status}
        </Typography>
        <Typography variant="body2" color="text.secondary">
          {progress}% Complete
        </Typography>
      </Box>
    </ProgressContainer>
  );
};

export default AIProjectProgress;
