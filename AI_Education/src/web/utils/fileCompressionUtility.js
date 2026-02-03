import JSZip from 'jszip';
import { Tar } from 'tar';
import { Rar } from 'rar';
import { Gzip } from 'gzip';
import { Bzip2 } from 'bzip2';
import { LZMA } from 'lzma';
import { LZ4 } from 'lz4';
import { Zstd } from 'zstd';
import { SevenZip } from '7zip';
import crypto from 'crypto';
import fs from 'fs/promises';
import path from 'path';

export class FileCompressionUtility {
  constructor() {
    this.compressionHistory = new Map();
    this.compressionStats = {
      total: 0,
      byFormat: new Map(),
      byUser: new Map(),
      byFeature: new Map()
    };
    this.supportedFormats = {
      zip: {
        extensions: ['zip'],
        compression: 'deflate',
        compressionLevel: 9,
        maxFiles: 1000,
        features: {
          password: true,
          encryption: true,
          split: true,
          selfExtracting: true
        }
      },
      tar: {
        extensions: ['tar', 'tar.gz', 'tgz'],
        compression: 'gzip',
        compressionLevel: 9,
        maxFiles: 1000,
        features: {
          password: false,
          encryption: false,
          split: true,
          selfExtracting: false
        }
      },
      rar: {
        extensions: ['rar'],
        compression: 'rar',
        compressionLevel: 5,
        maxFiles: 500,
        features: {
          password: true,
          encryption: true,
          split: true,
          selfExtracting: true
        }
      },
      gzip: {
        extensions: ['gz'],
        compression: 'gzip',
        compressionLevel: 9,
        maxFiles: 1,
        features: {
          password: false,
          encryption: false,
          split: false,
          selfExtracting: false
        }
      },
      bzip2: {
        extensions: ['bz2'],
        compression: 'bzip2',
        compressionLevel: 9,
        maxFiles: 1,
        features: {
          password: false,
          encryption: false,
          split: false,
          selfExtracting: false
        }
      },
      lzma: {
        extensions: ['lzma'],
        compression: 'lzma',
        compressionLevel: 9,
        maxFiles: 1,
        features: {
          password: false,
          encryption: false,
          split: false,
          selfExtracting: false
        }
      },
      lz4: {
        extensions: ['lz4'],
        compression: 'lz4',
        compressionLevel: 16,
        maxFiles: 1,
        features: {
          password: false,
          encryption: false,
          split: false,
          selfExtracting: false
        }
      },
      zstd: {
        extensions: ['zst', 'zstd'],
        compression: 'zstd',
        compressionLevel: 22,
        maxFiles: 1,
        features: {
          password: false,
          encryption: false,
          split: false,
          selfExtracting: false
        }
      },
      sevenz: {
        extensions: ['7z'],
        compression: '7z',
        compressionLevel: 9,
        maxFiles: 1000,
        features: {
          password: true,
          encryption: true,
          split: true,
          selfExtracting: true
        }
      }
    };
    this.initialize();
  }

  async initialize() {
    try {
      await this.initializeLibraries();
      await this.loadCompressionHistory();
      await this.loadCompressionStats();
      return true;
    } catch (error) {
      console.error('Error initializing:', error);
      throw error;
    }
  }

  initializeLibraries() {
    // Initialize compression libraries
    JSZip.loadAsync = async (data) => {
      return new Promise((resolve, reject) => {
        JSZip.loadAsync(data)
          .then(resolve)
          .catch(reject);
      });
    };
    
    Tar.prototype.addFile = function(name, data) {
      this.append(name, data);
    };
    
    Rar.prototype.addFile = function(name, data) {
      this.append(name, data);
    };
    
    return this;
  }

  async loadCompressionHistory() {
    try {
      const response = await fetch('/api/compression/history');
      if (!response.ok) throw new Error('Failed to load compression history');
      
      const history = await response.json();
      history.forEach(item => {
        this.compressionHistory.set(item.id, item);
      });
      Tar.prototype.addFile = function(name, data) {
        this.append(name, data);
      };
      
      Rar.prototype.addFile = function(name, data) {
        this.append(name, data);
      };
      
      return this;
    } catch (error) {
      console.error('Failed to initialize libraries:', error);
      throw error;
    }
  }

  static getSupportedFormats() {
    return Object.keys(FileCompressionUtility.prototype.supportedFormats);
  }

  static getFormatInfo(format) {
    return FileCompressionUtility.prototype.supportedFormats[format] || null;
  }

  static validateOptions(format, options) {
    const formatInfo = FileCompressionUtility.getFormatInfo(format);
    if (!formatInfo) {
      throw new Error(`Unsupported format: ${format}`);
    }

    // Validate compression level
    if (options.compressionLevel > formatInfo.compressionLevel) {
      options.compressionLevel = formatInfo.compressionLevel;
    }

    // Validate features
    if (options.password && !formatInfo.features.password) {
      throw new Error(`Password protection not supported for ${format}`);
    }

    if (options.split && !formatInfo.features.split) {
      throw new Error(`File splitting not supported for ${format}`);
    }

    if (options.selfExtracting && !formatInfo.features.selfExtracting) {
      throw new Error(`Self-extracting not supported for ${format}`);
    }

    return options;
  }

  async compressToZip(files, options = {}) {
    try {
      // Validate input
      if (!Array.isArray(files) || files.length === 0) {
        throw new Error('No files provided for compression');
      }

      // Create zip instance
      const zip = new JSZip();
      
      // Add files to zip
      for (const file of files) {
        if (!file.name) {
          throw new Error('Missing file name');
        }
        zip.file(file.name, file);
      }
      
      // Generate zip file
      const zipBuffer = await zip.generateAsync({
        type: 'nodebuffer',
        compression: 'DEFLATE',
        compressionOptions: {
          level: options.compressionLevel || 9
        }
      });
      
      // Create output file
      const timestamp = Date.now();
      const outputFileName = `archive_${timestamp}.zip`;
      const outputPath = path.join(process.env.TEMP || os.tmpdir(), outputFileName);
      
      // Write to file
      await fs.writeFile(outputPath, zipBuffer);
      
      return {
        file: outputPath,
        size: zipBuffer.length,
        format: 'zip'
      };
    } catch (error) {
      console.error('Error compressing to ZIP:', error);
      throw error;
    }
  }

  async compressToTar(files, options) {
    try {
      // Validate input
      if (!Array.isArray(files) || files.length === 0) {
        throw new Error('No files provided for compression');
      }

      const tar = new Tar();
      
      // Add files to tar
      for (const file of files) {
        if (!file.name) {
          throw new Error('Missing file name');
        }
        tar.append(file.name, file);
      }
      
      // Generate tar file
      const tarBuffer = await new Promise((resolve, reject) => {
        tar.finalize((err, buffer) => {
          if (err) reject(err);
          else resolve(buffer);
        });
      });
      
      // Create output file
      const timestamp = Date.now();
      const outputFileName = `archive_${timestamp}.tar`;
      const outputPath = path.join(process.env.TEMP || os.tmpdir(), outputFileName);
      
      // Write to file
      await fs.writeFile(outputPath, tarBuffer);
      
      return {
        file: outputPath,
        size: tarBuffer.length,
        format: 'tar'
      };
    } catch (error) {
      console.error('Error compressing to TAR:', error);
      throw error;
    }
  }
}

// Export the utility instance
export const fileCompressionUtility = new FileCompressionUtility();
export default fileCompressionUtility;
