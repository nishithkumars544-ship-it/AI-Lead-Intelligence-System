import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Plus, Search, RefreshCw, Eye, Edit2, Trash2, ShieldAlert } from 'lucide-react';
import { api } from '../api/client';
import {
  LoadingState, ErrorBanner, PriorityBadge, EngagementBadge,
  ProbabilityCell, Pagination, formatCategory
} from '../components/UiPrimitives';
import LeadFormModal from '../components/LeadFormModal';

export default function LeadsPage() {
  const [searchParams] = useSearchParams();
  const [leadsPage, setLeadsPage] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingLead, setEditingLead] = useState(null);
  const [scoringId, setScoringId] = useState(null);

  const [filters, setFilters] = useState({
    search: '',
    priority: '',
    engagementStatus: '',
    enquiryCategory: '',
    dormant: '',
    confidenceLevel: searchParams.get('confidenceLevel') || '',
    page: 0,
    size: 15,
    sortBy: 'conversionProbability',
    sortDir: 'desc'
  });

  const load = async (f = filters) => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getLeads(f);
      setLeadsPage(res);
    } catch (e) {
      setError(e.message || 'Failed to load leads');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(filters);
  }, [filters.page, filters.priority, filters.engagementStatus, filters.enquiryCategory, filters.dormant, filters.confidenceLevel, filters.sortBy, filters.sortDir]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    const next = { ...filters, page: 0 };
    setFilters(next);
    load(next);
  };

  const handleSaveLead = async (payload) => {
    if (editingLead) {
      await api.updateLead(editingLead.id, payload);
    } else {
      await api.createLead(payload);
    }
    await load(filters);
  };

  const handleDelete = async (lead) => {
    if (!window.confirm(`Delete lead ${lead.fullName} (${lead.leadCode})?`)) return;
    try {
      await api.deleteLead(lead.id);
      await load(filters);
    } catch (e) {
      setError(e.message);
    }
  };

  const handleQuickScore = async (id) => {
    setScoringId(id);
    try {
      await api.scoreLead(id);
      await load(filters);
    } catch (e) {
      setError(e.message);
    } finally {
      setScoringId(null);
    }
  };

  return (
    <div>
      <div className="card" style={{ marginBottom: 18 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
          <form onSubmit={handleSearchSubmit} style={{ display: 'flex', gap: 8, flex: '1 1 300px', maxWidth: 440 }}>
            <div style={{ position: 'relative', flex: 1 }}>
              <Search size={15} style={{ position: 'absolute', left: 11, top: 11, color: '#64748b' }} />
              <input
                className="input"
                style={{ paddingLeft: 34 }}
                placeholder="Search name, email, company, or code..."
                value={filters.search}
                onChange={(e) => setFilters({ ...filters, search: e.target.value })}
              />
            </div>
            <button type="submit" className="btn btn-secondary">Search</button>
          </form>

          <button
            className="btn btn-primary"
            onClick={() => { setEditingLead(null); setModalOpen(true); }}
          >
            <Plus size={16} /> Add &amp; Score Lead
          </button>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(165px, 1fr))', gap: 10 }}>
          <select
            className="select"
            value={filters.priority}
            onChange={(e) => setFilters({ ...filters, priority: e.target.value, page: 0 })}
          >
            <option value="">All Priorities</option>
            <option value="HIGH">High Priority</option>
            <option value="MEDIUM">Medium Priority</option>
            <option value="LOW">Low Priority</option>
          </select>

          <select
            className="select"
            value={filters.engagementStatus}
            onChange={(e) => setFilters({ ...filters, engagementStatus: e.target.value, page: 0 })}
          >
            <option value="">All Engagement Status</option>
            <option value="ACTIVE">Active</option>
            <option value="WARMING">Warming</option>
            <option value="COOLING">Cooling</option>
            <option value="DISENGAGED">Disengaged</option>
            <option value="DORMANT">Dormant</option>
            <option value="CONVERTED">Converted</option>
          </select>

          <select
            className="select"
            value={filters.enquiryCategory}
            onChange={(e) => setFilters({ ...filters, enquiryCategory: e.target.value, page: 0 })}
          >
            <option value="">All Enquiry Categories</option>
            <option value="ENTERPRISE_LICENSE">Enterprise License</option>
            <option value="DEMO_REQUEST">Demo Request</option>
            <option value="SAAS_UPGRADE">SaaS Upgrade</option>
            <option value="CONSULTATION">Consultation</option>
            <option value="PRICING_INQUIRY">Pricing Inquiry</option>
            <option value="SUPPORT_TO_SALES">Support to Sales</option>
          </select>

          <select
            className="select"
            value={filters.confidenceLevel}
            onChange={(e) => setFilters({ ...filters, confidenceLevel: e.target.value, page: 0 })}
          >
            <option value="">All Confidence Levels</option>
            <option value="HIGH">High Confidence</option>
            <option value="MODERATE">Moderate Confidence</option>
            <option value="LOW_DATA_WARNING">Low-Data Safeguard Flagged</option>
          </select>

          <select
            className="select"
            value={`${filters.sortBy}:${filters.sortDir}`}
            onChange={(e) => {
              const [sortBy, sortDir] = e.target.value.split(':');
              setFilters({ ...filters, sortBy, sortDir, page: 0 });
            }}
          >
            <option value="conversionProbability:desc">Highest AI Probability</option>
            <option value="conversionProbability:asc">Lowest AI Probability</option>
            <option value="daysSinceLastActivity:desc">Most Inactive First</option>
            <option value="callDurationSeconds:desc">Longest Call Duration</option>
            <option value="id:desc">Newest Leads</option>
          </select>
        </div>
      </div>

      <ErrorBanner error={error} onRetry={() => load(filters)} />

      <div className="card">
        {loading ? (
          <LoadingState message="Loading customer leads..." />
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Lead</th>
                    <th>Enquiry</th>
                    <th>AI Probability</th>
                    <th>Priority</th>
                    <th>Engagement</th>
                    <th>Inactive</th>
                    <th>Safeguard</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {(leadsPage?.content || []).map((lead) => (
                    <tr key={lead.id}>
                      <td>
                        <Link to={`/leads/${lead.id}`} style={{ fontWeight: 600, color: '#f8fafc', display: 'block' }}>
                          {lead.fullName}
                        </Link>
                        <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>
                          {lead.companyName} • <span style={{ color: '#64748b' }}>{lead.leadCode}</span>
                        </div>
                      </td>
                      <td>
                        <div style={{ fontSize: 12.5 }}>{formatCategory(lead.enquiryCategory)}</div>
                        <div style={{ fontSize: 11.5, color: 'var(--text-muted)' }}>
                          {lead.callCount ?? 0} calls • {Math.round(lead.callDurationSeconds ?? 0)}s
                        </div>
                      </td>
                      <td>
                        <ProbabilityCell value={lead.conversionProbability} />
                      </td>
                      <td>
                        <PriorityBadge priority={lead.leadPriority} />
                      </td>
                      <td>
                        <EngagementBadge status={lead.engagementStatus} />
                      </td>
                      <td>
                        <span style={{ color: (lead.daysSinceLastActivity ?? 0) >= 14 ? '#fb7185' : '#cbd5e1' }}>
                          {lead.daysSinceLastActivity ?? '—'}d
                        </span>
                      </td>
                      <td>
                        {lead.confidenceLevel === 'LOW_DATA_WARNING' ? (
                          <span className="badge badge-amber" title="Incomplete behavioral data safeguard applied">
                            <ShieldAlert size={12} /> Guarded
                          </span>
                        ) : (
                          <span className="badge badge-slate">{lead.confidenceLevel}</span>
                        )}
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        <div style={{ display: 'inline-flex', gap: 6 }}>
                          <Link to={`/leads/${lead.id}`} className="btn btn-secondary btn-sm" title="View Details">
                            <Eye size={13} />
                          </Link>
                          <button
                            className="btn btn-secondary btn-sm"
                            title="Re-Score Lead"
                            disabled={scoringId === lead.id}
                            onClick={() => handleQuickScore(lead.id)}
                          >
                            <RefreshCw size={13} />
                          </button>
                          <button
                            className="btn btn-secondary btn-sm"
                            title="Edit Lead"
                            onClick={() => { setEditingLead(lead); setModalOpen(true); }}
                          >
                            <Edit2 size={13} />
                          </button>
                          <button
                            className="btn btn-danger btn-sm"
                            title="Delete Lead"
                            onClick={() => handleDelete(lead)}
                          >
                            <Trash2 size={13} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <Pagination
              page={leadsPage?.number || 0}
              totalPages={leadsPage?.totalPages || 0}
              totalElements={leadsPage?.totalElements || 0}
              onPageChange={(p) => setFilters({ ...filters, page: p })}
            />
          </>
        )}
      </div>

      <LeadFormModal
        open={modalOpen}
        initialLead={editingLead}
        onClose={() => setModalOpen(false)}
        onSave={handleSaveLead}
      />
    </div>
  );
}
