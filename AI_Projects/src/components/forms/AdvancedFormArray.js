import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  IconButton,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { Add as AddIcon, Remove as RemoveIcon } from '@mui/icons-material';

const AdvancedFormArray = ({
  children,
  items = [],
  onAdd,
  onRemove,
  onReorder,
  header,
  divider = true,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  const handleAdd = useCallback(() => {
    onAdd();
  }, [onAdd]);

  const handleRemove = useCallback((index) => {
    onRemove(index);
  }, [onRemove]);

  const handleReorder = useCallback((dragIndex, hoverIndex) => {
    onReorder(dragIndex, hoverIndex);
  }, [onReorder]);

  const getItemStyle = (isDragging, draggableStyle) => ({
    ...draggableStyle,
    userSelect: 'none',
    padding: isSmallScreen ? 1 : 2,
    margin: '0 0 8px 0',
    bgcolor: 'background.paper',
    borderRadius: 1,
    boxShadow: theme.shadows[1],
    cursor: 'move',
    transition: theme.transitions.create(['transform', 'box-shadow']),
    '&:hover': {
      boxShadow: theme.shadows[2],
      transform: 'translateY(-2px)'
    }
  });

  return (
    <Box sx={{ mb: 3, ...sx }} {...props}>
      {header && (
        <Box sx={{ mb: 2 }}>
          <Typography
            variant="h6"
            component="h2"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              color: theme.palette.primary.main
            }}
          >
            {header}
          </Typography>
        </Box>
      )}
      <Box sx={{ mb: 2 }}>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleAdd}
          sx={{ mb: 2 }}
        >
          Add Item
        </Button>
      </Box>
      {items.map((item, index) => (
        <Box
          key={index}
          sx={getItemStyle(false, {})}
          draggable
          onDragStart={(e) => e.dataTransfer.setData('index', index)}
          onDragOver={(e) => e.preventDefault()}
          onDragEnter={(e) => {
            const dragIndex = parseInt(e.dataTransfer.getData('index'));
            if (dragIndex !== index) {
              handleReorder(dragIndex, index);
            }
          }}
        >
          <Box
            sx={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              p: 1
            }}
          >
            {children({
              item,
              index,
              onRemove: () => handleRemove(index)
            })}
            <IconButton
              onClick={() => handleRemove(index)}
              sx={{
                color: 'error.main',
                bgcolor: 'error.light',
                '&:hover': {
                  bgcolor: 'error.dark'
                }
              }}
            >
              <RemoveIcon />
            </IconButton>
          </Box>
        </Box>
      ))}
      {divider && (
        <Divider
          sx={{
            my: 2,
            borderColor: theme.palette.divider
          }}
        />
      )}
    </Box>
  );
};

export default AdvancedFormArray;
