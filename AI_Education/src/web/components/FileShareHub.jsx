import React, { useState, useEffect } from 'react';
import './FileShareHub.css';

const FileShareHub = ({
  files,
  onShare,
  onCollaborate,
  onDownload,
  onRemove,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [shareLink, setShareLink] = useState('');
  const [collaborators, setCollaborators] = useState([]);
  const [isSharing, setIsSharing] = useState(false);
  const [isCollaborating, setIsCollaborating] = useState(false);

  useEffect(() => {
    // Initialize collaborators
    if (files.length > 0) {
      const initialCollaborators = files[0].metadata?.collaborators || [];
      setCollaborators(initialCollaborators);
    }
  }, [files]);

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

  const handleShare = async () => {
    if (!selectedFiles.size) return;
    
    setIsSharing(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      const link = await onShare(selected);
      setShareLink(link);
    } catch (error) {
      console.error('Error sharing files:', error);
    } finally {
      setIsSharing(false);
    }
  };

  const handleCollaborate = async (username) => {
    setIsCollaborating(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onCollaborate(selected, username);
      setCollaborators(prev => [...prev, username]);
    } catch (error) {
      console.error('Error collaborating:', error);
    } finally {
      setIsCollaborating(false);
    }
  };

  const handleRemoveCollaborator = async (username) => {
    setIsCollaborating(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onRemoveCollaborator(selected, username);
      setCollaborators(prev => prev.filter(u => u !== username));
    } catch (error) {
      console.error('Error removing collaborator:', error);
    } finally {
      setIsCollaborating(false);
    }
  };

  return (
    <div className="file-share-hub">
      <div className="share-hub-header">
        <h2>File Sharing & Collaboration</h2>
      </div>

      <div className="share-hub-content">
        <div className="file-list">
          {files.map((file) => (
            <div
              key={file.name}
              className={`file-item ${selectedFiles.has(file.name) ? 'selected' : ''}`}
              onClick={() => handleFileSelect(file)}
            >
              <div className="file-icon">{file.type.startsWith('image') ? '🖼️' : '📄'}</div>
              <div className="file-info">
                <div className="file-name">{file.name}</div>
                <div className="file-collaborators">
                  {file.metadata?.collaborators?.join(', ') || 'No collaborators'}
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="share-hub-actions">
          <div className="share-group">
            <button
              onClick={handleShare}
              disabled={!selectedFiles.size || isSharing}
            >
              {isSharing ? 'Sharing...' : 'Share Files'}
            </button>
            {shareLink && (
              <div className="share-link">
                <input
                  type="text"
                  value={shareLink}
                  readOnly
                  onClick={(e) => e.target.select()}
                />
                <button onClick={() => navigator.clipboard.writeText(shareLink)}>
                  Copy Link
                </button>
              </div>
            )}
          </div>

          <div className="collaborate-group">
            <div className="collaborators-list">
              <h4>Collaborators:</h4>
              {collaborators.map((user, index) => (
                <div key={index} className="collaborator-item">
                  <span>{user}</span>
                  <button
                    onClick={() => handleRemoveCollaborator(user)}
                    disabled={isCollaborating}
                  >
                    Remove
                  </button>
                </div>
              ))}
            </div>
            <div className="collaborate-input">
              <input
                type="text"
                placeholder="Enter collaborator username"
                disabled={isCollaborating}
              />
              <button
                onClick={() => handleCollaborate('username')}
                disabled={isCollaborating}
              >
                Add Collaborator
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default FileShareHub;
