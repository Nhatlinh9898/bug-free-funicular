class FileShareManager {
  constructor() {
    this.shareHistory = [];
    this.maxHistory = 50;
    this.activeShares = new Map();
    this.collaborations = new Map();
    this.shareStats = {
      total: 0,
      byType: new Map(),
      byUser: new Map(),
    };
  }

  addToHistory(shareEvent) {
    this.shareHistory.push(shareEvent);
    if (this.shareHistory.length > this.maxHistory) {
      this.shareHistory.shift();
    }

    // Update statistics
    this.updateShareStats(shareEvent);
  }

  getRecentShares(limit = 10) {
    return this.shareHistory
      .slice(-limit)
      .map(share => ({
        ...share,
        timestamp: new Date(share.timestamp).toLocaleString(),
      }));
  }

  updateShareStats(shareEvent) {
    // Update total shares
    this.shareStats.total++;

    // Update by type
    const typeCount = this.shareStats.byType.get(shareEvent.type) || 0;
    this.shareStats.byType.set(shareEvent.type, typeCount + 1);

    // Update by user
    shareEvent.files.forEach(file => {
      const userCount = this.shareStats.byUser.get(file) || 0;
      this.shareStats.byUser.set(file, userCount + 1);
    });
  }

  createShareLink(files, options = {}) {
    try {
      // Generate unique share ID
      const shareId = this.generateShareId();
      
      // Create share metadata
      const shareMetadata = {
        id: shareId,
        files: files.map(file => file.name),
        timestamp: Date.now(),
        ...options,
      };

      // Store in active shares
      this.activeShares.set(shareId, shareMetadata);

      // Generate share URL
      const baseUrl = window.location.origin;
      return `${baseUrl}/share/${shareId}`;
    } catch (error) {
      console.error('Error creating share link:', error);
      throw error;
    }
  }

  generateShareId() {
    return Math.random().toString(36).substring(2, 15) +
           Math.random().toString(36).substring(2, 15);
  }

  validateShareLink(shareId) {
    const share = this.activeShares.get(shareId);
    if (!share) return false;

    // Check if share has expired
    const expiryTime = share.timestamp + (24 * 60 * 60 * 1000); // 24 hours
    if (Date.now() > expiryTime) {
      this.activeShares.delete(shareId);
      return false;
    }

    return true;
  }

  getShareDetails(shareId) {
    return this.activeShares.get(shareId);
  }

  addCollaboration(file, collaborator) {
    const collaborations = this.collaborations.get(file) || new Set();
    collaborations.add(collaborator);
    this.collaborations.set(file, collaborations);
  }

  removeCollaboration(file, collaborator) {
    const collaborations = this.collaborations.get(file);
    if (collaborations) {
      collaborations.delete(collaborator);
      if (collaborations.size === 0) {
        this.collaborations.delete(file);
      }
    }
  }

  getCollaborators(file) {
    return this.collaborations.get(file) || new Set();
  }

  getShareStatistics() {
    return {
      totalShares: this.shareStats.total,
      byType: Object.fromEntries(this.shareStats.byType),
      byUser: Object.fromEntries(this.shareStats.byUser),
      activeShares: this.activeShares.size,
      activeCollaborations: this.collaborations.size,
    };
  }

  clearHistory() {
    this.shareHistory = [];
    this.activeShares.clear();
    this.collaborations.clear();
    this.shareStats = {
      total: 0,
      byType: new Map(),
      byUser: new Map(),
    };
  }
}

export const fileShareManager = new FileShareManager();
