import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import phishingService from '../services/phishingService';
import PhishingScoreMeter from '../components/phishing/PhishingScoreMeter';
import PhishingSignalsList from '../components/phishing/PhishingSignalsList';
import LinkedUrlCard from '../components/phishing/LinkedUrlCard';
import PageHeader from '../components/common/PageHeader';
import NoticeBanner from '../components/common/NoticeBanner';
import { formatDateTime, formatRelativeTime } from '../utils/dateUtils';
import {
  MailWarning,
  Shield,
  ShieldCheck,
  AlertTriangle,
  AlertOctagon,
  History,
  RotateCcw,
  Zap,
  KeyRound,
  UserX
} from 'lucide-react';

/**
 * Phishing & Social Engineering Analyzer Page.
 * Passive natural-language and structural heuristic evaluation for suspicious messages.
 */
export const PhishingAnalyzer = () => {
  const [messageInput, setMessageInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);

  // Quick-test realistic sample message templates targeting different heuristics
  const sampleMessages = [
    {
      label: 'Urgent Account Suspension',
      text: 'URGENT: Your bank account will be suspended within 24 hours due to suspicious activity. Verify your identity immediately: http://bank-security-verify.net/login'
    },
    {
      label: 'Credential Harvesting',
      text: 'Security Team Notice: Your email password and OTP have expired. Please reply with your current password to prevent account termination.'
    },
    {
      label: 'Fake Delivery & Payment',
      text: 'FedEx: Your package delivery failed due to unpaid customs fee of $2.50. Update your bank card details now at http://fedex-customs-pay.com'
    },
    {
      label: 'Lottery / Prize Reward',
      text: 'Congratulations! You have won a $1,000 Walmart gift card bonus prize. Claim your reward immediately at http://win-bonus-reward.xyz'
    },
    {
      label: 'Benign Routine Message',
      text: 'Hi Sarah, are we still meeting in conference room B at 3 PM today to review the quarterly roadmap?'
    }
  ];

  const handleSelectSample = (sampleText) => {
    setMessageInput(sampleText);
    setError(null);
  };

  const handleClear = () => {
    setMessageInput('');
    setError(null);
    setResult(null);
  };

  const validateInput = (raw) => {
    if (!raw || !raw.trim()) {
      return 'Please enter a message to analyze.';
    }
    const trimmed = raw.trim();
    if (trimmed.length > 10000) {
      return `Message exceeds maximum allowed length of 10,000 characters (current: ${trimmed.length.toLocaleString()}).`;
    }
    return null;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationError = validateInput(messageInput);
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    setError(null);

    try {
      // Send trimmed message strictly to backend API without local caching or console logging
      const response = await phishingService.analyzePhishingMessage(messageInput.trim());
      const data = response?.data ? response.data : response;
      setResult(data);
    } catch (err) {
      // User-friendly error mapping without leaking sensitive user text or stack traces
      if (err.status === 400) {
        setError(err.message || 'Please check the message text and try again.');
      } else if (err.status === 401) {
        setError('Your session has expired. Please log in again.');
      } else if (err.status === 0) {
        setError('Unable to connect to the NEXUS server. Please ensure backend is running on http://localhost:8081.');
      } else {
        setError('NEXUS could not analyze this message right now. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const getRecommendationStyle = (level) => {
    const norm = String(level || '').toUpperCase();
    if (norm === 'CRITICAL') {
      return {
        bg: 'var(--status-critical-bg)',
        border: 'var(--status-critical-border)',
        color: '#fca5a5',
        icon: AlertOctagon,
        title: 'Critical Threat Advisory'
      };
    }
    if (norm === 'HIGH') {
      return {
        bg: 'var(--status-danger-bg)',
        border: 'var(--status-danger-border)',
        color: '#f87171',
        icon: AlertTriangle,
        title: 'High Risk Advisory'
      };
    }
    if (norm === 'MEDIUM') {
      return {
        bg: 'var(--status-warning-bg)',
        border: 'var(--status-warning-border)',
        color: '#fbbf24',
        icon: AlertTriangle,
        title: 'Cautionary Advisory'
      };
    }
    return {
      bg: 'var(--status-success-bg)',
      border: 'var(--status-success-border)',
      color: '#34d399',
      icon: ShieldCheck,
      title: 'Benign Evaluation'
    };
  };

  const headerActions = (
    <Link to="/history" className="btn btn-outline" style={{ fontSize: '0.85rem' }}>
      <History size={16} aria-hidden="true" />
      <span>View Phishing History</span>
    </Link>
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top PageHeader Banner */}
      <PageHeader
        icon={MailWarning}
        title="Phishing & Social Engineering Analyzer"
        subtitle="Multi-layer heuristic inspection for suspicious emails, SMS, and instant messages. Analyzes urgency manipulation, credential harvesting lures, and coercive psychological pressure."
        statusLevel="ONLINE"
        statusLabel="8 RULES ACTIVE"
        badgeVariant="purple"
        actions={headerActions}
      />

      {/* Safety & Privacy Notice Cards */}
      <div className="grid-2" style={{ gap: '1rem' }}>
        <NoticeBanner
          type="safety"
          title="Passive Heuristic Analysis"
          message="NEXUS evaluates message content for phishing signals without contacting the sender or opening extracted links."
        />

        <NoticeBanner
          type="privacy"
          title="Privacy Notice"
          message="For your privacy, NEXUS does not permanently store the original message in backend logs or browser storage."
        />
      </div>

      {/* Message Analysis Input Card */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{ marginBottom: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.5rem' }}>
              <label
                htmlFor="phishing-message-input"
                className="form-label"
                style={{ margin: 0, fontWeight: 600 }}
              >
                Suspicious Message Content (Email, SMS, WhatsApp, or Chat)
              </label>
              <span
                style={{
                  fontSize: '0.75rem',
                  fontFamily: 'var(--font-mono)',
                  color: messageInput.length > 9500 ? 'var(--status-danger)' : 'var(--text-muted)'
                }}
              >
                {messageInput.length.toLocaleString()} / 10,000 characters
              </span>
            </div>

            <textarea
              id="phishing-message-input"
              name="phishingMessage"
              rows={7}
              value={messageInput}
              onChange={(e) => {
                setMessageInput(e.target.value);
                if (error) setError(null);
              }}
              placeholder="Paste a suspicious email, SMS, or message here..."
              className="form-control"
              style={{
                fontFamily: 'inherit',
                fontSize: '0.925rem',
                lineHeight: 1.6,
                resize: 'vertical',
                minHeight: '140px'
              }}
              disabled={loading}
              autoFocus
            />
          </div>

          {/* Quick-Test Sample Templates */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 500 }}>
              Load Sample Lures:
            </span>
            {sampleMessages.map((sample) => (
              <button
                key={sample.label}
                type="button"
                onClick={() => handleSelectSample(sample.text)}
                disabled={loading}
                style={{
                  background: 'rgba(255, 255, 255, 0.04)',
                  border: '1px solid var(--border-subtle)',
                  borderRadius: 'var(--radius-full)',
                  padding: '0.2rem 0.65rem',
                  fontSize: '0.725rem',
                  color: 'var(--text-secondary)',
                  cursor: 'pointer',
                  transition: 'all var(--transition-fast)'
                }}
                onMouseEnter={(e) => {
                  e.currentTarget.style.borderColor = 'var(--accent-purple)';
                  e.currentTarget.style.color = 'var(--text-primary)';
                }}
                onMouseLeave={(e) => {
                  e.currentTarget.style.borderColor = 'var(--border-subtle)';
                  e.currentTarget.style.color = 'var(--text-secondary)';
                }}
              >
                {sample.label}
              </button>
            ))}
          </div>

          {/* Validation & Error Alert */}
          {error && (
            <div className="alert alert-danger" role="alert">
              <AlertTriangle size={18} style={{ flexShrink: 0 }} aria-hidden="true" />
              <div>{error}</div>
            </div>
          )}

          {/* Form Action Buttons */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <button
              type="submit"
              disabled={loading || !messageInput.trim()}
              className="btn btn-primary"
              style={{
                minWidth: '175px',
                background: 'linear-gradient(135deg, #a855f7 0%, #6366f1 100%)',
                color: '#ffffff'
              }}
            >
              {loading ? (
                <>
                  <div className="spinner" style={{ width: '16px', height: '16px', borderWidth: '2px' }} />
                  <span>Analyzing message...</span>
                </>
              ) : (
                <>
                  <Shield size={16} aria-hidden="true" />
                  <span>Analyze Message</span>
                </>
              )}
            </button>

            {(messageInput || result) && !loading && (
              <button
                type="button"
                onClick={handleClear}
                className="btn btn-secondary"
              >
                <RotateCcw size={15} aria-hidden="true" />
                <span>Clear</span>
              </button>
            )}
          </div>
        </form>
      </div>

      {/* Result Section vs Empty State Guide */}
      {result ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          <div className="card">
            <div className="card-header" style={{ marginBottom: '1.25rem' }}>
              <div>
                <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--accent-purple)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
                  Threat Heuristic Evaluation Complete
                </span>
                <h3 className="card-title" style={{ marginTop: '0.2rem' }}>
                  Phishing Risk Assessment
                </h3>
              </div>

              {result.analyzedAt && (
                <div style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }} title={formatDateTime(result.analyzedAt)}>
                  Scanned {formatRelativeTime(result.analyzedAt)}
                </div>
              )}
            </div>

            {/* Score Visualization Gauge */}
            <div style={{ marginBottom: '1.5rem' }}>
              <PhishingScoreMeter score={result.riskScore} level={result.riskLevel} />
            </div>

            {/* Recommendation Callout Banner */}
            {result.recommendation && (
              <div style={{ marginBottom: '1.5rem' }}>
                {(() => {
                  const recStyle = getRecommendationStyle(result.riskLevel);
                  const RecIcon = recStyle.icon;
                  return (
                    <div
                      style={{
                        padding: '1.1rem 1.25rem',
                        backgroundColor: recStyle.bg,
                        border: `1px solid ${recStyle.border}`,
                        borderRadius: 'var(--radius-md)',
                        display: 'flex',
                        alignItems: 'flex-start',
                        gap: '0.85rem'
                      }}
                    >
                      <RecIcon size={20} style={{ color: recStyle.color, flexShrink: 0, marginTop: '0.1rem' }} aria-hidden="true" />
                      <div>
                        <div style={{ fontSize: '0.8rem', fontWeight: 700, color: recStyle.color, textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.25rem' }}>
                          {recStyle.title}
                        </div>
                        <p style={{ fontSize: '0.9rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                          {result.recommendation}
                        </p>
                      </div>
                    </div>
                  );
                })()}
              </div>
            )}

            {/* Embedded Linked URL Security Card (if any link signals detected) */}
            {result.signals && result.signals.some(s => s.category === 'SUSPICIOUS_LINK') && (
              <div style={{ marginBottom: '1.5rem' }}>
                <LinkedUrlCard signals={result.signals} />
              </div>
            )}

            {/* Security Signals & Reasons List */}
            <PhishingSignalsList signals={result.signals} reasons={result.reasons} />
          </div>
        </div>
      ) : (
        /* Empty State Educational Guide */
        <div className="card" style={{ padding: '2.5rem 1.5rem', textAlign: 'center' }}>
          <div
            style={{
              width: '56px',
              height: '56px',
              borderRadius: '50%',
              backgroundColor: 'rgba(139, 92, 246, 0.1)',
              border: '1px solid rgba(139, 92, 246, 0.25)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'var(--accent-purple)',
              margin: '0 auto 1.25rem'
            }}
          >
            <MailWarning size={28} aria-hidden="true" />
          </div>

          <h3 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
            Paste a suspicious message above to begin
          </h3>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '580px', margin: '0 auto 2rem' }}>
            NEXUS automatically extracts psychological coercion vectors, urgency tactics, credential harvesting patterns, and evaluates embedded links passively.
          </p>

          <div className="grid-3" style={{ textAlign: 'left', gap: '1rem' }}>
            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1.1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#f59e0b' }}>
                <Zap size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Urgency & Threat Coercion
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Detects artificial time limits, immediate suspension threats, legal penalties, and panic-inducing language.
              </p>
            </div>

            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1.1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#ef4444' }}>
                <KeyRound size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Credential & Financial Harvesting
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Flags attempts to solicit passwords, OTP codes, PINs, bank account numbers, credit card details, or crypto transfers.
              </p>
            </div>

            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1.1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-cyan)' }}>
                <UserX size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Impersonation & Deceptive Links
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Identifies spoofed institutions (banks, postal services, tech brands) and securely inspects embedded links without browser execution.
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default PhishingAnalyzer;
