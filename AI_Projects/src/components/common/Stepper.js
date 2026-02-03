import React from 'react';
import {
  Stepper as MuiStepper,
  Step,
  StepLabel,
  Box,
  Typography,
  useTheme
} from '@mui/material';

const Stepper = ({
  activeStep,
  steps,
  orientation = 'horizontal',
  alternativeLabel = false,
  children,
  ...props
}) => {
  const theme = useTheme();

  return (
    <Box sx={{ width: '100%' }}>
      <MuiStepper
        activeStep={activeStep}
        orientation={orientation}
        alternativeLabel={alternativeLabel}
        sx={{
          '& .MuiStepConnector-line': {
            borderColor: theme.palette.primary.main
          },
          '& .MuiStepIcon-root': {
            color: theme.palette.primary.main,
            '&.Mui-completed': {
              color: theme.palette.success.main
            }
          }
        }}
        {...props}
      >
        {steps.map((label, index) => (
          <Step key={index}>
            <StepLabel
              StepIconProps={{
                active: activeStep === index,
                completed: activeStep > index
              }}
            >
              <Typography
                variant="body1"
                sx={{
                  fontWeight: theme.typography.fontWeightMedium,
                  color: activeStep >= index
                    ? theme.palette.primary.main
                    : theme.palette.text.secondary
                }}
              >
                {label}
              </Typography>
            </StepLabel>
          </Step>
        ))}
      </MuiStepper>
      {children}
    </Box>
  );
};

export default Stepper;
