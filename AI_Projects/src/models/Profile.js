import User from './User';

class Profile {
  constructor(data) {
    this.id = data.id;
    this.userId = data.userId;
    this.fullName = data.fullName;
    this.bio = data.bio || '';
    this.avatar = data.avatar || '/default-avatar.png';
    this.website = data.website || '';
    this.location = data.location || '';
    this.company = data.company || '';
    this.createdAt = data.createdAt;
    this.updatedAt = data.updatedAt;
  }

  static async findByUserId(userId) {
    const result = await Database.query(
      'SELECT * FROM profiles WHERE user_id = $1',
      [userId]
    );
    return result.length > 0 ? new Profile(result[0]) : null;
  }

  static async create(data) {
    const profile = new Profile(data);
    
    await Database.transaction(async (client) => {
      const result = await client.query(
        'INSERT INTO profiles (user_id, full_name, bio, avatar, website, location, company) VALUES ($1, $2, $3, $4, $5, $6, $7) RETURNING *',
        [profile.userId, profile.fullName, profile.bio, profile.avatar, profile.website, profile.location, profile.company]
      );
      profile.id = result.rows[0].id;
    });
    
    return profile;
  }

  async update(data) {
    await Database.transaction(async (client) => {
      await client.query(
        'UPDATE profiles SET full_name = $1, bio = $2, avatar = $3, website = $4, location = $5, company = $6, updated_at = $7 WHERE id = $8',
        [data.fullName, data.bio, data.avatar, data.website, data.location, data.company, new Date(), this.id]
      );
      Object.assign(this, data);
    });
    return this;
  }

  async getUser() {
    return await User.findById(this.userId);
  }

  static async getPublicProfile(userId) {
    const result = await Database.query(
      'SELECT p.*, u.email FROM profiles p JOIN users u ON p.user_id = u.id WHERE p.user_id = $1',
      [userId]
    );
    return result.length > 0 ? new Profile(result[0]) : null;
  }
}

export default Profile;
