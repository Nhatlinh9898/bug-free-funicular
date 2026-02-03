import React, { useState, useEffect } from 'react';
import './FileSearch.css';
import { fileSearchUtility } from '../utils/fileSearchUtility';

const FileSearch = ({
  files,
  onSearch,
  onFilter,
  onSort,
}) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [filters, setFilters] = useState({
    type: [],
    size: [],
    date: [],
    tag: [],
    owner: [],
  });
  const [sort, setSort] = useState({
    field: 'name',
    direction: 'asc',
  });
  const [searchHistory, setSearchHistory] = useState([]);
  const [showHistory, setShowHistory] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    // Load search history
    const history = fileSearchUtility.getSearchHistory();
    setSearchHistory(history);
  }, []);

  const handleSearch = async (e) => {
    const query = e.target.value;
    setSearchQuery(query);
    setLoading(true);
    
    try {
      const results = await fileSearchUtility.search(query, {
        type: filters.type,
        size: filters.size,
        date: filters.date,
        tag: filters.tag,
        owner: filters.owner,
        sortBy: sort.field,
        sortOrder: sort.direction,
      });
      
      onSearch(results);
    } catch (error) {
      console.error('Error searching files:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({
      ...prev,
      [field]: value,
    }));
    fileSearchUtility.updateFilters({ [field]: value });
    onFilter({ [field]: value });
  };

  const handleSortChange = (field) => {
    const newDirection = sort.field === field 
      ? sort.direction === 'asc' ? 'desc' : 'asc'
      : 'asc';
    
    setSort({
      field,
      direction: newDirection,
    });
    
    fileSearchUtility.updateSortOptions({
      [field]: newDirection,
    });
    
    onSort(field);
  };

  const renderFilterOptions = (field, options) => {
    return (
      <div className="filter-group">
        <label>{field}:</label>
        <select
          value={filters[field]}
          onChange={(e) => handleFilterChange(field, e.target.value)}
        >
          <option value="">All</option>
          {options.map((option) => (
            <option key={option} value={option}>
              {option}
            </option>
          ))}
        </select>
      </div>
    );
  };

  return (
    <div className="file-search">
      <div className="search-bar">
        <div className="search-controls">
          <input
            type="text"
            placeholder="Search files..."
            value={searchQuery}
            onChange={handleSearch}
            disabled={loading}
          />
          <button
            onClick={() => setShowHistory(!showHistory)}
            className="history-toggle"
          >
            {showHistory ? 'Hide History' : 'Show History'}
          </button>
        </div>
        {showHistory && (
          <div className="search-history">
            <h4>Recent Searches</h4>
            <ul>
              {searchHistory.map((search, index) => (
                <li key={index}>
                  <span className="search-query">{search.query}</span>
                  <span className="search-results">{search.results} results</span>
                  <span className="search-time">{new Date(search.timestamp).toLocaleTimeString()}</span>
                </li>
              ))}
            </ul>
          </div>
        )}
      </div>

      <div className="filters">
        <div className="filter-section">
          {renderFilterOptions('type', ['image', 'document', 'video', 'audio'])}
          {renderFilterOptions('size', ['< 1MB', '1-10MB', '> 10MB'])}
          {renderFilterOptions('date', ['Today', 'This Week', 'This Month'])}
          {renderFilterOptions('tag', ['work', 'personal', 'important'])}
          {renderFilterOptions('owner', ['user1', 'user2', 'user3'])}
        </div>
      </div>

      <div className="sort-section">
        <button
          onClick={() => handleSortChange('name')}
          className={`sort-button ${sort.field === 'name' ? 'active' : ''}`}
        >
          Name {sort.direction === 'asc' ? '↑' : '↓'}
        </button>
        <button
          onClick={() => handleSortChange('size')}
          className={`sort-button ${sort.field === 'size' ? 'active' : ''}`}
        >
          Size {sort.direction === 'asc' ? '↑' : '↓'}
        </button>
        <button
          onClick={() => handleSortChange('date')}
          className={`sort-button ${sort.field === 'date' ? 'active' : ''}`}
        >
          Date {sort.direction === 'asc' ? '↑' : '↓'}
        </button>
      </div>

      <div className="search-results">
        {loading && (
          <div className="loading-indicator">
            <div className="spinner"></div>
            <span>Searching...</span>
          </div>
        )}
        {files.map((file) => (
          <div key={file.name} className="search-result">
            <div className="result-icon">{file.type.startsWith('image') ? '🖼️' : '📄'}</div>
            <div className="result-info">
              <div className="result-name">{file.name}</div>
              <div className="result-details">
                <span className="result-type">{file.type}</span>
                <span className="result-size">{Math.round(file.size / 1024)} KB</span>
                <span className="result-date">{new Date(file.lastModified).toLocaleDateString()}</span>
              </div>
            </div>
            <div className="result-tags">
              {file.tags?.map((tag) => (
                <span key={tag} className="tag">{tag}</span>
              ))}
            </div>
            <div className="result-metadata">
              <span className="owner">Owner: {file.metadata?.owner}</span>
              <span className="version">Version: {file.metadata?.version}</span>
              <span className="checksum">Checksum: {file.metadata?.checksum?.slice(0, 8)}...</span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default FileSearch;
