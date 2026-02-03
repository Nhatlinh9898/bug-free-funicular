import React from 'react';
import {
  Box,
  Button,
  IconButton,
  Menu,
  MenuItem,
  useTheme,
  useMediaQuery,
  styled
} from '@mui/material';
import {
  MoreVert as MoreIcon,
  PlayArrow as PlayIcon,
  Stop as StopIcon,
  Delete as DeleteIcon,
  Edit as EditIcon,
  Archive as ArchiveIcon,
  Share as ShareIcon,
  Download as DownloadIcon,
  Settings as SettingsIcon
} from '@mui/icons-material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const ActionsBar = styled(Box)(({ theme }) => ({
  p: 2,
  bgcolor: 'background.paper',
  borderRadius: 2,
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'flex-end',
  gap: 2,
  transition: 'transform 0.2s ease-in-out',
  '&:hover': {
    transform: 'translateY(-4px)',
    boxShadow: theme.shadows[8]
  }
}));

const AIProjectActionsBar = ({
  project,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { isSaving } = useAIProject();
  const { springProps: actionsSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const [anchorEl, setAnchorEl] = React.useState(null);
  const open = Boolean(anchorEl);

  const handleMenuOpen = (event) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  const handleAction = (action) => {
    handleMenuClose();
    switch (action) {
      case 'play':
        // Implement play logic
        break;
      case 'stop':
        // Implement stop logic
        break;
      case 'delete':
        // Implement delete logic
        break;
      case 'edit':
        // Implement edit logic
        break;
      case 'archive':
        // Implement archive logic
        break;
      case 'share':
        // Implement share logic
        break;
      case 'download':
        // Implement download logic
        break;
      case 'settings':
        // Implement settings logic
        break;
      default:
        break;
    }
  };

  const getActionButtons = () => {
    switch (project.status.toLowerCase()) {
      case 'draft':
        return (
          <Button
            variant="contained"
            startIcon={<PlayIcon />}
            onClick={() => handleAction('play')}
            disabled={isSaving}
          >
            Start Project
          </Button>
        );
      case 'active':
        return (
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button
              variant="contained"
              color="error"
              startIcon={<StopIcon />}
              onClick={() => handleAction('stop')}
              disabled={isSaving}
            >
              Stop
            </Button>
            <Button
              variant="contained"
              startIcon={<ArchiveIcon />}
              onClick={() => handleAction('archive')}
              disabled={isSaving}
            >
              Archive
            </Button>
          </Box>
        );
      case 'completed':
        return (
          <Button
            variant="contained"
            startIcon={<DownloadIcon />}
            onClick={() => handleAction('download')}
            disabled={isSaving}
          >
            Download Results
          </Button>
        );
      default:
        return null;
    }
  };

  return (
    <ActionsBar
      sx={{
        ...sx
      }}
      {...props}
    >
      {getActionButtons()}
      <IconButton
        onClick={handleMenuOpen}
        size="small"
        disabled={isSaving}
      >
        <MoreIcon />
      </IconButton>
      <Menu
        anchorEl={anchorEl}
        open={open}
        onClose={handleMenuClose}
        anchorOrigin={{
          vertical: 'bottom',
          horizontal: 'right'
        }}
        transformOrigin={{
          vertical: 'top',
          horizontal: 'right'
        }}
      >
        <MenuItem onClick={() => handleAction('edit')} disabled={isSaving}>
          <EditIcon sx={{ mr: 1 }} />
          Edit
        </MenuItem>
        <MenuItem onClick={() => handleAction('archive')} disabled={isSaving}>
          <ArchiveIcon sx={{ mr: 1 }} />
          Archive
        </MenuItem>
        <MenuItem onClick={() => handleAction('share')} disabled={isSaving}>
          <ShareIcon sx={{ mr: 1 }} />
          Share
        </MenuItem>
        <MenuItem onClick={() => handleAction('download')} disabled={isSaving}>
          <DownloadIcon sx={{ mr: 1 }} />
          Download
        </MenuItem>
        <MenuItem onClick={() => handleAction('settings')} disabled={isSaving}>
          <SettingsIcon sx={{ mr: 1 }} />
          Settings
        </MenuItem>
        <MenuItem onClick={() => handleAction('delete')} disabled={isSaving}>
          <DeleteIcon sx={{ mr: 1 }} />
          Delete
        </MenuItem>
      </Menu>
    </ActionsBar>
  );
};

export default AIProjectActionsBar;
