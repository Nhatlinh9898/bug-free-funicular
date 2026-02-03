import { useState, useEffect, useCallback } from 'react';
import { useSpring, animated } from 'react-spring';

export const useAdvancedAnimation = (options = {}) => {
  const {
    initial = { opacity: 0, transform: 'translateY(20px)' },
    enter = { opacity: 1, transform: 'translateY(0)' },
    leave = { opacity: 0, transform: 'translateY(-20px)' },
    config = { tension: 210, friction: 20 },
    delay = 0,
    immediate = false
  } = options;

  const [isMounted, setIsMounted] = useState(false);
  const [isLeaving, setIsLeaving] = useState(false);

  const springProps = useSpring({
    from: initial,
    to: isLeaving ? leave : enter,
    config,
    delay,
    immediate
  });

  const show = useCallback(() => {
    setIsMounted(true);
    setIsLeaving(false);
  }, []);

  const hide = useCallback(() => {
    setIsLeaving(true);
  }, []);

  const toggle = useCallback(() => {
    if (isLeaving) {
      setIsLeaving(false);
    } else {
      setIsLeaving(true);
    }
  }, [isLeaving]);

  useEffect(() => {
    if (!isMounted) {
      show();
    }
  }, [isMounted, show]);

  return {
    isMounted,
    isLeaving,
    springProps,
    show,
    hide,
    toggle,
    AnimatedComponent: animated.div
  };
};
