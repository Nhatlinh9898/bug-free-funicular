import React from 'react';
import {
  Grid,
  Box,
  Typography,
  useTheme,
  useMediaQuery
} from '@mui/material';

const FormGrid = ({
  children,
  columns = 2,
  spacing = 2,
  header,
  divider = true,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

  return (
    <Box sx={{ mb: 3, ...sx }} {...props}>
      {header && (
        <Box sx={{ mb: 2 }}>
          <Typography
            variant="h6"
            component="h2"
            sx={{
              fontWeight: theme.typography.fontWeightMedium,
              color: theme.palette.primary.main
            }}
          >
            {header}
          </Typography>
        </Box>
      )}
      <Grid
        container
        spacing={spacing}
        sx={{
          '& .MuiGrid-item': {
            width: `calc(100% / ${columns})`
          }
        }}
      >
        {React.Children.map(children, (child, index) => (
          <Grid item key={index}>
            <Box
              sx={{
                p: isSmallScreen ? 1 : 2,
                bgcolor: 'background.paper',
                borderRadius: 1,
                boxShadow: theme.shadows[1]
              }}
            >
              {child}
            </Box>
          </Grid>
        ))}
      </Grid>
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

export default FormGrid;
