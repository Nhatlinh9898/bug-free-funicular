class CollaborationManager {
  constructor() {
    this.collaborators = new Map();
    this.activeSessions = new Map();
    this.fileLocks = new Map();
    this.activityHistory = [];
    this.maxHistory = 100;
  }

  async addCollaborator(fileId, username) {
    try {
      // Check if file exists
      const file = await this.getFile(fileId);
      if (!file) throw new Error('File not found');

      // Add collaborator
      const collaborators = file.metadata.collaborators || [];
      if (!collaborators.includes(username)) {
        collaborators.push(username);
      }

      // Update file metadata
      await this.updateFileMetadata(fileId, {
        collaborators,
      });

      // Notify other collaborators
      this.notifyCollaborators(fileId, {
        type: 'collaborator_added',
        username,
      });

      return true;
    } catch (error) {
      console.error('Error adding collaborator:', error);
      throw error;
    }
  }

  async removeCollaborator(fileId, username) {
    try {
      // Check if file exists
      const file = await this.getFile(fileId);
      if (!file) throw new Error('File not found');

      // Remove collaborator
      const collaborators = file.metadata.collaborators || [];
      const index = collaborators.indexOf(username);
      if (index !== -1) {
        collaborators.splice(index, 1);
      }

      // Update file metadata
      await this.updateFileMetadata(fileId, {
        collaborators,
      });

      // Notify other collaborators
      this.notifyCollaborators(fileId, {
        type: 'collaborator_removed',
        username,
      });

      return true;
    } catch (error) {
      console.error('Error removing collaborator:', error);
      throw error;
    }
  }

  async lockFile(fileId, username) {
    try {
      // Check if file is already locked
      if (this.fileLocks.has(fileId)) {
        const lock = this.fileLocks.get(fileId);
        if (lock.username !== username) {
          throw new Error('File is locked by another user');
        }
        return;
      }

      // Lock file
      this.fileLocks.set(fileId, {
        username,
        timestamp: Date.now(),
      });

      // Notify other collaborators
      this.notifyCollaborators(fileId, {
        type: 'file_locked',
        username,
      });

      return true;
    } catch (error) {
      console.error('Error locking file:', error);
      throw error;
    }
  }

  async unlockFile(fileId, username) {
    try {
      // Check if file is locked by this user
      const lock = this.fileLocks.get(fileId);
      if (!lock || lock.username !== username) {
        throw new Error('File is not locked by this user');
      }

      // Unlock file
      this.fileLocks.delete(fileId);

      // Notify other collaborators
      this.notifyCollaborators(fileId, {
        type: 'file_unlocked',
        username,
      });

      return true;
    } catch (error) {
      console.error('Error unlocking file:', error);
      throw error;
    }
  }

  async getFile(fileId) {
    try {
      const response = await fetch(`/api/files/${fileId}`);
      if (!response.ok) throw new Error('Failed to get file');
      return await response.json();
    } catch (error) {
      console.error('Error getting file:', error);
      throw error;
    }
  }

  async updateFileMetadata(fileId, metadata) {
    try {
      const response = await fetch(`/api/files/${fileId}/metadata`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(metadata),
      });

      if (!response.ok) throw new Error('Failed to update metadata');
      return await response.json();
    } catch (error) {
      console.error('Error updating metadata:', error);
      throw error;
    }
  }

  notifyCollaborators(fileId, event) {
    // Get all collaborators for this file
    const file = this.collaborators.get(fileId);
    if (!file) return;

    // Send notification to each collaborator
    file.collaborators.forEach(username => {
      // Send WebSocket message or use other notification mechanism
      // This is a placeholder for actual implementation
      console.log('Notifying:', username, event);
    });

    // Add to activity history
    this.addToHistory({
      fileId,
      username: event.username,
      type: event.type,
      timestamp: Date.now(),
    });
  }

  addToHistory(event) {
    this.activityHistory.push(event);
    if (this.activityHistory.length > this.maxHistory) {
      this.activityHistory.shift();
    }
  }

  getRecentActivity(fileId) {
    return this.activityHistory
      .filter(event => event.fileId === fileId)
      .sort((a, b) => b.timestamp - a.timestamp);
  }
}

export const collaborationManager = new CollaborationManager();
