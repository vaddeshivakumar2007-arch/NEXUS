import React from 'react';
import { ShieldCheck, AlertTriangle, AlertCircle, Flame, Info, CheckCircle2 } from 'lucide-react';

/**
 * Standardized NEXUS StatusBadge.
 * Renders badges for defense status, engine state, tenant isolation, and risk levels with icons.
 */
export const StatusBadge = ({ level = 'LOW', label, size = 'normal', showIcon = true }) => {
  const normalized = String(level || 'LOW').toUpperCase();
  const text = label || normalized;

  let badgeClass = 'badge-info';
  let IconComponent = Info;

  if (['LOW', 'SAFE', 'ONLINE', 'ACTIVE', 'ZERO-RETENTION', 'DEFENSE ACTIVE', 'TENANT ISOLATED'].includes(normalized) || ['DEFENSE ACTIVE', 'TENANT ISOLATED', 'ZERO-RETENTION', 'ONLINE'].includes(String(text).toUpperCase())) {
    badgeClass = 'badge-low';
    IconComponent = ShieldCheck;
  } else if (['MEDIUM', 'MODERATE', 'WARNING', 'CAUTION'].includes(normalized)) {
    badgeClass = 'badge-medium';
    IconComponent = AlertTriangle;
  } else if (['HIGH', 'DANGER', 'ELEVATED'].includes(normalized)) {
    badgeClass = 'badge-high';
    IconComponent = AlertCircle;
  } else if (['CRITICAL', 'SEVERE', 'VERY_HIGH'].includes(normalized)) {
    badgeClass = 'badge-critical';
    IconComponent = Flame;
  } else if (['INFO', '10 RULES ACTIVE', '8 RULES ACTIVE', 'MAX 5MB UPLOAD', 'ROLE_USER', 'ROLE_ADMIN'].includes(normalized) || ['10 RULES ACTIVE', '8 RULES ACTIVE', 'MAX 5MB UPLOAD'].includes(String(text).toUpperCase())) {
    badgeClass = 'badge-info';
    IconComponent = Info;
  }

  const isSmall = size === 'small';

  return (
    <span
      className={`badge ${badgeClass}`}
      style={{
        display: 'inline-flex',
        alignItems: 'center',
        gap: isSmall ? '0.25rem' : '0.35rem',
        padding: isSmall ? '0.15rem 0.5rem' : '0.25rem 0.65rem',
        fontSize: isSmall ? '0.7rem' : '0.75rem'
      }}
    >
      {showIcon && <IconComponent size={isSmall ? 11 : 13} style={{ flexShrink: 0 }} aria-hidden="true" />}
      <span>{text}</span>
    </span>
  );
};

export default StatusBadge;
