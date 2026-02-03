import React, { useState, useCallback } from 'react';
import {
  Box,
  Button,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectForm = ({
  onSubmit,
  onCancel,
  project = null,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: formSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const [formData, setFormData] = useState({
    name: project?.name || '',
    description: project?.description || '',
    status: project?.status || 'draft',
    type: project?.type || 'general'
  });

  const handleInputChange = useCallback((e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  }, []);

  const handleSubmit = useCallback(async (e) => {
    e.preventDefault();
    if (onSubmit) {
      onSubmit(formData);
    }
  }, [formData, onSubmit]);

  const handleCancel = useCallback(() => {
    if (onCancel) {
      onCancel();
    }
  }, [onCancel]);

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{
        p: 3,
        bgcolor: 'background.paper',
        borderRadius: 2,
        ...sx
      }}
      {...props}
    >
      <Typography
        variant="h5"
        sx={{
          mb: 3,
          fontWeight: theme.typography.fontWeightMedium,
          color: theme.palette.text.primary
        }}
      >
        {project ? 'Edit Project' : 'Create New Project'}
      </Typography>

      <TextField
        fullWidth
        label="Project Name"
        name="name"
        value={formData.name}
        onChange={handleInputChange}
        margin="normal"
        required
        disabled={isSaving}
      />

      <TextField
        fullWidth
        label="Description"
        name="description"
        value={formData.description}
        onChange={handleInputChange}
        margin="normal"
        multiline
        rows={4}
        disabled={isSaving}
      />

      <FormControl fullWidth margin="normal">
        <InputLabel>Status</InputLabel>
        <Select
          name="status"
          value={formData.status}
          onChange={handleInputChange}
          disabled={isSaving}
        >
          <MenuItem value="draft">Draft</MenuItem>
          <MenuItem value="active">Active</MenuItem>
          <MenuItem value="completed">Completed</MenuItem>
          <MenuItem value="archived">Archived</MenuItem>
        </Select>
      </FormControl>

      <FormControl fullWidth margin="normal">
        <InputLabel>Type</InputLabel>
        <Select
          name="type"
          value={formData.type}
          onChange={handleInputChange}
          disabled={isSaving}
        >
          <MenuItem value="general">General AI</MenuItem>
          <MenuItem value="image">Image Processing</MenuItem>
          <MenuItem value="text">Text Analysis</MenuItem>
          <MenuItem value="speech">Speech Recognition</MenuItem>
        </Select>
      </FormControl>

      <Box sx={{ display: 'flex', justifyContent: 'flex-end', gap: 2, mt: 3 }}>
        <Button
          variant="outlined"
          onClick={handleCancel}
          disabled={isSaving}
        >
          Cancel
        </Button>
        <Button
          type="submit"
          variant="contained"
          disabled={isSaving}
          sx={{
            bgcolor: theme.palette.primary.main,
            '&:hover': {
              bgcolor: theme.palette.primary.dark
            }
          }}
        >
          {isSaving ? 'Saving...' : (project ? 'Update Project' : 'Create Project')}
        </Button>
      </Box>
    </Box>
  );
};

export default AIProjectForm;
