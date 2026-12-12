import React, { useState, useEffect } from 'react';
import { BrainCircuit, ShieldAlert, Sparkles } from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, Cell, CartesianGrid, ReferenceLine
} from 'recharts';
import { api } from '../api/client';
import { PriorityBadge, EngagementBadge, CHART_TOOLTIP_STYLE } from '../components/UiPrimitives';

const PRESETS = {
  hot: {
    label: 'High-Intent Enterprise',
    data: {
      enquiryCategory: 'ENTERPRISE_LICENSE',
      companySize: 'ENTERPRISE',
      leadSource: 'REFERRAL',
      callCount: 4,
      callDurationSeconds: 980,
      responseTimeHours: 1.2,
      messagesSent: 8,
      messagesReplied: 7,
      followUpCount: 3,
      unansweredFollowUps: 0,
      daysSinceLastFollowUp: 1,
      daysSinceLastActivity: 1,
      websiteVisits: 14,
      emailOpens: 7,
      emailClicks: 4,
      demoAttended: true,
      budgetFitScore: 0.9,
      modelType: 'RANDOM_FOREST'
    }
  },
  cooling: {
    label: 'Previously Hot → Cooling',
    data: {
      enquiryCategory: 'DEMO_REQUEST',
      companySize: 'MID_MARKET',
      leadSource: 'ORGANIC_SEARCH',
      callCount: 3,
      callDurationSeconds: 520,
      responseTimeHours: 4.5,
      messagesSent: 7,
      messagesReplied: 3,
      followUpCount: 5,
      unansweredFollowUps: 3,
      daysSinceLastFollowUp: 4,
      daysSinceLastActivity: 19,
      websiteVisits: 6,
      emailOpens: 3,
      emailClicks: 1,
      demoAttended: true,
      budgetFitScore: 0.72,
      modelType: 'RANDOM_FOREST'
    }
  },
  sparse: {
    label: 'Incomplete Cold-Start Lead',
    data: {
      enquiryCategory: 'PRICING_INQUIRY',
      companySize: 'SMB',
      leadSource: 'PAID_ADS',
      callCount: 0,
      callDurationSeconds: null,
      responseTimeHours: null,
      messagesSent: 0,
      messagesReplied: null,
      followUpCount: 0,
      unansweredFollowUps: 0,
      daysSinceLastFollowUp: 0,
      daysSinceLastActivity: null,
      websiteVisits: 2,
      emailOpens: 1,
      emailClicks: 0,
      demoAttended: false,
      budgetFitScore: null,
      modelType: 'RANDOM_FOREST'
    }
  }
};

