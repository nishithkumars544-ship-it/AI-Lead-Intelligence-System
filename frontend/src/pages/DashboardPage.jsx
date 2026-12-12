import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Users, CheckCircle2, TrendingUp, Flame, UserX, Sparkles,
  ArrowRight, ShieldAlert, Activity
} from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid,
  PieChart, Pie, Cell, Legend
} from 'recharts';
import { api } from '../api/client';
import {
  KpiCard, LoadingState, ErrorBanner, PriorityBadge, EngagementBadge,
  CHART_TOOLTIP_STYLE, formatCategory
} from '../components/UiPrimitives';

const PRIORITY_COLORS = { HIGH: '#10b981', MEDIUM: '#f59e0b', LOW: '#f43f5e' };
const ENG_COLORS = ['#38bdf8', '#10b981', '#f59e0b', '#f43f5e', '#818cf8', '#2dd4bf'];

export default function DashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getDashboard();
      setData(res);
    } catch (e) {
      setError(e.message || 'Failed to load dashboard summary');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) return <LoadingState message="Loading AI Lead Intelligence dashboard..." />;
  if (error) return <ErrorBanner error={error} onRetry={load} />;
  if (!data) return null;

  const modelRows = (data.modelComparison || []).map((m) => ({
    name: m.modelType === 'RANDOM_FOREST' ? 'Random Forest' : 'Logistic Regression',
    Precision: Math.round((m.precisionScore || 0) * 1000) / 10,
    Recall: Math.round((m.recallScore || 0) * 1000) / 10,
    'F1-Score': Math.round((m.f1Score || 0) * 1000) / 10,
    'ROC-AUC': Math.round((m.rocAuc || 0) * 1000) / 10
  }));

  return (
    <div>
      {/* KPI Row */}
      <div className="grid-kpi">
        <KpiCard
          label="Total Leads"
          value={data.totalLeads.toLocaleString()}
          meta={`Active Model: ${data.activeModel === 'RANDOM_FOREST' ? 'Random Forest' : 'Logistic Regression'}`}
          icon={Users}
          iconBg="rgba(59, 130, 246, 0.18)"
          iconColor="#60a5fa"
        />
        <KpiCard
          label="Converted Leads"
          value={data.convertedLeads.toLocaleString()}
          meta={`Avg call duration: ${Math.round(data.averageCallDurationSeconds || 0)}s`}
          icon={CheckCircle2}
          iconBg="rgba(16, 185, 129, 0.18)"
          iconColor="#34d399"
        />
        <KpiCard
          label="Conversion Rate"
          value={`${data.conversionRatePct}%`}
          meta={`Avg AI predicted score: ${data.averageConversionProbability}%`}
          icon={TrendingUp}
          iconBg="rgba(56, 189, 248, 0.18)"
          iconColor="#38bdf8"
        />
        <KpiCard
          label="High Priority Leads"
          value={data.highPriorityLeads.toLocaleString()}
          meta={`Medium: ${data.mediumPriorityLeads.toLocaleString()} • Low: ${data.lowPriorityLeads.toLocaleString()}`}
          icon={Flame}
          iconBg="rgba(245, 158, 11, 0.18)"
          iconColor="#fbbf24"
        />
        <KpiCard
          label="Dormant Customers"
          value={data.dormantCustomers.toLocaleString()}
          meta={`${data.coolingHighProbLeads} previously high-prob • ${data.pendingCampaigns} campaigns queued`}
          icon={UserX}
          iconBg="rgba(244, 63, 94, 0.18)"
          iconColor="#fb7185"
        />
      </div>

      {data.lowDataWarningLeads > 0 && (
        <div className="alert-banner alert-info" style={{ justifyContent: 'space-between', alignItems: 'center' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <ShieldAlert size={18} />
            <span>
              <strong>Incomplete-Data Safeguard Active:</strong> {data.lowDataWarningLeads} leads have sparse interaction history and were protected with baseline dampening &amp; uncertainty margins.
            </span>
          </div>
          <Link to="/leads?confidenceLevel=LOW_DATA_WARNING" className="btn btn-secondary btn-sm">
            Inspect Flagged Leads
          </Link>
        </div>
      )}

      {/* Charts Row 1 */}
      <div className="grid-sidebar-split">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Conversion Prediction Distribution</h3>
              <p className="card-subtitle">Lead volume vs actual conversions across predicted probability bands</p>
            </div>
            <Link to="/predict" className="btn btn-secondary btn-sm">
              Open AI Simulator <ArrowRight size={14} />
            </Link>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.probabilityHistogram || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="range" stroke="#94a3b8" fontSize={12} />
                <YAxis stroke="#94a3b8" fontSize={12} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
                <Bar dataKey="leads" name="Total Leads" fill="#3b82f6" radius={[6, 6, 0, 0]} />
                <Bar dataKey="converted" name="Converted" fill="#10b981" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Lead Priority Segmentation</h3>
              <p className="card-subtitle">AI-assigned High, Medium &amp; Low tiers</p>
            </div>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data.priorityDistribution || []}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="50%"
                  innerRadius={58}
                  outerRadius={92}
                  paddingAngle={4}
                >
                  {(data.priorityDistribution || []).map((entry) => (
                    <Cell key={entry.name} fill={PRIORITY_COLORS[entry.name] || '#64748b'} />
                  ))}
                </Pie>
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Charts Row 2: Model Comparison & Engagement Status */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">ML Model Comparison (%)</h3>
              <p className="card-subtitle">Holdout test metrics — Random Forest vs Logistic Regression</p>
            </div>
            <Link to="/models" className="btn btn-secondary btn-sm">
              Full Audit <ArrowRight size={14} />
            </Link>
          </div>
          <div style={{ height: 265 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={modelRows}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="name" stroke="#94a3b8" fontSize={12} />
                <YAxis domain={[0, 100]} stroke="#94a3b8" fontSize={12} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
                <Bar dataKey="Precision" fill="#38bdf8" radius={[4, 4, 0, 0]} />
                <Bar dataKey="Recall" fill="#818cf8" radius={[4, 4, 0, 0]} />
                <Bar dataKey="F1-Score" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="ROC-AUC" fill="#f59e0b" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Engagement Lifecycle Breakdown</h3>
              <p className="card-subtitle">Active, warming, cooling, disengaged, and dormant cohorts</p>
            </div>
            <Link to="/dormant" className="btn btn-secondary btn-sm">
              Dormant Radar <ArrowRight size={14} />
            </Link>
          </div>
          <div style={{ height: 265 }}>
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data.engagementDistribution || []}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="50%"
                  outerRadius={90}
                  paddingAngle={2}
                >
                  {(data.engagementDistribution || []).map((entry, idx) => (
                    <Cell key={entry.name} fill={ENG_COLORS[idx % ENG_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Bottom Row: Reactivation Recommendations & Activity Timeline */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <Sparkles size={16} color="#38bdf8" /> Top AI Reactivation Recommendations
              </h3>
              <p className="card-subtitle">Personalized outreach triggered for cooling &amp; dormant leads</p>
            </div>
            <Link to="/campaigns" className="btn btn-secondary btn-sm">
              View All
            </Link>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            {(data.topRecommendations || []).map((rec) => (
              <div
                key={rec.id}
                style={{
                  padding: 14,
                  borderRadius: 10,
                  background: 'rgba(18, 32, 59, 0.65)',
                  border: '1px solid rgba(56, 189, 248, 0.14)'
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                  <Link to={`/leads/${rec.leadId}`} style={{ fontWeight: 600, color: '#38bdf8' }}>
                    {rec.leadName} • {rec.companyName}
                  </Link>
                  <span className={`badge ${rec.urgencyLevel === 'CRITICAL' ? 'badge-rose' : 'badge-amber'}`}>
                    {rec.urgencyLevel}
                  </span>
                </div>
                <div style={{ fontSize: 12.5, color: '#cbd5e1', marginTop: 6, fontWeight: 500 }}>
                  {rec.campaignType} ({rec.recommendedChannel.replace(/_/g, ' ')}) — Est. +{rec.expectedLiftPct}% lift
                </div>
                <div style={{ fontSize: 12, color: 'var(--text-secondary)', marginTop: 4 }}>
                  {rec.subjectLine}
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <Activity size={16} color="#10b981" /> Recent Customer Activity &amp; Score Shifts
              </h3>
              <p className="card-subtitle">Dynamic intelligence events across the pipeline</p>
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            {(data.recentActivities || []).map((act) => (
              <div
                key={act.id}
                style={{
                  padding: '10px 12px',
                  borderLeft: '3px solid #3b82f6',
                  background: 'rgba(18, 32, 59, 0.45)',
                  borderRadius: '0 8px 8px 0'
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, alignItems: 'center' }}>
                  <Link to={`/leads/${act.leadId}`} style={{ fontWeight: 600, fontSize: 13 }}>
                    {act.leadName} ({act.companyName})
                  </Link>
                  <span className="badge badge-slate">{act.activityType}</span>
                </div>
                <div style={{ fontSize: 12.5, color: '#cbd5e1', marginTop: 4 }}>{act.title}</div>
                <div style={{ fontSize: 11.5, color: 'var(--text-secondary)', marginTop: 4, display: 'flex', gap: 10 }}>
                  <span>
                    Prob: {Math.round((act.probabilityBefore || 0) * 100)}% →{' '}
                    <strong>{Math.round((act.probabilityAfter || 0) * 100)}%</strong>
                  </span>
                  {act.priorityAfter && <PriorityBadge priority={act.priorityAfter} />}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Category Summary Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <h3 className="card-title">Enquiry Category Performance</h3>
            <p className="card-subtitle">Lead volume, actual conversion rate, and average AI score by enquiry type</p>
          </div>
        </div>
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Enquiry Category</th>
                <th>Total Leads</th>
                <th>Converted</th>
                <th>Actual Conv. Rate</th>
                <th>Avg AI Probability</th>
              </tr>
            </thead>
            <tbody>
              {(data.categoryPerformance || []).map((row) => (
                <tr key={row.category}>
                  <td style={{ fontWeight: 600 }}>{formatCategory(row.category)}</td>
                  <td>{row.leads.toLocaleString()}</td>
                  <td>{row.converted.toLocaleString()}</td>
                  <td><span className="badge badge-blue">{row.conversionRate}%</span></td>
                  <td><span className="badge badge-emerald">{row.avgProbability}%</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
