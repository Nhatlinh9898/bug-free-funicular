import express from 'express';
import { validateToken } from '../utils/jwt';
import { handleErrors } from '../utils/errorHandler';
import { ProfileService } from '../services/profileService';

const router = express.Router();

// Middleware to validate JWT
router.use(validateToken);

// Get user profile
router.get('/:userId', async (req, res) => {
  try {
    const userId = req.params.userId;
    const profile = await ProfileService.getProfile(userId);
    res.json(profile);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Update user profile
router.put('/:userId', async (req, res) => {
  try {
    const userId = req.params.userId;
    const updatedProfile = await ProfileService.updateProfile(userId, req.body);
    res.json(updatedProfile);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

// Get public profile
router.get('/public/:userId', async (req, res) => {
  try {
    const userId = req.params.userId;
    const profile = await ProfileService.getPublicProfile(userId);
    res.json(profile);
  } catch (error) {
    handleErrors(error, req, res);
  }
});

export default router;
