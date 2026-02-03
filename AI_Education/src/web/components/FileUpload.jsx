import React, { useState } from 'react';
import {
  uploadFile,
  validateFile,
  getFileType,
  getFileName,
  getFileExtension,
} from '../../utils/fileUploader';
import './FileUpload.css';

const FileUpload = ({
  onUpload,
  maxSize = 1024 * 1024 * 5,
  allowedTypes = [],
  multiple = false,
  accept = '',
  children,
}) => {
  const [files, setFiles] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);

  const handleFileSelect = (e) => {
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
  };

  const handleUpload = async () => {
    if (!files.length) return;

    setUploading(true);
    setError(null);

    try {
      const results = await Promise.all(
        files.map(file => uploadFile(file, '/api/upload'))
      );
      onUpload(results);
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  const removeFile = (index) => {
    setFiles(prev => prev.filter((_, i) => i !== index));
  };

  return (
    <div className="file-upload-container">
      <div className="file-upload-button">
        <input
          type="file"
          multiple={multiple}
          accept={accept}
          onChange={handleFileSelect}
          disabled={uploading}
          className="file-input"
        />
        {children || 'Upload Files'}
      </div>

      {files.length > 0 && (
        <div className="uploaded-files">
          {files.map((file, index) => (
            <div key={index} className="uploaded-file">
              <span className="file-info">
                <span className="file-name">{getFileName(file)}</span>
                <span className="file-extension">.{getFileExtension(file)}</span>
                <span className="file-type">({getFileType(file)})</span>
              </span>
              <button
                className="remove-button"
                onClick={() => removeFile(index)}
                disabled={uploading}
              >
                ×
              </button>
            </div>
          ))}
        </div>
      )}

      {error && <div className="error-message">{error}</div>}

      <button
        className="upload-button"
        onClick={handleUpload}
        disabled={!files.length || uploading}
      >
        {uploading ? 'Uploading...' : 'Upload Files'}
      </button>
    </div>
  );
};

export default FileUpload;
