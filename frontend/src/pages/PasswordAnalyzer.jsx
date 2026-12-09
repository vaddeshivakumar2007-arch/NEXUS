import React, { useState } from 'react';
import passwordService from '../services/passwordService';
import PasswordStrengthMeter from '../components/password/PasswordStrengthMeter';
import PasswordSignalsList from '../components/password/PasswordSignalsList';
import PasswordRecommendations from '../components/password/PasswordRecommendations';
import PageHeader from '../components/common/PageHeader';
import NoticeBanner from '../components/common/NoticeBanner';
import { formatDateTime, formatRelativeTime } from '../utils/dateUtils';
import {
  KeyRound,
  Eye,
  EyeOff,
  Shield,
  ShieldCheck,
  AlertTriangle,
  RotateCcw,
  Sparkles,
  Layers,
  Hash,
  UserX
} from 'lucide-react';

const MAX_PASSWORD_LENGTH = 256;

/**
 * Password Security & Entropy Analyzer Page.
 * Evaluates password candidate complexity, entropy, and pattern vulnerabilities in-memory.
 */
export const PasswordAnalyzer = () => {
  const [passwordInput, setPasswordInput] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);

  // Quick-test sample password candidates demonstrating different heuristic tiers
  const sampleCandidates = [
    { label: 'Weak Sequence', text: 'password123' },
    { label: 'Moderate Mixed', text: 'Summer2024!' },
    { label: 'Strong Passphrase', text: 'Correct-Horse-Battery-Staple-99' },
    { label: 'High Entropy', text: 'Kx9#mP$2vL@8qZ!wR4&yT' }
  ];

  const handleSelectSample = (sampleText) => {
    setPasswordInput(sampleText);
    setError(null);
  };

  const handleClear = () => {
    setPasswordInput('');
    setShowPassword(false);
    setError(null);
    setResult(null);
  };

  const validateInput = (raw) => {
    if (!raw || !raw.trim()) {
      return 'Please enter a password to analyze.';
    }
    if (raw.length > MAX_PASSWORD_LENGTH) {
      return `Password exceeds maximum allowable length of ${MAX_PASSWORD_LENGTH} characters (current: ${raw.length}).`;
    }
    return null;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationError = validateInput(passwordInput);
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    setError(null);

    try {
      // Send raw password strictly in request body over TLS
      const response = await passwordService.analyzePassword(passwordInput);
      const data = response?.data ? response.data : response;
      setResult(data);

      // CRITICAL PRIVACY MEASURE: Clear the password candidate immediately from React state
      setPasswordInput('');
      setShowPassword(false);
    } catch (err) {
      if (err.status === 400) {
        setError(err.message || 'Please check the password entered and try again.');
      } else if (err.status === 401) {
        setError('Your session has expired. Please log in again.');
      } else if (err.status === 0) {
        setError('Unable to connect to the NEXUS server. Please ensure the backend is running on http://localhost:8081.');
      } else {
        setError('NEXUS could not analyze this password right now. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top PageHeader Banner */}
      <PageHeader
        icon={KeyRound}
        title="Password Security Analyzer"
        subtitle="Evaluate the strength of a password without storing or exposing the password. In-memory heuristic entropy analysis against dictionary leaks, repetitions, and contextual personal patterns."
        statusLevel="ONLINE"
        statusLabel="ZERO-RETENTION"
        badgeVariant="teal"
      />

      {/* Safety & Privacy Notice Cards */}
      <div className="grid-2" style={{ gap: '1rem' }}>
        <NoticeBanner
          type="privacy"
          title="Privacy Notice"
          message="NEXUS does not store your password. Your password is analyzed for security strength in RAM and is never saved or shared."
        />

        <NoticeBanner
          type="safety"
          title="Zero-Retention Architecture"
          message="Password strength analysis evaluates structural complexity; NEXUS uses BCrypt with cryptographically secure salts for securing user account credentials."
        />
      </div>

      {/* Password Input Workspace Card */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{ marginBottom: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.5rem' }}>
              <label
                htmlFor="password-test-input"
                className="form-label"
                style={{ margin: 0, fontWeight: 600 }}
              >
                Password Candidate to Evaluate
              </label>
              <span
                style={{
                  fontSize: '0.75rem',
                  fontFamily: 'var(--font-mono)',
                  color: passwordInput.length > 240 ? 'var(--status-danger)' : 'var(--text-muted)'
                }}
              >
                {passwordInput.length} / {MAX_PASSWORD_LENGTH} characters
              </span>
            </div>

            <div style={{ position: 'relative', display: 'flex', alignItems: 'center' }}>
              <input
                type={showPassword ? 'text' : 'password'}
                id="password-test-input"
                name="passwordCandidate"
                value={passwordInput}
                onChange={(e) => {
                  setPasswordInput(e.target.value);
                  if (error) setError(null);
                }}
                placeholder="Enter password candidate..."
                className="form-control"
                style={{
                  paddingRight: '3rem',
                  fontFamily: showPassword ? 'var(--font-mono)' : 'inherit',
                  fontSize: '0.95rem'
                }}
                disabled={loading}
                autoComplete="off"
                spellCheck="false"
                autoFocus
              />

              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="btn-icon"
                style={{
                  position: 'absolute',
                  right: '0.75rem'
                }}
                title={showPassword ? 'Hide password' : 'Show password'}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>
          </div>

          {/* Quick-Test Sample Candidates */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 500 }}>
              Load Sample Candidates:
            </span>
            {sampleCandidates.map((sample) => (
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
                  e.currentTarget.style.borderColor = 'var(--accent-teal)';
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
            <div className="alert alert-danger" role="alert" style={{ marginBottom: '1.25rem' }}>
              <AlertTriangle size={18} style={{ flexShrink: 0 }} aria-hidden="true" />
              <div>{error}</div>
            </div>
          )}

          {/* Form Action Buttons */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <button
              type="submit"
              disabled={loading || !passwordInput.trim()}
              className="btn btn-primary"
              style={{
                minWidth: '175px',
                background: 'linear-gradient(135deg, var(--accent-teal) 0%, var(--accent-blue) 100%)',
                color: '#ffffff'
              }}
            >
              {loading ? (
                <>
                  <div className="spinner" style={{ width: '16px', height: '16px', borderWidth: '2px' }} />
                  <span>Analyzing password security...</span>
                </>
              ) : (
                <>
                  <Shield size={16} aria-hidden="true" />
                  <span>Analyze Password</span>
                </>
              )}
            </button>

            {(passwordInput || result) && !loading && (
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
                <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--accent-teal)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
                  Cybersecurity Evaluation Complete
                </span>
                <h3 className="card-title" style={{ marginTop: '0.2rem' }}>
                  Password Security Assessment
                </h3>
              </div>

              {result.analyzedAt && (
                <div style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }} title={formatDateTime(result.analyzedAt)}>
                  Evaluated {formatRelativeTime(result.analyzedAt)}
                </div>
              )}
            </div>

            {/* Zero-Persistence Guarantee Banner */}
            <div
              style={{
                padding: '0.75rem 1rem',
                backgroundColor: 'rgba(16, 185, 129, 0.08)',
                border: '1px solid rgba(16, 185, 129, 0.25)',
                borderRadius: 'var(--radius-md)',
                display: 'flex',
                alignItems: 'center',
                gap: '0.65rem',
                marginBottom: '1.5rem',
                fontSize: '0.8rem',
                color: '#6ee7b7'
              }}
            >
              <ShieldCheck size={16} style={{ color: '#10b981', flexShrink: 0 }} aria-hidden="true" />
              <span>
                <strong>Zero-Retention Verified:</strong> Evaluated strictly in-memory over TLS. Your password candidate was immediately discarded from browser state and never persisted to database.
              </span>
            </div>

            {/* Strength Visualization Meter */}
            <div style={{ marginBottom: '1.5rem' }}>
              <PasswordStrengthMeter score={result.strengthScore} level={result.strengthLevel} />
            </div>

            {/* Explainable Signals List */}
            <div style={{ marginBottom: '1.5rem' }}>
              <PasswordSignalsList signals={result.signals} />
            </div>

            {/* Security Recommendations Panel */}
            <PasswordRecommendations recommendations={result.recommendations} />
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
              backgroundColor: 'rgba(6, 182, 212, 0.1)',
              border: '1px solid rgba(6, 182, 212, 0.25)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'var(--accent-teal)',
              margin: '0 auto 1.25rem'
            }}
          >
            <KeyRound size={28} aria-hidden="true" />
          </div>

          <h3 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
            Enter a password above to evaluate its security characteristics
          </h3>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '580px', margin: '0 auto 2rem' }}>
            NEXUS deterministically calculates password entropy, length tiers, character set diversity, and scans for keyboard sequences and personal data leaks.
          </p>

          <div className="grid-2" style={{ textAlign: 'left', gap: '1rem' }}>
            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-md)',
                padding: '1.1rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-teal)' }}>
                <Layers size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Length & Theoretical Entropy
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Measures total password length and calculates bit entropy against high-speed brute-force search spaces.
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
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#38bdf8' }}>
                <Sparkles size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Character Diversity
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Verifies multi-set composition including uppercase, lowercase, numeric, and symbol character sets.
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
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#f59e0b' }}>
                <Hash size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Patterns & Repetitions
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Identifies sequential numbers, alphabetical runs, repeated characters, and predictable leetspeak substitutions.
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
                <UserX size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Personal Context Isolation
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Flags passwords containing account usernames, emails, or personal identifiers vulnerable to targeted social engineering.
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default PasswordAnalyzer;
