import axios from 'axios';
import { toast } from 'react-toastify';

const API_URL = '/api';

export const uploadFile = async (file, projectId) => {
  try {
    const formData = new FormData();
    formData.append('file', file);

    const response = await axios.post(
      `${API_URL}/projects/${projectId}/files`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data',
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        },
        onUploadProgress: (progressEvent) => {
          const progress = Math.round(
            (progressEvent.loaded * 100) / progressEvent.total
          );
          toast.info(`Uploading: ${progress}%`);
        }
      }
    );

    return response.data;
  } catch (error) {
    toast.error(error.response?.data?.error || 'Failed to upload file');
    throw error;
  }
};

export const deleteFile = async (fileId, projectId) => {
  try {
    const response = await axios.delete(
      `${API_URL}/projects/${projectId}/files/${fileId}`,
      {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      }
    );

    return response.data;
  } catch (error) {
    toast.error(error.response?.data?.error || 'Failed to delete file');
    throw error;
  }
};

export const getFile = async (fileId, projectId) => {
  try {
    const response = await axios.get(
      `${API_URL}/projects/${projectId}/files/${fileId}`,
      {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        },
        responseType: 'blob'
      }
    );

    return response.data;
  } catch (error) {
    toast.error(error.response?.data?.error || 'Failed to get file');
    throw error;
  }
};

export const listFiles = async (projectId) => {
  try {
    const response = await axios.get(
      `${API_URL}/projects/${projectId}/files`,
      {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      }
    );

    return response.data;
  } catch (error) {
    toast.error(error.response?.data?.error || 'Failed to list files');
    throw error;
  }
};
