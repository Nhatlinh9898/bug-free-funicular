import Database from '../utils/db';

class Project {
  constructor(data) {
    this.id = data.id;
    this.name = data.name;
    this.description = data.description;
    this.ownerId = data.ownerId;
    this.status = data.status || 'active';
    this.createdAt = data.createdAt || new Date();
    this.updatedAt = data.updatedAt || new Date();
    this.tags = data.tags || [];
    this.files = data.files || [];
  }

  static async create(data) {
    const project = new Project(data);
    await Database.transaction(async (client) => {
      const result = await client.query(
        'INSERT INTO projects (name, description, owner_id, status, tags) VALUES ($1, $2, $3, $4, $5) RETURNING *',
        [project.name, project.description, project.ownerId, project.status, project.tags]
      );
      project.id = result.rows[0].id;
    });
    return project;
  }

  static async findById(id) {
    const result = await Database.query(
      'SELECT * FROM projects WHERE id = $1',
      [id]
    );
    return result.length > 0 ? new Project(result[0]) : null;
  }

  static async findByOwner(ownerId) {
    const result = await Database.query(
      'SELECT * FROM projects WHERE owner_id = $1',
      [ownerId]
    );
    return result.map(row => new Project(row));
  }

  async update(data) {
    await Database.transaction(async (client) => {
      await client.query(
        'UPDATE projects SET name = $1, description = $2, status = $3, tags = $4, updated_at = $5 WHERE id = $6',
        [data.name, data.description, data.status, data.tags, new Date(), this.id]
      );
      Object.assign(this, data);
    });
    return this;
  }

  async delete() {
    await Database.transaction(async (client) => {
      await client.query(
        'DELETE FROM projects WHERE id = $1',
        [this.id]
      );
    });
  }

  async addFile(file) {
    await Database.transaction(async (client) => {
      await client.query(
        'INSERT INTO project_files (project_id, file_path, file_name, file_type) VALUES ($1, $2, $3, $4)',
        [this.id, file.path, file.name, file.type]
      );
      this.files.push(file);
    });
    return this;
  }
}

export default Project;
