import { useState, useCallback } from 'react';
import { validate, validationRules } from '../utils/FormValidator';

export const useForm = (initialValues, validationSchema = {}) => {
  const [values, setValues] = useState(initialValues);
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [touched, setTouched] = useState({});

  const handleChange = useCallback((e) => {
    const { name, value } = e.target;
    setValues(prev => ({
      ...prev,
      [name]: value
    }));
    
    // Clear error if exists
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  }, [errors]);

  const handleBlur = useCallback((e) => {
    const { name } = e.target;
    setTouched(prev => ({
      ...prev,
      [name]: true
    }));

    // Validate on blur
    if (validationSchema[name]) {
      const validation = validate(values[name], validationSchema[name]);
      setErrors(prev => ({
        ...prev,
        [name]: validation.errorMessage
      }));
    }
  }, [values, validationSchema]);

  const handleSubmit = useCallback((callback) => {
    return (e) => {
      e.preventDefault();
      setIsSubmitting(true);

      // Validate all fields
      const validationErrors = {};
      Object.entries(values).forEach(([name, value]) => {
        if (validationSchema[name]) {
          const validation = validate(value, validationSchema[name]);
          if (!validation.isValid) {
            validationErrors[name] = validation.errorMessage;
          }
        }
      });

      setErrors(validationErrors);

      if (Object.keys(validationErrors).length === 0) {
        callback(values);
      }

      setIsSubmitting(false);
    };
  }, [values, validationSchema]);

  const resetForm = useCallback(() => {
    setValues(initialValues);
    setErrors({});
    setTouched({});
  }, [initialValues]);

  return {
    values,
    errors,
    touched,
    isSubmitting,
    handleChange,
    handleBlur,
    handleSubmit,
    resetForm
  };
};
