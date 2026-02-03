import React, { useCallback, useMemo } from 'react';
import {
  Box,
  Grid,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import AIProjectCard from './AIProjectCard';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectList = ({
  onProjectClick,
  onProjectDelete,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projects, isFetching } = useAIProject();
  const { springProps: listSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const sortedProjects = useMemo(() => {
    return [...projects].sort((a, b) => {
      const statusOrder = {
        active: 1,
        draft: 2,
        completed: 3,
        archived: 4
      };
      return statusOrder[a.status] - statusOrder[b.status];
    });
  }, [projects]);

  const handleProjectClick = useCallback((project) => {
    if (onProjectClick) {
      onProjectClick(project);
    }
  }, [onProjectClick]);

  const handleProjectDelete = useCallback((projectId) => {
    if (onProjectDelete) {
      onProjectDelete(projectId);
    }
  }, [onProjectDelete]);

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
        AI Projects
      </Typography>

      {isFetching ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
          <Typography>Loading projects...</Typography>
        </Box>
      ) : (
        <Grid container spacing={3}>
          {sortedProjects.map((project) => (
            <Grid item xs={12} sm={6} md={4} key={project.id}>
              <AIProjectCard
                project={project}
                onClick={handleProjectClick}
                onDelete={handleProjectDelete}
              />
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
};

export default AIProjectList;
