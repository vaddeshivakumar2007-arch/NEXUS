import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

/**
 * Service for fetching and aggregating user scan history across all NEXUS analyzers.
 * STRICT ISOLATION: The backend determines ownership via JWT SecurityContext; client never sends user IDs.
 */
export const historyService = {
  /**
   * Retrieves paginated URL risk analysis history.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   */
  async getUrlHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.URL.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a single URL analysis record by ID.
   * @param {number|string} id - Record identifier
   */
  async getUrlAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.URL.HISTORY}/${id}`);
  },

  /**
   * Retrieves paginated Phishing analysis history.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   */
  async getPhishingHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.PHISHING.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a single Phishing analysis record by ID.
   * @param {number|string} id - Record identifier
   */
  async getPhishingAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.PHISHING.HISTORY}/${id}`);
  },

  /**
   * Retrieves paginated QR code analysis history.
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   */
  async getQrHistory(page = 0, size = 10) {
    return await apiClient.get(API_ENDPOINTS.QR.HISTORY, {
      params: { page, size }
    });
  },

  /**
   * Retrieves a single QR analysis record by ID.
   * @param {number|string} id - Record identifier
   */
  async getQrAnalysisById(id) {
    return await apiClient.get(`${API_ENDPOINTS.QR.HISTORY}/${id}`);
  },

  /**
   * Normalizes a raw URL analysis DTO into unified history model.
   */
  normalizeUrlItem(item) {
    return {
      id: item.id,
      type: 'URL',
      title: item.url || 'Target URL Evaluation',
      target: item.url || 'N/A',
      riskScore: item.riskScore ?? 0,
      riskLevel: (item.riskLevel || 'LOW').toUpperCase(),
      reasons: item.reasons || [],
      recommendation: item.recommendation || 'No recommendation provided.',
      analyzedAt: item.analyzedAt,
      raw: item
    };
  },

  /**
   * Normalizes a raw Phishing analysis DTO into unified history model.
   */
  normalizePhishingItem(item) {
    return {
      id: item.id,
      type: 'PHISHING',
      title: 'Phishing & Social Engineering Evaluation',
      target: 'Text / Communication Payload',
      riskScore: item.riskScore ?? 0,
      riskLevel: (item.riskLevel || 'LOW').toUpperCase(),
      reasons: item.reasons || [],
      recommendation: item.recommendation || 'No recommendation provided.',
      analyzedAt: item.analyzedAt,
      raw: item
    };
  },

  /**
   * Normalizes a raw QR analysis DTO into unified history model.
   */
  normalizeQrItem(item) {
    const contentType = item.decodedContentType || 'UNKNOWN';
    return {
      id: item.id,
      type: 'QR',
      title: `QR Code Evaluation (${contentType})`,
      target: `QR Payload [${contentType}]`,
      contentType,
      riskScore: item.riskScore ?? 0,
      riskLevel: (item.riskLevel || 'LOW').toUpperCase(),
      reasons: item.reasons || [],
      recommendation: item.recommendation || 'No recommendation provided.',
      analyzedAt: item.analyzedAt,
      raw: item
    };
  },

  /**
   * Fetches unified security history across all analyzers with pagination and type filtering.
   * 
   * @param {number} page - Page index (0-based)
   * @param {number} size - Page size
   * @param {string} typeFilter - 'ALL' | 'URL' | 'PHISHING' | 'QR'
   * @returns {Promise<Object>} Unified paginated history object
   */
  async getUnifiedHistory(page = 0, size = 10, typeFilter = 'ALL') {
    const normType = String(typeFilter || 'ALL').toUpperCase();

    // 1. Single Type: Direct backend endpoint pagination
    if (normType === 'URL') {
      const resp = await this.getUrlHistory(page, size);
      const data = resp?.data ? resp.data : resp;
      return {
        items: (data.content || []).map(this.normalizeUrlItem),
        pageNumber: data.pageNumber || 0,
        pageSize: data.pageSize || size,
        totalElements: data.totalElements || 0,
        totalPages: data.totalPages || 0,
        isLast: data.isLast ?? true
      };
    }

    if (normType === 'PHISHING') {
      const resp = await this.getPhishingHistory(page, size);
      const data = resp?.data ? resp.data : resp;
      return {
        items: (data.content || []).map(this.normalizePhishingItem),
        pageNumber: data.pageNumber || 0,
        pageSize: data.pageSize || size,
        totalElements: data.totalElements || 0,
        totalPages: data.totalPages || 0,
        isLast: data.isLast ?? true
      };
    }

    if (normType === 'QR') {
      const resp = await this.getQrHistory(page, size);
      const data = resp?.data ? resp.data : resp;
      return {
        items: (data.content || []).map(this.normalizeQrItem),
        pageNumber: data.pageNumber || 0,
        pageSize: data.pageSize || size,
        totalElements: data.totalElements || 0,
        totalPages: data.totalPages || 0,
        isLast: data.isLast ?? true
      };
    }

    // 2. ALL Types: Query all 3 history sources in parallel, normalize, sort newest first, and slice for requested page
    const [urlRes, phishingRes, qrRes] = await Promise.all([
      this.getUrlHistory(0, 50).catch(() => ({ content: [] })),
      this.getPhishingHistory(0, 50).catch(() => ({ content: [] })),
      this.getQrHistory(0, 50).catch(() => ({ content: [] }))
    ]);

    const urlData = urlRes?.data ? urlRes.data : urlRes;
    const phishingData = phishingRes?.data ? phishingRes.data : phishingRes;
    const qrData = qrRes?.data ? qrRes.data : qrRes;

    const urlItems = (urlData.content || []).map(this.normalizeUrlItem);
    const phishingItems = (phishingData.content || []).map(this.normalizePhishingItem);
    const qrItems = (qrData.content || []).map(this.normalizeQrItem);

    const merged = [...urlItems, ...phishingItems, ...qrItems].sort((a, b) => {
      const timeA = a.analyzedAt ? new Date(a.analyzedAt).getTime() : 0;
      const timeB = b.analyzedAt ? new Date(b.analyzedAt).getTime() : 0;
      return timeB - timeA;
    });

    const totalElements = merged.length;
    const totalPages = Math.ceil(totalElements / size) || 1;
    const startIndex = page * size;
    const pagedItems = merged.slice(startIndex, startIndex + size);
    const isLast = page >= totalPages - 1;

    return {
      items: pagedItems,
      pageNumber: page,
      pageSize: size,
      totalElements,
      totalPages,
      isLast
    };
  }
};

export default historyService;
