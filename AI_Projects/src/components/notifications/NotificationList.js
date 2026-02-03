import React from 'react';
import {
  Box,
  List,
  ListItem,
  ListItemAvatar,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  Avatar,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  CheckCircle as CheckCircleIcon,
  Delete as DeleteIcon,
  Info as InfoIcon,
  Warning as WarningIcon,
  Error as ErrorIcon
} from '@mui/icons-material';
import { useAdvancedVirtualList } from '../hooks/useAdvancedVirtualList';

const NotificationList = ({
  notifications,
  onMarkAsRead,
  onRemove,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  const { springProps: listSpring } = useAdvancedVirtualList({
    items: notifications,
    itemHeight: 80,
    overscan: 5,
    containerHeight: 400
  });

  const getNotificationIcon = (notification) => {
    switch (notification.type) {
      case 'success':
        return <Avatar sx={{ bgcolor: 'success.main' }}><CheckCircleIcon /></Avatar>;
      case 'warning':
        return <Avatar sx={{ bgcolor: 'warning.main' }}><WarningIcon /></Avatar>;
      case 'error':
        return <Avatar sx={{ bgcolor: 'error.main' }}><ErrorIcon /></Avatar>;
      default:
        return <Avatar sx={{ bgcolor: 'info.main' }}><InfoIcon /></Avatar>;
    }
  };

  return (
    <Box
      sx={{
        overflow: 'auto',
        maxHeight: 400,
        ...sx
      }}
      {...props}
    >
      <List>
        {notifications.map((notification) => (
          <ListItem
            key={notification.id}
            sx={{
              bgcolor: notification.unread ? 'action.hover' : 'background.paper',
              borderRadius: 1,
              mb: 1,
              transition: theme.transitions.create(['background-color']),
              '&:hover': {
                bgcolor: 'action.hover'
              }
            }}
          >
            <ListItemAvatar>
              {getNotificationIcon(notification)}
            </ListItemAvatar>
            <ListItemText
              primary={
                <Typography
                  variant="body1"
                  sx={{
                    display: '-webkit-box',
                    WebkitBoxOrient: 'vertical',
                    WebkitLineClamp: 2,
                    overflow: 'hidden'
                  }}
                >
                  {notification.message}
                </Typography>
              }
              secondary={
                <Typography
                  variant="caption"
                  color="text.secondary"
                  sx={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 1
                  }}
                >
                  {new Date(notification.timestamp).toLocaleDateString()}
                </Typography>
              }
            />
            <ListItemSecondaryAction>
              {notification.unread && (
                <IconButton
                  edge="end"
                  onClick={() => onMarkAsRead(notification.id)}
                  sx={{
                    color: 'primary.main',
                    '&:hover': {
                      bgcolor: 'primary.light'
                    }
                  }}
                >
                  <CheckCircleIcon />
                </IconButton>
              )}
              <IconButton
                edge="end"
                onClick={() => onRemove(notification.id)}
                sx={{
                  color: 'error.main',
                  '&:hover': {
                    bgcolor: 'error.light'
                  }
                }}
              >
                <DeleteIcon />
              </IconButton>
            </ListItemSecondaryAction>
          </ListItem>
        ))}
      </List>
    </Box>
  );
};

export default NotificationList;
