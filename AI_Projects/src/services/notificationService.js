import Notification from '../models/Notification';
import { JWTUtils } from '../utils/jwt';
import { validate } from '../utils/validator';

export class NotificationService {
  static async createNotification(userId, type, message, data = {}) {
    try {
      const notificationData = validate('notification', {
        type,
        message,
        data
      });

      const notification = await Notification.create({
        userId,
        ...notificationData
      });

      return notification;
    } catch (error) {
      throw error;
    }
  }

  static async getNotifications(userId) {
    try {
      const notifications = await Notification.findByUserId(userId);
      return notifications;
    } catch (error) {
      throw error;
    }
  }

  static async markAsRead(notificationId) {
    try {
      await Notification.markAsRead(notificationId);
    } catch (error) {
      throw error;
    }
  }

  static async markAllAsRead(userId) {
    try {
      await Notification.markAllAsRead(userId);
    } catch (error) {
      throw error;
    }
  }

  static async countUnread(userId) {
    try {
      return await Notification.countUnread(userId);
    } catch (error) {
      throw error;
    }
  }

  static async deleteNotification(notificationId) {
    try {
      await Notification.delete(notificationId);
    } catch (error) {
      throw error;
    }
  }

  static async createProjectNotification(userId, projectId, message) {
    try {
      const notification = await this.createNotification(
        userId,
        'project',
        message,
        { projectId }
      );
      return notification;
    } catch (error) {
      throw error;
    }
  }

  static async createFileNotification(userId, fileId, message) {
    try {
      const notification = await this.createNotification(
        userId,
        'file',
        message,
        { fileId }
      );
      return notification;
    } catch (error) {
      throw error;
    }
  }

  static async createUserNotification(userId, fromUserId, message) {
    try {
      const notification = await this.createNotification(
        userId,
        'user',
        message,
        { fromUserId }
      );
      return notification;
    } catch (error) {
      throw error;
    }
  }
}

export default NotificationService;
