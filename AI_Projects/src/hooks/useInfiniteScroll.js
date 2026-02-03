import { useState, useEffect } from 'react';

export const useInfiniteScroll = (options = {}) => {
  const {
    target = window,
    threshold = 0.8,
    onBottomReached,
    onTopReached,
    disabled = false
  } = options;

  const [isBottom, setIsBottom] = useState(false);
  const [isTop, setIsTop] = useState(false);

  useEffect(() => {
    if (disabled) return;

    const handleScroll = () => {
      if (target === window) {
        const { scrollTop, clientHeight, scrollHeight } = document.documentElement;
        const scrollPosition = scrollTop + clientHeight;
        const bottomThreshold = scrollHeight * threshold;

        setIsBottom(scrollPosition >= bottomThreshold);
        setIsTop(scrollTop <= threshold * clientHeight);

        if (scrollPosition >= bottomThreshold) {
          onBottomReached?.();
        }
        if (scrollTop <= threshold * clientHeight) {
          onTopReached?.();
        }
      } else {
        const { scrollTop, clientHeight, scrollHeight } = target;
        const scrollPosition = scrollTop + clientHeight;
        const bottomThreshold = scrollHeight * threshold;

        setIsBottom(scrollPosition >= bottomThreshold);
        setIsTop(scrollTop <= threshold * clientHeight);

        if (scrollPosition >= bottomThreshold) {
          onBottomReached?.();
        }
        if (scrollTop <= threshold * clientHeight) {
          onTopReached?.();
        }
      }
    };

    if (target === window) {
      window.addEventListener('scroll', handleScroll);
    } else {
      target.addEventListener('scroll', handleScroll);
    }

    return () => {
      if (target === window) {
        window.removeEventListener('scroll', handleScroll);
      } else {
        target.removeEventListener('scroll', handleScroll);
      }
    };
  }, [target, threshold, disabled, onBottomReached, onTopReached]);

  return {
    isBottom,
    isTop,
    handleScroll
  };
};
