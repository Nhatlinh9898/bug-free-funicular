class FileManager {
  constructor() {
    this.files = new Map();
    this.maxSize = 1024 * 1024 * 100; // 100MB default
    this.allowedTypes = new Set([
      'image/jpeg',
      'image/png',
      'image/gif',
      'application/pdf',
      'text/plain',
      'application/json',
    ]);
  }

  addFile(file) {
    if (!this.validateFile(file)) {
      throw new Error('Invalid file');
    }

    this.files.set(file.name, file);
    return file;
  }

  removeFile(name) {
    return this.files.delete(name);
  }

  getFile(name) {
    return this.files.get(name);
  }

  getAllFiles() {
    return Array.from(this.files.values());
  }

  clearFiles() {
    this.files.clear();
  }

  validateFile(file) {
    if (file.size > this.maxSize) {
      return false;
    }

    if (!this.allowedTypes.has(file.type)) {
      return false;
    }

    return true;
  }

  getFileInfo(file) {
    return {
      name: file.name,
      size: file.size,
      type: file.type,
      lastModified: file.lastModified,
      isImage: file.type.startsWith('image'),
      isPdf: file.type === 'application/pdf',
      isText: file.type.startsWith('text'),
    };
  }

  getSupportedTypes() {
    return Array.from(this.allowedTypes);
  }

  setMaxSize(size) {
    this.maxSize = size;
  }

  addAllowedType(type) {
    this.allowedTypes.add(type);
  }

  removeAllowedType(type) {
    this.allowedTypes.delete(type);
  }
}

export const createFileManager = () => new FileManager();

// Create default instance
export const fileManager = createFileManager();
