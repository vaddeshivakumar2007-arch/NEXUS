import React, { useState } from 'react';
import { Link2, ShieldCheck, Copy, Check, AlertTriangle, ShieldAlert } from 'lucide-react';

/**
 * LinkedUrlCard Component.
 * Displays embedded URL security evaluations passively without opening or fetching the URL.
 * Treats all extracted URLs strictly as data.
 */
export const LinkedUrlCard = ({ signals = [] }) => {
  const [copied, setCopied] = useState(false);

  // Find any link-related signals returned by backend
  const linkSignals = (signals || []).filter(
    s => s.category === 'SUSPICIOUS_LINK' || (s.ruleName && s.ruleName.includes('LINK'))
  );

  if (linkSignals.length === 0) {
    return null;
  }

  const handleCopy = (text) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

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
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <Link2 size={18} style={{ color: 'var(--accent-cyan)' }} />
          <h4 style={{ fontSize: '0.925rem', fontWeight: 600, color: 'var(--text-primary)', margin: 0 }}>
            Linked URL Security
          </h4>
        </div>
        <span
          style={{
            fontSize: '0.7rem',
            color: 'var(--accent-cyan)',
            backgroundColor: 'rgba(6, 182, 212, 0.12)',
            padding: '0.15rem 0.5rem',
            borderRadius: 'var(--radius-full)',
            border: '1px solid rgba(6, 182, 212, 0.25)',
            textTransform: 'uppercase',
            fontWeight: 600,
            letterSpacing: '0.04em'
          }}
        >
          Passive Heuristic Inspection
        </span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
        {linkSignals.map((sig, idx) => (
          <div
            key={`link-sig-${idx}`}
            style={{
              padding: '0.75rem 1rem',
              backgroundColor: 'rgba(10, 13, 20, 0.6)',
              border: '1px solid var(--border-subtle)',
              borderRadius: 'var(--radius-sm)',
              display: 'flex',
              alignItems: 'flex-start',
              justifyContent: 'space-between',
              gap: '0.75rem'
            }}
          >
            <div style={{ flex: 1, minWidth: 0 }}>
              <p
                style={{
                  fontFamily: 'var(--font-mono)',
                  fontSize: '0.825rem',
                  color: 'var(--text-primary)',
                  margin: 0,
                  wordBreak: 'break-all',
                  lineHeight: 1.45
                }}
              >
                {sig.explanation}
              </p>
            </div>

            <button
              type="button"
              onClick={() => handleCopy(sig.explanation)}
              className="btn btn-outline"
              style={{
                padding: '0.2rem 0.5rem',
                fontSize: '0.725rem',
                flexShrink: 0
              }}
              title="Copy Signal Data"
              aria-label="Copy Link Signal Data"
            >
              {copied ? <Check size={13} style={{ color: '#10b981' }} /> : <Copy size={13} />}
              <span>{copied ? 'Copied' : 'Copy'}</span>
            </button>
          </div>
        ))}
      </div>

      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.5rem',
          fontSize: '0.75rem',
          color: 'var(--text-secondary)'
        }}
      >
        <ShieldCheck size={14} style={{ color: 'var(--accent-cyan)', flexShrink: 0 }} />
        <span>
          Destination links are handled strictly as passive strings. The browser has not visited, resolved, or requested any embedded web resources.
        </span>
      </div>
    </div>
  );
};

export default LinkedUrlCard;
