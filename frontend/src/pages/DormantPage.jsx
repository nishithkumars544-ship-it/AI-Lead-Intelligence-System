import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Radar, Sparkles, Eye, CheckCircle2 } from 'lucide-react';
import { api } from '../api/client';
import {
  LoadingState, ErrorBanner, PriorityBadge, EngagementBadge,
  ProbabilityCell, Pagination, formatCategory
} from '../components/UiPrimitives';

export default function DormantPage() {
  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [detecting, setDetecting] = useState(false);
  const [generatingId, setGeneratingId] = useState(null);
  const [banner, setBanner] = useState('');
  const [error, setError] = useState('');

  const load = async (p = page) => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getDormantLeads(p, 15);
      setData(res);
    } catch (e) {
      setError(e.message || 'Failed to load dormant leads');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(page);
  }, [page]);

  const handleSweep = async () => {
    setDetecting(true);
    setBanner('');
    try {
      const res = await api.detectDormant();
      setBanner(
        `Sweep completed across ${res.scannedLeads} leads: ${res.newlyFlaggedDormant} newly flagged dormant, ${res.campaignsGenerated} reactivation campaigns generated.`
      );
      await load(0);
    } catch (e) {
      setError(e.message);
    } finally {
      setDetecting(false);
    }
  };

  const handleGenerate = async (leadId) => {
    setGeneratingId(leadId);
    try {
      const rec = await api.generateCampaign(leadId);
      setBanner(`Generated '${rec.campaignType}' recommendation for ${rec.leadName}. View it in Reactivation Campaigns.`);
    } catch (e) {
      setError(e.message);
    } finally {
      setGeneratingId(null);
    }
  };

  return (
    <div>
      <div className="card" style={{ marginBottom: 18, display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h2 className="card-title">Dormant, Disengaged &amp; Cooling Leads</h2>
          <p className="card-subtitle">
            Detects unresponsive accounts — prioritizing previously high-probability leads that dropped off.
          </p>
        </div>
        <button className="btn btn-primary" disabled={detecting} onClick={handleSweep}>
          <Radar size={16} /> {detecting ? 'Scanning Pipeline...' : 'Run Dormancy Detection Sweep'}
        </button>
      </div>

      {banner && (
        <div className="alert-banner alert-info">
          <CheckCircle2 size={17} />
          <span>{banner}</span>
        </div>
      )}
      <ErrorBanner error={error} onRetry={() => load(page)} />

      <div className="card">
        {loading ? (
          <LoadingState message="Scanning dormant and disengaged leads..." />
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Customer</th>
                    <th>Enquiry</th>
                    <th>Prior vs Current Score</th>
                    <th>Status</th>
                    <th>Inactivity</th>
                    <th>Unanswered</th>
                    <th style={{ textAlign: 'right' }}>Reactivation</th>
                  </tr>
                </thead>
                <tbody>
                  {(data?.content || []).map((lead) => (
                    <tr key={lead.id}>
                      <td>
                        <Link to={`/leads/${lead.id}`} style={{ fontWeight: 600, color: '#f8fafc' }}>
                          {lead.fullName}
                        </Link>
                        <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>
                          {lead.companyName}
                          {lead.previouslyHighProbability && (
                            <span className="badge badge-amber" style={{ marginLeft: 8 }}>Was High-Prob</span>
                          )}
                        </div>
                      </td>
                      <td>{formatCategory(lead.enquiryCategory)}</td>
                      <td>
                        {lead.previousConversionProbability != null && (
                          <div style={{ fontSize: 11.5, color: 'var(--text-muted)', marginBottom: 4 }}>
                            Prev: {(lead.previousConversionProbability * 100).toFixed(1)}%
                          </div>
                        )}
                        <ProbabilityCell value={lead.conversionProbability} />
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                          <EngagementBadge status={lead.engagementStatus} />
                          <PriorityBadge priority={lead.leadPriority} />
                        </div>
                      </td>
                      <td>
                        <span className="badge badge-rose">{lead.daysSinceLastActivity ?? 0} days</span>
                      </td>
                      <td>{lead.unansweredFollowUps ?? 0} follow-ups</td>
                      <td style={{ textAlign: 'right' }}>
                        <div style={{ display: 'inline-flex', gap: 6 }}>
                          <Link to={`/leads/${lead.id}`} className="btn btn-secondary btn-sm">
                            <Eye size={13} /> Inspect
                          </Link>
                          <button
                            className="btn btn-primary btn-sm"
                            disabled={generatingId === lead.id}
                            onClick={() => handleGenerate(lead.id)}
                          >
                            <Sparkles size={13} /> {generatingId === lead.id ? 'Generating...' : 'Generate Plan'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={data?.number || 0}
              totalPages={data?.totalPages || 0}
              totalElements={data?.totalElements || 0}
              onPageChange={setPage}
            />
          </>
        )}
      </div>
    </div>
  );
}
