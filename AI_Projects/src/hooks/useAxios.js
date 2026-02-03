import axios from 'axios';
import { useState } from 'react';
import { toast } from 'react-toastify';

export const useAxios = () => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const axiosInstance = axios.create({
    baseURL: process.env.REACT_APP_API_URL || 'http://localhost:5000',
    headers: {
      'Content-Type': 'application/json'
    }
  });

  // Add a request interceptor
  axiosInstance.interceptors.request.use(
    (config) => {
      setLoading(true);
      setError(null);
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    (error) => {
      setLoading(false);
      setError(error.message);
      toast.error(error.message);
      return Promise.reject(error);
    }
  );

  // Add a response interceptor
  axiosInstance.interceptors.response.use(
    (response) => {
      setLoading(false);
      return response;
    },
    (error) => {
      setLoading(false);
      setError(error.message);
      toast.error(error.message);
      return Promise.reject(error);
    }
  );

  return {
    axios: axiosInstance,
    loading,
    error
  };
};
