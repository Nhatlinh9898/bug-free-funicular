import JSZip from 'jszip';
import pdfMake from 'pdfmake';
import * as XLSX from 'xlsx';

const supportedFormats = {
  convert: {
    'image/*': ['pdf', 'jpg', 'png'],
    'application/pdf': ['jpg', 'png'],
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['pdf', 'txt'],
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['pdf', 'csv'],
  },
  compress: {
    'image/*': ['zip', 'tar'],
    'application/pdf': ['zip', 'tar'],
    '*/*': ['zip', 'tar'],
  },
  extract: {
    'application/zip': true,
    'application/x-tar': true,
  },
  merge: {
    'application/pdf': true,
    'image/*': true,
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document': true,
  },
};

class FileConverter {
  constructor() {
    this.conversionHistory = [];
    this.maxHistory = 50;
  }

  async convertFile(file, targetFormat) {
    try {
      const type = file.type;
      const supported = supportedFormats.convert[type];
      if (!supported || !supported.includes(targetFormat)) {
        throw new Error('Conversion not supported');
      }

      let convertedFile;
      switch (targetFormat) {
        case 'pdf':
          convertedFile = await this.convertToPDF(file);
          break;
        case 'jpg':
          convertedFile = await this.convertToJPG(file);
          break;
        case 'png':
          convertedFile = await this.convertToPNG(file);
          break;
        case 'docx':
          convertedFile = await this.convertToDocx(file);
          break;
        case 'xlsx':
          convertedFile = await this.convertToXlsx(file);
          break;
        default:
          throw new Error('Unsupported format');
      }

      this.addToHistory({
        type: 'convert',
        source: file.name,
        target: targetFormat,
        timestamp: Date.now(),
      });

      return convertedFile;
    } catch (error) {
      console.error('Error converting file:', error);
      throw error;
    }
  }

  async compressFiles(files, level = 'normal') {
    try {
      const zip = new JSZip();
      
      // Add files to zip
      files.forEach(file => {
        zip.file(file.name, file);
      });

      // Set compression level
      const compression = {
        level: level === 'high' ? 'DEFLATE' : 'STORE',
      };

      // Generate zip file
      const content = await zip.generateAsync({
        type: 'blob',
        compression,
      });

      this.addToHistory({
        type: 'compress',
        files: files.map(f => f.name),
        level,
        timestamp: Date.now(),
      });

      return content;
    } catch (error) {
      console.error('Error compressing files:', error);
      throw error;
    }
  }

  async extractFile(file) {
    try {
      const zip = new JSZip();
      const content = await zip.loadAsync(file);
      const files = [];

      // Extract files
      for (const [name, file] of Object.entries(content.files)) {
        if (!file.dir) {
          const data = await file.async('blob');
          files.push({
            name,
            content: data,
          });
        }
      }

      this.addToHistory({
        type: 'extract',
        source: file.name,
        timestamp: Date.now(),
      });

      return files;
    } catch (error) {
      console.error('Error extracting file:', error);
      throw error;
    }
  }

  async mergeFiles(files) {
    try {
      const fileType = files[0].type;
      const supported = supportedFormats.merge[fileType];
      if (!supported) {
        throw new Error('Merge not supported for this file type');
      }

      let mergedFile;
      switch (fileType) {
        case 'application/pdf':
          mergedFile = await this.mergePDFs(files);
          break;
        case 'image/*':
          mergedFile = await this.mergeImages(files);
          break;
        case 'application/vnd.openxmlformats-officedocument.wordprocessingml.document':
          mergedFile = await this.mergeDocuments(files);
          break;
        default:
          throw new Error('Unsupported file type');
      }

      this.addToHistory({
        type: 'merge',
        files: files.map(f => f.name),
        timestamp: Date.now(),
      });

      return mergedFile;
    } catch (error) {
      console.error('Error merging files:', error);
      throw error;
    }
  }

  // Conversion helpers
  async convertToPDF(file) {
    if (file.type.startsWith('image/')) {
      const reader = new FileReader();
      const promise = new Promise((resolve, reject) => {
        reader.onload = () => resolve(reader.result);
        reader.onerror = reject;
      });
      reader.readAsDataURL(file);
      const dataUrl = await promise;

      const docDefinition = {
        content: [
          {
            image: dataUrl,
            width: 500,
          },
        ],
      };

      return pdfMake.createPdf(docDefinition).getBlob();
    } else if (file.type === 'application/vnd.openxmlformats-officedocument.wordprocessingml.document') {
      // Convert DOCX to PDF
      // Implementation depends on backend service
      throw new Error('DOCX to PDF conversion requires backend service');
    }
  }

  async convertToJPG(file) {
    if (file.type.startsWith('image/')) {
      const reader = new FileReader();
      const promise = new Promise((resolve, reject) => {
        reader.onload = () => resolve(reader.result);
        reader.onerror = reject;
      });
      reader.readAsDataURL(file);
      const dataUrl = await promise;

      // Implementation depends on image processing library
      throw new Error('Image conversion requires image processing library');
    }
  }

  async convertToPNG(file) {
    return this.convertToJPG(file);
  }

  async convertToDocx(file) {
    if (file.type === 'application/pdf') {
      // Convert PDF to DOCX
      // Implementation depends on backend service
      throw new Error('PDF to DOCX conversion requires backend service');
    }
  }

  async convertToXlsx(file) {
    if (file.type === 'application/pdf') {
      // Convert PDF to XLSX
      // Implementation depends on backend service
      throw new Error('PDF to XLSX conversion requires backend service');
    }
  }

  // Merge helpers
  async mergePDFs(files) {
    // Implementation depends on PDF processing library
    throw new Error('PDF merging requires PDF processing library');
  }

  async mergeImages(files) {
    // Implementation depends on image processing library
    throw new Error('Image merging requires image processing library');
  }

  async mergeDocuments(files) {
    // Implementation depends on document processing library
    throw new Error('Document merging requires document processing library');
  }

  // History management
  addToHistory(conversion) {
    this.conversionHistory.push(conversion);
    if (this.conversionHistory.length > this.maxHistory) {
      this.conversionHistory.shift();
    }
  }

  getRecentConversions(limit = 10) {
    return this.conversionHistory
      .slice(-limit)
      .map(conversion => ({
        ...conversion,
        timestamp: new Date(conversion.timestamp).toLocaleString(),
      }));
  }
}

export const fileConverter = new FileConverter();
