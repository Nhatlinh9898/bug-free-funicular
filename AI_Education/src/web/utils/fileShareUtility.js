class FileShareUtility {
  constructor() {
    this.shareHistory = new Map();
    this.maxHistory = 100;
    this.shareTypes = {
      PUBLIC: 'public',
      PRIVATE: 'private',
      EXTERNAL: 'external'
    };
    this.shareStatus = {
      ACTIVE: 'active',
      EXPIRED: 'expired',
      REVOKED: 'revoked'
    };
    this.defaultShareDuration = 7 * 24 * 60 * 60 * 1000; // 7 days
  }

  async initialize() {
    try {
      await this.loadShareHistory();
      await this.cleanupExpiredShares();
      return true;
    } catch (error) {
      console.error('Error initializing file share utility:', error);
      throw error;
    }
  }

  async createShare(file, options = {}) {
    try {
      const shareId = this.generateShareId();
      const timestamp = Date.now();
      const expiration = timestamp + (options.duration || this.defaultShareDuration);

      const share = {
        id: shareId,
        fileId: file.name,
        type: options.type || this.shareTypes.PRIVATE,
        status: this.shareStatus.ACTIVE,
        timestamp,
        expiration,
        options: {
          download: options.download || false,
          preview: options.preview || true,
          edit: options.edit || false,
          share: options.share || false,
          password: options.password || null,
          maxDownloads: options.maxDownloads || null,
          currentDownloads: 0
        },
        metadata: {
          owner: file.metadata?.owner,
          version: file.metadata?.version,
          size: file.size,
          checksum: file.metadata?.checksum
        }
      };

      // Add to share history
      this.shareHistory.set(shareId, share);
      
      // Save share history
      await this.saveShareHistory();

      // Generate share URL
      const shareUrl = this.generateShareUrl(shareId);

      return {
        ...share,
        shareUrl
      };
    } catch (error) {
      console.error('Error creating share:', error);
      throw error;
    }
  }

  async updateShare(shareId, updates) {
    try {
      const share = this.shareHistory.get(shareId);
      if (!share) {
        throw new Error('Share not found');
      }

      // Update share options
      if (updates.options) {
        share.options = {
          ...share.options,
          ...updates.options
        };
      }

      // Update share status
      if (updates.status) {
        share.status = updates.status;
      }

      // Update share metadata
      if (updates.metadata) {
        share.metadata = {
          ...share.metadata,
          ...updates.metadata
        };
      }

      // Save changes
      this.shareHistory.set(shareId, share);
      await this.saveShareHistory();

      return share;
    } catch (error) {
      console.error('Error updating share:', error);
      throw error;
    }
  }

  async revokeShare(shareId) {
    try {
      const share = this.shareHistory.get(shareId);
      if (!share) {
        throw new Error('Share not found');
      }

      share.status = this.shareStatus.REVOKED;
      this.shareHistory.set(shareId, share);
      await this.saveShareHistory();

      return share;
    } catch (error) {
      console.error('Error revoking share:', error);
      throw error;
    }
  }

  async getShare(shareId, password = null) {
    try {
      const share = this.shareHistory.get(shareId);
      if (!share) {
        throw new Error('Share not found');
      }

      // Check if share is expired
      if (share.status === this.shareStatus.ACTIVE && share.expiration < Date.now()) {
        share.status = this.shareStatus.EXPIRED;
        this.shareHistory.set(shareId, share);
        await this.saveShareHistory();
        throw new Error('Share has expired');
      }

      // Check password if required
      if (share.options.password && share.options.password !== password) {
        throw new Error('Invalid password');
      }

      // Check download limit
      if (share.options.maxDownloads && share.options.currentDownloads >= share.options.maxDownloads) {
        throw new Error('Download limit reached');
      }

      return share;
    } catch (error) {
      console.error('Error getting share:', error);
      throw error;
    }
  }

  async incrementDownloadCount(shareId) {
    try {
      const share = this.shareHistory.get(shareId);
      if (!share) {
        throw new Error('Share not found');
      }

      share.options.currentDownloads++;
      this.shareHistory.set(shareId, share);
      await this.saveShareHistory();

      return share;
    } catch (error) {
      console.error('Error incrementing download count:', error);
      throw error;
    }
  }

  async cleanupExpiredShares() {
    try {
      const currentTime = Date.now();
      
      for (const [id, share] of this.shareHistory.entries()) {
        if (share.status === this.shareStatus.ACTIVE && share.expiration < currentTime) {
          share.status = this.shareStatus.EXPIRED;
          this.shareHistory.set(id, share);
        }
      }

      await this.saveShareHistory();
    } catch (error) {
      console.error('Error cleaning up expired shares:', error);
      throw error;
    }
  }

  // Helper methods
  generateShareId() {
    return 'share_' + Date.now().toString(36) + Math.random().toString(36).substring(2);
  }

  generateShareUrl(shareId) {
    return `${window.location.origin}/share/${shareId}`;
  }

  saveShareHistory() {
    // Implementation depends on storage system
    throw new Error('Not implemented');
  }

  loadShareHistory() {
    // Implementation depends on storage system
    throw new Error('Not implemented');
  }
}

export const fileShareUtility = new FileShareUtility();
