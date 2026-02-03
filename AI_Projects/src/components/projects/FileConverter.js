import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Typography,
  CircularProgress,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  FileCopy as FileCopyIcon,
  FileDownload as FileDownloadIcon,
  Delete as DeleteIcon
} from '@mui/icons-material';
import { useSnackbar } from 'notistack';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';

const FileConverter = ({
  file,
  onConvert,
  onDownload,
  onDelete,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { enqueueSnackbar } = useSnackbar();
  const [converting, setConverting] = useState(false);
  const [convertedFile, setConvertedFile] = useState(null);
  const [selectedFormat, setSelectedFormat] = useState('');

  const { springProps: convertSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const getAvailableFormats = useCallback(() => {
    if (!file) return [];
    const name = file.name.toLowerCase();
    
    if (name.endsWith('.pdf')) {
      return ['docx', 'txt', 'jpg'];
    }
    if (name.endsWith('.doc') || name.endsWith('.docx')) {
      return ['pdf', 'txt'];
    }
    if (name.endsWith('.txt')) {
      return ['pdf', 'docx'];
    }
    if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
      return ['pdf'];
    }
    return [];
  }, [file]);

  const handleConvert = useCallback(async () => {
    if (!file || !selectedFormat) {
      enqueueSnackbar('Please select a file and format', { variant: 'warning' });
      return;
    }

    setConverting(true);
    try {
      const converted = await onConvert(file, selectedFormat);
      setConvertedFile(converted);
      enqueueSnackbar('File converted successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to convert file', { variant: 'error' });
    } finally {
      setConverting(false);
    }
  }, [file, selectedFormat, onConvert, enqueueSnackbar]);

  const handleDownload = useCallback(async () => {
    if (!convertedFile) {
      enqueueSnackbar('No converted file available', { variant: 'warning' });
      return;
    }

    try {
      await onDownload(convertedFile);
      enqueueSnackbar('File downloaded successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to download file', { variant: 'error' });
    }
  }, [convertedFile, onDownload, enqueueSnackbar]);

  const handleDelete = useCallback(async () => {
    if (!convertedFile) {
      enqueueSnackbar('No converted file available', { variant: 'warning' });
      return;
    }

    try {
      await onDelete(convertedFile);
      setConvertedFile(null);
      enqueueSnackbar('File deleted successfully', { variant: 'success' });
    } catch (error) {
      enqueueSnackbar('Failed to delete file', { variant: 'error' });
    }
  }, [convertedFile, onDelete, enqueueSnackbar]);

  const formats = getAvailableFormats();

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
          File Converter
        </Typography>
        <Box sx={{ display: 'flex', gap: 2 }}>
          <FormControl sx={{ minWidth: 120 }}>
            <InputLabel>Format</InputLabel>
            <Select
              value={selectedFormat}
              label="Format"
              onChange={(e) => setSelectedFormat(e.target.value)}
              disabled={!file || formats.length === 0}
            >
              {formats.map((format) => (
                <MenuItem key={format} value={format}>
                  {format.toUpperCase()}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          <Button
            variant="contained"
            startIcon={<FileCopyIcon />}
            onClick={handleConvert}
            disabled={converting || !file || !selectedFormat}
            sx={{
              bgcolor: converting ? 'primary.dark' : 'primary.main',
              '&:hover': {
                bgcolor: converting ? 'primary.main' : 'primary.dark'
              }
            }}
          >
            {converting ? (
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <CircularProgress size={16} color="inherit" />
                Converting...
              </Box>
            ) : (
              'Convert File'
            )}
          </Button>
        </Box>
      </Box>

      {convertedFile && (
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
            {convertedFile.name}
          </Typography>
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button
              variant="outlined"
              startIcon={<FileDownloadIcon />}
              onClick={handleDownload}
              disabled={!convertedFile}
            >
              Download
            </Button>
            <Button
              variant="outlined"
              color="error"
              startIcon={<DeleteIcon />}
              onClick={handleDelete}
              disabled={!convertedFile}
            >
              Delete
            </Button>
          </Box>
        </Box>
      )}
    </Box>
  );
};

export default FileConverter;
