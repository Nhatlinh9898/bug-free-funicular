import React, { useState } from 'react';
import './FileTagManager.css';

const FileTagManager = ({
  files,
  tags,
  onTag,
  onUntag,
  onCreateTag,
  onDeleteTag,
}) => {
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [selectedTags, setSelectedTags] = useState(new Set());
  const [newTagName, setNewTagName] = useState('');
  const [isEditing, setIsEditing] = useState(false);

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

  const handleTagSelect = (tag) => {
    setSelectedTags(prev => {
      const newSet = new Set(prev);
      if (newSet.has(tag)) {
        newSet.delete(tag);
      } else {
        newSet.add(tag);
      }
      return newSet;
    });
  };

  const handleTagFiles = async () => {
    if (!selectedFiles.size || !selectedTags.size) return;

    const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
    const tags = Array.from(selectedTags);

    try {
      await onTag(selected, tags);
      setSelectedTags(new Set());
    } catch (error) {
      console.error('Error tagging files:', error);
    }
  };

  const handleUntagFiles = async () => {
    if (!selectedFiles.size || !selectedTags.size) return;

    const selected = Array.from(selectedFiles).map(name => files.find(f => f.name === name));
    const tags = Array.from(selectedTags);

    try {
      await onUntag(selected, tags);
      setSelectedTags(new Set());
    } catch (error) {
      console.error('Error untagging files:', error);
    }
  };

  const handleCreateTag = async () => {
    if (!newTagName.trim()) return;

    try {
      await onCreateTag(newTagName.trim());
      setNewTagName('');
    } catch (error) {
      console.error('Error creating tag:', error);
    }
  };

  const handleDeleteTag = async (tag) => {
    try {
      await onDeleteTag(tag);
      setSelectedTags(prev => {
        const newSet = new Set(prev);
        newSet.delete(tag);
        return newSet;
      });
    } catch (error) {
      console.error('Error deleting tag:', error);
    }
  };

  const renderFileList = () => {
    return files.map((file) => (
      <div
        key={file.name}
        className={`file-item ${selectedFiles.has(file.name) ? 'selected' : ''}`}
        onClick={() => handleFileSelect(file)}
      >
        <div className="file-icon">{file.type.startsWith('image') ? '🖼️' : '📄'}</div>
        <div className="file-info">
          <div className="file-name">{file.name}</div>
          <div className="file-tags">
            {file.metadata?.tags?.map((tag) => (
              <span key={tag} className="tag">{tag}</span>
            ))}
          </div>
        </div>
      </div>
    ));
  };

  const renderTagList = () => {
    return tags.map((tag) => (
      <div
        key={tag}
        className={`tag-item ${selectedTags.has(tag) ? 'selected' : ''}`}
        onClick={() => handleTagSelect(tag)}
      >
        <span className="tag-name">{tag}</span>
        <button
          onClick={(e) => {
            e.stopPropagation();
            handleDeleteTag(tag);
          }}
        >
          ×
        </button>
      </div>
    ));
  };

  return (
    <div className="file-tag-manager">
      <div className="tag-manager-header">
        <h2>File Tagging</h2>
      </div>

      <div className="tag-manager-content">
        <div className="tag-section">
          <div className="tag-input">
            <input
              type="text"
              placeholder="Create new tag..."
              value={newTagName}
              onChange={(e) => setNewTagName(e.target.value)}
              onKeyPress={(e) => {
                if (e.key === 'Enter') {
                  handleCreateTag();
                }
              }}
            />
            <button onClick={handleCreateTag}>
              Create Tag
            </button>
          </div>

          <div className="tag-list">
            {renderTagList()}
          </div>

          <div className="tag-actions">
            <button
              onClick={handleTagFiles}
              disabled={!selectedFiles.size || !selectedTags.size}
            >
              Tag Selected Files
            </button>
            <button
              onClick={handleUntagFiles}
              disabled={!selectedFiles.size || !selectedTags.size}
            >
              Untag Selected Files
            </button>
          </div>
        </div>

        <div className="file-section">
          <div className="file-list">
            {renderFileList()}
          </div>
        </div>
      </div>
    </div>
  );
};

export default FileTagManager;
