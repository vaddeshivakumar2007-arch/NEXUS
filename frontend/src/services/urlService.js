import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

/**
 * Service for interacting with the NEXUS URL Risk Engine
 */
export const urlService = {
  /**
   * Submits a raw URL to the explainable risk engine for security evaluation.
   * @param {string} url - The target URL to evaluate as passive data.
   * @returns {Promise<Object>} The analysis assessment response from the backend.
   */
  async analyzeUrl(url) {
    return await apiClient.post(API_ENDPOINTS.URL.ANALYZE, { url });
  },

  /**
   * Retrieves paginated URL analysis history strictly for the authenticated user.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   */
  async getUrlHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.URL.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a specific analysis record by ID.
   * @param {number|string} id - Analysis record ID
   */
  async getAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.URL.HISTORY}/${id}`);
  }
};

export default urlService;
