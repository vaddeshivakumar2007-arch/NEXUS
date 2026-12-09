import React, { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import dashboardService from '../services/dashboardService';
import SummaryCard from '../components/dashboard/SummaryCard';
import AnalyzerCard from '../components/dashboard/AnalyzerCard';
import RiskChart from '../components/dashboard/RiskChart';
import RecentActivity from '../components/dashboard/RecentActivity';
import EmptyState from '../components/dashboard/EmptyState';
import PageHeader from '../components/common/PageHeader';
import ErrorState from '../components/common/ErrorState';
import SkeletonLoader from '../components/common/SkeletonLoader';
import {
  ShieldCheck,
  AlertOctagon,
  AlertTriangle,
  Globe,
  MailWarning,
  QrCode,
  KeyRound,
  History,
  RefreshCw
} from 'lucide-react';

/**
 * NEXUS Unified Cyber Defense Dashboard.
 * Connects to GET /api/dashboard to display live security telemetry,
 * aggregated risk distribution, analyzer breakdowns, and recent activity.
 */
export const Dashboard = () => {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState(null);

  const fetchDashboardData = useCallback(async (isManualRefresh = false) => {
    if (isManualRefresh) {
      setRefreshing(true);
    } else {
      setLoading(true);
    }
    setError(null);

    try {
      const response = await dashboardService.getDashboardData();
      const payload = response?.data ? response.data : response;
      setData(payload);
    } catch (err) {
      // Friendly, non-technical error without exposing stack traces, SQL, or JWTs
      if (err.response?.status !== 401) {
        setError('Unable to load your security dashboard. Please check your connection and try again.');
      }
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    fetchDashboardData(false);
  }, [fetchDashboardData]);

  // Loading Skeleton State
  if (loading) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
        <SkeletonLoader type="full" />
      </div>
    );
  }

  // Error State
  if (error && !data) {
    return (
      <ErrorState
        title="Dashboard Telemetry Unavailable"
        message={error}
        onRetry={() => fetchDashboardData(false)}
        retryLabel="Retry Connection"
      />
    );
  }

  const summary = data?.summary || {
    totalScans: 0,
    lowRiskScans: 0,
    mediumRiskScans: 0,
    highRiskScans: 0,
    criticalScans: 0
  };

  const username = user?.username || data?.user?.username || 'Security Operator';
  const totalScans = Number(summary.totalScans || 0);

  const headerActions = (
    <>
      <button
        type="button"
        onClick={() => fetchDashboardData(true)}
        disabled={refreshing}
        className="btn btn-outline"
        style={{ fontSize: '0.85rem' }}
        title="Refresh Telemetry"
        aria-label="Refresh Dashboard Telemetry"
      >
        <RefreshCw size={16} className={refreshing ? 'spinner' : ''} aria-hidden="true" />
        <span>{refreshing ? 'Syncing...' : 'Refresh'}</span>
      </button>

      <Link to="/history" className="btn btn-secondary" style={{ fontSize: '0.85rem' }}>
        <History size={16} aria-hidden="true" />
        <span>Scan History</span>
      </Link>
    </>
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top Banner PageHeader */}
      <PageHeader
        title={`Welcome, ${username}`}
        subtitle="NEXUS zero-trust personal cyber defense core is active. Real-time telemetry aggregates local URL heuristics, social engineering detection, and in-memory QR decoding."
        statusLevel="ONLINE"
        statusLabel="DEFENSE ACTIVE"
        badgeVariant="cyan"
        actions={headerActions}
      />

      {/* Empty State vs Active Dashboard */}
      {totalScans === 0 ? (
        <EmptyState />
      ) : (
        <>
          {/* High-Level Telemetry Cards */}
          <div className="grid-4">
            <SummaryCard
              title="Total Scans"
              value={summary.totalScans}
              subtitle="All defensive modules combined"
              icon={ShieldCheck}
              variant="cyan"
            />
            <SummaryCard
              title="Clean / Low Risk"
              value={summary.lowRiskScans}
              subtitle="Verified benign or minimal risk"
              icon={ShieldCheck}
              variant="success"
              badgeText={`${totalScans > 0 ? Math.round((summary.lowRiskScans / totalScans) * 100) : 0}%`}
            />
            <SummaryCard
              title="High Risk Detections"
              value={summary.highRiskScans}
              subtitle="Elevated threat heuristics triggered"
              icon={AlertTriangle}
              variant="danger"
            />
            <SummaryCard
              title="Critical Threats"
              value={summary.criticalScans}
              subtitle="Confirmed severe attacks & exploits"
              icon={AlertOctagon}
              variant="critical"
            />
          </div>

          {/* Middle Row: Threat Distribution Donut + Analyzer Breakdown Grid */}
          <div className="grid-2" style={{ alignItems: 'stretch' }}>
            {/* Threat Distribution Chart */}
            <RiskChart summary={summary} />

            {/* Individual Defensive Modules Breakdown */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
              <AnalyzerCard
                title="URL Security"
                description="Heuristic parsing, obfuscation detection, and phishing domain checks."
                path="/url-analyzer"
                icon={Globe}
                accentColor="var(--accent-cyan)"
                metrics={data?.url}
              />
              <AnalyzerCard
                title="Phishing Security"
                description="Natural language social engineering detector for emails and SMS lures."
                path="/phishing-analyzer"
                icon={MailWarning}
                accentColor="var(--accent-purple)"
                metrics={data?.phishing}
              />
              <AnalyzerCard
                title="QR Code Security"
                description="In-memory decoder and classifier for rogue Wi-Fi, triggers, and URL payloads."
                path="/qr-analyzer"
                icon={QrCode}
                accentColor="var(--accent-blue)"
                metrics={data?.qr}
              />
            </div>
          </div>

          {/* Quick-Launch Banner for Password Security Analyzer */}
          <div
            className="card"
            style={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              flexWrap: 'wrap',
              gap: '1rem',
              backgroundColor: 'rgba(6, 182, 212, 0.05)',
              border: '1px solid rgba(6, 182, 212, 0.2)'
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', minWidth: 0 }}>
              <div
                style={{
                  width: '42px',
                  height: '42px',
                  borderRadius: 'var(--radius-md)',
                  backgroundColor: 'rgba(6, 182, 212, 0.12)',
                  border: '1px solid rgba(6, 182, 212, 0.3)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  color: 'var(--accent-cyan)',
                  flexShrink: 0
                }}
              >
                <KeyRound size={22} aria-hidden="true" />
              </div>
              <div>
                <h4 style={{ fontSize: '1rem', fontWeight: 600, color: 'var(--text-primary)', margin: 0 }}>
                  Password Entropy & Complexity Audit
                </h4>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', margin: '0.15rem 0 0' }}>
                  Evaluate password strength with zero server-side storage or database retention.
                </p>
              </div>
            </div>

            <Link to="/password-analyzer" className="btn btn-outline" style={{ fontSize: '0.85rem' }}>
              <span>Audit Password</span>
            </Link>
          </div>

          {/* Recent Security Activity Feed */}
          <RecentActivity activities={data?.recentActivities || []} />
        </>
      )}
    </div>
  );
};

export default Dashboard;
