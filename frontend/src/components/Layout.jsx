import React, { useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import {
  LayoutDashboard, Users, BrainCircuit, UserX, MailCheck,
  BarChart3, LineChart, Settings, Sparkles, Menu, X, ShieldCheck
} from 'lucide-react';

const NAV_ITEMS = [
  { section: 'Intelligence Hub' },
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/leads', label: 'All Leads', icon: Users },
  { to: '/predict', label: 'AI Prediction', icon: BrainCircuit },
  { section: 'Retention & Outreach' },
  { to: '/dormant', label: 'Dormant Customers', icon: UserX },
  { to: '/campaigns', label: 'Reactivation Campaigns', icon: MailCheck },
  { section: 'MLOps & Strategy' },
  { to: '/models', label: 'Model Performance', icon: BarChart3 },
  { to: '/analytics', label: 'Analytics', icon: LineChart },
  { to: '/settings', label: 'Settings', icon: Settings }
];

const PAGE_TITLES = {
  '/': 'Executive Intelligence Dashboard',
  '/leads': 'Lead Directory & Scoring',
  '/predict': 'AI Conversion Simulator & Explainability',
  '/dormant': 'Dormant & Disengaged Customer Radar',
  '/campaigns': 'Personalized Reactivation Campaigns',
  '/models': 'ML Model Performance, Calibration & Audit',
  '/analytics': 'Funnel & Behavioral Analytics',
  '/settings': 'System Thresholds & LLM Configuration'
};

export default function Layout({ children }) {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const location = useLocation();
  const title = location.pathname.startsWith('/leads/')
    ? 'Lead Intelligence Profile'
    : (PAGE_TITLES[location.pathname] || 'LeadPulse AI');

  return (
    <div className="app-shell">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-icon">
            <Sparkles size={20} />
          </div>
          <div>
            <div className="brand-title">LeadPulse AI</div>
            <div className="brand-subtitle">Java ML Intelligence</div>
          </div>
        </div>

        <nav className="sidebar-nav">
          {NAV_ITEMS.map((item, idx) => {
            if (item.section) {
              return (
                <div key={idx} className="nav-section-label">
                  {item.section}
                </div>
              );
            }
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.to === '/'}
                onClick={() => setSidebarOpen(false)}
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={17} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, color: '#38bdf8', fontWeight: 600 }}>
            <ShieldCheck size={15} />
            <span>Weka ML Engine Active</span>
          </div>
          <div style={{ fontSize: 11, color: '#64748b', marginTop: 4 }}>
            Leak-Free Split • Platt Calibrated
          </div>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <button
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen((v) => !v)}
              aria-label="Toggle Menu"
            >
              {sidebarOpen ? <X size={18} /> : <Menu size={18} />}
            </button>
            <div>
              <h1 style={{ fontSize: 16, fontWeight: 700, margin: 0 }}>{title}</h1>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <span className="badge badge-blue">Java 17 + Weka</span>
            <a
              href="http://localhost:8080/swagger-ui.html"
              target="_blank"
              rel="noreferrer"
              className="btn btn-secondary btn-sm"
            >
              API Docs
            </a>
          </div>
        </header>

        <main className="page-container">{children}</main>
      </div>
    </div>
  );
}
