import React, { useState } from 'react';
import './FormInput.css';

const FormInput = ({
  type = 'text',
  label,
  name,
  value,
  onChange,
  placeholder,
  error,
  required = false,
  disabled = false,
  ...props
}) => {
  const [focused, setFocused] = useState(false);

  return (
    <div className="form-group">
      <label htmlFor={name} className={`form-label ${required ? 'required' : ''}`}>
        {label}
      </label>
      <div className="input-container">
        <input
          type={type}
          id={name}
          name={name}
          value={value}
          onChange={onChange}
          onFocus={() => setFocused(true)}
          onBlur={() => setFocused(false)}
          disabled={disabled}
          className={`form-input ${error ? 'error' : ''} ${focused ? 'focused' : ''}`}
          placeholder={placeholder}
          required={required}
          {...props}
        />
      </div>
      {error && (
        <div className="form-error">{error}</div>
      )}
    </div>
  );
};

export default FormInput;
