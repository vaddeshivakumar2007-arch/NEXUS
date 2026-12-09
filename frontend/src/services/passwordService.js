import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

/**
 * Service for interacting with the NEXUS Password Security & Entropy Engine.
 * Manages zero-retention password characteristic and entropy evaluation.
 */
export const passwordService = {
  /**
   * Submits a password candidate to the backend analyzer for heuristic entropy evaluation.
   * NOTE: Password is sent strictly over TLS in the POST request body.
   * Backend implements strict zero-persistence (never logged, cached, or saved to MySQL).
   * 
   * @param {string} password - The raw password string to evaluate.
   * @returns {Promise<Object>} The password security evaluation response.
   */
  async analyzePassword(password) {
    return await apiClient.post(API_ENDPOINTS.PASSWORD.ANALYZE, { password });
  }
};

export default passwordService;
