import Project from '../models/Project';
import FileUtils from '../utils/fileUtils';
import logger from '../utils/logger';

class ProjectService {
  static async createProject(data, userId) {
    try {
      const project = await Project.create({
        ...data,
        ownerId: userId
      });
      return project;
    } catch (error) {
      logger.error('Error creating project:', error);
      throw new Error('Failed to create project');
    }
  }

  static async getProject(id) {
    try {
      const project = await Project.findById(id);
      if (!project) {
        throw new Error('Project not found');
      }
      return project;
    } catch (error) {
      logger.error('Error getting project:', error);
      throw new Error('Failed to get project');
    }
  }

  static async getUserProjects(userId) {
    try {
      return await Project.findByOwner(userId);
    } catch (error) {
      logger.error('Error getting user projects:', error);
      throw new Error('Failed to get user projects');
    }
  }

  static async updateProject(id, data) {
    try {
      const project = await Project.findById(id);
      if (!project) {
        throw new Error('Project not found');
      }
      return await project.update(data);
    } catch (error) {
      logger.error('Error updating project:', error);
      throw new Error('Failed to update project');
    }
  }

  static async deleteProject(id) {
    try {
      const project = await Project.findById(id);
      if (!project) {
        throw new Error('Project not found');
      }
      
      // Delete associated files
      for (const file of project.files) {
        await FileUtils.deleteFile(file.path);
      }
      
      await project.delete();
      return true;
    } catch (error) {
      logger.error('Error deleting project:', error);
      throw new Error('Failed to delete project');
    }
  }

  static async addProjectFile(projectId, file) {
    try {
      const project = await Project.findById(projectId);
      if (!project) {
        throw new Error('Project not found');
      }

      // Upload file
      const uploadedFile = await FileUtils.uploadFile(file, project.ownerId);
      
      // Add file to project
      await project.addFile(uploadedFile);
      return uploadedFile;
    } catch (error) {
      logger.error('Error adding file to project:', error);
      throw new Error('Failed to add file to project');
    }
  }
}

export default ProjectService;
