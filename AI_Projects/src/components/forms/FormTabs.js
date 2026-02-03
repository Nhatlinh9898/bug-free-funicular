import React, { useState } from 'react';
import {
  Tabs as MuiTabs,
  Tab as MuiTab,
  Box,
  Typography,
  useTheme
} from '@mui/material';

const FormTabs = ({
  tabs,
  children,
  initialTab = 0,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const [currentTab, setCurrentTab] = useState(initialTab);

  const handleChange = (event, newValue) => {
    setCurrentTab(newValue);
  };

  return (
    <Box sx={{ width: '100%', ...sx }} {...props}>
      <Box sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <MuiTabs
          value={currentTab}
          onChange={handleChange}
          sx={{
            '& .MuiTabs-indicator': {
              backgroundColor: theme.palette.primary.main
            },
            '& .MuiTab-root': {
              textTransform: 'none',
              fontWeight: theme.typography.fontWeightMedium,
              fontSize: '1rem',
              minWidth: 100,
              '&.Mui-selected': {
                fontWeight: theme.typography.fontWeightBold,
              },
            }
          }}
        >
          {tabs.map((tab, index) => (
            <MuiTab
              key={index}
              label={
                <Typography
                  variant="body1"
                  sx={{
                    color: currentTab === index
                      ? theme.palette.primary.main
                      : 'inherit'
                  }}
                >
                  {tab}
                </Typography>
              }
            />
          ))}
        </MuiTabs>
      </Box>

      {children(currentTab)}
    </Box>
  );
};

export default FormTabs;
