import React from 'react';

/**
 * Standardized NEXUS LoadingSpinner.
 * Renders an accessible, subtle spinner with a customizable status message.
 */
export const LoadingSpinner = ({ message = 'Aggregating cyber defense telemetry...', fullPage = true }) => {
  const containerStyle = fullPage
    ? {
        minHeight: '55vh',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: '1rem',
        width: '100%',
        padding: '2rem 1rem',
        textAlign: 'center'
      }
    : {
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        gap: '0.75rem',
        padding: '1.5rem 0'
      };

  return (
    <div style={containerStyle} role="status" aria-live="polite">
      <div className="spinner" aria-hidden="true" />
      <p
        style={{
          color: 'var(--text-secondary)',
          fontSize: '0.9rem',
          letterSpacing: '0.02em',
          margin: 0
        }}
      >
        {message}
      </p>
    </div>
  );
};

export default LoadingSpinner;
