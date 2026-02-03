import { useState, useEffect, useCallback } from 'react';

export const useAnimation = (initialState = false) => {
  const [isAnimated, setIsAnimated] = useState(initialState);

  const animateIn = useCallback(() => {
    setIsAnimated(true);
  }, []);

  const animateOut = useCallback(() => {
    setIsAnimated(false);
  }, []);

  const toggleAnimation = useCallback(() => {
    setIsAnimated(prev => !prev);
  }, []);

  return {
    isAnimated,
    animateIn,
    animateOut,
    toggleAnimation,
  };
};
