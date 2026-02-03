class FileSearchManager {
  constructor() {
    this.searchHistory = [];
    this.maxHistory = 50;
    this.searchIndex = new Map();
  }

  async searchFiles(query, filters = {}) {
    try {
      // Create search terms
      const terms = query.toLowerCase().split(' ');

      // Get files from index
      const allFiles = Array.from(this.searchIndex.values());

      // Filter by search terms
      const filteredBySearch = allFiles.filter(file => {
        const text = `${file.name} ${file.metadata?.description || ''} ${file.metadata?.tags?.join(' ') || ''}`.toLowerCase();
        return terms.every(term => text.includes(term));
      });

      // Apply filters
      const filteredFiles = filteredBySearch.filter(file => {
        return Object.entries(filters).every(([key, value]) => {
          if (!value) return true;
          
          switch (key) {
            case 'type':
              return file.type.startsWith(value);
            case 'size':
              return this.matchesSizeFilter(file.size, value);
            case 'date':
              return this.matchesDateFilter(file.lastModified, value);
            case 'tag':
              return file.metadata?.tags?.includes(value);
            default:
              return true;
          }
        });
      });

      // Sort results
      const sortedFiles = this.sortFiles(filteredFiles, filters.sortBy || 'name', filters.sortDirection || 'asc');

      // Add to search history
      this.addToHistory({
        query,
        filters,
        timestamp: Date.now(),
      });

      return sortedFiles;
    } catch (error) {
      console.error('Error searching files:', error);
      throw error;
    }
  }

  matchesSizeFilter(size, filter) {
    const sizeMB = size / (1024 * 1024);
    switch (filter) {
      case '< 1MB':
        return sizeMB < 1;
      case '1-10MB':
        return sizeMB >= 1 && sizeMB <= 10;
      case '> 10MB':
        return sizeMB > 10;
      default:
        return true;
    }
  }

  matchesDateFilter(date, filter) {
    const now = new Date();
    const fileDate = new Date(date);
    
    switch (filter) {
      case 'Today':
        return now.getDate() === fileDate.getDate() &&
               now.getMonth() === fileDate.getMonth() &&
               now.getFullYear() === fileDate.getFullYear();
      case 'This Week':
        return now.getTime() - fileDate.getTime() <= 7 * 24 * 60 * 60 * 1000;
      case 'This Month':
        return now.getMonth() === fileDate.getMonth() &&
               now.getFullYear() === fileDate.getFullYear();
      default:
        return true;
    }
  }

  sortFiles(files, field, direction) {
    return [...files].sort((a, b) => {
      const aValue = a[field];
      const bValue = b[field];
      
      if (aValue < bValue) return direction === 'asc' ? -1 : 1;
      if (aValue > bValue) return direction === 'asc' ? 1 : -1;
      return 0;
    });
  }

  addToHistory(search) {
    // Add to history
    this.searchHistory.push(search);

    // Remove oldest entries if history exceeds max
    if (this.searchHistory.length > this.maxHistory) {
      this.searchHistory.shift();
    }

    // Update index
    this.updateSearchIndex();
  }

  updateSearchIndex() {
    // Clear existing index
    this.searchIndex.clear();

    // Add all files to index
    this.searchHistory.forEach(search => {
      const { results } = search;
      results.forEach(file => {
        this.searchIndex.set(file.name, file);
      });
    });
  }

  getRecentSearches(limit = 10) {
    return this.searchHistory
      .slice(-limit)
      .map(search => ({
        query: search.query,
        timestamp: search.timestamp,
      }));
  }

  async addFileToIndex(file) {
    this.searchIndex.set(file.name, file);
    await this.updateSearchIndex();
  }

  async removeFileFromIndex(filename) {
    this.searchIndex.delete(filename);
    await this.updateSearchIndex();
  }
}

export const fileSearchManager = new FileSearchManager();
