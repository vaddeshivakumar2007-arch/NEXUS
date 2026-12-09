import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight } from 'lucide-react';

/**
 * Defensive Module Analytics Card showing granular risk breakdown (Low, Med, High, Crit).
 */
export const AnalyzerCard = ({
  title,
  description,
  path,
  icon: Icon,
  accentColor = 'var(--accent-cyan)',
  metrics = { total: 0, low: 0, medium: 0, high: 0, critical: 0 }
}) => {
  const total = Number(metrics?.total || 0);
  const low = Number(metrics?.low || 0);
  const medium = Number(metrics?.medium || 0);
  const high = Number(metrics?.high || 0);
  const critical = Number(metrics?.critical || 0);

  // Compute percentages for segmented progress bar
  const lowPct = total > 0 ? (low / total) * 100 : 0;
  const medPct = total > 0 ? (medium / total) * 100 : 0;
  const highPct = total > 0 ? (high / total) * 100 : 0;
  const critPct = total > 0 ? (critical / total) * 100 : 0;

  return (
    <div
      className="card"
      style={{
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        position: 'relative',
        overflow: 'hidden'
      }}
    >
      <div>
        {/* Header with Icon and Title */}
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div
              style={{
                width: '40px',
                height: '40px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'rgba(255, 255, 255, 0.04)',
                border: '1px solid var(--border-medium)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: accentColor
              }}
              aria-hidden="true"
            >
              <Icon size={20} />
            </div>
            <div>
              <h4 style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-primary)', margin: 0 }}>
                {title}
              </h4>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                {total} total evaluation{total === 1 ? '' : 's'}
              </span>
            </div>
          </div>

          <Link
            to={path}
            className="btn btn-outline"
            style={{
              padding: '0.35rem 0.65rem',
              fontSize: '0.75rem',
              gap: '0.25rem'
            }}
            title={`Open ${title}`}
          >
            <span>Scan</span>
            <ArrowUpRight size={14} />
          </Link>
        </div>

        {/* Description */}
        <p style={{ fontSize: '0.825rem', color: 'var(--text-secondary)', marginBottom: '1.25rem', lineHeight: 1.45 }}>
          {description}
        </p>

        {/* Segmented Distribution Bar */}
        <div style={{ marginBottom: '1rem' }}>
          <div
            style={{
              height: '6px',
              width: '100%',
              backgroundColor: 'rgba(255, 255, 255, 0.06)',
              borderRadius: 'var(--radius-full)',
              display: 'flex',
              overflow: 'hidden',
              marginBottom: '0.5rem'
            }}
            title={`Distribution: ${low} Low, ${medium} Medium, ${high} High, ${critical} Critical`}
          >
            {total === 0 ? (
              <div style={{ width: '100%', backgroundColor: 'var(--border-subtle)' }} />
            ) : (
              <>
                {lowPct > 0 && (
                  <div
                    style={{
                      width: `${lowPct}%`,
                      backgroundColor: '#10b981',
                      transition: 'width 0.4s ease'
                    }}
                  />
                )}
                {medPct > 0 && (
                  <div
                    style={{
                      width: `${medPct}%`,
                      backgroundColor: '#f59e0b',
                      transition: 'width 0.4s ease'
                    }}
                  />
                )}
                {highPct > 0 && (
                  <div
                    style={{
                      width: `${highPct}%`,
                      backgroundColor: '#ef4444',
                      transition: 'width 0.4s ease'
                    }}
                  />
                )}
                {critPct > 0 && (
                  <div
                    style={{
                      width: `${critPct}%`,
                      backgroundColor: '#dc2626',
                      transition: 'width 0.4s ease'
                    }}
                  />
                )}
              </>
            )}
          </div>
        </div>

        {/* Metrics Grid */}
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(4, 1fr)',
            gap: '0.5rem',
            textAlign: 'center',
            backgroundColor: 'rgba(10, 13, 20, 0.4)',
            padding: '0.625rem',
            borderRadius: 'var(--radius-md)',
            border: '1px solid var(--border-subtle)'
          }}
        >
          <div>
            <div style={{ fontSize: '0.65rem', fontWeight: 600, color: '#34d399', textTransform: 'uppercase' }}>
              Low
            </div>
            <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)', fontFamily: 'var(--font-mono)' }}>
              {low}
            </div>
          </div>

          <div>
            <div style={{ fontSize: '0.65rem', fontWeight: 600, color: '#fbbf24', textTransform: 'uppercase' }}>
              Medium
            </div>
            <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)', fontFamily: 'var(--font-mono)' }}>
              {medium}
            </div>
          </div>

          <div>
            <div style={{ fontSize: '0.65rem', fontWeight: 600, color: '#f87171', textTransform: 'uppercase' }}>
              High
            </div>
            <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)', fontFamily: 'var(--font-mono)' }}>
              {high}
            </div>
          </div>

          <div>
            <div style={{ fontSize: '0.65rem', fontWeight: 600, color: '#fca5a5', textTransform: 'uppercase' }}>
              Crit
            </div>
            <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)', fontFamily: 'var(--font-mono)' }}>
              {critical}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AnalyzerCard;
