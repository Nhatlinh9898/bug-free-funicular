import React from 'react';
import {
  Box,
  Button,
  IconButton,
  Typography,
  useTheme,
  useMediaQuery,
  Tooltip
} from '@mui/material';
import {
  Add as AddIcon,
  FilterList as FilterIcon,
  Search as SearchIcon,
  Sort as SortIcon
} from '@mui/icons-material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectToolbar = ({
  onFilter,
  onSort,
  onSearch,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: toolbarSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(-20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const handleCreateProject = () => {
    // Implement create project logic
  };

  return (
    <Box
      sx={{
        p: 2,
        bgcolor: 'background.paper',
        borderBottom: `1px solid ${theme.palette.divider}`,
        ...sx
      }}
      {...props}
    >
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: 2
        }}
      >
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 2,
            flex: 1,
            minWidth: 0
          }}
        >
          <Typography
            variant="h6"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              color: theme.palette.text.primary,
              flex: 1
            }}
          >
            AI Projects
          </Typography>

          <Box
            sx={{
              display: 'flex',
              alignItems: 'center',
              gap: 1
            }}
          >
            <Tooltip title="Filter">
              <IconButton
                onClick={onFilter}
                size="small"
                disabled={isSaving}
              >
                <FilterIcon />
              </IconButton>
            </Tooltip>
            <Tooltip title="Sort">
              <IconButton
                onClick={onSort}
                size="small"
                disabled={isSaving}
              >
                <SortIcon />
              </IconButton>
            </Tooltip>
            <Tooltip title="Search">
              <IconButton
                onClick={onSearch}
                size="small"
                disabled={isSaving}
              >
                <SearchIcon />
              </IconButton>
            </Tooltip>
          </Box>
        </Box>

        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 1
          }}
        >
          <Button
            variant="outlined"
            startIcon={<AddIcon />}
            onClick={handleCreateProject}
            disabled={isSaving}
          >
            New Project
          </Button>
        </Box>
      </Box>
    </Box>
  );
};

export default AIProjectToolbar;
