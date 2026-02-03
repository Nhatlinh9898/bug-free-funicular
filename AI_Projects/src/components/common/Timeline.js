import React from 'react';
import {
  Box,
  Timeline,
  TimelineItem,
  TimelineSeparator,
  TimelineConnector,
  TimelineContent,
  TimelineDot,
  TimelineOppositeContent,
  Paper,
  Typography,
  useTheme
} from '@mui/material';

const Timeline = ({
  items,
  align = 'alternate',
  position = 'left',
  color = 'primary',
  ...props
}) => {
  const theme = useTheme();

  return (
    <Box sx={{ mt: 2 }} {...props}>
      <Timeline position={position} align={align}>
        {items.map((item, index) => (
          <TimelineItem key={index}>
            <TimelineOppositeContent
              sx={{ m: 'auto 0' }}
              align="right"
              variant="body2"
              color="text.secondary"
            >
              {item.date}
            </TimelineOppositeContent>
            <TimelineSeparator>
              <TimelineDot color={color} variant={item.completed ? 'filled' : 'outlined'}>
                {item.icon}
              </TimelineDot>
              <TimelineConnector />
            </TimelineSeparator>
            <TimelineContent>
              <Paper
                elevation={3}
                sx={{
                  p: 2,
                  bgcolor: theme.palette.background.paper
                }}
              >
                <Typography variant="h6" component="h3">
                  {item.title}
                </Typography>
                <Typography>{item.description}</Typography>
              </Paper>
            </TimelineContent>
          </TimelineItem>
        ))}
      </Timeline>
    </Box>
  );
};

export default Timeline;
