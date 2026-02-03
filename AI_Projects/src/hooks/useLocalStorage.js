import { useState, useEffect } from 'react';

export const useLocalStorage = (key, initialValue) => {
  // Get saved value from localStorage or return initialValue
  const savedValue = localStorage.getItem(key);
  const initial = savedValue ? JSON.parse(savedValue) : initialValue;

  // State to store our value
  const [value, setValue] = useState(initial);

  // Effect to save value to localStorage
  useEffect(() => {
    localStorage.setItem(key, JSON.stringify(value));
  }, [key, value]);

  return [value, setValue];
};
