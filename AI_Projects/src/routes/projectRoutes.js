import express from 'express';
import multer from 'multer';
import { validateFile } from '../utils/validator';
import { JWTUtils } from '../utils/jwt';
import {
  createProject,
  getProject,
  getUserProjects,
  updateProject,
  deleteProject,
  uploadProjectFile
} from '../controllers/projectController';

const router = express.Router();

// Configure multer for file uploads
const upload = multer({
  limits: {
    fileSize: 10485760 // 10MB
  },
  fileFilter: (req, file, cb) => {
    try {
      validateFile(file);
      cb(null, true);
    } catch (error) {
      cb(new Error(error.message));
    }
  }
});

// Middleware to validate JWT
router.use(JWTUtils.validateToken);

// Project routes
router.post('/', createProject);
router.get('/:id', getProject);
router.get('/', getUserProjects);
router.put('/:id', updateProject);
router.delete('/:id', deleteProject);

// File upload route
router.post('/:id/files', upload.single('file'), uploadProjectFile);

export default router;
