import { useState, useCallback } from 'react';
import { fileManager } from '../utils/fileManager';

export const useFileExplorer = ({
  initialFiles = [],
  multiple = false,
  maxSize = 1024 * 1024 * 100,
  allowedTypes = ['image/jpeg', 'image/png', 'application/pdf', 'text/plain'],
} = {}) => {
  const [files, setFiles] = useState(initialFiles);
  const [selectedFiles, setSelectedFiles] = useState(new Set());
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState('name');
  const [sortDirection, setSortDirection] = useState('asc');

  const handleFileSelect = useCallback((file) => {
    if (multiple) {
      setSelectedFiles(prev => {
        const newSet = new Set(prev);
        if (newSet.has(file.name)) {
          newSet.delete(file.name);
        } else {
          newSet.add(file.name);
        }
        return newSet;
      });
    } else {
      setSelectedFiles(new Set([file.name]));
    }
  }, [multiple]);

  const handleFileRemove = useCallback((filesToRemove) => {
    setFiles(prev => prev.filter(file => !filesToRemove.includes(file)));
  }, []);

  const handleFileUpload = useCallback(async (newFiles) => {
    const validFiles = newFiles.filter(file => {
      return file.size <= maxSize && allowedTypes.includes(file.type);
    });

    if (validFiles.length > 0) {
      setFiles(prev => [...prev, ...validFiles]);
      validFiles.forEach(file => fileManager.addFile(file));
    }

    return validFiles;
  }, [maxSize, allowedTypes]);

  const handleFileDownload = useCallback((filesToDownload) => {
    filesToDownload.forEach(file => {
      const link = document.createElement('a');
      link.href = URL.createObjectURL(file);
      link.download = file.name;
      link.click();
    });
  }, []);

  const handleSearch = useCallback((query) => {
    setSearchQuery(query);
  }, []);

  const handleSort = useCallback((field) => {
    if (sortBy === field) {
      setSortDirection(prev => prev === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(field);
      setSortDirection('asc');
    }
  }, [sortBy]);

  const filteredFiles = files.filter(file => {
    const fileName = file.name.toLowerCase();
    return fileName.includes(searchQuery.toLowerCase());
  });

  const sortedFiles = [...filteredFiles].sort((a, b) => {
    const aValue = a[sortBy];
    const bValue = b[sortBy];
    
    if (aValue < bValue) return sortDirection === 'asc' ? -1 : 1;
    if (aValue > bValue) return sortDirection === 'asc' ? 1 : -1;
    return 0;
  });

  return {
    files: sortedFiles,
    selectedFiles,
    searchQuery,
    sortBy,
    sortDirection,
    handleFileSelect,
    handleFileRemove,
    handleFileUpload,
    handleFileDownload,
    handleSearch,
    handleSort,
  };
};
