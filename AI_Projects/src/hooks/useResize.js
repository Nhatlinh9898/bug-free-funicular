import { useState, useEffect } from 'react';

export const useResize = (initialSize = { width: 200, height: 200 }) => {
  const [size, setSize] = useState(initialSize);
  const [isResizing, setIsResizing] = useState(false);

  const handleMouseDown = (e) => {
    setIsResizing(true);
  };

  const handleMouseMove = (e) => {
    if (!isResizing) return;

    const { clientX, clientY } = e;
    setSize({
      width: clientX - initialSize.x,
      height: clientY - initialSize.y
    });
  };

  const handleMouseUp = () => {
    setIsResizing(false);
  };

  useEffect(() => {
    const mouseMoveHandler = (e) => handleMouseMove(e);
    const mouseUpHandler = () => handleMouseUp();

    document.addEventListener('mousemove', mouseMoveHandler);
    document.addEventListener('mouseup', mouseUpHandler);

    return () => {
      document.removeEventListener('mousemove', mouseMoveHandler);
      document.removeEventListener('mouseup', mouseUpHandler);
    };
  }, [isResizing]);

  return {
    size,
    isResizing,
    handleMouseDown,
    handleMouseMove,
    handleMouseUp
  };
};
