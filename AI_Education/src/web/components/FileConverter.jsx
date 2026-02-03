import React, { useState } from 'react';
import './FileConverter.css';

const FileConverter = ({
  files,
  onConvert,
  onCompress,
  onExtract,
  onMerge,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [conversionType, setConversionType] = useState('convert');
  const [targetFormat, setTargetFormat] = useState('');
  const [compressionLevel, setCompressionLevel] = useState('normal');
  const [isConverting, setIsConverting] = useState(false);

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

  const handleConvert = async () => {
    if (!selectedFiles.size || !targetFormat) return;

    setIsConverting(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onConvert(selected, targetFormat);
    } catch (error) {
      console.error('Error converting files:', error);
    } finally {
      setIsConverting(false);
    }
  };

  const handleCompress = async () => {
    if (!selectedFiles.size) return;

    setIsConverting(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onCompress(selected, compressionLevel);
    } catch (error) {
      console.error('Error compressing files:', error);
    } finally {
      setIsConverting(false);
    }
  };

  const handleExtract = async () => {
    if (!selectedFiles.size) return;

    setIsConverting(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onExtract(selected);
    } catch (error) {
      console.error('Error extracting files:', error);
    } finally {
      setIsConverting(false);
    }
  };

  const handleMerge = async () => {
    if (selectedFiles.size < 2) return;

    setIsConverting(true);
    try {
      const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
      await onMerge(selected);
    } catch (error) {
      console.error('Error merging files:', error);
    } finally {
      setIsConverting(false);
    }
  };

  return (
    <div className="file-converter">
      <div className="converter-header">
        <h2>File Conversion & Operations</h2>
      </div>

      <div className="converter-content">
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
                <div className="file-details">
                  <span className="file-type">{file.type}</span>
                  <span className="file-size">{Math.round(file.size / 1024)} KB</span>
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="conversion-options">
          <div className="conversion-type">
            <select
              value={conversionType}
              onChange={(e) => setConversionType(e.target.value)}
              disabled={isConverting}
            >
              <option value="convert">Convert</option>
              <option value="compress">Compress</option>
              <option value="extract">Extract</option>
              <option value="merge">Merge</option>
            </select>
          </div>

          {conversionType === 'convert' && (
            <div className="format-selector">
              <select
                value={targetFormat}
                onChange={(e) => setTargetFormat(e.target.value)}
                disabled={isConverting}
              >
                <option value="">Select format</option>
                <option value="pdf">PDF</option>
                <option value="jpg">JPG</option>
                <option value="png">PNG</option>
                <option value="docx">DOCX</option>
                <option value="xlsx">XLSX</option>
              </select>
            </div>
          )}

          {conversionType === 'compress' && (
            <div className="compression-level">
              <select
                value={compressionLevel}
                onChange={(e) => setCompressionLevel(e.target.value)}
                disabled={isConverting}
              >
                <option value="low">Low</option>
                <option value="normal">Normal</option>
                <option value="high">High</option>
              </select>
            </div>
          )}

          <div className="conversion-buttons">
            <button
              onClick={handleConvert}
              disabled={!targetFormat || isConverting}
            >
              Convert
            </button>
            <button
              onClick={handleCompress}
              disabled={isConverting}
            >
              Compress
            </button>
            <button
              onClick={handleExtract}
              disabled={isConverting}
            >
              Extract
            </button>
            <button
              onClick={handleMerge}
              disabled={selectedFiles.size < 2 || isConverting}
            >
              Merge
            </button>
          </div>
        </div>
      </div>

      {isConverting && (
        <div className="conversion-progress">
          <div className="progress-bar">
            <div className="progress" style={{ width: '50%' }}></div>
          </div>
          <div className="progress-text">Converting files...</div>
        </div>
      )}
    </div>
  );
};

export default FileConverter;
