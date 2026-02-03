import { useState, useEffect } from 'react';

export const useScroll = (options = {}) => {
  const {
    target = window,
    threshold = 0,
    once = false,
    onScroll
  } = options;

  const [scrollPosition, setScrollPosition] = useState(0);
  const [isScrolled, setIsScrolled] = useState(false);

  useEffect(() => {
    let lastScroll = 0;

    const handleScroll = () => {
      const currentScroll = target === window 
        ? window.scrollY 
        : target.scrollTop;

      setScrollPosition(currentScroll);

      if (currentScroll > threshold) {
        setIsScrolled(true);
        if (once && !isScrolled) {
          onScroll?.(currentScroll);
        }
      } else {
        setIsScrolled(false);
      }

      // Debounce scroll
      if (Math.abs(currentScroll - lastScroll) <= 10) return;
      lastScroll = currentScroll;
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
  }, [target, threshold, once, onScroll, isScrolled]);

  return {
    scrollPosition,
    isScrolled,
    handleScroll
  };
};
