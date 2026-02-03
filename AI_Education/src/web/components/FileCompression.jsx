import React, { useState, useEffect } from 'react';
import './FileCompression.css';
import { fileCompressionUtility } from '../utils/fileCompressionUtility';
import { useAPI } from '../hooks/useAPI';

const FileCompression = ({ files, onCompressed, onDecompressed }) => {
  const [selectedFiles, setSelectedFiles] = useState([]);
  const [format, setFormat] = useState('zip');
  const [compressionOptions, setCompressionOptions] = useState({
    compressionLevel: 9,
    password: '',
    includePaths: true
  });
  const [isCompressing, setIsCompressing] = useState(false);
  const [isDecompressing, setIsDecompressing] = useState(false);
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState(null);
  const [compressionId, setCompressionId] = useState(null);
  const [compressionHistory, setCompressionHistory] = useState([]);

  useEffect(() => {
    loadCompressionHistory();
  }, []);

  const loadCompressionHistory = async () => {
    try {
      const history = await fileCompressionUtility.loadCompressionHistory();
      setCompressionHistory(history);
    } catch (error) {
      console.error('Error loading compression history:', error);
      setError('Failed to load compression history');
    }
  };

  const handleFileSelect = (event) => {
    const selected = event.target.files;
    setSelectedFiles(Array.from(selected));
  };

  const handleFormatChange = (event) => {
    setFormat(event.target.value);
  };

  const handleCompressionOptionsChange = (event) => {
    const { name, value } = event.target;
    setCompressionOptions(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleCompress = async () => {
    if (isCompressing || selectedFiles.length === 0) return;

    setIsCompressing(true);
    setError(null);
    setProgress(0);

    try {
      const result = await fileCompressionUtility.compressFiles(selectedFiles, {
        format,
        ...compressionOptions,
        user: currentUser?.id
      });

      setCompressionId(result.metadata.id);
      setProgress(100);
      
      if (onCompressed) {
        onCompressed(result.file);
      }
    } catch (error) {
      console.error('Error compressing files:', error);
      setError(error.message);
    } finally {
      setIsCompressing(false);
    }
  };

  const handleDecompress = async (file) => {
    if (isDecompressing) return;

    setIsDecompressing(true);
    setError(null);

    try {
      const decompressedFiles = await fileCompressionUtility.decompressFile(file);
      
      if (onDecompressed) {
        onDecompressed(decompressedFiles);
      }
    } catch (error) {
      console.error('Error decompressing file:', error);
      setError(error.message);
    } finally {
      setIsDecompressing(false);
    }
  };

  const handleCancel = async () => {
    if (!compressionId) return;

    try {
      await fileCompressionUtility.cancelCompression(compressionId);
      setCompressionId(null);
      setProgress(0);
      setSelectedFiles([]);
    } catch (error) {
      console.error('Error cancelling compression:', error);
      setError('Failed to cancel compression');
    }
  };

  const renderCompressionOptions = () => {
    return (
      <div className="compression-options">
        <div className="option-group">
          <label>Format:</label>
          <select
            value={format}
            onChange={handleFormatChange}
            disabled={isCompressing}
          >
            <option value="zip">ZIP</option>
            <option value="tar">TAR</option>
            <option value="rar">RAR</option>
            <option value="gzip">GZIP</option>
          </select>
        </div>

        <div className="option-group">
          <label>Compression Level:</label>
          <select
            name="compressionLevel"
            value={compressionOptions.compressionLevel}
            onChange={handleCompressionOptionsChange}
            disabled={isCompressing}
          >
            <option value="1">1 (Fastest)</option>
            <option value="5">5 (Balanced)</option>
            <option value="9">9 (Best)</option>
          </select>
        </div>

        <div className="option-group">
          <label>Password:</label>
          <input
            type="password"
            name="password"
            value={compressionOptions.password}
            onChange={handleCompressionOptionsChange}
            disabled={isCompressing}
          />
        </div>

        <div className="option-group">
          <label>
            <input
              type="checkbox"
              name="includePaths"
              checked={compressionOptions.includePaths}
              onChange={handleCompressionOptionsChange}
              disabled={isCompressing}
            />
            Include Paths
          </label>
        </div>
      </div>
    );
  };

  const renderProgress = () => {
    if (progress === 0) return null;

    return (
      <div className="compression-progress">
        <div className="progress-bar">
          <div
            className="progress-fill"
            style={{ width: `${progress}%` }}
          />
        </div>
        <span className="progress-text">{progress}%</span>
      </div>
    );
  };

  const renderError = () => {
    if (!error) return null;

    return (
      <div className="compression-error">
        <span className="error-icon">⚠️</span>
        <span className="error-message">{error}</span>
      </div>
    );
  };

  const renderHistory = () => {
    if (compressionHistory.length === 0) return null;

    return (
      <div className="compression-history">
        <h3>Compression History</h3>
        <div className="history-list">
          {compressionHistory.map(item => (
            <div key={item.id} className="history-item">
              <div className="history-details">
                <span className="format">{item.format}</span>
                <span className="timestamp">{new Date(item.timestamp).toLocaleString()}</span>
                <span className="ratio">{item.compressionRatio}x</span>
              </div>
              <div className="history-actions">
                <button
                  onClick={() => handleDecompress(item.file)}
                  disabled={isDecompressing}
                >
                  Decompress
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  };

  return (
    <div className="file-compression">
      <div className="compression-header">
        <h2>File Compression</h2>
        <div className="compression-controls">
          <div className="file-selector">
            <input
              type="file"
              multiple
              onChange={handleFileSelect}
              disabled={isCompressing}
            />
            <span className="selected-files">
              {selectedFiles.length > 0 && `${selectedFiles.length} file(s) selected`}
            </span>
          </div>
          <button
            onClick={handleCompress}
            disabled={isCompressing || selectedFiles.length === 0}
          >
            {isCompressing ? 'Compressing...' : 'Compress Files'}
          </button>
          {compressionId && (
            <button onClick={handleCancel} disabled={!compressionId}>
              Cancel
            </button>
          )}
        </div>
      </div>

      {renderCompressionOptions()}
      {renderProgress()}
      {renderError()}
      {renderHistory()}
    </div>
  );
};

export default FileCompression;
