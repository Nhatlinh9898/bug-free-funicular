import { useState } from 'react';

export const useForm = (initialValues = {}, validationSchema = {}) => {
  const [values, setValues] = useState(initialValues);
  const [errors, setErrors] = useState({});
  const [touched, setTouched] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setValues({
      ...values,
      [name]: value
    });
    setTouched({
      ...touched,
      [name]: true
    });
  };

  const handleBlur = (e) => {
    const { name } = e.target;
    setTouched({
      ...touched,
      [name]: true
    });
  };

  const validate = (name) => {
    if (!validationSchema[name]) return;

    const { validate, required, pattern, min, max } = validationSchema[name];
    const value = values[name];

    let error = '';

    if (required && (!value || value === '')) {
      error = 'This field is required';
    } else if (pattern && value && !pattern.test(value)) {
      error = 'Invalid format';
    } else if (min && value && value.length < min) {
      error = `Must be at least ${min} characters`;
    } else if (max && value && value.length > max) {
      error = `Must be at most ${max} characters`;
    } else if (validate && validate(value)) {
      error = validate(value);
    }

    return error;
  };

  const validateAll = () => {
    const newErrors = {};
    Object.keys(values).forEach((name) => {
      const error = validate(name);
      if (error) newErrors[name] = error;
    });
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (callback) => async (e) => {
    e.preventDefault();
    setIsSubmitting(true);

    const isValid = validateAll();
    
    if (isValid) {
      try {
        await callback(values);
      } catch (error) {
        setErrors({
          ...errors,
          form: error.message || 'An error occurred'
        });
      } finally {
        setIsSubmitting(false);
      }
    } else {
      setIsSubmitting(false);
    }
  };

  return {
    values,
    errors,
    touched,
    isSubmitting,
    handleChange,
    handleBlur,
    handleSubmit,
    validate,
    setValues
  };
};
