import { useState, useEffect, useCallback } from 'react';

export const useResizeObserver = (ref, options = {}) => {
  const {
    onResize,
    debounce = 100,
    box = 'border-box'
  } = options;

  const [size, setSize] = useState({ width: 0, height: 0 });

  const handleResize = useCallback((entry) => {
    setSize({
      width: entry.contentRect.width,
      height: entry.contentRect.height
    });
    onResize?.(entry.contentRect);
  }, [onResize]);

  useEffect(() => {
    const element = ref.current;
    if (!element) return;

    const resizeObserver = new ResizeObserver((entries) => {
      const entry = entries[0];
      if (entry) {
        if (debounce) {
          clearTimeout(resizeObserver.timeoutId);
          resizeObserver.timeoutId = setTimeout(() => {
            handleResize(entry);
          }, debounce);
        } else {
          handleResize(entry);
        }
      }
    });

    resizeObserver.observe(element, { box });

    return () => {
      resizeObserver.disconnect();
    };
  }, [ref, handleResize, debounce, box]);

  return size;
};
