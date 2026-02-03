import ProjectService from '../services/projectService';
import { validate } from '../utils/validator';
import { handleErrors } from '../utils/errorHandler';

export const createProject = async (req, res) => {
  try {
    const data = validate('project', {
      name: req.body.name,
      description: req.body.description,
      tags: req.body.tags
    });

    const project = await ProjectService.createProject(data, req.user.userId);
    res.status(201).json(project);
  } catch (error) {
    handleErrors(error, req, res);
  }
};

export const getProject = async (req, res) => {
  try {
    const project = await ProjectService.getProject(req.params.id);
    res.json(project);
  } catch (error) {
    handleErrors(error, req, res);
  }
};

export const getUserProjects = async (req, res) => {
  try {
    const projects = await ProjectService.getUserProjects(req.user.userId);
    res.json(projects);
  } catch (error) {
    handleErrors(error, req, res);
  }
};

export const updateProject = async (req, res) => {
  try {
    const data = validate('project', {
      name: req.body.name,
      description: req.body.description,
      tags: req.body.tags
    });

    const project = await ProjectService.updateProject(req.params.id, data);
    res.json(project);
  } catch (error) {
    handleErrors(error, req, res);
  }
};

export const deleteProject = async (req, res) => {
  try {
    await ProjectService.deleteProject(req.params.id);
    res.status(204).send();
  } catch (error) {
    handleErrors(error, req, res);
  }
};

export const uploadProjectFile = async (req, res) => {
  try {
    if (!req.file) {
      throw new Error('No file uploaded');
    }

    const file = await ProjectService.addProjectFile(req.params.id, req.file);
    res.json(file);
  } catch (error) {
    handleErrors(error, req, res);
  }
};
