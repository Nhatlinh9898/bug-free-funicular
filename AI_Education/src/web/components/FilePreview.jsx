import React, { useState, useEffect } from 'react';
import './FilePreview.css';
import { fileConverterUtility } from '../utils/fileConverterUtility';
import { tagManager } from '../utils/tagManager';
import { useAPI } from '../hooks/useAPI';

const FilePreview = ({ file, onClose, onTag, onUntag }) => {
  const [zoomLevel, setZoomLevel] = useState(1);
  const [currentPage, setCurrentPage] = useState(1);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedTags, setSelectedTags] = useState([]);
  const [isSearching, setIsSearching] = useState(false);
  const [isTagging, setIsTagging] = useState(false);
  const [isConverting, setIsConverting] = useState(false);
  const [conversionProgress, setConversionProgress] = useState(0);
  const [conversionError, setConversionError] = useState(null);

  const handleZoomIn = () => {
    setZoomLevel(prev => Math.min(3, prev + 0.1));
  };

  const handleZoomOut = () => {
    setZoomLevel(prev => Math.max(0.1, prev - 0.1));
  };

  const handlePagePrev = () => {
    setCurrentPage(prev => Math.max(1, prev - 1));
  };

  const handlePageNext = () => {
    setCurrentPage(prev => prev + 1);
  };

  const handleSearch = async (query) => {
    setIsSearching(true);
    try {
      const results = await fileConverter.searchFiles(query, {
        type: file.type,
        name: file.name,
      });
      setSearchQuery(query);
    } catch (error) {
      console.error('Error searching:', error);
    } finally {
      setIsSearching(false);
    }
  };

  const handleTag = async (tag) => {
    if (!tag.trim()) return;
    
    setIsTagging(true);
    try {
      await onTag(file, tag.trim());
      setSelectedTags(prev => [...prev, tag.trim()]);
    } catch (error) {
      console.error('Error tagging:', error);
    } finally {
      setIsTagging(false);
    }
  };

  const handleConvert = async (targetFormat, options = {}) => {
    if (isConverting) return;

    setIsConverting(true);
    setConversionError(null);
    try {
      const conversion = await fileConverterUtility.convertFile(file, targetFormat, {
        ...options,
        user: currentUser?.id
      });

      // Update progress during conversion
      const interval = setInterval(() => {
        const conversion = fileConverterUtility.conversionHistory.get(conversion.id);
        if (conversion) {
          setConversionProgress(conversion.progress);
        }
      }, 500);

      // Wait for conversion to complete
      await new Promise(resolve => {
        const checkStatus = () => {
          const conversion = fileConverterUtility.conversionHistory.get(conversion.id);
          if (conversion && conversion.status === 'completed') {
            clearInterval(interval);
            resolve(conversion.result);
          } else if (conversion && conversion.status === 'failed') {
            clearInterval(interval);
            throw new Error(conversion.error);
          }
        };
        setInterval(checkStatus, 1000);
      });

      // Handle successful conversion
      const { content, format, metadata } = conversion.result;
      const newFile = new File([content], `${file.name.split('.')[0]}.${format}`, {
        type: `application/${format}`
      });

      // Download converted file
      const link = document.createElement('a');
      link.href = URL.createObjectURL(newFile);
      link.download = newFile.name;
      link.click();

      // Update file stats
      await useAPI.updateFileStats(file.id, {
        conversions: 1,
        lastConversion: new Date().toISOString(),
        format
      });

    } catch (error) {
      console.error('Error converting file:', error);
      setConversionError(error.message);
    } finally {
      setIsConverting(false);
    }
  };

  const handleUntag = async (tag) => {
    setIsTagging(true);
    try {
      await onUntag(file, tag);
      setSelectedTags(prev => prev.filter(t => t !== tag));
    } catch (error) {
      console.error('Error untagging:', error);
    } finally {
      setIsTagging(false);
    }
  };
  const isImage = file.type.startsWith('image');
  const isPdf = file.type === 'application/pdf';
  const isText = file.type.startsWith('text');
  const isVideo = file.type.startsWith('video');
  const isAudio = file.type.startsWith('audio');

  const renderContent = () => {
    if (isImage) {
      return (
        <div className="image-preview">
          <div className="image-container" style={{
            transform: `scale(${zoomLevel})`,
            transition: 'transform 0.3s ease'
          }}>
            <img
              src={URL.createObjectURL(file)}
              alt={file.name}
              className="preview-image"
            />
          </div>
          <div className="image-controls">
            <button className="zoom-in" onClick={handleZoomIn}>🔍</button>
            <button className="zoom-out" onClick={handleZoomOut}>🔍</button>
            <button className="rotate-left">🔄</button>
            <button className="rotate-right">🔄</button>
          </div>
        </div>
      );
    }

    if (isPdf) {
      return (
        <div className="pdf-preview">
          <div className="pdf-container">
            <embed
              src={URL.createObjectURL(file)}
              type="application/pdf"
              className="preview-pdf"
              page={currentPage}
            />
          </div>
          <div className="pdf-controls">
            <button className="page-prev" onClick={handlePagePrev}>←</button>
            <button className="page-next" onClick={handlePageNext}>→</button>
            <button className="zoom-in" onClick={handleZoomIn}>🔍</button>
            <button className="zoom-out" onClick={handleZoomOut}>🔍</button>
          </div>
        </div>
      );
    }

    if (isText) {
      return (
        <div className="text-preview">
          <div className="search-bar">
            <input
              type="text"
              placeholder="Search text..."
              value={searchQuery}
              onChange={(e) => handleSearch(e.target.value)}
              disabled={isSearching}
            />
          </div>
          <pre className="preview-text">
            {new TextDecoder().decode(new Uint8Array(file))}
          </pre>
          <div className="text-controls">
            <button className="copy">📋</button>
            <button className="search">🔍</button>
            <button className="highlight">🎯</button>
          </div>
        </div>
      );
    }

    if (isVideo) {
      return (
        <div className="video-preview">
          <video
            src={URL.createObjectURL(file)}
            controls
            className="preview-video"
            style={{
              transform: `scale(${zoomLevel})`,
              transition: 'transform 0.3s ease'
            }}
          />
          <div className="video-controls">
            <button className="play">▶</button>
            <button className="pause">⏸</button>
            <button className="fullscreen">Fullscreen</button>
            <button className="zoom-in" onClick={handleZoomIn}>🔍</button>
            <button className="zoom-out" onClick={handleZoomOut}>🔍</button>
          </div>
        </div>
      );
    }

    if (isAudio) {
      return (
        <div className="audio-preview">
          <audio
            src={URL.createObjectURL(file)}
            controls
            className="preview-audio"
          />
          <div className="audio-controls">
            <button className="play">▶</button>
            <button className="pause">⏸</button>
            <button className="download">⬇️</button>
            <button className="convert">🔄</button>
          </div>
        </div>
      );
    }

    return (
      <div className="unsupported-preview">
        <h3>File Preview Not Available</h3>
        <p>File type: {file.type}</p>
        <p>Size: {(file.size / 1024).toFixed(2)} KB</p>
        <div className="file-actions">
          <button onClick={() => {
            const link = document.createElement('a');
            link.href = URL.createObjectURL(file);
            link.download = file.name;
            link.click();
          }}>
            Download
          </button>
          <button onClick={() => handleConvert(file)}>Convert</button>
          <button onClick={() => setIsTagging(true)}>Add Tags</button>
          {isTagging && (
            <div className="tag-input">
              <input
                type="text"
                placeholder="Enter tags..."
                value={tagInput}
                onChange={(e) => setTagInput(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    handleTag(tagInput);
                  }
                }}
              />
              <button onClick={() => setIsTagging(false)}>Cancel</button>
            </div>
          )}
        </div>
      </div>
    );
  };

  return (
    <div className="preview-overlay" onClick={onClose}>
      <div className="preview-container" onClick={(e) => e.stopPropagation()}>
        <div className="preview-header">
          <h2>{file.name}</h2>
          <button className="close-button" onClick={onClose}>
            ×
          </button>
        </div>
        <div className="preview-content">
          {renderContent()}
        </div>
        <div className="preview-footer">
          <button className="download-button" onClick={() => {
            const link = document.createElement('a');
            link.href = URL.createObjectURL(file);
            link.download = file.name;
            link.click();
          }}>
            Download
          </button>
        </div>
      </div>
    </div>
  );
};

export default FilePreview;
