import React, { useState, useEffect } from 'react';
import './FileShare.css';
import { fileShareUtility } from '../utils/fileShareUtility';

const FileShare = ({
  files,
  onShare,
  onCompress,
  onConvert,
  onDownload,
  onCollaborate,
  onRemoveCollaborator,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [shareLink, setShareLink] = useState('');
  const [shareOptions, setShareOptions] = useState({
    type: 'private',
    duration: 7,
    password: '',
    download: true,
    preview: true,
    edit: false,
    share: false,
    maxDownloads: null
  });
  const [isCompressing, setIsCompressing] = useState(false);
  const [isConverting, setIsConverting] = useState(false);
  const [isCollaborating, setIsCollaborating] = useState(false);
  const [collaborators, setCollaborators] = useState([]);
  const [selectedCollaborator, setSelectedCollaborator] = useState('');
  const [isEditing, setIsEditing] = useState(false);
  const [shareTypes, setShareTypes] = useState({
    PRIVATE: 'private',
    PUBLIC: 'public',
    EXTERNAL: 'external'
  });
  const [shareStatus, setShareStatus] = useState({
    ACTIVE: 'active',
    EXPIRED: 'expired',
    REVOKED: 'revoked'
  });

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

  const handleCollaborate = async () => {
    if (!selectedFiles.size || !selectedCollaborator) return;

    setIsCollaborating(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onCollaborate(selected, selectedCollaborator);
      setCollaborators(prev => [...prev, selectedCollaborator]);
      setSelectedCollaborator('');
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

  const handleShare = async () => {
    if (!selectedFiles.size) return;
    
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      
      // Create share with options
      const share = await fileShareUtility.createShare(selected[0], {
        type: shareOptions.type,
        duration: shareOptions.duration * 24 * 60 * 60 * 1000,
        password: shareOptions.password || null,
        download: shareOptions.download,
        preview: shareOptions.preview,
        edit: shareOptions.edit,
        share: shareOptions.share,
        maxDownloads: shareOptions.maxDownloads || null
      });

      setShareLink(share.shareUrl);
      
      // Save share history
      fileShareUtility.saveShareHistory();
    } catch (error) {
      console.error('Error sharing files:', error);
    }
  };

  const handleCompress = async () => {
    if (!selectedFiles.size) return;
    
    setIsCompressing(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      const compressedFile = await onCompress(selected);
      onDownload(compressedFile);
    } catch (error) {
      console.error('Error compressing files:', error);
    } finally {
      setIsCompressing(false);
    }
  };

  const handleConvert = async (targetFormat) => {
    if (!selectedFiles.size) return;
    
    setIsConverting(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      const convertedFiles = await onConvert(selected, targetFormat);
      convertedFiles.forEach(file => onDownload(file));
    } catch (error) {
      console.error('Error converting files:', error);
    } finally {
      setIsConverting(false);
    }
  };

  return (
    <div className="file-share">
      <div className="file-share-header">
        <h2>File Sharing & Operations</h2>
        <div className="share-history">
          <button onClick={() => setIsEditing(!isEditing)}>
            {isEditing ? 'Hide History' : 'Show History'}
          </button>
          {isEditing && (
            <div className="history-list">
              {fileShareManager.getRecentShares(5).map((share, index) => (
                <div key={index} className="history-item">
                  <span>{share.files.join(', ')}</span>
                  <span>{new Date(share.timestamp).toLocaleString()}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <div className="file-share-content">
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
                <div className="file-size">{Math.round(file.size / 1024)} KB</div>
              </div>
              <div className="file-collaborators">
                {file.metadata?.collaborators?.join(', ') || 'No collaborators'}
              </div>
            </div>
          ))}
        </div>

        <div className="file-share-actions">
          <div className="share-group">
            <div className="share-options">
              <div className="option-group">
                <label>Share Type:</label>
                <select
                  value={shareOptions.type}
                  onChange={(e) => setShareOptions({ ...shareOptions, type: e.target.value })}
                >
                  <option value="private">Private</option>
                  <option value="public">Public</option>
                  <option value="external">External</option>
                </select>
              </div>

              <div className="option-group">
                <label>Duration (days):</label>
                <input
                  type="number"
                  value={shareOptions.duration}
                  onChange={(e) => setShareOptions({ ...shareOptions, duration: parseInt(e.target.value) })}
                  min="1"
                  max="365"
                />
              </div>

              <div className="option-group">
                <label>Password:</label>
                <input
                  type="password"
                  value={shareOptions.password}
                  onChange={(e) => setShareOptions({ ...shareOptions, password: e.target.value })}
                  placeholder="Optional password"
                />
              </div>

              <div className="option-group">
                <label>Download Limit:</label>
                <input
                  type="number"
                  value={shareOptions.maxDownloads || ''}
                  onChange={(e) => setShareOptions({ ...shareOptions, maxDownloads: e.target.value ? parseInt(e.target.value) : null })}
                  placeholder="No limit"
                />
              </div>

              <div className="option-group">
                <label>Permissions:</label>
                <div className="permissions">
                  <label>
                    <input
                      type="checkbox"
                      checked={shareOptions.download}
                      onChange={(e) => setShareOptions({ ...shareOptions, download: e.target.checked })}
                    />
                    Download
                  </label>
                  <label>
                    <input
                      type="checkbox"
                      checked={shareOptions.preview}
                      onChange={(e) => setShareOptions({ ...shareOptions, preview: e.target.checked })}
                    />
                    Preview
                  </label>
                  <label>
                    <input
                      type="checkbox"
                      checked={shareOptions.edit}
                      onChange={(e) => setShareOptions({ ...shareOptions, edit: e.target.checked })}
                    />
                    Edit
                  </label>
                  <label>
                    <input
                      type="checkbox"
                      checked={shareOptions.share}
                      onChange={(e) => setShareOptions({ ...shareOptions, share: e.target.checked })}
                    />
                    Share
                  </label>
                </div>
              </div>
            </div>

            <button
              onClick={handleShare}
              disabled={!selectedFiles.size || isCompressing || isConverting}
              className="share-button"
            >
              {isCompressing || isConverting ? (
                <div className="spinner"></div>
              ) : (
                'Share Files'
              )}
            </button>

            {shareLink && (
              <div className="share-link">
                <div className="link-info">
                  <span className="link-label">Share Link:</span>
                  <input
                    type="text"
                    value={shareLink}
                    readOnly
                    onClick={(e) => e.target.select()}
                  />
                  <button
                    onClick={() => navigator.clipboard.writeText(shareLink)}
                    className="copy-button"
                  >
                    Copy Link
                  </button>
                </div>

                <div className="share-actions">
                  <button
                    onClick={() => {
                      fileShareUtility.revokeShare(shareLink.split('/').pop());
                      setShareLink('');
                    }}
                    className="revoke-button"
                  >
                    Revoke Share
                  </button>
                  <button
                    onClick={() => {
                      // Generate new share with same options
                      handleShare();
                    }}
                    className="regenerate-button"
                  >
                    Generate New Link
                  </button>
                </div>
              </div>
            )}
          </div>

          <div className="collaboration-group">
            <div className="collaborator-input">
              <select
                value={selectedCollaborator}
                onChange={(e) => setSelectedCollaborator(e.target.value)}
                disabled={isCollaborating}
              >
                <option value="">Select collaborator</option>
                <option value="user1">User 1</option>
                <option value="user2">User 2</option>
                <option value="user3">User 3</option>
              </select>
              <button
                onClick={handleCollaborate}
                disabled={!selectedCollaborator || isCollaborating}
              >
                Add Collaborator
              </button>
            </div>
            <div className="current-collaborators">
              <h4>Current Collaborators:</h4>
              {collaborators.map((collaborator, index) => (
                <div key={index} className="collaborator-item">
                  <span>{collaborator}</span>
                  <button
                    onClick={() => handleRemoveCollaborator(collaborator)}
                    disabled={isCollaborating}
                  >
                    Remove
                  </button>
                </div>
              ))}
            </div>
          </div>

          <div className="conversion-group">
            <button
              onClick={handleCompress}
              disabled={isCompressing || !selectedFiles.size}
            >
              {isCompressing ? 'Compressing...' : 'Compress Files'}
            </button>
            <select
              value=""
              onChange={(e) => handleConvert(e.target.value)}
              disabled={isConverting || !selectedFiles.size}
            >
              <option value="">Select format</option>
              <option value="pdf">PDF</option>
              <option value="jpg">JPG</option>
              <option value="png">PNG</option>
              <option value="docx">DOCX</option>
              <option value="xlsx">XLSX</option>
            </select>
            <button
              onClick={() => handleConvert('pdf')}
              disabled={isConverting || !selectedFiles.size}
            >
              Convert
            </button>
          </div>

          <div className="compression-group">
            <button
              onClick={handleCompress}
              disabled={isCompressing || !selectedFiles.size}
            >
              {isCompressing ? 'Compressing...' : 'Compress Files'}
            </button>
            <select
              disabled={isCompressing || !selectedFiles.size}
            >
              <option value="low">Low Quality</option>
              <option value="medium">Medium Quality</option>
              <option value="high">High Quality</option>
            </select>
          </div>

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
      </div>
    </div>
  );
};

export default FileShare;
