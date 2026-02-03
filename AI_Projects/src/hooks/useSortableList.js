import { useState, useCallback, useRef } from 'react';

export const useSortableList = (initialItems = []) => {
  const [items, setItems] = useState(initialItems);
  const [draggingIndex, setDraggingIndex] = useState(null);
  const [draggedItem, setDraggedItem] = useState(null);
  const containerRef = useRef(null);

  const handleDragStart = useCallback((index, event) => {
    setDraggingIndex(index);
    setDraggedItem(items[index]);
    event.dataTransfer.setData('text/plain', index.toString());
    event.dataTransfer.effectAllowed = 'move';
  }, [items]);

  const handleDragOver = useCallback((event) => {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';
  }, []);

  const handleDrop = useCallback((event, targetIndex) => {
    event.preventDefault();
    
    if (draggingIndex === null || draggingIndex === targetIndex) return;

    const newItems = [...items];
    const [draggedItem] = newItems.splice(draggingIndex, 1);
    newItems.splice(targetIndex, 0, draggedItem);

    setItems(newItems);
    setDraggingIndex(null);
    setDraggedItem(null);
  }, [draggingIndex, items]);

  const handleDragLeave = useCallback((event) => {
    event.preventDefault();
  }, []);

  const handleDragEnter = useCallback((event, index) => {
    event.preventDefault();
    
    const draggedIndex = parseInt(event.dataTransfer.getData('text/plain'));
    if (draggedIndex !== index) {
      handleDrop(event, index);
    }
  }, [handleDrop]);

  const moveItem = useCallback((fromIndex, toIndex) => {
    const newItems = [...items];
    const [item] = newItems.splice(fromIndex, 1);
    newItems.splice(toIndex, 0, item);
    setItems(newItems);
  }, [items]);

  return {
    items,
    draggingIndex,
    draggedItem,
    containerRef,
    setItems,
    handleDragStart,
    handleDragOver,
    handleDrop,
    handleDragLeave,
    handleDragEnter,
    moveItem
  };
};
