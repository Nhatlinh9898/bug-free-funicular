export const validate = (value, rules) => {
  let isValid = true;
  let errorMessage = '';

  if (rules.required && (!value || value.trim() === '')) {
    isValid = false;
    errorMessage = 'This field is required';
  }

  if (rules.minLength && value.length < rules.minLength) {
    isValid = false;
    errorMessage = `Minimum length is ${rules.minLength}`;
  }

  if (rules.maxLength && value.length > rules.maxLength) {
    isValid = false;
    errorMessage = `Maximum length is ${rules.maxLength}`;
  }

  if (rules.email && !isValidEmail(value)) {
    isValid = false;
    errorMessage = 'Please enter a valid email address';
  }

  if (rules.number && !isValidNumber(value)) {
    isValid = false;
    errorMessage = 'Please enter a valid number';
  }

  return {
    isValid,
    errorMessage
  };
};

const isValidEmail = (email) => {
  const emailRegex = /^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$/;
  return emailRegex.test(email);
};

const isValidNumber = (value) => {
  return !isNaN(value) && value.trim() !== '';
};

export const validationRules = {
  required: true,
  email: false,
  number: false,
  minLength: null,
  maxLength: null
};
