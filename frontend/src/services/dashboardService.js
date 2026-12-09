import apiClient from './api';
import { API_ENDPOINTS } from '../utils/constants';

export const dashboardService = {
  /**
   * Retrieves aggregated cybersecurity defense dashboard metrics
   */
  async getDashboardData() {
    return await apiClient.get(API_ENDPOINTS.DASHBOARD);
  }
};

export default dashboardService;
