import React from 'react';
import {
  Tabs as MuiTabs,
  Tab as MuiTab,
  Box,
  Typography,
  useTheme
} from '@mui/material';

const Tabs = ({
  value,
  onChange,
  tabs,
  variant = 'fullWidth',
  textColor = 'primary',
  indicatorColor = 'primary',
  children,
  ...props
}) => {
  const theme = useTheme();

  return (
    <Box sx={{ width: '100%' }}>
      <Box sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <MuiTabs
          value={value}
          onChange={onChange}
          variant={variant}
          textColor={textColor}
          indicatorColor={indicatorColor}
          {...props}
        >
          {tabs.map((tab, index) => (
            <MuiTab
              key={index}
              label={tab.label}
              icon={tab.icon}
              iconPosition={tab.iconPosition || 'top'}
              sx={{
                textTransform: 'none',
                fontWeight: theme.typography.fontWeightMedium,
                fontSize: '1rem',
                minWidth: 100,
                '&.Mui-selected': {
                  fontWeight: theme.typography.fontWeightBold,
                },
              }}
            />
          ))}
        </MuiTabs>
      </Box>
      {children}
    </Box>
  );
};

export default Tabs;
