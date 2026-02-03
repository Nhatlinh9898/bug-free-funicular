import React, { useState, useCallback } from 'react';
import {
  Box,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  IconButton,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Close as CloseIcon,
  FileDownload as FileDownloadIcon,
  OpenInNew as OpenInNewIcon
} from '@mui/icons-material';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';

const FilePreviewer = ({
  file,
  onDownload,
  onOpen,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const [open, setOpen] = useState(false);
  const [previewUrl, setPreviewUrl] = useState(null);

  const { springProps: previewSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleOpen = useCallback(() => {
    if (!file) return;
    
    // Generate preview URL based on file type
    const url = URL.createObjectURL(file);
    setPreviewUrl(url);
    setOpen(true);
  }, [file]);

  const handleClose = useCallback(() => {
    setOpen(false);
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
      setPreviewUrl(null);
    }
  }, [previewUrl]);

  const handleDownload = useCallback(async () => {
    if (!file) return;
    try {
      await onDownload(file);
    } catch (error) {
      console.error('Failed to download file:', error);
    }
  }, [file, onDownload]);

  const handleOpenFile = useCallback(async () => {
    if (!file) return;
    try {
      await onOpen(file);
    } catch (error) {
      console.error('Failed to open file:', error);
    }
  }, [file, onOpen]);

  const getPreviewContent = () => {
    if (!previewUrl) return null;

    const name = file.name.toLowerCase();
    if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
      return <img src={previewUrl} alt={file.name} style={{ maxWidth: '100%' }} />;
    }
    if (name.endsWith('.pdf')) {
      return (
        <object
          data={previewUrl}
          type="application/pdf"
          style={{ width: '100%', height: '600px' }}
        >
          <p>PDF viewer not available</p>
        </object>
      );
    }
    if (name.endsWith('.txt')) {
      return (
        <pre style={{ whiteSpace: 'pre-wrap', wordWrap: 'break-word' }}>
          {file.text}
        </pre>
      );
    }
    return <Typography>No preview available</Typography>;
  };

  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        gap: 1,
        ...sx
      }}
      {...props}
    >
      <IconButton
        onClick={handleOpen}
        sx={{
          color: 'primary.main',
          '&:hover': {
            bgcolor: 'primary.light'
          }
        }}
      >
        <OpenInNewIcon />
      </IconButton>

      <Dialog
        open={open}
        onClose={handleClose}
        maxWidth="md"
        fullWidth
      >
        <DialogTitle>
          <Box
            sx={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between'
            }}
          >
            <Typography variant="h6">{file.name}</Typography>
            <IconButton onClick={handleClose}>
              <CloseIcon />
            </IconButton>
          </Box>
        </DialogTitle>
        <DialogContent>
          {getPreviewContent()}
        </DialogContent>
        <DialogActions>
          <Button
            startIcon={<FileDownloadIcon />}
            onClick={handleDownload}
          >
            Download
          </Button>
          <Button
            startIcon={<OpenInNewIcon />}
            onClick={handleOpenFile}
          >
            Open
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default FilePreviewer;
