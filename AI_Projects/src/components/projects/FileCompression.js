import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  Typography,
  CircularProgress,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Compress as CompressIcon,
  FileDownload as FileDownloadIcon,
  Delete as DeleteIcon
} from '@mui/icons-material';
import { useSnackbar } from 'notistack';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';
import { useFileUpload } from './FileUploadUtils';

const FileCompression = ({
  files,
  onCompress,
  onDownload,
  onDelete,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { enqueueSnackbar } = useSnackbar();
  const [compressing, setCompressing] = useState(false);
  const [compressedFile, setCompressedFile] = useState(null);

  const { springProps: compressSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleCompress = useCallback(async () => {
    if (files.length === 0) {
      enqueueSnackbar('Please select files to compress', { variant: 'warning' });
      return;
    }

    setCompressing(true);
    try {
      const compressed = await onCompress(files);
      setCompressedFile(compressed);
      enqueueSnackbar('Files compressed successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to compress files', { variant: 'error' });
    } finally {
      setCompressing(false);
    }
  }, [files, onCompress, enqueueSnackbar]);

  const handleDownload = useCallback(async () => {
    if (!compressedFile) {
      enqueueSnackbar('No compressed file available', { variant: 'warning' });
      return;
    }

    try {
      await onDownload(compressedFile);
      enqueueSnackbar('File downloaded successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to download file', { variant: 'error' });
    }
  }, [compressedFile, onDownload, enqueueSnackbar]);

  const handleDelete = useCallback(async () => {
    if (!compressedFile) {
      enqueueSnackbar('No compressed file available', { variant: 'warning' });
      return;
    }

    try {
      await onDelete(compressedFile);
      setCompressedFile(null);
      enqueueSnackbar('File deleted successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to delete file', { variant: 'error' });
    }
  }, [compressedFile, onDelete, enqueueSnackbar]);

  return (
    <Box
      sx={{
        p: 3,
        bgcolor: 'background.paper',
        borderRadius: 2,
        ...sx
      }}
      {...props}
    >
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          mb: 2
        }}
      >
        <Typography
          variant="h6"
          sx={{
            fontWeight: theme.typography.fontWeightMedium,
            color: theme.palette.text.primary
          }}
        >
          File Compression
        </Typography>
        <Button
          variant="contained"
          startIcon={<CompressIcon />}
          onClick={handleCompress}
          disabled={compressing || files.length === 0}
          sx={{
            bgcolor: compressing ? 'primary.dark' : 'primary.main',
            '&:hover': {
              bgcolor: compressing ? 'primary.main' : 'primary.dark'
            }
          }}
        >
          {compressing ? (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              <CircularProgress size={16} color="inherit" />
              Compressing...
            </Box>
          ) : (
            'Compress Files'
          )}
        </Button>
      </Box>

      {compressedFile && (
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            p: 2,
            bgcolor: 'background.paper',
            borderRadius: 1,
            boxShadow: theme.shadows[1],
            mt: 2
          }}
        >
          <Typography
            variant="body1"
            sx={{
              display: '-webkit-box',
              WebkitBoxOrient: 'vertical',
              WebkitLineClamp: 2,
              overflow: 'hidden'
            }}
          >
            {compressedFile.name}
          </Typography>
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button
              variant="outlined"
              startIcon={<FileDownloadIcon />}
              onClick={handleDownload}
              disabled={!compressedFile}
            >
              Download
            </Button>
            <Button
              variant="outlined"
              color="error"
              startIcon={<DeleteIcon />}
              onClick={handleDelete}
              disabled={!compressedFile}
            >
              Delete
            </Button>
          </Box>
        </Box>
      )}
    </Box>
  );
};

export default FileCompression;
