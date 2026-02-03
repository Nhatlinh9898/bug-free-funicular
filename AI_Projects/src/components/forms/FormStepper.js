import React, { useState, useEffect } from 'react';
import {
  Stepper,
  Step,
  StepLabel,
  StepContent,
  Button,
  Typography,
  Box,
  Paper,
  useTheme
} from '@mui/material';

const FormStepper = ({
  steps,
  onSubmit,
  initialValues = {},
  ...props
}) => {
  const theme = useTheme();
  const [activeStep, setActiveStep] = useState(0);
  const [formData, setFormData] = useState(initialValues);

  const handleNext = () => {
    setActiveStep((prevStep) => prevStep + 1);
  };

  const handleBack = () => {
    setActiveStep((prevStep) => prevStep - 1);
  };

  const handleReset = () => {
    setActiveStep(0);
    setFormData(initialValues);
  };

  const handleFormChange = (stepIndex, data) => {
    setFormData((prev) => ({
      ...prev,
      [stepIndex]: data
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit(formData);
  };

  return (
    <Box sx={{ width: '100%' }} {...props}>
      <Stepper
        activeStep={activeStep}
        orientation="horizontal"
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
      >
        {steps.map((step, index) => (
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
                {step.label}
              </Typography>
            </StepLabel>
          </Step>
        ))}
      </Stepper>

      <Paper
        square
        variant="outlined"
        sx={{
          p: 3,
          bgcolor: 'background.paper',
          mt: 3
        }}
      >
        {steps[activeStep].content({
          formData: formData[activeStep] || {},
          onChange: (data) => handleFormChange(activeStep, data)
        })}

        <Box sx={{ display: 'flex', justifyContent: 'flex-end', mt: 3 }}>
          <Button
            disabled={activeStep === 0}
            onClick={handleBack}
            sx={{ mr: 1 }}
          >
            Back
          </Button>
          {activeStep === steps.length - 1 ? (
            <Button
              variant="contained"
              onClick={handleSubmit}
            >
              Submit
            </Button>
          ) : (
            <Button
              variant="contained"
              onClick={handleNext}
            >
              Next
            </Button>
          )}
        </Box>
      </Paper>
    </Box>
  );
};

export default FormStepper;
