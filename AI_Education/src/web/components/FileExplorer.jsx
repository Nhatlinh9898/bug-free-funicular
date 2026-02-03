import React, { useState, useEffect } from 'react';
import {
  fileManager,
  createFileManager,
} from '../../utils/fileManager';
import './FileExplorer.css';

const FileExplorer = ({
  files = [],
  onFileSelect,
  onFileRemove,
  onFileDownload,
  onFileUpload,
  multiple = false,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [showUpload, setShowUpload] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState('name');
  const [sortDirection, setSortDirection] = useState('asc');

  const filteredFiles = files.filter(file => {
    const fileName = file.name.toLowerCase();
    return fileName.includes(searchQuery.toLowerCase());
  });

  const sortedFiles = [...filteredFiles].sort((a, b) => {
    const aValue = a[sortBy];
    const bValue = b[sortBy];
    
    if (aValue < bValue) return sortDirection === 'asc' ? -1 : 1;
    if (aValue > bValue) return sortDirection === 'asc' ? 1 : -1;
    return 0;
  });

  const handleFileClick = (file) => {
    if (multiple) {
      setSelectedFiles(prev => {
        const newSet = new Set(prev);
        if (newSet.has(file.name)) {
          newSet.delete(file.name);
        } else {
          newSet.add(file.name);
        }
        return newSet;
      });
    } else {
      setSelectedFiles(new Set([file.name]));
      if (onFileSelect) onFileSelect(file);
    }
  };

  const handleFileRemove = (file) => {
    if (onFileRemove) onFileRemove(file);
  };

  const handleFileDownload = (file) => {
    if (onFileDownload) onFileDownload(file);
  };

  const handleSort = (field) => {
    if (sortBy === field) {
      setSortDirection(prev => prev === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(field);
      setSortDirection('asc');
    }
  };

  const renderFileIcon = (file) => {
    if (file.isImage) return '🖼️';
    if (file.isPdf) return '📄';
    if (file.isText) return '📝';
    return '📄';
  };

  return (
    <div className="file-explorer">
      <div className="file-explorer-header">
        <div className="search-bar">
          <input
            type="text"
            placeholder="Search files..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>
        <button
          className="upload-button"
          onClick={() => setShowUpload(true)}
        >
          Upload Files
        </button>
      </div>

      <div className="file-explorer-toolbar">
        <div className="sort-controls">
          <button
            onClick={() => handleSort('name')}
            className={sortBy === 'name' ? 'active' : ''}
          >
            Name {sortDirection === 'asc' ? '↑' : '↓'}
          </button>
          <button
            onClick={() => handleSort('size')}
            className={sortBy === 'size' ? 'active' : ''}
          >
            Size {sortDirection === 'asc' ? '↑' : '↓'}
          </button>
          <button
            onClick={() => handleSort('lastModified')}
            className={sortBy === 'lastModified' ? 'active' : ''}
          >
            Date {sortDirection === 'asc' ? '↑' : '↓'}
          </button>
        </div>
        <div className="action-buttons">
          <button
            onClick={() => handleFileRemove([...selectedFiles].map(name => files.find(f => f.name === name)))}
            disabled={selectedFiles.size === 0}
          >
            Delete
          </button>
          <button
            onClick={() => handleFileDownload([...selectedFiles].map(name => files.find(f => f.name === name)))}
            disabled={selectedFiles.size === 0}
          >
            Download
          </button>
        </div>
      </div>

      <div className="file-list">
        {sortedFiles.map((file) => (
          <div
            key={file.name}
            className={`file-item ${selectedFiles.has(file.name) ? 'selected' : ''}`}
            onClick={() => handleFileClick(file)}
          >
            <div className="file-icon">{renderFileIcon(file)}</div>
            <div className="file-details">
              <div className="file-name">{file.name}</div>
              <div className="file-info">
                <span className="file-size">{Math.round(file.size / 1024)} KB</span>
                <span className="file-date">{new Date(file.lastModified).toLocaleDateString()}</span>
              </div>
            </div>
            <div className="file-actions">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  handleFileRemove(file);
                }}
              >
                Delete
              </button>
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  handleFileDownload(file);
                }}
              >
                Download
              </button>
            </div>
          </div>
        ))}
      </div>

      {showUpload && (
        <FileUpload
          onUpload={onFileUpload}
          multiple={multiple}
          onClose={() => setShowUpload(false)}
        />
      )}
    </div>
  );
};

export default FileExplorer;
