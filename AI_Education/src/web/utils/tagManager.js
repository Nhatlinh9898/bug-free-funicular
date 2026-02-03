class TagManager {
  constructor() {
    this.tags = new Map();
    this.taggedFiles = new Map();
    this.tagHistory = [];
    this.maxHistory = 50;
  }

  async createTag(tagName) {
    try {
      // Check if tag already exists
      if (this.tags.has(tagName)) {
        throw new Error('Tag already exists');
      }

      // Create tag
      const tag = {
        name: tagName,
        color: this.generateRandomColor(),
        createdAt: Date.now(),
        updatedAt: Date.now(),
      };

      this.tags.set(tagName, tag);
      this.addToHistory({
        type: 'create',
        tag: tagName,
        timestamp: Date.now(),
      });

      return tag;
    } catch (error) {
      console.error('Error creating tag:', error);
      throw error;
    }
  }

  async deleteTag(tagName) {
    try {
      // Check if tag exists
      if (!this.tags.has(tagName)) {
        throw new Error('Tag not found');
      }

      // Remove tag from files
      const files = this.taggedFiles.get(tagName) || [];
      for (const file of files) {
        await this.untagFile(file, tagName);
      }

      // Remove tag
      this.tags.delete(tagName);
      this.taggedFiles.delete(tagName);

      this.addToHistory({
        type: 'delete',
        tag: tagName,
        timestamp: Date.now(),
      });
    } catch (error) {
      console.error('Error deleting tag:', error);
      throw error;
    }
  }

  async tagFile(file, tagName) {
    try {
      // Check if tag exists
      if (!this.tags.has(tagName)) {
        throw new Error('Tag not found');
      }

      // Add tag to file
      const fileTags = file.metadata?.tags || [];
      if (!fileTags.includes(tagName)) {
        fileTags.push(tagName);
        await this.updateFileTags(file, fileTags);
      }

      // Update tag tracking
      const taggedFiles = this.taggedFiles.get(tagName) || new Set();
      taggedFiles.add(file.name);
      this.taggedFiles.set(tagName, taggedFiles);

      this.addToHistory({
        type: 'tag',
        file: file.name,
        tag: tagName,
        timestamp: Date.now(),
      });
    } catch (error) {
      console.error('Error tagging file:', error);
      throw error;
    }
  }

  async untagFile(file, tagName) {
    try {
      // Check if tag exists
      if (!this.tags.has(tagName)) {
        throw new Error('Tag not found');
      }

      // Remove tag from file
      const fileTags = file.metadata?.tags || [];
      const index = fileTags.indexOf(tagName);
      if (index !== -1) {
        fileTags.splice(index, 1);
        await this.updateFileTags(file, fileTags);
      }

      // Update tag tracking
      const taggedFiles = this.taggedFiles.get(tagName);
      if (taggedFiles) {
        taggedFiles.delete(file.name);
        if (taggedFiles.size === 0) {
          this.taggedFiles.delete(tagName);
        } else {
          this.taggedFiles.set(tagName, taggedFiles);
        }
      }

      this.addToHistory({
        type: 'untag',
        file: file.name,
        tag: tagName,
        timestamp: Date.now(),
      });
    } catch (error) {
      console.error('Error untagging file:', error);
      throw error;
    }
  }

  async updateFileTags(file, tags) {
    try {
      const response = await fetch(`/api/files/${file.name}/metadata`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ tags }),
      });

      if (!response.ok) throw new Error('Failed to update tags');
      return await response.json();
    } catch (error) {
      console.error('Error updating file tags:', error);
      throw error;
    }
  }

  getFilesByTag(tagName) {
    return this.taggedFiles.get(tagName) || new Set();
  }

  getTagsByFile(file) {
    return file.metadata?.tags || [];
  }

  getAllTags() {
    return Array.from(this.tags.values());
  }

  generateRandomColor() {
    const letters = '0123456789ABCDEF';
    let color = '#';
    for (let i = 0; i < 6; i++) {
      color += letters[Math.floor(Math.random() * 16)];
    }
    return color;
  }

  addToHistory(event) {
    this.tagHistory.push(event);
    if (this.tagHistory.length > this.maxHistory) {
      this.tagHistory.shift();
    }
  }

  getRecentEvents(limit = 10) {
    return this.tagHistory
      .slice(-limit)
      .map(event => ({
        ...event,
        timestamp: new Date(event.timestamp).toLocaleString(),
      }));
  }
}

export const tagManager = new TagManager();
