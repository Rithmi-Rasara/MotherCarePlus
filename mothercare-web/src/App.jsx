import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  LayoutDashboard,
  Users,
  UserCheck,
  Stethoscope,
  Calendar,
  Clock,
  AlertTriangle,
  HeartPulse,
  Activity,
  Baby,
  Pill,
  FileText,
  BookOpen,
  Apple,
  Bell,
  Star,
  Search,
  Plus,
  Trash2,
  Edit3,
  CheckCircle2,
  LogOut,
  ShieldCheck,
  MapPin,
  Sparkles,
  Printer,
  RefreshCw,
  Send,
  X,
  Check,
  ArrowLeft,
  Eye,
  ChevronRight,
  ChevronLeft,
  Menu,
  CheckCheck,
  Info,
  Hash,
  KeyRound,
  Camera
} from 'lucide-react';
import { api } from './api';
import { ToastProvider, useToast } from './components/Toast';
import { ErrorBoundary } from './components/ErrorBoundary';
import { LandingPage } from './components/LandingPage';
import { LoginPage } from './components/LoginPage';
import {
  isValidEmail,
  isValidPhone,
  isValidBloodPressure,
  isValidUrl,
  isTodayOrFutureDate,
  validateImageFile,
  validateMotherForm,
  validateStaffForm,
} from './utils/validation';

const RefreshContext = React.createContext(0);

/* ═══════════════════════════════════════════════════════════════════════════
   PREGNANCY BABY SIZE HELPER (Visual 40-Week Comparison)
   ═══════════════════════════════════════════════════════════════════════════ */
function getBabySize(week) {
  const w = Number(week) || 12;
  if (w <= 8) return { fruit: 'Raspberry', emoji: '🫐', weight: '1 g', length: '1.6 cm' };
  if (w <= 12) return { fruit: 'Lime', emoji: '🍋', weight: '14 g', length: '5.4 cm' };
  if (w <= 16) return { fruit: 'Avocado', emoji: '🥑', weight: '100 g', length: '11.6 cm' };
  if (w <= 20) return { fruit: 'Banana', emoji: '🍌', weight: '300 g', length: '25.6 cm' };
  if (w <= 24) return { fruit: 'Cantaloupe', emoji: '🍈', weight: '600 g', length: '30.0 cm' };
  if (w <= 28) return { fruit: 'Eggplant', emoji: '🍆', weight: '1,000 g', length: '37.6 cm' };
  if (w <= 32) return { fruit: 'Squash', emoji: '🥥', weight: '1,700 g', length: '42.4 cm' };
  if (w <= 36) return { fruit: 'Honeydew Melon', emoji: '🍈', weight: '2,600 g', length: '47.4 cm' };
  return { fruit: 'Watermelon', emoji: '🍉', weight: '3,400 g', length: '51.2 cm' };
}

/* ═══════════════════════════════════════════════════════════════════════════
   STATUS BADGE COMPONENT
   ═══════════════════════════════════════════════════════════════════════════ */
function StatusBadge({ status }) {
  if (!status) return <span className="badge-pill gray">—</span>;
  const s = String(status).trim();
  if (s === 'High Risk' || s === 'Critical') {
    return <span className="badge-pill high-risk">{s}</span>;
  }
  if (s === 'Confirmed') {
    return <span className="badge-pill confirmed"><Check size={12} /> Confirmed</span>;
  }
  if (s === 'Pending') {
    return <span className="badge-pill pending"><Clock size={12} /> Pending</span>;
  }
  if (s === 'Completed') {
    return <span className="badge-pill completed"><CheckCircle2 size={12} /> Completed</span>;
  }
  if (s === 'Active') {
    return <span className="badge-pill active">Active</span>;
  }
  return <span className="badge-pill gray">{s}</span>;
}

/* ═══════════════════════════════════════════════════════════════════════════
   MODAL WINDOW COMPONENT
   ═══════════════════════════════════════════════════════════════════════════ */
function Modal({ title, onClose, children, footer }) {
  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-box" onClick={(e) => e.stopPropagation()}>
        <div className="modal-box-header">
          <h2>{title}</h2>
          <button className="modal-close-btn" onClick={onClose}><X size={18} /></button>
        </div>
        <div className="modal-box-body">{children}</div>
        {footer && <div className="modal-box-footer">{footer}</div>}
      </div>
    </div>
  );
}

function ConfirmModal({ title, message, confirmLabel = 'Confirm Delete', onConfirm, onCancel }) {
  return (
    <Modal
      title={title}
      onClose={onCancel}
      footer={
        <>
          <button className="btn-secondary" onClick={onCancel}>Cancel</button>
          <button className="btn-primary" style={{ background: '#ef4444' }} onClick={onConfirm}>
            {confirmLabel}
          </button>
        </>
      }
    >
      <div style={{ display: 'flex', alignItems: 'flex-start', gap: '0.85rem' }}>
        <div style={{ width: 40, height: 40, borderRadius: 'var(--radius-full)', background: '#fee2e2', color: '#dc2626', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
          <AlertTriangle size={20} />
        </div>
        <p style={{ fontSize: '0.92rem', color: 'var(--slate-700)', lineHeight: 1.6 }}>{message}</p>
      </div>
    </Modal>
  );
}

function LoadingSpinner() {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '4rem 0', color: 'var(--slate-500)' }}>
      <RefreshCw size={32} style={{ animation: 'spin 1s linear infinite', color: 'var(--rose-500)', marginBottom: '1rem' }} />
      <p style={{ fontWeight: 600, fontSize: '0.95rem' }}>Loading Healthcare Data...</p>
      <style>{`@keyframes spin { 100% { transform: rotate(360deg); } }`}</style>
    </div>
  );
}

