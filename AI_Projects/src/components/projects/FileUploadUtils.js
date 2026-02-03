import { useCallback, useState } from 'react';
import { useSnackbar } from 'notistack';
import { useDropzone } from 'react-dropzone';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';

export const useFileUpload = (options = {}) => {
  const {
    accept = '*/*',
    maxSize = 1024 * 1024 * 5, // 5MB
    multiple = false,
    onUpload = () => {},
    onUploadError = () => {},
    onUploadSuccess = () => {},
    onRemove = () => {},
    onRemoveError = () => {},
    onRemoveSuccess = () => {},
    initialFiles = []
  } = options;

  const { enqueueSnackbar } = useSnackbar();
  const [files, setFiles] = useState(initialFiles);
  const [uploading, setUploading] = useState(false);
  const [removing, setRemoving] = useState(false);
  
  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    accept,
    multiple,
    maxSize,
    onDrop: handleDrop
  });

  const { springProps: dropZoneSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleDrop = useCallback((acceptedFiles) => {
    if (acceptedFiles.length === 0) return;

    const newFiles = acceptedFiles.map(file => ({
      file,
      preview: URL.createObjectURL(file),
      uploading: false,
      error: null
    }));

    try {
      setUploading(true);
      onUpload(newFiles);
      setFiles(prev => [...prev, ...newFiles]);
      enqueueSnackbar('Files uploaded successfully', { variant: 'success' });
      onUploadSuccess(newFiles);
    } catch (error) {
      enqueueSnackbar('Failed to upload files', { variant: 'error' });
      onUploadError(error);
    } finally {
      setUploading(false);
    }
  }, [onUpload, onUploadSuccess, onUploadError, enqueueSnackbar]);

  const handleRemove = useCallback((file) => {
    if (!file) return;

    try {
      setRemoving(true);
      onRemove(file);
      URL.revokeObjectURL(file.preview);
      setFiles(prev => prev.filter(f => f !== file));
      enqueueSnackbar('File removed successfully', { variant: 'success' });
      onRemoveSuccess(file);
    } catch (error) {
      enqueueSnackbar('Failed to remove file', { variant: 'error' });
      onRemoveError(error);
    } finally {
      setRemoving(false);
    }
  }, [onRemove, onRemoveSuccess, onRemoveError, enqueueSnackbar]);

  const handleRemoveAll = useCallback(() => {
    try {
      setRemoving(true);
      files.forEach(file => {
        URL.revokeObjectURL(file.preview);
        onRemove(file);
      });
      setFiles([]);
      enqueueSnackbar('All files removed successfully', { variant: 'success' });
      onRemoveSuccess(files);
    } catch (error) {
      enqueueSnackbar('Failed to remove files', { variant: 'error' });
      onRemoveError(error);
    } finally {
      setRemoving(false);
    }
  }, [files, onRemove, onRemoveSuccess, onRemoveError, enqueueSnackbar]);

  return {
    files,
    uploading,
    removing,
    dropZoneSpring,
    getRootProps,
    getInputProps,
    isDragActive,
    handleRemove,
    handleRemoveAll,
    handleDrop
  };
};
