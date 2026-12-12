import React, { useEffect, useState } from 'react';
import { Save, RefreshCw, CheckCircle2, KeyRound } from 'lucide-react';
import { api } from '../api/client';
import { LoadingState, ErrorBanner } from '../components/UiPrimitives';

export default function SettingsPage() {
  const [form, setForm] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [rescoring, setRescoring] = useState(false);
  const [banner, setBanner] = useState('');
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getSettings();
      setForm(res);
    } catch (e) {
      setError(e.message || 'Failed to load settings');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setBanner('');
    setError('');
    try {
      const updated = await api.updateSettings({
        ...form,
        highPriorityThreshold: Number(form.highPriorityThreshold),
        mediumPriorityThreshold: Number(form.mediumPriorityThreshold),
        dormantDaysThreshold: Number(form.dormantDaysThreshold),
        unansweredFollowUpsThreshold: Number(form.unansweredFollowUpsThreshold),
        minDataCompletenessThreshold: Number(form.minDataCompletenessThreshold)
      });
      setForm(updated);
      setBanner('Settings saved successfully. Click "Re-Score All Leads" to apply updated thresholds across existing leads.');
    } catch (ex) {
      setError(ex.message || 'Failed to update settings');
    } finally {
      setSaving(false);
    }
  };

  const handleRescoreAll = async () => {
    setRescoring(true);
    setBanner('');
    setError('');
    try {
      const res = await api.scoreAllLeads();
      setBanner(`Successfully re-scored ${res.scoredCount.toLocaleString()} leads using the current model and thresholds.`);
    } catch (ex) {
      setError(ex.message);
    } finally {
      setRescoring(false);
    }
  };

  if (loading) return <LoadingState message="Loading system settings..." />;
  if (error && !form) return <ErrorBanner error={error} onRetry={load} />;
  if (!form) return null;

  return (
    <div style={{ maxWidth: 880 }}>
      {banner && (
        <div className="alert-banner alert-info">
          <CheckCircle2 size={17} />
          <span>{banner}</span>
        </div>
      )}
      <ErrorBanner error={error} />

      <form onSubmit={handleSave} className="card" style={{ marginBottom: 20 }}>
        <div className="card-header">
          <div>
            <h2 className="card-title">ML Scoring &amp; Dynamic Intelligence Thresholds</h2>
            <p className="card-subtitle">Control active prediction model, priority tiers, dormancy triggers, and incomplete-data safeguards</p>
          </div>
          <button type="button" className="btn btn-secondary btn-sm" disabled={rescoring} onClick={handleRescoreAll}>
            <RefreshCw size={14} /> {rescoring ? 'Re-Scoring...' : 'Re-Score All Leads'}
          </button>
        </div>

        <div className="grid-2" style={{ gap: 14 }}>
          <div>
            <label className="form-label">Active Default ML Model</label>
            <select
              className="select"
              value={form.activeModel}
              onChange={(e) => setForm({ ...form, activeModel: e.target.value })}
            >
              <option value="RANDOM_FOREST">Random Forest (Weka)</option>
              <option value="LOGISTIC_REGRESSION">Logistic Regression (Weka)</option>
            </select>
          </div>

          <div>
            <label className="form-label">Min Data Completeness Safeguard (0.20 - 0.90)</label>
            <input
              className="input"
              type="number"
              min="0.20"
              max="0.90"
              step="0.05"
              value={form.minDataCompletenessThreshold}
              onChange={(e) => setForm({ ...form, minDataCompletenessThreshold: e.target.value })}
            />
          </div>

          <div>
            <label className="form-label">High Priority Threshold (0.50 - 0.95)</label>
            <input
              className="input"
              type="number"
              min="0.50"
              max="0.95"
              step="0.05"
              value={form.highPriorityThreshold}
              onChange={(e) => setForm({ ...form, highPriorityThreshold: e.target.value })}
            />
          </div>

          <div>
            <label className="form-label">Medium Priority Threshold (0.15 - 0.65)</label>
            <input
              className="input"
              type="number"
              min="0.15"
              max="0.65"
              step="0.05"
              value={form.mediumPriorityThreshold}
              onChange={(e) => setForm({ ...form, mediumPriorityThreshold: e.target.value })}
            />
          </div>

          <div>
            <label className="form-label">Dormant Inactivity Threshold (Days)</label>
            <input
              className="input"
              type="number"
              min="3"
              max="90"
              value={form.dormantDaysThreshold}
              onChange={(e) => setForm({ ...form, dormantDaysThreshold: e.target.value })}
            />
          </div>

          <div>
            <label className="form-label">Unanswered Follow-Ups Threshold</label>
            <input
              className="input"
              type="number"
              min="1"
              max="10"
              value={form.unansweredFollowUpsThreshold}
              onChange={(e) => setForm({ ...form, unansweredFollowUpsThreshold: e.target.value })}
            />
          </div>
        </div>

        <hr style={{ border: 'none', borderTop: '1px solid var(--border-subtle)', margin: '22px 0' }} />

        <div className="card-header" style={{ marginBottom: 12 }}>
          <div>
            <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <KeyRound size={16} color="#38bdf8" /> LLM API Integration (Reactivation Copy)
            </h3>
            <p className="card-subtitle">
              Optional OpenAI-compatible API. When disabled or unconfigured, the built-in behavioral NLP engine generates personalized outreach automatically.
            </p>
          </div>
          <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5, cursor: 'pointer' }}>
            <input
              type="checkbox"
              checked={Boolean(form.llmEnabled)}
              onChange={(e) => setForm({ ...form, llmEnabled: e.target.checked })}
            />
            Enable External LLM API
          </label>
        </div>

        <div className="grid-2" style={{ gap: 14 }}>
          <div>
            <label className="form-label">API Endpoint URL</label>
            <input
              className="input"
              value={form.llmApiUrl || ''}
              onChange={(e) => setForm({ ...form, llmApiUrl: e.target.value })}
            />
          </div>
          <div>
            <label className="form-label">Model Name</label>
            <input
              className="input"
              value={form.llmModel || ''}
              onChange={(e) => setForm({ ...form, llmModel: e.target.value })}
            />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <label className="form-label">
              API Key {form.llmApiKeyConfigured ? '(Configured — leave masked to keep existing)' : '(Optional)'}
            </label>
            <input
              className="input"
              type="password"
              placeholder="sk-..."
              value={form.llmApiKey || ''}
              onChange={(e) => setForm({ ...form, llmApiKey: e.target.value })}
            />
          </div>
        </div>

        <div style={{ marginTop: 20, display: 'flex', justifyContent: 'flex-end' }}>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Save size={15} /> {saving ? 'Saving...' : 'Save Configuration'}
          </button>
        </div>
      </form>
    </div>
  );
}
