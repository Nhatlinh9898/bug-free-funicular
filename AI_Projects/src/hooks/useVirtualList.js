import { useState, useCallback } from 'react';

export const useVirtualList = (items, options = {}) => {
  const {
    itemHeight = 50,
    overscan = 5,
    containerHeight = 400,
    onScroll = () => {},
    onItemsRendered = () => {}
  } = options;

  const [scrollTop, setScrollTop] = useState(0);
  const [visibleItems, setVisibleItems] = useState([]);
  const [startIndex, setStartIndex] = useState(0);
  const [endIndex, setEndIndex] = useState(0);

  const handleScroll = useCallback((event) => {
    const container = event.target;
    const newScrollTop = container.scrollTop;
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
    }
  }, [items, itemHeight, overscan, startIndex, endIndex, onScroll, onItemsRendered]);

  const containerStyle = {
    height: containerHeight,
    overflow: 'auto',
    position: 'relative'
  };

  const listStyle = {
    height: `${items.length * itemHeight}px`,
    position: 'relative'
  };

  const itemStyle = (index) => ({
    height: itemHeight,
    position: 'absolute',
    top: index * itemHeight,
    left: 0,
    right: 0
  });

  return {
    scrollTop,
    visibleItems,
    startIndex,
    endIndex,
    containerStyle,
    listStyle,
    itemStyle,
    handleScroll
  };
};
