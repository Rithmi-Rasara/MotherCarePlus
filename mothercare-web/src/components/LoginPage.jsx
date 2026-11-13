import React, { useState, useEffect } from 'react';
import {
  Baby,
  Eye,
  EyeOff,
  Mail,
  Lock,
  ArrowRight,
  ArrowLeft,
  Sparkles,
  ShieldCheck,
  Stethoscope,
  Activity,
  Radio,
  CheckCircle2,
  HeartPulse,
  RefreshCw,
} from 'lucide-react';
import { api } from '../api';
import { useToast } from './Toast';
import { isValidEmail, isValidPhone } from '../utils/validation';

function LoginVisualPanel() {
  const streams = [
    {
      id: 'TRIAGE-RADAR-02',
      stage: 'High-Risk Surveillance',
      title: 'Gestational BP 142/92 flagged for Fatima Razik (Week 32)',
      location: 'Kandy Antenatal Clinic #2',
      metrics: 'PHM Sunethra notified • Obstetric review scheduled 09:30 AM',
      status: 'MONITORED',
      accent: '#f43f5e',
    },
    {
      id: 'SCAN-ANOMALY-26',
      stage: 'Sonography Milestone',
      title: '26-Week fetal growth & cardiac anatomy verified normal',
      location: 'Colombo 07 Maternity Ward',
      metrics: 'Est. Weight 900g • Fetal HR 142 bpm • Glucose 92 mg/dL',
      status: 'OPTIMAL',
      accent: '#10b981',
    },
    {
      id: 'IMMUNIZATION-TT2',
      stage: 'PHM Field Clinic',
      title: 'Tetanus Toxoid booster clinic alerts dispatched to 48 mothers',
      location: 'Dehiwala - Mount Lavinia MOH',
      metrics: '100% Digital Dossier Sync • SMS & Mobile Push Confirmed',
      status: 'DISPATCHED',
      accent: '#a855f7',
    },
    {
      id: 'RX-DIGITAL-09',
      stage: 'Clinical Prescription',
      title: 'Antenatal Iron, Folic Acid & Calcium Rx issued by Dr. Nimal',
      location: 'MotherCare+ Outpatient Suite',
      metrics: 'SLMC #48291 Verified • Instant Mother App Delivery',
      status: 'VERIFIED',
      accent: '#6366f1',
    },
  ];

  const [activeIdx, setActiveIdx] = useState(0);
  const [paused, setPaused] = useState(false);

  useEffect(() => {
    if (paused) return;
    const id = setInterval(() => {
      setActiveIdx((i) => (i + 1) % streams.length);
    }, 3800);
    return () => clearInterval(id);
  }, [paused, streams.length]);

  const current = streams[activeIdx];

  return (
    <div
      className="login-visual-panel"
      onMouseEnter={() => setPaused(true)}
      onMouseLeave={() => setPaused(false)}
      style={{
        flex: '1 1 50%',
        minHeight: '100vh',
        background: 'linear-gradient(145deg, #0f172a 0%, #2e1065 52%, #1e1b4b 100%)',
        color: '#fff',
        padding: '2.75rem 3rem',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        position: 'relative',
        overflow: 'hidden',
      }}
    >
      {/* Ambient Glow Orbs */}
      <div style={{ position: 'absolute', top: -100, right: -100, width: 360, height: 360, borderRadius: '50%', background: 'rgba(168, 85, 247, 0.22)', filter: 'blur(70px)', pointerEvents: 'none' }} />
      <div style={{ position: 'absolute', bottom: -100, left: -80, width: 340, height: 340, borderRadius: '50%', background: 'rgba(16, 185, 129, 0.14)', filter: 'blur(70px)', pointerEvents: 'none' }} />

      {/* Top Brand */}
      <div style={{ position: 'relative', zIndex: 2, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div style={{ width: 42, height: 42, borderRadius: 'var(--radius-md)', background: 'var(--grad-rose)', display: 'flex', alignItems: 'center', justifyContent: 'center', boxShadow: 'var(--shadow-rose)' }}>
            <Baby size={22} color="#fff" />
          </div>
          <div>
            <div style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '1.25rem', letterSpacing: '-0.02em' }}>
              Mother<span style={{ color: '#d8b4fe' }}>Care+</span>
            </div>
            <div style={{ fontSize: '0.72rem', color: '#cbd5e1', fontWeight: 600 }}>National Maternal Health Suite</div>
          </div>
        </div>
        <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem', padding: '0.3rem 0.7rem', borderRadius: 'var(--radius-full)', background: 'rgba(255,255,255,0.08)', border: '1px solid rgba(255,255,255,0.12)', fontSize: '0.72rem', fontWeight: 700, color: '#e9d5ff' }}>
          <Radio size={12} color="#10b981" /> LIVE CLINICAL STREAM
        </div>
      </div>

      {/* Centerpiece Telemetry Card */}
      <div style={{ position: 'relative', zIndex: 2, maxWidth: 520, margin: '2rem 0' }}>
        <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '2.1rem', fontWeight: 800, lineHeight: 1.15, marginBottom: '0.85rem' }}>
          Real-Time Antenatal & Obstetric Coordination
        </h2>
        <p style={{ color: '#cbd5e1', fontSize: '0.92rem', lineHeight: 1.65, marginBottom: '2rem' }}>
          Monitor 40-week pregnancies, coordinate Public Health Midwives, and triage high-risk cases from one unified clinical command center.
        </p>

        {/* Rotating Telemetry Box */}
        <div
          style={{
            background: 'rgba(15, 23, 42, 0.68)',
            backdropFilter: 'blur(16px)',
            border: '1px solid rgba(255,255,255,0.14)',
            borderRadius: 'var(--radius-xl)',
            padding: '1.35rem 1.5rem',
            boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.75rem' }}>
            <span style={{ fontSize: '0.7rem', fontWeight: 800, letterSpacing: '0.08em', color: '#cbd5e1' }}>
              {current.id} · {current.stage.toUpperCase()}
            </span>
            <span
              style={{
                padding: '0.2rem 0.6rem',
                borderRadius: 'var(--radius-full)',
                fontSize: '0.68rem',
                fontWeight: 800,
                background: 'rgba(255,255,255,0.1)',
                color: current.accent,
                border: `1px solid ${current.accent}`,
              }}
            >
              {current.status}
            </span>
          </div>

          <div style={{ fontSize: '1.02rem', fontWeight: 700, color: '#fff', marginBottom: '0.45rem', lineHeight: 1.4 }}>
            {current.title}
          </div>
          <div style={{ fontSize: '0.78rem', color: '#94a3b8', marginBottom: '0.75rem' }}>
            {current.location}
          </div>
          <div style={{ fontSize: '0.76rem', color: '#d8b4fe', background: 'rgba(168,85,247,0.12)', padding: '0.5rem 0.75rem', borderRadius: 'var(--radius-sm)' }}>
            {current.metrics}
          </div>

          {/* Stream Dots */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', marginTop: '1rem' }}>
            {streams.map((_, i) => (
              <button
                key={i}
                onClick={() => setActiveIdx(i)}
                aria-label={`View stream ${i + 1}`}
                style={{
                  width: i === activeIdx ? 24 : 8,
                  height: 6,
                  borderRadius: 999,
                  border: 'none',
                  background: i === activeIdx ? '#c084fc' : 'rgba(255,255,255,0.25)',
                  cursor: 'pointer',
                  transition: 'all 0.25s ease',
                }}
              />
            ))}
          </div>
        </div>
      </div>

      {/* Bottom Trust Strip */}
      <div style={{ position: 'relative', zIndex: 2, display: 'flex', flexWrap: 'wrap', gap: '1.25rem', fontSize: '0.76rem', color: '#cbd5e1', fontWeight: 600 }}>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
          <ShieldCheck size={14} color="#10b981" /> SLMC Verified Workflow
        </span>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
          <HeartPulse size={14} color="#c084fc" /> MOH Ward Sync
        </span>
        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
          <CheckCircle2 size={14} color="#38bdf8" /> 256-Bit Encrypted
        </span>
      </div>
    </div>
  );
}

export function LoginPage({ onLogin, onBackToHome }) {
  const toast = useToast();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(true);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [loading, setLoading] = useState(false);

  // Forgot password state
  const [resetMode, setResetMode] = useState(false);
  const [resetStep, setResetStep] = useState(1);
  const [resetPhone, setResetPhone] = useState('');
  const [resetOtp, setResetOtp] = useState('');
  const [resetNewPassword, setResetNewPassword] = useState('');
  const [resetConfirmPassword, setResetConfirmPassword] = useState('');
  const [resetNotice, setResetNotice] = useState('');

  const clearFieldError = (field) => {
    setFieldErrors((prev) => {
      if (!prev[field]) return prev;
      const next = { ...prev };
      delete next[field];
      return next;
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const errs = {};
    const trimmedEmail = email.trim();
    if (!trimmedEmail) {
      errs.email = 'Staff email address is required.';
    } else if (!isValidEmail(trimmedEmail)) {
      errs.email = 'Enter a valid email address (e.g. admin@mothercare.lk).';
    }
    if (!password) {
      errs.password = 'Portal password is required.';
    } else if (password.length < 4) {
      errs.password = 'Password must be at least 4 characters.';
    }

    if (Object.keys(errs).length > 0) {
      setFieldErrors(errs);
      return;
    }
    setFieldErrors({});
    setLoading(true);
    try {
      const res = await api.login(trimmedEmail, password);
      if (res && res.success) {
        toast.success('Welcome Back', `Signed in as ${res.user.name}`);
        onLogin(res.user);
      } else {
        const msg = res?.message || 'Invalid email or password.';
        setError(msg);
        toast.error('Sign In Failed', msg);
      }
    } catch (err) {
      const msg = err?.message || 'Unable to sign in. Please try again.';
      setError(msg);
      toast.error('Sign In Failed', msg);
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (e, p) => {
    setResetMode(false);
    setEmail(e);
    setPassword(p);
    setError('');
    setFieldErrors({});
  };

  const openResetMode = () => {
    setResetMode(true);
    setResetStep(1);
    setResetPhone('');
    setResetOtp('');
    setResetNewPassword('');
    setResetConfirmPassword('');
    setResetNotice('');
    setError('');
    setFieldErrors({});
  };

  const handleRequestResetCode = async (e) => {
    e.preventDefault();
    setError('');
    setResetNotice('');
    const errs = {};
    const trimmedEmail = email.trim();
    const trimmedPhone = resetPhone.trim();
    if (!trimmedEmail) {
      errs.email = 'Registered email is required.';
    } else if (!isValidEmail(trimmedEmail)) {
      errs.email = 'Enter a valid email address.';
    }
    if (!trimmedPhone) {
      errs.resetPhone = 'Registered phone number is required.';
    } else if (!isValidPhone(trimmedPhone)) {
      errs.resetPhone = 'Enter a valid phone number (e.g. 0772345678).';
    }
    if (Object.keys(errs).length > 0) {
      setFieldErrors(errs);
      return;
    }
    setFieldErrors({});
    setLoading(true);
    try {
      const res = await api.forgotPassword(trimmedEmail, trimmedPhone);
      setResetStep(2);
      if (res?.verificationCode) {
        setResetOtp(res.verificationCode);
        setResetNotice(`Verification code generated (expires in ${res.expiresInMinutes || 15} min): ${res.verificationCode}`);
      } else {
        setResetNotice(res?.message || 'Verification code generated. Enter the 6-digit code below.');
      }
      toast.success('Account Verified', 'Enter your verification code and new password.');
    } catch (err) {
      const msg = err?.message || 'Verification failed.';
      setError(msg);
      toast.error('Verification Failed', msg);
    } finally {
      setLoading(false);
    }
  };

  const handleResetPassword = async (e) => {
    e.preventDefault();
    setError('');
    const errs = {};
    const trimmedEmail = email.trim();
    const trimmedPhone = resetPhone.trim();
    const trimmedOtp = resetOtp.trim();

    if (!trimmedEmail || !isValidEmail(trimmedEmail)) {
      errs.email = 'Enter a valid registered email address.';
    }
    if (!trimmedPhone || !isValidPhone(trimmedPhone)) {
      errs.resetPhone = 'Enter a valid registered phone number.';
    }
    if (!/^\d{6}$/.test(trimmedOtp)) {
      errs.resetOtp = 'Enter the 6-digit numeric verification code.';
    }
    if (!resetNewPassword || resetNewPassword.length < 6) {
      errs.resetNewPassword = 'New password must be at least 6 characters.';
    }
    if (resetNewPassword !== resetConfirmPassword) {
      errs.resetConfirmPassword = 'Passwords do not match.';
    }
    if (Object.keys(errs).length > 0) {
      setFieldErrors(errs);
      return;
    }
    setFieldErrors({});
    setLoading(true);
    try {
      await api.resetPassword(trimmedEmail, trimmedOtp, resetNewPassword);
      toast.success('Password Reset', 'You can now sign in with your new password.');
      setPassword('');
      setResetMode(false);
      setResetNotice('');
    } catch (err) {
      const msg = err?.message || 'Password reset failed.';
      setError(msg);
      toast.error('Reset Failed', msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexWrap: 'wrap', background: '#f8fafc' }}>
      {/* Left Visual Showcase Panel (hidden on small screens via CSS) */}
      <LoginVisualPanel />

      {/* Right Sign-In Form Panel */}
      <div
        style={{
          flex: '1 1 50%',
          minWidth: 320,
          minHeight: '100vh',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          padding: '2rem 1.75rem',
          background: 'linear-gradient(180deg, #f8fafc 0%, #ffffff 50%, #fbf8ff 100%)',
        }}
      >
        {/* Top Strip */}
        <div style={{ maxWidth: 440, width: '100%', margin: '0 auto', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          {onBackToHome ? (
            <button
              type="button"
              onClick={onBackToHome}
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '0.4rem',
                padding: '0.45rem 0.85rem',
                borderRadius: 'var(--radius-full)',
                border: '1px solid var(--slate-200)',
                background: 'var(--white)',
                color: 'var(--slate-600)',
                fontSize: '0.78rem',
                fontWeight: 700,
                cursor: 'pointer',
              }}
            >
              <ArrowLeft size={14} /> Return to Home
            </button>
          ) : <span />}

          <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem', padding: '0.3rem 0.7rem', borderRadius: 'var(--radius-full)', background: 'var(--slate-100)', border: '1px solid var(--slate-200)', fontSize: '0.72rem', fontWeight: 700, color: 'var(--slate-600)' }}>
            <span style={{ width: 7, height: 7, borderRadius: '50%', background: 'var(--emerald-500)' }} />
            v2.0 Clinical Suite
          </div>
        </div>

        {/* Center Sign-In Card */}
        <div style={{ maxWidth: 440, width: '100%', margin: 'auto' }}>
          <div
            style={{
              background: 'rgba(255,255,255,0.96)',
              borderRadius: 'var(--radius-xl)',
              border: '1px solid var(--slate-200)',
              boxShadow: 'var(--shadow-xl)',
              padding: '2.25rem',
            }}
          >
            <div style={{ marginBottom: '1.5rem' }}>
              <div className="login-brand-badge" style={{ marginBottom: '0.75rem' }}>
                <Sparkles size={13} /> Clinical Operations Portal
              </div>
              <h1 style={{ fontFamily: 'var(--font-display)', fontSize: '1.85rem', fontWeight: 900, color: 'var(--slate-900)', margin: 0 }}>
                {resetMode ? 'Reset Password' : 'Sign In'}
              </h1>
              <p style={{ fontSize: '0.86rem', color: 'var(--slate-500)', marginTop: '0.35rem' }}>
                {resetMode
                  ? 'Verify your staff email and registered phone number to set a new password.'
                  : 'Enter your staff credentials to access maternal dossiers, appointments, and triage alerts.'}
              </p>
            </div>

            {error && (
              <div style={{ background: '#fef2f2', color: '#dc2626', padding: '0.75rem 1rem', borderRadius: 'var(--radius-sm)', fontSize: '0.84rem', marginBottom: '1.25rem', borderLeft: '3px solid #ef4444', fontWeight: 600 }}>
                {error}
              </div>
            )}

            {resetMode ? (
              <form className="login-form" noValidate onSubmit={resetStep === 1 ? handleRequestResetCode : handleResetPassword}>
                {resetNotice && (
                  <div style={{ background: '#f5f3ff', color: '#6b21a8', padding: '0.75rem 1rem', borderRadius: 'var(--radius-sm)', fontSize: '0.82rem', marginBottom: '1.1rem', borderLeft: '3px solid #9333ea', fontWeight: 600 }}>
                    {resetNotice}
                  </div>
                )}

                <div className="field">
                  <label>Registered Email *</label>
                  <div style={{ position: 'relative' }}>
                    <Mail size={16} style={{ position: 'absolute', left: 13, top: '50%', transform: 'translateY(-50%)', color: 'var(--slate-400)', pointerEvents: 'none' }} />
                    <input
                      type="email"
                      value={email}
                      onChange={(e) => { setEmail(e.target.value); clearFieldError('email'); }}
                      placeholder="e.g. doctor@mothercare.lk"
                      className={fieldErrors.email ? 'input-error' : ''}
                      style={{ paddingLeft: '2.5rem' }}
                      aria-invalid={!!fieldErrors.email}
                    />
                  </div>
                  {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
                </div>

                <div className="field">
                  <label>Registered Phone Number *</label>
                  <input
                    type="tel"
                    value={resetPhone}
                    onChange={(e) => { setResetPhone(e.target.value); clearFieldError('resetPhone'); }}
                    placeholder="e.g. 0772345678"
                    className={fieldErrors.resetPhone ? 'input-error' : ''}
                    aria-invalid={!!fieldErrors.resetPhone}
                  />
                  {fieldErrors.resetPhone && <span className="field-error">{fieldErrors.resetPhone}</span>}
                </div>

                {resetStep === 2 && (
                  <>
                    <div className="field">
                      <label>6-Digit Verification Code *</label>
                      <input
                        type="text"
                        inputMode="numeric"
                        maxLength={6}
                        value={resetOtp}
                        onChange={(e) => { setResetOtp(e.target.value.replace(/\D/g, '')); clearFieldError('resetOtp'); }}
                        placeholder="Enter 6-digit code"
                        className={fieldErrors.resetOtp ? 'input-error' : ''}
                        aria-invalid={!!fieldErrors.resetOtp}
                      />
                      {fieldErrors.resetOtp && <span className="field-error">{fieldErrors.resetOtp}</span>}
                    </div>
                    <div className="field">
                      <label>New Password *</label>
                      <input
                        type="password"
                        value={resetNewPassword}
                        onChange={(e) => { setResetNewPassword(e.target.value); clearFieldError('resetNewPassword'); }}
                        placeholder="Minimum 6 characters"
                        className={fieldErrors.resetNewPassword ? 'input-error' : ''}
                        aria-invalid={!!fieldErrors.resetNewPassword}
                      />
                      {fieldErrors.resetNewPassword && <span className="field-error">{fieldErrors.resetNewPassword}</span>}
                    </div>
                    <div className="field">
                      <label>Confirm New Password *</label>
                      <input
                        type="password"
                        value={resetConfirmPassword}
                        onChange={(e) => { setResetConfirmPassword(e.target.value); clearFieldError('resetConfirmPassword'); }}
                        placeholder="Re-enter new password"
                        className={fieldErrors.resetConfirmPassword ? 'input-error' : ''}
                        aria-invalid={!!fieldErrors.resetConfirmPassword}
                      />
                      {fieldErrors.resetConfirmPassword && <span className="field-error">{fieldErrors.resetConfirmPassword}</span>}
                    </div>
                  </>
                )}

                <button className="btn-login" type="submit" disabled={loading}>
                  {loading ? <RefreshCw size={17} style={{ animation: 'spin 1s linear infinite' }} /> : <ShieldCheck size={17} />}
                  {loading
                    ? 'Processing...'
                    : resetStep === 1
                      ? 'Verify & Get Reset Code'
                      : 'Reset Password'}
                  {!loading && <ArrowRight size={16} />}
                </button>

                <div style={{ marginTop: '0.9rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <button
                    type="button"
                    onClick={() => { setResetMode(false); setError(''); setFieldErrors({}); }}
                    style={{ background: 'none', border: 'none', color: 'var(--rose-600)', fontSize: '0.82rem', fontWeight: 700, cursor: 'pointer' }}
                  >
                    ← Back to Sign In
                  </button>
                  {resetStep === 2 && (
                    <button
                      type="button"
                      onClick={handleRequestResetCode}
                      disabled={loading}
                      style={{ background: 'none', border: 'none', color: 'var(--slate-600)', fontSize: '0.8rem', fontWeight: 600, cursor: 'pointer' }}
                    >
                      Resend Code
                    </button>
                  )}
                </div>
              </form>
            ) : (
            <form className="login-form" noValidate onSubmit={handleSubmit}>
              <div className="field">
                <label>Staff Email *</label>
                <div style={{ position: 'relative' }}>
                  <Mail size={16} style={{ position: 'absolute', left: 13, top: '50%', transform: 'translateY(-50%)', color: 'var(--slate-400)', pointerEvents: 'none' }} />
                  <input
                    type="email"
                    value={email}
                    onChange={(e) => { setEmail(e.target.value); clearFieldError('email'); }}
                    placeholder="e.g. admin@mothercare.lk"
                    className={fieldErrors.email ? 'input-error' : ''}
                    style={{ paddingLeft: '2.5rem' }}
                    aria-invalid={!!fieldErrors.email}
                  />
                </div>
                {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
              </div>

              <div className="field">
                <label>
                  <span>Portal Password *</span>
                  <button
                    type="button"
                    onClick={() => setShowPassword((s) => !s)}
                    style={{ background: 'none', border: 'none', color: 'var(--slate-500)', fontSize: '0.75rem', fontWeight: 600, display: 'inline-flex', alignItems: 'center', gap: '0.25rem', cursor: 'pointer' }}
                  >
                    {showPassword ? <EyeOff size={13} /> : <Eye size={13} />}
                    {showPassword ? 'Hide' : 'Show'}
                  </button>
                </label>
                <div style={{ position: 'relative' }}>
                  <Lock size={16} style={{ position: 'absolute', left: 13, top: '50%', transform: 'translateY(-50%)', color: 'var(--slate-400)', pointerEvents: 'none' }} />
                  <input
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => { setPassword(e.target.value); clearFieldError('password'); }}
                    placeholder="••••••••"
                    className={fieldErrors.password ? 'input-error' : ''}
                    style={{ paddingLeft: '2.5rem' }}
                    aria-invalid={!!fieldErrors.password}
                  />
                </div>
                {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
              </div>

              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.15rem', fontSize: '0.8rem', color: 'var(--slate-600)' }}>
                <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem', cursor: 'pointer', margin: 0, fontWeight: 500 }}>
                  <input
                    type="checkbox"
                    checked={rememberMe}
                    onChange={(e) => setRememberMe(e.target.checked)}
                    style={{ width: 15, height: 15, accentColor: 'var(--rose-600)' }}
                  />
                  Remember this device
                </label>
                <button
                  type="button"
                  onClick={openResetMode}
                  style={{ background: 'none', border: 'none', color: 'var(--rose-600)', fontSize: '0.8rem', fontWeight: 700, cursor: 'pointer', padding: 0 }}
                >
                  Forgot Password?
                </button>
              </div>

              <button className="btn-login" type="submit" disabled={loading}>
                {loading ? <RefreshCw size={17} style={{ animation: 'spin 1s linear infinite' }} /> : <ShieldCheck size={17} />}
                {loading ? 'Authenticating...' : 'Sign In to Portal'}
                {!loading && <ArrowRight size={16} />}
              </button>
            </form>
            )}

            <div className="demo-account-box">
              <p>Instant One-Click Demo Access:</p>
              <div className="demo-chips">
                <button className="demo-chip" type="button" onClick={() => fillDemo('admin@mothercare.lk', 'admin123')}>
                  <ShieldCheck size={14} color="var(--rose-500)" /> Administrator
                </button>
                <button className="demo-chip" type="button" onClick={() => fillDemo('doctor@mothercare.lk', 'doctor123')}>
                  <Stethoscope size={14} color="var(--indigo-500)" /> Senior Doctor
                </button>
              </div>
            </div>
          </div>
        </div>

        <div style={{ textAlign: 'center', fontSize: '0.75rem', color: 'var(--slate-400)', maxWidth: 440, width: '100%', margin: '0 auto' }}>
          Protected by MotherCare+ Role-Based Clinical Governance
        </div>
      </div>
    </div>
  );
}
