import React, { useState, useEffect } from 'react';
import {
  Stepper,
  Step,
  StepLabel,
  StepContent,
  Button,
  Paper,
  Typography,
  Box,
  useTheme
} from '@mui/material';

const FormWizard = ({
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
        orientation="vertical"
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
            <StepContent>
              <Paper
                square
                variant="outlined"
                sx={{
                  p: 3,
                  bgcolor: 'background.paper'
                }}
              >
                {step.content({
                  formData: formData[index] || {},
                  onChange: (data) => handleFormChange(index, data)
                })}
              </Paper>
              <Box sx={{ mb: 2 }}>
                <div>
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
                </div>
              </Box>
            </StepContent>
          </Step>
        ))}
      </Stepper>
      {activeStep === steps.length && (
        <Paper
          square
          variant="outlined"
          sx={{ p: 3, bgcolor: 'background.paper' }}
        >
          <Typography>All steps completed</Typography>
          <Button onClick={handleReset} sx={{ mt: 1, mr: 1 }}>
            Reset
          </Button>
        </Paper>
      )}
    </Box>
  );
};

export default FormWizard;
