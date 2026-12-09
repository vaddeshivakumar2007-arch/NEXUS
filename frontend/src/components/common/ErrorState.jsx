import React from 'react';
import { AlertCircle, RotateCw } from 'lucide-react';

/**
 * Standardized NEXUS ErrorState Component.
 * Displays friendly, non-technical cybersecurity error messages with retry actions.
 */
export const ErrorState = ({
  title = 'Telemetry Unavailable',
  message = 'Unable to load security data at this time. Please verify your connection and try again.',
  onRetry = null,
  retryLabel = 'Retry Connection',
  compact = false
}) => {
  return (
    <div
      style={{
        maxWidth: compact ? '100%' : '560px',
        margin: compact ? '0' : '2.5rem auto',
        width: '100%'
      }}
      role="alert"
    >
      <div
        className="card"
        style={{
          textAlign: 'center',
          padding: compact ? '1.5rem' : '2.5rem 1.5rem',
          border: '1px solid var(--status-danger-border)',
          backgroundColor: 'var(--bg-card)'
        }}
      >
        <div
          style={{
            width: compact ? '44px' : '56px',
            height: compact ? '44px' : '56px',
            borderRadius: '50%',
            backgroundColor: 'var(--status-danger-bg)',
            border: '1px solid var(--status-danger-border)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'var(--status-danger)',
            margin: '0 auto 1.25rem'
          }}
        >
          <AlertCircle size={compact ? 22 : 28} aria-hidden="true" />
        </div>

        <h3
          style={{
            fontSize: compact ? '1.1rem' : '1.25rem',
            fontWeight: 600,
            color: 'var(--text-primary)',
            marginBottom: '0.5rem'
          }}
        >
          {title}
        </h3>

        <p
          style={{
            color: 'var(--text-secondary)',
            fontSize: '0.9rem',
            maxWidth: '440px',
            margin: '0 auto 1.75rem',
            lineHeight: 1.5
          }}
        >
          {message}
        </p>

        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            className="btn btn-primary"
            style={{ padding: '0.625rem 1.5rem' }}
          >
            <RotateCw size={16} aria-hidden="true" />
            <span>{retryLabel}</span>
          </button>
        )}
      </div>
    </div>
  );
};

export default ErrorState;
