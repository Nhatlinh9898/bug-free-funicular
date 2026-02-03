import { useState, useEffect } from 'react';

export const useAnimationState = (initialState = false) => {
  const [isAnimating, setIsAnimating] = useState(initialState);
  const [animationName, setAnimationName] = useState('');
  const [duration, setDuration] = useState(0);
  const [delay, setDelay] = useState(0);

  const startAnimation = (name, durationMs = 1000, delayMs = 0) => {
    setAnimationName(name);
    setDuration(durationMs);
    setDelay(delayMs);
    setIsAnimating(true);
  };

  const stopAnimation = () => {
    setAnimationName('');
    setDuration(0);
    setDelay(0);
    setIsAnimating(false);
  };

  const toggleAnimation = (name, durationMs = 1000, delayMs = 0) => {
    if (isAnimating) {
      stopAnimation();
    } else {
      startAnimation(name, durationMs, delayMs);
    }
  };

  return {
    isAnimating,
    animationName,
    duration,
    delay,
    startAnimation,
    stopAnimation,
    toggleAnimation
  };
};
