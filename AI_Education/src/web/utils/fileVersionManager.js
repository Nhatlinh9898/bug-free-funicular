class FileVersionManager {
  constructor() {
    this.versions = new Map();
    this.maxVersions = 50;
    this.autoSaveInterval = null;
    this.versionStats = {
      total: 0,
      byUser: new Map(),
      byFileType: new Map(),
    };
  }

  initializeAutoSave(file, interval = 30000) { // 30 seconds
    if (this.autoSaveInterval) {
      clearInterval(this.autoSaveInterval);
    }

    this.autoSaveInterval = setInterval(async () => {
      try {
        const currentVersion = await this.getCurrentVersion(file);
        if (currentVersion) {
          await this.createVersion(file, currentVersion.content);
        }
      } catch (error) {
        console.error('Error in auto save:', error);
      }
    }, interval);
  }

  async createVersion(file, content) {
    try {
      const version = {
        id: this.generateVersionId(),
        content,
        timestamp: Date.now(),
        metadata: {
          size: content.length,
          checksum: await this.generateChecksum(content),
        },
      };

      // Update versions
      const fileVersions = this.versions.get(file.name) || [];
      fileVersions.push(version);
      
      // Keep only max versions
      if (fileVersions.length > this.maxVersions) {
        fileVersions.shift();
      }

      this.versions.set(file.name, fileVersions);

      // Update statistics
      this.updateStats(file, version);

      return version;
    } catch (error) {
      console.error('Error creating version:', error);
      throw error;
    }
  }

  async getCurrentVersion(file) {
    const versions = this.versions.get(file.name);
    if (!versions || versions.length === 0) return null;
    return versions[versions.length - 1];
  }

  async getVersions(file, limit = 10) {
    const versions = this.versions.get(file.name) || [];
    return versions
      .slice(-limit)
      .map(version => ({
        ...version,
        timestamp: new Date(version.timestamp).toLocaleString(),
      }));
  }

  async revertToVersion(file, versionId) {
    try {
      const versions = this.versions.get(file.name);
      if (!versions) throw new Error('No versions found for file');

      const version = versions.find(v => v.id === versionId);
      if (!version) throw new Error('Version not found');

      // Create new version with reverted content
      await this.createVersion(file, version.content);

      return version;
    } catch (error) {
      console.error('Error reverting version:', error);
      throw error;
    }
  }

  async generateDiff(file, versionId1, versionId2) {
    try {
      const versions = this.versions.get(file.name);
      if (!versions) throw new Error('No versions found for file');

      const version1 = versions.find(v => v.id === versionId1);
      const version2 = versions.find(v => v.id === versionId2);

      if (!version1 || !version2) {
        throw new Error('One or both versions not found');
      }

      // Generate diff
      const diff = this.generateTextDiff(version1.content, version2.content);
      return {
        diff,
        version1,
        version2,
      };
    } catch (error) {
      console.error('Error generating diff:', error);
      throw error;
    }
  }

  generateTextDiff(text1, text2) {
    const lines1 = text1.split('\n');
    const lines2 = text2.split('\n');
    const diff = [];

    for (let i = 0; i < Math.max(lines1.length, lines2.length); i++) {
      const line1 = lines1[i] || '';
      const line2 = lines2[i] || '';

      if (line1 === line2) {
        diff.push({ type: 'unchanged', content: line1 });
      } else {
        diff.push({ type: 'removed', content: line1 });
        diff.push({ type: 'added', content: line2 });
      }
    }

    return diff;
  }

  generateVersionId() {
    return Math.random().toString(36).substring(2, 15) +
           Math.random().toString(36).substring(2, 15);
  }

  async generateChecksum(content) {
    const encoder = new TextEncoder();
    const data = encoder.encode(content);
    const hash = await crypto.subtle.digest('SHA-256', data);
    return Array.from(new Uint8Array(hash))
      .map(byte => byte.toString(16).padStart(2, '0'))
      .join('');
  }

  updateStats(file, version) {
    // Update total versions
    this.versionStats.total++;

    // Update by user
    const userCount = this.versionStats.byUser.get(file.metadata?.user) || 0;
    this.versionStats.byUser.set(file.metadata?.user, userCount + 1);

    // Update by file type
    const fileTypeCount = this.versionStats.byFileType.get(file.type) || 0;
    this.versionStats.byFileType.set(file.type, fileTypeCount + 1);
  }

  getStats() {
    return {
      totalVersions: this.versionStats.total,
      byUser: Object.fromEntries(this.versionStats.byUser),
      byFileType: Object.fromEntries(this.versionStats.byFileType),
      currentVersions: this.versions.size,
    };
  }

  clearVersions(file) {
    this.versions.delete(file.name);
  }

  clearAllVersions() {
    this.versions.clear();
    this.versionStats = {
      total: 0,
      byUser: new Map(),
      byFileType: new Map(),
    };
  }
}

export const fileVersionManager = new FileVersionManager();
