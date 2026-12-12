import React, { useState, useEffect } from 'react';
import { X } from 'lucide-react';

const DEFAULT_FORM = {
  fullName: '',
  email: '',
  phone: '+1-415-555-0192',
  companyName: '',
  companySize: 'MID_MARKET',
  region: 'NORTH_AMERICA',
  leadSource: 'ORGANIC_SEARCH',
  enquiryCategory: 'DEMO_REQUEST',
  callCount: 2,
  callDurationSeconds: 420,
  responseTimeHours: 3.5,
  messagesSent: 5,
  messagesReplied: 3,
  followUpCount: 2,
  unansweredFollowUps: 0,
  daysSinceLastFollowUp: 2,
  daysSinceLastActivity: 2,
  websiteVisits: 7,
  emailOpens: 4,
  emailClicks: 2,
  demoAttended: true,
  budgetFitScore: 0.78
};

export default function LeadFormModal({ open, initialLead, onClose, onSave }) {
  const [form, setForm] = useState(DEFAULT_FORM);
  const [saving, setSaving] = useState(false);
  const [err, setErr] = useState('');

  useEffect(() => {
    if (initialLead) {
      setForm({
        fullName: initialLead.fullName || '',
        email: initialLead.email || '',
        phone: initialLead.phone || '',
        companyName: initialLead.companyName || '',
        companySize: initialLead.companySize || 'MID_MARKET',
        region: initialLead.region || 'NORTH_AMERICA',
        leadSource: initialLead.leadSource || 'ORGANIC_SEARCH',
        enquiryCategory: initialLead.enquiryCategory || 'DEMO_REQUEST',
        callCount: initialLead.callCount ?? 0,
        callDurationSeconds: initialLead.callDurationSeconds ?? 0,
        responseTimeHours: initialLead.responseTimeHours ?? 4,
        messagesSent: initialLead.messagesSent ?? 0,
        messagesReplied: initialLead.messagesReplied ?? 0,
        followUpCount: initialLead.followUpCount ?? 0,
        unansweredFollowUps: initialLead.unansweredFollowUps ?? 0,
        daysSinceLastFollowUp: initialLead.daysSinceLastFollowUp ?? 0,
        daysSinceLastActivity: initialLead.daysSinceLastActivity ?? 0,
        websiteVisits: initialLead.websiteVisits ?? 0,
        emailOpens: initialLead.emailOpens ?? 0,
        emailClicks: initialLead.emailClicks ?? 0,
        demoAttended: Boolean(initialLead.demoAttended),
        budgetFitScore: initialLead.budgetFitScore ?? 0.5
      });
    } else {
      setForm(DEFAULT_FORM);
    }
    setErr('');
  }, [initialLead, open]);

  if (!open) return null;

  const update = (field, val) => setForm((prev) => ({ ...prev, [field]: val }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setErr('');
    try {
      await onSave({
        ...form,
        callCount: Number(form.callCount),
        callDurationSeconds: Number(form.callDurationSeconds),
        responseTimeHours: Number(form.responseTimeHours),
        messagesSent: Number(form.messagesSent),
        messagesReplied: Number(form.messagesReplied),
        followUpCount: Number(form.followUpCount),
        unansweredFollowUps: Number(form.unansweredFollowUps),
        daysSinceLastFollowUp: Number(form.daysSinceLastFollowUp),
        daysSinceLastActivity: Number(form.daysSinceLastActivity),
        websiteVisits: Number(form.websiteVisits),
        emailOpens: Number(form.emailOpens),
        emailClicks: Number(form.emailClicks),
        budgetFitScore: Number(form.budgetFitScore)
      });
      onClose();
    } catch (ex) {
      setErr(ex.message || 'Failed to save lead');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop">
      <div className="modal-panel">
        <div className="card-header" style={{ marginBottom: 18 }}>
          <div>
            <h2 className="card-title">{initialLead ? 'Edit Customer Lead' : 'Create & Score New Lead'}</h2>
            <p className="card-subtitle">Lead is automatically scored by the active calibrated Weka ML model.</p>
          </div>
          <button className="btn btn-secondary btn-sm" onClick={onClose}>
            <X size={16} />
          </button>
        </div>

        {err && <div className="alert-banner alert-error">{err}</div>}

        <form onSubmit={handleSubmit}>
          <div className="grid-2" style={{ gap: 14, marginBottom: 14 }}>
            <div>
              <label className="form-label">Full Name *</label>
              <input className="input" required value={form.fullName} onChange={(e) => update('fullName', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Work Email *</label>
              <input className="input" type="email" required value={form.email} onChange={(e) => update('email', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Company Name *</label>
              <input className="input" required value={form.companyName} onChange={(e) => update('companyName', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Phone</label>
              <input className="input" value={form.phone} onChange={(e) => update('phone', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Enquiry Category</label>
              <select className="select" value={form.enquiryCategory} onChange={(e) => update('enquiryCategory', e.target.value)}>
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
              <select className="select" value={form.companySize} onChange={(e) => update('companySize', e.target.value)}>
                <option value="STARTUP">Startup</option>
                <option value="SMB">SMB</option>
                <option value="MID_MARKET">Mid-Market</option>
                <option value="ENTERPRISE">Enterprise</option>
              </select>
            </div>
            <div>
              <label className="form-label">Lead Source</label>
              <select className="select" value={form.leadSource} onChange={(e) => update('leadSource', e.target.value)}>
                <option value="ORGANIC_SEARCH">Organic Search</option>
                <option value="PAID_ADS">Paid Ads</option>
                <option value="WEBINAR">Webinar</option>
                <option value="REFERRAL">Referral</option>
                <option value="OUTBOUND">Outbound</option>
                <option value="PARTNER">Partner</option>
              </select>
            </div>
            <div>
              <label className="form-label">Region</label>
              <select className="select" value={form.region} onChange={(e) => update('region', e.target.value)}>
                <option value="NORTH_AMERICA">North America</option>
                <option value="EUROPE">Europe</option>
                <option value="APAC">APAC</option>
                <option value="LATAM">LATAM</option>
                <option value="MEA">MEA</option>
              </select>
            </div>
          </div>

          <div className="grid-3" style={{ gap: 12, marginBottom: 14 }}>
            <div>
              <label className="form-label">Call Count</label>
              <input className="input" type="number" min="0" value={form.callCount} onChange={(e) => update('callCount', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Call Duration (sec)</label>
              <input className="input" type="number" min="0" step="1" value={form.callDurationSeconds} onChange={(e) => update('callDurationSeconds', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Response Time (hrs)</label>
              <input className="input" type="number" min="0" step="0.1" value={form.responseTimeHours} onChange={(e) => update('responseTimeHours', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Messages Sent</label>
              <input className="input" type="number" min="0" value={form.messagesSent} onChange={(e) => update('messagesSent', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Messages Replied</label>
              <input className="input" type="number" min="0" value={form.messagesReplied} onChange={(e) => update('messagesReplied', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Budget Fit (0-1)</label>
              <input className="input" type="number" min="0" max="1" step="0.05" value={form.budgetFitScore} onChange={(e) => update('budgetFitScore', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Follow-Ups</label>
              <input className="input" type="number" min="0" value={form.followUpCount} onChange={(e) => update('followUpCount', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Unanswered Follow-Ups</label>
              <input className="input" type="number" min="0" value={form.unansweredFollowUps} onChange={(e) => update('unansweredFollowUps', e.target.value)} />
            </div>
            <div>
              <label className="form-label">Days Since Activity</label>
              <input className="input" type="number" min="0" value={form.daysSinceLastActivity} onChange={(e) => update('daysSinceLastActivity', e.target.value)} />
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: 16 }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13.5, cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={form.demoAttended}
                onChange={(e) => update('demoAttended', e.target.checked)}
              />
              Product Demo Attended
            </label>

            <div style={{ display: 'flex', gap: 10 }}>
              <button type="button" className="btn btn-secondary" onClick={onClose}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Scoring & Saving...' : initialLead ? 'Update & Re-Score' : 'Create & Score Lead'}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
