import React, { useState, useEffect } from 'react';
import './FileVersionManager.css';

const FileVersionManager = ({
  file,
  versions,
  onRestore,
  onCompare,
  onDelete,
  onSearch,
}) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [filteredVersions, setFilteredVersions] = useState(versions);
  const [selectedVersions, setSelectedVersions] = useState(new Set());

  useEffect(() => {
    const filtered = versions.filter(version => {
      const matchesQuery = version.versionNumber.toString().includes(searchQuery) ||
        version.metadata?.description?.toLowerCase().includes(searchQuery.toLowerCase()) ||
        version.metadata?.author?.toLowerCase().includes(searchQuery.toLowerCase());
      return matchesQuery;
    });
    setFilteredVersions(filtered);
  }, [searchQuery, versions]);

  const handleVersionSelect = (version) => {
    setSelectedVersions(prev => {
      const newSet = new Set(prev);
      if (newSet.has(version.versionNumber)) {
        newSet.delete(version.versionNumber);
      } else {
        newSet.add(version.versionNumber);
      }
      return newSet;
    });
  };

  const handleCompare = () => {
    if (selectedVersions.size !== 2) return;
    const versionsToCompare = versions.filter(v => 
      selectedVersions.has(v.versionNumber)
    );
    onCompare(versionsToCompare);
  };

  const renderVersionList = () => {
    return filteredVersions.map((version) => (
      <div
        key={version.versionNumber}
        className={`version-item ${selectedVersions.has(version.versionNumber) ? 'selected' : ''}`}
        onClick={() => handleVersionSelect(version)}
      >
        <div className="version-header">
          <div className="version-number">v{version.versionNumber}</div>
          <div className="version-date">{new Date(version.timestamp).toLocaleString()}</div>
        </div>
        <div className="version-metadata">
          <div className="metadata-item">
            <span className="label">Author:</span>
            <span className="value">{version.metadata?.author || 'N/A'}</span>
          </div>
          <div className="metadata-item">
            <span className="label">Description:</span>
            <span className="value">{version.metadata?.description || 'N/A'}</span>
          </div>
          <div className="metadata-item">
            <span className="label">Size:</span>
            <span className="value">{Math.round(version.size / 1024)} KB</span>
          </div>
        </div>
        <div className="version-actions">
          <button
            onClick={(e) => {
              e.stopPropagation();
              onRestore(version);
            }}
          >
            Restore
          </button>
          <button
            onClick={(e) => {
              e.stopPropagation();
              onDelete(version);
            }}
          >
            Delete
          </button>
        </div>
      </div>
    ));
  };

  return (
    <div className="file-version-manager">
      <div className="version-manager-header">
        <h2>Version History</h2>
        <div className="search-bar">
          <input
            type="text"
            placeholder="Search versions..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>
      </div>

      <div className="version-manager-content">
        <div className="version-list">
          {renderVersionList()}
        </div>

        <div className="version-actions">
          <button
            onClick={handleCompare}
            disabled={selectedVersions.size !== 2}
          >
            Compare Selected
          </button>
        </div>
      </div>
    </div>
  );
};

export default FileVersionManager;
