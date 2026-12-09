import React from 'react';
import {
  ShieldAlert,
  ShieldCheck,
  Zap,
  AlertOctagon,
  KeyRound,
  DollarSign,
  Gift,
  Link2,
  UserX,
  AlertTriangle,
  Info
} from 'lucide-react';
import StatusBadge from '../common/StatusBadge';

/**
 * Maps backend SignalCategory to rich visual metadata, icons, and colors.
 */
const getCategoryMeta = (category, severity) => {
  const cat = String(category || '').toUpperCase();
  const sev = String(severity || '').toUpperCase();

  switch (cat) {
    case 'URGENCY':
      return {
        label: 'Urgency Manipulation',
        icon: Zap,
        color: '#f59e0b',
        bg: 'rgba(245, 158, 11, 0.08)',
        border: 'rgba(245, 158, 11, 0.25)'
      };
    case 'THREAT':
      return {
        label: 'Threat & Coercion',
        icon: AlertOctagon,
        color: '#ef4444',
        bg: 'rgba(239, 68, 68, 0.1)',
        border: 'rgba(239, 68, 68, 0.3)'
      };
    case 'CREDENTIAL_REQUEST':
      return {
        label: 'Credential Harvesting',
        icon: KeyRound,
        color: '#dc2626',
        bg: 'rgba(220, 38, 38, 0.12)',
        border: 'rgba(220, 38, 38, 0.35)'
      };
    case 'FINANCIAL':
      return {
        label: 'Financial & Payment Lure',
        icon: DollarSign,
        color: '#fbbf24',
        bg: 'rgba(245, 158, 11, 0.08)',
        border: 'rgba(245, 158, 11, 0.25)'
      };
    case 'REWARD':
      return {
        label: 'Reward / Prize Scam',
        icon: Gift,
        color: '#a855f7',
        bg: 'rgba(168, 85, 247, 0.08)',
        border: 'rgba(168, 85, 247, 0.25)'
      };
    case 'SUSPICIOUS_LINK':
      return {
        label: 'Suspicious Embedded Link',
        icon: Link2,
        color: '#06b6d4',
        bg: 'rgba(6, 182, 212, 0.08)',
        border: 'rgba(6, 182, 212, 0.25)'
      };
    case 'IMPERSONATION':
      return {
        label: 'Brand / Authority Impersonation',
        icon: UserX,
        color: '#f97316',
        bg: 'rgba(249, 115, 22, 0.08)',
        border: 'rgba(249, 115, 22, 0.25)'
      };
    case 'SOCIAL_ENGINEERING':
      return {
        label: 'Compound Social Engineering',
        icon: ShieldAlert,
        color: '#f43f5e',
        bg: 'rgba(244, 63, 94, 0.1)',
        border: 'rgba(244, 63, 94, 0.3)'
      };
    default:
      return {
        label: cat ? cat.replace(/_/g, ' ') : 'Security Signal',
        icon: sev === 'CRITICAL' ? AlertOctagon : AlertTriangle,
        color: sev === 'CRITICAL' ? '#ef4444' : '#38bdf8',
        bg: 'rgba(56, 189, 248, 0.08)',
        border: 'rgba(56, 189, 248, 0.25)'
      };
  }
};

/**
 * Formats rule name code into clean readable title.
 */
const formatRuleName = (ruleName) => {
  if (!ruleName) return 'Heuristic Trigger';
  return ruleName
    .split('_')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
    .join(' ');
};

/**
 * PhishingSignalsList Component.
 * Displays explainable security signals, severity, score contribution, and explanations returned by the backend engine.
 */
