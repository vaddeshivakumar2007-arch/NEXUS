import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import urlService from '../services/urlService';
import UrlScoreMeter from '../components/url/UrlScoreMeter';
import SecuritySignalsList from '../components/url/SecuritySignalsList';
import PageHeader from '../components/common/PageHeader';
import NoticeBanner from '../components/common/NoticeBanner';
import { formatDateTime, formatRelativeTime } from '../utils/dateUtils';
import {
  Globe,
  Shield,
  ShieldCheck,
  AlertTriangle,
  AlertOctagon,
  History,
  Search,
  RotateCcw,
  Layers,
  Network,
  Lock,
  Copy,
  Check
} from 'lucide-react';

/**
 * URL Risk & Threat Engine Analyzer Page.
 * Evaluates target links passively via the backend explainable rule engine.
 */
export const UrlAnalyzer = () => {
  const [urlInput, setUrlInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);
  const [copied, setCopied] = useState(false);

  // Quick-test sample URLs demonstrating different heuristic trigger layers
  const sampleUrls = [
    { label: 'Safe HTTPS', url: 'https://google.com' },
    { label: 'Insecure HTTP', url: 'http://example-portal.com/login' },
    { label: 'IP Address Host', url: 'http://192.168.1.100/admin/verify' },
    { label: 'Brand Spoofing', url: 'http://paypal.account-verify.security-update.com/signin' }
  ];

  const handleSelectSample = (sample) => {
    setUrlInput(sample);
    setError(null);
  };

  const handleClear = () => {
    setUrlInput('');
    setError(null);
    setResult(null);
  };

  const validateInput = (raw) => {
    if (!raw || !raw.trim()) {
      return 'Please enter a URL to analyze.';
    }
    const trimmed = raw.trim();
    if (trimmed.length > 2048) {
      return 'URL exceeds the maximum allowed length of 2048 characters.';
    }
    if (trimmed.length < 3 || !/[a-zA-Z0-9]/.test(trimmed)) {
      return 'Please enter a valid URL or domain address.';
    }
    return null;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationError = validateInput(urlInput);
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await urlService.analyzeUrl(urlInput.trim());
      const data = response?.data ? response.data : response;
      setResult(data);
    } catch (err) {
      // Friendly, non-technical error handling
      if (err.status === 400) {
        setError(err.message || 'Please enter a valid URL.');
      } else if (err.status === 401) {
        setError('Your session has expired. Please log in again.');
      } else if (err.status === 0) {
        setError('Unable to connect to NEXUS backend server on http://localhost:8081.');
      } else {
        setError('NEXUS could not analyze this URL at this time. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleCopyUrl = (text) => {
    if (!text) return;
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const getRecommendationStyle = (level) => {
    const norm = String(level || '').toUpperCase();
    if (norm === 'CRITICAL') {
      return {
        bg: 'var(--status-critical-bg)',
        border: 'var(--status-critical-border)',
        color: '#fca5a5',
        icon: AlertOctagon,
        title: 'Critical Threat Recommendation'
      };
    }
    if (norm === 'HIGH') {
      return {
        bg: 'var(--status-danger-bg)',
        border: 'var(--status-danger-border)',
        color: '#f87171',
        icon: AlertTriangle,
        title: 'High Risk Recommendation'
      };
    }
    if (norm === 'MEDIUM') {
      return {
        bg: 'var(--status-warning-bg)',
        border: 'var(--status-warning-border)',
        color: '#fbbf24',
        icon: AlertTriangle,
        title: 'Medium Caution Recommendation'
      };
    }
    return {
      bg: 'var(--status-success-bg)',
      border: 'var(--status-success-border)',
      color: '#34d399',
      icon: ShieldCheck,
      title: 'Low Risk Recommendation'
    };
  };

  const headerActions = (
    <Link to="/history" className="btn btn-outline" style={{ fontSize: '0.85rem' }}>
      <History size={16} aria-hidden="true" />
      <span>View Scan History</span>
    </Link>
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top PageHeader Banner */}
      <PageHeader
        icon={Globe}
        title="URL Risk & Threat Engine"
        subtitle="Deterministic heuristic evaluation for destination links, domain masquerading, IP address hosts, brand spoofing, and transport security."
        statusLevel="ONLINE"
        statusLabel="10 RULES ACTIVE"
        badgeVariant="cyan"
        actions={headerActions}
      />

      {/* Safety Notice Banner */}
      <NoticeBanner
        type="safety"
        title="Passive Security Analysis"
        message="NEXUS evaluates target links strictly as data. It does not ping, fetch, open, or execute the destination URL."
      />

      {/* URL Input Form Card */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{ marginBottom: '1rem' }}>
            <label
              htmlFor="url-input"
              className="form-label"
              style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}
            >
              <span>Target URL or Domain to Analyze</span>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Max 2048 chars</span>
            </label>

            <div style={{ position: 'relative', display: 'flex', alignItems: 'center' }}>
              <div
                style={{
                  position: 'absolute',
                  left: '1rem',
                  color: 'var(--text-muted)',
                  display: 'flex',
                  alignItems: 'center',
                  pointerEvents: 'none'
                }}
              >
                <Search size={18} aria-hidden="true" />
              </div>

              <input
                type="text"
                id="url-input"
                name="url"
                value={urlInput}
                onChange={(e) => {
                  setUrlInput(e.target.value);
                  if (error) setError(null);
                }}
                placeholder="https://example.com/security/login or suspicious-domain.xyz"
                className="form-control"
                style={{
                  paddingLeft: '2.75rem',
                  paddingRight: urlInput ? '2.5rem' : '1rem',
                  fontFamily: 'var(--font-mono)',
                  fontSize: '0.925rem'
                }}
                disabled={loading}
                autoComplete="off"
                autoFocus
              />

              {urlInput && !loading && (
                <button
                  type="button"
                  onClick={handleClear}
                  className="btn-icon"
                  style={{
                    position: 'absolute',
                    right: '0.75rem'
                  }}
                  title="Clear input"
                  aria-label="Clear URL input"
                >
                  <RotateCcw size={16} />
                </button>
              )}
            </div>
          </div>

          {/* Quick-Test Sample Pills */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 500 }}>
              Test Heuristics:
            </span>
            {sampleUrls.map((sample) => (
              <button
                key={sample.label}
                type="button"
                onClick={() => handleSelectSample(sample.url)}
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
                  e.currentTarget.style.borderColor = 'var(--accent-cyan)';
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

          {/* Error Message */}
          {error && (
            <div className="alert alert-danger" role="alert">
              <AlertTriangle size={18} style={{ flexShrink: 0 }} aria-hidden="true" />
              <div>{error}</div>
            </div>
          )}

          {/* Form Submit & Reset Buttons */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <button
              type="submit"
              disabled={loading || !urlInput.trim()}
              className="btn btn-primary"
              style={{ minWidth: '160px' }}
            >
              {loading ? (
                <>
                  <div className="spinner" style={{ width: '16px', height: '16px', borderWidth: '2px' }} />
                  <span>Evaluating Signals...</span>
                </>
              ) : (
                <>
                  <Shield size={16} aria-hidden="true" />
                  <span>Analyze URL</span>
                </>
              )}
            </button>

            {(urlInput || result) && !loading && (
              <button
                type="button"
                onClick={handleClear}
                className="btn btn-secondary"
              >
                Reset
              </button>
            )}
          </div>
        </form>
      </div>

      {/* Result Section vs Empty Guide Section */}
      {result ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          {/* Assessment Header Card */}
          <div className="card">
            <div className="card-header" style={{ marginBottom: '1rem' }}>
              <div>
                <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--accent-cyan)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
                  Cybersecurity Assessment Complete
                </span>
                <h3 className="card-title" style={{ marginTop: '0.2rem' }}>
                  URL Evaluation Results
                </h3>
              </div>

              {result.analyzedAt && (
                <div style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }} title={formatDateTime(result.analyzedAt)}>
                  Scanned {formatRelativeTime(result.analyzedAt)}
                </div>
              )}
            </div>

            {/* Target URL Display with Safe Copy Button */}
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                padding: '0.75rem 1rem',
                backgroundColor: 'rgba(10, 13, 20, 0.7)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                marginBottom: '1.5rem',
                gap: '0.75rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', minWidth: 0 }}>
                <Globe size={16} style={{ color: 'var(--text-muted)', flexShrink: 0 }} aria-hidden="true" />
                <span
                  style={{
                    fontFamily: 'var(--font-mono)',
                    fontSize: '0.875rem',
                    color: 'var(--text-primary)',
                    wordBreak: 'break-all'
                  }}
                >
                  {result.url}
                </span>
              </div>

              <button
                type="button"
                onClick={() => handleCopyUrl(result.url)}
                className="btn btn-outline"
                style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', flexShrink: 0 }}
                title="Copy Sanitized URL"
                aria-label="Copy Analyzed URL"
              >
                {copied ? <Check size={14} style={{ color: 'var(--status-success)' }} /> : <Copy size={14} />}
                <span>{copied ? 'Copied' : 'Copy'}</span>
              </button>
            </div>

            {/* Score Visualization Meter */}
            <div style={{ marginBottom: '1.5rem' }}>
              <UrlScoreMeter score={result.riskScore} level={result.riskLevel} />
            </div>

            {/* Recommendation Panel */}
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

            {/* Explainable Signals List */}
            <SecuritySignalsList reasons={result.reasons} />
          </div>
        </div>
      ) : (
        /* Empty State Guide Section */
        <div className="card" style={{ padding: '2.5rem 1.5rem', textAlign: 'center' }}>
          <div
            style={{
              width: '56px',
              height: '56px',
              borderRadius: '50%',
              backgroundColor: 'rgba(6, 182, 212, 0.1)',
              border: '1px solid rgba(6, 182, 212, 0.25)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'var(--accent-cyan)',
              margin: '0 auto 1.25rem'
            }}
          >
            <Shield size={28} aria-hidden="true" />
          </div>

          <h3 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
            Ready to Evaluate Target URLs
          </h3>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '540px', margin: '0 auto 2rem' }}>
            Enter any suspicious link or domain name above to trigger the NEXUS multi-layer heuristic security inspection.
          </p>

          <div className="grid-3" style={{ textAlign: 'left' }}>
            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-cyan)' }}>
                <Lock size={16} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Transport & Protocols
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.4 }}>
                Evaluates HTTPS encryption, non-standard ports, and cleartext credential transmission risks.
              </p>
            </div>

            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-purple)' }}>
                <Network size={16} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Host & IP Obfuscation
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.4 }}>
                Detects direct IPv4/IPv6 host addresses, excessive subdomain stacking, and deceptive TLDs.
              </p>
            </div>

            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-teal)' }}>
                <Layers size={16} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Brand & Keyword Signals
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.4 }}>
                Identifies sensitive banking lures, brand impersonation keywords, and homoglyph tricks.
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default UrlAnalyzer;
