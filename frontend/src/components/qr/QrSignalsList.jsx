import React from 'react';
import { ShieldAlert, ShieldCheck, AlertTriangle, AlertOctagon, Info } from 'lucide-react';

/**
 * Categorizes a reason string into visual severity metadata.
 */
const categorizeReason = (text) => {
  const lower = String(text || '').toLowerCase();

  if (lower.includes('https') || lower.includes('wpa') || lower.includes('standard') || lower.includes('benign')) {
    return {
      type: 'positive',
      icon: ShieldCheck,
      color: '#10b981',
      bg: 'rgba(16, 185, 129, 0.08)',
      border: 'rgba(16, 185, 129, 0.25)',
      badge: 'SAFE SIGNAL'
    };
  }

  if (lower.includes('insecure') || lower.includes('high-risk') || lower.includes('threat') || lower.includes('malicious') || lower.includes('critical') || lower.includes('open/unencrypted')) {
    return {
      type: 'critical',
      icon: AlertOctagon,
      color: '#f87171',
      bg: 'rgba(220, 38, 38, 0.12)',
      border: 'rgba(220, 38, 38, 0.3)',
      badge: 'RISK SIGNAL'
    };
  }

  if (lower.includes('automated') || lower.includes('communication') || lower.includes('wi-fi') || lower.includes('encoded web')) {
    return {
      type: 'info',
      icon: Info,
      color: '#38bdf8',
      bg: 'rgba(56, 189, 248, 0.08)',
      border: 'rgba(56, 189, 248, 0.25)',
      badge: 'HEURISTIC'
    };
  }

  return {
    type: 'warning',
    icon: AlertTriangle,
    color: '#fbbf24',
    bg: 'rgba(245, 158, 11, 0.08)',
    border: 'rgba(245, 158, 11, 0.25)',
    badge: 'SECURITY FINDING'
  };
};

/**
 * QrSignalsList Component.
 * Displays explainable security reasons returned by the backend QR evaluation engine.
 */
export const QrSignalsList = ({ reasons = [] }) => {
  if (!reasons || reasons.length === 0) {
    return (
      <div
        style={{
          padding: '1.25rem',
          backgroundColor: 'rgba(255, 255, 255, 0.02)',
          borderRadius: 'var(--radius-md)',
          border: '1px solid var(--border-subtle)',
          color: 'var(--text-secondary)',
          fontSize: '0.875rem'
        }}
      >
        No specific heuristic security signals recorded for this QR code.
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', margin: 0 }}>
          <ShieldAlert size={16} style={{ color: 'var(--accent-blue)' }} />
          <span>Security Signals & Reasoning</span>
        </h4>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          {reasons.length} rule{reasons.length === 1 ? '' : 's'} evaluated
        </span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
        {reasons.map((reason, index) => {
          const meta = categorizeReason(reason);
          const IconComponent = meta.icon;

          return (
            <div
              key={`qr-reason-${index}`}
              style={{
                display: 'flex',
                alignItems: 'flex-start',
                gap: '0.75rem',
                padding: '0.875rem 1rem',
                backgroundColor: meta.bg,
                border: `1px solid ${meta.border}`,
                borderRadius: 'var(--radius-md)',
                transition: 'border-color var(--transition-fast)'
              }}
            >
              <div
                style={{
                  color: meta.color,
                  marginTop: '0.1rem',
                  flexShrink: 0
                }}
                aria-hidden="true"
              >
                <IconComponent size={18} />
              </div>

              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.5rem', marginBottom: '0.2rem' }}>
                  <span
                    style={{
                      fontSize: '0.65rem',
                      fontWeight: 700,
                      color: meta.color,
                      letterSpacing: '0.06em',
                      textTransform: 'uppercase'
                    }}
                  >
                    {meta.badge}
                  </span>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                  {reason}
                </p>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default QrSignalsList;
