import nodemailer from 'nodemailer';
import config from './config';
import logger from './logger';

class EmailService {
  constructor() {
    this.transporter = nodemailer.createTransport({
      service: 'gmail',
      auth: {
        user: config.email.user,
        pass: config.email.password
      }
    });
  }

  async sendEmail(to, subject, html) {
    try {
      const mailOptions = {
        from: config.email.user,
        to,
        subject,
        html
      };

      await this.transporter.sendMail(mailOptions);
      return true;
    } catch (error) {
      logger.error('Error sending email:', error);
      throw new Error('Failed to send email');
    }
  }

  async sendVerificationEmail(email, verificationCode) {
    const subject = 'Verify Your Email Address';
    const html = `
      <h2>Email Verification</h2>
      <p>Thank you for signing up! Please verify your email address by clicking the link below:</p>
      <p><a href="${config.apiUrl}/verify/${verificationCode}">Verify Email</a></p>
      <p>Alternatively, you can copy and paste this code: ${verificationCode}</p>
    `;

    return this.sendEmail(email, subject, html);
  }

  async sendResetPasswordEmail(email, resetToken) {
    const subject = 'Password Reset Request';
    const html = `
      <h2>Password Reset</h2>
      <p>Someone has requested a password reset for your account.</p>
      <p>If you did not make this request, please ignore this email.</p>
      <p>Otherwise, click the link below to reset your password:</p>
      <p><a href="${config.apiUrl}/reset-password/${resetToken}">Reset Password</a></p>
    `;

    return this.sendEmail(email, subject, html);
  }
}

export default new EmailService();
