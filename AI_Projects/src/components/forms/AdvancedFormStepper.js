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

const AdvancedFormStepper = ({
  steps,
  onSubmit,
  initialValues = {},
  validationSchema = {},
  sx = {},
  ...props
}) => {
  const theme = useTheme();
  const [activeStep, setActiveStep] = useState(0);
  const [formData, setFormData] = useState(initialValues);
  const [errors, setErrors] = useState({});

  const handleNext = () => {
    const currentStep = steps[activeStep];
    const stepErrors = validateStep(currentStep);
    
    if (Object.keys(stepErrors).length === 0) {
      setActiveStep((prevStep) => prevStep + 1);
    } else {
      setErrors(stepErrors);
    }
  };

  const handleBack = () => {
    setActiveStep((prevStep) => prevStep - 1);
  };

  const handleReset = () => {
    setActiveStep(0);
    setFormData(initialValues);
    setErrors({});
  };

  const handleFormChange = (stepIndex, data) => {
    setFormData((prev) => ({
      ...prev,
      [stepIndex]: data
    }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const finalErrors = validateForm();
    
    if (Object.keys(finalErrors).length === 0) {
      onSubmit(formData);
      handleReset();
    } else {
      setErrors(finalErrors);
    }
  };

  const validateStep = (step) => {
    const stepData = formData[activeStep] || {};
    const stepErrors = {};
    
    if (validationSchema[step.id]) {
      Object.entries(validationSchema[step.id]).forEach(([field, validators]) => {
        validators.forEach((validator) => {
          if (!validator(stepData[field])) {
            stepErrors[field] = validator.message;
          }
        });
      });
    }
    
    return stepErrors;
  };

  const validateForm = () => {
    const allErrors = {};
    
    steps.forEach((step) => {
      const stepErrors = validateStep(step);
      Object.assign(allErrors, stepErrors);
    });
    
    return allErrors;
  };

  return (
    <Box sx={{ width: '100%', ...sx }} {...props}>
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
                  bgcolor: 'background.paper',
                  mb: 2
                }}
              >
                {step.content({
                  formData: formData[index] || {},
                  onChange: (data) => handleFormChange(index, data),
                  errors: errors[step.id] || {}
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
                      disabled={Object.keys(errors).length > 0}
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

export default AdvancedFormStepper;
