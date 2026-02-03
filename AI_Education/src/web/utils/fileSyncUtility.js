class FileSyncUtility {
  constructor() {
    this.syncStatus = new Map();
    this.conflicts = new Map();
    this.syncHistory = [];
    this.maxHistory = 50;
    this.syncInterval = null;
    this.offlineQueue = new Map();
    this.isOnline = true;
    this.lastSyncAttempt = null;
    this.syncRetryCount = 0;
    this.maxRetries = 3;
    this.retryDelay = 5000; // 5 seconds
  }

  async initializeSync(file) {
    try {
      // Check if file exists on server
      const exists = await this.checkFileExists(file);
      
      // Initialize sync status
      this.syncStatus.set(file.name, {
        status: exists ? 'synced' : 'pending',
        lastSync: exists ? Date.now() : null,
        conflicts: [],
        version: 1,
        localChanges: false
      });

      // Start sync interval if not already running
      if (!this.syncInterval) {
        this.startSyncInterval();
      }

      // Add offline sync listener
      window.addEventListener('online', () => this.handleOnline());
      window.addEventListener('offline', () => this.handleOffline());
    } catch (error) {
      console.error('Error initializing sync:', error);
      throw error;
    }
  }

  async checkFileExists(file) {
    try {
      const response = await fetch(`/api/files/${file.name}/exists`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });
      return response.ok;
    } catch (error) {
      console.error('Error checking file existence:', error);
      if (error.message.includes('NetworkError')) {
        this.isOnline = false;
        return false;
      }
      return false;
    }
  }

  async syncFile(file) {
    try {
      // Get current status
      const status = this.syncStatus.get(file.name);
      if (!status) {
        throw new Error('File not initialized for sync');
      }

      // Check if offline
      if (!this.isOnline) {
        // Queue for offline sync
        this.queueOfflineSync(file);
        return;
      }

      // Check for conflicts
      const hasConflicts = await this.checkForConflicts(file);
      if (hasConflicts) {
        status.conflicts.push({
          type: 'conflict',
          timestamp: Date.now(),
          status: 'pending',
          version: status.version
        });
        return;
      }

      // Generate checksum
      const checksum = await this.generateChecksum(file);

      // Upload file
      await this.uploadFile(file, checksum);

      // Update status
      this.syncStatus.set(file.name, {
        ...status,
        status: 'synced',
        lastSync: Date.now(),
        conflicts: [],
        version: status.version + 1,
        localChanges: false
      });

      // Add to history
      this.addToHistory({
        file: file.name,
        action: 'sync',
        timestamp: Date.now(),
        version: status.version + 1
      });

      // Clear offline queue if any
      this.offlineQueue.delete(file.name);

    } catch (error) {
      console.error('Error syncing file:', error);
      
      // Handle retry logic
      if (this.syncRetryCount < this.maxRetries) {
        this.syncRetryCount++;
        setTimeout(() => this.syncFile(file), this.retryDelay);
        return;
      }

      this.syncStatus.set(file.name, {
        status: 'error',
        lastSync: null,
        conflicts: [],
        version: status.version
      });
      throw error;
    }
  }

  async checkForConflicts(file) {
    try {
      const response = await fetch(`/api/files/${file.name}/conflicts`);
      if (!response.ok) return false;
      
      const conflicts = await response.json();
      if (conflicts.length > 0) {
        this.conflicts.set(file.name, conflicts);
        return true;
      }
      return false;
    } catch (error) {
      console.error('Error checking conflicts:', error);
      return true;
    }
  }

  async resolveConflict(file, action) {
    try {
      const response = await fetch(`/api/files/${file.name}/conflicts/resolve`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify({ 
          action,
          version: this.syncStatus.get(file.name)?.version 
        }),
      });

      if (!response.ok) throw new Error('Failed to resolve conflict');

      const data = await response.json();
      
      // Update status
      const status = this.syncStatus.get(file.name);
      if (status) {
        this.syncStatus.set(file.name, {
          ...status,
          status: 'synced',
          lastSync: Date.now(),
          conflicts: [],
          version: data.version || status.version + 1
        });
      }

      // Remove from conflicts
      this.conflicts.delete(file.name);

      // Clear offline queue
      this.offlineQueue.delete(file.name);

      // Add to history
      this.addToHistory({
        file: file.name,
        action: 'conflict_resolved',
        timestamp: Date.now(),
        version: data.version || status.version + 1
      });

    } catch (error) {
      console.error('Error resolving conflict:', error);
      throw error;
    }
  }

  queueOfflineSync(file) {
    const status = this.syncStatus.get(file.name);
    if (!status) return;

    // Add to offline queue
    this.offlineQueue.set(file.name, {
      file: file,
      status: status,
      timestamp: Date.now(),
      attempts: 0
    });

    // Update status
    this.syncStatus.set(file.name, {
      ...status,
      status: 'offline',
      localChanges: true
    });

    // Try to sync again when online
    if (!this.syncInterval) {
      this.startSyncInterval();
    }
  }

  async handleOnline() {
    this.isOnline = true;
    this.syncRetryCount = 0;
    
    // Process offline queue
    const queueItems = Array.from(this.offlineQueue.entries());
    for (const [fileName, item] of queueItems) {
      try {
        await this.syncFile(item.file);
      } catch (error) {
        console.error(`Error syncing ${fileName} after coming online:`, error);
        // Keep in queue for next attempt
      }
    }
  }

  handleOffline() {
    this.isOnline = false;
    console.log('Network is offline. Files will be queued for sync.');
  }

  async checkForUpdates() {
    try {
      const response = await fetch('/api/files/sync/check', {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });

      if (!response.ok) return [];

      const updates = await response.json();
      return updates.map(update => ({
        ...update,
        timestamp: new Date(update.timestamp)
      }));
    } catch (error) {
      console.error('Error checking for updates:', error);
      return [];
    }
  }

  async applyUpdate(update) {
    try {
      const status = this.syncStatus.get(update.file);
      if (!status) return;

      // Check for conflicts
      if (status.version > update.version) {
        this.conflicts.set(update.file, {
          type: 'version_conflict',
          localVersion: status.version,
          serverVersion: update.version,
          timestamp: Date.now()
        });
        return;
      }

      // Apply update
      const response = await fetch(`/api/files/${update.file}/download`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });

      if (!response.ok) throw new Error('Failed to download update');

      const file = await response.blob();
      
      // Update status
      this.syncStatus.set(update.file, {
        ...status,
        status: 'synced',
        lastSync: Date.now(),
        version: update.version,
        localChanges: false
      });

      // Add to history
      this.addToHistory({
        file: update.file,
        action: 'update_applied',
        timestamp: Date.now(),
        version: update.version
      });

    } catch (error) {
      console.error('Error applying update:', error);
      throw error;
    }
  }

  async autoSync() {
    try {
      // Check for updates
      const updates = await this.checkForUpdates();
      
      // Apply updates
      for (const update of updates) {
        await this.applyUpdate(update);
      }

      // Sync pending files
      const pendingFiles = Array.from(this.syncStatus.entries())
        .filter(([_, status]) => status.status !== 'synced')
        .map(([name, _]) => name);

      for (const fileName of pendingFiles) {
        const file = this.offlineQueue.get(fileName)?.file;
        if (file) {
          await this.syncFile(file);
        }
      }

    } catch (error) {
      console.error('Error in auto sync:', error);
      // Schedule next attempt
      setTimeout(() => this.autoSync(), this.retryDelay);
    }
  }

  async generateChecksum(file) {
    const reader = new FileReader();
    const promise = new Promise((resolve, reject) => {
      reader.onload = () => resolve(reader.result);
      reader.onerror = reject;
    });
    reader.readAsArrayBuffer(file);
    const binary = await promise;

    // Generate checksum using SHA-256
    const hash = await crypto.subtle.digest('SHA-256', binary);
    return Array.from(new Uint8Array(hash))
      .map(byte => byte.toString(16).padStart(2, '0'))
      .join('');
  }

  async uploadFile(file, checksum) {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('checksum', checksum);

    try {
      const response = await fetch('/api/files/sync', {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) {
        throw new Error('Upload failed');
      }
    } catch (error) {
      console.error('Error uploading file:', error);
      throw error;
    }
  }

  startSyncInterval() {
    this.syncInterval = setInterval(() => {
      this.checkAllFiles();
    }, 30000); // Check every 30 seconds
  }

  async checkAllFiles() {
    try {
      const files = Array.from(this.syncStatus.keys());
      for (const file of files) {
        const status = this.syncStatus.get(file);
        if (status.status !== 'synced') {
          await this.syncFile(file);
        }
      }
    } catch (error) {
      console.error('Error checking files:', error);
    }
  }

  stopSyncInterval() {
    if (this.syncInterval) {
      clearInterval(this.syncInterval);
      this.syncInterval = null;
    }
  }

  addToHistory(event) {
    this.syncHistory.push(event);
    if (this.syncHistory.length > this.maxHistory) {
      this.syncHistory.shift();
    }
  }

  getSyncHistory(limit = 10) {
    return this.syncHistory
      .slice(-limit)
      .map(event => ({
        ...event,
        timestamp: new Date(event.timestamp).toLocaleString(),
      }));
  }

  getSyncStats() {
    const stats = {
      total: this.syncHistory.length,
      byAction: new Map(),
      byFile: new Map(),
    };

    this.syncHistory.forEach(event => {
      // Count by action
      const actionCount = stats.byAction.get(event.action) || 0;
      stats.byAction.set(event.action, actionCount + 1);

      // Count by file
      const fileCount = stats.byFile.get(event.file) || 0;
      stats.byFile.set(event.file, fileCount + 1);
    });

    return stats;
  }
}

export const fileSyncUtility = new FileSyncUtility();
