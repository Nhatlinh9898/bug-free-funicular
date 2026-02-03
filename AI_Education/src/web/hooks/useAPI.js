import { useState, useCallback } from 'react';
import axios from 'axios';
import { useAppContext } from '../context/AppContext';

export const useAPI = () => {
  const { addNotification } = useAppContext();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const api = axios.create({
    baseURL: process.env.REACT_APP_API_URL || 'http://localhost:5000/api',
    headers: {
      'Content-Type': 'application/json',
    },
  });

  const request = useCallback(async (config) => {
    setLoading(true);
    setError(null);

    try {
      const response = await api.request(config);
      return response.data;
    } catch (err) {
      setError(err.response?.data || err.message);
      addNotification(err.response?.data?.message || 'An error occurred', 'error');
      throw err;
    } finally {
      setLoading(false);
    }
  }, [addNotification]);

  const get = useCallback((url, config = {}) => {
    return request({ ...config, method: 'GET', url });
  }, [request]);

  const post = useCallback((url, data, config = {}) => {
    return request({ ...config, method: 'POST', url, data });
  }, [request]);

  const put = useCallback((url, data, config = {}) => {
    return request({ ...config, method: 'PUT', url, data });
  }, [request]);

  const del = useCallback((url, config = {}) => {
    return request({ ...config, method: 'DELETE', url });
  }, [request]);

  return {
    loading,
    error,
    get,
    post,
    put,
    del,
  };
};
