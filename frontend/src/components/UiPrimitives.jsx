import React from 'react';
import { AlertTriangle, ChevronLeft, ChevronRight } from 'lucide-react';

export function LoadingState({ message = 'Loading intelligence data...' }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '56px 20px', gap: 14 }}>
      <div className="spinner" />
      <div style={{ color: 'var(--text-secondary)', fontSize: 13.5 }}>{message}</div>
    </div>
  );
}

export function ErrorBanner({ error, onRetry }) {
  if (!error) return null;
  return (
    <div className="alert-banner alert-error" style={{ justifyContent: 'space-between', alignItems: 'center' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
        <AlertTriangle size={17} />
        <span>{error}</span>
      </div>
      {onRetry && (
        <button className="btn btn-secondary btn-sm" onClick={onRetry}>
          Retry
        </button>
      )}
    </div>
  );
}

export function KpiCard({ label, value, meta, icon: Icon, iconBg = 'rgba(59, 130, 246, 0.16)', iconColor = '#60a5fa' }) {
  return (
    <div className="kpi-card">
      <div className="kpi-top">
        <span className="kpi-label">{label}</span>
        {Icon && (
          <div className="kpi-icon" style={{ background: iconBg, color: iconColor }}>
            <Icon size={17} />
          </div>
        )}
      </div>
      <div className="kpi-value">{value}</div>
      {meta && <div className="kpi-meta">{meta}</div>}
    </div>
  );
}

export function PriorityBadge({ priority }) {
  const map = {
    HIGH: 'badge-high',
    MEDIUM: 'badge-medium',
    LOW: 'badge-low'
  };
  return <span className={`badge ${map[priority] || 'badge-slate'}`}>{priority || 'N/A'}</span>;
}

export function EngagementBadge({ status }) {
  const map = {
    ACTIVE: 'badge-emerald',
    WARMING: 'badge-blue',
    CONVERTED: 'badge-emerald',
    COOLING: 'badge-amber',
    DISENGAGED: 'badge-rose',
    DORMANT: 'badge-rose'
  };
  return <span className={`badge ${map[status] || 'badge-slate'}`}>{status || 'ACTIVE'}</span>;
}

export function ProbabilityCell({ value }) {
  const pct = Math.round((value || 0) * 1000) / 10;
  const color = pct >= 70 ? '#10b981' : pct >= 40 ? '#f59e0b' : '#f43f5e';
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
      <div className="prob-bar-track">
        <div className="prob-bar-fill" style={{ width: `${Math.min(100, pct)}%`, background: color }} />
      </div>
      <span style={{ fontWeight: 600, fontVariantNumeric: 'tabular-nums', minWidth: 44 }}>
        {pct.toFixed(1)}%
      </span>
    </div>
  );
}

export function Pagination({ page, totalPages, totalElements, onPageChange }) {
  if (!totalPages || totalPages <= 1) return null;
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: 16, flexWrap: 'wrap', gap: 10 }}>
      <div style={{ fontSize: 12.5, color: 'var(--text-secondary)' }}>
        Page <strong>{page + 1}</strong> of <strong>{totalPages}</strong> ({totalElements?.toLocaleString()} records)
      </div>
      <div style={{ display: 'flex', gap: 8 }}>
        <button
          className="btn btn-secondary btn-sm"
          disabled={page <= 0}
          onClick={() => onPageChange(page - 1)}
        >
          <ChevronLeft size={14} /> Prev
        </button>
        <button
          className="btn btn-secondary btn-sm"
          disabled={page >= totalPages - 1}
          onClick={() => onPageChange(page + 1)}
        >
          Next <ChevronRight size={14} />
        </button>
      </div>
    </div>
  );
}

export function formatCategory(cat) {
  if (!cat) return 'N/A';
  return cat.replace(/_/g, ' ');
}

export const CHART_TOOLTIP_STYLE = {
  backgroundColor: '#0b1528',
  border: '1px solid rgba(56, 189, 248, 0.3)',
  borderRadius: 10,
  color: '#f1f5f9',
  fontSize: 12.5
};
