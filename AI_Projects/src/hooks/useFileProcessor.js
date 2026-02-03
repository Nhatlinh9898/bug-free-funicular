import { useCallback, useMemo } from 'react';
import { useFileValidator } from './useFileValidator';

export const useFileProcessor = (options = {}) => {
  const {
    maxSize = 1024 * 1024 * 5, // 5MB
    minSize = 0,
    allowedTypes = ['*/*'],
    maxFiles = 10,
    onProcess = () => {},
    onProgress = () => {},
    onError = () => {},
    onComplete = () => {}
  } = options;

  const { validateFiles } = useFileValidator({
    maxSize,
    minSize,
    allowedTypes,
    maxFiles
  });

  const processFile = useCallback(async (file, index, totalFiles) => {
    try {
      onProgress({
        file,
        index,
        totalFiles,
        status: 'processing',
        progress: 0
      });

      // Simulate processing with different types of files
      const name = file.name.toLowerCase();
      let processedData;

      if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
        // Image processing
        const img = new Image();
        img.src = URL.createObjectURL(file);
        await new Promise(resolve => img.onload = resolve);
        processedData = {
          type: 'image',
          dimensions: {
            width: img.width,
            height: img.height
          },
          size: file.size
        };
      } else if (name.endsWith('.pdf')) {
        // PDF processing
        // Note: In real implementation, use PDF.js or similar library
        processedData = {
          type: 'pdf',
          pageCount: 1,
          size: file.size
        };
      } else if (name.endsWith('.txt')) {
        // Text processing
        const text = await file.text();
        processedData = {
          type: 'text',
          wordCount: text.split(' ').length,
          characterCount: text.length
        };
      } else {
        processedData = {
          type: 'file',
          size: file.size
        };
      }

      onProgress({
        file,
        index,
        totalFiles,
        status: 'completed',
        progress: 100,
        data: processedData
      });

      return processedData;
    } catch (error) {
      onError({
        file,
        index,
        error,
        status: 'error'
      });
      throw error;
    }
  }, [onProgress, onError]);

  const processFiles = useCallback(async (files) => {
    if (!validateFiles(files)) {
      return;
    }

    try {
      const results = [];
      const totalFiles = files.length;

      for (let i = 0; i < totalFiles; i++) {
        const result = await processFile(files[i], i, totalFiles);
        results.push(result);
      }

      onProcess(results);
      onComplete();
      return results;
    } catch (error) {
      onError(error);
    }
  }, [validateFiles, processFile, onProcess, onComplete, onError]);

  return {
    processFile,
    processFiles,
    maxSize,
    minSize,
    allowedTypes,
    maxFiles
  };
};
