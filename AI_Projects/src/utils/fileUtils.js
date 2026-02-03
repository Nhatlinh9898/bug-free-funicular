import fs from 'fs/promises';
import path from 'path';
import { fileURLToPath } from 'url';
import config from './config';
import logger from './logger';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

export class FileUtils {
  static async uploadFile(file, userId) {
    try {
      const uploadDir = path.join(__dirname, '..', '..', config.files.uploadDir);
      const timestamp = Date.now();
      const fileName = `${userId}_${timestamp}_${file.name}`;
      const filePath = path.join(uploadDir, fileName);

      // Create upload directory if it doesn't exist
      await fs.mkdir(uploadDir, { recursive: true });

      // Save file
      await fs.writeFile(filePath, file.buffer);

      return {
        fileName,
        filePath,
        size: file.size,
        type: file.type
      };
    } catch (error) {
      logger.error('Error uploading file:', error);
      throw new Error('Failed to upload file');
    }
  }

  static async deleteFile(filePath) {
    try {
      await fs.unlink(filePath);
      return true;
    } catch (error) {
      logger.error('Error deleting file:', error);
      throw new Error('Failed to delete file');
    }
  }

  static async getFileStats(filePath) {
    try {
      const stats = await fs.stat(filePath);
      return {
        size: stats.size,
        modified: stats.mtime,
        created: stats.birthtime
      };
    } catch (error) {
      logger.error('Error getting file stats:', error);
      throw new Error('Failed to get file stats');
    }
  }

  static async compressFiles(files, outputName) {
    try {
      const zip = new JSZip();
      
      for (const file of files) {
        zip.file(file.name, file.buffer);
      }

      const content = await zip.generateAsync({ type: 'nodebuffer' });
      const outputDir = path.join(__dirname, '..', '..', config.files.uploadDir);
      const outputPath = path.join(outputDir, `${outputName}.zip`);

      await fs.writeFile(outputPath, content);
      return outputPath;
    } catch (error) {
      logger.error('Error compressing files:', error);
      throw new Error('Failed to compress files');
    }
  }
}

export default FileUtils;