export default function PredictionPage() {
  const [form, setForm] = useState(PRESETS.hot.data);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const runPrediction = async (payload = form) => {
    setLoading(true);
    setError('');
    try {
      const res = await api.simulatePrediction(payload);
      setResult(res);
    } catch (e) {
      setError(e.message || 'Prediction failed');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    runPrediction(PRESETS.hot.data);
  }, []);

  const updateNum = (field, raw) => {
    const val = raw === '' ? null : Number(raw);
    setForm((p) => ({ ...p, [field]: val }));
  };

  const chartData = (result?.topFactors || []).map((f) => ({
    name: f.displayName,
    impactPct: Math.round(f.impact * 1000) / 10
  }));

  return (
    <div>
      <div style={{ display: 'flex', gap: 10, marginBottom: 18, flexWrap: 'wrap', alignItems: 'center' }}>
        <span style={{ fontSize: 13, color: 'var(--text-secondary)', fontWeight: 600 }}>Quick Scenarios:</span>
        {Object.entries(PRESETS).map(([key, preset]) => (
          <button
            key={key}
            className="btn btn-secondary btn-sm"
            onClick={() => {
              setForm(preset.data);
              runPrediction(preset.data);
            }}
          >
            <Sparkles size={13} /> {preset.label}
          </button>
        ))}
      </div>

      <div className="grid-sidebar-split">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Lead Behavioral Feature Inputs</h3>
              <p className="card-subtitle">Leave fields blank to test Incomplete-Data Fairness Safeguards</p>
            </div>
          </div>

          <div className="grid-3" style={{ gap: 12 }}>
            <div>
              <label className="form-label">ML Model</label>
              <select className="select" value={form.modelType} onChange={(e) => setForm({ ...form, modelType: e.target.value })}>
                <option value="RANDOM_FOREST">Random Forest (Calibrated)</option>
                <option value="LOGISTIC_REGRESSION">Logistic Regression (Calibrated)</option>
              </select>
            </div>
            <div>
              <label className="form-label">Enquiry Category</label>
              <select className="select" value={form.enquiryCategory} onChange={(e) => setForm({ ...form, enquiryCategory: e.target.value })}>
                <option value="ENTERPRISE_LICENSE">Enterprise License</option>
                <option value="DEMO_REQUEST">Demo Request</option>
                <option value="SAAS_UPGRADE">SaaS Upgrade</option>
                <option value="CONSULTATION">Consultation</option>
                <option value="PRICING_INQUIRY">Pricing Inquiry</option>
                <option value="SUPPORT_TO_SALES">Support to Sales</option>
              </select>
            </div>
            <div>
              <label className="form-label">Company Size</label>
              <select className="select" value={form.companySize} onChange={(e) => setForm({ ...form, companySize: e.target.value })}>
                <option value="STARTUP">Startup</option>
                <option value="SMB">SMB</option>
                <option value="MID_MARKET">Mid-Market</option>
                <option value="ENTERPRISE">Enterprise</option>
              </select>
            </div>

            <div>
              <label className="form-label">Call Count</label>
              <input className="input" type="number" min="0" value={form.callCount ?? ''} onChange={(e) => updateNum('callCount', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Call Duration (sec)</label>
              <input className="input" type="number" min="0" value={form.callDurationSeconds ?? ''} onChange={(e) => updateNum('callDurationSeconds', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Response Time (hrs)</label>
              <input className="input" type="number" min="0" step="0.1" value={form.responseTimeHours ?? ''} onChange={(e) => updateNum('responseTimeHours', e.target.value)} />
            </div>

            <div>
              <label className="form-label">Messages Sent</label>
              <input className="input" type="number" min="0" value={form.messagesSent ?? ''} onChange={(e) => updateNum('messagesSent', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Messages Replied</label>
              <input className="input" type="number" min="0" value={form.messagesReplied ?? ''} onChange={(e) => updateNum('messagesReplied', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Days Since Last Activity</label>
              <input className="input" type="number" min="0" value={form.daysSinceLastActivity ?? ''} onChange={(e) => updateNum('daysSinceLastActivity', e.target.value)} />
            </div>

            <div>
              <label className="form-label">Follow-Ups Sent</label>
              <input className="input" type="number" min="0" value={form.followUpCount ?? ''} onChange={(e) => updateNum('followUpCount', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Unanswered Follow-Ups</label>
              <input className="input" type="number" min="0" value={form.unansweredFollowUps ?? ''} onChange={(e) => updateNum('unansweredFollowUps', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Budget Fit (0 - 1)</label>
              <input className="input" type="number" min="0" max="1" step="0.05" value={form.budgetFitScore ?? ''} onChange={(e) => updateNum('budgetFitScore', e.target.value)} />
            </div>

            <div>
              <label className="form-label">Website Visits</label>
              <input className="input" type="number" min="0" value={form.websiteVisits ?? ''} onChange={(e) => updateNum('websiteVisits', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Email Clicks</label>
              <input className="input" type="number" min="0" value={form.emailClicks ?? ''} onChange={(e) => updateNum('emailClicks', e.target.value)} />
            </div>
            <div style={{ display: 'flex', alignItems: 'flex-end', paddingBottom: 8 }}>
              <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5, cursor: 'pointer' }}>
                <input type="checkbox" checked={Boolean(form.demoAttended)} onChange={(e) => setForm({ ...form, demoAttended: e.target.checked })} />
                Demo Attended
              </label>
            </div>
          </div>

          <button className="btn btn-primary" style={{ marginTop: 18, width: '100%' }} disabled={loading} onClick={() => runPrediction(form)}>
            <BrainCircuit size={16} /> {loading ? 'Running Weka Inference...' : 'Run Conversion Prediction'}
          </button>
        </div>

        {/* Prediction Result Panel */}
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Live AI Prediction Output</h3>
              <p className="card-subtitle">Calibrated probability, priority, safeguard &amp; factor breakdown</p>
            </div>
          </div>

          {error && <div className="alert-banner alert-error">{error}</div>}

          {result && (
            <div>
              <div style={{ textAlign: 'center', padding: '18px 14px', borderRadius: 12, background: 'rgba(18, 32, 59, 0.75)', border: '1px solid var(--border-strong)', marginBottom: 16 }}>
                <div style={{ fontSize: 12, color: 'var(--text-secondary)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
                  Predicted Conversion Probability
                </div>
                <div style={{ fontSize: 44, fontWeight: 800, color: '#38bdf8', margin: '4px 0' }}>
                  {(result.conversionProbability * 100).toFixed(1)}%
                </div>
                <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>
                  Uncertainty: ±{(result.uncertaintyMargin * 100).toFixed(1)}% • Confidence: <strong>{result.confidenceLevel}</strong>
                </div>
                <div style={{ display: 'flex', justifyContent: 'center', gap: 10, marginTop: 12 }}>
                  <PriorityBadge priority={result.assignedPriority} />
                  <EngagementBadge status={result.engagementStatus} />
                  {result.dormantRisk && <span className="badge badge-rose">Dormant Risk</span>}
                </div>
              </div>

              <div className="grid-2" style={{ gap: 10, marginBottom: 14 }}>
                <div style={{ padding: 12, borderRadius: 10, background: 'rgba(18, 32, 59, 0.5)' }}>
                  <div style={{ fontSize: 11.5, color: 'var(--text-secondary)' }}>Random Forest</div>
                  <div style={{ fontSize: 20, fontWeight: 700 }}>{(result.randomForestProbability * 100).toFixed(1)}%</div>
                </div>
                <div style={{ padding: 12, borderRadius: 10, background: 'rgba(18, 32, 59, 0.5)' }}>
                  <div style={{ fontSize: 11.5, color: 'var(--text-secondary)' }}>Logistic Regression</div>
                  <div style={{ fontSize: 20, fontWeight: 700 }}>{(result.logisticProbability * 100).toFixed(1)}%</div>
                </div>
              </div>

              <div className={`alert-banner ${result.safeguardFlags?.length ? 'alert-warning' : 'alert-info'}`}>
                <ShieldAlert size={16} />
                <div style={{ fontSize: 12.5 }}>{result.safeguardSummary}</div>
              </div>

              <div style={{ height: 220, marginTop: 10 }}>
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chartData} layout="vertical" margin={{ left: 20, right: 16 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                    <XAxis type="number" stroke="#94a3b8" fontSize={11} unit="%" />
                    <YAxis type="category" dataKey="name" stroke="#cbd5e1" fontSize={11} width={135} />
                    <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                    <ReferenceLine x={0} stroke="#64748b" />
                    <Bar dataKey="impactPct" name="Impact (%)">
                      {chartData.map((entry, idx) => (
                        <Cell key={idx} fill={entry.impactPct >= 0 ? '#10b981' : '#f43f5e'} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
