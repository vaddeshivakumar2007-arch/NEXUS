import React from 'react';

/**
 * Top-level cybersecurity telemetry summary card.
 */
export const SummaryCard = ({
  title,
  value = 0,
  subtitle,
  icon: Icon,
  variant = 'cyan',
  badgeText
}) => {
  const variantStyles = {
    cyan: {
      accentColor: 'var(--accent-cyan)',
      bgLight: 'rgba(0, 242, 254, 0.1)',
      borderAccent: 'rgba(0, 242, 254, 0.25)',
      glowShadow: '0 0 20px -5px rgba(0, 242, 254, 0.15)'
    },
    success: {
      accentColor: '#10b981',
      bgLight: 'rgba(16, 185, 129, 0.1)',
      borderAccent: 'rgba(16, 185, 129, 0.25)',
      glowShadow: '0 0 20px -5px rgba(16, 185, 129, 0.15)'
    },
    warning: {
      accentColor: '#f59e0b',
      bgLight: 'rgba(245, 158, 11, 0.1)',
      borderAccent: 'rgba(245, 158, 11, 0.25)',
      glowShadow: '0 0 20px -5px rgba(245, 158, 11, 0.15)'
    },
    danger: {
      accentColor: '#ef4444',
      bgLight: 'rgba(239, 68, 68, 0.12)',
      borderAccent: 'rgba(239, 68, 68, 0.3)',
      glowShadow: '0 0 25px -5px rgba(239, 68, 68, 0.2)'
    },
    critical: {
      accentColor: '#fca5a5',
      bgLight: 'rgba(220, 38, 38, 0.2)',
      borderAccent: '#dc2626',
      glowShadow: '0 0 25px -3px rgba(220, 38, 38, 0.35)'
    }
  };

  const styleConfig = variantStyles[variant] || variantStyles.cyan;

  return (
    <div
      className="card"
      style={{
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        position: 'relative',
        overflow: 'hidden',
        borderLeft: `3px solid ${styleConfig.accentColor}`,
        boxShadow: styleConfig.glowShadow,
        transition: 'transform var(--transition-normal), border-color var(--transition-normal)'
      }}
    >
      <div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.75rem' }}>
          <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
            {title}
          </span>
          {Icon && (
            <div
              style={{
                width: '36px',
                height: '36px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: styleConfig.bgLight,
                border: `1px solid ${styleConfig.borderAccent}`,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: styleConfig.accentColor
              }}
              aria-hidden="true"
            >
              <Icon size={18} />
            </div>
          )}
        </div>

        <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.5rem', marginBottom: '0.35rem' }}>
          <span
            style={{
              fontSize: '2rem',
              fontWeight: 700,
              color: 'var(--text-primary)',
              fontFamily: 'var(--font-mono)',
              lineHeight: 1
            }}
          >
            {value.toLocaleString()}
          </span>
          {badgeText && (
            <span
              style={{
                fontSize: '0.7rem',
                fontWeight: 600,
                color: styleConfig.accentColor,
                backgroundColor: styleConfig.bgLight,
                padding: '0.15rem 0.45rem',
                borderRadius: 'var(--radius-full)',
                border: `1px solid ${styleConfig.borderAccent}`
              }}
            >
              {badgeText}
            </span>
          )}
        </div>
      </div>

      {subtitle && (
        <div
          style={{
            fontSize: '0.775rem',
            color: 'var(--text-muted)',
            marginTop: '0.5rem',
            borderTop: '1px solid rgba(255, 255, 255, 0.05)',
            paddingTop: '0.5rem'
          }}
        >
          {subtitle}
        </div>
      )}
    </div>
  );
};

export default SummaryCard;
