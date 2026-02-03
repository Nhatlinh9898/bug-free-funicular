class FilePreviewManager {
  constructor() {
    this.previewHistory = [];
    this.maxHistory = 50;
    this.activePreviews = new Map();
    this.previewCache = new Map();
  }

  async previewFile(file) {
    try {
      // Check cache first
      if (this.previewCache.has(file.name)) {
        return this.previewCache.get(file.name);
      }

      // Generate preview
      const preview = await this.generatePreview(file);
      
      // Add to cache
      this.previewCache.set(file.name, preview);

      // Add to history
      this.addToHistory({
        file: file.name,
        type: file.type,
        timestamp: Date.now(),
      });

      return preview;
    } catch (error) {
      console.error('Error generating preview:', error);
      throw error;
    }
  }

  async generatePreview(file) {
    switch (file.type) {
      case 'image/jpeg':
      case 'image/png':
      case 'image/gif':
        return this.generateImagePreview(file);
      case 'application/pdf':
        return this.generatePdfPreview(file);
      case 'text/plain':
      case 'text/csv':
        return this.generateTextPreview(file);
      case 'video/mp4':
      case 'video/webm':
        return this.generateVideoPreview(file);
      case 'audio/mpeg':
      case 'audio/wav':
        return this.generateAudioPreview(file);
      default:
        return this.generateUnsupportedPreview(file);
    }
  }

  async generateImagePreview(file) {
    return {
      type: 'image',
      content: URL.createObjectURL(file),
      metadata: {
        width: file.width,
        height: file.height,
        size: file.size,
      },
    };
  }

  async generatePdfPreview(file) {
    const pdf = await import('pdfjs-dist');
    const loadingTask = pdf.PDFLoader.load(file);
    const pdfDoc = await loadingTask.promise;
    const page = await pdfDoc.getPage(1);

    return {
      type: 'pdf',
      content: URL.createObjectURL(file),
      metadata: {
        numPages: pdfDoc.numPages,
        currentPage: 1,
        zoomLevel: 1,
      },
    };
  }

  async generateTextPreview(file) {
    const text = await file.text();
    return {
      type: 'text',
      content: text,
      metadata: {
        lines: text.split('\n').length,
        characters: text.length,
        search: [],
      },
    };
  }

  async generateVideoPreview(file) {
    return {
      type: 'video',
      content: URL.createObjectURL(file),
      metadata: {
        duration: file.duration,
        currentTime: 0,
        volume: 1,
        muted: false,
      },
    };
  }

  async generateAudioPreview(file) {
    return {
      type: 'audio',
      content: URL.createObjectURL(file),
      metadata: {
        duration: file.duration,
        currentTime: 0,
        volume: 1,
        muted: false,
      },
    };
  }

  async generateUnsupportedPreview(file) {
    return {
      type: 'unsupported',
      content: null,
      metadata: {
        size: file.size,
        type: file.type,
      },
    };
  }

  addToHistory(event) {
    this.previewHistory.push(event);
    if (this.previewHistory.length > this.maxHistory) {
      this.previewHistory.shift();
    }
  }

  getRecentPreviews(limit = 10) {
    return this.previewHistory
      .slice(-limit)
      .map(event => ({
        ...event,
        timestamp: new Date(event.timestamp).toLocaleString(),
      }));
  }

  clearCache() {
    this.previewCache.clear();
  }

  clearHistory() {
    this.previewHistory = [];
  }

  getPreviewStats() {
    const stats = {
      total: this.previewHistory.length,
      byType: new Map(),
      byMonth: new Map(),
    };

    this.previewHistory.forEach(event => {
      // Count by type
      const typeCount = stats.byType.get(event.type) || 0;
      stats.byType.set(event.type, typeCount + 1);

      // Count by month
      const date = new Date(event.timestamp);
      const monthKey = `${date.getFullYear()}-${date.getMonth() + 1}`;
      const monthCount = stats.byMonth.get(monthKey) || 0;
      stats.byMonth.set(monthKey, monthCount + 1);
    });

    return stats;
  }
}

export const filePreviewManager = new FilePreviewManager();
