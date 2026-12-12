import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { MailCheck, Send, Check, XCircle, Award } from 'lucide-react';
import { api } from '../api/client';
import { LoadingState, ErrorBanner, Pagination, EngagementBadge, formatCategory } from '../components/UiPrimitives';

const STATUS_FILTERS = ['', 'RECOMMENDED', 'APPROVED', 'SENT', 'CONVERTED', 'DISMISSED'];

export default function CampaignsPage() {
  const [data, setData] = useState(null);
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async (st = statusFilter, p = page) => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getCampaigns(st, p, 10);
      setData(res);
    } catch (e) {
      setError(e.message || 'Failed to load reactivation campaigns');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(statusFilter, page);
  }, [statusFilter, page]);

  const changeStatus = async (id, nextStatus) => {
    try {
      await api.updateCampaignStatus(id, nextStatus);
      await load(statusFilter, page);
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <div>
      <div className="card" style={{ marginBottom: 18, display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h2 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <MailCheck size={18} color="#38bdf8" /> AI Personalized Reactivation Campaigns
          </h2>
          <p className="card-subtitle">
            Tailored outreach copy generated via LLM API (or local behavioral NLP fallback when no API key is configured).
          </p>
        </div>

        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          {STATUS_FILTERS.map((st) => (
            <button
              key={st || 'ALL'}
              className={`btn btn-sm ${statusFilter === st ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => { setStatusFilter(st); setPage(0); }}
            >
              {st || 'All'}
            </button>
          ))}
        </div>
      </div>

      <ErrorBanner error={error} onRetry={() => load(statusFilter, page)} />

      {loading ? (
        <LoadingState message="Loading personalized reactivation campaigns..." />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {(data?.content || []).length === 0 ? (
            <div className="card" style={{ color: 'var(--text-secondary)' }}>
              No campaigns match this filter. Visit Dormant Customers to generate new personalized recommendations.
            </div>
          ) : (
            (data?.content || []).map((c) => (
              <div key={c.id} className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: 12 }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                      <Link to={`/leads/${c.leadId}`} style={{ fontSize: 16, fontWeight: 700, color: '#38bdf8' }}>
                        {c.leadName} • {c.companyName}
                      </Link>
                      <span className={`badge ${c.urgencyLevel === 'CRITICAL' ? 'badge-rose' : 'badge-amber'}`}>
                        {c.urgencyLevel}
                      </span>
                      <EngagementBadge status={c.engagementStatus} />
                      <span className="badge badge-slate">{c.generatedBy}</span>
                    </div>
                    <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginTop: 4 }}>
                      {c.leadCode} • {formatCategory(c.enquiryCategory)} • Channel: <strong>{c.recommendedChannel.replace(/_/g, ' ')}</strong> • Est. Lift: <strong style={{ color: '#34d399' }}>+{c.expectedLiftPct}%</strong>
                    </div>
                  </div>

                  <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
                    <span className="badge badge-blue">{c.status}</span>
                    {c.status === 'RECOMMENDED' && (
                      <button className="btn btn-secondary btn-sm" onClick={() => changeStatus(c.id, 'APPROVED')}>
                        <Check size={13} /> Approve
                      </button>
                    )}
                    {(c.status === 'RECOMMENDED' || c.status === 'APPROVED') && (
                      <button className="btn btn-primary btn-sm" onClick={() => changeStatus(c.id, 'SENT')}>
                        <Send size={13} /> Mark Sent
                      </button>
                    )}
                    {c.status === 'SENT' && (
                      <button className="btn btn-success btn-sm" onClick={() => changeStatus(c.id, 'CONVERTED')}>
                        <Award size={13} /> Mark Converted
                      </button>
                    )}
                    {c.status !== 'DISMISSED' && c.status !== 'CONVERTED' && (
                      <button className="btn btn-danger btn-sm" onClick={() => changeStatus(c.id, 'DISMISSED')}>
                        <XCircle size={13} /> Dismiss
                      </button>
                    )}
                  </div>
                </div>

                <div style={{ marginTop: 14, padding: 14, borderRadius: 10, background: 'rgba(10, 18, 36, 0.85)', border: '1px solid var(--border-subtle)' }}>
                  <div style={{ fontSize: 13, fontWeight: 600, color: '#f8fafc', marginBottom: 6 }}>
                    [{c.campaignType}] Subject: {c.subjectLine}
                  </div>
                  <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'inherit', fontSize: 13, color: '#cbd5e1', margin: 0, lineHeight: 1.55 }}>
                    {c.messageBody}
                  </pre>
                </div>

                <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 10 }}>
                  <strong>AI Rationale:</strong> {c.rationale}
                </div>
              </div>
            ))
          )}

          <Pagination
            page={data?.number || 0}
            totalPages={data?.totalPages || 0}
            totalElements={data?.totalElements || 0}
            onPageChange={setPage}
          />
        </div>
      )}
    </div>
  );
}
