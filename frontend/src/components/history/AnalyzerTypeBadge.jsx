import React from 'react';
import { Globe, MailWarning, QrCode, Shield } from 'lucide-react';

/**
 * Maps analyzer type to visual styles and icons.
 */
const getTypeMeta = (type) => {
  const norm = String(type || '').toUpperCase();
  switch (norm) {
    case 'URL':
      return {
        label: 'URL Analyzer',
        icon: Globe,
        color: 'var(--accent-cyan)',
        bg: 'rgba(6, 182, 212, 0.1)',
        border: 'rgba(6, 182, 212, 0.25)'
      };
    case 'PHISHING':
      return {
        label: 'Phishing Analyzer',
        icon: MailWarning,
        color: 'var(--accent-purple)',
        bg: 'rgba(139, 92, 246, 0.1)',
        border: 'rgba(139, 92, 246, 0.25)'
      };
    case 'QR':
      return {
        label: 'QR Analyzer',
        icon: QrCode,
        color: 'var(--accent-blue)',
        bg: 'rgba(59, 130, 246, 0.1)',
        border: 'rgba(59, 130, 246, 0.25)'
      };
    default:
      return {
        label: norm || 'Security Scan',
        icon: Shield,
        color: 'var(--text-secondary)',
        bg: 'rgba(255, 255, 255, 0.04)',
        border: 'var(--border-subtle)'
      };
  }
};

/**
 * AnalyzerTypeBadge Component.
 * Displays which defense module generated the security assessment.
 */
export const AnalyzerTypeBadge = ({ type, size = 'normal' }) => {
  const meta = getTypeMeta(type);
  const IconComponent = meta.icon;
  const isSmall = size === 'small';

  return (
    <span
      style={{
        display: 'inline-flex',
        alignItems: 'center',
        gap: isSmall ? '0.25rem' : '0.4rem',
        padding: isSmall ? '0.15rem 0.5rem' : '0.25rem 0.65rem',
        fontSize: isSmall ? '0.7rem' : '0.75rem',
        fontWeight: 600,
        borderRadius: 'var(--radius-full)',
        color: meta.color,
        backgroundColor: meta.bg,
        border: `1px solid ${meta.border}`,
        textTransform: 'uppercase',
        letterSpacing: '0.04em'
      }}
      title={`Defense Module: ${meta.label}`}
    >
      <IconComponent size={isSmall ? 12 : 14} aria-hidden="true" />
      <span>{meta.label}</span>
    </span>
  );
};

export default AnalyzerTypeBadge;
