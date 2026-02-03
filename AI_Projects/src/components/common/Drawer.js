import React from 'react';
import {
  Drawer as MuiDrawer,
  Box,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  Divider,
  Typography,
  IconButton,
  useTheme
} from '@mui/material';
import { ChevronLeft as ChevronLeftIcon } from '@mui/icons-material';

const Drawer = ({
  open,
  onClose,
  title,
  items,
  anchor = 'left',
  width = 240,
  children,
  ...props
}) => {
  const theme = useTheme();

  return (
    <MuiDrawer
      anchor={anchor}
      open={open}
      onClose={onClose}
      sx={{
        '& .MuiDrawer-paper': {
          width: width,
          boxSizing: 'border-box',
          backgroundColor: theme.palette.background.paper
        }
      }}
      {...props}
    >
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          p: 2,
          borderBottom: 1,
          borderColor: 'divider'
        }}
      >
        <Typography variant="h6" noWrap>
          {title}
        </Typography>
        <IconButton onClick={onClose}>
          <ChevronLeftIcon />
        </IconButton>
      </Box>

      {items && (
        <List>
          {items.map((item, index) => (
            <ListItem
              button
              key={index}
              onClick={item.onClick}
              sx={{
                '&:hover': {
                  backgroundColor: theme.palette.action.hover
                }
              }}
            >
              {item.icon && (
                <ListItemIcon>
                  {item.icon}
                </ListItemIcon>
              )}
              <ListItemText
                primary={item.label}
                secondary={item.secondary}
              />
            </ListItem>
          ))}
        </List>
      )}

      {children && (
        <Box sx={{ p: 2 }}>
          {children}
        </Box>
      )}
    </MuiDrawer>
  );
};

export default Drawer;
