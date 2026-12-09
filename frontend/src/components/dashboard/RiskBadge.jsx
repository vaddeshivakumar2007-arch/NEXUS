import React from 'react';
import { ShieldCheck, AlertTriangle, AlertCircle, Flame, Info } from 'lucide-react';

/**
 * Reusable Risk Badge for NEXUS Cybersecurity Platform.
 * Displays accessible risk level indicators with clear text, color styling, and icons.
 */
export const RiskBadge = ({ level = 'LOW', score, size = 'normal', showIcon = true }) => {
  const normalizedLevel = (level || 'LOW').toUpperCase();

  const config = {
    LOW: {
      className: 'badge-low',
      label: 'LOW',
      icon: ShieldCheck,
      color: '#34d399',
      bgColor: 'rgba(16, 185, 129, 0.12)',
      borderColor: 'rgba(16, 185, 129, 0.3)'
    },
    MEDIUM: {
      className: 'badge-medium',
      label: 'MEDIUM',
      icon: AlertTriangle,
      color: '#fbbf24',
      bgColor: 'rgba(245, 158, 11, 0.12)',
      borderColor: 'rgba(245, 158, 11, 0.3)'
    },
    HIGH: {
      className: 'badge-high',
      label: 'HIGH',
      icon: AlertCircle,
      color: '#f87171',
      bgColor: 'rgba(239, 68, 68, 0.12)',
      borderColor: 'rgba(239, 68, 68, 0.3)'
    },
    CRITICAL: {
      className: 'badge-critical',
      label: 'CRITICAL',
      icon: Flame,
      color: '#fca5a5',
      bgColor: 'rgba(220, 38, 38, 0.25)',
      borderColor: '#dc2626'
    },
    SAFE: {
      className: 'badge-low',
      label: 'SAFE',
      icon: ShieldCheck,
      color: '#34d399',
      bgColor: 'rgba(16, 185, 129, 0.12)',
      borderColor: 'rgba(16, 185, 129, 0.3)'
    },
    INFO: {
      className: 'badge-info',
      label: 'INFO',
      icon: Info,
      color: '#38bdf8',
      bgColor: 'rgba(14, 165, 233, 0.12)',
      borderColor: 'rgba(14, 165, 233, 0.3)'
    }
  };

  const current = config[normalizedLevel] || config.INFO;
  const IconComponent = current.icon;
  const isSmall = size === 'small';

  return (
    <span
      className={`badge ${current.className}`}
      style={{
        display: 'inline-flex',
        alignItems: 'center',
        gap: isSmall ? '0.25rem' : '0.4rem',
        padding: isSmall ? '0.15rem 0.5rem' : '0.25rem 0.65rem',
        fontSize: isSmall ? '0.7rem' : '0.75rem',
        fontWeight: 600,
        letterSpacing: '0.04em',
        borderRadius: 'var(--radius-full)',
        textTransform: 'uppercase'
      }}
      title={`Risk Assessment: ${current.label}${score !== undefined ? ` (Score: ${score})` : ''}`}
      aria-label={`Risk level: ${current.label}`}
    >
      {showIcon && <IconComponent size={isSmall ? 12 : 14} style={{ flexShrink: 0 }} aria-hidden="true" />}
      <span>{current.label}</span>
      {score !== undefined && score !== null && (
        <span
          style={{
            opacity: 0.85,
            fontSize: isSmall ? '0.65rem' : '0.7rem',
            fontFamily: 'var(--font-mono)',
            marginLeft: '0.15rem'
          }}
        >
          [{score}]
        </span>
      )}
    </span>
  );
};

export default RiskBadge;
