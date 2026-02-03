import React from 'react';
import {
  Box,
  Button,
  IconButton,
  Menu,
  MenuItem,
  useTheme,
  useMediaQuery,
  Tooltip
} from '@mui/material';
import {
  MoreVert as MoreIcon,
  PlayArrow as PlayIcon,
  Stop as StopIcon,
  Delete as DeleteIcon,
  Edit as EditIcon,
  Archive as ArchiveIcon,
  Share as ShareIcon
} from '@mui/icons-material';
import { useAIProject } from '../../contexts/AIProjectContext';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const AIProjectActions = ({
  project,
  onEdit,
  onDelete,
  onArchive,
  onShare,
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
      case 'edit':
        onEdit && onEdit(project);
        break;
      case 'delete':
        onDelete && onDelete(project.id);
        break;
      case 'archive':
        onArchive && onArchive(project.id);
        break;
      case 'share':
        onShare && onShare(project);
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
            onClick={() => handleAction('edit')}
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
              onClick={() => handleAction('archive')}
              disabled={isSaving}
            >
              Archive
            </Button>
            <Button
              variant="contained"
              startIcon={<ShareIcon />}
              onClick={() => handleAction('share')}
              disabled={isSaving}
            >
              Share
            </Button>
          </Box>
        );
      case 'completed':
        return (
          <Button
            variant="contained"
            startIcon={<ShareIcon />}
            onClick={() => handleAction('share')}
            disabled={isSaving}
          >
            Share Results
          </Button>
        );
      default:
        return null;
    }
  };

  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'flex-end',
        gap: 2,
        ...sx
      }}
      {...props}
    >
      {getActionButtons()}
      <Tooltip title="More actions">
        <IconButton
          onClick={handleMenuOpen}
          size="small"
          disabled={isSaving}
        >
          <MoreIcon />
        </IconButton>
      </Tooltip>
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
        <MenuItem
          onClick={() => handleAction('edit')}
          disabled={isSaving}
        >
          <EditIcon sx={{ mr: 1 }} />
          Edit
        </MenuItem>
        <MenuItem
          onClick={() => handleAction('archive')}
          disabled={isSaving}
        >
          <ArchiveIcon sx={{ mr: 1 }} />
          Archive
        </MenuItem>
        <MenuItem
          onClick={() => handleAction('share')}
          disabled={isSaving}
        >
          <ShareIcon sx={{ mr: 1 }} />
          Share
        </MenuItem>
        <MenuItem
          onClick={() => handleAction('delete')}
          disabled={isSaving}
        >
          <DeleteIcon sx={{ mr: 1 }} />
          Delete
        </MenuItem>
      </Menu>
    </Box>
  );
};

export default AIProjectActions;
