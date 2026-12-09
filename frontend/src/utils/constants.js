/**
 * Application constants for NEXUS Frontend
 */

export const STORAGE_KEYS = {
  AUTH_TOKEN: 'nexus_jwt_token',
  USER_DATA: 'nexus_user_data'
};

export const RISK_LEVELS = {
  LOW: 'LOW',
  MEDIUM: 'MEDIUM',
  HIGH: 'HIGH',
  CRITICAL: 'CRITICAL',
  INFO: 'INFO'
};

export const MODULE_NAMES = {
  URL: 'URL Analyzer',
  PHISHING: 'Phishing Analyzer',
  QR: 'QR Code Analyzer',
  PASSWORD: 'Password Entropy'
};

export const API_ENDPOINTS = {
  AUTH: {
    LOGIN: '/auth/login',
    REGISTER: '/auth/register'
  },
  USER: {
    ME: '/user/me'
  },
  HEALTH: '/health',
  DASHBOARD: '/dashboard',
  URL: {
    ANALYZE: '/url/analyze',
    HISTORY: '/url/history'
  },
  PHISHING: {
    ANALYZE: '/phishing/analyze',
    HISTORY: '/phishing/history'
  },
  QR: {
    ANALYZE: '/qr/analyze',
    HISTORY: '/qr/history'
  },
  PASSWORD: {
    ANALYZE: '/password/analyze'
  }
};
