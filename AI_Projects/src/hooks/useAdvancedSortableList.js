import { useState, useCallback, useRef } from 'react';

export const useAdvancedSortableList = (initialItems = []) => {
  const [items, setItems] = useState(initialItems);
  const [draggingIndex, setDraggingIndex] = useState(null);
  const [draggedItem, setDraggedItem] = useState(null);
  const containerRef = useRef(null);
  const dragOverlayRef = useRef(null);
  const dragStartYRef = useRef(null);
  const dragStartIndexRef = useRef(null);

  const handleDragStart = useCallback((index, event) => {
    setDraggingIndex(index);
    setDraggedItem(items[index]);
    
    // Store drag start position
    dragStartYRef.current = event.clientY;
    dragStartIndexRef.current = index;

    // Create drag overlay
    const overlay = document.createElement('div');
    overlay.className = 'drag-overlay';
    overlay.style.position = 'fixed';
    overlay.style.pointerEvents = 'none';
    overlay.style.zIndex = '9999';
    overlay.style.width = '200px';
    overlay.style.height = '50px';
    overlay.style.background = '#f5f5f5';
    overlay.style.borderRadius = '4px';
    overlay.style.boxShadow = '0 2px 4px rgba(0,0,0,0.1)';
    overlay.textContent = items[index].name || items[index].id;
    
    document.body.appendChild(overlay);
    dragOverlayRef.current = overlay;
  }, [items]);

  const handleDragOver = useCallback((event, targetIndex) => {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';

    if (draggingIndex === null || draggingIndex === targetIndex) return;

    const newItems = [...items];
    const [draggedItem] = newItems.splice(draggingIndex, 1);
    newItems.splice(targetIndex, 0, draggedItem);

    setItems(newItems);
    setDraggingIndex(targetIndex);

    // Update overlay position
    if (dragOverlayRef.current) {
      const rect = event.target.getBoundingClientRect();
      dragOverlayRef.current.style.transform = `translate(${rect.left}px, ${rect.top}px)`;
    }

    // Handle vertical drag
    const deltaY = event.clientY - dragStartYRef.current;
    if (Math.abs(deltaY) > 10) {
      const newIndex = dragStartIndexRef.current + (deltaY > 0 ? 1 : -1);
      if (newIndex >= 0 && newIndex < items.length) {
        handleDrop(event, newIndex);
      }
    }
  }, [draggingIndex, items]);

  const handleDrop = useCallback((event, targetIndex) => {
    event.preventDefault();
    
    if (draggingIndex === null || draggingIndex === targetIndex) return;

    const newItems = [...items];
    const [draggedItem] = newItems.splice(draggingIndex, 1);
    newItems.splice(targetIndex, 0, draggedItem);

    setItems(newItems);
    setDraggingIndex(null);
    setDraggedItem(null);

    // Clean up overlay
    if (dragOverlayRef.current) {
      document.body.removeChild(dragOverlayRef.current);
      dragOverlayRef.current = null;
    }

    // Reset drag position
    dragStartYRef.current = null;
    dragStartIndexRef.current = null;
  }, [draggingIndex, items]);

  const handleDragLeave = useCallback((event) => {
    event.preventDefault();
  }, []);

  const handleDragEnter = useCallback((event, index) => {
    event.preventDefault();
    
    const draggedIndex = parseInt(event.dataTransfer.getData('index'));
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
    dragOverlayRef,
    dragStartYRef,
    dragStartIndexRef,
    setItems,
    handleDragStart,
    handleDragOver,
    handleDrop,
    handleDragLeave,
    handleDragEnter,
    moveItem
  };
};
