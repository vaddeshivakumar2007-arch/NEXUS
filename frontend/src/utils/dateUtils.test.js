import { describe, it, expect } from 'vitest';
import { formatRelativeTime, formatDateTime } from './dateUtils';
import { RISK_LEVELS, MODULE_NAMES, STORAGE_KEYS } from './constants';

describe('Frontend Date Utilities', () => {
  it('should return "Just now" for falsy date input', () => {
    expect(formatRelativeTime(null)).toBe('Just now');
    expect(formatRelativeTime('')).toBe('Just now');
  });

  it('should format recent seconds accurately', () => {
    const twentySecondsAgo = new Date(Date.now() - 20000).toISOString();
    expect(formatRelativeTime(twentySecondsAgo)).toBe('Just now');

    const fortySecondsAgo = new Date(Date.now() - 40000).toISOString();
    expect(formatRelativeTime(fortySecondsAgo)).toBe('40s ago');
  });

  it('should format relative minutes accurately', () => {
    const fiveMinutesAgo = new Date(Date.now() - 5 * 60 * 1000).toISOString();
    expect(formatRelativeTime(fiveMinutesAgo)).toBe('5m ago');
  });

  it('should format relative hours accurately', () => {
    const threeHoursAgo = new Date(Date.now() - 3 * 3600 * 1000).toISOString();
    expect(formatRelativeTime(threeHoursAgo)).toBe('3h ago');
  });

  it('should format date time string reliably', () => {
    expect(formatDateTime(null)).toBe('N/A');
    const validDate = '2026-10-08T18:00:00Z';
    const formatted = formatDateTime(validDate);
    expect(typeof formatted).toBe('string');
    expect(formatted.length).toBeGreaterThan(5);
  });
});

describe('Frontend Application Constants', () => {
  it('should have standard security risk levels defined', () => {
    expect(RISK_LEVELS.LOW).toBe('LOW');
    expect(RISK_LEVELS.MEDIUM).toBe('MEDIUM');
    expect(RISK_LEVELS.HIGH).toBe('HIGH');
    expect(RISK_LEVELS.CRITICAL).toBe('CRITICAL');
  });

  it('should have correct localStorage keys', () => {
    expect(STORAGE_KEYS.AUTH_TOKEN).toBe('nexus_jwt_token');
    expect(STORAGE_KEYS.USER_DATA).toBe('nexus_user_data');
  });

  it('should have all security module names defined', () => {
    expect(MODULE_NAMES.URL).toBe('URL Analyzer');
    expect(MODULE_NAMES.PHISHING).toBe('Phishing Analyzer');
    expect(MODULE_NAMES.QR).toBe('QR Code Analyzer');
    expect(MODULE_NAMES.PASSWORD).toBe('Password Entropy');
  });
});
