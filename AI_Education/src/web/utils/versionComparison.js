class VersionComparator {
  constructor() {
    this.comparisons = new Map();
    this.maxHistory = 50;
  }

  async compareVersions(version1, version2) {
    try {
      // Get file contents for both versions
      const [file1, file2] = await Promise.all([
        this.getFileContent(version1),
        this.getFileContent(version2),
      ]);

      // Compare file sizes
      const sizeDiff = Math.abs(file1.size - file2.size);

      // Compare timestamps
      const timeDiff = Math.abs(
        new Date(version1.timestamp) - new Date(version2.timestamp)
      );

      // Compare metadata
      const metadataDiff = this.compareMetadata(
        version1.metadata,
        version2.metadata
      );

      // Generate diff
      const diff = this.generateDiff(file1, file2);

      // Create comparison result
      const comparison = {
        versions: [version1.versionNumber, version2.versionNumber],
        sizeDifference: sizeDiff,
        timeDifference: timeDiff,
        metadataDifferences: metadataDiff,
        fileDifferences: diff,
        timestamp: Date.now(),
      };

      // Add to history
      this.addToHistory(comparison);

      return comparison;
    } catch (error) {
      console.error('Error comparing versions:', error);
      throw error;
    }
  }

  async getFileContent(version) {
    try {
      const response = await fetch(`/api/files/${version.fileId}/versions/${version.versionNumber}`);
      if (!response.ok) throw new Error('Failed to get file content');
      return await response.json();
    } catch (error) {
      console.error('Error getting file content:', error);
      throw error;
    }
  }

  compareMetadata(meta1, meta2) {
    const differences = {};
    
    // Get all keys from both metadata objects
    const allKeys = new Set([
      ...Object.keys(meta1 || {}),
      ...Object.keys(meta2 || {}),
    ]);

    // Compare each key
    allKeys.forEach(key => {
      const value1 = meta1?.[key];
      const value2 = meta2?.[key];
      
      if (value1 !== value2) {
        differences[key] = {
          old: value1,
          new: value2,
        };
      }
    });

    return differences;
  }

  generateDiff(file1, file2) {
    // Convert files to text for comparison
    const text1 = new TextDecoder().decode(new Uint8Array(file1.content));
    const text2 = new TextDecoder().decode(new Uint8Array(file2.content));

    // Split into lines
    const lines1 = text1.split('\n');
    const lines2 = text2.split('\n');

    // Generate line-by-line diff
    const diff = [];
    for (let i = 0; i < Math.max(lines1.length, lines2.length); i++) {
      const line1 = lines1[i] || '';
      const line2 = lines2[i] || '';

      if (line1 !== line2) {
        diff.push({
          lineNumber: i + 1,
          old: line1,
          new: line2,
        });
      }
    }

    return diff;
  }

  addToHistory(comparison) {
    // Add to history
    this.comparisons.set(comparison.timestamp, comparison);

    // Remove oldest entries if history exceeds max
    if (this.comparisons.size > this.maxHistory) {
      const oldestKey = Array.from(this.comparisons.keys()).sort()[0];
      this.comparisons.delete(oldestKey);
    }
  }

  getRecentComparisons(limit = 10) {
    return Array.from(this.comparisons.values())
      .sort((a, b) => b.timestamp - a.timestamp)
      .slice(0, limit);
  }
}

export const versionComparator = new VersionComparator();
