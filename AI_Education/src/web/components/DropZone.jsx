import React, { useCallback } from 'react';
import './DropZone.css';

const DropZone = ({
  onDrop,
  maxSize = 1024 * 1024 * 100,
  allowedTypes = ['image/jpeg', 'image/png', 'application/pdf', 'text/plain'],
  children,
  className = '',
}) => {
  const handleDrop = useCallback((e) => {
    e.preventDefault();
    const files = Array.from(e.dataTransfer.files);
    
    const validFiles = files.filter(file => {
      return file.size <= maxSize && allowedTypes.includes(file.type);
    });

    if (validFiles.length > 0) {
      onDrop(validFiles);
    }
  }, [maxSize, allowedTypes, onDrop]);

  const handleDragOver = useCallback((e) => {
    e.preventDefault();
    e.dataTransfer.dropEffect = 'copy';
  }, []);

  return (
    <div
      className={`drop-zone ${className}`}
      onDrop={handleDrop}
      onDragOver={handleDragOver}
    >
      {children}
    </div>
  );
};

export default DropZone;
