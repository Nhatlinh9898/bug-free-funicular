import React from 'react';
import {
  Box,
  Typography,
  Divider,
  useTheme,
  useMediaQuery
} from '@mui/material';

const FormSection = ({
  title,
  subtitle,
  children,
  divider = true,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  return (
    <Box
      sx={{
        ...sx,
        p: isSmallScreen ? 2 : 3,
        bgcolor: 'background.paper',
        borderRadius: 1,
        boxShadow: theme.shadows[1],
        mb: 3
      }}
      {...props}
    >
      <Typography
        variant="h6"
        component="h2"
        sx={{
          mb: 1,
          fontWeight: theme.typography.fontWeightMedium,
          color: theme.palette.primary.main
        }}
      >
        {title}
      </Typography>
      {subtitle && (
        <Typography
          variant="body2"
          color="text.secondary"
          sx={{ mb: 2 }}
        >
          {subtitle}
        </Typography>
      )}
      {children}
      {divider && (
        <Divider
          sx={{
            my: 2,
            borderColor: theme.palette.divider
          }}
        />
      )}
    </Box>
  );
};

export default FormSection;
