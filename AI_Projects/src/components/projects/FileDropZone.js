import React from 'react';
import {
  Box,
  Typography,
  Button,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useDropzone } from 'react-dropzone';
import {
  CloudUpload as CloudUploadIcon,
  FileUpload as FileUploadIcon
} from '@mui/icons-material';

const FileDropZone = ({
  onDrop,
  accept = '*/*',
  multiple = false,
  maxSize = 1024 * 1024 * 5,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    accept,
    multiple,
    maxSize,
    onDrop
  });

  return (
    <Box
      {...getRootProps()}
      sx={{
        border: 2,
        borderColor: isDragActive ? 'primary.main' : 'grey.300',
        borderRadius: 2,
        p: 4,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 2,
        transition: theme.transitions.create(['border-color', 'box-shadow']),
        '&:hover': {
          borderColor: 'primary.main',
          boxShadow: theme.shadows[3]
        },
        ...sx
      }}
      {...props}
    >
      <input {...getInputProps()} />
      <CloudUploadIcon
        sx={{
          fontSize: isSmallScreen ? 40 : 60,
          color: isDragActive ? 'primary.main' : 'grey.500'
        }}
      />
      <Typography
        variant="h6"
        component="h2"
        sx={{
          color: isDragActive ? 'primary.main' : 'text.primary'
        }}
      >
        Drop files here or click to upload
      </Typography>
      <Typography
        variant="body2"
        color="text.secondary"
        sx={{
          textAlign: 'center',
          maxWidth: 400
        }}
      >
        {accept.includes('image/*') && 'Images'}
        {accept.includes('application/pdf') && 'PDFs'}
        {accept.includes('text/*') && 'Text files'}
        {accept.includes('application/msword') && 'Word documents'}
        {accept.includes('application/vnd.openxmlformats-officedocument.wordprocessingml.document') && 'Word documents'}
        {accept.includes('*/*') && 'Any files'}
        {accept.includes('image/*') && accept.includes('application/pdf') && 'Images and PDFs'}
        {accept.includes('image/*') && accept.includes('text/*') && 'Images and Text files'}
      </Typography>
      <Button
        variant="contained"
        component="label"
        startIcon={<FileUploadIcon />}
        sx={{
          mt: 2,
          bgcolor: isDragActive ? 'primary.dark' : 'primary.main',
          '&:hover': {
            bgcolor: isDragActive ? 'primary.main' : 'primary.dark'
          }
        }}
      >
        Select Files
      </Button>
    </Box>
  );
};

export default FileDropZone;
