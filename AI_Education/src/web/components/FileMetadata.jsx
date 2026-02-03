import React from 'react';
import './FileMetadata.css';

const FileMetadata = ({
  file,
  metadata,
  onMetadataUpdate,
  onSync,
  syncStatus,
}) => {
  const renderMetadata = () => {
    return (
      <div className="metadata-grid">
        {Object.entries(metadata).map(([key, value]) => (
          <div key={key} className="metadata-item">
            <div className="metadata-label">{key}:</div>
            <div className="metadata-value">{value}</div>
          </div>
        ))}
      </div>
    );
  };

  const renderSyncStatus = () => {
    switch (syncStatus) {
      case 'syncing':
        return (
          <div className="sync-status syncing">
            <span className="sync-icon">🔄</span>
            Syncing...
          </div>
        );
      case 'synced':
        return (
          <div className="sync-status synced">
            <span className="sync-icon">✅</span>
            Synced
          </div>
        );
      case 'error':
        return (
          <div className="sync-status error">
            <span className="sync-icon">❌</span>
            Sync Error
          </div>
        );
      default:
        return (
          <button
            className="sync-button"
            onClick={onSync}
          >
            Sync Now
          </button>
        );
    }
  };

  return (
    <div className="file-metadata">
      <div className="metadata-header">
        <h3>File Metadata</h3>
        {renderSyncStatus()}
      </div>

      <div className="metadata-content">
        <div className="basic-info">
          <div className="info-item">
            <span className="info-label">Name:</span>
            <span className="info-value">{file.name}</span>
          </div>
          <div className="info-item">
            <span className="info-label">Type:</span>
            <span className="info-value">{file.type}</span>
          </div>
          <div className="info-item">
            <span className="info-label">Size:</span>
            <span className="info-value">{Math.round(file.size / 1024)} KB</span>
          </div>
          <div className="info-item">
            <span className="info-label">Last Modified:</span>
            <span className="info-value">{new Date(file.lastModified).toLocaleString()}</span>
          </div>
        </div>

        <div className="custom-metadata">
          <h4>Custom Metadata</h4>
          {renderMetadata()}
        </div>
      </div>

      <div className="metadata-actions">
        <button
          className="update-button"
          onClick={onMetadataUpdate}
        >
          Update Metadata
        </button>
      </div>
    </div>
  );
};

export default FileMetadata;
