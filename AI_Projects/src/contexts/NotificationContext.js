import React, { createContext, useContext, useState, useEffect } from 'react';
import { useSnackbar } from 'notistack';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';

const NotificationContext = createContext(null);

export const NotificationProvider = ({ children }) => {
  const { enqueueSnackbar } = useSnackbar();
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [isFetching, setIsFetching] = useState(false);

  const { springProps: notificationSpring } = useAdvancedAnimation({
    from: { opacity: 0, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const addNotification = (notification) => {
    setNotifications(prev => [...prev, { ...notification, unread: true }]);
    setUnreadCount(prev => prev + 1);
    enqueueSnackbar(notification.message, { variant: notification.type || 'info' });
  };

  const markAsRead = (id) => {
    setNotifications(prev =>
      prev.map(n =>
        n.id === id ? { ...n, unread: false } : n
      )
    );
    setUnreadCount(prev => prev - 1);
  };

  const markAllAsRead = () => {
    setNotifications(prev =>
      prev.map(n => ({ ...n, unread: false }))
    );
    setUnreadCount(0);
  };

  const removeNotification = (id) => {
    setNotifications(prev => prev.filter(n => n.id !== id));
  };

  const clearNotifications = () => {
    setNotifications([]);
    setUnreadCount(0);
  };

  useEffect(() => {
    // Simulate fetching notifications
    const fetchNotifications = async () => {
      setIsFetching(true);
      try {
        // Replace with actual API call
        const fetchedNotifications = [
          { id: 1, message: 'New project created', type: 'success', timestamp: Date.now() },
          { id: 2, message: 'File upload completed', type: 'info', timestamp: Date.now() - 3600000 },
          { id: 3, message: 'Project updated', type: 'info', timestamp: Date.now() - 7200000 }
        ];
        setNotifications(fetchedNotifications);
        setUnreadCount(fetchedNotifications.filter(n => !n.read).length);
      } catch (error) {
        enqueueSnackbar('Failed to fetch notifications', { variant: 'error' });
      } finally {
        setIsFetching(false);
      }
    };

    fetchNotifications();
  }, [enqueueSnackbar]);

  return (
    <NotificationContext.Provider
      value={{
        notifications,
        unreadCount,
        isFetching,
        notificationSpring,
        addNotification,
        markAsRead,
        markAllAsRead,
        removeNotification,
        clearNotifications
      }}
    >
      {children}
    </NotificationContext.Provider>
  );
};

export const useNotifications = () => {
  const context = useContext(NotificationContext);
  if (!context) {
    throw new Error('useNotifications must be used within a NotificationProvider');
  }
  return context;
};

export default NotificationContext;
