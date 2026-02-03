import React, { useState } from 'react';
import {
  Box,
  Button,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Checkbox,
  FormGroup,
  FormControlLabel,
  useTheme,
  useMediaQuery
} from '@mui/material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectFilter = ({
  onFilter,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { projectSpring } = useAIProject();
  const { springProps: filterSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const [filters, setFilters] = useState({
    search: '',
    status: 'all',
    type: 'all',
    showArchived: false
  });

  const handleFilterChange = (field) => (event) => {
    setFilters(prev => ({
      ...prev,
      [field]: event.target.value
    }));
  };

  const handleCheckboxChange = (event) => {
    setFilters(prev => ({
      ...prev,
      showArchived: event.target.checked
    }));
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    if (onFilter) {
      onFilter(filters);
    }
  };

  const resetFilters = () => {
    setFilters({
      search: '',
      status: 'all',
      type: 'all',
      showArchived: false
    });
    if (onFilter) {
      onFilter({});
    }
  };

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
      <Box
        sx={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: 2,
          mb: 2
        }}
      >
        <TextField
          label="Search"
          name="search"
          value={filters.search}
          onChange={handleFilterChange('search')}
          size="small"
          sx={{ flex: 1 }}
        />

        <FormControl size="small" sx={{ minWidth: 120 }}>
          <InputLabel>Status</InputLabel>
          <Select
            value={filters.status}
            onChange={handleFilterChange('status')}
            label="Status"
          >
            <MenuItem value="all">All</MenuItem>
            <MenuItem value="draft">Draft</MenuItem>
            <MenuItem value="active">Active</MenuItem>
            <MenuItem value="completed">Completed</MenuItem>
            <MenuItem value="archived">Archived</MenuItem>
          </Select>
        </FormControl>

        <FormControl size="small" sx={{ minWidth: 120 }}>
          <InputLabel>Type</InputLabel>
          <Select
            value={filters.type}
            onChange={handleFilterChange('type')}
            label="Type"
          >
            <MenuItem value="all">All</MenuItem>
            <MenuItem value="general">General AI</MenuItem>
            <MenuItem value="image">Image Processing</MenuItem>
            <MenuItem value="text">Text Analysis</MenuItem>
            <MenuItem value="speech">Speech Recognition</MenuItem>
          </Select>
        </FormControl>

        <FormGroup>
          <FormControlLabel
            control={
              <Checkbox
                checked={filters.showArchived}
                onChange={handleCheckboxChange}
              />
            }
            label="Show Archived"
          />
        </FormGroup>
      </Box>

      <Box sx={{ display: 'flex', justifyContent: 'flex-end', gap: 1 }}>
        <Button
          variant="outlined"
          onClick={resetFilters}
        >
          Reset
        </Button>
        <Button
          type="submit"
          variant="contained"
        >
          Apply Filters
        </Button>
      </Box>
    </Box>
  );
};

export default AIProjectFilter;
