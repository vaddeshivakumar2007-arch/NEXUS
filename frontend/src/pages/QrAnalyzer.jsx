import React, { useState, useRef, useEffect } from 'react';
import { Link } from 'react-router-dom';
import qrService from '../services/qrService';
import QrScoreMeter from '../components/qr/QrScoreMeter';
import DecodedPayloadCard from '../components/qr/DecodedPayloadCard';
import QrSignalsList from '../components/qr/QrSignalsList';
import PageHeader from '../components/common/PageHeader';
import NoticeBanner from '../components/common/NoticeBanner';
import { formatDateTime, formatRelativeTime } from '../utils/dateUtils';
import {
  QrCode,
  UploadCloud,
  FileImage,
  Shield,
  ShieldCheck,
  AlertTriangle,
  AlertOctagon,
  History,
  RotateCcw,
  Globe,
  Wifi,
  Phone,
  User,
  X
} from 'lucide-react';

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB limit matching backend Spring Boot config
const ALLOWED_MIME_TYPES = ['image/png', 'image/jpeg', 'image/jpg', 'image/webp', 'image/gif'];

/**
 * QR Code Security Analyzer Page.
 * Passive in-memory QR decoding and multi-vector threat evaluation for untrusted images.
 */
export const QrAnalyzer = () => {
  const [selectedFile, setSelectedFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState(null);
  const [isDragging, setIsDragging] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);

  const fileInputRef = useRef(null);

  // Clean up object URLs to prevent memory leaks
  useEffect(() => {
    return () => {
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  const formatFileSize = (bytes) => {
    if (!bytes || bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return `${parseFloat((bytes / Math.pow(k, i)).toFixed(2))} ${sizes[i]}`;
  };

  const validateFile = (file) => {
    if (!file) {
      return 'Please choose a QR code image to analyze.';
    }

    if (!ALLOWED_MIME_TYPES.includes(file.type.toLowerCase())) {
      return 'Unsupported file format. Please upload a valid PNG, JPEG, WebP, or GIF image.';
    }

    if (file.size > MAX_FILE_SIZE_BYTES) {
      return `File size exceeds the 5MB maximum allowed limit (${formatFileSize(file.size)}).`;
    }

    return null;
  };

  const handleFileSelect = (file) => {
    if (!file) return;

    const validationError = validateFile(file);
    if (validationError) {
      setError(validationError);
      return;
    }

    // Revoke previous preview URL if any
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }

    setSelectedFile(file);
    setPreviewUrl(URL.createObjectURL(file));
    setError(null);
    setResult(null);
  };

  const handleDragOver = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(true);
  };

  const handleDragLeave = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);

    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      handleFileSelect(e.dataTransfer.files[0]);
    }
  };

  const handleClear = () => {
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }
    setSelectedFile(null);
    setPreviewUrl(null);
    setError(null);
    setResult(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const validationError = validateFile(selectedFile);
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await qrService.analyzeQr(selectedFile);
      const data = response?.data ? response.data : response;
      setResult(data);
    } catch (err) {
      // User-friendly error mapping
      if (err.status === 400) {
        setError(err.message || 'No readable QR code found in the image. Please ensure the QR code is sharp and in focus.');
      } else if (err.status === 401) {
        setError('Your session has expired. Please log in again.');
      } else if (err.status === 413) {
        setError('Uploaded file exceeds the maximum allowed upload limit of 5MB.');
      } else if (err.status === 415) {
        setError('Unsupported image type. Please upload a standard PNG, JPEG, WebP, or GIF image.');
      } else if (err.status === 0) {
        setError('Unable to connect to the NEXUS server. Please ensure the backend is running on http://localhost:8081.');
      } else {
        setError(err.message || 'NEXUS could not analyze this QR code at this time. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const getRecommendationStyle = (level) => {
    const norm = String(level || '').toUpperCase();
    if (norm === 'CRITICAL') {
      return {
        bg: 'var(--status-critical-bg)',
        border: 'var(--status-critical-border)',
        color: '#fca5a5',
        icon: AlertOctagon,
        title: 'Critical Threat Recommendation'
      };
    }
    if (norm === 'HIGH') {
      return {
        bg: 'var(--status-danger-bg)',
        border: 'var(--status-danger-border)',
        color: '#f87171',
        icon: AlertTriangle,
        title: 'High Risk Recommendation'
      };
    }
    if (norm === 'MEDIUM') {
      return {
        bg: 'var(--status-warning-bg)',
        border: 'var(--status-warning-border)',
        color: '#fbbf24',
        icon: AlertTriangle,
        title: 'Medium Caution Recommendation'
      };
    }
    return {
      bg: 'var(--status-success-bg)',
      border: 'var(--status-success-border)',
      color: '#34d399',
      icon: ShieldCheck,
      title: 'Low Risk Recommendation'
    };
  };

  const headerActions = (
    <Link to="/history" className="btn btn-outline" style={{ fontSize: '0.85rem' }}>
      <History size={16} aria-hidden="true" />
      <span>View QR History</span>
    </Link>
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
      {/* Top PageHeader Banner */}
      <PageHeader
        icon={QrCode}
        title="QR Code Security Analyzer"
        subtitle="In-memory barcode decoding and multi-vector threat classification. Safely evaluates embedded URLs, Wi-Fi networks, contact cards, and direct communication triggers."
        statusLevel="ONLINE"
        statusLabel="MAX 5MB UPLOAD"
        badgeVariant="blue"
        actions={headerActions}
      />

      {/* Safety & Privacy Notice Cards */}
      <div className="grid-2" style={{ gap: '1rem' }}>
        <NoticeBanner
          type="safety"
          title="Passive Security Analysis"
          message="NEXUS decodes and analyzes QR payloads strictly as passive data without automatically launching or visiting destinations."
        />

        <NoticeBanner
          type="privacy"
          title="Privacy Notice"
          message="NEXUS analyzes the uploaded QR code locally through the configured security API. The QR image is not stored in browser storage."
        />
      </div>

      {/* QR Upload Workspace Card */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          {/* Hidden File Input */}
          <input
            type="file"
            ref={fileInputRef}
            onChange={(e) => {
              if (e.target.files && e.target.files.length > 0) {
                handleFileSelect(e.target.files[0]);
              }
            }}
            accept="image/png,image/jpeg,image/jpg,image/webp,image/gif"
            style={{ display: 'none' }}
            id="qr-file-input"
            disabled={loading}
          />

          {/* Drag and Drop Zone */}
          {!selectedFile ? (
            <div
              onDragOver={handleDragOver}
              onDragLeave={handleDragLeave}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current && fileInputRef.current.click()}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault();
                  fileInputRef.current && fileInputRef.current.click();
                }
              }}
              tabIndex={0}
              role="button"
              aria-label="Upload QR Code Image. Drag and drop file here or press Enter to choose file"
              style={{
                border: `2px dashed ${isDragging ? 'var(--accent-blue)' : 'var(--border-medium)'}`,
                backgroundColor: isDragging ? 'rgba(59, 130, 246, 0.1)' : 'var(--bg-surface)',
                borderRadius: 'var(--radius-lg)',
                padding: '3rem 1.5rem',
                textAlign: 'center',
                cursor: 'pointer',
                transition: 'all var(--transition-fast)',
                outline: 'none',
                marginBottom: '1.25rem'
              }}
            >
              <div
                style={{
                  width: '60px',
                  height: '60px',
                  borderRadius: '50%',
                  backgroundColor: 'rgba(59, 130, 246, 0.1)',
                  border: '1px solid rgba(59, 130, 246, 0.25)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  color: 'var(--accent-blue)',
                  margin: '0 auto 1.25rem'
                }}
              >
                <UploadCloud size={30} aria-hidden="true" />
              </div>

              <h3 style={{ fontSize: '1.15rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.4rem' }}>
                Drag and drop your QR code image here
              </h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem', maxWidth: '440px', margin: '0 auto 1.25rem' }}>
                Supports PNG, JPEG, WebP, or GIF image formats up to 5MB.
              </p>

              <button
                type="button"
                className="btn btn-primary"
                style={{
                  background: 'linear-gradient(135deg, var(--accent-blue) 0%, var(--accent-indigo) 100%)',
                  color: '#ffffff'
                }}
                onClick={(e) => {
                  e.stopPropagation();
                  fileInputRef.current && fileInputRef.current.click();
                }}
              >
                <FileImage size={16} aria-hidden="true" />
                <span>Choose QR Image</span>
              </button>
            </div>
          ) : (
            /* Selected File Preview Box */
            <div
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-subtle)',
                borderRadius: 'var(--radius-lg)',
                padding: '1.25rem 1.5rem',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                flexWrap: 'wrap',
                gap: '1rem',
                marginBottom: '1.25rem'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', minWidth: 0 }}>
                {previewUrl ? (
                  <div
                    style={{
                      width: '64px',
                      height: '64px',
                      borderRadius: 'var(--radius-md)',
                      backgroundColor: 'rgba(0, 0, 0, 0.4)',
                      border: '1px solid var(--border-subtle)',
                      overflow: 'hidden',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      flexShrink: 0
                    }}
                  >
                    <img
                      src={previewUrl}
                      alt="QR Code Preview"
                      style={{ width: '100%', height: '100%', objectFit: 'contain' }}
                    />
                  </div>
                ) : (
                  <div
                    style={{
                      width: '54px',
                      height: '54px',
                      borderRadius: 'var(--radius-md)',
                      backgroundColor: 'rgba(59, 130, 246, 0.1)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      color: 'var(--accent-blue)',
                      flexShrink: 0
                    }}
                  >
                    <QrCode size={24} aria-hidden="true" />
                  </div>
                )}

                <div style={{ minWidth: 0 }}>
                  <div
                    style={{
                      fontSize: '0.95rem',
                      fontWeight: 600,
                      color: 'var(--text-primary)',
                      wordBreak: 'break-all'
                    }}
                  >
                    {selectedFile.name}
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginTop: '0.2rem', fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                    <span>Size: {formatFileSize(selectedFile.size)}</span>
                    <span>&bull;</span>
                    <span style={{ textTransform: 'uppercase' }}>{selectedFile.type || 'IMAGE'}</span>
                  </div>
                </div>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                <button
                  type="button"
                  onClick={() => fileInputRef.current && fileInputRef.current.click()}
                  className="btn btn-outline"
                  disabled={loading}
                  style={{ fontSize: '0.8rem', padding: '0.4rem 0.8rem' }}
                >
                  Change File
                </button>
                <button
                  type="button"
                  onClick={handleClear}
                  className="btn btn-danger"
                  disabled={loading}
                  style={{ fontSize: '0.8rem', padding: '0.4rem 0.8rem' }}
                  title="Remove selected file"
                  aria-label="Remove selected file"
                >
                  <X size={15} />
                  <span>Remove</span>
                </button>
              </div>
            </div>
          )}

          {/* Error Message */}
          {error && (
            <div className="alert alert-danger" role="alert" style={{ marginBottom: '1.25rem' }}>
              <AlertTriangle size={18} style={{ flexShrink: 0 }} aria-hidden="true" />
              <div>{error}</div>
            </div>
          )}

          {/* Action Buttons */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <button
              type="submit"
              disabled={loading || !selectedFile}
              className="btn btn-primary"
              style={{
                minWidth: '175px',
                background: 'linear-gradient(135deg, #3b82f6 0%, #6366f1 100%)',
                color: '#ffffff'
              }}
            >
              {loading ? (
                <>
                  <div className="spinner" style={{ width: '16px', height: '16px', borderWidth: '2px' }} />
                  <span>Analyzing QR code...</span>
                </>
              ) : (
                <>
                  <Shield size={16} aria-hidden="true" />
                  <span>Analyze QR Code</span>
                </>
              )}
            </button>

            {(selectedFile || result) && !loading && (
              <button
                type="button"
                onClick={handleClear}
                className="btn btn-secondary"
              >
                <RotateCcw size={15} aria-hidden="true" />
                <span>Clear Analysis</span>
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
                <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--accent-blue)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
                  Cybersecurity Evaluation Complete
                </span>
                <h3 className="card-title" style={{ marginTop: '0.2rem' }}>
                  QR Code Security Assessment
                </h3>
              </div>

              {result.analyzedAt && (
                <div style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }} title={formatDateTime(result.analyzedAt)}>
                  Scanned {formatRelativeTime(result.analyzedAt)}
                </div>
              )}
            </div>

            {/* Score Visualization Gauge */}
            <div style={{ marginBottom: '1.5rem' }}>
              <QrScoreMeter score={result.riskScore} level={result.riskLevel} />
            </div>

            {/* Decoded Content Payload Card */}
            <div style={{ marginBottom: '1.5rem' }}>
              <DecodedPayloadCard
                contentType={result.contentType}
                decodedContent={result.decodedContent}
              />
            </div>

            {/* Recommendation Callout Banner */}
            {result.recommendation && (
              <div style={{ marginBottom: '1.5rem' }}>
                {(() => {
                  const recStyle = getRecommendationStyle(result.riskLevel);
                  const RecIcon = recStyle.icon;
                  return (
                    <div
                      style={{
                        padding: '1.1rem 1.25rem',
                        backgroundColor: recStyle.bg,
                        border: `1px solid ${recStyle.border}`,
                        borderRadius: 'var(--radius-md)',
                        display: 'flex',
                        alignItems: 'flex-start',
                        gap: '0.85rem'
                      }}
                    >
                      <RecIcon size={20} style={{ color: recStyle.color, flexShrink: 0, marginTop: '0.1rem' }} aria-hidden="true" />
                      <div>
                        <div style={{ fontSize: '0.8rem', fontWeight: 700, color: recStyle.color, textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.25rem' }}>
                          {recStyle.title}
                        </div>
                        <p style={{ fontSize: '0.9rem', color: 'var(--text-primary)', margin: 0, lineHeight: 1.45 }}>
                          {result.recommendation}
                        </p>
                      </div>
                    </div>
                  );
                })()}
              </div>
            )}

            {/* Security Signals / Reasons List */}
            <QrSignalsList reasons={result.reasons} />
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
              backgroundColor: 'rgba(59, 130, 246, 0.1)',
              border: '1px solid rgba(59, 130, 246, 0.25)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'var(--accent-blue)',
              margin: '0 auto 1.25rem'
            }}
          >
            <QrCode size={28} aria-hidden="true" />
          </div>

          <h3 style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', marginBottom: '0.5rem' }}>
            Upload a QR image above to begin
          </h3>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', maxWidth: '580px', margin: '0 auto 2rem' }}>
            NEXUS decodes QR codes in RAM and performs multi-layer inspection across destination links, open Wi-Fi credentials, and automated communication triggers.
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
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: 'var(--accent-cyan)' }}>
                <Globe size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Web Destinations & Phishing URLs
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Decodes target URLs and seamlessly triggers the NEXUS URL Risk Engine to inspect brand spoofing, IP hosts, and protocol security.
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
                <Wifi size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Wireless Network Configurations
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Detects embedded Wi-Fi network configurations, flagging unencrypted open access points that expose traffic to interception.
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
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#10b981' }}>
                <Phone size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Automated Direct Communications
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Inspects telephone dialing (`tel:`), SMS dispatch (`smsto:`), and email generation (`mailto:`) to prevent toll fraud and unsolicited messaging.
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
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', color: '#a855f7' }}>
                <User size={18} aria-hidden="true" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>
                  Contact Cards & Payloads
                </span>
              </div>
              <p style={{ fontSize: '0.775rem', color: 'var(--text-secondary)', margin: 0, lineHeight: 1.45 }}>
                Parses electronic business cards (vCard) and arbitrary text payloads without executing embedded scripts or unexpected commands.
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default QrAnalyzer;
