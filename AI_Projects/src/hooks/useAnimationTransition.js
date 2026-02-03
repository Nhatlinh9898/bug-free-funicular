import { useState, useEffect } from 'react';
import { useSpring, animated } from 'react-spring';

export const useAnimationTransition = (options = {}) => {
  const {
    initial = { opacity: 0, transform: 'translateY(20px)' },
    enter = { opacity: 1, transform: 'translateY(0)' },
    leave = { opacity: 0, transform: 'translateY(-20px)' },
    config = { tension: 210, friction: 20 },
    delay = 0,
    immediate = false,
    transitionDuration = 300,
    transitionDelay = 0
  } = options;

  const [isMounted, setIsMounted] = useState(false);
  const [isLeaving, setIsLeaving] = useState(false);
  const [isTransitioning, setIsTransitioning] = useState(false);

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
    setIsTransitioning(true);
    setTimeout(() => setIsTransitioning(false), transitionDuration);
  }, [transitionDuration]);

  const hide = useCallback(() => {
    setIsLeaving(true);
    setIsTransitioning(true);
    setTimeout(() => setIsTransitioning(false), transitionDuration);
  }, [transitionDuration]);

  const toggle = useCallback(() => {
    if (isLeaving) {
      setIsLeaving(false);
    } else {
      setIsLeaving(true);
    }
    setIsTransitioning(true);
    setTimeout(() => setIsTransitioning(false), transitionDuration);
  }, [isLeaving, transitionDuration]);

  useEffect(() => {
    if (!isMounted) {
      show();
    }
  }, [isMounted, show]);

  return {
    isMounted,
    isLeaving,
    isTransitioning,
    springProps,
    show,
    hide,
    toggle,
    AnimatedComponent: animated.div
  };
};
