import { useState, useCallback } from 'react';
import {
  uploadFile,
  validateFile,
  getFileType,
  getFileName,
  getFileExtension,
} from '../utils/fileUploader';

export const useFileUpload = ({
  maxSize = 1024 * 1024 * 5,
  allowedTypes = [],
  multiple = false,
} = {}) => {
  const [files, setFiles] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);

  const handleFileSelect = useCallback((e) => {
    const selectedFiles = Array.from(e.target.files);
    
    if (!selectedFiles.length) return;

    try {
      selectedFiles.forEach((file) => {
        validateFile(file, { maxSize, allowedTypes });
      });

      if (multiple) {
        setFiles(prev => [...prev, ...selectedFiles]);
      } else {
        setFiles([selectedFiles[0]]);
      }
      setError(null);
    } catch (err) {
      setError(err.message);
    }
  }, [maxSize, allowedTypes, multiple]);

  const handleUpload = useCallback(async (endpoint) => {
    if (!files.length) return;

    setUploading(true);
    setError(null);

    try {
      const results = await Promise.all(
        files.map(file => uploadFile(file, endpoint))
      );
      return results;
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setUploading(false);
    }
  }, [files]);

  const removeFile = useCallback((index) => {
    setFiles(prev => prev.filter((_, i) => i !== index));
  }, []);

  const clearFiles = useCallback(() => {
    setFiles([]);
  }, []);

  return {
    files,
    uploading,
    error,
    handleFileSelect,
    handleUpload,
    removeFile,
    clearFiles,
    getFileType: (file) => getFileType(file),
    getFileName: (file) => getFileName(file),
    getFileExtension: (file) => getFileExtension(file),
  };
};
