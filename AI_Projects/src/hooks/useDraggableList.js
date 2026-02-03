import { useState, useCallback } from 'react';

export const useDraggableList = (initialItems = []) => {
  const [items, setItems] = useState(initialItems);
  const [draggingIndex, setDraggingIndex] = useState(null);
  const [draggedItem, setDraggedItem] = useState(null);

  const handleDragStart = useCallback((index) => {
    setDraggingIndex(index);
    setDraggedItem(items[index]);
  }, [items]);

  const handleDragOver = useCallback((event, targetIndex) => {
    event.preventDefault();

    if (draggingIndex === null || draggingIndex === targetIndex) return;

    const newItems = [...items];
    const [draggedItem] = newItems.splice(draggingIndex, 1);
    newItems.splice(targetIndex, 0, draggedItem);

    setItems(newItems);
    setDraggingIndex(targetIndex);
  }, [draggingIndex, items]);

  const handleDragEnd = useCallback(() => {
    setDraggingIndex(null);
    setDraggedItem(null);
  }, []);

  const handleDrop = useCallback((event, targetIndex) => {
    event.preventDefault();
    handleDragEnd();
  }, [handleDragEnd]);

  const handleDragLeave = useCallback((event) => {
    event.preventDefault();
  }, []);

  const handleDragEnter = useCallback((event, index) => {
    event.preventDefault();
    handleDragOver(event, index);
  }, [handleDragOver]);

  return {
    items,
    draggingIndex,
    draggedItem,
    setItems,
    handleDragStart,
    handleDragOver,
    handleDragEnd,
    handleDrop,
    handleDragLeave,
    handleDragEnter
  };
};
