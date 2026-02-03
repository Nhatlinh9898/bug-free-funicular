import { useState, useCallback } from 'react';

export const useSortable = (initialItems = []) => {
  const [items, setItems] = useState(initialItems);
  const [draggingIndex, setDraggingIndex] = useState(null);

  const handleDragStart = useCallback((index) => {
    setDraggingIndex(index);
  }, []);

  const handleDragOver = useCallback((event) => {
    event.preventDefault();
  }, []);

  const handleDrop = useCallback((event, targetIndex) => {
    event.preventDefault();
    
    if (draggingIndex === null || draggingIndex === targetIndex) return;

    const newItems = [...items];
    const [draggedItem] = newItems.splice(draggingIndex, 1);
    newItems.splice(targetIndex, 0, draggedItem);

    setItems(newItems);
    setDraggingIndex(null);
  }, [draggingIndex, items]);

  const handleDragEnter = useCallback((event, index) => {
    if (draggingIndex === null) return;

    if (draggingIndex < index) {
      event.currentTarget.classList.add('drag-over-bottom');
      event.currentTarget.classList.remove('drag-over-top');
    } else {
      event.currentTarget.classList.add('drag-over-top');
      event.currentTarget.classList.remove('drag-over-bottom');
    }
  }, [draggingIndex]);

  const handleDragLeave = useCallback((event) => {
    event.currentTarget.classList.remove('drag-over-top');
    event.currentTarget.classList.remove('drag-over-bottom');
  }, []);

  return {
    items,
    draggingIndex,
    setItems,
    handleDragStart,
    handleDragOver,
    handleDrop,
    handleDragEnter,
    handleDragLeave
  };
};
