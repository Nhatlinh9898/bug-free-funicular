import { useState, useEffect, useCallback } from 'react';

export const useVirtualScroll = (items, options = {}) => {
  const {
    itemHeight = 50,
    overscan = 5,
    onScroll = () => {},
    onItemsRendered = () => {}
  } = options;

  const [startIndex, setStartIndex] = useState(0);
  const [endIndex, setEndIndex] = useState(0);
  const [containerHeight, setContainerHeight] = useState(0);
  const [scrollTop, setScrollTop] = useState(0);

  const handleScroll = useCallback((event) => {
    const container = event.target;
    const newScrollTop = container.scrollTop;
    setScrollTop(newScrollTop);
    onScroll(newScrollTop);

    const visibleHeight = container.clientHeight;
    const totalHeight = items.length * itemHeight;
    const visibleItems = Math.ceil(visibleHeight / itemHeight);

    const newStartIndex = Math.max(
      0,
      Math.floor(newScrollTop / itemHeight) - overscan
    );
    const newEndIndex = Math.min(
      items.length,
      newStartIndex + visibleItems + (overscan * 2)
    );

    if (newStartIndex !== startIndex || newEndIndex !== endIndex) {
      setStartIndex(newStartIndex);
      setEndIndex(newEndIndex);
      onItemsRendered({
        startIndex: newStartIndex,
        endIndex: newEndIndex,
        visibleItems: items.slice(newStartIndex, newEndIndex)
      });
    }
  }, [items, itemHeight, overscan, startIndex, endIndex, onScroll, onItemsRendered]);

  useEffect(() => {
    if (items.length > 0) {
      const container = document.querySelector('.virtual-scroll-container');
      if (container) {
        setContainerHeight(container.clientHeight);
        container.addEventListener('scroll', handleScroll);
        return () => container.removeEventListener('scroll', handleScroll);
      }
    }
  }, [items.length, handleScroll]);

  return {
    startIndex,
    endIndex,
    containerHeight,
    scrollTop,
    handleScroll
  };
};
