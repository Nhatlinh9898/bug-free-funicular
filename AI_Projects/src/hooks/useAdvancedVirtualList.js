import { useState, useCallback, useRef, useEffect } from 'react';

export const useAdvancedVirtualList = (options = {}) => {
  const {
    items,
    itemHeight = 50,
    overscan = 5,
    containerHeight = 400,
    onScroll = () => {},
    onItemsRendered = () => {},
    scrollThreshold = 0.8,
    scrollDebounce = 100,
    itemKey = 'id'
  } = options;

  const [scrollTop, setScrollTop] = useState(0);
  const [visibleItems, setVisibleItems] = useState([]);
  const [startIndex, setStartIndex] = useState(0);
  const [endIndex, setEndIndex] = useState(0);
  const containerRef = useRef(null);
  const scrollTimeoutRef = useRef(null);
  const lastScrollTopRef = useRef(0);

  const handleScroll = useCallback((event) => {
    const container = event.target;
    const newScrollTop = container.scrollTop;
    
    if (scrollTimeoutRef.current) {
      clearTimeout(scrollTimeoutRef.current);
    }

    scrollTimeoutRef.current = setTimeout(() => {
      setScrollTop(newScrollTop);
      onScroll(newScrollTop);

      const visibleHeight = container.clientHeight;
      const totalHeight = items.length * itemHeight;
      const visibleItemsCount = Math.ceil(visibleHeight / itemHeight);

      const newStartIndex = Math.max(
        0,
        Math.floor(newScrollTop / itemHeight) - overscan
      );
      const newEndIndex = Math.min(
        items.length,
        newStartIndex + visibleItemsCount + (overscan * 2)
      );

      if (newStartIndex !== startIndex || newEndIndex !== endIndex) {
        setStartIndex(newStartIndex);
        setEndIndex(newEndIndex);
        setVisibleItems(items.slice(newStartIndex, newEndIndex));
        onItemsRendered({
          startIndex: newStartIndex,
          endIndex: newEndIndex,
          visibleItems: items.slice(newStartIndex, newEndIndex)
        });

        // Check if we're near the bottom
        if (newScrollTop + visibleHeight >= totalHeight * scrollThreshold) {
          // Handle infinite scroll
        }
      }

      // Track scroll direction
      const isScrollingDown = newScrollTop > lastScrollTopRef.current;
      lastScrollTopRef.current = newScrollTop;

      // Handle scroll events
      if (isScrollingDown) {
        // Handle scroll down
      } else {
        // Handle scroll up
      }
    }, scrollDebounce);
  }, [items, itemHeight, overscan, startIndex, endIndex, onScroll, onItemsRendered]);

  const scrollToIndex = useCallback((index) => {
    if (containerRef.current) {
      containerRef.current.scrollTop = index * itemHeight;
    }
  }, [itemHeight]);

  const scrollToTop = useCallback(() => {
    if (containerRef.current) {
      containerRef.current.scrollTop = 0;
    }
  }, []);

  const scrollToBottom = useCallback(() => {
    if (containerRef.current) {
      containerRef.current.scrollTop = items.length * itemHeight;
    }
  }, [items, itemHeight]);

  // Cleanup
  useEffect(() => {
    return () => {
      if (scrollTimeoutRef.current) {
        clearTimeout(scrollTimeoutRef.current);
      }
    };
  }, []);

  return {
    scrollTop,
    visibleItems,
    startIndex,
    endIndex,
    containerRef,
    handleScroll,
    scrollToIndex,
    scrollToTop,
    scrollToBottom,
    containerStyle: {
      height: containerHeight,
      overflow: 'auto',
      position: 'relative'
    },
    listStyle: {
      height: `${items.length * itemHeight}px`,
      position: 'relative'
    },
    itemStyle: (index) => ({
      height: itemHeight,
      position: 'absolute',
      top: index * itemHeight,
      left: 0,
      right: 0
    }),
    getItemKey: (index) => items[index]?.[itemKey] || index
  };
};
