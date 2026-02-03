import React from 'react';
import './FileViewer.css';

const FileViewer = ({ file, onClose }) => {
  const isImage = file.type.startsWith('image');
  const isPdf = file.type === 'application/pdf';
  const isText = file.type.startsWith('text');

  const renderContent = () => {
    if (isImage) {
      return (
        <img
          src={URL.createObjectURL(file)}
          alt={file.name}
          className="file-viewer-image"
        />
      );
    }

    if (isPdf) {
      return (
        <embed
          src={URL.createObjectURL(file)}
          type="application/pdf"
          className="file-viewer-pdf"
        />
      );
    }

    if (isText) {
      return (
        <pre className="file-viewer-text">
          {new TextDecoder().decode(new Uint8Array(file))}
        </pre>
      );
    }

    return (
      <div className="file-viewer-fallback">
        <h3>File Preview Not Available</h3>
        <p>File type: {file.type}</p>
        <p>Size: {(file.size / 1024).toFixed(2)} KB</p>
      </div>
    );
  };

  return (
    <div className="file-viewer-overlay">
      <div className="file-viewer-container">
        <div className="file-viewer-header">
          <h2>{file.name}</h2>
          <button className="close-button" onClick={onClose}>
            ×
          </button>
        </div>
        <div className="file-viewer-content">
          {renderContent()}
        </div>
        <div className="file-viewer-footer">
          <button className="download-button" onClick={() => {
            const link = document.createElement('a');
            link.href = URL.createObjectURL(file);
            link.download = file.name;
            link.click();
          }}>
            Download
          </button>
        </div>
      </div>
    </div>
  );
};

export default FileViewer;
