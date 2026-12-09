import React from 'react';
import { Link } from 'react-router-dom';
import { Globe, MailWarning, QrCode, ArrowRight, Clock, Shield } from 'lucide-react';
import RiskBadge from './RiskBadge';
import { formatRelativeTime, formatDateTime } from '../../utils/dateUtils';

/**
 * Recent Security Activity Feed Component.
 * Displays sanitized audit trails of recent defensive scans.
 */
export const RecentActivity = ({ activities = [] }) => {
  const getModuleMeta = (type) => {
    switch (String(type).toUpperCase()) {
      case 'URL':
        return {
          label: 'URL Security Analysis',
          icon: Globe,
          color: 'var(--accent-cyan)',
          path: '/url-analyzer'
        };
      case 'PHISHING':
        return {
          label: 'Phishing Threat Analysis',
          icon: MailWarning,
          color: 'var(--accent-purple)',
          path: '/phishing-analyzer'
        };
      case 'QR':
        return {
          label: 'QR Code Security Scan',
          icon: QrCode,
          color: 'var(--accent-blue)',
          path: '/qr-analyzer'
        };
      default:
        return {
          label: 'Security Analysis',
          icon: Shield,
          color: 'var(--text-secondary)',
          path: '/dashboard'
        };
    }
  };

  return (
    <div className="card">
      {/* Header */}
      <div className="card-header" style={{ marginBottom: '1.25rem' }}>
        <div>
          <h3 className="card-title">
            <Clock size={18} style={{ color: 'var(--accent-cyan)' }} />
            Recent Security Activity
          </h3>
          <p className="card-subtitle">
            Real-time audit feed of recent heuristic evaluations across all defensive modules.
          </p>
        </div>

        <Link
          to="/history"
          className="btn btn-outline"
          style={{
            fontSize: '0.8rem',
            padding: '0.4rem 0.8rem'
          }}
        >
          <span>Full History</span>
          <ArrowRight size={14} />
        </Link>
      </div>

      {/* Activity List */}
      {activities.length === 0 ? (
        <div
          style={{
            padding: '3rem 1.5rem',
            textAlign: 'center',
            color: 'var(--text-muted)',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            gap: '0.75rem'
          }}
        >
          <Shield size={36} style={{ opacity: 0.4 }} />
          <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
            No recent security activities recorded.
          </p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
          {activities.map((item, index) => {
            const moduleMeta = getModuleMeta(item.type);
            const Icon = moduleMeta.icon;

            return (
              <div
                key={item.id ? `${item.type}-${item.id}` : `activity-${index}`}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: '1rem',
                  backgroundColor: 'rgba(17, 23, 38, 0.6)',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid var(--border-subtle)',
                  transition: 'background-color var(--transition-fast), border-color var(--transition-fast)',
                  flexWrap: 'wrap',
                  gap: '0.75rem'
                }}
                className="activity-item"
              >
                {/* Module Icon and Title */}
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.875rem', minWidth: '220px', flex: '1 1 250px' }}>
                  <div
                    style={{
                      width: '38px',
                      height: '38px',
                      borderRadius: 'var(--radius-md)',
                      backgroundColor: 'rgba(255, 255, 255, 0.04)',
                      border: '1px solid var(--border-medium)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      color: moduleMeta.color,
                      flexShrink: 0
                    }}
                    aria-hidden="true"
                  >
                    <Icon size={18} />
                  </div>

                  <div>
                    <div style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                      {moduleMeta.label}
                    </div>
                    <div
                      style={{
                        fontSize: '0.775rem',
                        color: 'var(--text-muted)',
                        maxWidth: '350px',
                        whiteSpace: 'nowrap',
                        overflow: 'hidden',
                        textOverflow: 'ellipsis'
                      }}
                      title={item.summary || ''}
                    >
                      {item.summary || 'Security Assessment'}
                    </div>
                  </div>
                </div>

                {/* Score & Risk Badge */}
                <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                  <div style={{ textAlign: 'right' }}>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      Score
                    </div>
                    <div
                      style={{
                        fontSize: '0.95rem',
                        fontWeight: 700,
                        fontFamily: 'var(--font-mono)',
                        color: 'var(--text-primary)'
                      }}
                    >
                      {item.riskScore !== undefined ? `${item.riskScore}/100` : 'N/A'}
                    </div>
                  </div>

                  <RiskBadge level={item.riskLevel} />
                </div>

                {/* Timestamp */}
                <div
                  style={{
                    fontSize: '0.75rem',
                    color: 'var(--text-muted)',
                    minWidth: '90px',
                    textAlign: 'right'
                  }}
                  title={formatDateTime(item.analyzedAt)}
                >
                  {formatRelativeTime(item.analyzedAt)}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default RecentActivity;
