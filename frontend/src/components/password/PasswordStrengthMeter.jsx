import React from 'react';
import { ShieldCheck, AlertTriangle, AlertOctagon, Info } from 'lucide-react';

/**
 * Maps PasswordStrengthLevel to colors, labels, and icons.
 */
const getStrengthMeta = (level, score) => {
  const norm = String(level || '').toUpperCase();
  switch (norm) {
    case 'VERY_STRONG':
      return {
        label: 'VERY STRONG',
        color: '#10b981',
        bg: 'rgba(16, 185, 129, 0.12)',
        border: 'rgba(16, 185, 129, 0.3)',
        icon: ShieldCheck
      };
    case 'STRONG':
      return {
        label: 'STRONG',
        color: '#38bdf8',
        bg: 'rgba(56, 189, 248, 0.12)',
        border: 'rgba(56, 189, 248, 0.3)',
        icon: ShieldCheck
      };
    case 'MODERATE':
      return {
        label: 'MODERATE',
        color: '#f59e0b',
        bg: 'rgba(245, 158, 11, 0.12)',
        border: 'rgba(245, 158, 11, 0.3)',
        icon: Info
      };
    case 'WEAK':
      return {
        label: 'WEAK',
        color: '#f97316',
        bg: 'rgba(249, 115, 22, 0.12)',
        border: 'rgba(249, 115, 22, 0.3)',
        icon: AlertTriangle
      };
    case 'VERY_WEAK':
    default:
      return {
        label: 'VERY WEAK',
        color: '#ef4444',
        bg: 'rgba(239, 68, 68, 0.15)',
        border: 'rgba(239, 68, 68, 0.35)',
        icon: AlertOctagon
      };
  }
};

/**
 * Visual Password Strength Meter showing calibrated 0-100 score gauge and strength tier classification.
 */
export const PasswordStrengthMeter = ({ score = 0, level = 'VERY_WEAK' }) => {
  const normalizedScore = Math.min(100, Math.max(0, Number(score) || 0));
  const meta = getStrengthMeta(level, normalizedScore);
  const IconComponent = meta.icon;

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
            Password Strength Score
          </span>
          <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.5rem', marginTop: '0.25rem' }}>
            <span
              style={{
                fontSize: '2.4rem',
                fontWeight: 800,
                fontFamily: 'var(--font-mono)',
                color: meta.color,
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
            Security Classification
          </span>
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '0.4rem',
              padding: '0.3rem 0.75rem',
              fontSize: '0.775rem',
              fontWeight: 700,
              letterSpacing: '0.05em',
              borderRadius: 'var(--radius-full)',
              color: meta.color,
              backgroundColor: meta.bg,
              border: `1px solid ${meta.border}`,
              textTransform: 'uppercase'
            }}
            aria-label={`Password strength classification: ${meta.label}`}
          >
            <IconComponent size={14} aria-hidden="true" />
            <span>{meta.label}</span>
          </span>
        </div>
      </div>

      {/* Segmented Strength Bar */}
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
          aria-label={`Password strength: ${normalizedScore} out of 100 (${meta.label})`}
        >
          <div
            style={{
              height: '100%',
              width: `${normalizedScore}%`,
              backgroundColor: meta.color,
              boxShadow: `0 0 12px ${meta.color}`,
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
          <span style={{ color: '#ef4444' }}>0 (Very Weak)</span>
          <span style={{ color: '#f97316' }}>30 (Weak)</span>
          <span style={{ color: '#f59e0b' }}>50 (Mod)</span>
          <span style={{ color: '#38bdf8' }}>70 (Strong)</span>
          <span style={{ color: '#10b981' }}>85+ (Very Strong)</span>
        </div>
      </div>
    </div>
  );
};

export default PasswordStrengthMeter;
