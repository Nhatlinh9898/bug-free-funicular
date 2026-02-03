import React from 'react';
import './Button.css';

const Button = ({
  type = 'primary',
  size = 'medium',
  children,
  onClick,
  disabled = false,
  loading = false,
  ...props
}) => {
  const buttonClasses = [
    'button',
    `button--${type}`,
    `button--${size}`,
    disabled && 'button--disabled',
    loading && 'button--loading'
  ].filter(Boolean).join(' ');

  return (
    <button
      type="button"
      className={buttonClasses}
      onClick={onClick}
      disabled={disabled || loading}
      {...props}
    >
      {loading && <span className="button__spinner"></span>}
      <span className="button__text">{children}</span>
    </button>
  );
};

export default Button;
