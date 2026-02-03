import React from 'react';
import {
  TextField,
  Box,
  Typography,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Checkbox,
  FormControlLabel,
  useTheme
} from '@mui/material';

const FormField = ({
  type = 'text',
  label,
  value,
  onChange,
  error = false,
  helperText,
  fullWidth = true,
  required = false,
  disabled = false,
  selectOptions = [],
  ...props
}) => {
  const theme = useTheme();

  const handleChange = (event) => {
    onChange(event.target.value);
  };

  switch (type) {
    case 'text':
    case 'email':
    case 'password':
      return (
        <Box sx={{ mb: 2 }}>
          <TextField
            fullWidth={fullWidth}
            label={label}
            type={type}
            value={value}
            onChange={handleChange}
            error={error}
            helperText={helperText}
            required={required}
            disabled={disabled}
            sx={{
              '& .MuiOutlinedInput-root': {
                '&.Mui-focused fieldset': {
                  borderColor: theme.palette.primary.main
                },
                '&.Mui-error fieldset': {
                  borderColor: theme.palette.error.main
                }
              }
            }}
            {...props}
          />
        </Box>
      );

    case 'select':
      return (
        <Box sx={{ mb: 2 }}>
          <FormControl
            fullWidth={fullWidth}
            error={error}
            sx={{
              '& .MuiOutlinedInput-root': {
                '&.Mui-focused fieldset': {
                  borderColor: theme.palette.primary.main
                },
                '&.Mui-error fieldset': {
                  borderColor: theme.palette.error.main
                }
              }
            }}
          >
            <InputLabel>{label}</InputLabel>
            <Select
              value={value}
              onChange={handleChange}
              label={label}
              required={required}
              disabled={disabled}
              {...props}
            >
              {selectOptions.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          {error && helperText && (
            <Typography
              variant="caption"
              color="error"
              sx={{ mt: 1 }}
            >
              {helperText}
            </Typography>
          )}
        </Box>
      );

    case 'checkbox':
      return (
        <Box sx={{ mb: 2 }}>
          <FormControlLabel
            control={
              <Checkbox
                checked={value}
                onChange={handleChange}
                disabled={disabled}
                {...props}
              />
            }
            label={label}
            required={required}
          />
          {error && helperText && (
            <Typography
              variant="caption"
              color="error"
              sx={{ mt: 1 }}
            >
              {helperText}
            </Typography>
          )}
        </Box>
      );

    default:
      return null;
  }
};

export default FormField;
