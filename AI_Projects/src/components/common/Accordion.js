import React from 'react';
import {
  Accordion as MuiAccordion,
  AccordionSummary,
  AccordionDetails,
  Typography,
  Box,
  useTheme
} from '@mui/material';
import { ExpandMore as ExpandMoreIcon } from '@mui/icons-material';

const Accordion = ({
  expanded,
  onChange,
  title,
  icon,
  children,
  ...props
}) => {
  const theme = useTheme();

  return (
    <MuiAccordion
      expanded={expanded}
      onChange={onChange}
      {...props}
      sx={{
        borderRadius: 1,
        boxShadow: theme.shadows[1],
        '&:before': {
          display: 'none'
        },
        '&:hover': {
          boxShadow: theme.shadows[2]
        }
      }}
    >
      <AccordionSummary
        expandIcon={<ExpandMoreIcon />}
        sx={{
          backgroundColor: theme.palette.background.paper,
          borderRadius: 1,
          '&.Mui-expanded': {
            minHeight: 48,
            backgroundColor: theme.palette.action.hover
          }
        }}
      >
        {icon && (
          <Box
            component="span"
            sx={{
              mr: 1,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: 24,
              height: 24,
              color: theme.palette.primary.main
            }}
          >
            {icon}
          </Box>
        )}
        <Typography
          variant="subtitle1"
          sx={{
            fontWeight: theme.typography.fontWeightMedium,
            color: theme.palette.text.primary
          }}
        >
          {title}
        </Typography>
      </AccordionSummary>
      <AccordionDetails
        sx={{
          p: 2,
          backgroundColor: theme.palette.background.paper
        }}
      >
        {children}
      </AccordionDetails>
    </MuiAccordion>
  );
};

export default Accordion;
