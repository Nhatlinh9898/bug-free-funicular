import React from 'react';
import {
  Box,
  Card,
  CardMedia,
  CardContent,
  Typography,
  IconButton,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Delete as DeleteIcon,
  Download as DownloadIcon,
  OpenInNew as OpenInNewIcon
} from '@mui/icons-material';

const FilePreview = ({
  file,
  onRemove,
  onDownload,
  onOpen,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  const getFileIcon = () => {
    const name = file.name.toLowerCase();
    if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
      return <CardMedia component="img" image={file.preview} sx={{ height: 140 }} />;
    }
    if (name.endsWith('.pdf')) {
      return <CardMedia sx={{ bgcolor: 'primary.light', height: 140 }} />;
    }
    if (name.endsWith('.doc') || name.endsWith('.docx')) {
      return <CardMedia sx={{ bgcolor: 'secondary.light', height: 140 }} />;
    }
    return <CardMedia sx={{ bgcolor: 'grey.200', height: 140 }} />;
  };

  return (
    <Card
      sx={{
        position: 'relative',
        transition: theme.transitions.create(['transform', 'box-shadow']),
        '&:hover': {
          boxShadow: theme.shadows[4],
          transform: 'translateY(-2px)'
        },
        ...sx
      }}
      {...props}
    >
      <Box
        sx={{
          position: 'absolute',
          top: 0,
          right: 0,
          display: 'flex',
          gap: 1
        }}
      >
        <IconButton
          onClick={onRemove}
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
          onClick={onDownload}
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
          onClick={onOpen}
          sx={{
            color: 'secondary.main',
            '&:hover': {
              bgcolor: 'secondary.light'
            }
          }}
        >
          <OpenInNewIcon />
        </IconButton>
      </Box>
      {getFileIcon()}
      <CardContent>
        <Typography
          variant="body2"
          color="text.secondary"
          sx={{
            display: '-webkit-box',
            WebkitBoxOrient: 'vertical',
            WebkitLineClamp: 2,
            overflow: 'hidden'
          }}
        >
          {file.name}
        </Typography>
        <Typography
          variant="caption"
          color="text.secondary"
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 1,
            mt: 0.5
          }}
        >
          {file.size.toLocaleString()} bytes
        </Typography>
      </CardContent>
    </Card>
  );
};

export default FilePreview;
