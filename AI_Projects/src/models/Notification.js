import User from './User';

class Notification {
  constructor(data) {
    this.id = data.id;
    this.userId = data.userId;
    this.type = data.type;
    this.message = data.message;
    this.data = data.data;
    this.read = data.read || false;
    this.createdAt = data.createdAt;
    this.updatedAt = data.updatedAt;
  }

  static async create(data) {
    const notification = new Notification(data);
    
    await Database.transaction(async (client) => {
      const result = await client.query(
        'INSERT INTO notifications (user_id, type, message, data, read) VALUES ($1, $2, $3, $4, $5) RETURNING *',
        [notification.userId, notification.type, notification.message, notification.data, notification.read]
      );
      notification.id = result.rows[0].id;
    });
    
    return notification;
  }

  static async findByUserId(userId) {
    const result = await Database.query(
      'SELECT * FROM notifications WHERE user_id = $1 ORDER BY created_at DESC',
      [userId]
    );
    return result.map(row => new Notification(row));
  }

  static async markAsRead(notificationId) {
    await Database.query(
      'UPDATE notifications SET read = true, updated_at = NOW() WHERE id = $1',
      [notificationId]
    );
  }

  static async markAllAsRead(userId) {
    await Database.query(
      'UPDATE notifications SET read = true, updated_at = NOW() WHERE user_id = $1',
      [userId]
    );
  }

  static async countUnread(userId) {
    const result = await Database.query(
      'SELECT COUNT(*) as count FROM notifications WHERE user_id = $1 AND read = false',
      [userId]
    );
    return result[0].count;
  }

  static async delete(notificationId) {
    await Database.query(
      'DELETE FROM notifications WHERE id = $1',
      [notificationId]
    );
  }

  async getUser() {
    return await User.findById(this.userId);
  }
}

export default Notification;
