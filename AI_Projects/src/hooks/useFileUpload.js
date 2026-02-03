import { useState, useCallback } from 'react';
import { toast } from 'react-toastify';

export const useFileUpload = (options = {}) => {
  const {
    accept = '*/*',
    maxFileSize = 5 * 1024 * 1024, // 5MB
    multiple = false,
    onUpload,
    onError
  } = options;

  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleFileChange = useCallback((event) => {
    const selectedFiles = Array.from(event.target.files);
    
    const validFiles = selectedFiles.filter(file => {
      if (!accept.includes(file.type)) {
        setError(`File type ${file.type} is not supported`);
        return false;
      }
      if (file.size > maxFileSize) {
        setError(`File size exceeds ${maxFileSize / 1024 / 1024}MB limit`);
        return false;
      }
      return true;
    });

    if (validFiles.length > 0) {
      setFiles(prev => multiple ? [...prev, ...validFiles] : [validFiles[0]]);
      setError(null);
    }
  }, [accept, maxFileSize, multiple]);

  const uploadFiles = useCallback(async () => {
    if (files.length === 0) {
      setError('No files selected');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      await Promise.all(files.map(async (file) => {
        try {
          await onUpload(file);
        } catch (error) {
          throw new Error(`Failed to upload ${file.name}: ${error.message}`);
        }
      }));

      toast.success('Files uploaded successfully');
      setFiles([]);
    } catch (error) {
      setError(error.message);
      toast.error(error.message);
      onError?.(error);
    } finally {
      setLoading(false);
    }
  }, [files, onUpload, onError]);

  const removeFile = useCallback((index) => {
    setFiles(prev => prev.filter((_, i) => i !== index));
  }, []);

  const reset = useCallback(() => {
    setFiles([]);
    setError(null);
    setLoading(false);
  }, []);

  return {
    files,
    loading,
    error,
    handleFileChange,
    uploadFiles,
    removeFile,
    reset
  };
};
