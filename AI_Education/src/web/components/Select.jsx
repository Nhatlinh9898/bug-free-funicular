import React, { useState } from 'react';
import './Select.css';

const Select = ({
  label,
  name,
  options,
  value,
  onChange,
  error,
  required = false,
  disabled = false,
  ...props
}) => {
  const [isOpen, setIsOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');

  const filteredOptions = options.filter(option =>
    option.label.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const handleInputChange = (e) => {
    setSearchTerm(e.target.value);
  };

  const handleBlur = () => {
    setTimeout(() => setIsOpen(false), 200);
  };

  return (
    <div className="select-container">
      <label htmlFor={name} className={`form-label ${required ? 'required' : ''}`}>
        {label}
      </label>
      <div className="select-wrapper">
        <div
          className={`select-input ${error ? 'error' : ''}`}
          onClick={() => setIsOpen(!isOpen)}
          onBlur={handleBlur}
        >
          <input
            type="text"
            value={searchTerm}
            onChange={handleInputChange}
            placeholder="Search..."
            disabled={disabled}
          />
          <span className="selected-value">{value}</span>
          <span className={`arrow ${isOpen ? 'open' : ''}`}>
            ▼
          </span>
        </div>
        {isOpen && (
          <div className="options-list">
            {filteredOptions.map((option) => (
              <div
                key={option.value}
                className={`option ${option.value === value ? 'selected' : ''}`}
                onClick={() => {
                  onChange(option.value);
                  setSearchTerm('');
                  setIsOpen(false);
                }}
              >
                {option.label}
              </div>
            ))}
          </div>
        )}
      </div>
      {error && <div className="form-error">{error}</div>}
    </div>
  );
};

export default Select;
