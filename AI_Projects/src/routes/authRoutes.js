import express from 'express';
import { validate } from '../utils/validator';
import { handleErrors } from '../utils/errorHandler';
import AuthService from '../services/authService';

const router = express.Router();

// Registration
router.post('/register', async (req, res) => {
  try {
    const data = validate('user', {
      email: req.body.email,
      password: req.body.password,
      name: req.body.name
    });

    const user = await AuthService.register(data);
    res.status(201).json({ message: 'Registration successful. Please verify your email.' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Login
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    const { user, token } = await AuthService.login(email, password);
    res.json({ user, token });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Email verification
router.get('/verify/:code', async (req, res) => {
  try {
    const user = await AuthService.verifyEmail(req.params.code);
    res.json({ message: 'Email verified successfully' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Password reset request
router.post('/reset-password', async (req, res) => {
  try {
    const { email } = req.body;
    await AuthService.resetPassword(email);
    res.json({ message: 'Password reset instructions sent to your email' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Update password
router.post('/update-password', async (req, res) => {
  try {
    const { token, password } = req.body;
    await AuthService.updatePassword(token, password);
    res.json({ message: 'Password updated successfully' });
  } catch (error) {
    handleErrors(error, req, res);
  }
});

export default router;
