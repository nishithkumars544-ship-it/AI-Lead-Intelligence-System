import React, { useEffect, useState } from 'react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, Legend,
  AreaChart, Area
} from 'recharts';
import { api } from '../api/client';
import { LoadingState, ErrorBanner, CHART_TOOLTIP_STYLE, formatCategory } from '../components/UiPrimitives';

export default function AnalyticsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getDetailedAnalytics();
      setData(res);
    } catch (e) {
      setError(e.message || 'Failed to load detailed analytics');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) return <LoadingState message="Computing behavioral & funnel analytics..." />;
  if (error) return <ErrorBanner error={error} onRetry={load} />;
  if (!data) return null;

  const categoryRows = (data.categoryAnalytics || []).map((c) => ({
    ...c,
    label: formatCategory(c.category)
  }));

  return (
    <div>
      {/* Funnel & Category Conversion */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Pipeline Conversion Funnel</h3>
              <p className="card-subtitle">Lead progression from capture through demo &amp; conversion</p>
            </div>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.conversionFunnel || []} layout="vertical" margin={{ left: 30, right: 20 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis type="number" stroke="#94a3b8" fontSize={12} />
                <YAxis type="category" dataKey="stage" stroke="#cbd5e1" fontSize={12} width={130} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Bar dataKey="count" name="Leads" fill="#38bdf8" radius={[0, 6, 6, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Conversion Rate by Enquiry Category (%)</h3>
              <p className="card-subtitle">Actual conversion rate vs AI predicted average probability</p>
            </div>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={categoryRows}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="label" stroke="#94a3b8" fontSize={10.5} interval={0} angle={-15} textAnchor="end" height={55} />
                <YAxis stroke="#94a3b8" fontSize={12} unit="%" />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
                <Bar dataKey="conversionRate" name="Actual Conv. Rate %" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="avgProbability" name="Avg AI Score %" fill="#3b82f6" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Response Time & Call Duration Impact */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Response Latency vs Conversion Rate</h3>
              <p className="card-subtitle">How fast response times lift close rates</p>
            </div>
          </div>
          <div style={{ height: 265 }}>
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={data.responseTimeBuckets || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="bucket" stroke="#94a3b8" fontSize={12} />
                <YAxis stroke="#94a3b8" fontSize={12} unit="%" />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Area type="monotone" dataKey="conversionRate" name="Conversion Rate %" stroke="#38bdf8" fill="rgba(56,189,248,0.22)" strokeWidth={2.5} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Call Duration vs Conversion Rate</h3>
              <p className="card-subtitle">Engagement depth across total call duration buckets</p>
            </div>
          </div>
          <div style={{ height: 265 }}>
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={data.callDurationBuckets || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="bucket" stroke="#94a3b8" fontSize={12} />
                <YAxis stroke="#94a3b8" fontSize={12} unit="%" />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Area type="monotone" dataKey="conversionRate" name="Conversion Rate %" stroke="#10b981" fill="rgba(16,185,129,0.22)" strokeWidth={2.5} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Inactivity Decay & Lead Source */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Inactivity Gap Decay Curve</h3>
              <p className="card-subtitle">Conversion drop-off as days since last activity increase</p>
            </div>
          </div>
          <div style={{ height: 255 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.inactivityRiskBuckets || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="bucket" stroke="#94a3b8" fontSize={12} />
                <YAxis stroke="#94a3b8" fontSize={12} unit="%" />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Bar dataKey="conversionRate" name="Conversion Rate %" fill="#f59e0b" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Lead Source Performance</h3>
              <p className="card-subtitle">Acquisition channel volume &amp; conversion quality</p>
            </div>
          </div>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Source</th>
                  <th>Leads</th>
                  <th>Converted</th>
                  <th>Conv. Rate</th>
                  <th>Avg AI Prob</th>
                </tr>
              </thead>
              <tbody>
                {(data.sourceAnalytics || []).map((s) => (
                  <tr key={s.source}>
                    <td style={{ fontWeight: 600 }}>{formatCategory(s.source)}</td>
                    <td>{s.leads}</td>
                    <td>{s.converted}</td>
                    <td><span className="badge badge-emerald">{s.conversionRate}%</span></td>
                    <td><span className="badge badge-blue">{s.avgProbability}%</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
