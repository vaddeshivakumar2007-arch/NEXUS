import React from 'react';
import useAuth from '../hooks/useAuth';
import PageHeader from '../components/common/PageHeader';
import { User, ShieldCheck, Mail, Calendar, Key, Hash } from 'lucide-react';

export const Profile = () => {
  const { user } = useAuth();

  const formattedDate = user?.createdAt
    ? new Date(user.createdAt).toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    : 'Active Session';

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem', maxWidth: '880px' }}>
      {/* Top Banner PageHeader */}
      <PageHeader
        icon={User}
        title="User Profile & Credentials"
        subtitle="Account identity and authorization roles managed securely via Spring Security & stateless JSON Web Tokens."
        statusLevel="ONLINE"
        statusLabel={user?.role || 'ROLE_USER'}
        badgeVariant="cyan"
      />

      <div className="card">
        <div className="card-header">
          <div>
            <h3 className="card-title">
              <Key size={18} style={{ color: 'var(--accent-cyan)' }} aria-hidden="true" />
              <span>Identity & Session Verification</span>
            </h3>
            <p className="card-subtitle">
              Cryptographically verified profile parameters stored in your isolated tenant account.
            </p>
          </div>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem', marginTop: '0.5rem' }}>
          <div className="grid-2">
            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <User size={14} aria-hidden="true" />
                <span>Username</span>
              </div>
              <div style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                {user?.username || 'N/A'}
              </div>
            </div>

            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <Mail size={14} aria-hidden="true" />
                <span>Email Address</span>
              </div>
              <div style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                {user?.email || 'N/A'}
              </div>
            </div>
          </div>

          <div className="grid-2">
            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <Key size={14} aria-hidden="true" />
                <span>Security Role</span>
              </div>
              <div style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                {user?.role || 'ROLE_USER'}
              </div>
            </div>

            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <Hash size={14} aria-hidden="true" />
                <span>Account Identifier</span>
              </div>
              <div style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                #{user?.id || '1'}
              </div>
            </div>
          </div>

          <div className="grid-2">
            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <Calendar size={14} aria-hidden="true" />
                <span>Account Created</span>
              </div>
              <div style={{ fontSize: '0.95rem', fontWeight: 500, color: 'var(--text-secondary)' }}>
                {formattedDate}
              </div>
            </div>

            <div style={{ padding: '1.1rem', backgroundColor: 'var(--bg-surface)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-subtle)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.8rem', marginBottom: '0.35rem' }}>
                <ShieldCheck size={14} aria-hidden="true" />
                <span>Session Security</span>
              </div>
              <div style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--status-success)' }}>
                Authenticated (JWT Active)
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
