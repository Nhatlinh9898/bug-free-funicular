class FileSearchUtility {
  constructor() {
    this.searchHistory = [];
    this.maxHistory = 50;
    this.searchIndex = new Map();
    this.filters = {
      type: [],
      size: [],
      date: [],
      tag: [],
      owner: [],
    };
    this.sortOptions = {
      name: 'asc',
      size: 'asc',
      date: 'asc',
    };
  }

  async initializeIndex(files) {
    try {
      // Build search index
      files.forEach(file => {
        const keywords = this.extractKeywords(file);
        keywords.forEach(keyword => {
          if (!this.searchIndex.has(keyword)) {
            this.searchIndex.set(keyword, new Set());
          }
          this.searchIndex.get(keyword).add(file.name);
        });
      });

      // Create initial search history
      this.addToHistory({
        query: 'All files',
        timestamp: Date.now(),
        results: files.length,
      });
    } catch (error) {
      console.error('Error initializing search index:', error);
      throw error;
    }
  }

  extractKeywords(file) {
    const keywords = new Set();

    // Add file name keywords
    file.name.split(/\W+/).forEach(word => {
      if (word.length > 2) keywords.add(word.toLowerCase());
    });

    // Add metadata keywords
    if (file.metadata) {
      Object.values(file.metadata).forEach(value => {
        if (typeof value === 'string') {
          value.split(/\W+/).forEach(word => {
            if (word.length > 2) keywords.add(word.toLowerCase());
          });
        }
      });
    }

    // Add tags
    if (file.tags) {
      file.tags.forEach(tag => {
        keywords.add(tag.toLowerCase());
      });
    }

    return Array.from(keywords);
  }

  async search(query, options = {}) {
    try {
      const startTime = Date.now();
      
      // Split query into keywords
      const keywords = query.toLowerCase().split(/\W+/).filter(word => word.length > 2);
      
      // Get matching files
      let results = this.getMatchingFiles(keywords);
      
      // Apply filters
      results = this.applyFilters(results, options);
      
      // Sort results
      results = this.sortResults(results, options);
      
      // Add to history
      this.addToHistory({
        query,
        timestamp: Date.now(),
        results: results.length,
        duration: Date.now() - startTime,
      });

      return results;
    } catch (error) {
      console.error('Error searching files:', error);
      throw error;
    }
  }

  getMatchingFiles(keywords) {
    if (!keywords.length) return [];

    // Get files matching all keywords
    const matchingFiles = new Set();
    keywords.forEach(keyword => {
      const files = this.searchIndex.get(keyword) || new Set();
      if (files.size) {
        if (matchingFiles.size === 0) {
          matchingFiles.addAll(files);
        } else {
          matchingFiles = new Set([...matchingFiles].filter(file => files.has(file)));
        }
      }
    });

    return Array.from(matchingFiles);
  }

  applyFilters(files, options) {
    const { type, size, date, tag, owner } = options;
    
    return files.filter(file => {
      // Type filter
      if (type && !type.includes(file.type)) return false;
      
      // Size filter
      if (size && (!file.size || !this.checkSizeRange(file.size, size))) return false;
      
      // Date filter
      if (date && (!file.metadata?.created || !this.checkDateRange(file.metadata.created, date))) return false;
      
      // Tag filter
      if (tag && (!file.tags || !file.tags.some(t => tag.includes(t)))) return false;
      
      // Owner filter
      if (owner && file.metadata?.owner !== owner) return false;
      
      return true;
    });
  }

  checkSizeRange(size, range) {
    const [min, max] = range;
    return size >= min && size <= max;
  }

  checkDateRange(date, range) {
    const [start, end] = range;
    return date >= start && date <= end;
  }

  sortResults(files, options) {
    const { sortBy = 'name', sortOrder = 'asc' } = options;

    return files.sort((a, b) => {
      let valueA, valueB;

      switch (sortBy) {
        case 'name':
          valueA = a.name.toLowerCase();
          valueB = b.name.toLowerCase();
          break;
        case 'size':
          valueA = a.size;
          valueB = b.size;
          break;
        case 'date':
          valueA = a.metadata?.created || 0;
          valueB = b.metadata?.created || 0;
          break;
        default:
          valueA = a.name.toLowerCase();
          valueB = b.name.toLowerCase();
      }

      return sortOrder === 'asc' 
        ? valueA.localeCompare(valueB)
        : valueB.localeCompare(valueA);
    });
  }

  addToHistory(searchEvent) {
    this.searchHistory.push(searchEvent);
    if (this.searchHistory.length > this.maxHistory) {
      this.searchHistory.shift();
    }
  }

  getSearchHistory(limit = 10) {
    return this.searchHistory
      .slice(-limit)
      .map(event => ({
        ...event,
        timestamp: new Date(event.timestamp).toLocaleString(),
      }));
  }

  getSearchStats() {
    const stats = {
      total: this.searchHistory.length,
      byQuery: new Map(),
      byDuration: [],
      byResults: [],
    };

    // Count queries
    this.searchHistory.forEach(event => {
      const count = stats.byQuery.get(event.query) || 0;
      stats.byQuery.set(event.query, count + 1);
    });

    // Calculate durations
    stats.byDuration = this.searchHistory
      .map(event => event.duration)
      .sort((a, b) => a - b)
      .slice(0, 5);

    // Calculate results distribution
    stats.byResults = this.searchHistory
      .map(event => event.results)
      .sort((a, b) => a - b)
      .slice(0, 5);

    return stats;
  }

  clearHistory() {
    this.searchHistory = [];
  }

  updateFilters(newFilters) {
    Object.keys(newFilters).forEach(key => {
      if (key in this.filters) {
        this.filters[key] = newFilters[key];
      }
    });
  }

  updateSortOptions(newOptions) {
    Object.keys(newOptions).forEach(key => {
      if (key in this.sortOptions) {
        this.sortOptions[key] = newOptions[key];
      }
    });
  }
}

export const fileSearchUtility = new FileSearchUtility();
