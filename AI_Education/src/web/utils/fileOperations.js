import JSZip from 'jszip';
import * as pdfMake from 'pdfmake/build/pdfmake';
import * as pdfFonts from 'pdfmake/build/vfs_fonts';

pdfMake.vfs = pdfFonts.pdfMake.vfs;

export const shareFiles = async (files) => {
  try {
    const zip = new JSZip();
    files.forEach(file => zip.file(file.name, file));
    const content = await zip.generateAsync({ type: 'blob' });
    
    // Create a temporary URL for sharing
    const url = URL.createObjectURL(content);
    return url;
  } catch (error) {
    throw new Error(`Error sharing files: ${error.message}`);
  }
};

export const compressFiles = async (files) => {
  try {
    const zip = new JSZip();
    files.forEach(file => zip.file(file.name, file));
    const content = await zip.generateAsync({
      type: 'blob',
      compression: 'DEFLATE',
      compressionOptions: {
        level: 9,
      },
    });
    
    const compressedFile = new File([content], 'compressed_files.zip', {
      type: 'application/zip',
    });
    
    return compressedFile;
  } catch (error) {
    throw new Error(`Error compressing files: ${error.message}`);
  }
};

export const convertToPdf = async (files) => {
  try {
    const convertedFiles = [];
    
    for (const file of files) {
      const pdfDoc = {
        content: [
          {
            text: file.name,
            style: 'header',
          },
          {
            text: `Converted from ${file.type}`,
            style: 'subheader',
          },
          {
            text: 'File content:',
            style: 'content',
          },
        ],
        styles: {
          header: {
            fontSize: 18,
            bold: true,
            margin: [0, 0, 0, 10],
          },
          subheader: {
            fontSize: 14,
            margin: [0, 0, 0, 10],
          },
          content: {
            margin: [0, 0, 0, 10],
          },
        },
      };
      
      const pdf = pdfMake.createPdf(pdfDoc);
      const blob = await new Promise((resolve) => {
        pdf.getBlob(blob => resolve(blob));
      });
      
      const convertedFile = new File([blob], `${file.name}.pdf`, {
        type: 'application/pdf',
      });
      convertedFiles.push(convertedFile);
    }
    
    return convertedFiles;
  } catch (error) {
    throw new Error(`Error converting to PDF: ${error.message}`);
  }
};

export const convertToImage = async (files, format = 'jpg') => {
  try {
    const convertedFiles = [];
    
    for (const file of files) {
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      
      const img = new Image();
      img.src = URL.createObjectURL(file);
      
      await new Promise((resolve) => {
        img.onload = () => {
          canvas.width = img.width;
          canvas.height = img.height;
          ctx.drawImage(img, 0, 0);
          resolve();
        };
      });
      
      const dataUrl = canvas.toDataURL(`image/${format}`);
      const blob = await new Promise((resolve) => {
        fetch(dataUrl).then(r => r.blob()).then(resolve);
      });
      
      const convertedFile = new File([blob], `${file.name}.${format}`, {
        type: `image/${format}`,
      });
      convertedFiles.push(convertedFile);
    }
    
    return convertedFiles;
  } catch (error) {
    throw new Error(`Error converting to image: ${error.message}`);
  }
};
