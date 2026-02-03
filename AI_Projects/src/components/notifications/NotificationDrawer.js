import React from 'react';
import {
  Drawer,
  Box,
  Typography,
  IconButton,
  Button,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Close as CloseIcon,
  CheckCircle as CheckCircleIcon,
  Delete as DeleteIcon
} from '@mui/icons-material';
import NotificationList from './NotificationList';
import { useNotifications } from '../../contexts/NotificationContext';

const NotificationDrawer = ({
  open,
  onClose,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const {
    notifications,
    unreadCount,
    markAllAsRead,
    clearNotifications
  } = useNotifications();

  const handleMarkAllAsRead = () => {
    markAllAsRead();
    onClose();
  };

  const handleClearAll = () => {
    clearNotifications();
    onClose();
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
            variant="h6"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              color: theme.palette.text.primary
            }}
          >
            Notifications
          </Typography>
          <IconButton onClick={onClose}>
            <CloseIcon />
          </IconButton>
        </Box>

        <NotificationList
          notifications={notifications}
          onMarkAsRead={(id) => {
            markAllAsRead(id);
            onClose();
          }}
          onRemove={(id) => {
            clearNotifications(id);
            onClose();
          }}
        />

        <Box sx={{ mt: 2, display: 'flex', gap: 2 }}>
          <Button
            variant="contained"
            color="success"
            startIcon={<CheckCircleIcon />}
            onClick={handleMarkAllAsRead}
            disabled={unreadCount === 0}
          >
            Mark All as Read
          </Button>
          <Button
            variant="contained"
            color="error"
            startIcon={<DeleteIcon />}
            onClick={handleClearAll}
            disabled={notifications.length === 0}
          >
            Clear All
          </Button>
        </Box>
      </Box>
    </Drawer>
  );
};

export default NotificationDrawer;
