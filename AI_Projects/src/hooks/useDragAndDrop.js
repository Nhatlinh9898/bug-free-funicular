import { useState, useCallback } from 'react';

export const useDragAndDrop = (options = {}) => {
  const {
    onDrop,
    onDragOver,
    onDragLeave,
    types = ['Files'],
    disabled = false
  } = options;

  const [isDragging, setIsDragging] = useState(false);
  const [draggedTypes, setDraggedTypes] = useState([]);

  const handleDragEnter = useCallback((event) => {
    if (disabled) return;
    event.preventDefault();
    event.stopPropagation();
    setIsDragging(true);
  }, [disabled]);

  const handleDragOver = useCallback((event) => {
    if (disabled) return;
    event.preventDefault();
    event.stopPropagation();
    
    const dt = event.dataTransfer;
    const types = Array.from(dt.types);
    setDraggedTypes(types);
    
    if (onDragOver) {
      onDragOver({
        event,
        types,
        isAccepted: types.some(type => types.includes(type))
      });
    }
  }, [disabled, onDragOver]);

  const handleDragLeave = useCallback((event) => {
    if (disabled) return;
    event.preventDefault();
    event.stopPropagation();
    setIsDragging(false);
    setDraggedTypes([]);
    onDragLeave?.();
  }, [disabled, onDragLeave]);

  const handleDrop = useCallback((event) => {
    if (disabled) return;
    event.preventDefault();
    event.stopPropagation();
    setIsDragging(false);
    setDraggedTypes([]);

    const dt = event.dataTransfer;
    const items = Array.from(dt.items);
    const files = Array.from(dt.files);
    
    if (onDrop) {
      onDrop({
        event,
        items,
        files,
        isAccepted: items.some(item => types.includes(item.type))
      });
    }
  }, [disabled, onDrop, types]);

  return {
    isDragging,
    draggedTypes,
    handleDragEnter,
    handleDragOver,
    handleDragLeave,
    handleDrop
  };
};
