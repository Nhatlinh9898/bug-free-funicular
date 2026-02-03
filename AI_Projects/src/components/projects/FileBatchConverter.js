import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  LinearProgress,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useFileProcessor } from '../../hooks/useFileProcessor';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const FileBatchConverter = ({
  files,
  onConvert,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const [converting, setConverting] = useState(false);
  const [progress, setProgress] = useState(0);
  const [currentFile, setCurrentFile] = useState(null);
  const [error, setError] = useState(null);
  const [selectedFormat, setSelectedFormat] = useState('');

  const { springProps: convertSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const { processFiles } = useFileProcessor({
    onProcess: (results) => {
      onConvert(results, selectedFormat);
      setConverting(false);
      setError(null);
    },
    onProgress: ({ file, index, totalFiles, progress, status }) => {
      setCurrentFile(file);
      setProgress(((index + 1) / totalFiles) * 100);
    },
    onError: (error) => {
      setError(error);
      setConverting(false);
    }
  });

  const getAvailableFormats = useCallback(() => {
    if (files.length === 0) return [];
    
    // Get common formats based on file types
    const formats = new Set();
    files.forEach(file => {
      const name = file.name.toLowerCase();
      if (name.endsWith('.pdf')) {
        formats.add('docx');
        formats.add('txt');
        formats.add('jpg');
      }
      if (name.endsWith('.doc') || name.endsWith('.docx')) {
        formats.add('pdf');
        formats.add('txt');
      }
      if (name.endsWith('.txt')) {
        formats.add('pdf');
        formats.add('docx');
      }
      if (name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.png')) {
        formats.add('pdf');
      }
    });
    
    return Array.from(formats);
  }, [files]);

  const handleConvert = useCallback(async () => {
    if (files.length === 0 || !selectedFormat) return;

    setConverting(true);
    setError(null);
    setCurrentFile(null);
    setProgress(0);

    try {
      await processFiles(files);
    } catch (error) {
      setError(error);
    }
  }, [files, selectedFormat, processFiles]);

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
          Batch Conversion
        </Typography>
        <Box sx={{ display: 'flex', gap: 2 }}>
          <FormControl sx={{ minWidth: 120 }}>
            <InputLabel>Format</InputLabel>
            <Select
              value={selectedFormat}
              label="Format"
              onChange={(e) => setSelectedFormat(e.target.value)}
              disabled={converting || formats.length === 0}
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
            onClick={handleConvert}
            disabled={converting || formats.length === 0 || !selectedFormat}
            sx={{
              bgcolor: converting ? 'primary.dark' : 'primary.main',
              '&:hover': {
                bgcolor: converting ? 'primary.main' : 'primary.dark'
              }
            }}
          >
            {converting ? (
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <Typography variant="button">Converting...</Typography>
                <LinearProgress
                  variant="determinate"
                  value={progress}
                  sx={{ width: 100 }}
                />
              </Box>
            ) : (
              'Convert Files'
            )}
          </Button>
        </Box>
      </Box>

      {error && (
        <Box
          sx={{
            bgcolor: 'error.light',
            p: 2,
            borderRadius: 1,
            mb: 2
          }}
        >
          <Typography color="error.main">{error.message}</Typography>
        </Box>
      )}

      {currentFile && (
        <Box
          sx={{
            bgcolor: 'background.paper',
            p: 2,
            borderRadius: 1,
            boxShadow: theme.shadows[1],
            mb: 2
          }}
        >
          <Typography variant="body1">
            Converting: {currentFile.name}
          </Typography>
          <LinearProgress
            variant="determinate"
            value={progress}
            sx={{ my: 1 }}
          />
        </Box>
      )}
    </Box>
  );
};

export default FileBatchConverter;
