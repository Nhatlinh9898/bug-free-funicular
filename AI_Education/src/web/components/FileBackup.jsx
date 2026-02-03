import React, { useState, useEffect } from 'react';
import './FileBackup.css';
import { fileBackupUtility } from '../utils/fileBackupUtility';

const FileBackup = ({ files, onBackup, onRestore }) => {
  const [backups, setBackups] = useState([]);
  const [selectedBackup, setSelectedBackup] = useState(null);
  const [backupType, setBackupType] = useState('full');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [showAdvanced, setShowAdvanced] = useState(false);

  const backupTypes = {
    FULL: 'full',
    INCREMENTAL: 'incremental',
    DIFFERENTIAL: 'differential'
  };

  const backupStatus = {
    PENDING: 'pending',
    IN_PROGRESS: 'in_progress',
    COMPLETED: 'completed',
    FAILED: 'failed'
  };

  useEffect(() => {
    loadBackups();
    return () => {
      // Cleanup any scheduled backups
      if (fileBackupUtility.backupSchedule) {
        clearInterval(fileBackupUtility.backupSchedule);
      }
    };
  }, []);

  const loadBackups = async () => {
    try {
      const history = Array.from(fileBackupUtility.backupHistory.entries());
      setBackups(history.map(([id, backup]) => ({
        ...backup,
        id
      })));
    } catch (error) {
      setError('Error loading backup history');
    }
  };

  const handleBackup = async () => {
    if (loading) return;

    setLoading(true);
    setError(null);

    try {
      const selectedFiles = files.filter(file => file.selected);
      if (selectedFiles.length === 0) {
        throw new Error('No files selected for backup');
      }

      await fileBackupUtility.createBackup(selectedFiles, backupType);
      await loadBackups();
      onBackup(selectedFiles.length);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleRestore = async () => {
    if (!selectedBackup || loading) return;

    setLoading(true);
    setError(null);

    try {
      await fileBackupUtility.restoreBackup(selectedBackup.id);
      await loadBackups();
      onRestore(selectedBackup.files.length);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyBackup = async (backupId) => {
    try {
      const isValid = await fileBackupUtility.verifyBackup(backupId);
      if (isValid) {
        alert('Backup verification successful!');
      } else {
        alert('Backup verification failed. Some files may be corrupted.');
      }
    } catch (error) {
      setError('Error verifying backup: ' + error.message);
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case backupStatus.COMPLETED:
        return 'success';
      case backupStatus.IN_PROGRESS:
        return 'warning';
      case backupStatus.FAILED:
        return 'error';
      default:
        return 'info';
    }
  };

  const getTypeIcon = (type) => {
    switch (type) {
      case backupTypes.FULL:
        return '💾';
      case backupTypes.INCREMENTAL:
        return '🔄';
      case backupTypes.DIFFERENTIAL:
        return '🔄';
      default:
        return '📄';
    }
  };

  return (
    <div className="file-backup">
      <div className="backup-controls">
        <div className="backup-type-selector">
          <label>Backup Type:</label>
          <select
            value={backupType}
            onChange={(e) => setBackupType(e.target.value)}
          >
            <option value={backupTypes.FULL}>Full Backup</option>
            <option value={backupTypes.INCREMENTAL}>Incremental Backup</option>
            <option value={backupTypes.DIFFERENTIAL}>Differential Backup</option>
          </select>
        </div>

        <button
          onClick={handleBackup}
          disabled={loading}
          className={`backup-button ${loading ? 'loading' : ''}`}
        >
          {loading ? (
            <div className="spinner"></div>
          ) : (
            'Create Backup'
          )}
        </button>

        <button
          onClick={() => setShowAdvanced(!showAdvanced)}
          className="advanced-toggle"
        >
          {showAdvanced ? 'Hide Advanced' : 'Show Advanced'}
        </button>
      </div>

      {showAdvanced && (
        <div className="advanced-options">
          <div className="option-group">
            <label>Backup Interval:</label>
            <input
              type="number"
              value={fileBackupUtility.backupInterval / (60 * 60 * 1000)}
              onChange={(e) => {
                fileBackupUtility.backupInterval = parseInt(e.target.value) * 60 * 60 * 1000;
              }}
              suffix="hours"
            />
          </div>

          <div className="option-group">
            <label>Retention Period:</label>
            <input
              type="number"
              value={fileBackupUtility.backupRetention}
              onChange={(e) => {
                fileBackupUtility.backupRetention = parseInt(e.target.value);
              }}
              suffix="days"
            />
          </div>
        </div>
      )}

      {error && (
        <div className="error-message">
          <span className="error-icon">⚠️</span>
          {error}
        </div>
      )}

      <div className="backup-list">
        <div className="backup-header">
          <div className="backup-info">Backup Information</div>
          <div className="backup-stats">Statistics</div>
          <div className="backup-actions">Actions</div>
        </div>

        {backups.map((backup) => (
          <div
            key={backup.id}
            className={`backup-item ${backup.status}`}
            onClick={() => setSelectedBackup(backup)}
          >
            <div className="backup-info">
              <div className="backup-type">
                {getTypeIcon(backup.type)}
                <span>{backup.type.toUpperCase()}</span>
              </div>
              <div className="backup-date">
                {new Date(backup.timestamp).toLocaleString()}
              </div>
            </div>

            <div className="backup-stats">
              <div className="files-count">
                <span className="stat-icon">📄</span>
                {backup.stats.totalFiles} files
              </div>
              <div className="backup-size">
                <span className="stat-icon">📊</span>
                {Math.round(backup.stats.totalSize / (1024 * 1024))} MB
              </div>
              <div className="backup-duration">
                <span className="stat-icon">⏱️</span>
                {Math.round(backup.stats.duration / 1000)}s
              </div>
            </div>

            <div className="backup-actions">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  handleRestore(backup.id);
                }}
                disabled={backup.status !== backupStatus.COMPLETED}
                className={`action-button restore ${backup.status}`}
              >
                Restore
              </button>
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  handleVerifyBackup(backup.id);
                }}
                className={`action-button verify ${backup.status}`}
              >
                Verify
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default FileBackup;
