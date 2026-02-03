import { useState, useCallback } from 'react';

export const useClipboard = () => {
  const [copied, setCopied] = useState(false);

  const copyToClipboard = useCallback(async (text) => {
    if (!navigator.clipboard) {
      throw new Error('Clipboard API not supported');
    }

    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);

      // Reset state after 2 seconds
      setTimeout(() => {
        setCopied(false);
      }, 2000);
    } catch (error) {
      throw new Error('Failed to copy text: ' + error.message);
    }
  }, []);

  return {
    copied,
    copyToClipboard
  };
};
