import express from 'express';
import { validateToken } from '../utils/jwt';
import { handleErrors } from '../utils/errorHandler';
import { NotificationService } from '../services/notificationService';

const router = express.Router();

// Middleware to validate JWT
router.use(validateToken);

// Get user notifications
router.get('/:userId', async (req, res) => {
  try {
    const userId = req.params.userId;
    const notifications = await NotificationService.getNotifications(userId);
    res.json(notifications);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Mark notification as read
router.put('/:notificationId/read', async (req, res) => {
  try {
    const notificationId = req.params.notificationId;
    await NotificationService.markAsRead(notificationId);
    res.json({ message: 'Notification marked as read' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Mark all notifications as read
router.put('/:userId/read-all', async (req, res) => {
  try {
    const userId = req.params.userId;
    await NotificationService.markAllAsRead(userId);
    res.json({ message: 'All notifications marked as read' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Delete notification
router.delete('/:notificationId', async (req, res) => {
  try {
    const notificationId = req.params.notificationId;
    await NotificationService.deleteNotification(notificationId);
    res.json({ message: 'Notification deleted' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Create project notification
router.post('/:userId/project', async (req, res) => {
  try {
    const userId = req.params.userId;
    const { projectId, message } = req.body;
    const notification = await NotificationService.createProjectNotification(userId, projectId, message);
    res.json(notification);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Create file notification
router.post('/:userId/file', async (req, res) => {
  try {
    const userId = req.params.userId;
    const { fileId, message } = req.body;
    const notification = await NotificationService.createFileNotification(userId, fileId, message);
    res.json(notification);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Create user notification
router.post('/:userId/user', async (req, res) => {
  try {
    const userId = req.params.userId;
    const { fromUserId, message } = req.body;
    const notification = await NotificationService.createUserNotification(userId, fromUserId, message);
    res.json(notification);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

export default router;
