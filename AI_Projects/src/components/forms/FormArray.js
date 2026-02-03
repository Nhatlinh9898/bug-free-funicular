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

const FormArray = ({
  children,
  items = [],
  onAdd,
  onRemove,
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
          sx={{
            p: isSmallScreen ? 1 : 2,
            bgcolor: 'background.paper',
            borderRadius: 1,
            boxShadow: theme.shadows[1],
            mb: 2,
            position: 'relative'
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
              position: 'absolute',
              right: 8,
              top: 8,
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

export default FormArray;
