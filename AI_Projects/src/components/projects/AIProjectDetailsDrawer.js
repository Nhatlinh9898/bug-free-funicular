import React from 'react';
import {
  Drawer,
  Box,
  Typography,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Divider,
  IconButton,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Close as CloseIcon,
  Description as DescriptionIcon,
  Timeline as TimelineIcon,
  Assessment as AssessmentIcon,
  History as HistoryIcon,
  Share as ShareIcon,
  Edit as EditIcon,
  Delete as DeleteIcon
} from '@mui/icons-material';
import AIProjectProgress from './AIProjectProgress';
import AIProjectTimeline from './AIProjectTimeline';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectDetailsDrawer = ({
  open,
  onClose,
  project,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: drawerSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateX(20px)' },
    to: { opacity: 1, transform: 'translateX(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleAction = (action) => {
    switch (action) {
      case 'edit':
        // Implement edit logic
        break;
      case 'delete':
        // Implement delete logic
        break;
      case 'share':
        // Implement share logic
        break;
      default:
        break;
    }
  };

  return (
    <Drawer
      anchor="right"
      open={open}
      onClose={onClose}
      sx={{
        '& .MuiDrawer-paper': {
          width: isSmallScreen ? '100%' : '400px',
          ...sx
        }
      }}
      {...props}
    >
      <Box sx={{ p: 3 }}>
        <Box
          sx={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            mb: 3
          }}
        >
          <Typography
            variant="h5"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              color: theme.palette.text.primary
            }}
          >
            {project.name}
          </Typography>
          <IconButton onClick={onClose}>
            <CloseIcon />
          </IconButton>
        </Box>

        <Box sx={{ mb: 3 }}>
          <Typography variant="body2" color="text.secondary">
            {project.description}
          </Typography>
        </Box>

        <Divider sx={{ my: 2 }} />

        <List>
          <ListItem button onClick={() => handleAction('edit')}>
            <ListItemIcon>
              <EditIcon />
            </ListItemIcon>
            <ListItemText primary="Edit Project" />
          </ListItem>
          <ListItem button onClick={() => handleAction('delete')}>
            <ListItemIcon>
              <DeleteIcon />
            </ListItemIcon>
            <ListItemText primary="Delete Project" />
          </ListItem>
          <ListItem button onClick={() => handleAction('share')}>
            <ListItemIcon>
              <ShareIcon />
            </ListItemIcon>
            <ListItemText primary="Share Project" />
          </ListItem>
        </List>

        <Divider sx={{ my: 2 }} />

        <Box sx={{ mb: 3 }}>
          <AIProjectProgress project={project} />
        </Box>

        <Box>
          <AIProjectTimeline project={project} />
        </Box>
      </Box>
    </Drawer>
  );
};

export default AIProjectDetailsDrawer;
