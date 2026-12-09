import React from 'react';
import {
  ShieldAlert,
  ShieldCheck,
  CheckCircle2,
  Sparkles,
  Repeat,
  Hash,
  AlertOctagon,
  Eye,
  UserX,
  AlertTriangle,
  Info
} from 'lucide-react';
import StatusBadge from '../common/StatusBadge';

/**
 * Maps PasswordCategory to icons, colors, and readable labels.
 */
const getCategoryMeta = (category, severity, scoreImpact) => {
  const cat = String(category || '').toUpperCase();
  const sev = String(severity || '').toUpperCase();
  const isPositive = scoreImpact >= 0;

  switch (cat) {
    case 'LENGTH':
      return {
        label: 'Password Length',
        icon: isPositive ? CheckCircle2 : AlertTriangle,
        color: isPositive ? '#10b981' : '#f59e0b',
        bg: isPositive ? 'rgba(16, 185, 129, 0.08)' : 'rgba(245, 158, 11, 0.08)',
        border: isPositive ? 'rgba(16, 185, 129, 0.25)' : 'rgba(245, 158, 11, 0.25)'
      };
    case 'CHARACTER_DIVERSITY':
      return {
        label: 'Character Diversity',
        icon: Sparkles,
        color: isPositive ? '#38bdf8' : '#f59e0b',
        bg: isPositive ? 'rgba(56, 189, 248, 0.08)' : 'rgba(245, 158, 11, 0.08)',
        border: isPositive ? 'rgba(56, 189, 248, 0.25)' : 'rgba(245, 158, 11, 0.25)'
      };
    case 'REPETITION':
      return {
        label: 'Character Repetition',
        icon: Repeat,
        color: '#f97316',
        bg: 'rgba(249, 115, 22, 0.08)',
        border: 'rgba(249, 115, 22, 0.25)'
      };
    case 'SEQUENCE':
      return {
        label: 'Sequential Characters',
        icon: Hash,
        color: '#f59e0b',
        bg: 'rgba(245, 158, 11, 0.08)',
        border: 'rgba(245, 158, 11, 0.25)'
      };
    case 'COMMON_PATTERN':
      return {
        label: 'Dictionary & Common Patterns',
        icon: AlertOctagon,
        color: '#ef4444',
        bg: 'rgba(239, 68, 68, 0.1)',
        border: 'rgba(239, 68, 68, 0.3)'
      };
    case 'PREDICTABILITY':
      return {
        label: 'Predictable Substitutions',
        icon: Eye,
        color: '#ec4899',
        bg: 'rgba(236, 72, 153, 0.08)',
        border: 'rgba(236, 72, 153, 0.25)'
      };
    case 'PERSONAL_INFORMATION':
      return {
        label: 'Personal Context Matching',
        icon: UserX,
        color: '#dc2626',
        bg: 'rgba(220, 38, 38, 0.12)',
        border: 'rgba(220, 38, 38, 0.35)'
      };
    default:
      return {
        label: cat ? cat.replace(/_/g, ' ') : 'Heuristic Finding',
        icon: sev === 'CRITICAL' || sev === 'HIGH' ? AlertOctagon : Info,
        color: sev === 'CRITICAL' || sev === 'HIGH' ? '#ef4444' : '#38bdf8',
        bg: 'rgba(56, 189, 248, 0.08)',
        border: 'rgba(56, 189, 248, 0.25)'
      };
  }
};

/**
 * PasswordSignalsList Component.
 * Displays granular evaluation signals and score contributions returned by the password analyzer.
 */
export const PasswordSignalsList = ({ signals = [] }) => {
  if (!signals || signals.length === 0) {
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
        No specific password vulnerability signals detected.
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', margin: 0 }}>
          <ShieldAlert size={16} style={{ color: 'var(--accent-teal)' }} />
          <span>Security Signals & Heuristic Findings</span>
        </h4>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          {signals.length} rule{signals.length === 1 ? '' : 's'} evaluated
        </span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
        {signals.map((signal, index) => {
          const meta = getCategoryMeta(signal.category, signal.severity, signal.scoreImpact);
          const IconComponent = meta.icon;
          const isPositiveImpact = signal.scoreImpact > 0;
          const isNegativeImpact = signal.scoreImpact < 0;

          return (
            <div
              key={`password-signal-${index}`}
              style={{
                display: 'flex',
                alignItems: 'flex-start',
                gap: '0.85rem',
                padding: '0.9rem 1.1rem',
                backgroundColor: meta.bg,
                border: `1px solid ${meta.border}`,
                borderRadius: 'var(--radius-md)',
                transition: 'border-color var(--transition-fast)'
              }}
            >
              <div
                style={{
                  color: meta.color,
                  marginTop: '0.15rem',
                  flexShrink: 0
                }}
                aria-hidden="true"
              >
                <IconComponent size={18} />
              </div>

              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.25rem' }}>
                  <span
                    style={{
                      fontSize: '0.725rem',
                      fontWeight: 700,
                      color: meta.color,
                      textTransform: 'uppercase',
                      letterSpacing: '0.04em'
                    }}
                  >
                    {meta.label}
                  </span>

                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    {signal.scoreImpact !== 0 && (
                      <span
                        style={{
                          fontSize: '0.725rem',
                          fontFamily: 'var(--font-mono)',
                          color: isPositiveImpact ? '#10b981' : '#f87171',
                          fontWeight: 700,
                          backgroundColor: 'rgba(0, 0, 0, 0.25)',
                          padding: '0.1rem 0.4rem',
                          borderRadius: 'var(--radius-sm)'
                        }}
                      >
                        {isPositiveImpact ? `+${signal.scoreImpact}` : `${signal.scoreImpact}`} pts
                      </span>
                    )}
                    {signal.severity && (
                      <StatusBadge
                        level={signal.severity === 'CRITICAL' || signal.severity === 'HIGH' ? 'ERROR' : signal.severity === 'MEDIUM' ? 'WARNING' : 'ONLINE'}
                        label={signal.severity}
                      />
                    )}
                  </div>
                </div>

                <p style={{ fontSize: '0.85rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                  {signal.explanation}
                </p>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default PasswordSignalsList;
