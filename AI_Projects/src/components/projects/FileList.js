import React from 'react';
import {
  Box,
  List,
  ListItem,
  ListItemAvatar,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  Avatar,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Delete as DeleteIcon,
  Download as DownloadIcon,
  OpenInNew as OpenInNewIcon
} from '@mui/icons-material';
import { useAdvancedVirtualList } from '../hooks/useAdvancedVirtualList';

const FileList = ({
  files,
  onRemove,
  onDownload,
  onOpen,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  const { springProps: listSpring } = useAdvancedVirtualList({
    items: files,
    itemHeight: 80,
    overscan: 5,
    containerHeight: 400
  });

  const getFileIcon = (file) => {
    const name = file.name.toLowerCase();
    if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
      return <Avatar src={file.preview} />;
    }
    if (name.endsWith('.pdf')) {
      return <Avatar sx={{ bgcolor: 'primary.main' }}>PDF</Avatar>;
    }
    if (name.endsWith('.doc') || name.endsWith('.docx')) {
      return <Avatar sx={{ bgcolor: 'secondary.main' }}>DOC</Avatar>;
    }
    return <Avatar sx={{ bgcolor: 'grey.500' }}>FILE</Avatar>;
  };

  return (
    <Box
      sx={{
        overflow: 'auto',
        maxHeight: 400,
        ...sx
      }}
      {...props}
    >
      <List>
        {files.map((file) => (
          <ListItem
            key={file.name}
            sx={{
              bgcolor: 'background.paper',
              borderRadius: 1,
              mb: 1,
              transition: theme.transitions.create(['background-color']),
              '&:hover': {
                bgcolor: 'action.hover'
              }
            }}
          >
            <ListItemAvatar>
              {getFileIcon(file)}
            </ListItemAvatar>
            <ListItemText
              primary={
                <Typography
                  variant="body1"
                  sx={{
                    display: '-webkit-box',
                    WebkitBoxOrient: 'vertical',
                    WebkitLineClamp: 2,
                    overflow: 'hidden'
                  }}
                >
                  {file.name}
                </Typography>
              }
              secondary={
                <Typography
                  variant="caption"
                  color="text.secondary"
                  sx={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 1
                  }}
                >
                  {file.size.toLocaleString()} bytes
                </Typography>
              }
            />
            <ListItemSecondaryAction>
              <IconButton
                edge="end"
                onClick={() => onRemove(file)}
                sx={{
                  color: 'error.main',
                  '&:hover': {
                    bgcolor: 'error.light'
                  }
                }}
              >
                <DeleteIcon />
              </IconButton>
              <IconButton
                edge="end"
                onClick={() => onDownload(file)}
                sx={{
                  color: 'primary.main',
                  '&:hover': {
                    bgcolor: 'primary.light'
                  }
                }}
              >
                <DownloadIcon />
              </IconButton>
              <IconButton
                edge="end"
                onClick={() => onOpen(file)}
                sx={{
                  color: 'secondary.main',
                  '&:hover': {
                    bgcolor: 'secondary.light'
                  }
                }}
              >
                <OpenInNewIcon />
              </IconButton>
            </ListItemSecondaryAction>
          </ListItem>
        ))}
      </List>
    </Box>
  );
};

export default FileList;
