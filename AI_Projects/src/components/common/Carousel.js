import React, { useState, useEffect } from 'react';
import {
  Box,
  IconButton,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  ArrowLeft as ArrowLeftIcon,
  ArrowRight as ArrowRightIcon
} from '@mui/icons-material';

const Carousel = ({
  items,
  autoPlay = true,
  interval = 5000,
  showControls = true,
  showIndicators = true,
  ...props
}) => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));
  const [currentIndex, setCurrentIndex] = useState(0);

  useEffect(() => {
    if (!autoPlay) return;

    const timer = setInterval(() => {
      setCurrentIndex((prev) => (prev + 1) % items.length);
    }, interval);

    return () => clearInterval(timer);
  }, [autoPlay, interval, items.length]);

  const handlePrev = () => {
    setCurrentIndex((prev) => (prev - 1 + items.length) % items.length);
  };

  const handleNext = () => {
    setCurrentIndex((prev) => (prev + 1) % items.length);
  };

  const handleIndicatorClick = (index) => {
    setCurrentIndex(index);
  };

  return (
    <Box position="relative" width="100%" {...props}>
      {/* Carousel items */}
      <Box
        sx={{
          display: 'flex',
          overflow: 'hidden',
          height: '100%',
          width: '100%'
        }}
      >
        {items.map((item, index) => (
          <Box
            key={index}
            sx={{
              minWidth: '100%',
              transition: 'transform 0.5s ease-in-out',
              transform: `translateX(${(index - currentIndex) * 100}%)`,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              height: '100%'
            }}
          >
            {item}
          </Box>
        ))}
      </Box>

      {/* Navigation controls */}
      {showControls && (
        <>
          <IconButton
            onClick={handlePrev}
            sx={{
              position: 'absolute',
              left: 8,
              top: '50%',
              transform: 'translateY(-50%)',
              zIndex: 1,
              color: 'white',
              bgcolor: 'rgba(0, 0, 0, 0.3)',
              '&:hover': {
                bgcolor: 'rgba(0, 0, 0, 0.5)'
              }
            }}
          >
            <ArrowLeftIcon />
          </IconButton>

          <IconButton
            onClick={handleNext}
            sx={{
              position: 'absolute',
              right: 8,
              top: '50%',
              transform: 'translateY(-50%)',
              zIndex: 1,
              color: 'white',
              bgcolor: 'rgba(0, 0, 0, 0.3)',
              '&:hover': {
                bgcolor: 'rgba(0, 0, 0, 0.5)'
              }
            }}
          >
            <ArrowRightIcon />
          </IconButton>
        </>
      )}

      {/* Indicators */}
      {showIndicators && (
        <Box
          sx={{
            position: 'absolute',
            bottom: 16,
            left: '50%',
            transform: 'translateX(-50%)',
            display: 'flex',
            gap: 1,
            zIndex: 1
          }}
        >
          {items.map((_, index) => (
            <IconButton
              key={index}
              onClick={() => handleIndicatorClick(index)}
              sx={{
                p: 0,
                minWidth: 8,
                minHeight: 8,
                borderRadius: '50%',
                bgcolor: index === currentIndex
                  ? 'primary.main'
                  : 'grey.400',
                '&:hover': {
                  bgcolor: index === currentIndex
                    ? 'primary.dark'
                    : 'grey.500'
                }
              }}
            />
          ))}
        </Box>
      )}
    </Box>
  );
};

export default Carousel;
