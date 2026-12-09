import axios from 'axios';
import { STORAGE_KEYS } from '../utils/constants';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api';

/**
 * Centralized Axios Client Instance for NEXUS Backend
 */
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json'
  },
  timeout: 15000
});

// Request Interceptor: Attach JWT Bearer Token if present in storage
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(STORAGE_KEYS.AUTH_TOKEN);
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response Interceptor: Uniform error extraction and session expiration handling
apiClient.interceptors.response.use(
  (response) => response.data,
  (error) => {
    // Network or Server Unreachable
    if (!error.response) {
      return Promise.reject({
        status: 0,
        error: 'Network Error',
        message: 'Unable to connect to NEXUS server. Please check your internet connection or verify the backend service is running and reachable.',
        fieldErrors: null
      });
    }

    const { status, data } = error.response;

    if (status === 401) {
      // Clear expired credentials on unauthorized responses
      localStorage.removeItem(STORAGE_KEYS.AUTH_TOKEN);
      localStorage.removeItem(STORAGE_KEYS.USER_DATA);
    }

    let defaultMessage = 'An unexpected error occurred.';
    if (status === 401) {
      defaultMessage = 'Invalid email or password.';
    } else if (status === 409) {
      defaultMessage = 'An account with this email or username already exists.';
    } else if (status === 400) {
      defaultMessage = 'Please check the information you entered.';
    } else if (status === 403) {
      defaultMessage = 'Access denied. You do not have permission to view this resource.';
    } else if (status === 404) {
      defaultMessage = 'Requested resource not found.';
    } else if (status >= 500) {
      defaultMessage = 'Something went wrong on the server. Please try again.';
    }

    const formattedError = {
      status,
      error: data?.error || 'Error',
      message: data?.message || defaultMessage,
      fieldErrors: data?.fieldErrors || null,
      path: data?.path || null
    };

    return Promise.reject(formattedError);
  }
);

export default apiClient;
