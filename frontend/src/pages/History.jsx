import React, { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import historyService from '../services/historyService';
import AnalyzerTypeBadge from '../components/history/AnalyzerTypeBadge';
import HistoryDetailsModal from '../components/history/HistoryDetailsModal';
import RiskBadge from '../components/dashboard/RiskBadge';
import PageHeader from '../components/common/PageHeader';
import ErrorState from '../components/common/ErrorState';
import SkeletonLoader from '../components/common/SkeletonLoader';
import { formatDateTime, formatRelativeTime } from '../utils/dateUtils';
import {
  History as HistoryIcon,
  RefreshCw,
  Globe,
  MailWarning,
  QrCode,
  Eye,
  ChevronLeft,
  ChevronRight,
  Inbox
} from 'lucide-react';

const PAGE_SIZE = 10;

/**
 * Unified Security History Page.
 * Displays normalized, tenant-isolated audit records for URL, Phishing, and QR analyses.
 */
export const History = () => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState(null);

  // Pagination state
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [isLast, setIsLast] = useState(true);

  // Filter state
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [riskFilter, setRiskFilter] = useState('ALL');

  // Selected item for modal details
  const [selectedItem, setSelectedItem] = useState(null);

  const fetchHistory = useCallback(async (targetPage = 0, isManualRefresh = false) => {
    if (isManualRefresh) {
      setRefreshing(true);
    } else {
      setLoading(true);
    }
    setError(null);

    try {
      const data = await historyService.getUnifiedHistory(targetPage, PAGE_SIZE, typeFilter);
      setItems(data.items || []);
      setPage(data.pageNumber || 0);
      setTotalPages(data.totalPages || 1);
      setTotalElements(data.totalElements || 0);
      setIsLast(data.isLast ?? true);
    } catch (err) {
      if (err.status === 401) {
        setError('Your session has expired. Please log in again.');
      } else if (err.status === 0) {
        setError('Unable to connect to NEXUS server. Please ensure the backend is running on http://localhost:8081.');
      } else {
        setError('Failed to load security history. Please try refreshing the page.');
      }
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [typeFilter]);

  // Fetch when page or type filter changes
  useEffect(() => {
    fetchHistory(page);
  }, [page, typeFilter, fetchHistory]);

  const handleTypeFilterChange = (newType) => {
    setTypeFilter(newType);
    setPage(0); // Reset to first page
  };

  const handleRiskFilterChange = (newRisk) => {
    setRiskFilter(newRisk);
  };

  const handleRefresh = () => {
    fetchHistory(page, true);
  };

  // Client-side risk filtering on retrieved page items
  const displayedItems = items.filter((item) => {
    if (riskFilter === 'ALL') return true;
    return String(item.riskLevel || '').toUpperCase() === riskFilter.toUpperCase();
  });

  const headerActions = (
    <button
      type="button"
      onClick={handleRefresh}
      disabled={loading || refreshing}
      className="btn btn-outline"
      style={{ fontSize: '0.85rem' }}
      title="Refresh Scan History"
      aria-label="Refresh Security History"
    >
      <RefreshCw size={16} className={refreshing ? 'spinner' : ''} aria-hidden="true" />
      <span>{refreshing ? 'Refreshing...' : 'Refresh'}</span>
    </button>
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top Header PageHeader */}
      <PageHeader
        icon={HistoryIcon}
        title="Security History"
        subtitle="Review your previous NEXUS security analyses across URL, Phishing, and QR threat evaluation modules."
        statusLevel="ONLINE"
        statusLabel="TENANT ISOLATED"
        badgeVariant="cyan"
        actions={headerActions}
      />

      {/* Filter & Telemetry Controls */}
      <div
        className="card"
        style={{
          padding: '1.25rem 1.5rem',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: '1rem'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', flexWrap: 'wrap' }}>
          {/* Analyzer Type Filter Pills */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', flexWrap: 'wrap' }}>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 600, textTransform: 'uppercase', marginRight: '0.25rem' }}>
              Module:
            </span>
            {[
              { id: 'ALL', label: 'All Modules' },
              { id: 'URL', label: 'URL' },
              { id: 'PHISHING', label: 'Phishing' },
              { id: 'QR', label: 'QR Code' }
            ].map((t) => (
              <button
                key={t.id}
                type="button"
                onClick={() => handleTypeFilterChange(t.id)}
                className={`btn ${typeFilter === t.id ? 'btn-primary' : 'btn-outline'}`}
                style={{
                  padding: '0.25rem 0.75rem',
                  fontSize: '0.775rem',
                  borderRadius: 'var(--radius-full)'
                }}
              >
                {t.label}
              </button>
            ))}
          </div>

          {/* Risk Level Filter Dropdown */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', fontWeight: 600, textTransform: 'uppercase' }}>
              Severity:
            </span>
            <select
              value={riskFilter}
              onChange={(e) => handleRiskFilterChange(e.target.value)}
              className="form-control"
              style={{
                width: 'auto',
                padding: '0.3rem 0.75rem',
                fontSize: '0.8rem',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'var(--bg-base)'
              }}
              aria-label="Filter by Risk Severity"
            >
              <option value="ALL">All Risk Levels</option>
              <option value="LOW">Low Risk</option>
              <option value="MEDIUM">Medium Risk</option>
              <option value="HIGH">High Risk</option>
              <option value="CRITICAL">Critical Risk</option>
            </select>
          </div>
        </div>

        {/* Counter Pill */}
        <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>
          {totalElements} total scan record{totalElements === 1 ? '' : 's'}
        </div>
      </div>

      {/* Error State */}
      {error && (
        <ErrorState
          title="Unable to Load History"
          message={error}
          onRetry={() => fetchHistory(page, true)}
          retryLabel="Try Again"
          compact={true}
        />
      )}

      {/* History Content List */}
      {loading ? (
        <SkeletonLoader type="table" count={5} />
      ) : displayedItems.length === 0 ? (
        /* Empty State */
        <div className="card" style={{ padding: '3.5rem 1.5rem', textAlign: 'center' }}>
          <div
            style={{
              width: '60px',
              height: '60px',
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
            <Inbox size={30} aria-hidden="true" />
          </div>

          <h3 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
            {riskFilter !== 'ALL' || typeFilter !== 'ALL' ? 'No matching security analyses' : 'No security analyses yet'}
          </h3>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '480px', margin: '0 auto 2rem' }}>
            {riskFilter !== 'ALL' || typeFilter !== 'ALL'
              ? 'Try adjusting your module or severity filters to see more results.'
              : 'Your previous security evaluations will appear here. Choose a defense module below to run your first assessment.'}
          </p>

          <div style={{ display: 'flex', justifyContent: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <Link to="/url-analyzer" className="btn btn-primary" style={{ fontSize: '0.85rem' }}>
              <Globe size={15} aria-hidden="true" />
              <span>Analyze a URL</span>
            </Link>
            <Link to="/phishing-analyzer" className="btn btn-secondary" style={{ fontSize: '0.85rem' }}>
              <MailWarning size={15} aria-hidden="true" />
              <span>Check a Message</span>
            </Link>
            <Link to="/qr-analyzer" className="btn btn-secondary" style={{ fontSize: '0.85rem' }}>
              <QrCode size={15} aria-hidden="true" />
              <span>Scan a QR Code</span>
            </Link>
          </div>
        </div>
      ) : (
        /* Data Records Table / Cards */
        <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
          {/* Desktop Table View */}
          <div className="table-responsive">
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.875rem' }}>
              <thead>
                <tr
                  style={{
                    backgroundColor: 'rgba(10, 13, 20, 0.7)',
                    borderBottom: '1px solid var(--border-subtle)',
                    color: 'var(--text-muted)',
                    fontSize: '0.75rem',
                    textTransform: 'uppercase',
                    letterSpacing: '0.06em'
                  }}
                >
                  <th style={{ padding: '1rem 1.25rem' }}>Module</th>
                  <th style={{ padding: '1rem 1.25rem' }}>Evaluation Target</th>
                  <th style={{ padding: '1rem 1.25rem' }}>Risk Level</th>
                  <th style={{ padding: '1rem 1.25rem' }}>Score</th>
                  <th style={{ padding: '1rem 1.25rem' }}>Date & Time</th>
                  <th style={{ padding: '1rem 1.25rem', textAlign: 'right' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {displayedItems.map((item, index) => (
                  <tr
                    key={`history-row-${item.type}-${item.id || index}`}
                    style={{
                      borderBottom: '1px solid var(--border-subtle)',
                      transition: 'background-color var(--transition-fast)'
                    }}
                    onMouseEnter={(e) => (e.currentTarget.style.backgroundColor = 'rgba(255, 255, 255, 0.02)')}
                    onMouseLeave={(e) => (e.currentTarget.style.backgroundColor = 'transparent')}
                  >
                    <td style={{ padding: '1rem 1.25rem' }}>
                      <AnalyzerTypeBadge type={item.type} size="small" />
                    </td>

                    <td style={{ padding: '1rem 1.25rem', maxWidth: '340px' }}>
                      <div
                        style={{
                          fontWeight: 600,
                          color: 'var(--text-primary)',
                          whiteSpace: 'nowrap',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          fontFamily: item.type === 'URL' ? 'var(--font-mono)' : 'inherit',
                          fontSize: item.type === 'URL' ? '0.825rem' : '0.875rem'
                        }}
                        title={item.target}
                      >
                        {item.target}
                      </div>
                      <div
                        style={{
                          fontSize: '0.75rem',
                          color: 'var(--text-muted)',
                          whiteSpace: 'nowrap',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          marginTop: '0.15rem'
                        }}
                      >
                        {item.recommendation}
                      </div>
                    </td>

                    <td style={{ padding: '1rem 1.25rem' }}>
                      <RiskBadge level={item.riskLevel} size="small" />
                    </td>

                    <td style={{ padding: '1rem 1.25rem' }}>
                      <span
                        style={{
                          fontFamily: 'var(--font-mono)',
                          fontWeight: 700,
                          fontSize: '0.9rem',
                          color: 'var(--text-primary)'
                        }}
                      >
                        {item.riskScore}
                        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>/100</span>
                      </span>
                    </td>

                    <td style={{ padding: '1rem 1.25rem', whiteSpace: 'nowrap' }}>
                      <div style={{ color: 'var(--text-primary)', fontSize: '0.8rem' }}>
                        {formatRelativeTime(item.analyzedAt)}
                      </div>
                      <div style={{ color: 'var(--text-muted)', fontSize: '0.725rem' }}>
                        {formatDateTime(item.analyzedAt)}
                      </div>
                    </td>

                    <td style={{ padding: '1rem 1.25rem', textAlign: 'right' }}>
                      <button
                        type="button"
                        onClick={() => setSelectedItem(item)}
                        className="btn btn-outline"
                        style={{ padding: '0.3rem 0.7rem', fontSize: '0.775rem' }}
                        title="View Full Evaluation Details"
                        aria-label={`View details for scan ${item.id}`}
                      >
                        <Eye size={14} aria-hidden="true" />
                        <span>View</span>
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination Footer */}
          <div
            style={{
              padding: '1rem 1.5rem',
              backgroundColor: 'rgba(10, 13, 20, 0.7)',
              borderTop: '1px solid var(--border-subtle)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              flexWrap: 'wrap',
              gap: '1rem'
            }}
          >
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
              Showing Page <span style={{ color: 'var(--text-primary)', fontWeight: 600 }}>{page + 1}</span> of{' '}
              <span style={{ color: 'var(--text-primary)', fontWeight: 600 }}>{totalPages || 1}</span>
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <button
                type="button"
                onClick={() => setPage(Math.max(0, page - 1))}
                disabled={page <= 0 || loading}
                className="btn btn-outline"
                style={{ padding: '0.35rem 0.75rem', fontSize: '0.8rem' }}
                aria-label="Previous Page"
              >
                <ChevronLeft size={16} aria-hidden="true" />
                <span>Previous</span>
              </button>

              <button
                type="button"
                onClick={() => setPage(page + 1)}
                disabled={isLast || page >= totalPages - 1 || loading}
                className="btn btn-outline"
                style={{ padding: '0.35rem 0.75rem', fontSize: '0.8rem' }}
                aria-label="Next Page"
              >
                <span>Next</span>
                <ChevronRight size={16} aria-hidden="true" />
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Detail Modal */}
      {selectedItem && (
        <HistoryDetailsModal
          item={selectedItem}
          onClose={() => setSelectedItem(null)}
        />
      )}
    </div>
  );
};

export default History;
