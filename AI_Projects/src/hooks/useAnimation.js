import { useState, useEffect } from 'react';

export const useAnimation = (target, animation, duration = 1000, delay = 0) => {
  const [isAnimated, setIsAnimated] = useState(false);

  useEffect(() => {
    if (target) {
      const element = document.querySelector(target);
      if (element) {
        element.style.animation = `${animation} ${duration}ms ${delay}ms forwards`;
        setIsAnimated(true);
      }
    }
  }, [target, animation, duration, delay]);

  return isAnimated;
};
