import User from '../models/User';
import EmailService from '../utils/email';
import logger from '../utils/logger';
import { JWTUtils } from '../utils/jwt';

class AuthService {
  static async register(data) {
    try {
      // Check if user already exists
      const existingUser = await User.findByEmail(data.email);
      if (existingUser) {
        throw new Error('Email already registered');
      }

      // Create user
      const user = await User.create({
        ...data,
        role: 'user'
      });

      // Generate verification code
      const verificationCode = Math.random().toString(36).substring(2, 15);
      
      // Send verification email
      await EmailService.sendVerificationEmail(data.email, verificationCode);

      // Store verification code
      await Database.query(
        'INSERT INTO user_verifications (user_id, code, expires_at) VALUES ($1, $2, $3)',
        [user.id, verificationCode, new Date(Date.now() + 24 * 60 * 60 * 1000)] // 24 hours
      );

      return user;
    } catch (error) {
      logger.error('Registration error:', error);
      throw error;
    }
  }

  static async login(email, password) {
    try {
      const user = await User.findByEmail(email);
      if (!user) {
        throw new Error('Invalid credentials');
      }

      const isValidPassword = await user.comparePassword(password);
      if (!isValidPassword) {
        throw new Error('Invalid credentials');
      }

      if (user.status !== 'active') {
        throw new Error('Account not verified');
      }

      const token = await user.generateToken();
      return { user, token };
    } catch (error) {
      logger.error('Login error:', error);
      throw error;
    }
  }

  static async verifyEmail(code) {
    try {
      const result = await Database.query(
        'SELECT * FROM user_verifications WHERE code = $1 AND expires_at > NOW()',
        [code]
      );

      if (result.length === 0) {
        throw new Error('Invalid or expired verification code');
      }

      const verification = result[0];
      const user = await User.findById(verification.user_id);

      if (!user) {
        throw new Error('User not found');
      }

      await Database.transaction(async (client) => {
        await client.query(
          'UPDATE users SET status = $1 WHERE id = $2',
          ['active', user.id]
        );
        await client.query(
          'DELETE FROM user_verifications WHERE user_id = $1',
          [user.id]
        );
      });

      return user;
    } catch (error) {
      logger.error('Email verification error:', error);
      throw error;
    }
  }

  static async resetPassword(email) {
    try {
      const user = await User.findByEmail(email);
      if (!user) {
        throw new Error('Email not found');
      }

      const resetToken = Math.random().toString(36).substring(2, 15);
      
      // Send reset password email
      await EmailService.sendResetPasswordEmail(email, resetToken);

      // Store reset token
      await Database.query(
        'INSERT INTO password_resets (user_id, token, expires_at) VALUES ($1, $2, $3)',
        [user.id, resetToken, new Date(Date.now() + 1 * 60 * 60 * 1000)] // 1 hour
      );

      return true;
    } catch (error) {
      logger.error('Password reset error:', error);
      throw error;
    }
  }

  static async updatePassword(token, newPassword) {
    try {
      const result = await Database.query(
        'SELECT * FROM password_resets WHERE token = $1 AND expires_at > NOW()',
        [token]
      );

      if (result.length === 0) {
        throw new Error('Invalid or expired reset token');
      }

      const reset = result[0];
      const user = await User.findById(reset.user_id);

      if (!user) {
        throw new Error('User not found');
      }

      await Database.transaction(async (client) => {
        await user.update({ password: newPassword });
        await client.query(
          'DELETE FROM password_resets WHERE user_id = $1',
          [user.id]
        );
      });

      return true;
    } catch (error) {
      logger.error('Password update error:', error);
      throw error;
    }
  }
}

export default AuthService;
