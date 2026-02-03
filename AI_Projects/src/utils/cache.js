import Redis from 'ioredis';
import config from './config';
import logger from './logger';

class CacheService {
  constructor() {
    this.client = new Redis({
      host: config.redis.host,
      port: config.redis.port,
      password: config.redis.password
    });
  }

  async set(key, value, ttl = 3600) {
    try {
      await this.client.set(key, JSON.stringify(value));
      await this.client.expire(key, ttl);
      return true;
    } catch (error) {
      logger.error('Error setting cache:', error);
      throw new Error('Failed to set cache');
    }
  }

  async get(key) {
    try {
      const value = await this.client.get(key);
      return value ? JSON.parse(value) : null;
    } catch (error) {
      logger.error('Error getting cache:', error);
      throw new Error('Failed to get cache');
    }
  }

  async delete(key) {
    try {
      await this.client.del(key);
      return true;
    } catch (error) {
      logger.error('Error deleting cache:', error);
      throw new Error('Failed to delete cache');
    }
  }

  async clear() {
    try {
      await this.client.flushdb();
      return true;
    } catch (error) {
      logger.error('Error clearing cache:', error);
      throw new Error('Failed to clear cache');
    }
  }

  async increment(key, amount = 1) {
    try {
      return await this.client.incrby(key, amount);
    } catch (error) {
      logger.error('Error incrementing cache:', error);
      throw new Error('Failed to increment cache');
    }
  }

  async decrement(key, amount = 1) {
    try {
      return await this.client.decrby(key, amount);
    } catch (error) {
      logger.error('Error decrementing cache:', error);
      throw new Error('Failed to decrement cache');
    }
  }
}

export default new CacheService();
