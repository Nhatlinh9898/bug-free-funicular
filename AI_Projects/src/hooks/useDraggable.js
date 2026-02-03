import { useState, useEffect, useCallback } from 'react';

export const useDraggable = (initialPosition = { x: 0, y: 0 }) => {
  const [position, setPosition] = useState(initialPosition);
  const [isDragging, setIsDragging] = useState(false);
  const [dragStart, setDragStart] = useState(null);

  const handleMouseDown = useCallback((event) => {
    if (event.button !== 0) return; // Only left click

    setDragStart({
      x: event.clientX - position.x,
      y: event.clientY - position.y
    });
    setIsDragging(true);
  }, [position.x, position.y]);

  const handleMouseMove = useCallback((event) => {
    if (!isDragging || !dragStart) return;

    setPosition({
      x: event.clientX - dragStart.x,
      y: event.clientY - dragStart.y
    });
  }, [isDragging, dragStart]);

  const handleMouseUp = useCallback(() => {
    setIsDragging(false);
    setDragStart(null);
  }, []);

  useEffect(() => {
    const mouseMoveHandler = (e) => handleMouseMove(e);
    const mouseUpHandler = () => handleMouseUp();

    document.addEventListener('mousemove', mouseMoveHandler);
    document.addEventListener('mouseup', mouseUpHandler);

    return () => {
      document.removeEventListener('mousemove', mouseMoveHandler);
      document.removeEventListener('mouseup', mouseUpHandler);
    };
  }, [handleMouseMove, handleMouseUp]);

  return {
    position,
    isDragging,
    handleMouseDown,
    handleMouseMove,
    handleMouseUp
  };
};
