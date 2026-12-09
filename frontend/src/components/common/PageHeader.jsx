import React from 'react';
import StatusBadge from './StatusBadge';

/**
 * Standardized NEXUS PageHeader Banner.
 * Renders consistent page title, module icon, descriptive subtitle, status badge, and optional action buttons.
 */
export const PageHeader = ({
  icon: Icon,
  title,
  subtitle,
  statusLevel = 'ONLINE',
  statusLabel,
  badgeVariant = 'cyan', // 'cyan', 'purple', 'blue', 'teal', 'emerald'
  actions = null
}) => {
  const getGradientByVariant = () => {
    switch (badgeVariant) {
      case 'purple':
        return {
          bg: 'linear-gradient(135deg, rgba(24, 18, 41, 0.9) 0%, rgba(17, 23, 38, 0.9) 100%)',
          border: 'rgba(139, 92, 246, 0.25)',
          iconColor: 'var(--accent-purple)'
        };
      case 'blue':
        return {
          bg: 'linear-gradient(135deg, rgba(16, 26, 48, 0.9) 0%, rgba(17, 23, 38, 0.9) 100%)',
          border: 'rgba(59, 130, 246, 0.25)',
          iconColor: 'var(--accent-blue)'
        };
      case 'teal':
        return {
          bg: 'linear-gradient(135deg, rgba(13, 29, 39, 0.9) 0%, rgba(17, 23, 38, 0.9) 100%)',
          border: 'rgba(6, 182, 212, 0.25)',
          iconColor: 'var(--accent-teal)'
        };
      case 'cyan':
      default:
        return {
          bg: 'linear-gradient(135deg, rgba(17, 23, 38, 0.9) 0%, rgba(22, 31, 51, 0.9) 100%)',
          border: 'rgba(56, 189, 248, 0.2)',
          iconColor: 'var(--accent-cyan)'
        };
    }
  };

  const theme = getGradientByVariant();

  return (
    <div
      className="card"
      style={{
        background: theme.bg,
        border: `1px solid ${theme.border}`,
        position: 'relative',
        overflow: 'hidden'
      }}
    >
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: '1rem'
        }}
      >
        <div style={{ minWidth: 0, flex: 1 }}>
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '0.75rem',
              marginBottom: '0.4rem',
              flexWrap: 'wrap'
            }}
          >
            <h2
              style={{
                fontSize: '1.45rem',
                fontWeight: 700,
                color: 'var(--text-primary)',
                display: 'flex',
                alignItems: 'center',
                gap: '0.6rem',
                margin: 0
              }}
            >
              {Icon && <Icon size={24} style={{ color: theme.iconColor, flexShrink: 0 }} aria-hidden="true" />}
              <span>{title}</span>
            </h2>
            {statusLabel && <StatusBadge level={statusLevel} label={statusLabel} />}
          </div>
          {subtitle && (
            <p
              style={{
                color: 'var(--text-secondary)',
                fontSize: '0.9rem',
                maxWidth: '720px',
                margin: 0,
                lineHeight: 1.5
              }}
            >
              {subtitle}
            </p>
          )}
        </div>

        {actions && (
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '0.75rem',
              flexWrap: 'wrap'
            }}
          >
            {actions}
          </div>
        )}
      </div>
    </div>
  );
};

export default PageHeader;
