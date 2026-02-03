import React, { useState, useEffect } from 'react';
import FileCompressionUtility from '../../utils/fileCompressionUtility';
import './index.css';

const FileCompression = () => {
  const [files, setFiles] = useState([]);
  const [format, setFormat] = useState('zip');
  const [options, setOptions] = useState({
    compressionLevel: 5,
    password: '',
    split: false,
    splitSize: '100MB',
    selfExtracting: false
  });
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [stats, setStats] = useState(null);

  const utility = new FileCompressionUtility();

  useEffect(() => {
    initialize();
  }, []);

  const initialize = async () => {
    try {
      await utility.initialize();
      const history = await utility.getCompressionHistory();
      const stats = await utility.getCompressionStats();
      setHistory(history);
      setStats(stats);
    } catch (error) {
      setError(error.message);
    }
  };

  const handleFileSelect = (event) => {
    const selectedFiles = Array.from(event.target.files);
    setFiles(selectedFiles);
  };

  const handleFormatChange = (event) => {
    const newFormat = event.target.value;
    setFormat(newFormat);
    const formatInfo = FileCompressionUtility.getFormatInfo(newFormat);
    setOptions(prev => ({
      ...prev,
      compressionLevel: formatInfo.compressionLevel,
      password: '',
      split: formatInfo.features.split,
      splitSize: '100MB',
      selfExtracting: formatInfo.features.selfExtracting
    }));
  };

  const handleOptionsChange = (event) => {
    const { name, value } = event.target;
    setOptions(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handlePasswordChange = (event) => {
    const password = event.target.value;
    setOptions(prev => ({
      ...prev,
      password
    }));
  };

  const handleCompress = async () => {
    try {
      setError('');
      setProgress(0);
      
      // Validate options
      const validatedOptions = FileCompressionUtility.validateOptions(format, options);
      
      // Compress files
      const result = await utility.compressFiles(files, {
        format,
        ...validatedOptions
      });

      setProgress(100);
      setResult(result);
      
      // Update history and stats
      const newHistory = await utility.getCompressionHistory();
      const newStats = await utility.getCompressionStats();
      setHistory(newHistory);
      setStats(newStats);
    } catch (error) {
      setError(error.message);
      setProgress(0);
    }
  };

  const handleDecompress = async () => {
    try {
      if (!result) return;
      
      const decompressed = await utility.decompressFile(result.file, format);
      setResult({
        ...result,
        decompressed
      });
    } catch (error) {
      setError(error.message);
    }
  };

  const handleDownload = () => {
    if (!result) return;
    
    const url = URL.createObjectURL(result.file);
    const a = document.createElement('a');
    a.href = url;
    a.download = result.metadata.files[0];
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  };

  const handleClear = () => {
    setFiles([]);
    setFormat('zip');
    setOptions({
      compressionLevel: 5,
      password: '',
      split: false,
      splitSize: '100MB',
      selfExtracting: false
    });
    setProgress(0);
    setError('');
    setResult(null);
  };

  const formatOptions = FileCompressionUtility.getSupportedFormats().map(format => (
    <option key={format} value={format}>
      {format.toUpperCase()} - {FileCompressionUtility.getFormatInfo(format).features.password ? '🔒' : ''}
    </option>
  ));

  return (
    <div className="file-compression-container">
      <h2>File Compression Utility</h2>

      <div className="file-selection">
        <input
          type="file"
          multiple
          onChange={handleFileSelect}
          disabled={progress > 0}
        />
        <select
          value={format}
          onChange={handleFormatChange}
          disabled={progress > 0}
        >
          {formatOptions}
        </select>
      </div>

      <div className="options">
        <label>
          Compression Level:
          <input
            type="range"
            min="1"
            max="9"
            value={options.compressionLevel}
            onChange={handleOptionsChange}
            name="compressionLevel"
            disabled={progress > 0}
          />
          <span>{options.compressionLevel}</span>
        </label>

        {FileCompressionUtility.getFormatInfo(format).features.password && (
          <div>
            <label>
              Password:
              <input
                type="password"
                value={options.password}
                onChange={handlePasswordChange}
                disabled={progress > 0}
              />
            </label>
          </div>
        )}

        {FileCompressionUtility.getFormatInfo(format).features.split && (
          <div>
            <label>
              Split Files:
              <input
                type="checkbox"
                checked={options.split}
                onChange={handleOptionsChange}
                name="split"
                disabled={progress > 0}
              />
            </label>
            {options.split && (
              <input
                type="text"
                value={options.splitSize}
                onChange={handleOptionsChange}
                name="splitSize"
                placeholder="e.g., 100MB"
                disabled={progress > 0}
              />
            )}
          </div>
        )}

        {FileCompressionUtility.getFormatInfo(format).features.selfExtracting && (
          <div>
            <label>
              Create Self-Extracting:
              <input
                type="checkbox"
                checked={options.selfExtracting}
                onChange={handleOptionsChange}
                name="selfExtracting"
                disabled={progress > 0}
              />
            </label>
          </div>
        )}
      </div>

      <div className="controls">
        <button onClick={handleCompress} disabled={progress > 0 || !files.length}>
          Compress Files
        </button>
        {result && (
          <button onClick={handleDecompress} disabled={progress > 0}>
            Decompress
          </button>
        )}
        <button onClick={handleDownload} disabled={!result}>
          Download
        </button>
        <button onClick={handleClear} disabled={progress > 0}>
          Clear
        </button>
      </div>

      {progress > 0 && (
        <div className="progress">
          <progress value={progress} max="100" />
          <span>{progress}%</span>
        </div>
      )}

      {error && <div className="error">{error}</div>}

      {result && (
        <div className="result">
          <h3>Compression Result</h3>
          <p>Format: {format.toUpperCase()}</p>
          <p>Original Size: {(result.metadata.originalSize / (1024 * 1024)).toFixed(2)} MB</p>
          <p>Compressed Size: {(result.metadata.compressedSize / (1024 * 1024)).toFixed(2)} MB</p>
          <p>Compression Ratio: {result.metadata.compressionRatio}</p>
          <p>Duration: {result.metadata.duration}ms</p>
        </div>
      )}

      <div className="stats">
        <h3>Compression Statistics</h3>
        {stats && (
          <div>
            <p>Total Compressions: {stats.total}</p>
            <p>Last Used: {new Date(stats.lastUsed).toLocaleString()}</p>
            <p>Average Ratio: {stats.averageRatio}</p>
          </div>
        )}
      </div>

      <div className="history">
        <h3>Recent Compressions</h3>
        <ul>
          {history.map(item => (
            <li key={item.id}>
              {item.files.join(', ')} - {item.format.toUpperCase()} - {new Date(item.timestamp).toLocaleString()}
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
};

export default FileCompression;
