import React from 'react';
import {
  Tooltip as MuiTooltip,
  Typography,
  Box,
  useTheme
} from '@mui/material';

const Tooltip = ({
  title,
  placement = 'top',
  arrow = true,
  children,
  ...props
}) => {
  const theme = useTheme();

  return (
    <MuiTooltip
      placement={placement}
      arrow={arrow}
      title={
        <Box
          sx={{
            p: 1,
            bgcolor: theme.palette.background.paper,
            borderRadius: 1,
            boxShadow: theme.shadows[1],
            maxWidth: 200,
            wordBreak: 'break-word'
          }}
        >
          <Typography variant="body2" color="textPrimary">
            {title}
          </Typography>
        </Box>
      }
      {...props}
    >
      {children}
    </MuiTooltip>
  );
};

export default Tooltip;
