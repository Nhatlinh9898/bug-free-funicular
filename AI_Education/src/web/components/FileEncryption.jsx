import React, { useState } from 'react';
import './FileEncryption.css';

const FileEncryption = ({
  file,
  onEncrypt,
  onDecrypt,
  isEncrypted,
}) => {
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleEncrypt = async () => {
    if (!password) {
      setError('Password is required');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      await onEncrypt(file, password);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDecrypt = async () => {
    if (!password) {
      setError('Password is required');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      await onDecrypt(file, password);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="file-encryption">
      <div className="encryption-header">
        <h3>{isEncrypted ? 'Decrypt File' : 'Encrypt File'}</h3>
      </div>

      <div className="encryption-content">
        <div className="password-input">
          <input
            type={showPassword ? 'text' : 'password'}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Enter password"
            disabled={loading}
          />
          <button
            onClick={() => setShowPassword(!showPassword)}
            disabled={loading}
          >
            {showPassword ? 'Hide' : 'Show'}
          </button>
        </div>

        {error && <div className="error-message">{error}</div>}

        <div className="encryption-actions">
          {isEncrypted ? (
            <button
              onClick={handleDecrypt}
              disabled={loading}
            >
              {loading ? 'Decrypting...' : 'Decrypt'}
            </button>
          ) : (
            <button
              onClick={handleEncrypt}
              disabled={loading}
            >
              {loading ? 'Encrypting...' : 'Encrypt'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default FileEncryption;
