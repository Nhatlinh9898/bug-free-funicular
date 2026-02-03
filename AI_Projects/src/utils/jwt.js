import jwt from 'jsonwebtoken';
import config from './config';
import logger from './logger';

const JWT_SECRET = config.jwtSecret || process.env.JWT_SECRET || 'your-secret-key';

export class JWTUtils {
  static sign(payload, options = {}) {
    try {
      const defaults = {
        expiresIn: '24h',
        algorithm: 'HS256'
      };
      
      const token = jwt.sign(payload, JWT_SECRET, { ...defaults, ...options });
      return token;
    } catch (error) {
      logger.error('Error signing JWT:', error);
      throw new Error('Failed to sign JWT');
    }
  }

  static verify(token) {
    try {
      return jwt.verify(token, JWT_SECRET);
    } catch (error) {
      logger.error('Error verifying JWT:', error);
      throw new Error('Invalid or expired token');
    }
  }

  static decode(token) {
    try {
      return jwt.decode(token);
    } catch (error) {
      logger.error('Error decoding JWT:', error);
      throw new Error('Failed to decode token');
    }
  }

  static generateToken(userId, role = 'user') {
    try {
      const payload = {
        userId,
        role,
        iat: Math.floor(Date.now() / 1000)
      };

      return this.sign(payload);
    } catch (error) {
      logger.error('Error generating token:', error);
      throw new Error('Failed to generate token');
    }
  }

  static async validateToken(req, res, next) {
    try {
      const token = req.headers.authorization?.split(' ')[1];
      
      if (!token) {
        throw new Error('No token provided');
      }

      const decoded = this.verify(token);
      req.user = decoded;
      next();
    } catch (error) {
      logger.error('Token validation failed:', error);
      res.status(401).json({ error: 'Unauthorized' });
    }
  }
}

export default JWTUtils;
