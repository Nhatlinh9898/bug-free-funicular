import Profile from '../models/Profile';
import { JWTUtils } from '../utils/jwt';
import { validate } from '../utils/validator';

export class ProfileService {
  static async createProfile(userId, data) {
    try {
      const profileData = validate('profile', {
        fullName: data.fullName,
        bio: data.bio,
        avatar: data.avatar,
        website: data.website,
        location: data.location,
        company: data.company
      });

      const profile = await Profile.create({
        userId,
        ...profileData
      });

      return profile;
    } catch (error) {
      throw error;
    }
  }

  static async getProfile(userId) {
    try {
      const profile = await Profile.findByUserId(userId);
      if (!profile) {
        throw new Error('Profile not found');
      }
      return profile;
    } catch (error) {
      throw error;
    }
  }

  static async updateProfile(userId, data) {
    try {
      const profile = await Profile.findByUserId(userId);
      if (!profile) {
        throw new Error('Profile not found');
      }

      const profileData = validate('profile', {
        fullName: data.fullName,
        bio: data.bio,
        avatar: data.avatar,
        website: data.website,
        location: data.location,
        company: data.company
      });

      return await profile.update(profileData);
    } catch (error) {
      throw error;
    }
  }

  static async getPublicProfile(userId) {
    try {
      const profile = await Profile.getPublicProfile(userId);
      if (!profile) {
        throw new Error('Profile not found');
      }
      return profile;
    } catch (error) {
      throw error;
    }
  }
}

export default ProfileService;
