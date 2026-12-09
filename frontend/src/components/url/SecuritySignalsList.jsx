import React from 'react';
import { ShieldCheck, AlertTriangle, AlertOctagon, Info, ShieldAlert, Cpu } from 'lucide-react';

/**
 * Renders the explainable security signals & reasoning returned by the URL Risk Engine.
 */
export const SecuritySignalsList = ({ reasons = [] }) => {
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
        No specific heuristic signals recorded for this assessment.
      </div>
    );
  }

  const categorizeSignal = (text) => {
    const lower = text.toLowerCase();
    if (lower.includes('positive') || lower.includes('https encryption is enabled') || lower.includes('standard url structure')) {
      return {
        type: 'positive',
        icon: ShieldCheck,
        color: '#10b981',
        bg: 'rgba(16, 185, 129, 0.08)',
        border: 'rgba(16, 185, 129, 0.25)',
        badge: 'BENIGN'
      };
    }
    if (lower.includes('critical') || lower.includes('malformed') || lower.includes('known malicious') || lower.includes('severe')) {
      return {
        type: 'critical',
        icon: AlertOctagon,
        color: '#f87171',
        bg: 'rgba(220, 38, 38, 0.12)',
        border: 'rgba(220, 38, 38, 0.3)',
        badge: 'CRITICAL'
      };
    }
    if (lower.includes('machine learning') || lower.includes('ml model')) {
      return {
        type: 'ml',
        icon: Cpu,
        color: '#c084fc',
        bg: 'rgba(192, 132, 252, 0.08)',
        border: 'rgba(192, 132, 252, 0.25)',
        badge: 'ML INTELLIGENCE'
      };
    }
    if (lower.includes('threat intelligence')) {
      return {
        type: 'intel',
        icon: Info,
        color: '#38bdf8',
        bg: 'rgba(14, 165, 233, 0.08)',
        border: 'rgba(14, 165, 233, 0.25)',
        badge: 'INTEL'
      };
    }
    return {
      type: 'warning',
      icon: AlertTriangle,
      color: '#fbbf24',
      bg: 'rgba(245, 158, 11, 0.08)',
      border: 'rgba(245, 158, 11, 0.25)',
      badge: 'RISK SIGNAL'
    };
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', margin: 0 }}>
          <ShieldAlert size={16} style={{ color: 'var(--accent-cyan)' }} />
          <span>Explainable Security Signals</span>
        </h4>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          {reasons.length} rule{reasons.length === 1 ? '' : 's'} evaluated
        </span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
        {reasons.map((reason, index) => {
          const meta = categorizeSignal(reason);
          const Icon = meta.icon;

          return (
            <div
              key={`reason-${index}`}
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
                <Icon size={18} />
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

export default SecuritySignalsList;
