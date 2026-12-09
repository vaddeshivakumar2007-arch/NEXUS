import React from 'react';
import { useLocation } from 'react-router-dom';
import useAuth from '../../hooks/useAuth';
import { Menu, ShieldCheck } from 'lucide-react';

export const Header = ({ onToggleSidebar }) => {
  const { user } = useAuth();
  const location = useLocation();

  // Map path to human-readable page name
  const getPageTitle = (pathname) => {
    switch (pathname) {
      case '/dashboard':
        return 'Cyber Defense Overview';
      case '/url-analyzer':
        return 'URL Risk & Threat Engine';
      case '/phishing-analyzer':
        return 'Phishing & Social Engineering Analyzer';
      case '/qr-analyzer':
        return 'QR Code Security Analyzer';
      case '/password-analyzer':
        return 'Password Security Analyzer';
      case '/history':
        return 'Security History';
      case '/profile':
        return 'User Profile & Credentials';
      default:
        return 'Security Platform';
    }
  };

  return (
    <header
      style={{
        height: 'var(--header-height)',
        backgroundColor: 'var(--bg-surface)',
        borderBottom: '1px solid var(--border-subtle)',
        padding: '0 1.5rem',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        position: 'sticky',
        top: 0,
        zIndex: 30,
        backdropFilter: 'blur(10px)',
        WebkitBackdropFilter: 'blur(10px)'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', minWidth: 0 }}>
        {/* Mobile Sidebar Toggle Button */}
        <button
          type="button"
          onClick={onToggleSidebar}
          className="mobile-toggle-btn"
          aria-label="Open navigation menu"
          title="Toggle navigation menu"
        >
          <Menu size={22} />
        </button>

        <div style={{ minWidth: 0 }}>
          <h1
            style={{
              fontSize: '1.05rem',
              fontWeight: 600,
              color: 'var(--text-primary)',
              margin: 0,
              whiteSpace: 'nowrap',
              overflow: 'hidden',
              textOverflow: 'ellipsis'
            }}
          >
            {getPageTitle(location.pathname)}
          </h1>
          <div
            style={{
              fontSize: '0.725rem',
              color: 'var(--text-muted)',
              whiteSpace: 'nowrap',
              overflow: 'hidden',
              textOverflow: 'ellipsis'
            }}
          >
            NEXUS &bull; <span style={{ fontFamily: 'var(--font-mono)' }}>{location.pathname}</span>
          </div>
        </div>
      </div>

      {/* Right Telemetry Information (Hidden or compacted on smaller viewports) */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexShrink: 0 }}>
        {/* Backend Connectivity Status Pill */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.45rem',
            padding: '0.35rem 0.75rem',
            borderRadius: 'var(--radius-full)',
            backgroundColor: 'rgba(16, 185, 129, 0.08)',
            border: '1px solid rgba(16, 185, 129, 0.25)',
            fontSize: '0.75rem',
            color: '#34d399'
          }}
          title="NEXUS Backend Core Online at :8081"
        >
          <span className="status-dot status-dot-online" />
          <span>Live :8081</span>
        </div>

        {/* Security Shield Indicator */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.4rem',
            padding: '0.35rem 0.75rem',
            borderRadius: 'var(--radius-full)',
            backgroundColor: 'rgba(6, 182, 212, 0.08)',
            border: '1px solid rgba(6, 182, 212, 0.25)',
            fontSize: '0.75rem',
            color: 'var(--accent-cyan)'
          }}
          title="Protected Authenticated Session"
        >
          <ShieldCheck size={14} />
          <span className="desktop-only" style={{ display: 'inline' }}>Protected</span>
        </div>
      </div>
    </header>
  );
};

export default Header;
