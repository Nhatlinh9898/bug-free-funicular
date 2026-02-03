import { useCallback } from 'react';

export const useFileValidator = (options = {}) => {
  const {
    maxSize = 1024 * 1024 * 5, // 5MB
    minSize = 0,
    allowedTypes = ['*/*'],
    maxFiles = 10,
    onValidationError = () => {},
    onValidationSuccess = () => {}
  } = options;

  const validateFile = useCallback((file) => {
    const errors = [];

    // Check file size
    if (file.size > maxSize) {
      errors.push(`File size exceeds maximum allowed size (${(maxSize / 1024 / 1024).toFixed(1)}MB)`);
    }

    if (file.size < minSize) {
      errors.push(`File size is too small (minimum ${minSize} bytes)`);
    }

    // Check file type
    const typeMatches = allowedTypes.some(type => {
      if (type === '*/*') return true;
      if (type.startsWith('.')) {
        return file.name.toLowerCase().endsWith(type.toLowerCase());
      }
      return file.type === type || file.type.startsWith(type);
    });

    if (!typeMatches) {
      errors.push(`File type ${file.type} is not allowed`);
    }

    return errors;
  }, [maxSize, minSize, allowedTypes]);

  const validateFiles = useCallback((files) => {
    const errors = {};

    // Check total number of files
    if (files.length > maxFiles) {
      errors['total'] = `Maximum ${maxFiles} files allowed`;
    }

    // Validate each file
    files.forEach((file, index) => {
      const fileErrors = validateFile(file);
      if (fileErrors.length > 0) {
        errors[index] = fileErrors;
      }
    });

    if (Object.keys(errors).length > 0) {
      onValidationError(errors);
      return false;
    }

    onValidationSuccess();
    return true;
  }, [validateFile, maxFiles, onValidationError, onValidationSuccess]);

  return {
    validateFile,
    validateFiles,
    maxSize,
    minSize,
    allowedTypes,
    maxFiles
  };
};
