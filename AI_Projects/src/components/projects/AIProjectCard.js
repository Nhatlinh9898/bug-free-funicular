import React from 'react';
import {
  Card,
  CardContent,
  CardActions,
  Typography,
  Button,
  Chip,
  Box,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectCard = ({
  project,
  onClick,
  onDelete,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projectSpring } = useAIProject();
  const { springProps: cardSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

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
    <Card
      sx={{
        height: '100%',
        transition: 'transform 0.2s ease-in-out',
        '&:hover': {
          transform: 'translateY(-4px)',
          boxShadow: theme.shadows[8]
        },
        ...sx
      }}
      {...props}
    >
      <CardContent>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
          <Typography
            variant="h6"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              flexGrow: 1,
              color: theme.palette.text.primary
            }}
          >
            {project.name}
          </Typography>
          <Chip
            label={project.status}
            color={getStatusColor(project.status)}
            size="small"
          />
        </Box>
        <Typography
          variant="body2"
          color="text.secondary"
          sx={{
            display: '-webkit-box',
            WebkitBoxOrient: 'vertical',
            WebkitLineClamp: 3,
            overflow: 'hidden'
          }}
        >
          {project.description}
        </Typography>
        <Box sx={{ mt: 2 }}>
          <Typography
            variant="caption"
            color="text.secondary"
            sx={{ display: 'flex', alignItems: 'center', gap: 1 }}
          >
            <span>Created: {new Date(project.createdAt).toLocaleDateString()}</span>
            <span>Updated: {new Date(project.updatedAt).toLocaleDateString()}</span>
          </Typography>
        </Box>
      </CardContent>
      <CardActions sx={{ p: 2 }}>
        <Button
          variant="contained"
          onClick={() => onClick(project)}
          sx={{
            bgcolor: theme.palette.primary.main,
            '&:hover': {
              bgcolor: theme.palette.primary.dark
            }
          }}
        >
          Open Project
        </Button>
        <Button
          variant="outlined"
          color="error"
          onClick={() => onDelete(project.id)}
          sx={{ ml: 1 }}
        >
          Delete
        </Button>
      </CardActions>
    </Card>
  );
};

export default AIProjectCard;
