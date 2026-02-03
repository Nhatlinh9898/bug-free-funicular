import { RateLimiterRedis } from 'rate-limiter-flexible';
import Redis from 'ioredis';
import config from './config';
import logger from './logger';

const redisClient = new Redis({
  host: config.redis.host,
  port: config.redis.port,
  password: config.redis.password
});

const rateLimiter = new RateLimiterRedis({
  storeClient: redisClient,
  keyPrefix: 'rl',
  points: config.rateLimiter.points || 100,
  duration: config.rateLimiter.duration || 60,
  blockDuration: config.rateLimiter.blockDuration || 300
});

class RateLimiter {
  static async consume(userId) {
    try {
      const { consumedPoints, remainingPoints } = await rateLimiter.consume(userId);
      return { consumedPoints, remainingPoints };
    } catch (error) {
      logger.error('Rate limit exceeded:', error);
      throw new Error('Rate limit exceeded');
    }
  }

  static async reset(userId) {
    try {
      await rateLimiter.delete(userId);
      return true;
    } catch (error) {
      logger.error('Error resetting rate limit:', error);
      throw new Error('Failed to reset rate limit');
    }
  }

  static async getPoints(userId) {
    try {
      const points = await rateLimiter.get(userId);
      return points;
    } catch (error) {
      logger.error('Error getting rate limit points:', error);
      throw new Error('Failed to get rate limit points');
    }
  }
}

export default RateLimiter;
