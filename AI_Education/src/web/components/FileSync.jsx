import React, { useState, useEffect } from 'react';
import './FileSync.css';

const FileSync = ({
  files,
  onSync,
  onResolveConflict,
  onShare,
  onUnshare,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [syncStatus, setSyncStatus] = useState(new Map());
  const [conflicts, setConflicts] = useState([]);
  const [isSyncing, setIsSyncing] = useState(false);
  const [isResolving, setIsResolving] = useState(false);

  useEffect(() => {
    // Initialize sync status
    const initialStatus = new Map();
    files.forEach(file => {
      initialStatus.set(file.name, {
        status: 'pending',
        lastSync: null,
        conflicts: [],
      });
    });
    setSyncStatus(initialStatus);
  }, [files]);

  useEffect(() => {
    // Check for conflicts periodically
    const interval = setInterval(() => {
      checkForConflicts();
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  const handleFileSelect = (file) => {
    setSelectedFiles(prev => {
      const newSet = new Set(prev);
      if (newSet.has(file.name)) {
        newSet.delete(file.name);
      } else {
        newSet.add(file.name);
      }
      return newSet;
    });
  };

  const handleSync = async () => {
    if (!selectedFiles.size) return;

    setIsSyncing(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onSync(selected);
      
      // Update sync status
      selected.forEach(file => {
        setSyncStatus(prev => {
          const newMap = new Map(prev);
          newMap.set(file.name, {
            status: 'synced',
            lastSync: Date.now(),
            conflicts: [],
          });
          return newMap;
        });
      });
    } catch (error) {
      console.error('Error syncing files:', error);
    } finally {
      setIsSyncing(false);
    }
  };

  const handleResolveConflict = async (file, action) => {
    setIsResolving(true);
    try {
      await onResolveConflict(file, action);
      setConflicts(prev => prev.filter(c => c.file.name !== file.name));
      
      // Update sync status
      setSyncStatus(prev => {
        const newMap = new Map(prev);
        newMap.set(file.name, {
          status: 'synced',
          lastSync: Date.now(),
          conflicts: [],
        });
        return newMap;
      });
    } catch (error) {
      console.error('Error resolving conflict:', error);
    } finally {
      setIsResolving(false);
    }
  };

  const checkForConflicts = async () => {
    try {
      const newConflicts = await fetch('/api/files/conflicts')
        .then(res => res.json());
      
      if (newConflicts.length > 0) {
        setConflicts(prev => [...prev, ...newConflicts]);
      }
    } catch (error) {
      console.error('Error checking conflicts:', error);
    }
  };

  const renderFileList = () => {
    return files.map((file) => {
      const status = syncStatus.get(file.name);
      
      return (
        <div
          key={file.name}
          className={`file-item ${selectedFiles.has(file.name) ? 'selected' : ''}`}
          onClick={() => handleFileSelect(file)}
        >
          <div className="file-icon">{file.type.startsWith('image') ? '🖼️' : '📄'}</div>
          <div className="file-info">
            <div className="file-name">{file.name}</div>
            <div className="file-status">
              <span className={`status-dot ${status.status}`}>
                {status.status}
              </span>
              {status.lastSync && (
                <span className="last-sync">
                  Last sync: {new Date(status.lastSync).toLocaleString()}
                </span>
              )}
            </div>
          </div>
          {status.conflicts.length > 0 && (
            <div className="conflict-badge">
              {status.conflicts.length}
            </div>
          )}
        </div>
      );
    });
  };

  const renderConflicts = () => {
    return conflicts.map((conflict) => (
      <div key={conflict.file.name} className="conflict-item">
        <div className="conflict-header">
          <div className="conflict-file">{conflict.file.name}</div>
          <div className="conflict-type">{conflict.type}</div>
        </div>
        <div className="conflict-details">
          <div className="conflict-description">{conflict.description}</div>
          <div className="conflict-actions">
            <button
              onClick={() => handleResolveConflict(conflict.file, 'keepLocal')}
              disabled={isResolving}
            >
              Keep Local
            </button>
            <button
              onClick={() => handleResolveConflict(conflict.file, 'keepRemote')}
              disabled={isResolving}
            >
              Keep Remote
            </button>
            <button
              onClick={() => handleResolveConflict(conflict.file, 'merge')}
              disabled={isResolving}
            >
              Merge
            </button>
          </div>
        </div>
      </div>
    ));
  };

  return (
    <div className="file-sync">
      <div className="sync-header">
        <h2>File Synchronization</h2>
        <div className="sync-controls">
          <button
            onClick={handleSync}
            disabled={isSyncing || !selectedFiles.size}
          >
            {isSyncing ? 'Syncing...' : 'Sync Selected'}
          </button>
        </div>
      </div>

      <div className="sync-content">
        <div className="file-list">
          {renderFileList()}
        </div>

        <div className="conflict-list">
          <h3>Conflicts</h3>
          {renderConflicts()}
        </div>
      </div>
    </div>
  );
};

export default FileSync;
