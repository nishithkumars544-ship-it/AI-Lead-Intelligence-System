const BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  });

  if (res.status === 204) {
    return null;
  }

  const text = await res.text();
  const data = text ? JSON.parse(text) : null;

  if (!res.ok) {
    const message = data?.message || `Request failed with status ${res.status}`;
    throw new Error(message);
  }
  return data;
}

export const api = {
  // Dashboard & Analytics
  getDashboard: () => request('/analytics/dashboard'),
  getDetailedAnalytics: () => request('/analytics/detailed'),

  // Leads
  getLeads: (params = {}) => {
    const qs = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') qs.append(k, v);
    });
    return request(`/leads?${qs.toString()}`);
  },
  getLead: (id) => request(`/leads/${id}`),
  createLead: (payload) => request('/leads', { method: 'POST', body: JSON.stringify(payload) }),
  updateLead: (id, payload) => request(`/leads/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteLead: (id) => request(`/leads/${id}`, { method: 'DELETE' }),
  scoreLead: (id, modelType) => request(`/leads/${id}/score${modelType ? `?modelType=${modelType}` : ''}`, { method: 'POST' }),
  scoreAllLeads: () => request('/leads/score-all', { method: 'POST' }),
  getLeadActivities: (id) => request(`/leads/${id}/activities`),
  addLeadActivity: (id, payload) => request(`/leads/${id}/activities`, { method: 'POST', body: JSON.stringify(payload) }),
  simulateInactivity: (id, inactiveDays = 21, unansweredFollowUps = 3) =>
    request(`/leads/${id}/simulate-inactivity?inactiveDays=${inactiveDays}&unansweredFollowUps=${unansweredFollowUps}`, { method: 'POST' }),

  // Predictions
  simulatePrediction: (payload) => request('/predictions/simulate', { method: 'POST', body: JSON.stringify(payload) }),

  // Dormant & Campaigns
  getDormantLeads: (page = 0, size = 15) => request(`/dormant?page=${page}&size=${size}`),
  detectDormant: () => request('/dormant/detect', { method: 'POST' }),
  getCampaigns: (status = '', page = 0, size = 12) => {
    const qs = new URLSearchParams({ page, size });
    if (status) qs.append('status', status);
    return request(`/campaigns?${qs.toString()}`);
  },
  getLeadCampaigns: (leadId) => request(`/campaigns/lead/${leadId}`),
  generateCampaign: (leadId) => request(`/campaigns/generate/${leadId}`, { method: 'POST' }),
  updateCampaignStatus: (id, status) => request(`/campaigns/${id}/status?status=${status}`, { method: 'PATCH' }),

  // Models
  getModelComparison: () => request('/models/comparison'),
  getModelHistory: () => request('/models/history'),
  trainModels: (trees = 80, maxDepth = 12, rescoreLeads = true) =>
    request(`/models/train?trees=${trees}&maxDepth=${maxDepth}&rescoreLeads=${rescoreLeads}`, { method: 'POST' }),

  // Settings
  getSettings: () => request('/settings'),
  updateSettings: (payload) => request('/settings', { method: 'PUT', body: JSON.stringify(payload) })
};
