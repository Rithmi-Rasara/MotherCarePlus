import React, { useEffect } from 'react';
import {
  Baby,
  HeartPulse,
  Stethoscope,
  ShieldCheck,
  AlertTriangle,
  Calendar,
  FileText,
  Sparkles,
  ArrowRight,
  CheckCircle2,
  Activity,
  Users,
  Bell,
  Lock,
  Smartphone,
  MapPin,
} from 'lucide-react';

export function LandingPage({ onSignIn, user, onEnterWorkspace }) {
  useEffect(() => {
    window.scrollTo(0, 0);
  }, []);

  const workflowStages = [
    {
      step: '01',
      title: 'Mother Registration',
      desc: '40-week gestation tracking, blood group, NIC & risk profiling from first antenatal visit.',
      icon: Users,
      color: 'var(--rose-600)',
      bg: 'var(--rose-50)',
    },
    {
      step: '02',
      title: 'PHM Field Allocation',
      desc: 'Assign Public Health Midwives by MOH ward for home visits & maternal checkups.',
      icon: HeartPulse,
      color: 'var(--emerald-600)',
      bg: 'var(--emerald-50)',
    },
    {
      step: '03',
      title: 'High-Risk Radar',
      desc: 'Real-time triage for preeclampsia, gestational hypertension & critical cases.',
      icon: AlertTriangle,
      color: '#dc2626',
      bg: '#fef2f2',
    },
    {
      step: '04',
      title: 'Clinical Consultations',
      desc: 'Obstetrician appointment scheduling, digital diagnosis & 1-click prescription pads.',
      icon: Stethoscope,
      color: 'var(--indigo-600)',
      bg: 'var(--indigo-50)',
    },
    {
      step: '05',
      title: 'Vitals & Baby Growth',
      desc: 'Track maternal BP, glucose, weight, vaccinations & fetal ultrasound milestones.',
      icon: Baby,
      color: 'var(--sky-600)',
      bg: 'var(--sky-50)',
    },
    {
      step: '06',
      title: 'Mobile & Broadcasts',
      desc: 'Instant clinic alerts, nutrition guides & prenatal yoga plans synced to mothers.',
      icon: Bell,
      color: 'var(--amber-600)',
      bg: 'var(--amber-50)',
    },
  ];

  const portals = [
    {
      role: 'Hospital Administrator',
      badge: 'Core Operations',
      desc: 'Manage registered mothers, assign PHM midwives, approve clinical appointments, oversee high-risk radar, and publish patient education.',
      icon: ShieldCheck,
      accent: 'var(--rose-600)',
      bg: 'var(--rose-50)',
      features: ['National Maternal Registry', 'Midwife Ward Allocation', 'CMS & Broadcast Alerts'],
    },
    {
      role: 'Consultant Obstetrician',
      badge: 'Clinical Workflow',
      desc: 'Review daily appointments, inspect 40-week patient dossiers, log antenatal vitals, and issue digital prescriptions in one click.',
      icon: Stethoscope,
      accent: 'var(--indigo-600)',
      bg: 'var(--indigo-50)',
      features: ['40-Week Clinical Dossier', '1-Click Rx Prescriptions', 'High-Risk Triage Alerts'],
    },
    {
      role: 'PHM Field & Mobile App',
      badge: 'Mother & Midwife Sync',
      desc: 'Public Health Midwives and expectant mothers stay connected with clinic reminders, vaccination schedules, and baby size milestones.',
      icon: Smartphone,
      accent: 'var(--emerald-600)',
      bg: 'var(--emerald-50)',
      features: ['Antenatal Vitals Sync', 'TT Vaccination Tracking', 'Nutrition & Yoga Guides'],
    },
  ];

  return (
    <div style={{ minHeight: '100vh', background: '#f8fafc', color: 'var(--slate-900)', overflowX: 'clip' }}>
      {/* Sticky Glassmorphic Navbar */}
      <header
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 100,
          background: 'rgba(255, 255, 255, 0.92)',
          backdropFilter: 'blur(16px)',
          WebkitBackdropFilter: 'blur(16px)',
          borderBottom: '1px solid var(--slate-200)',
          boxShadow: '0 4px 20px rgba(15, 23, 42, 0.05)',
        }}
      >
        <div
          style={{
            maxWidth: 1200,
            margin: '0 auto',
            padding: '0.85rem 1.5rem',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: '1rem',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.7rem' }}>
            <div
              style={{
                width: 40,
                height: 40,
                borderRadius: 'var(--radius-md)',
                background: 'var(--grad-rose)',
                color: '#fff',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                boxShadow: 'var(--shadow-rose)',
              }}
            >
              <Baby size={22} />
            </div>
            <div>
              <div style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '1.2rem', lineHeight: 1.1 }}>
                Mother<span style={{ color: 'var(--rose-600)' }}>Care+</span>
              </div>
              <div style={{ fontSize: '0.7rem', color: 'var(--slate-500)', fontWeight: 600 }}>
                Maternity Healthcare Suite
              </div>
            </div>
          </div>

          <nav style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', flexWrap: 'wrap' }}>
            <a href="#workflow" style={{ fontSize: '0.86rem', fontWeight: 600, color: 'var(--slate-600)', textDecoration: 'none' }}>
              Clinical Workflow
            </a>
            <a href="#portals" style={{ fontSize: '0.86rem', fontWeight: 600, color: 'var(--slate-600)', textDecoration: 'none' }}>
              Role Portals
            </a>
            {user ? (
              <button className="btn-primary btn-sm" onClick={onEnterWorkspace}>
                Enter Workspace <ArrowRight size={15} />
              </button>
            ) : (
              <button className="btn-primary btn-sm" onClick={onSignIn}>
                Sign In to Portal <ArrowRight size={15} />
              </button>
            )}
          </nav>
        </div>
      </header>

      {/* Hero Section */}
      <section
        style={{
          position: 'relative',
          padding: '4.5rem 1.5rem 4rem',
          background: 'radial-gradient(circle at 15% 20%, #f4ecfb 0%, #eef2ff 45%, #f8fafc 100%)',
          overflow: 'hidden',
        }}
      >
        <div
          style={{
            maxWidth: 1200,
            margin: '0 auto',
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
            gap: '3rem',
            alignItems: 'center',
          }}
        >
          {/* Left Hero Copy */}
          <div>
            <div
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '0.45rem',
                padding: '0.4rem 0.9rem',
                borderRadius: 'var(--radius-full)',
                background: 'var(--white)',
                border: '1px solid var(--rose-200)',
                color: 'var(--rose-600)',
                fontSize: '0.75rem',
                fontWeight: 800,
                letterSpacing: '0.04em',
                textTransform: 'uppercase',
                marginBottom: '1.25rem',
                boxShadow: 'var(--shadow-xs)',
              }}
            >
              <Sparkles size={14} /> National Maternal Health Operating System
            </div>

            <h1
              style={{
                fontFamily: 'var(--font-display)',
                fontSize: 'clamp(2.2rem, 4.5vw, 3.4rem)',
                fontWeight: 900,
                lineHeight: 1.08,
                letterSpacing: '-0.03em',
                color: 'var(--slate-900)',
                marginBottom: '1.25rem',
              }}
            >
              Safer Pregnancies Through{' '}
              <span
                style={{
                  background: 'var(--grad-sunset)',
                  WebkitBackgroundClip: 'text',
                  WebkitTextFillColor: 'transparent',
                }}
              >
                Connected Clinical Care
              </span>
            </h1>

            <p style={{ fontSize: '1.05rem', color: 'var(--slate-600)', lineHeight: 1.7, marginBottom: '2rem', maxWidth: 560 }}>
              Unify obstetricians, public health midwives, and expectant mothers on one real-time platform—from 40-week antenatal tracking and high-risk preeclampsia triage to digital prescriptions.
            </p>

            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.9rem', marginBottom: '2.25rem' }}>
              <button
                className="btn-primary"
                style={{ padding: '0.9rem 1.6rem', fontSize: '0.95rem' }}
                onClick={user ? onEnterWorkspace : onSignIn}
              >
                {user ? `Enter Workspace (${user.role})` : 'Launch MotherCare+ Portal'}
                <ArrowRight size={17} />
              </button>
              <a
                href="#workflow"
                className="btn-secondary"
                style={{ padding: '0.9rem 1.4rem', fontSize: '0.95rem', textDecoration: 'none' }}
              >
                Explore Care Workflow
              </a>
            </div>

            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1.25rem', fontSize: '0.82rem', color: 'var(--slate-600)', fontWeight: 600 }}>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
                <CheckCircle2 size={15} color="var(--emerald-500)" /> 40-Week Milestone Charts
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
                <CheckCircle2 size={15} color="var(--emerald-500)" /> High-Risk Radar Triage
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
                <CheckCircle2 size={15} color="var(--emerald-500)" /> PHM Ward Coordination
              </span>
            </div>
          </div>

          {/* Right Live Clinical Preview Card */}
          <div
            style={{
              background: 'rgba(255, 255, 255, 0.92)',
              backdropFilter: 'blur(20px)',
              borderRadius: 'var(--radius-xl)',
              border: '1px solid rgba(255,255,255,0.9)',
              boxShadow: 'var(--shadow-xl), 0 0 60px rgba(168, 85, 247, 0.14)',
              padding: '1.75rem',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.25rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
                <span style={{ width: 9, height: 9, borderRadius: '50%', background: 'var(--emerald-500)', animation: 'pulseGreen 2s infinite' }} />
                <span style={{ fontSize: '0.78rem', fontWeight: 800, color: 'var(--slate-700)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                  Live Maternal Telemetry
                </span>
              </div>
              <span className="badge-pill active">Week 32 · Active</span>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.85rem', marginBottom: '1.15rem' }}>
              <div style={{ padding: '1rem', borderRadius: 'var(--radius-md)', background: 'var(--rose-50)', border: '1px solid var(--rose-100)' }}>
                <div style={{ fontSize: '0.72rem', fontWeight: 700, color: 'var(--rose-600)' }}>Antenatal Vitals</div>
                <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--slate-900)', marginTop: 2 }}>120/80 mmHg</div>
                <div style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Fetal HR: 142 bpm</div>
              </div>
              <div style={{ padding: '1rem', borderRadius: 'var(--radius-md)', background: 'var(--indigo-50)', border: '1px solid var(--indigo-100)' }}>
                <div style={{ fontSize: '0.72rem', fontWeight: 700, color: 'var(--indigo-600)' }}>Baby Growth</div>
                <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--slate-900)', marginTop: 2 }}>1,700 g 🥥</div>
                <div style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>42.4 cm · On Track</div>
              </div>
            </div>

            <div style={{ padding: '0.9rem 1rem', borderRadius: 'var(--radius-md)', background: 'var(--slate-50)', border: '1px solid var(--slate-200)', display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.75rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.7rem' }}>
                <AlertTriangle size={18} color="#dc2626" />
                <div>
                  <div style={{ fontSize: '0.82rem', fontWeight: 700, color: 'var(--slate-900)' }}>High-Risk Triage Radar</div>
                  <div style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Instant PHM & Obstetrician escalation</div>
                </div>
              </div>
              <span className="badge-pill high-risk">2 Monitored</span>
            </div>
          </div>
        </div>
      </section>

      {/* Live Clinical Strip */}
      <div
        style={{
          background: 'var(--slate-900)',
          color: '#fff',
          padding: '0.85rem 1.5rem',
          borderTop: '1px solid var(--slate-800)',
          borderBottom: '1px solid var(--slate-800)',
        }}
      >
        <div
          style={{
            maxWidth: 1200,
            margin: '0 auto',
            display: 'flex',
            flexWrap: 'wrap',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: '1rem',
            fontSize: '0.8rem',
            color: 'var(--slate-300)',
          }}
        >
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700, color: '#fff' }}>
            <Activity size={15} color="#c084fc" /> CLINICAL NETWORK STATUS
          </span>
          <span><MapPin size={13} style={{ display: 'inline', marginRight: 4 }} />Colombo · Kandy · Galle · Negombo MOH Wards</span>
          <span><ShieldCheck size={13} style={{ display: 'inline', marginRight: 4, color: '#10b981' }} />SLMC & MOH Guideline Aligned</span>
          <span><Lock size={13} style={{ display: 'inline', marginRight: 4, color: '#c084fc' }} />Role-Based Clinical Access</span>
        </div>
      </div>

      {/* 6-Stage Clinical Workflow */}
      <section id="workflow" style={{ padding: '4.5rem 1.5rem', maxWidth: 1200, margin: '0 auto' }}>
        <div style={{ textAlign: 'center', maxWidth: 660, margin: '0 auto 3rem' }}>
          <span className="badge-pill active" style={{ marginBottom: '0.75rem' }}>End-to-End Maternal Care</span>
          <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '2.1rem', fontWeight: 800, color: 'var(--slate-900)', marginBottom: '0.65rem' }}>
            Complete Antenatal & Clinical Workflow
          </h2>
          <p style={{ color: 'var(--slate-500)', fontSize: '0.98rem' }}>
            Every stage from initial registration to delivery readiness is tracked with clinical precision.
          </p>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(290px, 1fr))', gap: '1.35rem' }}>
          {workflowStages.map((st) => {
            const Icon = st.icon;
            return (
              <div key={st.step} className="card-modern" style={{ padding: '1.6rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
                  <div style={{ width: 44, height: 44, borderRadius: 'var(--radius-md)', background: st.bg, color: st.color, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    <Icon size={22} />
                  </div>
                  <span style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '0.85rem', color: 'var(--slate-300)' }}>
                    STAGE {st.step}
                  </span>
                </div>
                <h3 style={{ fontSize: '1.1rem', fontWeight: 800, color: 'var(--slate-900)', marginBottom: '0.45rem' }}>
                  {st.title}
                </h3>
                <p style={{ fontSize: '0.88rem', color: 'var(--slate-600)', lineHeight: 1.6 }}>
                  {st.desc}
                </p>
              </div>
            );
          })}
        </div>
      </section>

      {/* Role Portals Showcase */}
      <section id="portals" style={{ padding: '4rem 1.5rem 5rem', background: 'var(--white)', borderTop: '1px solid var(--slate-200)' }}>
        <div style={{ maxWidth: 1200, margin: '0 auto' }}>
          <div style={{ textAlign: 'center', maxWidth: 660, margin: '0 auto 3rem' }}>
            <span className="badge-pill completed" style={{ marginBottom: '0.75rem' }}>Dedicated Workspaces</span>
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '2.1rem', fontWeight: 800, color: 'var(--slate-900)', marginBottom: '0.65rem' }}>
              Tailored Portals for Every Care Team Member
            </h2>
            <p style={{ color: 'var(--slate-500)', fontSize: '0.98rem' }}>
              Role-aware dashboards, search, and clinical tools designed for speed and clarity.
            </p>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.5rem' }}>
            {portals.map((p) => {
              const Icon = p.icon;
              return (
                <div
                  key={p.role}
                  style={{
                    background: 'var(--slate-50)',
                    border: '1px solid var(--slate-200)',
                    borderRadius: 'var(--radius-xl)',
                    padding: '1.85rem',
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'space-between',
                  }}
                >
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
                      <div style={{ width: 46, height: 46, borderRadius: 'var(--radius-md)', background: p.bg, color: p.accent, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                        <Icon size={22} />
                      </div>
                      <span className="badge-pill active">{p.badge}</span>
                    </div>
                    <h3 style={{ fontSize: '1.2rem', fontWeight: 800, color: 'var(--slate-900)', marginBottom: '0.5rem' }}>
                      {p.role}
                    </h3>
                    <p style={{ fontSize: '0.88rem', color: 'var(--slate-600)', lineHeight: 1.6, marginBottom: '1.25rem' }}>
                      {p.desc}
                    </p>
                  </div>

                  <div style={{ borderTop: '1px solid var(--slate-200)', paddingTop: '1rem', display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
                    {p.features.map((f) => (
                      <div key={f} style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontSize: '0.82rem', fontWeight: 600, color: 'var(--slate-700)' }}>
                        <CheckCircle2 size={14} color="var(--emerald-500)" /> {f}
                      </div>
                    ))}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Pre-Footer CTA Banner (Ex-style Dark Gradient) */}
      <section
        style={{
          padding: '4.5rem 1.5rem',
          background: 'linear-gradient(135deg, #1e1b4b 0%, #0f172a 55%, #3b0764 100%)',
          color: '#fff',
          textAlign: 'center',
        }}
      >
        <div style={{ maxWidth: 720, margin: '0 auto' }}>
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '0.45rem',
              padding: '0.35rem 0.85rem',
              borderRadius: 'var(--radius-full)',
              background: 'rgba(255,255,255,0.1)',
              border: '1px solid rgba(255,255,255,0.15)',
              fontSize: '0.72rem',
              fontWeight: 700,
              letterSpacing: '0.06em',
              marginBottom: '1.25rem',
            }}
          >
            <Sparkles size={13} color="#c084fc" /> MOTHERCARE+ CLINICAL PLATFORM
          </div>
          <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 'clamp(1.8rem, 3.5vw, 2.6rem)', fontWeight: 900, marginBottom: '1rem' }}>
            Ready to Transform Maternal Healthcare?
          </h2>
          <p style={{ color: 'var(--slate-300)', fontSize: '1rem', lineHeight: 1.7, marginBottom: '2rem' }}>
            Sign in as an Administrator or Consultant Doctor to manage antenatal dossiers, high-risk alerts, and clinic schedules.
          </p>
          <button
            onClick={user ? onEnterWorkspace : onSignIn}
            style={{
              padding: '0.95rem 2rem',
              borderRadius: 'var(--radius-md)',
              background: '#fff',
              color: 'var(--slate-900)',
              border: 'none',
              fontWeight: 800,
              fontSize: '0.95rem',
              cursor: 'pointer',
              display: 'inline-flex',
              alignItems: 'center',
              gap: '0.5rem',
              boxShadow: 'var(--shadow-xl)',
            }}
          >
            {user ? `Enter Workspace (${user.role})` : 'Launch MotherCare+ Portal'}
            <ArrowRight size={17} />
          </button>
        </div>
      </section>

      {/* Footer */}
      <footer style={{ background: '#020617', color: 'var(--slate-400)', padding: '2rem 1.5rem', fontSize: '0.82rem' }}>
        <div style={{ maxWidth: 1200, margin: '0 auto', display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#fff', fontWeight: 700 }}>
            <Baby size={18} color="#c084fc" /> MotherCare+ Maternity Suite
          </div>
          <div>© {new Date().getFullYear()} MotherCare+ Healthcare Platform · Sri Lanka Maternal Care</div>
        </div>
      </footer>
    </div>
  );
}
