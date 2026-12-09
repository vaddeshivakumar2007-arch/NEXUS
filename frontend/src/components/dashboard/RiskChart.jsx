import React, { useState } from 'react';
import { PieChart, ShieldAlert, ShieldCheck } from 'lucide-react';

/**
 * Dynamic Risk Distribution Donut & Breakdown Chart.
 * Pure SVG implementation for maximum performance, crisp dark-mode rendering, and zero bundle bloat.
 */
export const RiskChart = ({ summary = { totalScans: 0, lowRiskScans: 0, mediumRiskScans: 0, highRiskScans: 0, criticalScans: 0 } }) => {
  const [hoveredSegment, setHoveredSegment] = useState(null);

  const total = Number(summary?.totalScans || 0);
  const low = Number(summary?.lowRiskScans || 0);
  const med = Number(summary?.mediumRiskScans || 0);
  const high = Number(summary?.highRiskScans || 0);
  const crit = Number(summary?.criticalScans || 0);

  const segments = [
    {
      key: 'LOW',
      label: 'Low / Safe',
      count: low,
      color: '#10b981',
      bgAlpha: 'rgba(16, 185, 129, 0.15)',
      description: 'Benign or minimal threat signals'
    },
    {
      key: 'MEDIUM',
      label: 'Medium Risk',
      count: med,
      color: '#f59e0b',
      bgAlpha: 'rgba(245, 158, 11, 0.15)',
      description: 'Suspicious or anomaly patterns'
    },
    {
      key: 'HIGH',
      label: 'High Risk',
      count: high,
      color: '#ef4444',
      bgAlpha: 'rgba(239, 68, 68, 0.15)',
      description: 'Likely malicious intent detected'
    },
    {
      key: 'CRITICAL',
      label: 'Critical Danger',
      count: crit,
      color: '#dc2626',
      bgAlpha: 'rgba(220, 38, 38, 0.25)',
      description: 'Severe exploit or phishing attack'
    }
  ];

  // Circle parameters
  const radius = 64;
  const circumference = 2 * Math.PI * radius; // ~402.12
  let accumulatedOffset = 0;

  const chartSegments = segments.map((seg) => {
    const percentage = total > 0 ? (seg.count / total) * 100 : 0;
    const strokeLength = (percentage / 100) * circumference;
    const offset = accumulatedOffset;
    accumulatedOffset += strokeLength;

    return {
      ...seg,
      percentage: percentage.toFixed(1),
      strokeLength,
      offset
    };
  });

  const activeInfo = hoveredSegment
    ? chartSegments.find((s) => s.key === hoveredSegment)
    : null;

  return (
    <div
      className="card"
      style={{
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        height: '100%'
      }}
    >
      <div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.25rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <PieChart size={18} style={{ color: 'var(--accent-cyan)' }} />
            <h3 style={{ fontSize: '1.1rem', fontWeight: 600, color: 'var(--text-primary)', margin: 0 }}>
              Overall Threat Distribution
            </h3>
          </div>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
            Telemetry Breakdown
          </span>
        </div>

        {total === 0 ? (
          <div
            style={{
              padding: '2.5rem 1rem',
              textAlign: 'center',
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              gap: '0.75rem'
            }}
          >
            <ShieldCheck size={36} style={{ color: 'var(--text-muted)', opacity: 0.5 }} />
            <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
              No threat telemetry data recorded yet.
            </p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
            {/* Donut Chart Visual */}
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                position: 'relative',
                padding: '0.5rem 0'
              }}
            >
              <svg
                width="180"
                height="180"
                viewBox="0 0 180 180"
                style={{ transform: 'rotate(-90deg)', overflow: 'visible' }}
                aria-label="Risk distribution donut chart"
                role="img"
              >
                {/* Background Ring */}
                <circle
                  cx="90"
                  cy="90"
                  r={radius}
                  fill="transparent"
                  stroke="rgba(255, 255, 255, 0.05)"
                  strokeWidth="18"
                />

                {/* Data Segments */}
                {chartSegments.map((seg) => {
                  if (seg.count === 0) return null;
                  const isHovered = hoveredSegment === seg.key;

                  return (
                    <circle
                      key={seg.key}
                      cx="90"
                      cy="90"
                      r={radius}
                      fill="transparent"
                      stroke={seg.color}
                      strokeWidth={isHovered ? 22 : 18}
                      strokeDasharray={`${seg.strokeLength} ${circumference - seg.strokeLength}`}
                      strokeDashoffset={-seg.offset}
                      strokeLinecap="butt"
                      style={{
                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                        cursor: 'pointer',
                        filter: isHovered ? `drop-shadow(0 0 8px ${seg.color})` : 'none'
                      }}
                      onMouseEnter={() => setHoveredSegment(seg.key)}
                      onMouseLeave={() => setHoveredSegment(null)}
                    />
                  );
                })}
              </svg>

              {/* Central Information */}
              <div
                style={{
                  position: 'absolute',
                  inset: 0,
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'center',
                  justifyContent: 'center',
                  pointerEvents: 'none'
                }}
              >
                <span
                  style={{
                    fontSize: '1.8rem',
                    fontWeight: 700,
                    fontFamily: 'var(--font-mono)',
                    color: activeInfo ? activeInfo.color : 'var(--text-primary)',
                    lineHeight: 1,
                    transition: 'color 0.2s ease'
                  }}
                >
                  {activeInfo ? activeInfo.count : total}
                </span>
                <span
                  style={{
                    fontSize: '0.65rem',
                    fontWeight: 600,
                    color: 'var(--text-muted)',
                    textTransform: 'uppercase',
                    letterSpacing: '0.08em',
                    marginTop: '0.25rem'
                  }}
                >
                  {activeInfo ? `${activeInfo.label}` : 'Total Scans'}
                </span>
              </div>
            </div>

            {/* Legend & Breakdown Table */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {chartSegments.map((seg) => {
                const isHovered = hoveredSegment === seg.key;
                return (
                  <div
                    key={seg.key}
                    onMouseEnter={() => setHoveredSegment(seg.key)}
                    onMouseLeave={() => setHoveredSegment(null)}
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      padding: '0.5rem 0.75rem',
                      borderRadius: 'var(--radius-md)',
                      backgroundColor: isHovered ? seg.bgAlpha : 'rgba(255, 255, 255, 0.02)',
                      border: `1px solid ${isHovered ? seg.color : 'transparent'}`,
                      transition: 'all 0.2s ease',
                      cursor: 'pointer'
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                      <span
                        style={{
                          width: '10px',
                          height: '10px',
                          borderRadius: '50%',
                          backgroundColor: seg.color,
                          boxShadow: `0 0 6px ${seg.color}`
                        }}
                      />
                      <div>
                        <div style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                          {seg.label}
                        </div>
                        <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                          {seg.description}
                        </div>
                      </div>
                    </div>

                    <div style={{ textAlign: 'right' }}>
                      <div
                        style={{
                          fontSize: '0.95rem',
                          fontWeight: 700,
                          color: seg.color,
                          fontFamily: 'var(--font-mono)'
                        }}
                      >
                        {seg.count}
                      </div>
                      <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                        {seg.percentage}%
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default RiskChart;
