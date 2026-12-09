import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert, ArrowLeft } from 'lucide-react';

export const NotFound = () => {
  return (
    <div
      style={{
        minHeight: '75vh',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        textAlign: 'center',
        padding: '2rem 1rem'
      }}
    >
      <div
        style={{
          width: '68px',
          height: '68px',
          borderRadius: 'var(--radius-lg)',
          backgroundColor: 'var(--status-danger-bg)',
          border: '1px solid var(--status-danger-border)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: 'var(--status-danger)',
          marginBottom: '1.5rem',
          boxShadow: 'var(--shadow-danger)'
        }}
      >
        <ShieldAlert size={36} aria-hidden="true" />
      </div>

      <div
        style={{
          fontSize: '0.85rem',
          fontWeight: 700,
          color: 'var(--status-danger)',
          textTransform: 'uppercase',
          letterSpacing: '0.1em',
          marginBottom: '0.5rem'
        }}
      >
        Error 404 &bull; Security Route Not Found
      </div>

      <h1
        style={{
          fontSize: '2rem',
          fontWeight: 700,
          color: 'var(--text-primary)',
          marginBottom: '0.75rem',
          maxWidth: '600px'
        }}
      >
        Security Vector Not Found
      </h1>

      <p
        style={{
          color: 'var(--text-secondary)',
          fontSize: '0.95rem',
          maxWidth: '480px',
          marginBottom: '2rem',
          lineHeight: 1.5
        }}
      >
        The requested security route does not exist or has been relocated within the defense network.
      </p>

      <Link to="/dashboard" className="btn btn-primary" style={{ padding: '0.625rem 1.5rem' }}>
        <ArrowLeft size={16} aria-hidden="true" />
        <span>Return to Dashboard</span>
      </Link>
    </div>
  );
};

export default NotFound;
