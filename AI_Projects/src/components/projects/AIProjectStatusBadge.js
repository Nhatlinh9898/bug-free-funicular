import React from 'react';
import {
  Box,
  Chip,
  useTheme,
  useMediaQuery,
  styled
} from '@mui/material';
import { useAdvancedAnimation } from '../../hooks/useAdvancedAnimation';

const StatusBadge = styled(Chip)(({ theme, status }) => ({
  '& .MuiChip-label': {
    fontWeight: theme.typography.fontWeightMedium
  },
  backgroundColor: theme.palette[getStatusColor(status)].light,
  color: theme.palette[getStatusColor(status)].contrastText,
  '&:hover': {
    backgroundColor: theme.palette[getStatusColor(status)].main
  }
}));

const getStatusColor = (status) => {
  switch (status.toLowerCase()) {
    case 'active':
      return 'success';
    case 'draft':
      return 'warning';
    case 'completed':
      return 'primary';
    case 'archived':
      return 'grey';
    default:
      return 'default';
  }
};

const getStatusIcon = (status) => {
  switch (status.toLowerCase()) {
    case 'active':
      return 'bolt';
    case 'draft':
      return 'edit';
    case 'completed':
      return 'check_circle';
    case 'archived':
      return 'archive';
    default:
      return 'help';
  }
};

const AIProjectStatusBadge = ({
  status,
  onClick,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));
  const { springProps: badgeSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        ...sx
      }}
      {...props}
    >
      <StatusBadge
        label={status}
        icon={getStatusIcon(status)}
        onClick={onClick}
        size="small"
        variant="outlined"
      />
    </Box>
  );
};

export default AIProjectStatusBadge;
