import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

export const authService = {
  /**
   * Authenticates user credentials and returns JWT token and user info
   */
  async login(email, password) {
    return await apiClient.post(API_ENDPOINTS.AUTH.LOGIN, { email, password });
  },

  /**
   * Registers a new user account
   */
  async register(username, email, password) {
    return await apiClient.post(API_ENDPOINTS.AUTH.REGISTER, { username, email, password });
  },

  /**
   * Retrieves profile information for the currently authenticated user
   */
  async getCurrentUser() {
    return await apiClient.get(API_ENDPOINTS.USER.ME);
  },

  /**
   * Checks backend health status probe
   */
  async checkHealth() {
    return await apiClient.get(API_ENDPOINTS.HEALTH);
  }
};

export default authService;
