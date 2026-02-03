import React, { useState, useEffect } from 'react';
import './FileVersion.css';
import { fileVersionUtility } from '../utils/fileVersionUtility';
import { useAPI } from '../hooks/useAPI';
import { formatBytes, formatTimestamp } from '../utils/helpers';

const FileVersion = ({
  version,
  isCurrent,
  onRestore,
  onCompare,
  onDelete,
  file,
}) => {
  const [showDiff, setShowDiff] = useState(false);
  const [diff, setDiff] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [isRestoring, setIsRestoring] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);
  const [isComparing, setIsComparing] = useState(false);
  const [compareVersion, setCompareVersion] = useState(null);
  const [versions, setVersions] = useState([]);

  useEffect(() => {
    // Load available versions for comparison
    loadVersions();
  }, [file]);

  useEffect(() => {
    if (showDiff && compareVersion) {
      loadDiff();
    }
  }, [showDiff, compareVersion]);

  const loadVersions = async () => {
    try {
      const fileVersions = await fileVersionUtility.getVersionHistory(file.name);
      setVersions(fileVersions);
    } catch (error) {
      console.error('Error loading versions:', error);
      setError('Failed to load version history');
    }
  };

  const loadDiff = async () => {
    setLoading(true);
    setError(null);
    
    try {
      const diff = await fileVersionUtility.compareVersions(
        file.name,
        version.version,
        compareVersion?.version
      );
      setDiff(diff);
    } catch (error) {
      console.error('Error loading diff:', error);
      setError('Failed to load version comparison');
    } finally {
      setLoading(false);
    }
  };

  const renderVersionInfo = () => {
    const { timestamp, size, user, changes, metadata } = version;
    return (
      <div className="version-info">
        <div className="version-details">
          <div className="version-timestamp">{new Date(timestamp).toLocaleString()}</div>
          <div className="version-size">{Math.round(size / 1024)} KB</div>
          <div className="version-user">{user}</div>
          <div className="version-checksum">Checksum: {metadata?.checksum?.slice(0, 8)}...</div>
        </div>
        <div className="version-changes">
          <h4>Changes:</h4>
          <ul>
            {changes.map((change, index) => (
              <li key={index}>{change}</li>
            ))}
          </ul>
        </div>
      </div>
    );
  };

  const renderDiff = () => {
    if (!diff || loading) return null;

    return (
      <div className="version-diff">
        <h4>Version Changes</h4>
        <div className="diff-lines">
          {diff.diff.map((line, index) => (
            <div
              key={index}
              className={`diff-line ${line.type}`}
            >
              {line.type === 'removed' && <span className="diff-removed">-</span>}
              {line.type === 'added' && <span className="diff-added">+</span>}
              {line.content}
            </div>
          ))}
        </div>
      </div>
    );
  };

  return (
    <div className={`file-version ${isCurrent ? 'current' : ''}`}>
      <div className="version-header">
        <div className="version-number">Version {version.versionNumber}</div>
        <div className="version-actions">
          <button
            onClick={onCompare}
            disabled={isCurrent}
          >
            Compare
          </button>
          <button
            onClick={onRestore}
            disabled={isCurrent}
          >
            Restore
          </button>
          <button
            onClick={onDelete}
            disabled={isCurrent}
          >
            Delete
          </button>
          <button
            onClick={() => setShowDiff(!showDiff)}
            disabled={isCurrent || !version.previousVersionId}
          >
            {showDiff ? 'Hide Diff' : 'Show Diff'}
          </button>
        </div>
      </div>
      {renderVersionInfo()}
      {showDiff && renderDiff()}
    </div>
  );
};

export default FileVersion;
