import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  LinearProgress,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useFileProcessor } from '../../hooks/useFileProcessor';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const FileBatchProcessor = ({
  files,
  onProcess,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const [processing, setProcessing] = useState(false);
  const [progress, setProgress] = useState(0);
  const [currentFile, setCurrentFile] = useState(null);
  const [error, setError] = useState(null);

  const { springProps: progressSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const { processFiles } = useFileProcessor({
    onProcess: (results) => {
      onProcess(results);
      setProcessing(false);
      setError(null);
    },
    onProgress: ({ file, index, totalFiles, progress, status }) => {
      setCurrentFile(file);
      setProgress(((index + 1) / totalFiles) * 100);
    },
    onError: (error) => {
      setError(error);
      setProcessing(false);
    }
  });

  const handleProcess = useCallback(async () => {
    if (files.length === 0) return;

    setProcessing(true);
    setError(null);
    setCurrentFile(null);
    setProgress(0);

    try {
      await processFiles(files);
    } catch (error) {
      setError(error);
    }
  }, [files, processFiles]);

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
          Batch Processing
        </Typography>
        <Button
          variant="contained"
          onClick={handleProcess}
          disabled={processing || files.length === 0}
          sx={{
            bgcolor: processing ? 'primary.dark' : 'primary.main',
            '&:hover': {
              bgcolor: processing ? 'primary.main' : 'primary.dark'
            }
          }}
        >
          {processing ? (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              <Typography variant="button">Processing...</Typography>
              <LinearProgress
                variant="determinate"
                value={progress}
                sx={{ width: 100 }}
              />
            </Box>
          ) : (
            'Process Files'
          )}
        </Button>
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
            Processing: {currentFile.name}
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

export default FileBatchProcessor;
