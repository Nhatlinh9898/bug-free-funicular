import React, { useState, useCallback } from 'react';
import {
  Box,
  Dialog,
  DialogTitle,
  DialogContent,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { FileCopy as FileCopyIcon } from '@mui/icons-material';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';
import { useFileUpload } from './FileUploadUtils';

const FileMetadata = ({
  file,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const [open, setOpen] = useState(false);
  const { springProps: metadataSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const getFileType = () => {
    const name = file.name.toLowerCase();
    if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
      return 'Image';
    }
    if (name.endsWith('.pdf')) {
      return 'PDF';
    }
    if (name.endsWith('.doc') || name.endsWith('.docx')) {
      return 'Document';
    }
    if (name.endsWith('.txt')) {
      return 'Text';
    }
    return 'File';
  };

  const getMetadata = () => {
    return [
      { label: 'File Name', value: file.name },
      { label: 'File Type', value: getFileType() },
      { label: 'File Size', value: `${(file.size / 1024).toFixed(2)} KB` },
      { label: 'Last Modified', value: new Date(file.lastModified).toLocaleString() },
      { label: 'Content Type', value: file.type },
      { label: 'Encoding', value: file.encoding || 'UTF-8' },
      { label: 'MIME Type', value: file.type },
      { label: 'File Extension', value: file.name.split('.').pop() },
    ];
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
      <Button
        variant="outlined"
        startIcon={<FileCopyIcon />}
        onClick={() => setOpen(true)}
        sx={{
          color: 'primary.main',
          '&:hover': {
            bgcolor: 'primary.light'
          }
        }}
      >
        File Info
      </Button>

      <Dialog
        open={open}
        onClose={() => setOpen(false)}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle>File Metadata</DialogTitle>
        <DialogContent>
          <Box sx={{ mt: 2 }}>
            {getMetadata().map((item, index) => (
              <Box
                key={index}
                sx={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  p: 2,
                  bgcolor: index % 2 === 0 ? 'background.paper' : 'grey.50',
                  borderRadius: 1,
                  mb: 1
                }}
              >
                <Typography variant="body2" color="text.secondary">
                  {item.label}:
                </Typography>
                <Typography variant="body2" sx={{ fontWeight: 'bold' }}>
                  {item.value}
                </Typography>
              </Box>
            ))}
          </Box>
        </DialogContent>
      </Dialog>
    </Box>
  );
};

export default FileMetadata;
