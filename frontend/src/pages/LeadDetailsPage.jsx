import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import {
  ArrowLeft, ShieldAlert, Zap, PhoneCall, Mail, Clock,
  Sparkles, RefreshCw, AlertOctagon, CheckCircle2
} from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, Cell, CartesianGrid, ReferenceLine
} from 'recharts';
import { api } from '../api/client';
import {
  LoadingState, ErrorBanner, PriorityBadge, EngagementBadge,
  CHART_TOOLTIP_STYLE, formatCategory
} from '../components/UiPrimitives';

export default function LeadDetailsPage() {
  const { id } = useParams();
  const [lead, setLead] = useState(null);
  const [activities, setActivities] = useState([]);
  const [campaigns, setCampaigns] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionMsg, setActionMsg] = useState('');
  const [busy, setBusy] = useState(false);

  const [activityForm, setActivityForm] = useState({
    activityType: 'CALL',
    title: 'Follow-up Discovery Call',
    description: 'Discussed technical rollout timeline and pricing.',
    durationSeconds: 360,
    responseTimeHours: 2.0
  });

  const loadAll = async () => {
    setLoading(true);
    setError('');
    try {
      const [l, acts, camps] = await Promise.all([
        api.getLead(id),
        api.getLeadActivities(id),
        api.getLeadCampaigns(id)
      ]);
      setLead(l);
      setActivities(acts);
      setCampaigns(camps);
    } catch (e) {
      setError(e.message || 'Failed to load lead details');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, [id]);

  const handleLogActivity = async (e) => {
    e.preventDefault();
    setBusy(true);
    setActionMsg('');
    try {
      const res = await api.addLeadActivity(id, {
        ...activityForm,
        durationSeconds: Number(activityForm.durationSeconds),
        responseTimeHours: Number(activityForm.responseTimeHours)
      });
      setActionMsg(
        `Dynamic Intelligence updated score: ${Math.round(res.probabilityBefore * 100)}% → ${Math.round(res.probabilityAfter * 100)}% (${res.engagementStatus}).`
      );
      await loadAll();
    } catch (ex) {
      setError(ex.message);
    } finally {
      setBusy(false);
    }
  };

  const handleSimulateInactivity = async () => {
    setBusy(true);
    setActionMsg('');
    try {
      const res = await api.simulateInactivity(id, 22, 3);
      setActionMsg(
        `Simulated 22d inactivity: Probability shifted ${Math.round(res.probabilityBefore * 100)}% → ${Math.round(res.probabilityAfter * 100)}% (${res.priorityBefore} → ${res.priorityAfter}, Status: ${res.engagementStatus})${res.reactivationTriggered ? ' & Auto-Generated Reactivation Campaign!' : ''}`
      );
      await loadAll();
    } catch (ex) {
      setError(ex.message);
    } finally {
      setBusy(false);
    }
  };

  const handleGenerateCampaign = async () => {
    setBusy(true);
    try {
      await api.generateCampaign(id);
      setActionMsg('Generated personalized reactivation recommendation.');
      await loadAll();
    } catch (ex) {
      setError(ex.message);
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <LoadingState message="Loading lead profile & AI explanations..." />;
  if (error) return <ErrorBanner error={error} onRetry={loadAll} />;
  if (!lead) return null;

  const factorChartData = (lead.topFactors || []).map((f) => ({
    name: f.displayName,
    impactPct: Math.round(f.impact * 1000) / 10,
    explanation: f.explanation
  }));

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 18, flexWrap: 'wrap', gap: 10 }}>
        <Link to="/leads" className="btn btn-secondary btn-sm">
          <ArrowLeft size={14} /> Back to All Leads
        </Link>

        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <button className="btn btn-danger btn-sm" disabled={busy} onClick={handleSimulateInactivity}>
            <AlertOctagon size={14} /> Simulate Inactivity Drop
          </button>
          <button className="btn btn-primary btn-sm" disabled={busy} onClick={handleGenerateCampaign}>
            <Sparkles size={14} /> Generate Reactivation Copy
          </button>
        </div>
      </div>

      {actionMsg && (
        <div className="alert-banner alert-info">
          <CheckCircle2 size={17} />
          <span>{actionMsg}</span>
        </div>
      )}

      {lead.safeguardFlags && lead.safeguardFlags.length > 0 && (
        <div className="alert-banner alert-warning">
          <ShieldAlert size={18} />
          <div>
            <strong>Fairness &amp; Incomplete-Data Safeguard Active ({lead.confidenceLevel}):</strong>{' '}
            Behavioral completeness is {Math.round((lead.dataCompletenessScore || 0) * 100)}% ({lead.safeguardFlags.join(', ')}).
            Extreme scores are dampened toward the baseline prior so sparse leads are not unfairly penalized.
          </div>
        </div>
      )}

      {/* Header Summary Card */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 20 }}>
          <div>
            <div style={{ fontSize: 12, color: '#38bdf8', fontWeight: 600 }}>{lead.leadCode} • {formatCategory(lead.enquiryCategory)}</div>
            <h2 style={{ fontSize: 22, margin: '4px 0' }}>{lead.fullName}</h2>
            <div style={{ color: 'var(--text-secondary)', fontSize: 13.5 }}>
              {lead.companyName} ({lead.companySize}) • {lead.email} • {lead.phone}
            </div>
            <div style={{ display: 'flex', gap: 8, marginTop: 12, flexWrap: 'wrap' }}>
              <PriorityBadge priority={lead.leadPriority} />
              <EngagementBadge status={lead.engagementStatus} />
              {lead.dormant && <span className="badge badge-rose">Dormant Risk</span>}
              {lead.previouslyHighProbability && <span className="badge badge-amber">Previously High-Prob</span>}
            </div>
          </div>

          <div style={{ display: 'flex', gap: 22, alignItems: 'center', flexWrap: 'wrap' }}>
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>Active AI Conversion Score</div>
              <div style={{ fontSize: 34, fontWeight: 800, color: '#38bdf8' }}>
                {(lead.conversionProbability * 100).toFixed(1)}%
              </div>
              <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                RF: {(lead.randomForestProbability * 100).toFixed(1)}% • LR: {(lead.logisticProbability * 100).toFixed(1)}%
              </div>
            </div>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', gap: 12, marginTop: 20, paddingTop: 16, borderTop: '1px solid var(--border-subtle)' }}>
          <div>
            <div className="kpi-label">Call Duration</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>{lead.callDurationSeconds ?? 'Missing'}s ({lead.callCount ?? 0} calls)</div>
          </div>
          <div>
            <div className="kpi-label">Response Time</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>{lead.responseTimeHours ?? 'Missing'} hrs</div>
          </div>
          <div>
            <div className="kpi-label">Message Engagement</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>{lead.messageEngagementRate}% ({lead.messagesReplied ?? 0}/{lead.messagesSent ?? 0})</div>
          </div>
          <div>
            <div className="kpi-label">Follow-Ups / Unanswered</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>{lead.followUpCount ?? 0} / {lead.unansweredFollowUps ?? 0}</div>
          </div>
          <div>
            <div className="kpi-label">Days Inactive</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>{lead.daysSinceLastActivity ?? 'Missing'} days</div>
          </div>
          <div>
            <div className="kpi-label">Demo &amp; Budget Fit</div>
            <div style={{ fontWeight: 600, marginTop: 3 }}>
              {lead.demoAttended ? 'Demo Done' : 'No Demo'} • {lead.budgetFitScore != null ? `${Math.round(lead.budgetFitScore * 100)}%` : 'N/A'}
            </div>
          </div>
        </div>
      </div>

      {/* Explainability + Log Activity */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Prediction Explainability (Top Factors)</h3>
              <p className="card-subtitle">Local feature perturbation impact on conversion probability (%)</p>
            </div>
          </div>
          <div style={{ height: 240 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={factorChartData} layout="vertical" margin={{ left: 30, right: 20 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis type="number" stroke="#94a3b8" fontSize={12} unit="%" />
                <YAxis type="category" dataKey="name" stroke="#cbd5e1" fontSize={11.5} width={145} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <ReferenceLine x={0} stroke="#64748b" />
                <Bar dataKey="impactPct" name="Probability Impact (%)">
                  {factorChartData.map((entry, i) => (
                    <Cell key={i} fill={entry.impactPct >= 0 ? '#10b981' : '#f43f5e'} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6, marginTop: 10 }}>
            {(lead.topFactors || []).map((f, idx) => (
              <div key={idx} style={{ fontSize: 12.5, color: 'var(--text-secondary)' }}>
                • {f.explanation}
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <Zap size={16} color="#38bdf8" /> Record Interaction (Dynamic Re-Scoring)
              </h3>
              <p className="card-subtitle">Log new customer activity to recalculate probability, priority &amp; reactivation triggers</p>
            </div>
          </div>
          <form onSubmit={handleLogActivity} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <div className="grid-2" style={{ gap: 10, marginBottom: 0 }}>
              <div>
                <label className="form-label">Interaction Type</label>
                <select
                  className="select"
                  value={activityForm.activityType}
                  onChange={(e) => setActivityForm({ ...activityForm, activityType: e.target.value })}
                >
                  <option value="CALL">Completed Call</option>
                  <option value="EMAIL_REPLY">Customer Email Reply</option>
                  <option value="DEMO">Product Demo Attended</option>
                  <option value="FOLLOW_UP">Follow-Up Sent (Unanswered)</option>
                  <option value="NO_RESPONSE_ALERT">Inactivity / No-Response Alert</option>
                </select>
              </div>
              <div>
                <label className="form-label">Call Duration (sec)</label>
                <input
                  className="input"
                  type="number"
                  value={activityForm.durationSeconds}
                  onChange={(e) => setActivityForm({ ...activityForm, durationSeconds: e.target.value })}
                />
              </div>
            </div>
            <div>
              <label className="form-label">Event Title</label>
              <input
                className="input"
                required
                value={activityForm.title}
                onChange={(e) => setActivityForm({ ...activityForm, title: e.target.value })}
              />
            </div>
            <div>
              <label className="form-label">Notes</label>
              <textarea
                className="textarea"
                rows={2}
                value={activityForm.description}
                onChange={(e) => setActivityForm({ ...activityForm, description: e.target.value })}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={busy}>
              <RefreshCw size={15} /> Log Interaction &amp; Dynamically Re-Score
            </button>
          </form>
        </div>
      </div>

      {/* Timeline & Reactivation Campaigns */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Customer Activity Timeline</h3>
              <p className="card-subtitle">Chronological interaction history &amp; probability transitions</p>
            </div>
          </div>
          {activities.length === 0 ? (
            <div style={{ color: 'var(--text-secondary)', fontSize: 13 }}>
              No timeline events recorded yet. Log an interaction or simulate inactivity above.
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {activities.map((a) => (
                <div
                  key={a.id}
                  style={{
                    padding: 12,
                    borderLeft: '3px solid #38bdf8',
                    background: 'rgba(18, 32, 59, 0.55)',
                    borderRadius: '0 10px 10px 0'
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                    <span style={{ fontWeight: 600, fontSize: 13.5 }}>{a.title}</span>
                    <span className="badge badge-blue">{a.activityType}</span>
                  </div>
                  <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginTop: 4 }}>{a.description}</div>
                  <div style={{ fontSize: 11.5, color: '#94a3b8', marginTop: 6, display: 'flex', gap: 12 }}>
                    <span>
                      Score: {Math.round((a.probabilityBefore || 0) * 100)}% → <strong>{Math.round((a.probabilityAfter || 0) * 100)}%</strong>
                    </span>
                    {a.priorityAfter && <span>Priority: {a.priorityAfter}</span>}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Personalized Reactivation Recommendations</h3>
              <p className="card-subtitle">AI-crafted outreach tailored to this lead's history</p>
            </div>
          </div>
          {campaigns.length === 0 ? (
            <div style={{ color: 'var(--text-secondary)', fontSize: 13 }}>
              No reactivation recommendations yet. Click "Generate Reactivation Copy" above or simulate inactivity.
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              {campaigns.map((c) => (
                <div key={c.id} style={{ padding: 14, borderRadius: 10, background: 'rgba(18, 32, 59, 0.65)', border: '1px solid var(--border-subtle)' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                    <strong style={{ color: '#38bdf8' }}>{c.campaignType}</strong>
                    <span className="badge badge-slate">{c.generatedBy}</span>
                  </div>
                  <div style={{ fontSize: 12.5, marginTop: 6, fontWeight: 600 }}>Subject: {c.subjectLine}</div>
                  <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'inherit', fontSize: 12.5, color: '#cbd5e1', margin: '8px 0' }}>
                    {c.messageBody}
                  </pre>
                  <div style={{ fontSize: 11.5, color: 'var(--text-muted)' }}>{c.rationale}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