export const PhishingSignalsList = ({ signals = [], reasons = [] }) => {
  const hasStructuredSignals = Array.isArray(signals) && signals.length > 0;
  const hasReasons = Array.isArray(reasons) && reasons.length > 0;

  // Benign empty state (e.g. 0 risk score)
  if (!hasStructuredSignals && (!hasReasons || (reasons.length === 1 && reasons[0].toLowerCase().includes('standard conversational language')))) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', margin: 0 }}>
            <ShieldAlert size={16} style={{ color: 'var(--accent-purple)' }} />
            <span>Security Signals & Behavioral Findings</span>
          </h4>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            8 heuristics evaluated
          </span>
        </div>

        <div
          style={{
            padding: '1.25rem',
            backgroundColor: 'rgba(16, 185, 129, 0.06)',
            borderRadius: 'var(--radius-md)',
            border: '1px solid rgba(16, 185, 129, 0.2)',
            display: 'flex',
            alignItems: 'flex-start',
            gap: '0.85rem'
          }}
        >
          <ShieldCheck size={20} style={{ color: '#10b981', flexShrink: 0, marginTop: '0.1rem' }} />
          <div>
            <div style={{ fontSize: '0.85rem', fontWeight: 600, color: '#10b981', marginBottom: '0.25rem' }}>
              No Phishing Triggers Detected
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
              {reasons && reasons[0] ? reasons[0] : 'Message exhibits standard conversational language with no typical social engineering triggers detected.'}
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', margin: 0 }}>
          <ShieldAlert size={16} style={{ color: 'var(--accent-purple)' }} />
          <span>Security Signals & Behavioral Findings</span>
        </h4>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          {hasStructuredSignals ? `${signals.length} signal${signals.length === 1 ? '' : 's'} detected` : `${reasons.length} rule${reasons.length === 1 ? '' : 's'} evaluated`}
        </span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        {hasStructuredSignals ? (
          signals.map((signal, index) => {
            const meta = getCategoryMeta(signal.category, signal.severity);
            const IconComponent = meta.icon;

            return (
              <div
                key={`phishing-signal-${index}`}
                style={{
                  display: 'flex',
                  alignItems: 'flex-start',
                  gap: '0.85rem',
                  padding: '1rem 1.15rem',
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
                  <IconComponent size={20} />
                </div>

                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.35rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <span
                        style={{
                          fontSize: '0.825rem',
                          fontWeight: 700,
                          color: 'var(--text-primary)'
                        }}
                      >
                        {formatRuleName(signal.ruleName)}
                      </span>
                      <span
                        style={{
                          fontSize: '0.675rem',
                          fontWeight: 600,
                          color: meta.color,
                          backgroundColor: 'rgba(0, 0, 0, 0.3)',
                          padding: '0.1rem 0.45rem',
                          borderRadius: 'var(--radius-full)',
                          border: `1px solid ${meta.border}`,
                          textTransform: 'uppercase',
                          letterSpacing: '0.04em'
                        }}
                      >
                        {meta.label}
                      </span>
                    </div>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      {signal.score > 0 && (
                        <span
                          style={{
                            fontSize: '0.725rem',
                            fontFamily: 'var(--font-mono)',
                            color: meta.color,
                            fontWeight: 700,
                            backgroundColor: 'rgba(0,0,0,0.25)',
                            padding: '0.1rem 0.4rem',
                            borderRadius: 'var(--radius-sm)'
                          }}
                        >
                          +{signal.score} pts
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

                  <p style={{ fontSize: '0.85rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.5 }}>
                    {signal.explanation}
                  </p>
                </div>
              </div>
            );
          })
        ) : (
          reasons.map((reason, index) => (
            <div
              key={`reason-${index}`}
              style={{
                display: 'flex',
                alignItems: 'flex-start',
                gap: '0.75rem',
                padding: '0.875rem 1rem',
                backgroundColor: 'rgba(255, 255, 255, 0.03)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)'
              }}
            >
              <AlertTriangle size={18} style={{ color: 'var(--status-warning)', marginTop: '0.1rem', flexShrink: 0 }} />
              <p style={{ fontSize: '0.85rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                {reason}
              </p>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default PhishingSignalsList;
