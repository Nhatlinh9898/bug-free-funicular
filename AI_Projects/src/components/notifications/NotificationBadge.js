import React from 'react';
import {
  Badge,
  IconButton,
  Tooltip,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { Notifications as NotificationsIcon } from '@mui/icons-material';
import { useNotifications } from '../../contexts/NotificationContext';

const NotificationBadge = ({
  onClick,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { unreadCount } = useNotifications();

  return (
    <Tooltip title={`You have ${unreadCount} unread notifications`}>
      <IconButton
        onClick={onClick}
        sx={{
          position: 'relative',
          p: isSmallScreen ? 0.5 : 1,
          ...sx
        }}
        {...props}
      >
        <Badge
          badgeContent={unreadCount}
          color="error"
          sx={{
            '& .MuiBadge-badge': {
              top: -2,
              right: -2,
              padding: '0 4px',
              fontSize: '0.75rem'
            }
          }}
        >
          <NotificationsIcon sx={{ fontSize: isSmallScreen ? 20 : 24 }} />
        </Badge>
      </IconButton>
    </Tooltip>
  );
};

export default NotificationBadge;
