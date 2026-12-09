import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

/**
 * Service for interacting with the NEXUS Phishing & Social Engineering Engine.
 * Manages passive heuristics analysis and authenticated history retrieval.
 */
export const phishingService = {
  /**
   * Submits a raw message to the phishing heuristic engine for security evaluation.
   * NOTE: Message is transmitted securely over TLS to the backend analyzer.
   * The backend does not permanently persist raw message contents.
   * 
   * @param {string} message - Untrusted text (email, SMS, chat) to evaluate.
   * @returns {Promise<Object>} The evaluation assessment containing riskScore, riskLevel, signals, reasons, and recommendation.
   */
  async analyzePhishingMessage(message) {
    return await apiClient.post(API_ENDPOINTS.PHISHING.ANALYZE, { message });
  },

  /**
   * Retrieves paginated phishing scan history for the authenticated user.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size (capped safely on backend)
   * @returns {Promise<Object>} Paginated list of past phishing analyses (metrics only).
   */
  async getPhishingHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.PHISHING.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a single historical phishing evaluation record by ID.
   * @param {number|string} id - Analysis record ID
   * @returns {Promise<Object>} Phishing analysis metrics record.
   */
  async getPhishingAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.PHISHING.HISTORY}/${id}`);
  }
};

export default phishingService;
