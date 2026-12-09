import React from 'react';
import { ShieldCheck, Lock, AlertTriangle, Info, AlertCircle } from 'lucide-react';

/**
 * Standardized NEXUS Security & Privacy Notice Banner.
 * Displays defensive caveats, zero-persistence privacy guarantees, or safety reminders.
 */
export const NoticeBanner = ({
  type = 'safety', // 'safety', 'privacy', 'warning', 'info', 'success'
  title,
  message,
  icon: CustomIcon = null
}) => {
  const getStyle = () => {
    switch (type) {
      case 'privacy':
        return {
          bg: 'rgba(6, 182, 212, 0.06)',
          border: 'rgba(6, 182, 212, 0.2)',
          color: 'var(--accent-cyan)',
          defaultIcon: Lock
        };
      case 'warning':
        return {
          bg: 'var(--status-warning-bg)',
          border: 'var(--status-warning-border)',
          color: 'var(--status-warning)',
          defaultIcon: AlertTriangle
        };
      case 'danger':
        return {
          bg: 'var(--status-danger-bg)',
          border: 'var(--status-danger-border)',
          color: 'var(--status-danger)',
          defaultIcon: AlertCircle
        };
      case 'success':
        return {
          bg: 'var(--status-success-bg)',
          border: 'var(--status-success-border)',
          color: 'var(--status-success)',
          defaultIcon: ShieldCheck
        };
      case 'safety':
      default:
        return {
          bg: 'rgba(16, 185, 129, 0.06)',
          border: 'rgba(16, 185, 129, 0.2)',
          color: '#10b981',
          defaultIcon: ShieldCheck
        };
    }
  };

  const style = getStyle();
  const IconComponent = CustomIcon || style.defaultIcon;

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'flex-start',
        gap: '0.75rem',
        padding: '0.875rem 1.25rem',
        backgroundColor: style.bg,
        border: `1px solid ${style.border}`,
        borderRadius: 'var(--radius-md)',
        fontSize: '0.85rem',
        color: 'var(--text-secondary)',
        lineHeight: 1.45
      }}
      role="region"
      aria-label={title || 'Security notice'}
    >
      <IconComponent size={18} style={{ color: style.color, flexShrink: 0, marginTop: '0.1rem' }} aria-hidden="true" />
      <div>
        {title && <strong style={{ color: 'var(--text-primary)', marginRight: '0.35rem' }}>{title}:</strong>}
        <span>{message}</span>
      </div>
    </div>
  );
};

export default NoticeBanner;
