import React from 'react';
import RiskBadge from '../dashboard/RiskBadge';

/**
 * Visual Phishing Risk Score Meter showing calibrated 0-100 score gauge and risk classification.
 */
export const PhishingScoreMeter = ({ score = 0, level = 'LOW' }) => {
  const normalizedScore = Math.min(100, Math.max(0, Number(score) || 0));

  const getColor = (s) => {
    if (s >= 80) return '#dc2626'; // Critical
    if (s >= 60) return '#ef4444'; // High
    if (s >= 30) return '#f59e0b'; // Medium
    return '#10b981'; // Low
  };

  const currentColor = getColor(normalizedScore);

  return (
    <div
      style={{
        backgroundColor: 'rgba(10, 13, 20, 0.6)',
        border: '1px solid var(--border-subtle)',
        borderRadius: 'var(--radius-lg)',
        padding: '1.5rem',
        display: 'flex',
        flexDirection: 'column',
        gap: '1rem'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
        <div>
          <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
            Phishing & Social Engineering Threat Score
          </span>
          <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.5rem', marginTop: '0.25rem' }}>
            <span
              style={{
                fontSize: '2.4rem',
                fontWeight: 800,
                fontFamily: 'var(--font-mono)',
                color: currentColor,
                lineHeight: 1
              }}
            >
              {normalizedScore}
            </span>
            <span style={{ fontSize: '1rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>
              / 100
            </span>
          </div>
        </div>

        <div style={{ textAlign: 'right' }}>
          <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.06em', display: 'block', marginBottom: '0.35rem' }}>
            Risk Classification
          </span>
          <RiskBadge level={level} size="normal" />
        </div>
      </div>

      {/* Progress Bar */}
      <div>
        <div
          style={{
            height: '10px',
            width: '100%',
            backgroundColor: 'rgba(255, 255, 255, 0.06)',
            borderRadius: 'var(--radius-full)',
            overflow: 'hidden',
            position: 'relative'
          }}
          role="progressbar"
          aria-valuenow={normalizedScore}
          aria-valuemin="0"
          aria-valuemax="100"
          aria-label={`Phishing threat score: ${normalizedScore} out of 100`}
        >
          <div
            style={{
              height: '100%',
              width: `${normalizedScore}%`,
              backgroundColor: currentColor,
              boxShadow: `0 0 12px ${currentColor}`,
              transition: 'width 0.6s cubic-bezier(0.4, 0, 0.2, 1), background-color 0.4s ease'
            }}
          />
        </div>

        {/* Calibrated Scale Markings */}
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            fontSize: '0.7rem',
            color: 'var(--text-muted)',
            marginTop: '0.5rem',
            fontFamily: 'var(--font-mono)'
          }}
        >
          <span style={{ color: '#10b981' }}>0 (Low)</span>
          <span style={{ color: '#f59e0b' }}>30 (Med)</span>
          <span style={{ color: '#ef4444' }}>60 (High)</span>
          <span style={{ color: '#dc2626' }}>80+ (Critical)</span>
        </div>
      </div>
    </div>
  );
};

export default PhishingScoreMeter;
