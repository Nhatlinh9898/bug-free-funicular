import { useState, useCallback } from 'react';

export const useFileViewer = () => {
  const [visible, setVisible] = useState(false);
  const [file, setFile] = useState(null);

  const openFile = useCallback((file) => {
    setFile(file);
    setVisible(true);
  }, []);

  const closeFile = useCallback(() => {
    setVisible(false);
    setFile(null);
  }, []);

  const downloadFile = useCallback(() => {
    if (!file) return;
    
    const link = document.createElement('a');
    link.href = URL.createObjectURL(file);
    link.download = file.name;
    link.click();
  }, [file]);

  const canPreview = useCallback(() => {
    if (!file) return false;
    
    const type = file.type.toLowerCase();
    return (
      type.startsWith('image/') ||
      type === 'application/pdf' ||
      type.startsWith('text/')
    );
  }, [file]);

  return {
    visible,
    file,
    openFile,
    closeFile,
    downloadFile,
    canPreview,
  };
};
