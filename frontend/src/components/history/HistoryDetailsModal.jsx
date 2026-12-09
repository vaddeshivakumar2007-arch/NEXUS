import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  X,
  Shield,
  ShieldCheck,
  ShieldAlert,
  AlertTriangle,
  AlertOctagon,
  Globe,
  MailWarning,
  QrCode,
  Copy,
  Check,
  ArrowRight,
  Lock,
  Clock,
  Layers
} from 'lucide-react';
import RiskBadge from '../dashboard/RiskBadge';
import AnalyzerTypeBadge from './AnalyzerTypeBadge';
import { formatDateTime, formatRelativeTime } from '../../utils/dateUtils';

/**
 * Modal displaying safe historical assessment details.
 * STRICT PRIVACY: Never attempts to recover or display raw messages, passwords, or image files.
 */
export const HistoryDetailsModal = ({ item, onClose }) => {
  const [copied, setCopied] = useState(false);

  if (!item) return null;

  const handleCopy = (text) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const getAnalyzerPath = (type) => {
    const norm = String(type || '').toUpperCase();
    if (norm === 'URL') return '/url-analyzer';
    if (norm === 'PHISHING') return '/phishing-analyzer';
    if (norm === 'QR') return '/qr-analyzer';
    return '/dashboard';
  };

  const getRecommendationStyle = (level) => {
    const norm = String(level || '').toUpperCase();
    if (norm === 'CRITICAL') {
      return {
        bg: 'rgba(220, 38, 38, 0.15)',
        border: '#dc2626',
        color: '#fca5a5',
        icon: AlertOctagon,
        title: 'Critical Threat Recommendation'
      };
    }
    if (norm === 'HIGH') {
      return {
        bg: 'rgba(239, 68, 68, 0.12)',
        border: 'rgba(239, 68, 68, 0.35)',
        color: '#f87171',
        icon: AlertTriangle,
        title: 'High Risk Recommendation'
      };
    }
    if (norm === 'MEDIUM') {
      return {
        bg: 'rgba(245, 158, 11, 0.12)',
        border: 'rgba(245, 158, 11, 0.35)',
        color: '#fbbf24',
        icon: AlertTriangle,
        title: 'Cautionary Recommendation'
      };
    }
    return {
      bg: 'rgba(16, 185, 129, 0.1)',
      border: 'rgba(16, 185, 129, 0.3)',
      color: '#34d399',
      icon: ShieldCheck,
      title: 'Benign Evaluation'
    };
  };

  const recStyle = getRecommendationStyle(item.riskLevel);
  const RecIcon = recStyle.icon;

  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.75)',
        backdropFilter: 'blur(6px)',
        zIndex: 100,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '1.25rem'
      }}
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-labelledby="history-modal-title"
    >
      <div
        style={{
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-medium)',
          borderRadius: 'var(--radius-lg)',
          width: '100%',
          maxWidth: '680px',
          maxHeight: '90vh',
          display: 'flex',
          flexDirection: 'column',
          boxShadow: 'var(--shadow-card)',
          overflow: 'hidden'
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Modal Header */}
        <div
          style={{
            padding: '1.25rem 1.5rem',
            borderBottom: '1px solid var(--border-subtle)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            backgroundColor: 'rgba(10, 13, 20, 0.6)'
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <AnalyzerTypeBadge type={item.type} />
            <h3
              id="history-modal-title"
              style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}
            >
              Scan Evaluation #{item.id}
            </h3>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="btn btn-outline"
            style={{ padding: '0.35rem', borderRadius: '50%' }}
            aria-label="Close modal"
          >
            <X size={18} />
          </button>
        </div>

        {/* Modal Body */}
        <div style={{ padding: '1.5rem', overflowY: 'auto', display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          {/* Timestamp & Score Overview */}
          <div
            style={{
              padding: '1rem 1.25rem',
              backgroundColor: 'var(--bg-card)',
              border: '1px solid var(--border-subtle)',
              borderRadius: 'var(--radius-md)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              flexWrap: 'wrap',
              gap: '1rem'
            }}
          >
            <div>
              <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.06em', fontWeight: 600 }}>
                Evaluation Timestamp
              </span>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', marginTop: '0.2rem', fontSize: '0.85rem', color: 'var(--text-primary)' }}>
                <Clock size={14} style={{ color: 'var(--accent-cyan)' }} />
                <span>{formatDateTime(item.analyzedAt)}</span>
                <span style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>({formatRelativeTime(item.analyzedAt)})</span>
              </div>
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem' }}>
              <div style={{ textAlign: 'right' }}>
                <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.06em', fontWeight: 600, display: 'block' }}>
                  Risk Score
                </span>
                <span style={{ fontSize: '1.35rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: 'var(--text-primary)' }}>
                  {item.riskScore} <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>/ 100</span>
                </span>
              </div>

              <RiskBadge level={item.riskLevel} size="normal" />
            </div>
          </div>

          {/* Evaluated Target Detail */}
          {item.type === 'URL' && item.target && (
            <div
              style={{
                padding: '0.875rem 1rem',
                backgroundColor: 'rgba(10, 13, 20, 0.7)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: '0.75rem'
              }}
            >
              <div style={{ minWidth: 0 }}>
                <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', fontWeight: 600, display: 'block' }}>
                  Evaluated Target URL
                </span>
                <span style={{ fontFamily: 'var(--font-mono)', fontSize: '0.875rem', color: 'var(--text-primary)', wordBreak: 'break-all' }}>
                  {item.target}
                </span>
              </div>

              <button
                type="button"
                onClick={() => handleCopy(item.target)}
                className="btn btn-outline"
                style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', flexShrink: 0 }}
                title="Copy Sanitized Target"
              >
                {copied ? <Check size={13} style={{ color: '#10b981' }} /> : <Copy size={13} />}
                <span>{copied ? 'Copied' : 'Copy'}</span>
              </button>
            </div>
          )}

          {/* Recommendation Banner */}
          {item.recommendation && (
            <div
              style={{
                padding: '1rem 1.25rem',
                backgroundColor: recStyle.bg,
                border: `1px solid ${recStyle.border}`,
                borderRadius: 'var(--radius-md)',
                display: 'flex',
                alignItems: 'flex-start',
                gap: '0.75rem'
              }}
            >
              <RecIcon size={18} style={{ color: recStyle.color, flexShrink: 0, marginTop: '0.1rem' }} />
              <div>
                <div style={{ fontSize: '0.75rem', fontWeight: 700, color: recStyle.color, textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.2rem' }}>
                  {recStyle.title}
                </div>
                <p style={{ fontSize: '0.875rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                  {item.recommendation}
                </p>
              </div>
            </div>
          )}

          {/* Heuristic Reasons / Signals */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
            <span style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-primary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
              Security Signals Recorded
            </span>

            {item.reasons && item.reasons.length > 0 ? (
              item.reasons.map((reason, idx) => (
                <div
                  key={`modal-reason-${idx}`}
                  style={{
                    padding: '0.75rem 1rem',
                    backgroundColor: 'var(--bg-card)',
                    border: '1px solid var(--border-subtle)',
                    borderRadius: 'var(--radius-sm)',
                    fontSize: '0.85rem',
                    color: 'var(--text-primary)',
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: '0.6rem'
                  }}
                >
                  <Shield size={15} style={{ color: 'var(--accent-cyan)', marginTop: '0.15rem', flexShrink: 0 }} />
                  <span>{reason}</span>
                </div>
              ))
            ) : (
              <div style={{ padding: '0.75rem 1rem', backgroundColor: 'var(--bg-card)', borderRadius: 'var(--radius-sm)', color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                No specific heuristic risk signals triggered for this evaluation.
              </div>
            )}
          </div>

          {/* Privacy Note */}
          <div
            style={{
              padding: '0.75rem',
              backgroundColor: 'rgba(6, 182, 212, 0.05)',
              border: '1px solid rgba(6, 182, 212, 0.15)',
              borderRadius: 'var(--radius-sm)',
              fontSize: '0.75rem',
              color: 'var(--text-muted)',
              display: 'flex',
              alignItems: 'center',
              gap: '0.5rem'
            }}
          >
            <Lock size={14} style={{ color: 'var(--accent-cyan)', flexShrink: 0 }} />
            <span>NEXUS tenant isolation: Scan history contains risk metrics only; raw messages, passwords, and QR images are never persisted.</span>
          </div>
        </div>

        {/* Modal Footer */}
        <div
          style={{
            padding: '1rem 1.5rem',
            borderTop: '1px solid var(--border-subtle)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            backgroundColor: 'rgba(10, 13, 20, 0.6)'
          }}
        >
          <button
            type="button"
            onClick={onClose}
            className="btn btn-secondary"
            style={{ fontSize: '0.85rem' }}
          >
            Close
          </button>

          <Link
            to={getAnalyzerPath(item.type)}
            className="btn btn-primary"
            style={{ fontSize: '0.85rem' }}
            onClick={onClose}
          >
            <span>Analyze Another {item.type}</span>
            <ArrowRight size={15} />
          </Link>
        </div>
      </div>
    </div>
  );
};

export default HistoryDetailsModal;
