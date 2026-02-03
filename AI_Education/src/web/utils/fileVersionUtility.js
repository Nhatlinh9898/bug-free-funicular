class FileVersionUtility {
  constructor() {
    this.versionHistory = new Map();
    this.currentVersions = new Map();
    this.maxVersions = 100;
    this.cleanupInterval = null;
    this.versionStats = {
      total: 0,
      byFile: new Map(),
      byUser: new Map()
    };
  }

  async initialize() {
    try {
      await this.loadVersionHistory();
      await this.loadVersionStats();
      this.startCleanup();
      return true;
    } catch (error) {
      console.error('Error initializing version utility:', error);
      throw error;
    }
  }

  async createVersion(file, user, metadata = {}) {
    try {
      const versionId = this.generateVersionId();
      const timestamp = Date.now();
      
      // Get current version
      const currentVersion = this.currentVersions.get(file.name);
      const versionNumber = currentVersion ? currentVersion.version + 1 : 1;

      // Create version object
      const version = {
        id: versionId,
        fileId: file.name,
        version: versionNumber,
        timestamp,
        user,
        metadata,
        status: 'active',
        size: file.size,
        checksum: await this.generateChecksum(file)
      };

      // Add to version history
      if (!this.versionHistory.has(file.name)) {
        this.versionHistory.set(file.name, []);
      }
      this.versionHistory.get(file.name).push(version);

      // Update current version
      this.currentVersions.set(file.name, version);

      // Update stats
      this.updateVersionStats(version);

      // Store version
      await this.storeVersion(version, file);

      return version;
    } catch (error) {
      console.error('Error creating version:', error);
      throw error;
    }
  }

  async restoreVersion(fileId, versionNumber) {
    try {
      const versions = this.versionHistory.get(fileId);
      if (!versions) {
        throw new Error('File not found in version history');
      }

      const version = versions.find(v => v.version === versionNumber);
      if (!version) {
        throw new Error('Version not found');
      }

      // Update current version
      this.currentVersions.set(fileId, {
        ...version,
        status: 'restored'
      });

      // Create restore version
      const restoreVersion = await this.createVersion(
        version,
        version.user,
        {
          type: 'restore',
          originalVersion: versionNumber
        }
      );

      // Update version history
      versions.forEach(v => {
        if (v.version > versionNumber) {
          v.status = 'inactive';
        }
      });

      return restoreVersion;
    } catch (error) {
      console.error('Error restoring version:', error);
      throw error;
    }
  }

  async compareVersions(fileId, versionA, versionB) {
    try {
      const versions = this.versionHistory.get(fileId);
      if (!versions) {
        throw new Error('File not found in version history');
      }

      const versionAObj = versions.find(v => v.version === versionA);
      const versionBObj = versions.find(v => v.version === versionB);

      if (!versionAObj || !versionBObj) {
        throw new Error('One or both versions not found');
      }

      // Compare checksums
      const areEqual = versionAObj.checksum === versionBObj.checksum;

      // Generate diff if not equal
      const diff = areEqual ? null : await this.generateDiff(
        versionAObj,
        versionBObj
      );

      return {
        areEqual,
        diff,
        versionA: versionAObj,
        versionB: versionBObj
      };
    } catch (error) {
      console.error('Error comparing versions:', error);
      throw error;
    }
  }

  async generateDiff(versionA, versionB) {
    try {
      // Implementation depends on file type
      const type = versionA.fileId.split('.').pop().toLowerCase();

      switch (type) {
        case 'txt':
        case 'md':
          return await this.generateTextDiff(versionA, versionB);
        case 'json':
          return await this.generateJsonDiff(versionA, versionB);
        case 'xml':
          return await this.generateXmlDiff(versionA, versionB);
        default:
          return await this.generateBinaryDiff(versionA, versionB);
      }
    } catch (error) {
      console.error('Error generating diff:', error);
      throw error;
    }
  }

  async generateTextDiff(versionA, versionB) {
    try {
      const contentA = await this.getFileContent(versionA);
      const contentB = await this.getFileContent(versionB);

      // Use a diff library (e.g., diff-match-patch)
      const dmp = new diff_match_patch();
      const diff = dmp.diff_main(contentA, contentB);
      dmp.diff_cleanupSemantic(diff);

      return {
        type: 'text',
        diff,
        summary: this.generateDiffSummary(diff)
      };
    } catch (error) {
      console.error('Error generating text diff:', error);
      throw error;
    }
  }

  async generateJsonDiff(versionA, versionB) {
    try {
      const contentA = await this.getFileContent(versionA);
      const contentB = await this.getFileContent(versionB);

      const objA = JSON.parse(contentA);
      const objB = JSON.parse(contentB);

      // Use a JSON diff library (e.g., deep-diff)
      const diff = deepDiff(objA, objB);

      return {
        type: 'json',
        diff,
        summary: this.generateDiffSummary(diff)
      };
    } catch (error) {
      console.error('Error generating JSON diff:', error);
      throw error;
    }
  }

  async generateXmlDiff(versionA, versionB) {
    try {
      const contentA = await this.getFileContent(versionA);
      const contentB = await this.getFileContent(versionB);

      // Use an XML diff library (e.g., xml2js)
      const parser = new xml2js.Parser();
      const objA = await parser.parseStringPromise(contentA);
      const objB = await parser.parseStringPromise(contentB);

      const diff = deepDiff(objA, objB);

      return {
        type: 'xml',
        diff,
        summary: this.generateDiffSummary(diff)
      };
    } catch (error) {
      console.error('Error generating XML diff:', error);
      throw error;
    }
  }

  async generateBinaryDiff(versionA, versionB) {
    try {
      const contentA = await this.getFileContent(versionA);
      const contentB = await this.getFileContent(versionB);

      // Compare binary content
      const areEqual = contentA === contentB;

      return {
        type: 'binary',
        equal: areEqual,
        summary: {
          size: {
            a: contentA.length,
            b: contentB.length
          },
          checksum: {
            a: versionA.checksum,
            b: versionB.checksum
          }
        }
      };
    } catch (error) {
      console.error('Error generating binary diff:', error);
      throw error;
    }
  }

  generateDiffSummary(diff) {
    const changes = {
      added: 0,
      removed: 0,
      modified: 0
    };

    diff.forEach(part => {
      if (part[0] === 1) changes.added++;
      if (part[0] === -1) changes.removed++;
      if (part[0] === 0) changes.modified++;
    });

    return {
      totalChanges: changes.added + changes.removed + changes.modified,
      additions: changes.added,
      deletions: changes.removed,
      modifications: changes.modified
    };
  }

  async getFileContent(version) {
    try {
      const response = await fetch(`/api/files/versions/${version.id}/content`);
      if (!response.ok) throw new Error('Failed to get file content');
      return await response.text();
    } catch (error) {
      console.error('Error getting file content:', error);
      throw error;
    }
  }

  async storeVersion(version, file) {
    try {
      const formData = new FormData();
      formData.append('version', JSON.stringify(version));
      formData.append('file', file);

      const response = await fetch('/api/files/versions', {
        method: 'POST',
        body: formData
      });

      if (!response.ok) throw new Error('Failed to store version');
    } catch (error) {
      console.error('Error storing version:', error);
      throw error;
    }
  }

  async loadVersionHistory() {
    try {
      const response = await fetch('/api/files/versions/history');
      if (!response.ok) throw new Error('Failed to load version history');
      
      const history = await response.json();
      history.forEach(file => {
        this.versionHistory.set(file.name, file.versions);
      });
    } catch (error) {
      console.error('Error loading version history:', error);
      throw error;
    }
  }

  async loadVersionStats() {
    try {
      const response = await fetch('/api/files/versions/stats');
      if (!response.ok) throw new Error('Failed to load version stats');
      
      const stats = await response.json();
      this.versionStats = stats;
    } catch (error) {
      console.error('Error loading version stats:', error);
      throw error;
    }
  }

  updateVersionStats(version) {
    this.versionStats.total++;

    // Update by file
    const fileCount = this.versionStats.byFile.get(version.fileId) || 0;
    this.versionStats.byFile.set(version.fileId, fileCount + 1);

    // Update by user
    const userCount = this.versionStats.byUser.get(version.user) || 0;
    this.versionStats.byUser.set(version.user, userCount + 1);

    this.saveVersionStats();
  }

  async saveVersionStats() {
    try {
      await fetch('/api/files/versions/stats', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(this.versionStats)
      });
    } catch (error) {
      console.error('Error saving version stats:', error);
      throw error;
    }
  }

  startCleanup() {
    if (this.cleanupInterval) return;

    this.cleanupInterval = setInterval(async () => {
      await this.cleanupVersions();
    }, 24 * 60 * 60 * 1000); // Daily cleanup
  }

  async cleanupVersions() {
    try {
      // Get all versions
      const allVersions = Array.from(this.versionHistory.entries())
        .flatMap(([_, versions]) => versions);

      // Sort by timestamp
      allVersions.sort((a, b) => b.timestamp - a.timestamp);

      // Keep only max versions per file
      const versionsByFile = new Map();
      allVersions.forEach(version => {
        const versions = versionsByFile.get(version.fileId) || [];
        if (versions.length < this.maxVersions) {
          versions.push(version);
        }
        versionsByFile.set(version.fileId, versions);
      });

      // Remove old versions
      for (const [fileId, versions] of versionsByFile.entries()) {
        const currentVersions = this.versionHistory.get(fileId);
        if (currentVersions) {
          const toKeep = versions.map(v => v.id);
          const toRemove = currentVersions
            .filter(v => !toKeep.includes(v.id))
            .map(v => v.id);

          if (toRemove.length > 0) {
            await this.deleteVersions(toRemove);
          }
        }
      }
    } catch (error) {
      console.error('Error cleaning up versions:', error);
      throw error;
    }
  }

  async deleteVersions(versionIds) {
    try {
      const response = await fetch('/api/files/versions/batch-delete', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ versionIds })
      });

      if (!response.ok) throw new Error('Failed to delete versions');
    } catch (error) {
      console.error('Error deleting versions:', error);
      throw error;
    }
  }

  generateVersionId() {
    return 'version_' + Date.now().toString(36) + Math.random().toString(36).substring(2);
  }

  async generateChecksum(file) {
    const reader = new FileReader();
    const promise = new Promise((resolve, reject) => {
      reader.onload = () => resolve(reader.result);
      reader.onerror = reject;
    });
    reader.readAsArrayBuffer(file);
    const binary = await promise;

    const hash = await crypto.subtle.digest('SHA-256', binary);
    return Array.from(new Uint8Array(hash))
      .map(byte => byte.toString(16).padStart(2, '0'))
      .join('');
  }
}

export const fileVersionUtility = new FileVersionUtility();
