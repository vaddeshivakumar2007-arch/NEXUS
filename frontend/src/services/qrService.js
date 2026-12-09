import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

/**
 * Service for interacting with the NEXUS QR Code Security Engine.
 * Manages in-memory image decoding, multi-vector payload inspection, and scan history.
 */
export const qrService = {
  /**
   * Uploads an untrusted QR code image to the backend analyzer as multipart/form-data.
   * NOTE: The image binary is processed in-memory and never permanently stored on disk or in the database.
   * 
   * @param {File} file - The selected image file (PNG, JPEG, WebP, GIF).
   * @returns {Promise<Object>} The analysis assessment response from the backend.
   */
  async analyzeQr(file) {
    const formData = new FormData();
    formData.append('file', file);

    return await apiClient.post(API_ENDPOINTS.QR.ANALYZE, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  /**
   * Retrieves paginated QR analysis history strictly for the authenticated user.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   * @returns {Promise<Object>} Paginated list of past QR evaluations.
   */
  async getQrHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.QR.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a single historical QR evaluation record by ID.
   * @param {number|string} id - Analysis record ID
   * @returns {Promise<Object>} QR analysis record.
   */
  async getQrAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.QR.HISTORY}/${id}`);
  }
};

export default qrService;
