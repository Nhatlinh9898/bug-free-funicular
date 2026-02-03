import React from 'react';
import {
  Box,
  Typography,
  Timeline,
  TimelineItem,
  TimelineSeparator,
  TimelineConnector,
  TimelineContent,
  TimelineDot,
  TimelineOppositeContent,
  useTheme,
  useMediaQuery,
  styled
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const TimelineContainer = styled(Box)(({ theme }) => ({
  p: 2,
  bgcolor: 'background.paper',
  borderRadius: 2,
  transition: 'transform 0.2s ease-in-out',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8]
  }
}));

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

const AIProjectTimeline = ({
  project,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: timelineSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const getTimelineItems = () => {
    const items = [
      {
        title: 'Project Created',
        date: project.createdAt,
        status: 'draft',
        description: 'Project was created and initialized'
      }
    ];

    if (project.updatedAt) {
      items.push({
        title: 'Last Updated',
        date: project.updatedAt,
        status: project.status,
        description: 'Project was last updated'
      });
    }

    if (project.status === 'completed') {
      items.push({
        title: 'Project Completed',
        date: new Date().toISOString(),
        status: 'completed',
        description: 'Project has been successfully completed'
      });
    }

    if (project.status === 'archived') {
      items.push({
        title: 'Project Archived',
        date: new Date().toISOString(),
        status: 'archived',
        description: 'Project has been archived'
      });
    }

    return items;
  };

  const timelineItems = getTimelineItems();

  return (
    <TimelineContainer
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
        Project Timeline
      </Typography>

      <Timeline position="alternate">
        {timelineItems.map((item, index) => (
          <TimelineItem key={index}>
            <TimelineOppositeContent>
              <Typography
                variant="body2"
                color="text.secondary"
                sx={{ mb: 1 }}
              >
                {new Date(item.date).toLocaleDateString()}
              </Typography>
            </TimelineOppositeContent>
            <TimelineSeparator>
              <TimelineDot
                color={getStatusColor(item.status)}
              >
                {getStatusIcon(item.status)}
              </TimelineDot>
              {index < timelineItems.length - 1 && (
                <TimelineConnector />
              )}
            </TimelineSeparator>
            <TimelineContent>
              <Typography variant="h6" component="span">
                {item.title}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {item.description}
              </Typography>
            </TimelineContent>
          </TimelineItem>
        ))}
      </Timeline>
    </TimelineContainer>
  );
};

export default AIProjectTimeline;
