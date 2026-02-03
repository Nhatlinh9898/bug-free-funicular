import { useState, useEffect } from 'react';

export const useMediaQuery = (query) => {
  const [matches, setMatches] = useState(false);

  useEffect(() => {
    const mediaQuery = window.matchMedia(query);

    // Set initial value
    setMatches(mediaQuery.matches);

    // Create event listener
    const listener = (event) => {
      setMatches(event.matches);
    };

    // Add listener
    mediaQuery.addListener(listener);

    // Remove listener on cleanup
    return () => mediaQuery.removeListener(listener);
  }, [query]);

  return matches;
};
