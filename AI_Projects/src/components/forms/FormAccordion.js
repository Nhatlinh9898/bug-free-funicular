import React, { useState } from 'react';
import {
  Accordion as MuiAccordion,
  AccordionSummary,
  AccordionDetails,
  Typography,
  Box,
  useTheme
} from '@mui/material';
import { ExpandMore as ExpandMoreIcon } from '@mui/icons-material';

const FormAccordion = ({
  sections,
  defaultExpanded = false,
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const [expanded, setExpanded] = useState(defaultExpanded ? sections[0].id : false);

  const handleChange = (panel) => (event, isExpanded) => {
    setExpanded(isExpanded ? panel : false);
  };

  return (
    <Box sx={{ width: '100%', ...sx }} {...props}>
      {sections.map((section) => (
        <MuiAccordion
          key={section.id}
          expanded={expanded === section.id}
          onChange={handleChange(section.id)}
          sx={{
            '&:before': {
              display: 'none'
            },
            borderRadius: 1,
            boxShadow: theme.shadows[1],
            '&.Mui-expanded': {
              boxShadow: theme.shadows[2]
            }
          }}
        >
          <AccordionSummary
            expandIcon={<ExpandMoreIcon />}
            sx={{
              backgroundColor: theme.palette.background.paper,
              '&.Mui-expanded': {
                minHeight: 48,
                backgroundColor: theme.palette.action.hover
              }
            }}
          >
            <Typography
              variant="subtitle1"
              sx={{
                fontWeight: theme.typography.fontWeightMedium,
                color: theme.palette.text.primary
              }}
            >
              {section.title}
            </Typography>
          </AccordionSummary>
          <AccordionDetails
            sx={{
              p: 2,
              backgroundColor: theme.palette.background.paper
            }}
          >
            {section.content}
          </AccordionDetails>
        </MuiAccordion>
      ))}
    </Box>
  );
};

export default FormAccordion;