function ErrorState({ message, onRetry }) {
  return (
    <div className="card-modern">
      <div className="error-state-box">
        <AlertTriangle size={40} color="#ef4444" style={{ margin: '0 auto' }} />
        <h3>Unable to Load Data</h3>
        <p>{message || 'An unexpected error occurred while fetching records.'}</p>
        {onRetry && (
          <button className="btn-primary btn-sm" onClick={onRetry} style={{ margin: '0 auto' }}>
            <RefreshCw size={14} /> Try Again
          </button>
        )}
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   GLOBAL SEARCH MODAL — Spotlight-style, role-aware
   ═══════════════════════════════════════════════════════════════════════════ */
function GlobalSearchModal({ user, onClose, onNavigate }) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState({ mothers: [], doctors: [], midwives: [], appointments: [] });
  const [loading, setLoading] = useState(false);
  const [activeIdx, setActiveIdx] = useState(0);
  const inputRef = useRef(null);
  const isAdmin = user?.role === 'admin';

  useEffect(() => { inputRef.current?.focus(); }, []);

  useEffect(() => {
    if (!query.trim()) {
      setResults({ mothers: [], doctors: [], midwives: [], appointments: [] });
      setLoading(false);
      return;
    }
    let cancelled = false;
    setLoading(true);
    const q = query.toLowerCase();

    const tasks = isAdmin
      ? [api.getMothers(), Promise.resolve([]), api.getDoctors(), api.getMidwives()]
      : [api.doctorPatients(user?.doctor_id), api.doctorAppointments(user?.doctor_id)];

    Promise.all(tasks)
      .then(([mothers, appointments, doctors = [], midwives = []]) => {
        if (cancelled) return;
        setResults({
          mothers: (Array.isArray(mothers) ? mothers : []).filter(m =>
            (m.name || '').toLowerCase().includes(q) ||
            (m.phone || '').includes(q) ||
            (m.address || '').toLowerCase().includes(q) ||
            (m.email || '').toLowerCase().includes(q)
          ).slice(0, 5),
          appointments: (Array.isArray(appointments) ? appointments : []).filter(a =>
            (a.motherName || '').toLowerCase().includes(q) ||
            (a.doctorName || '').toLowerCase().includes(q) ||
            (a.reason || '').toLowerCase().includes(q)
          ).slice(0, 4),
          doctors: (Array.isArray(doctors) ? doctors : []).filter(d =>
            (d.name || '').toLowerCase().includes(q) ||
            (d.specialization || '').toLowerCase().includes(q) ||
            (d.email || '').toLowerCase().includes(q)
          ).slice(0, 3),
          midwives: (Array.isArray(midwives) ? midwives : []).filter(w =>
            (w.name || '').toLowerCase().includes(q) ||
            (w.area || '').toLowerCase().includes(q)
          ).slice(0, 3),
        });
        setActiveIdx(0);
      })
      .catch(() => {
        if (!cancelled) {
          setResults({ mothers: [], doctors: [], midwives: [], appointments: [] });
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [query, isAdmin, user?.doctor_id]);

  // Flatten results for keyboard nav
  const allResults = [
    ...results.mothers.map(m => ({ type: 'mother', data: m, label: m.name, sub: m.phone, action: () => onNavigate('patient-dossier', m.motherId) })),
    ...results.appointments.map(a => ({ type: 'appointment', data: a, label: a.motherName, sub: `${a.appointmentDate} · ${a.doctorName}`, action: () => onNavigate('appointments') })),
    ...results.doctors.map(d => ({ type: 'doctor', data: d, label: d.name, sub: d.specialization, action: () => onNavigate('doctors') })),
    ...results.midwives.map(w => ({ type: 'midwife', data: w, label: w.name, sub: w.area, action: () => onNavigate('midwives') })),
  ];

  const handleKeyDown = (e) => {
    if (e.key === 'ArrowDown') { e.preventDefault(); setActiveIdx(i => Math.min(i + 1, allResults.length - 1)); }
    if (e.key === 'ArrowUp') { e.preventDefault(); setActiveIdx(i => Math.max(i - 1, 0)); }
    if (e.key === 'Enter' && allResults[activeIdx]) { allResults[activeIdx].action(); onClose(); }
    if (e.key === 'Escape') onClose();
  };

  const totalCount = allResults.length;
  const hasResults = totalCount > 0;

  const typeIcon = {
    mother: <Baby size={15} color="var(--rose-500)" />,
    appointment: <Calendar size={15} color="var(--sky-500)" />,
    doctor: <Stethoscope size={15} color="var(--indigo-500)" />,
    midwife: <HeartPulse size={15} color="var(--emerald-500)" />,
  };
  const typeLabel = { mother: 'Mother', appointment: 'Appointment', doctor: 'Doctor', midwife: 'Midwife' };
  const typeBadgeStyle = {
    mother: { background: 'var(--rose-50)', color: 'var(--rose-600)' },
    appointment: { background: 'var(--sky-50)', color: 'var(--sky-600)' },
    doctor: { background: 'var(--indigo-50)', color: 'var(--indigo-600)' },
    midwife: { background: 'var(--emerald-50)', color: 'var(--emerald-600)' },
  };

  return (
    <div
      style={{
        position: 'fixed', inset: 0, zIndex: 9999,
        background: 'rgba(15,23,42,0.55)', backdropFilter: 'blur(6px)',
        display: 'flex', alignItems: 'flex-start', justifyContent: 'center',
        padding: '6rem 1rem 1rem',
        animation: 'fadeIn 0.15s ease',
      }}
      onClick={onClose}
    >
      <div
        style={{
          width: '100%', maxWidth: 640,
          background: '#fff', borderRadius: 'var(--radius-xl)',
          boxShadow: 'var(--shadow-xl), 0 0 60px rgba(168,85,247,0.15)',
          overflow: 'hidden',
        }}
        onClick={e => e.stopPropagation()}
      >
        {/* Search Input */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', padding: '1rem 1.25rem', borderBottom: '1px solid var(--slate-100)' }}>
          <Search size={20} color="var(--rose-500)" style={{ flexShrink: 0 }} />
          <input
            ref={inputRef}
            value={query}
            onChange={e => setQuery(e.target.value)}
            onKeyDown={handleKeyDown}
            placeholder={isAdmin ? 'Search mothers, doctors, midwives...' : 'Search patients, appointments...'}
            style={{
              flex: 1, border: 'none', outline: 'none', fontSize: '1.05rem',
              fontFamily: 'inherit', color: 'var(--slate-900)',
              background: 'transparent',
            }}
          />
          {loading && <RefreshCw size={16} color="var(--slate-400)" style={{ animation: 'spin 1s linear infinite' }} />}
          {query && !loading && (
            <button onClick={() => setQuery('')} style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--slate-400)', display: 'flex' }}>
              <X size={16} />
            </button>
          )}
          <kbd style={{ padding: '0.2rem 0.5rem', background: 'var(--slate-100)', borderRadius: 6, fontSize: '0.72rem', color: 'var(--slate-500)', fontFamily: 'inherit', flexShrink: 0 }}>Esc</kbd>
        </div>

        {/* Results */}
        <div style={{ maxHeight: 420, overflowY: 'auto' }}>
          {!query.trim() && (
            <div style={{ padding: '2rem', textAlign: 'center', color: 'var(--slate-400)', fontSize: '0.88rem' }}>
              <Search size={32} style={{ margin: '0 auto 0.75rem', display: 'block', opacity: 0.3 }} />
              {isAdmin ? 'Search mothers, doctors & midwives' : 'Search your patients & appointments'}
            </div>
          )}

          {query.trim() && !loading && !hasResults && (
            <div style={{ padding: '2rem', textAlign: 'center', color: 'var(--slate-400)', fontSize: '0.88rem' }}>
              <X size={32} style={{ margin: '0 auto 0.75rem', display: 'block', opacity: 0.3 }} />
              No results found for "<strong>{query}</strong>"
            </div>
          )}

          {hasResults && (() => {
            let globalIdx = 0;
            const sections = [
              { key: 'mothers', label: 'Registered Mothers', items: results.mothers },
              { key: 'appointments', label: 'Clinical Appointments', items: results.appointments },
              { key: 'doctors', label: 'Obstetricians & Doctors', items: results.doctors },
              { key: 'midwives', label: 'Public Health Midwives', items: results.midwives },
            ];
            return sections.filter(s => s.items.length > 0).map(section => (
              <div key={section.key}>
                <div style={{ padding: '0.5rem 1.25rem 0.25rem', fontSize: '0.7rem', fontWeight: 800, letterSpacing: '0.08em', color: 'var(--slate-400)', textTransform: 'uppercase' }}>
                  {section.label}
                </div>
                {section.items.map((item) => {
                  const flatItem = allResults[globalIdx];
                  const isActive = activeIdx === globalIdx;
                  const idx = globalIdx;
                  globalIdx++;
                  return (
                    <div
                      key={idx}
                      onMouseEnter={() => setActiveIdx(idx)}
                      onClick={() => { flatItem.action(); onClose(); }}
                      style={{
                        display: 'flex', alignItems: 'center', gap: '0.85rem',
                        padding: '0.65rem 1.25rem', cursor: 'pointer',
                        background: isActive ? 'var(--rose-50)' : 'transparent',
                        borderLeft: isActive ? '3px solid var(--rose-500)' : '3px solid transparent',
                        transition: 'all 0.1s ease',
                      }}
                    >
                      <div style={{ width: 32, height: 32, borderRadius: 'var(--radius-sm)', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'var(--slate-100)', flexShrink: 0 }}>
                        {typeIcon[flatItem.type]}
                      </div>
                      <div style={{ flex: 1, minWidth: 0 }}>
                        <div style={{ fontWeight: 700, fontSize: '0.9rem', color: 'var(--slate-900)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {flatItem.label}
                        </div>
                        <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {flatItem.sub}
                        </div>
                      </div>
                      <span style={{ padding: '0.15rem 0.55rem', borderRadius: 'var(--radius-full)', fontSize: '0.68rem', fontWeight: 700, flexShrink: 0, ...typeBadgeStyle[flatItem.type] }}>
                        {typeLabel[flatItem.type]}
                      </span>
                      {isActive && <ChevronRight size={15} color="var(--rose-400)" style={{ flexShrink: 0 }} />}
                    </div>
                  );
                })}
              </div>
            ));
          })()}
        </div>

        {/* Footer hint */}
        <div style={{ padding: '0.65rem 1.25rem', borderTop: '1px solid var(--slate-100)', display: 'flex', gap: '1.25rem', fontSize: '0.72rem', color: 'var(--slate-400)' }}>
          <span>↑↓ Navigate</span>
          <span>↵ Open</span>
          <span>Esc Close</span>
          {hasResults && <span style={{ marginLeft: 'auto' }}>{totalCount} result{totalCount !== 1 ? 's' : ''}</span>}
        </div>
      </div>
    </div>
  );
}

function readImageAsDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      const rawUrl = String(reader.result || '');
      const img = new Image();
      img.onload = () => {
        const maxDim = 512;
        let { width, height } = img;
        if (width > maxDim || height > maxDim) {
          const scale = Math.min(maxDim / width, maxDim / height);
          width = Math.round(width * scale);
          height = Math.round(height * scale);
        }
        try {
          const canvas = document.createElement('canvas');
          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext('2d');
          ctx.drawImage(img, 0, 0, width, height);
          resolve(canvas.toDataURL('image/jpeg', 0.82));
        } catch {
          resolve(rawUrl);
        }
      };
      img.onerror = () => resolve(rawUrl);
      img.src = rawUrl;
    };
    reader.onerror = () => reject(new Error('Failed to read image file'));
    reader.readAsDataURL(file);
  });
}

function AvatarCircle({ name, photoUrl, size = 40, fontSize = '0.9rem', gradient = 'var(--grad-rose)', style = {} }) {
  const initials = (name || 'MC').split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase();
  return (
    <div
      style={{
        width: size,
        height: size,
        borderRadius: 'var(--radius-full)',
        background: photoUrl ? 'var(--slate-100)' : gradient,
        color: '#fff',
        fontSize,
        fontWeight: 800,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        overflow: 'hidden',
        flexShrink: 0,
        ...style,
      }}
    >
      {photoUrl ? (
        <img src={photoUrl} alt={name || 'Profile'} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
      ) : (
        initials
      )}
    </div>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   TOP NAVIGATION HEADER (Ex-Inspired: Mobile Menu, Page Title, Interactive Bell, User Chip)
   ═══════════════════════════════════════════════════════════════════════════ */
function Topbar({
  user,
  pageTitle,
  onNewMotherClick,
  notificationsCount,
  onOpenNotifications,
  canGoBack,
  onBack,
  onOpenSearch,
  onOpenMobile,
  onOpenProfile,
  onRefreshCounts,
  onRefresh,
  isRefreshing,
}) {
  const isOnline = api.isBackendOnline();
  const [bellOpen, setBellOpen] = useState(false);
  const [previewNotifs, setPreviewNotifs] = useState([]);
  const [readIds, setReadIds] = useState(() => {
    try { return JSON.parse(localStorage.getItem('mc_read_notifs') || '[]'); } catch { return []; }
  });
  const bellRef = useRef(null);

  // Ctrl+K opens search modal
  useEffect(() => {
    const handler = (e) => {
      if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
        e.preventDefault();
        onOpenSearch();
      }
    };
    window.addEventListener('keydown', handler);
    return () => window.removeEventListener('keydown', handler);
  }, [onOpenSearch]);

  useEffect(() => {
    if (bellOpen) {
      api.getNotifications()
        .then((list) => {
          setPreviewNotifs(Array.isArray(list) ? list.slice(0, 5) : []);
        })
        .catch(() => setPreviewNotifs([]));
    }
  }, [bellOpen]);

  useEffect(() => {
    const handleOutside = (e) => {
      if (bellRef.current && !bellRef.current.contains(e.target)) setBellOpen(false);
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  const markAllRead = () => {
    const ids = previewNotifs.map((n) => n.id);
    const merged = Array.from(new Set([...readIds, ...ids]));
    setReadIds(merged);
    localStorage.setItem('mc_read_notifs', JSON.stringify(merged));
    if (onRefreshCounts) onRefreshCounts();
  };

  const unreadCount = previewNotifs.length > 0
    ? previewNotifs.filter((n) => !readIds.includes(n.id)).length
    : notificationsCount;

  const initials = (user?.name || 'MC').split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase();

  return (
    <header className="topbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', minWidth: 0 }}>
        <button
          className="mobile-menu-btn"
          onClick={onOpenMobile}
          aria-label="Open navigation menu"
          title="Open menu"
        >
          <Menu size={18} />
        </button>

        {canGoBack && (
          <button
            className="btn-secondary btn-sm"
            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700 }}
            onClick={onBack}
            title="Go back to previous screen"
          >
            <ArrowLeft size={16} /> Back
          </button>
        )}

        <div style={{ display: 'flex', flexDirection: 'column', minWidth: 0, marginRight: '0.5rem' }}>
          <span style={{ fontWeight: 800, fontSize: '0.98rem', color: 'var(--slate-900)', lineHeight: 1.2, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
            {pageTitle}
          </span>
          <span style={{ fontSize: '0.7rem', color: 'var(--slate-400)', fontWeight: 500 }}>
            MotherCare+ Clinical Suite
          </span>
        </div>

        {/* Search trigger button — opens modal */}
        <button
          onClick={onOpenSearch}
          style={{
            display: 'flex', alignItems: 'center', gap: '0.6rem',
            padding: '0.5rem 0.9rem 0.5rem 0.8rem',
            background: 'var(--slate-50)', border: '1.5px solid var(--slate-200)',
            borderRadius: 'var(--radius-md)', cursor: 'pointer',
            color: 'var(--slate-400)', fontSize: '0.84rem',
            minWidth: 220, fontFamily: 'inherit',
            transition: 'var(--transition)',
          }}
          onMouseEnter={e => { e.currentTarget.style.borderColor = 'var(--rose-400)'; e.currentTarget.style.color = 'var(--slate-600)'; }}
          onMouseLeave={e => { e.currentTarget.style.borderColor = 'var(--slate-200)'; e.currentTarget.style.color = 'var(--slate-400)'; }}
          title="Open global search (Ctrl+K)"
        >
          <Search size={14} />
          <span style={{ flex: 1, textAlign: 'left' }}>Search...</span>
          <kbd style={{ padding: '0.1rem 0.4rem', background: 'var(--slate-200)', borderRadius: 4, fontSize: '0.66rem', color: 'var(--slate-500)', fontFamily: 'inherit' }}>Ctrl K</kbd>
        </button>
      </div>

      <div className="topbar-actions">
        {/* Backend Connectivity Status */}
        <div className={`system-status-indicator ${isOnline !== false ? 'live' : 'demo'}`}>
          {isOnline !== false ? 'Live API Connected' : 'Demo State Mode'}
        </div>

        {/* Manual Refresh Button */}
        <button
          className="btn-icon-topbar"
          onClick={onRefresh}
          disabled={isRefreshing}
          title="Refresh data from server"
          aria-label="Refresh data"
        >
          <RefreshCw
            size={17}
            style={isRefreshing ? { animation: 'spin 0.8s linear infinite', color: 'var(--rose-600)' } : undefined}
          />
        </button>

        {/* Quick Add Mother Button */}
        <button className="btn-primary btn-sm" onClick={onNewMotherClick}>
          <Plus size={15} /> New Mother
        </button>

        {/* Interactive Notification Bell Dropdown */}
        <div ref={bellRef} style={{ position: 'relative' }}>
          <button
            className="btn-icon-topbar"
            onClick={() => setBellOpen((o) => !o)}
            title="Notifications"
          >
            <Bell size={18} />
            {unreadCount > 0 && <span className="topbar-badge-dot" />}
          </button>

          {bellOpen && (
            <div className="notif-dropdown">
              <div style={{ padding: '0.85rem 1rem', borderBottom: '1px solid var(--slate-100)', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <div>
                  <div style={{ fontWeight: 800, fontSize: '0.88rem', color: 'var(--slate-900)' }}>Clinical Notifications</div>
                  <div style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>{unreadCount} unread alert{unreadCount === 1 ? '' : 's'}</div>
                </div>
                <button
                  onClick={markAllRead}
                  style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem', fontSize: '0.72rem', fontWeight: 700, color: 'var(--rose-600)', background: 'var(--rose-50)', border: 'none', padding: '0.3rem 0.6rem', borderRadius: 'var(--radius-sm)', cursor: 'pointer' }}
                >
                  <CheckCheck size={13} /> Mark all read
                </button>
              </div>
              <div style={{ maxHeight: 300, overflowY: 'auto' }}>
                {previewNotifs.length === 0 ? (
                  <div style={{ padding: '1.5rem', textAlign: 'center', fontSize: '0.82rem', color: 'var(--slate-400)' }}>No notifications</div>
                ) : (
                  previewNotifs.map((n) => {
                    const isRead = readIds.includes(n.id);
                    const isUrgent = n.type === 'Urgent Alert';
                    return (
                      <div
                        key={n.id}
                        onClick={() => {
                          setBellOpen(false);
                          onOpenNotifications();
                        }}
                        style={{
                          display: 'flex', alignItems: 'flex-start', gap: '0.7rem',
                          padding: '0.75rem 1rem', cursor: 'pointer',
                          borderBottom: '1px solid var(--slate-50)',
                          background: isRead ? 'transparent' : 'var(--rose-50)',
                        }}
                      >
                        <div style={{ width: 28, height: 28, borderRadius: 'var(--radius-sm)', background: isUrgent ? '#fee2e2' : 'var(--indigo-50)', color: isUrgent ? '#dc2626' : 'var(--indigo-600)', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
                          {isUrgent ? <AlertTriangle size={14} /> : <Info size={14} />}
                        </div>
                        <div style={{ flex: 1, minWidth: 0 }}>
                          <div style={{ fontWeight: 700, fontSize: '0.8rem', color: 'var(--slate-900)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                            {n.title}
                          </div>
                          <div style={{ fontSize: '0.74rem', color: 'var(--slate-500)', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                            {n.message}
                          </div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--slate-400)', marginTop: 2 }}>{n.createdAt}</div>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
              <div style={{ padding: '0.65rem 1rem', borderTop: '1px solid var(--slate-100)', textAlign: 'center', background: 'var(--slate-50)' }}>
                <button
                  onClick={() => { setBellOpen(false); onOpenNotifications(); }}
                  style={{ background: 'none', border: 'none', fontSize: '0.78rem', fontWeight: 700, color: 'var(--rose-600)', cursor: 'pointer' }}
                >
                  View All Notifications →
                </button>
              </div>
            </div>
          )}
        </div>

        {/* User Initials Chip */}
        <button
          onClick={onOpenProfile}
          title={user?.name || 'Profile'}
          style={{
            display: 'flex', alignItems: 'center', gap: '0.5rem',
            padding: '0.25rem 0.6rem 0.25rem 0.25rem',
            borderRadius: 'var(--radius-full)', border: '1px solid var(--slate-200)',
            background: 'var(--white)', cursor: 'pointer',
          }}
        >
          <AvatarCircle
            name={user?.name}
            photoUrl={user?.photoUrl}
            size={28}
            fontSize="0.72rem"
          />
          <span style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--slate-700)', maxWidth: 110, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
            {(user?.name || 'User').split(' ')[0]}
          </span>
        </button>
      </div>
    </header>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   MODERN SIDEBAR NAVIGATION (Collapsible Desktop + Mobile Drawer)
   ═══════════════════════════════════════════════════════════════════════════ */
function Sidebar({ user, page, setPage, onLogout, highRiskCount, pendingAppCount, onOpenProfile, isCollapsed, onToggleCollapse, isMobileOpen, onCloseMobile }) {
  const isAdmin = user.role === 'admin';

  const adminNav = [
    { id: 'dashboard', icon: LayoutDashboard, label: 'Dashboard Overview' },
    { id: 'radar', icon: AlertTriangle, label: 'High-Risk Radar', badge: highRiskCount, badgeType: 'danger' },
    { id: 'mothers', icon: Users, label: 'Registered Mothers' },
    { id: 'doctors', icon: Stethoscope, label: 'Obstetricians & Doctors' },
    { id: 'midwives', icon: HeartPulse, label: 'Public Health Midwives' },
  ];

  const adminContentNav = [
    { id: 'exercises', icon: Activity, label: 'Exercise & Yoga Plans' },
    { id: 'nutrition', icon: Apple, label: 'Nutrition & Diets' },
    { id: 'notifications', icon: Bell, label: 'Broadcast Notifications' },
    { id: 'feedback', icon: Star, label: 'Mother Feedback & Reviews' },
  ];

  const doctorNav = [
    { id: 'dashboard', icon: LayoutDashboard, label: 'Clinical Dashboard' },
    { id: 'radar', icon: AlertTriangle, label: 'High-Risk Triage', badge: highRiskCount, badgeType: 'danger' },
    { id: 'appointments', icon: Calendar, label: 'My Appointments', badge: pendingAppCount, badgeType: 'warning' },
    { id: 'patients', icon: Users, label: 'My Assigned Patients' },
    { id: 'notifications', icon: Send, label: 'Send Alert / Message' },
  ];

  const items = isAdmin ? adminNav : doctorNav;
  const initials = (user.name || 'MC').split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase();

  const handleNav = (id) => {
    setPage(id);
    if (onCloseMobile) onCloseMobile();
  };

  return (
    <>
      {isMobileOpen && <div className="sidebar-backdrop" onClick={onCloseMobile} />}
      <aside className={`sidebar ${isCollapsed ? 'collapsed' : ''} ${isMobileOpen ? 'open' : ''}`}>
        <div className="sidebar-header" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.5rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', minWidth: 0 }}>
            <div className="sidebar-logo-icon">
              <Baby size={24} />
            </div>
            <div className="sidebar-brand-text">
              <h2>Mother<span>Care+</span></h2>
              <p>Maternity Hospital Suite</p>
            </div>
          </div>
          <button
            className="sidebar-collapse-btn"
            onClick={onToggleCollapse}
            title={isCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          >
            {isCollapsed ? <ChevronRight size={15} /> : <ChevronLeft size={15} />}
          </button>
        </div>

        <nav className="sidebar-nav">
          <div className="sidebar-group">
            <div className="sidebar-group-title">{isAdmin ? 'Clinical Core' : 'Doctor Workflow'}</div>
            {items.map((n) => {
              const Icon = n.icon;
              const isActive = page === n.id;
              return (
                <button
                  key={n.id}
                  className={`nav-link ${isActive ? 'active' : ''}`}
                  onClick={() => handleNav(n.id)}
                  title={isCollapsed ? n.label : undefined}
                >
                  <div className="nav-link-left">
                    <Icon size={18} className="icon" />
                    <span>{n.label}</span>
                  </div>
                  {n.badge > 0 && (
                    <span className={`nav-badge ${n.badgeType || ''}`}>{n.badge}</span>
                  )}
                </button>
              );
            })}
          </div>

          {isAdmin && (
            <div className="sidebar-group">
              <div className="sidebar-group-title">Patient Resources & Education</div>
              {adminContentNav.map((n) => {
                const Icon = n.icon;
                const isActive = page === n.id;
                return (
                  <button
                    key={n.id}
                    className={`nav-link ${isActive ? 'active' : ''}`}
                    onClick={() => handleNav(n.id)}
                    title={isCollapsed ? n.label : undefined}
                  >
                    <div className="nav-link-left">
                      <Icon size={18} className="icon" />
                      <span>{n.label}</span>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </nav>

        <div className="sidebar-footer">
          <div
            className="sidebar-user-card"
            onClick={onOpenProfile}
            title="Click to view & edit profile"
            style={{ cursor: 'pointer' }}
          >
            <div className="sidebar-user-info">
              <AvatarCircle
                name={user?.name}
                photoUrl={user?.photoUrl}
                size={38}
                fontSize="0.88rem"
              />
              <div className="user-details">
                <h4>{user.name}</h4>
                <span>{isAdmin ? 'Administrator' : (user.specialization || 'Consultant Doctor')}</span>
              </div>
            </div>
          </div>
          <div className="sidebar-footer-actions">
            <button className="btn-sidebar-profile" onClick={onOpenProfile} title="View & Edit My Profile">
              <UserCheck size={14} /> Profile
            </button>
            <button className="btn-sidebar-logout" onClick={onLogout} title="Sign Out of Session">
              <LogOut size={14} /> Sign Out
            </button>
          </div>
        </div>
      </aside>
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   ADMIN DASHBOARD (Top-Tier Visual Analytics)
   ═══════════════════════════════════════════════════════════════════════════ */
function AdminDashboard({ setPage, setSelectedMother }) {
  const refreshKey = React.useContext(RefreshContext);
  const [stats, setStats] = useState(null);
  const [loadError, setLoadError] = useState('');

  const loadStats = useCallback(() => {
    setLoadError('');
    api.adminStats()
      .then(setStats)
      .catch((err) => setLoadError(err?.message || 'Failed to load dashboard statistics.'));
  }, []);

  useEffect(() => {
    loadStats();
  }, [loadStats, refreshKey]);

  if (loadError && !stats) return <ErrorState message={loadError} onRetry={loadStats} />;
  if (!stats) return <LoadingSpinner />;

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><LayoutDashboard size={28} color="var(--rose-500)" /> Healthcare Operations Dashboard</h1>
          <p>Real-time maternal statistics, clinical monitoring, and midwife allocations</p>
        </div>
        <button className="btn-primary" onClick={() => setPage('radar')}>
          <AlertTriangle size={16} /> Open Risk Radar
        </button>
      </div>

      {/* KPI Stats Grid */}
      <div className="stats-grid">
        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper rose"><Baby size={22} /></div>
            <span className="stat-trend-tag positive">+14% Growth</span>
          </div>
          <div className="stat-number">{stats.totalMothers}</div>
          <div className="stat-label-text">Registered Mothers</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper amber"><AlertTriangle size={22} /></div>
            <span className="stat-trend-tag alert">Needs Attention</span>
          </div>
          <div className="stat-number" style={{ color: 'var(--rose-600)' }}>{stats.highRiskPregnancies}</div>
          <div className="stat-label-text">High-Risk Pregnancies</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper indigo"><Stethoscope size={22} /></div>
            <span className="stat-trend-tag positive">Consultants</span>
          </div>
          <div className="stat-number">{stats.totalDoctors}</div>
          <div className="stat-label-text">Specialist Doctors</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper emerald"><HeartPulse size={22} /></div>
            <span className="stat-trend-tag positive">On Field</span>
          </div>
          <div className="stat-number">{stats.totalMidwives}</div>
          <div className="stat-label-text">Public Health Midwives</div>
        </div>
      </div>

      {/* Recent Mothers Table */}
      <div className="card-modern">
        <div className="card-modern-header">
          <h2><Users size={18} color="var(--rose-500)" /> Recent Mothers</h2>
          <button className="btn-secondary btn-sm" onClick={() => setPage('mothers')}>View All</button>
        </div>
        <div className="table-responsive">
          <table className="modern-table">
            <thead>
              <tr>
                <th>Mother Name</th>
                <th>Week</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {(stats.recentMothers || []).map((m) => (
                <tr
                  key={m.motherId}
                  style={{ cursor: 'pointer' }}
                  onClick={() => {
                    setSelectedMother(m.motherId);
                    setPage('patient-dossier');
                  }}
                >
                  <td>
                    <div style={{ fontWeight: 700, color: 'var(--slate-900)' }}>{m.name}</div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)' }}>{m.phone}</div>
                  </td>
                  <td>
                    <span style={{ fontWeight: 600 }}>Week {m.currentWeek || '—'}</span>
                  </td>
                  <td><StatusBadge status={m.pregnancyStatus || m.riskLevel} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   NEW OPTION: HIGH-RISK MOTHER RADAR (Triage & Emergency Alert Center)
   ═══════════════════════════════════════════════════════════════════════════ */
function HighRiskRadar({ setPage, setSelectedMother, onBack, isAdmin, user }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [mothers, setMothers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [alertSentId, setAlertSentId] = useState(null);
  const [sendingAlertId, setSendingAlertId] = useState(null);
  const hasLoadedRef = useRef(false);

  const loadRadar = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    const fetchPromise = isAdmin
      ? api.getMothers()
      : api.doctorPatients(user?.doctor_id);
    fetchPromise
      .then((all) => {
        const highRisk = (Array.isArray(all) ? all : []).filter(
          (m) =>
            m.pregnancyStatus === 'High Risk' ||
            m.riskLevel === 'High Risk' ||
            m.riskLevel === 'Critical'
        );
        setMothers(highRisk);
      })
      .catch((err) => {
        setLoadError(err?.message || 'Unable to load high-risk surveillance data.');
        if (!hasLoadedRef.current) setMothers([]);
      })
      .finally(() => {
        hasLoadedRef.current = true;
        setLoading(false);
      });
  }, [isAdmin, user?.doctor_id]);

  useEffect(() => {
    loadRadar();
  }, [loadRadar, refreshKey]);

  const triggerUrgentAlert = async (m) => {
    setSendingAlertId(m.motherId);
    try {
      await api.sendNotification({
        motherId: m.motherId,
        title: `URGENT CLINICAL ALERT: ${m.name}`,
        message: `Immediate blood pressure and fetal well-being evaluation requested for ${m.name}. PHM ${m.midwifeName || 'Assigned Nurse'} notified.`,
        type: 'Urgent Alert',
      });
      toast.success('Urgent Alert Dispatched', `Notification sent for ${m.name}.`);
      setAlertSentId(m.motherId);
      setTimeout(() => setAlertSentId(null), 3000);
    } catch (err) {
      toast.error('Alert Failed', err?.message || 'Could not dispatch urgent clinical alert.');
    } finally {
      setSendingAlertId(null);
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><AlertTriangle size={28} color="var(--rose-600)" /> High-Risk Mother Radar & Triage</h1>
          <p>Prioritized clinical surveillance for preeclampsia, gestational hypertension, and critical cases</p>
        </div>
        <button className="btn-secondary" onClick={onBack || (() => setPage('dashboard'))}>
          <ArrowLeft size={16} /> Back to Dashboard
        </button>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError ? (
        <ErrorState message={loadError} onRetry={loadRadar} />
      ) : mothers.length === 0 ? (
        <div className="card-modern">
          <div className="empty-state-box">
            <CheckCircle2 size={48} color="var(--emerald-500)" className="empty-icon" />
            <h3>No Critical Patients Under Watch</h3>
            <p>All monitored pregnancies currently exhibit stable vitals.</p>
          </div>
        </div>
      ) : (
        <div className="radar-grid">
          {mothers.map((m) => (
            <div className="radar-card" key={m.motherId}>
              <div className="radar-card-accent" />
              <div className="radar-card-header">
                <div>
                  <h3>{m.name}</h3>
                  <p style={{ fontSize: '0.8rem', color: 'var(--slate-500)' }}>Blood Group: <strong>{m.bloodGroup || 'O+'}</strong></p>
                </div>
                <StatusBadge status="High Risk" />
              </div>

              <div className="radar-reason-box">
                <p>⚠️ {m.riskReason || 'Gestational Hypertension / Borderline Amniotic Fluid Index'}</p>
              </div>

              <div className="radar-vitals-row">
                <div>Gestational: <strong>Week {m.currentWeek}</strong></div>
                <div>Due Date: <strong>{m.dueDate}</strong></div>
              </div>

              <div style={{ fontSize: '0.82rem', color: 'var(--slate-600)', marginBottom: '1.25rem' }}>
                <MapPin size={14} style={{ display: 'inline', marginRight: 4 }} />
                {m.address}
              </div>

              <div className="btn-group" style={{ width: '100%', justifyContent: 'space-between' }}>
                <button
                  className="btn-secondary btn-sm"
                  onClick={() => {
                    setSelectedMother(m.motherId);
                    setPage('patient-dossier');
                  }}
                >
                  <FileText size={14} /> Open Chart
                </button>

                <button
                  className="btn-primary btn-sm"
                  onClick={() => triggerUrgentAlert(m)}
                  disabled={alertSentId === m.motherId || sendingAlertId === m.motherId}
                >
                  <Send size={14} />
                  {sendingAlertId === m.motherId
                    ? 'Sending...'
                    : alertSentId === m.motherId
                      ? 'Alert Dispatched!'
                      : 'Send Urgent Alert'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   ADMIN MOTHERS DIRECTORY & MIDWIFE ALLOCATION
   ═══════════════════════════════════════════════════════════════════════════ */
function AdminMothers({ setPage, setSelectedMother, onOpenNewMother, onBack, isAdmin, user, searchQuery }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [midwives, setMidwives] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [assignModal, setAssignModal] = useState(null); // mother object
  const [selectedMidwifeId, setSelectedMidwifeId] = useState('');
  const [assignError, setAssignError] = useState('');
  const [assigning, setAssigning] = useState(false);
  const [statusFilter, setStatusFilter] = useState('All');
  const [localSearch, setLocalSearch] = useState('');
  const [viewMother, setViewMother] = useState(null);
  const [confirmDeleteMother, setConfirmDeleteMother] = useState(null);
  const hasLoadedRef = useRef(false);

  const load = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    if (isAdmin) {
      Promise.all([api.getMothers(), api.getMidwives()])
        .then(([mList, midList]) => {
          setData(Array.isArray(mList) ? mList : []);
          setMidwives(Array.isArray(midList) ? midList : []);
        })
        .catch((err) => {
          setLoadError(err?.message || 'Unable to load mothers directory.');
          if (!hasLoadedRef.current) {
            setData([]);
            setMidwives([]);
          }
        })
        .finally(() => {
          hasLoadedRef.current = true;
          setLoading(false);
        });
    } else {
      api.doctorPatients(user?.doctor_id)
        .then((mList) => {
          setData(Array.isArray(mList) ? mList : []);
        })
        .catch((err) => {
          setLoadError(err?.message || 'Unable to load assigned patients.');
          if (!hasLoadedRef.current) setData([]);
        })
        .finally(() => {
          hasLoadedRef.current = true;
          setLoading(false);
        });
    }
  }, [isAdmin, user?.doctor_id]);

  useEffect(() => {
    load();
  }, [load, refreshKey]);

  const handleAssignSave = async () => {
    if (!selectedMidwifeId) {
      setAssignError('Please select a Public Health Midwife.');
      return;
    }
    setAssignError('');
    setAssigning(true);
    try {
      await api.assignMidwife(assignModal.motherId, Number(selectedMidwifeId));
      toast.success('Midwife Assigned', `Public Health Midwife assigned to ${assignModal.name}.`);
      setAssignModal(null);
      load();
    } catch (e) {
      toast.error('Assignment Failed', e?.message || 'Unable to assign midwife.');
    } finally {
      setAssigning(false);
    }
  };

  const handleDeleteMother = async () => {
    if (!isAdmin || !confirmDeleteMother) return;
    try {
      await api.deleteMother(confirmDeleteMother.motherId);
      toast.info('Mother Removed', `${confirmDeleteMother.name} has been removed from MotherCare+.`);
      setConfirmDeleteMother(null);
      load();
    } catch (e) {
      toast.error('Delete Failed', e.message || 'Unable to delete mother record.');
    }
  };

  const q = (localSearch || searchQuery || '').toLowerCase();
  const filteredData = data.filter((m) => {
    const matchesQuery = !q ||
      (m.name || '').toLowerCase().includes(q) ||
      (m.phone || '').includes(q) ||
      (m.address || '').toLowerCase().includes(q);
    const status = m.pregnancyStatus || m.riskLevel || 'Active';
    const matchesStatus = statusFilter === 'All' || status === statusFilter || (statusFilter === 'High Risk' && m.riskLevel === 'Critical');
    return matchesQuery && matchesStatus;
  });

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Users size={28} color="var(--rose-500)" /> {isAdmin ? 'Registered Mothers Directory' : 'My Assigned Patients'}</h1>
          <p>Complete maternal database with gestation tracking and midwife assignments</p>
        </div>
        <div className="btn-group">
          {onBack && (
            <button className="btn-secondary" onClick={onBack}>
              <ArrowLeft size={16} /> Back
            </button>
          )}
          <button className="btn-primary" onClick={onOpenNewMother}>
            <Plus size={16} /> Register New Mother
          </button>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError && data.length === 0 ? (
        <ErrorState message={loadError} onRetry={load} />
      ) : (
        <div className="card-modern">
          <div className="table-toolbar">
            <div className="filter-pills">
              {['All', 'Active', 'High Risk'].map((st) => (
                <button
                  key={st}
                  className={`filter-pill ${statusFilter === st ? 'active' : ''}`}
                  onClick={() => setStatusFilter(st)}
                >
                  {st}
                </button>
              ))}
            </div>
            <div style={{ position: 'relative', minWidth: 230 }}>
              <Search size={14} style={{ position: 'absolute', left: 10, top: '50%', transform: 'translateY(-50%)', color: 'var(--slate-400)' }} />
              <input
                value={localSearch}
                onChange={(e) => setLocalSearch(e.target.value)}
                placeholder="Filter by name, phone, address..."
                style={{ width: '100%', padding: '0.45rem 0.75rem 0.45rem 2rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--slate-200)', fontSize: '0.82rem' }}
              />
            </div>
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Mother Name & Contact</th>
                  <th>Address & Ward</th>
                  <th>Gestation</th>
                  <th>Due Date</th>
                  <th>Risk Status</th>
                  <th>Public Health Midwife</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredData.length === 0 ? (
                  <tr>
                    <td colSpan={7} style={{ textAlign: 'center', padding: '2.5rem', color: 'var(--slate-400)' }}>
                      No matching mothers found.
                    </td>
                  </tr>
                ) : filteredData.map((m) => (
                  <tr key={m.motherId}>
                    <td
                      style={{ cursor: 'pointer' }}
                      onClick={() => {
                        setSelectedMother(m.motherId);
                        setPage('patient-dossier');
                      }}
                    >
                      <div style={{ fontWeight: 700, color: 'var(--rose-600)' }}>{m.name}</div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)' }}>{m.phone}</div>
                    </td>
                    <td>{m.address}</td>
                    <td><strong>Week {m.currentWeek || '—'}</strong></td>
                    <td>{m.dueDate || '—'}</td>
                    <td><StatusBadge status={m.pregnancyStatus || m.riskLevel} /></td>
                    <td>
                      {m.midwifeName ? (
                        <span style={{ fontWeight: 600, color: 'var(--slate-800)' }}>{m.midwifeName}</span>
                      ) : (
                        <span className="badge-pill gray">Unassigned</span>
                      )}
                    </td>
                    <td>
                      <div className="btn-group">
                        <button
                          className="btn-secondary btn-sm"
                          onClick={() => setViewMother(m)}
                          title="View Mother Profile"
                        >
                          <Eye size={14} /> Profile
                        </button>
                        <button
                          className="btn-secondary btn-sm"
                          onClick={() => {
                            setSelectedMother(m.motherId);
                            setPage('patient-dossier');
                          }}
                        >
                          <FileText size={14} /> Dossier
                        </button>
                        <button
                          className="btn-indigo btn-sm"
                          onClick={() => {
                            setAssignModal(m);
                            setSelectedMidwifeId(m.midwifeId || '');
                          }}
                        >
                          <HeartPulse size={14} /> Assign
                        </button>
                        {isAdmin && (
                          <button
                            className="btn-secondary btn-sm"
                            style={{ color: 'var(--rose-600)' }}
                            onClick={() => setConfirmDeleteMother(m)}
                            title="Delete Mother"
                          >
                            <Trash2 size={14} /> Delete
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Midwife Allocation Modal */}
      {assignModal && (
        <Modal
          title={`Assign Public Health Midwife to ${assignModal.name}`}
          onClose={() => { setAssignModal(null); setAssignError(''); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setAssignModal(null); setAssignError(''); }}>Cancel</button>
              <button className="btn-primary" onClick={handleAssignSave} disabled={assigning}>
                {assigning ? 'Assigning...' : 'Confirm Assignment'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Select Field Public Health Midwife (PHM) *</label>
            <select
              value={selectedMidwifeId}
              className={assignError ? 'input-error' : ''}
              onChange={(e) => { setSelectedMidwifeId(e.target.value); setAssignError(''); }}
            >
              <option value="">Select a midwife...</option>
              {midwives.map((mid) => (
                <option key={mid.midwifeId} value={mid.midwifeId}>
                  {mid.name} — ({mid.area})
                </option>
              ))}
            </select>
            {assignError && <span className="field-error">{assignError}</span>}
          </div>
        </Modal>
      )}

      {/* View Mother Profile Modal */}
      {viewMother && (
        <Modal
          title="Mother Profile"
          onClose={() => setViewMother(null)}
          footer={
            <>
              <button className="btn-secondary" onClick={() => setViewMother(null)}>Close</button>
              <button
                className="btn-primary"
                onClick={() => {
                  const id = viewMother.motherId;
                  setViewMother(null);
                  setSelectedMother(id);
                  setPage('patient-dossier');
                }}
              >
                <FileText size={15} /> Open Clinical Dossier
              </button>
            </>
          }
        >
          <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
            <AvatarCircle
              name={viewMother.name}
              photoUrl={viewMother.photoUrl}
              size={72}
              fontSize="1.75rem"
              style={{ margin: '0 auto 0.75rem', boxShadow: 'var(--shadow-rose)' }}
            />
            <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginBottom: '0.75rem' }}>
              <label className="btn-secondary btn-sm" style={{ cursor: 'pointer', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                <Camera size={13} /> {viewMother.photoUrl ? 'Change Photo' : 'Add Photo'}
                <input
                  type="file"
                  accept="image/*"
                  style={{ display: 'none' }}
                  onChange={async (e) => {
                    const file = e.target.files?.[0];
                    if (!file) return;
                    const fileErr = validateImageFile(file);
                    if (fileErr) {
                      toast.error('Invalid Image', fileErr);
                      e.target.value = '';
                      return;
                    }
                    try {
                      const dataUrl = await readImageAsDataUrl(file);
                      await api.updateMotherPhoto(viewMother.motherId, dataUrl);
                      setViewMother((prev) => prev ? { ...prev, photoUrl: dataUrl } : prev);
                      setData((prev) => prev.map((m) => m.motherId === viewMother.motherId ? { ...m, photoUrl: dataUrl } : m));
                      toast.success('Photo Updated', `Profile photo saved to database for ${viewMother.name}.`);
                    } catch (err) {
                      toast.error('Upload Failed', err?.message || 'Could not save profile photo to database.');
                    }
                  }}
                />
              </label>
              {viewMother.photoUrl && (
                <button
                  type="button"
                  className="btn-secondary btn-sm"
                  style={{ color: 'var(--rose-600)' }}
                  onClick={async () => {
                    try {
                      await api.updateMotherPhoto(viewMother.motherId, '');
                      setViewMother((prev) => prev ? { ...prev, photoUrl: '' } : prev);
                      setData((prev) => prev.map((m) => m.motherId === viewMother.motherId ? { ...m, photoUrl: '' } : m));
                      toast.success('Photo Removed', `Profile photo removed for ${viewMother.name}.`);
                    } catch {
                      toast.error('Remove Failed', 'Could not remove profile photo.');
                    }
                  }}
                >
                  Remove
                </button>
              )}
            </div>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--slate-900)' }}>{viewMother.name}</h3>
            <div style={{ marginTop: '0.4rem', display: 'inline-flex' }}>
              <StatusBadge status={viewMother.pregnancyStatus || viewMother.riskLevel || 'Active'} />
            </div>
          </div>

          <div
            style={{
              background: 'var(--slate-50)',
              padding: '1.25rem',
              borderRadius: 'var(--radius-md)',
              display: 'grid',
              gridTemplateColumns: '1fr 1fr',
              gap: '1rem',
              fontSize: '0.88rem',
            }}
          >
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Email Address</span>
              <strong>{viewMother.email || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Contact Phone</span>
              <strong>{viewMother.phone || '—'}</strong>
            </div>
            <div style={{ gridColumn: 'span 2' }}>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Residential Address</span>
              <strong>{viewMother.address || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Date of Birth</span>
              <strong>{viewMother.dateOfBirth || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>NIC Number</span>
              <strong>{viewMother.nic || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Blood Group</span>
              <strong>{viewMother.bloodGroup || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Gestation Week</span>
              <strong>{viewMother.currentWeek ? `Week ${viewMother.currentWeek}` : '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Expected Due Date</span>
              <strong>{viewMother.dueDate || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Assigned Public Health Midwife</span>
              <strong>{viewMother.midwifeName || 'Unassigned'}</strong>
            </div>
          </div>
        </Modal>
      )}

      {/* Delete Registered Mother Confirmation Modal */}
      {isAdmin && confirmDeleteMother && (
        <ConfirmModal
          title="Delete Registered Mother"
          message={`Are you sure you want to permanently remove ${confirmDeleteMother.name}? This action cannot be undone.`}
          confirmLabel="Delete Mother"
          onConfirm={handleDeleteMother}
          onCancel={() => setConfirmDeleteMother(null)}
        />
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   CRUD PAGE HELPER (Doctors, Midwives)
   ═══════════════════════════════════════════════════════════════════════════ */
function CrudPage({ title, icon: Icon, fetchFn, createFn, updateFn, deleteFn, columns, formFields, idKey, onBack, allowEdit = true, allowPasswordReset = false }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [modal, setModal] = useState(null); // null | 'add' | item
  const [viewItem, setViewItem] = useState(null); // null | item
  const [confirmDeleteId, setConfirmDeleteId] = useState(null);
  const [resetPasswordItem, setResetPasswordItem] = useState(null);
  const [resetPasswordForm, setResetPasswordForm] = useState({ password: '', confirmPassword: '' });
  const [resetPasswordErrors, setResetPasswordErrors] = useState({});
  const [resettingPassword, setResettingPassword] = useState(false);
  const [form, setForm] = useState({});
  const [formErrors, setFormErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const hasLoadedRef = useRef(false);

  const load = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    fetchFn()
      .then((d) => {
        setData(Array.isArray(d) ? d : []);
        hasLoadedRef.current = true;
        setLoading(false);
      })
      .catch((err) => {
        setLoadError(err?.message || `Unable to load ${title.toLowerCase()}.`);
        hasLoadedRef.current = true;
        setLoading(false);
      });
  }, [fetchFn, title]);

  useEffect(() => {
    load();
  }, [load, refreshKey]);

  const openAdd = () => {
    setForm({});
    setFormErrors({});
    setModal('add');
  };
  const openEdit = (item) => {
    if (!allowEdit) return;
    setForm({ ...item, password: '', confirmPassword: '' });
    setFormErrors({});
    setModal(item);
  };
  const close = () => {
    setModal(null);
    setForm({});
    setFormErrors({});
  };

  const save = async () => {
    const isMidwife = idKey === 'midwifeId';
    const errs = validateStaffForm(form, isMidwife, modal === 'add');
    if (Object.keys(errs).length > 0) {
      setFormErrors(errs);
      return;
    }
    setFormErrors({});
    setSaving(true);
    try {
      const { confirmPassword: _confirmPassword, ...restForm } = form;
      const payload = {
        ...restForm,
        name: form.name.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
      };
      if (modal === 'add') {
        await createFn(payload);
        toast.success(`${title.slice(0, -1)} Registered`, `New ${title.slice(0, -1).toLowerCase()} added successfully.`);
      } else {
        if (!allowEdit) return;
        await updateFn(modal[idKey], payload);
        toast.success('Profile Updated', `${title.slice(0, -1)} profile updated successfully.`);
      }
      close();
      load();
    } catch (err) {
      toast.error('Save Failed', err?.message || `Unable to save ${title.slice(0, -1).toLowerCase()}.`);
    } finally {
      setSaving(false);
    }
  };

  const remove = (id) => {
    setConfirmDeleteId(id);
  };

  const confirmRemove = async () => {
    if (!confirmDeleteId) return;
    try {
      await deleteFn(confirmDeleteId);
      toast.info(`${title.slice(0, -1)} Removed`, `The ${title.slice(0, -1).toLowerCase()} profile has been removed.`);
      setConfirmDeleteId(null);
      load();
    } catch (err) {
      toast.error('Delete Failed', err?.message || `Unable to remove ${title.slice(0, -1).toLowerCase()}.`);
    }
  };

  const openResetPassword = (item) => {
    setResetPasswordItem(item);
    setResetPasswordForm({ password: '', confirmPassword: '' });
    setResetPasswordErrors({});
  };

  const handleResetPassword = async () => {
    if (!resetPasswordItem) return;
    const pwd = resetPasswordForm.password.trim();
    const errs = {};
    if (pwd.length < 6) {
      errs.password = 'Password must be at least 6 characters.';
    }
    if (pwd !== resetPasswordForm.confirmPassword.trim()) {
      errs.confirmPassword = 'Passwords do not match.';
    }
    if (Object.keys(errs).length > 0) {
      setResetPasswordErrors(errs);
      return;
    }
    setResetPasswordErrors({});
    setResettingPassword(true);
    try {
      await updateFn(resetPasswordItem[idKey], { ...resetPasswordItem, password: pwd });
      toast.success('Password Reset', `Password updated for ${resetPasswordItem.name}.`);
      setResetPasswordItem(null);
      setResetPasswordForm({ password: '', confirmPassword: '' });
      load();
    } catch (e) {
      toast.error('Reset Failed', e.message || 'Unable to reset password.');
    } finally {
      setResettingPassword(false);
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Icon size={28} color="var(--rose-500)" /> {title} Management</h1>
          <p>Register, inspect clinical credentials, and update healthcare personnel profiles</p>
        </div>
        <div className="btn-group">
          {onBack && (
            <button className="btn-secondary" onClick={onBack}>
              <ArrowLeft size={16} /> Back
            </button>
          )}
          <button className="btn-primary" onClick={openAdd}>
            <Plus size={16} /> Add New {title.slice(0, -1)}
          </button>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError && data.length === 0 ? (
        <ErrorState message={loadError} onRetry={load} />
      ) : (
        <div className="card-modern">
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  {columns.map((c) => (
                    <th key={c.key}>{c.label}</th>
                  ))}
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.map((item) => (
                  <tr key={item[idKey]}>
                    {columns.map((c) => (
                      <td key={c.key}>{c.render ? c.render(item) : item[c.key]}</td>
                    ))}
                    <td>
                      <div className="btn-group">
                        <button className="btn-secondary btn-sm" onClick={() => setViewItem(item)} title="View Complete Profile">
                          <Eye size={14} /> Profile
                        </button>
                        {allowEdit && (
                          <button className="btn-secondary btn-sm" onClick={() => openEdit(item)} title="Edit Profile Details">
                            <Edit3 size={14} /> Edit
                          </button>
                        )}
                        {allowPasswordReset && (
                          <button className="btn-secondary btn-sm" onClick={() => openResetPassword(item)} title="Reset Portal Password">
                            <KeyRound size={14} /> Reset Password
                          </button>
                        )}
                        <button className="btn-secondary btn-sm" style={{ color: 'var(--rose-600)' }} onClick={() => remove(item[idKey])}>
                          <Trash2 size={14} /> Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* View Complete Profile Modal */}
      {viewItem && (
        <Modal
          title={`${title.slice(0, -1)} Profile`}
          onClose={() => setViewItem(null)}
          footer={
            <>
              <button className="btn-secondary" onClick={() => setViewItem(null)}>Close</button>
              {allowEdit && (
                <button
                  className="btn-primary"
                  onClick={() => {
                    const it = viewItem;
                    setViewItem(null);
                    openEdit(it);
                  }}
                >
                  <Edit3 size={15} /> Edit Profile
                </button>
              )}
            </>
          }
        >
          <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
            <AvatarCircle
              name={viewItem.name}
              photoUrl={viewItem.photoUrl || viewItem.profileImage}
              size={72}
              fontSize="1.75rem"
              style={{ margin: '0 auto 0.75rem', boxShadow: 'var(--shadow-rose)' }}
            />
            {allowEdit && (
              <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginBottom: '0.75rem' }}>
                <label className="btn-secondary btn-sm" style={{ cursor: 'pointer', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                  <Camera size={13} /> {(viewItem.photoUrl || viewItem.profileImage) ? 'Change Photo' : 'Add Photo'}
                  <input
                    type="file"
                    accept="image/*"
                    style={{ display: 'none' }}
                    onChange={async (e) => {
                      const file = e.target.files?.[0];
                      if (!file) return;
                      const fileErr = validateImageFile(file);
                      if (fileErr) {
                        toast.error('Invalid Image', fileErr);
                        e.target.value = '';
                        return;
                      }
                      try {
                        const dataUrl = await readImageAsDataUrl(file);
                        const photoField = idKey === 'midwifeId' ? 'profileImage' : 'photoUrl';
                        const updatedPayload = { ...viewItem, [photoField]: dataUrl };
                        await updateFn(viewItem[idKey], updatedPayload);
                        setViewItem((prev) => prev ? { ...prev, [photoField]: dataUrl } : prev);
                        setData((prev) => prev.map((it) => it[idKey] === viewItem[idKey] ? { ...it, [photoField]: dataUrl } : it));
                        toast.success('Photo Updated', `Profile photo saved to database for ${viewItem.name}.`);
                      } catch (err) {
                        toast.error('Upload Failed', err?.message || 'Could not save profile photo to database.');
                      }
                    }}
                  />
                </label>
                {(viewItem.photoUrl || viewItem.profileImage) && (
                  <button
                    type="button"
                    className="btn-secondary btn-sm"
                    style={{ color: 'var(--rose-600)' }}
                    onClick={async () => {
                      try {
                        const photoField = idKey === 'midwifeId' ? 'profileImage' : 'photoUrl';
                        const updatedPayload = { ...viewItem, [photoField]: '' };
                        await updateFn(viewItem[idKey], updatedPayload);
                        setViewItem((prev) => prev ? { ...prev, [photoField]: '' } : prev);
                        setData((prev) => prev.map((it) => it[idKey] === viewItem[idKey] ? { ...it, [photoField]: '' } : it));
                        toast.success('Photo Removed', `Profile photo removed for ${viewItem.name}.`);
                      } catch {
                        toast.error('Remove Failed', 'Could not remove profile photo.');
                      }
                    }}
                  >
                    Remove
                  </button>
                )}
              </div>
            )}
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--slate-900)' }}>{viewItem.name}</h3>
            <span className="badge-pill active" style={{ marginTop: '0.4rem', display: 'inline-flex' }}>
              {viewItem.specialization || viewItem.area || 'Verified Clinical Staff'}
            </span>
          </div>

          <div
            style={{
              background: 'var(--slate-50)',
              padding: '1.25rem',
              borderRadius: 'var(--radius-md)',
              display: 'grid',
              gridTemplateColumns: '1fr 1fr',
              gap: '1rem',
              fontSize: '0.88rem',
            }}
          >
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Official Email</span>
              <strong>{viewItem.email || '—'}</strong>
            </div>
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Contact Phone</span>
              <strong>{viewItem.phone || '—'}</strong>
            </div>
            {viewItem.specialization && (
              <div style={{ gridColumn: 'span 2' }}>
                <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Clinical Specialization</span>
                <strong>{viewItem.specialization}</strong>
              </div>
            )}
            {viewItem.area && (
              <div style={{ gridColumn: 'span 2' }}>
                <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Assigned Public Health Area / MOH Ward</span>
                <strong>{viewItem.area}</strong>
              </div>
            )}
            <div>
              <span style={{ color: 'var(--slate-500)', fontSize: '0.75rem', display: 'block' }}>Portal Status</span>
              <span style={{ color: 'var(--emerald-600)', fontWeight: 700 }}>● Active & Registered</span>
            </div>
          </div>
        </Modal>
      )}

      {/* Add / Edit Profile Modal */}
      {modal !== null && (modal === 'add' || allowEdit) && (
        <Modal
          title={modal === 'add' ? `Register New ${title.slice(0, -1)}` : `Update ${title.slice(0, -1)} Profile`}
          onClose={close}
          footer={
            <>
              <button className="btn-secondary" onClick={close}>Cancel</button>
              <button className="btn-primary" onClick={save} disabled={saving}>
                {saving ? 'Saving...' : modal === 'add' ? 'Save & Register' : 'Save Changes'}
              </button>
            </>
          }
        >
          {formFields.map((f) => (
            <div className="form-group" key={f.key}>
              <label>{f.label}</label>
              <input
                type={f.type || 'text'}
                value={form[f.key] || ''}
                placeholder={f.placeholder || ''}
                className={formErrors[f.key] ? 'input-error' : ''}
                onChange={(e) => {
                  const val = e.target.value;
                  setForm((p) => ({ ...p, [f.key]: val }));
                  if (formErrors[f.key]) {
                    setFormErrors((prev) => {
                      const next = { ...prev };
                      delete next[f.key];
                      return next;
                    });
                  }
                }}
              />
              {formErrors[f.key] && <span className="field-error">{formErrors[f.key]}</span>}
            </div>
          ))}
        </Modal>
      )}

      {confirmDeleteId && (
        <ConfirmModal
          title={`Remove ${title.slice(0, -1)}`}
          message={`Are you sure you want to remove this ${title.slice(0, -1).toLowerCase()} profile? This action cannot be undone.`}
          onConfirm={confirmRemove}
          onCancel={() => setConfirmDeleteId(null)}
        />
      )}

      {allowPasswordReset && resetPasswordItem && (
        <Modal
          title={`Reset Password — ${resetPasswordItem.name}`}
          onClose={() => setResetPasswordItem(null)}
          footer={
            <>
              <button className="btn-secondary" onClick={() => setResetPasswordItem(null)}>Cancel</button>
              <button className="btn-primary" onClick={handleResetPassword} disabled={resettingPassword}>
                {resettingPassword ? 'Resetting...' : 'Reset Password'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>New Password *</label>
            <input
              type="password"
              value={resetPasswordForm.password}
              className={resetPasswordErrors.password ? 'input-error' : ''}
              onChange={(e) => {
                setResetPasswordForm((p) => ({ ...p, password: e.target.value }));
                setResetPasswordErrors((p) => ({ ...p, password: '' }));
              }}
              placeholder="Minimum 6 characters"
            />
            {resetPasswordErrors.password && <span className="field-error">{resetPasswordErrors.password}</span>}
          </div>
          <div className="form-group">
            <label>Confirm New Password *</label>
            <input
              type="password"
              value={resetPasswordForm.confirmPassword}
              className={resetPasswordErrors.confirmPassword ? 'input-error' : ''}
              onChange={(e) => {
                setResetPasswordForm((p) => ({ ...p, confirmPassword: e.target.value }));
                setResetPasswordErrors((p) => ({ ...p, confirmPassword: '' }));
              }}
              placeholder="Re-enter new password"
            />
            {resetPasswordErrors.confirmPassword && <span className="field-error">{resetPasswordErrors.confirmPassword}</span>}
          </div>
        </Modal>
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   APPOINTMENTS VIEW (Admin & Doctor shared workflow)
   ═══════════════════════════════════════════════════════════════════════════ */
function AppointmentsView({ isAdmin, user, setPage, setSelectedMother, setSelectedAppointment, onBack, searchQuery }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [newAppModal, setNewAppModal] = useState(false);
  const [mothers, setMothers] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [appForm, setAppForm] = useState({ motherId: '', doctorId: '', appointmentDate: '', appointmentTime: '', reason: '' });
  const [appErrors, setAppErrors] = useState({});
  const [creatingApp, setCreatingApp] = useState(false);
  const [updatingStatusId, setUpdatingStatusId] = useState(null);
  const [statusFilter, setStatusFilter] = useState('All');
  const [localSearch, setLocalSearch] = useState('');
  const hasLoadedRef = useRef(false);

  const load = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    const fetcher = isAdmin ? api.getAdminAppointments : () => api.doctorAppointments(user.doctor_id);
    fetcher()
      .then((d) => {
        setData(Array.isArray(d) ? d : []);
        hasLoadedRef.current = true;
        setLoading(false);
      })
      .catch((err) => {
        setLoadError(err?.message || 'Unable to load appointments.');
        hasLoadedRef.current = true;
        setLoading(false);
      });
  }, [isAdmin, user]);

  useEffect(() => {
    load();
  }, [load, refreshKey]);

  useEffect(() => {
    if (isAdmin && newAppModal) {
      Promise.all([api.getMothers(), api.getDoctors()])
        .then(([mList, dList]) => {
          setMothers(Array.isArray(mList) ? mList : []);
          setDoctors(Array.isArray(dList) ? dList : []);
        })
        .catch((err) => {
          toast.error('Load Failed', err?.message || 'Could not load mothers or doctors list.');
        });
    }
  }, [isAdmin, newAppModal, toast]);

  const updateStatus = async (id, status) => {
    setUpdatingStatusId(id);
    try {
      const updater = isAdmin ? api.updateAdminAppointmentStatus : api.updateAppointmentStatus;
      await updater(id, status);
      toast.success(`Appointment ${status}`, `Clinical appointment status updated to ${status}.`);
      load();
    } catch (err) {
      toast.error('Update Failed', err?.message || 'Unable to update appointment status.');
    } finally {
      setUpdatingStatusId(null);
    }
  };

  const handleCreateAppointment = async () => {
    if (!isAdmin) return;
    const errs = {};
    if (!appForm.motherId) errs.motherId = 'Please select a patient (mother).';
    if (!appForm.doctorId) errs.doctorId = 'Please select a consultant doctor.';
    if (!appForm.appointmentDate) {
      errs.appointmentDate = 'Appointment date is required.';
    } else if (!isTodayOrFutureDate(appForm.appointmentDate)) {
      errs.appointmentDate = 'Appointment date cannot be in the past.';
    }
    if (!appForm.appointmentTime) errs.appointmentTime = 'Appointment time is required.';
    if (!appForm.reason || !appForm.reason.trim()) {
      errs.reason = 'Clinical reason is required.';
    } else if (appForm.reason.trim().length < 3) {
      errs.reason = 'Reason must be at least 3 characters.';
    }

    if (Object.keys(errs).length > 0) {
      setAppErrors(errs);
      return;
    }
    setAppErrors({});
    setCreatingApp(true);
    try {
      await api.createAppointment({ ...appForm, reason: appForm.reason.trim() });
      toast.success('Appointment Scheduled', 'New clinical appointment added to the schedule.');
      setNewAppModal(false);
      setAppForm({ motherId: '', doctorId: '', appointmentDate: '', appointmentTime: '', reason: '' });
      load();
    } catch (err) {
      toast.error('Scheduling Failed', err?.message || 'Unable to schedule appointment.');
    } finally {
      setCreatingApp(false);
    }
  };

  const q = (localSearch || searchQuery || '').toLowerCase();
  const filteredData = data.filter((a) => {
    const matchesQuery = !q ||
      (a.motherName || '').toLowerCase().includes(q) ||
      (a.doctorName || '').toLowerCase().includes(q) ||
      (a.reason || '').toLowerCase().includes(q);
    const matchesStatus = statusFilter === 'All' || a.status === statusFilter;
    return matchesQuery && matchesStatus;
  });

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Calendar size={28} color="var(--sky-500)" /> Clinical Appointments Management</h1>
          <p>Approve consultations, manage prenatal examination schedules, and diagnostic reviews</p>
        </div>
        <div className="btn-group">
          {onBack && (
            <button className="btn-secondary" onClick={onBack}>
              <ArrowLeft size={16} /> Back
            </button>
          )}
          {isAdmin && (
            <button className="btn-primary" onClick={() => setNewAppModal(true)}>
              <Plus size={16} /> New Appointment
            </button>
          )}
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError && data.length === 0 ? (
        <ErrorState message={loadError} onRetry={load} />
      ) : (
        <div className="card-modern">
          <div className="table-toolbar">
            <div className="filter-pills">
              {['All', 'Pending', 'Confirmed', 'Completed', 'Cancelled'].map((st) => (
                <button
                  key={st}
                  className={`filter-pill ${statusFilter === st ? 'active' : ''}`}
                  onClick={() => setStatusFilter(st)}
                >
                  {st}
                </button>
              ))}
            </div>
            <div style={{ position: 'relative', minWidth: 230 }}>
              <Search size={14} style={{ position: 'absolute', left: 10, top: '50%', transform: 'translateY(-50%)', color: 'var(--slate-400)' }} />
              <input
                value={localSearch}
                onChange={(e) => setLocalSearch(e.target.value)}
                placeholder="Filter by mother, doctor, reason..."
                style={{ width: '100%', padding: '0.45rem 0.75rem 0.45rem 2rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--slate-200)', fontSize: '0.82rem' }}
              />
            </div>
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Mother Name</th>
                  <th>Consultant Doctor</th>
                  <th>Date & Time</th>
                  <th>Clinical Reason</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredData.map((a) => (
                  <tr key={a.appointmentId}>
                    <td>
                      <div
                        style={{ fontWeight: 700, color: 'var(--rose-600)', cursor: 'pointer' }}
                        onClick={() => {
                          setSelectedMother(a.motherId);
                          setPage('patient-dossier');
                        }}
                      >
                        {a.motherName}
                      </div>
                    </td>
                    <td>{a.doctorName}</td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{a.appointmentDate}</div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)' }}>{a.appointmentTime}</div>
                    </td>
                    <td style={{ maxWidth: 220 }}>{a.reason}</td>
                    <td><StatusBadge status={a.status} /></td>
                    <td>
                      <div className="btn-group">
                        {a.status === 'Pending' && (
                          <button
                            className="btn-primary btn-sm"
                            style={{ background: 'var(--grad-emerald)' }}
                            disabled={updatingStatusId === a.appointmentId}
                            onClick={() => updateStatus(a.appointmentId, 'Confirmed')}
                          >
                            <Check size={14} /> Approve
                          </button>
                        )}
                        {!isAdmin && a.status === 'Confirmed' && (
                          <button
                            className="btn-indigo btn-sm"
                            onClick={() => {
                              setSelectedAppointment(a);
                              setPage('diagnose');
                            }}
                          >
                            <Stethoscope size={14} /> Diagnose
                          </button>
                        )}
                        {(a.status === 'Pending' || a.status === 'Confirmed') && (
                          <button
                            className="btn-secondary btn-sm"
                            style={{ color: 'var(--rose-600)' }}
                            disabled={updatingStatusId === a.appointmentId}
                            onClick={() => updateStatus(a.appointmentId, 'Cancelled')}
                          >
                            <X size={14} /> Cancel
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* New Appointment Modal */}
      {isAdmin && newAppModal && (
        <Modal
          title="Schedule New Clinical Appointment"
          onClose={() => { setNewAppModal(false); setAppErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setNewAppModal(false); setAppErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={handleCreateAppointment} disabled={creatingApp}>
                {creatingApp ? 'Scheduling...' : 'Create Appointment'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Patient (Mother) *</label>
            <select
              value={appForm.motherId}
              className={appErrors.motherId ? 'input-error' : ''}
              onChange={(e) => { setAppForm((p) => ({ ...p, motherId: e.target.value })); setAppErrors((p) => ({ ...p, motherId: '' })); }}
            >
              <option value="">Select a patient...</option>
              {mothers.map((m) => (
                <option key={m.motherId} value={m.motherId}>{m.name} — {m.phone}</option>
              ))}
            </select>
            {appErrors.motherId && <span className="field-error">{appErrors.motherId}</span>}
          </div>
          <div className="form-group">
            <label>Consultant Doctor *</label>
            <select
              value={appForm.doctorId}
              className={appErrors.doctorId ? 'input-error' : ''}
              onChange={(e) => { setAppForm((p) => ({ ...p, doctorId: e.target.value })); setAppErrors((p) => ({ ...p, doctorId: '' })); }}
            >
              <option value="">Select a doctor...</option>
              {doctors.map((d) => (
                <option key={d.doctorId} value={d.doctorId}>{d.name} — {d.specialization}</option>
              ))}
            </select>
            {appErrors.doctorId && <span className="field-error">{appErrors.doctorId}</span>}
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Appointment Date *</label>
              <input
                type="date"
                value={appForm.appointmentDate}
                className={appErrors.appointmentDate ? 'input-error' : ''}
                onChange={(e) => { setAppForm((p) => ({ ...p, appointmentDate: e.target.value })); setAppErrors((p) => ({ ...p, appointmentDate: '' })); }}
              />
              {appErrors.appointmentDate && <span className="field-error">{appErrors.appointmentDate}</span>}
            </div>
            <div className="form-group">
              <label>Appointment Time *</label>
              <input
                type="time"
                value={appForm.appointmentTime}
                className={appErrors.appointmentTime ? 'input-error' : ''}
                onChange={(e) => { setAppForm((p) => ({ ...p, appointmentTime: e.target.value })); setAppErrors((p) => ({ ...p, appointmentTime: '' })); }}
              />
              {appErrors.appointmentTime && <span className="field-error">{appErrors.appointmentTime}</span>}
            </div>
          </div>
          <div className="form-group">
            <label>Clinical Reason / Purpose *</label>
            <input
              value={appForm.reason}
              className={appErrors.reason ? 'input-error' : ''}
              onChange={(e) => { setAppForm((p) => ({ ...p, reason: e.target.value })); setAppErrors((p) => ({ ...p, reason: '' })); }}
              placeholder="e.g. Routine 28-week prenatal check"
            />
            {appErrors.reason && <span className="field-error">{appErrors.reason}</span>}
          </div>
        </Modal>
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   PATIENT DOSSIER (With 40-Week Timeline, Fruit Comparison & Clinical Chart)
   ═══════════════════════════════════════════════════════════════════════════ */
