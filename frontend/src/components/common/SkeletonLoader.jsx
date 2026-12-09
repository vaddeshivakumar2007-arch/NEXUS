import React from 'react';

/**
 * Standardized NEXUS SkeletonLoader Component.
 * Supports different placeholder layouts (summary cards, analyzer cards, tables, full page).
 */
export const SkeletonLoader = ({ type = 'cards', count = 4 }) => {
  if (type === 'cards') {
    return (
      <div className={`grid-${Math.min(count, 4)}`}>
        {Array.from({ length: count }).map((_, index) => (
          <div key={`skel-card-${index}`} className="skeleton-card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div className="skeleton skeleton-text" style={{ width: '40%', height: '14px' }}></div>
              <div className="skeleton" style={{ width: '36px', height: '36px', borderRadius: 'var(--radius-md)' }}></div>
            </div>
            <div className="skeleton skeleton-text" style={{ width: '60%', height: '28px', margin: '0.5rem 0' }}></div>
            <div className="skeleton skeleton-text" style={{ width: '75%', height: '12px' }}></div>
          </div>
        ))}
      </div>
    );
  }

  if (type === 'table') {
    return (
      <div className="card" style={{ padding: '1.5rem' }}>
        <div className="skeleton skeleton-text" style={{ width: '30%', height: '20px', marginBottom: '1.5rem' }}></div>
        {Array.from({ length: count }).map((_, index) => (
          <div
            key={`skel-row-${index}`}
            style={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              gap: '1rem',
              padding: '0.85rem 0',
              borderBottom: '1px solid var(--border-subtle)'
            }}
          >
            <div className="skeleton" style={{ width: '80px', height: '22px', borderRadius: 'var(--radius-full)' }}></div>
            <div className="skeleton skeleton-text" style={{ flex: 1, height: '16px', margin: 0 }}></div>
            <div className="skeleton" style={{ width: '60px', height: '22px', borderRadius: 'var(--radius-full)' }}></div>
            <div className="skeleton" style={{ width: '45px', height: '16px' }}></div>
            <div className="skeleton" style={{ width: '50px', height: '26px', borderRadius: 'var(--radius-sm)' }}></div>
          </div>
        ))}
      </div>
    );
  }

  // Generic full container skeleton
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div className="skeleton skeleton-box" style={{ height: '90px' }}></div>
      <div className="grid-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <div key={`skel-box-${i}`} className="skeleton skeleton-box" style={{ height: '120px' }}></div>
        ))}
      </div>
      <div className="skeleton skeleton-box" style={{ height: '220px' }}></div>
    </div>
  );
};

export default SkeletonLoader;
