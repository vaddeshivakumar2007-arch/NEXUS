import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldCheck, Globe, MailWarning, QrCode, KeyRound, ArrowRight } from 'lucide-react';

/**
 * Clean, actionable empty state when an authenticated user has zero scans.
 */
export const EmptyState = () => {
  const quickActions = [
    {
      title: 'Analyze a URL',
      description: 'Check links for phishing signatures, deceptive redirects, and malicious IP hosts.',
      path: '/url-analyzer',
      icon: Globe,
      color: 'var(--accent-cyan)'
    },
    {
      title: 'Check Phishing Message',
      description: 'Audit SMS, emails, and chat messages for urgent social engineering cues.',
      path: '/phishing-analyzer',
      icon: MailWarning,
      color: 'var(--accent-purple)'
    },
    {
      title: 'Scan a QR Code',
      description: 'Upload and decode QR codes safely in-memory to detect malicious payload URLs.',
      path: '/qr-analyzer',
      icon: QrCode,
      color: 'var(--accent-blue)'
    },
    {
      title: 'Audit Password Entropy',
      description: 'Test password resistance against brute-force attacks with zero data retention.',
      path: '/password-analyzer',
      icon: KeyRound,
      color: 'var(--accent-teal)'
    }
  ];

  return (
    <div
      className="card"
      style={{
        padding: '3rem 2rem',
        textAlign: 'center',
        background: 'linear-gradient(135deg, rgba(17, 23, 38, 0.8) 0%, rgba(22, 31, 51, 0.8) 100%)',
        border: '1px dashed var(--border-medium)',
        borderRadius: 'var(--radius-xl)'
      }}
    >
      <div
        style={{
          width: '64px',
          height: '64px',
          borderRadius: '50%',
          backgroundColor: 'rgba(6, 182, 212, 0.1)',
          border: '1px solid rgba(6, 182, 212, 0.25)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: 'var(--accent-cyan)',
          margin: '0 auto 1.5rem',
          boxShadow: 'var(--shadow-glow)'
        }}
      >
        <ShieldCheck size={32} />
      </div>

      <h3 style={{ fontSize: '1.4rem', fontWeight: 700, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
        No Security Scans Yet
      </h3>
      <p style={{ color: 'var(--text-secondary)', maxWidth: '560px', margin: '0 auto 2.5rem', fontSize: '0.95rem' }}>
        Your personal cyber defense log is currently empty. Run your first heuristic scan using any of the defensive analyzers below to populate your security telemetry.
      </p>

      <div className="grid-4" style={{ textAlign: 'left' }}>
        {quickActions.map((action) => {
          const Icon = action.icon;
          return (
            <Link
              key={action.path}
              to={action.path}
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-lg)',
                padding: '1.25rem',
                textDecoration: 'none',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'space-between',
                transition: 'all var(--transition-fast)'
              }}
              className="card-hover-action"
            >
              <div>
                <div
                  style={{
                    width: '36px',
                    height: '36px',
                    borderRadius: 'var(--radius-md)',
                    backgroundColor: 'rgba(255, 255, 255, 0.04)',
                    border: '1px solid var(--border-medium)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    color: action.color,
                    marginBottom: '1rem'
                  }}
                >
                  <Icon size={18} />
                </div>
                <h4 style={{ fontSize: '1rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.35rem' }}>
                  {action.title}
                </h4>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', lineHeight: 1.4 }}>
                  {action.description}
                </p>
              </div>

              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '0.35rem',
                  marginTop: '1.25rem',
                  fontSize: '0.8rem',
                  fontWeight: 600,
                  color: 'var(--accent-cyan)'
                }}
              >
                <span>Launch</span>
                <ArrowRight size={14} />
              </div>
            </Link>
          );
        })}
      </div>
    </div>
  );
};

export default EmptyState;
