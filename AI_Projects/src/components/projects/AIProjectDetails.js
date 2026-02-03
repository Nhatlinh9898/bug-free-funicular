import React from 'react';
import {
  Box,
  Typography,
  Grid,
  Card,
  CardContent,
  CardHeader,
  Avatar,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';
import {
  Timeline,
  TimelineItem,
  TimelineSeparator,
  TimelineConnector,
  TimelineContent,
  TimelineDot,
  TimelineOppositeContent
} from '@mui/lab';

const AIProjectDetails = ({
  project,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projectSpring } = useAIProject();
  const { springProps: detailsSpring } = useAdvancedAnimation({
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
    <Box
      sx={{
        p: 3,
        bgcolor: 'background.paper',
        borderRadius: 2,
        ...sx
      }}
      {...props}
    >
      <Grid container spacing={3}>
        <Grid item xs={12} md={8}>
          <Card
            sx={{
              height: '100%',
              display: 'flex',
              flexDirection: 'column'
            }}
          >
            <CardHeader
              title={project.name}
              subheader={project.description}
              avatar={
                <Avatar
                  sx={{ bgcolor: theme.palette[getStatusColor(project.status)].main }}
                >
                  {project.status[0].toUpperCase()}
                </Avatar>
              }
            />
            <CardContent sx={{ flexGrow: 1 }}>
              <Typography variant="body2" color="text.secondary">
                Created: {new Date(project.createdAt).toLocaleDateString()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Updated: {new Date(project.updatedAt).toLocaleDateString()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Type: {project.type}
              </Typography>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card>
            <CardHeader title="Project Timeline" />
            <CardContent>
              <Timeline position="alternate">
                <TimelineItem>
                  <TimelineOppositeContent>
                    <Typography variant="body2" color="text.secondary">
                      {new Date(project.createdAt).toLocaleDateString()}
                    </Typography>
                  </TimelineOppositeContent>
                  <TimelineSeparator>
                    <TimelineDot color="primary" />
                    <TimelineConnector />
                  </TimelineSeparator>
                  <TimelineContent>
                    <Typography variant="body2">Project Created</Typography>
                  </TimelineContent>
                </TimelineItem>
                {project.updatedAt && (
                  <TimelineItem>
                    <TimelineOppositeContent>
                      <Typography variant="body2" color="text.secondary">
                        {new Date(project.updatedAt).toLocaleDateString()}
                      </Typography>
                    </TimelineOppositeContent>
                    <TimelineSeparator>
                      <TimelineDot color="primary" />
                      <TimelineConnector />
                    </TimelineSeparator>
                    <TimelineContent>
                      <Typography variant="body2">Last Updated</Typography>
                    </TimelineContent>
                  </TimelineItem>
                )}
              </Timeline>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default AIProjectDetails;
