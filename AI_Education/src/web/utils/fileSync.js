class FileSyncManager {
  constructor() {
    this.syncStatus = new Map();
    this.syncQueue = [];
    this.isSyncing = false;
    this.maxRetries = 3;
  }

  async syncFile(file, metadata) {
    try {
      // Check if file is already in sync queue
      const existingIndex = this.syncQueue.findIndex(
        item => item.file.name === file.name
      );

      if (existingIndex !== -1) {
        // Update existing entry
        this.syncQueue[existingIndex] = { file, metadata };
        return;
      }

      // Add to sync queue
      this.syncQueue.push({ file, metadata });

      // Start sync if not already syncing
      if (!this.isSyncing) {
        await this.processSyncQueue();
      }
    } catch (error) {
      console.error('Error syncing file:', error);
      throw error;
    }
  }

  async processSyncQueue() {
    this.isSyncing = true;

    while (this.syncQueue.length > 0) {
      const { file, metadata } = this.syncQueue[0];
      
      try {
        // Update sync status
        this.syncStatus.set(file.name, 'syncing');

        // Generate checksum
        const checksum = await this.generateChecksum(file);

        // Check if file exists on server
        const exists = await this.checkFileExists(file.name);

        if (exists) {
          // Compare checksums
          const serverChecksum = await this.getServerChecksum(file.name);
          if (checksum === serverChecksum) {
            this.syncStatus.set(file.name, 'synced');
            this.syncQueue.shift();
            continue;
          }
        }

        // Upload file
        await this.uploadFile(file, metadata);
        
        // Update sync status
        this.syncStatus.set(file.name, 'synced');
      } catch (error) {
        console.error(`Error processing ${file.name}:`, error);
        
        // Retry logic
        const retries = this.syncStatus.get(file.name)?.retries || 0;
        if (retries < this.maxRetries) {
          this.syncStatus.set(file.name, {
            status: 'error',
            retries: retries + 1,
          });
          // Retry after delay
          await new Promise(resolve => setTimeout(resolve, 5000));
        } else {
          this.syncStatus.set(file.name, 'error');
        }
      }

      // Remove processed file
      this.syncQueue.shift();
    }

    this.isSyncing = false;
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

  async checkFileExists(filename) {
    try {
      const response = await fetch(`/api/files/${filename}/exists`);
      return response.ok;
    } catch (error) {
      console.error('Error checking file existence:', error);
      return false;
    }
  }

  async getServerChecksum(filename) {
    try {
      const response = await fetch(`/api/files/${filename}/checksum`);
      if (!response.ok) throw new Error('Failed to get checksum');
      return await response.text();
    } catch (error) {
      console.error('Error getting server checksum:', error);
      throw error;
    }
  }

  async uploadFile(file, metadata) {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('metadata', JSON.stringify(metadata));

    try {
      const response = await fetch('/api/files/upload', {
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

  getSyncStatus(filename) {
    return this.syncStatus.get(filename) || 'pending';
  }

  clearSyncStatus(filename) {
    this.syncStatus.delete(filename);
  }
}

export const fileSyncManager = new FileSyncManager();
