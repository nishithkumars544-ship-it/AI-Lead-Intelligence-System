import React, { useEffect, useState } from 'react';
import { RefreshCw, ShieldCheck, CheckCircle2, Cpu } from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, Legend,
  LineChart, Line
} from 'recharts';
import { api } from '../api/client';
import { LoadingState, ErrorBanner, CHART_TOOLTIP_STYLE } from '../components/UiPrimitives';

export default function ModelsPage() {
  const [models, setModels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [training, setTraining] = useState(false);
  const [trees, setTrees] = useState(80);
  const [maxDepth, setMaxDepth] = useState(12);
  const [banner, setBanner] = useState('');
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.getModelComparison();
      setModels(res);
    } catch (e) {
      setError(e.message || 'Failed to load model metrics');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleRetrain = async () => {
    setTraining(true);
    setBanner('');
    setError('');
    try {
      const res = await api.trainModels(trees, maxDepth, true);
      setModels(res);
      setBanner('Retrained Logistic Regression & Random Forest on stratified leak-free splits, recalibrated via Platt scaling, and re-scored all leads.');
    } catch (e) {
      setError(e.message || 'Training failed');
    } finally {
      setTraining(false);
    }
  };

  if (loading) return <LoadingState message="Loading Weka model evaluation reports..." />;
  if (error) return <ErrorBanner error={error} onRetry={load} />;

  const rf = models.find((m) => m.modelType === 'RANDOM_FOREST') || models[0];
  const lr = models.find((m) => m.modelType === 'LOGISTIC_REGRESSION') || models[1];

  const comparisonData = models.map((m) => ({
    name: m.modelType === 'RANDOM_FOREST' ? 'Random Forest' : 'Logistic Regression',
    Precision: Math.round((m.precisionScore || 0) * 1000) / 10,
    Recall: Math.round((m.recallScore || 0) * 1000) / 10,
    F1: Math.round((m.f1Score || 0) * 1000) / 10,
    'ROC-AUC': Math.round((m.rocAuc || 0) * 1000) / 10,
    Accuracy: Math.round((m.accuracy || 0) * 1000) / 10
  }));

  // Merge calibration bins from both models
  const calibrationData = (rf?.calibrationBins || []).map((bin, idx) => ({
    bin: bin.bin,
    ideal: Math.round((bin.midpoint || 0) * 1000) / 10,
    rfActual: bin.actualRate != null ? Math.round(bin.actualRate * 1000) / 10 : null,
    lrActual: lr?.calibrationBins?.[idx]?.actualRate != null
      ? Math.round(lr.calibrationBins[idx].actualRate * 1000) / 10 : null
  }));

  const featureImpData = (rf?.featureImportance || []).map((f) => ({
    feature: f.feature,
    score: f.normalizedScore ?? Math.round((f.importance || 0) * 1000) / 10
  }));

  const audit = rf?.leakageAudit || {};

  return (
    <div>
      {/* Retrain Controls */}
      <div className="card" style={{ marginBottom: 18, display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 14 }}>
        <div>
          <h2 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Cpu size={18} color="#38bdf8" /> Weka ML Training &amp; Benchmark Console
          </h2>
          <p className="card-subtitle">
            Dataset: {rf?.datasetSize?.toLocaleString() || 0} records • Split: {rf?.trainSize} Train / {rf?.validationSize} Val / {rf?.testSize} Test
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <label style={{ fontSize: 12, color: 'var(--text-secondary)' }}>Trees:</label>
            <input className="input" style={{ width: 76 }} type="number" min="20" max="200" value={trees} onChange={(e) => setTrees(Number(e.target.value))} />
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <label style={{ fontSize: 12, color: 'var(--text-secondary)' }}>Max Depth:</label>
            <input className="input" style={{ width: 70 }} type="number" min="4" max="25" value={maxDepth} onChange={(e) => setMaxDepth(Number(e.target.value))} />
          </div>
          <button className="btn btn-primary" disabled={training} onClick={handleRetrain}>
            <RefreshCw size={15} /> {training ? 'Training & Calibrating...' : 'Retrain & Evaluate'}
          </button>
        </div>
      </div>

      {banner && (
        <div className="alert-banner alert-info">
          <CheckCircle2 size={17} />
          <span>{banner}</span>
        </div>
      )}

      {/* Metrics Table */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div className="card-header">
          <div>
            <h3 className="card-title">Holdout Test Evaluation Metrics</h3>
            <p className="card-subtitle">Evaluated on untouched 15% stratified test split after validation Platt calibration</p>
          </div>
        </div>
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Model</th>
                <th>Precision</th>
                <th>Recall</th>
                <th>F1-Score</th>
                <th>ROC-AUC</th>
                <th>Accuracy</th>
                <th>Brier Score</th>
                <th>ECE</th>
                <th>Train Time</th>
              </tr>
            </thead>
            <tbody>
              {models.map((m) => (
                <tr key={m.modelType}>
                  <td style={{ fontWeight: 700 }}>
                    {m.modelType === 'RANDOM_FOREST' ? 'Random Forest' : 'Logistic Regression'}
                    {m.activeModel && <span className="badge badge-emerald" style={{ marginLeft: 8 }}>Active</span>}
                  </td>
                  <td>{(m.precisionScore * 100).toFixed(2)}%</td>
                  <td>{(m.recallScore * 100).toFixed(2)}%</td>
                  <td>{(m.f1Score * 100).toFixed(2)}%</td>
                  <td><strong style={{ color: '#38bdf8' }}>{m.rocAuc.toFixed(4)}</strong></td>
                  <td>{(m.accuracy * 100).toFixed(2)}%</td>
                  <td>{m.brierScore.toFixed(4)}</td>
                  <td>{m.expectedCalibrationError.toFixed(4)}</td>
                  <td>{m.trainingDurationMs} ms</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Charts: Metrics Comparison & Calibration Curve */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Classification Performance Comparison (%)</h3>
              <p className="card-subtitle">Random Forest vs Logistic Regression</p>
            </div>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={comparisonData}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="name" stroke="#94a3b8" fontSize={12} />
                <YAxis domain={[0, 100]} stroke="#94a3b8" fontSize={12} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
                <Bar dataKey="Precision" fill="#38bdf8" radius={[4, 4, 0, 0]} />
                <Bar dataKey="Recall" fill="#818cf8" radius={[4, 4, 0, 0]} />
                <Bar dataKey="F1" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="ROC-AUC" fill="#f59e0b" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Probability Calibration Curve (Reliability Diagram)</h3>
              <p className="card-subtitle">Predicted bin probability vs observed conversion rate (%)</p>
            </div>
          </div>
          <div style={{ height: 280 }}>
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={calibrationData}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis dataKey="bin" stroke="#94a3b8" fontSize={11} />
                <YAxis domain={[0, 100]} stroke="#94a3b8" fontSize={12} unit="%" />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Legend />
                <Line type="monotone" dataKey="ideal" name="Ideal Diagonal" stroke="#64748b" strokeDasharray="5 5" dot={false} />
                <Line type="monotone" dataKey="rfActual" name="Random Forest" stroke="#38bdf8" strokeWidth={2.5} connectNulls />
                <Line type="monotone" dataKey="lrActual" name="Logistic Regression" stroke="#10b981" strokeWidth={2.5} connectNulls />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Feature Importance + Confusion Matrices + Leakage Audit */}
      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Global Feature Importance (Permutation AUC Drop)</h3>
              <p className="card-subtitle">Top drivers measured on validation split</p>
            </div>
          </div>
          <div style={{ height: 290 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={featureImpData} layout="vertical" margin={{ left: 30, right: 20 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.12)" />
                <XAxis type="number" stroke="#94a3b8" fontSize={11} />
                <YAxis type="category" dataKey="feature" stroke="#cbd5e1" fontSize={11} width={145} />
                <Tooltip contentStyle={CHART_TOOLTIP_STYLE} />
                <Bar dataKey="score" name="Relative Importance" fill="#3b82f6" radius={[0, 5, 5, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <ShieldCheck size={17} color="#10b981" /> Confusion Matrices &amp; Leakage Prevention Audit
              </h3>
              <p className="card-subtitle">Class imbalance handling &amp; strict data isolation verification</p>
            </div>
          </div>

          <div className="grid-2" style={{ gap: 12, marginBottom: 16 }}>
            {models.map((m) => (
              <div key={m.modelType} style={{ padding: 12, borderRadius: 10, background: 'rgba(10, 18, 36, 0.85)', border: '1px solid var(--border-subtle)' }}>
                <div style={{ fontWeight: 600, fontSize: 13, marginBottom: 8 }}>
                  {m.modelType === 'RANDOM_FOREST' ? 'Random Forest' : 'Logistic Regression'}
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 6, fontSize: 12 }}>
                  <div style={{ padding: 8, background: 'rgba(16,185,129,0.12)', borderRadius: 6 }}>TP: <strong>{m.truePositives}</strong></div>
                  <div style={{ padding: 8, background: 'rgba(244,63,94,0.12)', borderRadius: 6 }}>FP: <strong>{m.falsePositives}</strong></div>
                  <div style={{ padding: 8, background: 'rgba(245,158,11,0.12)', borderRadius: 6 }}>FN: <strong>{m.falseNegatives}</strong></div>
                  <div style={{ padding: 8, background: 'rgba(59,130,246,0.12)', borderRadius: 6 }}>TN: <strong>{m.trueNegatives}</strong></div>
                </div>
              </div>
            ))}
          </div>

          <div style={{ fontSize: 12.5, display: 'flex', flexDirection: 'column', gap: 7, color: '#cbd5e1' }}>
            <div>• Split Before Imputation &amp; Scaling: <strong style={{ color: '#34d399' }}>{String(audit.splitBeforeImputationAndScaling)}</strong></div>
            <div>• Class Balancing Applied Only To Train: <strong style={{ color: '#34d399' }}>{String(audit.classBalancingAppliedOnlyToTrain)}</strong></div>
            <div>• Platt Calibration Fitted Only On Validation: <strong style={{ color: '#34d399' }}>{String(audit.calibrationFittedOnlyOnValidation)}</strong></div>
            <div>
              • Positive Rate Balancing (Train):{' '}
              <strong>{((rf?.positiveRateBefore || 0) * 100).toFixed(1)}%</strong> raw →{' '}
              <strong style={{ color: '#38bdf8' }}>{((rf?.positiveRateAfterBalancing || 0) * 100).toFixed(1)}%</strong> balanced
            </div>
            <div style={{ color: 'var(--text-secondary)' }}>
              • Excluded Post-Outcome Columns: {(audit.excludedPostOutcomeFields || []).join(', ')}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
