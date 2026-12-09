import React from 'react';
import { Lightbulb, CheckCircle2 } from 'lucide-react';

/**
 * PasswordRecommendations Component.
 * Displays backend-provided cybersecurity guidance for hardening credentials.
 */
export const PasswordRecommendations = ({ recommendations = [] }) => {
  if (!recommendations || recommendations.length === 0) {
    return null;
  }

  return (
    <div
      style={{
        padding: '1.25rem',
        backgroundColor: 'rgba(6, 182, 212, 0.05)',
        border: '1px solid rgba(6, 182, 212, 0.25)',
        borderRadius: 'var(--radius-md)',
        display: 'flex',
        flexDirection: 'column',
        gap: '0.85rem'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
        <Lightbulb size={18} style={{ color: 'var(--accent-cyan)' }} />
        <h4 style={{ fontSize: '0.925rem', fontWeight: 600, color: 'var(--text-primary)', margin: 0 }}>
          Security Recommendations
        </h4>
      </div>

      <ul style={{ listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '0.5rem', padding: 0, margin: 0 }}>
        {recommendations.map((rec, index) => (
          <li
            key={`rec-${index}`}
            style={{
              display: 'flex',
              alignItems: 'flex-start',
              gap: '0.65rem',
              fontSize: '0.875rem',
              color: 'var(--text-secondary)',
              lineHeight: 1.45
            }}
          >
            <CheckCircle2 size={16} style={{ color: 'var(--accent-cyan)', flexShrink: 0, marginTop: '0.15rem' }} />
            <span>{rec}</span>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default PasswordRecommendations;
