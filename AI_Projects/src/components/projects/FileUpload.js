import React, { useState } from 'react';
import {
  Box,
  Button,
  Typography,
  Paper,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Alert
} from '@mui/material';
import { Delete, Info } from '@mui/icons-material';
import { uploadFile, deleteFile, listFiles } from '../../utils/fileUpload';
import { toast } from 'react-toastify';

const FileUpload = ({ projectId }) => {
  const [selectedFile, setSelectedFile] = useState(null);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [dialogOpen, setDialogOpen] = useState(false);
  const [selectedFileToDelete, setSelectedFileToDelete] = useState(null);

  const handleFileSelect = (e) => {
    const file = e.target.files[0];
    if (file) {
      setSelectedFile(file);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) return;

    try {
      setLoading(true);
      await uploadFile(selectedFile, projectId);
      setSelectedFile(null);
      await fetchFiles();
      toast.success('File uploaded successfully');
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (file) => {
    try {
      await deleteFile(file.id, projectId);
      await fetchFiles();
      toast.success('File deleted successfully');
    } catch (error) {
      setError(error.message);
    }
  };

  const fetchFiles = async () => {
    try {
      const files = await listFiles(projectId);
      setFiles(files);
    } catch (error) {
      setError(error.message);
    }
  };

  const handleDialogClose = () => {
    setDialogOpen(false);
    setSelectedFileToDelete(null);
  };

  const handleDeleteConfirm = async () => {
    if (selectedFileToDelete) {
      await handleDelete(selectedFileToDelete);
      handleDialogClose();
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Paper elevation={3} sx={{ p: 3 }}>
        <Typography variant="h6" gutterBottom>
          Project Files
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Box sx={{ mb: 3 }}>
          <Button
            variant="contained"
            component="label"
            disabled={loading}
          >
            {loading ? (
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <CircularProgress size={20} />
                Uploading...
              </Box>
            ) : (
              'Upload File'
            )}
            <input
              type="file"
              hidden
              onChange={handleFileSelect}
              disabled={loading}
            />
          </Button>

          {selectedFile && (
            <Typography variant="body2" color="textSecondary" sx={{ ml: 2 }}>
              Selected: {selectedFile.name}
            </Typography>
          )}
        </Box>

        <Button
          variant="outlined"
          onClick={handleUpload}
          disabled={!selectedFile || loading}
          sx={{ mb: 3 }}
        >
          Upload
        </Button>

        <List>
          {files.map((file) => (
            <ListItem key={file.id}>
              <ListItemText
                primary={file.name}
                secondary={
                  <Typography
                    variant="caption"
                    color="textSecondary"
                  >
                    {new Date(file.uploadedAt).toLocaleDateString()} - {file.size} bytes
                  </Typography>
                }
              />
              <ListItemSecondaryAction>
                <IconButton
                  edge="end"
                  onClick={() => {
                    setSelectedFileToDelete(file);
                    setDialogOpen(true);
                  }}
                >
                  <Delete />
                </IconButton>
              </ListItemSecondaryAction>
            </ListItem>
          ))}
        </List>
      </Paper>

      <Dialog
        open={dialogOpen}
        onClose={handleDialogClose}
      >
        <DialogTitle>Delete File</DialogTitle>
        <DialogContent>
          <Typography>
            Are you sure you want to delete this file?
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleDialogClose}>Cancel</Button>
          <Button onClick={handleDeleteConfirm} color="error">
            Delete
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default FileUpload;
