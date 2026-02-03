import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import config from '../../utils/config';

class User {
  constructor(data) {
    this.id = data.id;
    this.email = data.email;
    this.password = data.password;
    this.name = data.name;
    this.role = data.role || 'user';
    this.status = data.status || 'active';
    this.createdAt = data.createdAt || new Date();
    this.updatedAt = data.updatedAt || new Date();
  }

  static async create(data) {
    const user = new User(data);
    user.password = await bcrypt.hash(user.password, 10);
    
    await Database.transaction(async (client) => {
      const result = await client.query(
        'INSERT INTO users (email, password, name, role, status) VALUES ($1, $2, $3, $4, $5) RETURNING *',
        [user.email, user.password, user.name, user.role, user.status]
      );
      user.id = result.rows[0].id;
    });
    
    return user;
  }

  static async findByEmail(email) {
    const result = await Database.query(
      'SELECT * FROM users WHERE email = $1',
      [email]
    );
    return result.length > 0 ? new User(result[0]) : null;
  }

  async generateToken() {
    const payload = {
      userId: this.id,
      email: this.email,
      role: this.role
    };
    return jwt.sign(payload, config.jwtSecret, { expiresIn: '24h' });
  }

  async comparePassword(password) {
    return bcrypt.compare(password, this.password);
  }

  async update(data) {
    await Database.transaction(async (client) => {
      if (data.password) {
        data.password = await bcrypt.hash(data.password, 10);
      }
      
      await client.query(
        'UPDATE users SET name = $1, password = $2, email = $3, role = $4, status = $5, updated_at = $6 WHERE id = $7',
        [data.name, data.password, data.email, data.role, data.status, new Date(), this.id]
      );
      Object.assign(this, data);
    });
    return this;
  }

  async delete() {
    await Database.transaction(async (client) => {
      await client.query(
        'DELETE FROM users WHERE id = $1',
        [this.id]
      );
    });
  }
}

export default User;
