import React, { useState } from 'react';
import {
  Globe,
  Wifi,
  User,
  Mail,
  MessageSquare,
  Phone,
  MapPin,
  FileText,
  HelpCircle,
  Copy,
  Check,
  ShieldCheck,
  AlertTriangle
} from 'lucide-react';

/**
 * Maps QrContentType to readable labels, icons, and theme accents.
 */
const getPayloadMeta = (type) => {
  const norm = String(type || '').toUpperCase();
  switch (norm) {
    case 'URL':
      return { label: 'Web Destination (URL)', icon: Globe, color: 'var(--accent-cyan)', bg: 'rgba(6, 182, 212, 0.1)', border: 'rgba(6, 182, 212, 0.3)' };
    case 'WIFI':
      return { label: 'Wi-Fi Configuration', icon: Wifi, color: '#f59e0b', bg: 'rgba(245, 158, 11, 0.1)', border: 'rgba(245, 158, 11, 0.3)' };
    case 'CONTACT_VCARD':
      return { label: 'Contact Card (vCard)', icon: User, color: '#a855f7', bg: 'rgba(168, 85, 247, 0.1)', border: 'rgba(168, 85, 247, 0.3)' };
    case 'EMAIL':
      return { label: 'Direct Email (mailto)', icon: Mail, color: '#38bdf8', bg: 'rgba(56, 189, 248, 0.1)', border: 'rgba(56, 189, 248, 0.3)' };
    case 'SMS':
      return { label: 'Direct SMS (smsto)', icon: MessageSquare, color: '#ec4899', bg: 'rgba(236, 72, 153, 0.1)', border: 'rgba(236, 72, 153, 0.3)' };
    case 'TEL':
      return { label: 'Phone Number (tel)', icon: Phone, color: '#10b981', bg: 'rgba(16, 185, 129, 0.1)', border: 'rgba(16, 185, 129, 0.3)' };
    case 'GEO':
      return { label: 'Geographic Location', icon: MapPin, color: '#f97316', bg: 'rgba(249, 115, 22, 0.1)', border: 'rgba(249, 115, 22, 0.3)' };
    case 'TEXT':
      return { label: 'Plain Text Payload', icon: FileText, color: 'var(--text-secondary)', bg: 'rgba(255, 255, 255, 0.04)', border: 'var(--border-subtle)' };
    default:
      return { label: norm || 'Decoded Payload', icon: HelpCircle, color: 'var(--text-secondary)', bg: 'rgba(255, 255, 255, 0.04)', border: 'var(--border-subtle)' };
  }
};

/**
 * DecodedPayloadCard Component.
 * Displays decoded QR content safely as passive data without browser execution.
 */
export const DecodedPayloadCard = ({ contentType, decodedContent }) => {
  const [copied, setCopied] = useState(false);
  const meta = getPayloadMeta(contentType);
  const IconComponent = meta.icon;
  const isUrl = String(contentType || '').toUpperCase() === 'URL';

  const handleCopy = () => {
    if (!decodedContent) return;
    navigator.clipboard.writeText(decodedContent);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div
      style={{
        padding: '1.25rem',
        backgroundColor: 'rgba(10, 13, 20, 0.7)',
        border: '1px solid var(--border-subtle)',
        borderRadius: 'var(--radius-lg)',
        display: 'flex',
        flexDirection: 'column',
        gap: '1rem'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
          <div
            style={{
              color: meta.color,
              backgroundColor: meta.bg,
              border: `1px solid ${meta.border}`,
              padding: '0.35rem',
              borderRadius: 'var(--radius-sm)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}
            aria-hidden="true"
          >
            <IconComponent size={18} />
          </div>
          <div>
            <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.06em', fontWeight: 600 }}>
              Decoded Content Type
            </span>
            <div style={{ fontSize: '0.925rem', fontWeight: 600, color: 'var(--text-primary)' }}>
              {meta.label}
            </div>
          </div>
        </div>

        <button
          type="button"
          onClick={handleCopy}
          className="btn btn-outline"
          style={{ padding: '0.3rem 0.65rem', fontSize: '0.775rem' }}
          title="Copy Decoded Content"
          aria-label="Copy Decoded QR Content"
        >
          {copied ? <Check size={14} style={{ color: '#10b981' }} /> : <Copy size={14} />}
          <span>{copied ? 'Copied' : 'Copy Content'}</span>
        </button>
      </div>

      {/* Decoded Content Text / Code Block */}
      <div
        style={{
          padding: '1rem',
          backgroundColor: 'var(--bg-base)',
          border: '1px solid var(--border-subtle)',
          borderRadius: 'var(--radius-md)',
          fontFamily: 'var(--font-mono)',
          fontSize: '0.875rem',
          color: 'var(--text-primary)',
          wordBreak: 'break-all',
          whiteSpace: 'pre-wrap',
          maxHeight: '180px',
          overflowY: 'auto'
        }}
      >
        {decodedContent || '(No decoded payload returned)'}
      </div>

      {/* Safety Notice */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.5rem',
          fontSize: '0.75rem',
          color: 'var(--text-secondary)'
        }}
      >
        <ShieldCheck size={15} style={{ color: 'var(--accent-cyan)', flexShrink: 0 }} />
        <span>
          {isUrl
            ? 'NEXUS evaluates destination links strictly as data. It does not automatically open or execute the decoded destination in your browser.'
            : 'Decoded QR payload is displayed strictly for inspection without executing automated triggers.'}
        </span>
      </div>
    </div>
  );
};

export default DecodedPayloadCard;
