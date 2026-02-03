import { Pool } from 'pg';
import config from './config';
import logger from './logger';

const pool = new Pool({
  user: config.database.user,
  host: config.database.host,
  database: config.database.name,
  password: config.database.password,
  port: config.database.port
});

export class Database {
  static async query(query, params = []) {
    try {
      const client = await pool.connect();
      try {
        const result = await client.query(query, params);
        return result.rows;
      } finally {
        client.release();
      }
    } catch (error) {
      logger.error('Database query error:', error);
      throw new Error('Database error');
    }
  }

  static async transaction(fn) {
    try {
      const client = await pool.connect();
      try {
        await client.query('BEGIN');
        const result = await fn(client);
        await client.query('COMMIT');
        return result;
      } catch (error) {
        await client.query('ROLLBACK');
        logger.error('Transaction error:', error);
        throw new Error('Transaction failed');
      } finally {
        client.release();
      }
    } catch (error) {
      logger.error('Transaction connection error:', error);
      throw new Error('Transaction connection failed');
    }
  }

  static async close() {
    try {
      await pool.end();
    } catch (error) {
      logger.error('Error closing database connection:', error);
      throw new Error('Failed to close database connection');
    }
  }
}

export default Database;
