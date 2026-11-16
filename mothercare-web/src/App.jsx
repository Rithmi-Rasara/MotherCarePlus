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
function PatientDossier({ motherId, onBack, isAdmin = false }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [d, setD] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [vitalsModal, setVitalsModal] = useState(false);
  const [vitalsForm, setVitalsForm] = useState({
    weight: '',
    bloodPressure: '',
    bloodSugar: '',
    waterIntake: '',
    notes: '',
  });
  const [vitalsErrors, setVitalsErrors] = useState({});
  const [savingVitals, setSavingVitals] = useState(false);

  const [vaccineModal, setVaccineModal] = useState(false);
  const [vaccineForm, setVaccineForm] = useState({
    vaccineName: '',
    vaccinationDate: new Date().toISOString().slice(0, 10),
    nextDate: '',
    status: 'Scheduled',
  });
  const [vaccineErrors, setVaccineErrors] = useState({});
  const [savingVaccine, setSavingVaccine] = useState(false);

  const [growthModal, setGrowthModal] = useState(false);
  const [growthForm, setGrowthForm] = useState({
    week: '',
    weight: '',
    length: '',
    notes: '',
  });
  const [growthErrors, setGrowthErrors] = useState({});
  const [savingGrowth, setSavingGrowth] = useState(false);
  const [updatingRisk, setUpdatingRisk] = useState(false);

  const loadDossier = useCallback(() => {
    setLoadError('');
    api.patientDossier(motherId)
      .then(setD)
      .catch((err) => setLoadError(err?.message || 'Unable to load patient clinical dossier.'));
  }, [motherId]);

  useEffect(() => {
    loadDossier();
  }, [loadDossier, refreshKey]);

  if (loadError && !d) return <ErrorState message={loadError} onRetry={loadDossier} />;
  if (!d) return <LoadingSpinner />;

  const m = d.mother;
  const currentWeek = d.pregnancy ? d.pregnancy.currentWeek : 24;
  const babySize = getBabySize(currentWeek);
  const progressPercent = Math.min(100, Math.round((currentWeek / 40) * 100));
  const latestRecord = (d.healthRecords && d.healthRecords[0]) || {};

  const handleSaveVitals = async () => {
    if (isAdmin) return;
    const errs = {};
    const weightVal = String(vitalsForm.weight || '').trim();
    const bpVal = String(vitalsForm.bloodPressure || '').trim();

    if (!weightVal && !bpVal) {
      errs.weight = 'Enter maternal weight or blood pressure.';
      errs.bloodPressure = 'Enter blood pressure or maternal weight.';
    }
    if (weightVal) {
      const wNum = Number(weightVal);
      if (Number.isNaN(wNum) || wNum < 25 || wNum > 200) {
        errs.weight = 'Weight must be between 25 kg and 200 kg.';
      }
    }
    if (bpVal && !isValidBloodPressure(bpVal)) {
      errs.bloodPressure = 'Enter valid BP as systolic/diastolic (e.g. 120/80).';
    }
    if (Object.keys(errs).length > 0) {
      setVitalsErrors(errs);
      return;
    }
    setVitalsErrors({});
    setSavingVitals(true);
    try {
      await api.addHealthRecord(motherId, {
        ...vitalsForm,
        weight: weightVal,
        bloodPressure: bpVal,
      });
      toast.success('Vitals Recorded', 'Antenatal health record saved successfully.');
      setVitalsModal(false);
      setVitalsForm({ weight: '', bloodPressure: '', bloodSugar: '', waterIntake: '', notes: '' });
      loadDossier();
    } catch (e) {
      toast.error('Save Failed', e?.message || 'Unable to save antenatal vitals.');
    } finally {
      setSavingVitals(false);
    }
  };

  const handleSaveVaccination = async () => {
    if (isAdmin) return;
    const errs = {};
    if (!vaccineForm.vaccineName.trim()) {
      errs.vaccineName = 'Vaccine name is required.';
    } else if (vaccineForm.vaccineName.trim().length < 2) {
      errs.vaccineName = 'Vaccine name must be at least 2 characters.';
    }
    if (!vaccineForm.vaccinationDate) {
      errs.vaccinationDate = 'Vaccination date is required.';
    }
    if (vaccineForm.nextDate && vaccineForm.vaccinationDate && vaccineForm.nextDate < vaccineForm.vaccinationDate) {
      errs.nextDate = 'Next dose date cannot be earlier than the administered date.';
    }
    if (Object.keys(errs).length > 0) {
      setVaccineErrors(errs);
      return;
    }
    setVaccineErrors({});
    setSavingVaccine(true);
    try {
      await api.addVaccination({
        motherId: Number(motherId),
        vaccineName: vaccineForm.vaccineName.trim(),
        vaccinationDate: vaccineForm.vaccinationDate || new Date().toISOString().slice(0, 10),
        nextDate: vaccineForm.nextDate || null,
        status: vaccineForm.status || 'Scheduled',
      });
      toast.success('Vaccination Saved', `${vaccineForm.vaccineName.trim()} has been added and mother notified.`);
      setVaccineModal(false);
      setVaccineForm({
        vaccineName: '',
        vaccinationDate: new Date().toISOString().slice(0, 10),
        nextDate: '',
        status: 'Scheduled',
      });
      loadDossier();
    } catch (e) {
      toast.error('Save Failed', e.message || 'Unable to save vaccination record.');
    } finally {
      setSavingVaccine(false);
    }
  };

  const handleSaveGrowth = async () => {
    if (isAdmin) return;
    const pregnancyId = d?.pregnancy?.pregnancyId;
    if (!pregnancyId) {
      toast.error('No Active Pregnancy', 'This mother does not have an active pregnancy record.');
      return;
    }
    const errs = {};
    const wk = Number(growthForm.week);
    const wt = Number(growthForm.weight);
    const len = growthForm.length !== '' ? Number(growthForm.length) : null;

    if (!growthForm.week || !Number.isInteger(wk) || wk < 1 || wk > 42) {
      errs.week = 'Week must be between 1 and 42.';
    }
    if (!growthForm.weight || Number.isNaN(wt) || wt <= 0 || wt > 6000) {
      errs.weight = 'Weight must be between 1 g and 6000 g.';
    }
    if (len !== null && (Number.isNaN(len) || len <= 0 || len > 70)) {
      errs.length = 'Length must be between 1 cm and 70 cm.';
    }
    if (Object.keys(errs).length > 0) {
      setGrowthErrors(errs);
      return;
    }
    setGrowthErrors({});
    setSavingGrowth(true);
    try {
      await api.addBabyGrowth({
        pregnancyId: Number(pregnancyId),
        week: wk,
        weight: wt,
        length: len ?? 0,
        notes: (growthForm.notes || '').trim(),
      });
      toast.success('Baby Growth Recorded', `Week ${wk} milestone saved.`);
      setGrowthModal(false);
      setGrowthForm({ week: '', weight: '', length: '', notes: '' });
      loadDossier();
    } catch (e) {
      toast.error('Save Failed', e.message || 'Unable to save baby growth milestone.');
    } finally {
      setSavingGrowth(false);
    }
  };

  const printChart = () => {
    window.print();
  };

  const handleRiskStatusChange = async (newStatus) => {
    const currentStatus = d.pregnancy?.status || m.pregnancyStatus || 'Active';
    if (!newStatus || newStatus === currentStatus) return;
    setUpdatingRisk(true);
    try {
      if (isAdmin) {
        await api.updateMother(motherId, { ...m, pregnancyStatus: newStatus });
      } else {
        await api.updatePatientRiskStatus(motherId, newStatus);
      }
      toast.success('Risk Status Updated', `${m.name}'s pregnancy status updated to ${newStatus}.`);
      loadDossier();
    } catch (e) {
      toast.error('Update Failed', e?.message || 'Unable to update pregnancy risk status.');
    } finally {
      setUpdatingRisk(false);
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><FileText size={28} color="var(--rose-500)" /> {m.name} — Clinical Dossier</h1>
          <p>{m.email} · Phone: {m.phone} · Blood Group: <strong>{m.bloodGroup || 'O+'}</strong></p>
        </div>
        <div className="btn-group">
          <button className="btn-secondary" onClick={printChart}>
            <Printer size={16} /> Print Chart
          </button>
          <button className="btn-secondary" onClick={onBack}>
            ← Back
          </button>
        </div>
      </div>

      {/* NEW OPTION: 40-Week Pregnancy Timeline & Fruit Milestone Card */}
      <div className="timeline-card">
        <div className="timeline-milestone-header">
          <div>
            <span className="badge-pill active" style={{ marginBottom: '0.5rem' }}>
              Gestational Progress · Trimester {currentWeek <= 13 ? '1' : currentWeek <= 26 ? '2' : '3'}
            </span>
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '1.6rem', fontWeight: 800, color: 'var(--slate-900)' }}>
              Week {currentWeek} of 40
            </h2>
            <p style={{ color: 'var(--slate-600)', fontSize: '0.88rem' }}>
              Due Date: <strong>{d.pregnancy?.dueDate || m.dueDate}</strong> ({40 - currentWeek} weeks remaining)
            </p>
          </div>

          <div className="milestone-fruit-box">
            <span className="fruit-emoji-large">{babySize.emoji}</span>
            <div className="fruit-details">
              <h4>Baby Size Reference</h4>
              <h3>Size of a {babySize.fruit}</h3>
              <p style={{ fontSize: '0.8rem', color: 'var(--slate-600)' }}>
                Avg: {babySize.weight} · {babySize.length}
              </p>
            </div>
          </div>
        </div>

        <div className="timeline-progress-track">
          <div className="timeline-progress-fill" style={{ width: `${progressPercent}%` }} />
        </div>
        <div className="timeline-labels">
          <span>Conception (W1)</span>
          <span>1st Trimester (W13)</span>
          <span>2nd Trimester (W26)</span>
          <span>Full Term (W40)</span>
        </div>
      </div>

      {/* Clinical Grid Details */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem', marginBottom: '1.5rem' }}>
        <div className="card-modern">
          <div className="card-modern-header">
            <h2><UserCheck size={18} color="var(--rose-500)" /> Patient Profile & Contact</h2>
          </div>
          <div className="card-modern-body">
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', fontSize: '0.88rem' }}>
              <div>
                <span style={{ color: 'var(--slate-500)', display: 'block', fontSize: '0.78rem' }}>Address</span>
                <strong>{m.address || '—'}</strong>
              </div>
              <div>
                <span style={{ color: 'var(--slate-500)', display: 'block', fontSize: '0.78rem' }}>Date of Birth</span>
                <strong>{m.dateOfBirth || '—'}</strong>
              </div>
              <div>
                <span style={{ color: 'var(--slate-500)', display: 'block', fontSize: '0.78rem' }}>Assigned PHM Midwife</span>
                <strong>{m.midwifeName || 'Kumari Perera'}</strong>
              </div>
              <div>
                <span style={{ color: 'var(--slate-500)', display: 'block', fontSize: '0.78rem', marginBottom: '0.25rem' }}>Risk Stratification</span>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <StatusBadge status={d.pregnancy?.status || m.pregnancyStatus || m.riskLevel} />
                  <select
                    aria-label="Update pregnancy risk status"
                    value={d.pregnancy?.status || m.pregnancyStatus || 'Active'}
                    disabled={updatingRisk}
                    onChange={(e) => handleRiskStatusChange(e.target.value)}
                    style={{
                      padding: '0.25rem 0.55rem',
                      fontSize: '0.78rem',
                      fontWeight: 600,
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--slate-200)',
                      background: 'var(--white)',
                      color: 'var(--slate-700)',
                      cursor: updatingRisk ? 'wait' : 'pointer',
                    }}
                  >
                    <option value="Active">Active (Normal)</option>
                    <option value="High Risk">High Risk</option>
                    <option value="Approaching Delivery">Approaching Delivery</option>
                    <option value="Delivered">Delivered</option>
                  </select>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="card-modern">
          <div className="card-modern-header">
            <h2><Activity size={18} color="var(--emerald-500)" /> Maternal Vitals & Trends</h2>
          </div>
          <div className="card-modern-body">
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '0.75rem', textAlign: 'center' }}>
              <div style={{ padding: '0.85rem', background: 'var(--rose-50)', borderRadius: 'var(--radius-md)' }}>
                <span style={{ fontSize: '0.72rem', color: 'var(--rose-600)', fontWeight: 700 }}>Blood Pressure</span>
                <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--rose-700)' }}>{latestRecord.bloodPressure || '120/80'}</h3>
                <span style={{ fontSize: '0.7rem', color: 'var(--rose-500)' }}>{latestRecord.recordDate || 'Latest'}</span>
              </div>
              <div style={{ padding: '0.85rem', background: 'var(--indigo-50)', borderRadius: 'var(--radius-md)' }}>
                <span style={{ fontSize: '0.72rem', color: 'var(--indigo-600)', fontWeight: 700 }}>Maternal Weight</span>
                <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--indigo-700)' }}>{latestRecord.weight ? `${latestRecord.weight} kg` : '68.5 kg'}</h3>
                <span style={{ fontSize: '0.7rem', color: 'var(--indigo-500)' }}>Latest Checkup</span>
              </div>
              <div style={{ padding: '0.85rem', background: 'var(--emerald-50)', borderRadius: 'var(--radius-md)' }}>
                <span style={{ fontSize: '0.72rem', color: 'var(--emerald-600)', fontWeight: 700 }}>Blood Glucose</span>
                <h3 style={{ fontSize: '1.25rem', fontWeight: 800, color: 'var(--emerald-700)' }}>{latestRecord.bloodSugar || '92 mg/dL'}</h3>
                <span style={{ fontSize: '0.7rem', color: 'var(--emerald-500)' }}>Fasting</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Health Records Table */}
      <div className="card-modern">
        <div className="card-modern-header">
          <h2><HeartPulse size={18} color="var(--rose-500)" /> Antenatal Clinical Checkup Records</h2>
          {!isAdmin && (
            <button className="btn-primary btn-sm" onClick={() => setVitalsModal(true)}>
              <Plus size={14} /> Add Health Record
            </button>
          )}
        </div>
        <div className="table-responsive">
          <table className="modern-table">
            <thead>
              <tr>
                <th>Record Date</th>
                <th>Weight (kg)</th>
                <th>Blood Pressure</th>
                <th>Blood Sugar</th>
                <th>Hydration</th>
                <th>Clinical Notes</th>
              </tr>
            </thead>
            <tbody>
              {(d.healthRecords || []).map((h, i) => (
                <tr key={i}>
                  <td><strong>{h.recordDate}</strong></td>
                  <td>{h.weight} kg</td>
                  <td><span className="badge-pill active">{h.bloodPressure}</span></td>
                  <td>{h.bloodSugar}</td>
                  <td>{h.waterIntake}</td>
                  <td>{h.notes}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Vaccinations & Baby Growth */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
        <div className="card-modern">
          <div className="card-modern-header">
            <h2><ShieldCheck size={18} color="var(--emerald-500)" /> Vaccinations & Immunizations</h2>
            {!isAdmin && (
              <button className="btn-primary btn-sm" onClick={() => setVaccineModal(true)}>
                <Plus size={14} /> Add Vaccination
              </button>
            )}
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Vaccine</th>
                  <th>Date Administered</th>
                  <th>Next Dose</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(d.vaccinations || []).length === 0 ? (
                  <tr>
                    <td colSpan={4} style={{ textAlign: 'center', color: 'var(--slate-400)', padding: '1.5rem' }}>
                      No vaccination records yet.
                    </td>
                  </tr>
                ) : (
                  (d.vaccinations || []).map((v, i) => (
                    <tr key={i}>
                      <td><strong>{v.vaccineName}</strong></td>
                      <td>{v.vaccinationDate}</td>
                      <td>{v.nextDate || '—'}</td>
                      <td><StatusBadge status={v.status} /></td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        <div className="card-modern">
          <div className="card-modern-header">
            <h2><Pill size={18} color="var(--indigo-500)" /> Prescriptions & Medications</h2>
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Medicine</th>
                  <th>Dosage</th>
                  <th>Frequency</th>
                  <th>Duration</th>
                </tr>
              </thead>
              <tbody>
                {(d.diagnoses?.[0]?.prescriptions || []).map((p, i) => (
                  <tr key={i}>
                    <td><strong>{p.medicineName}</strong></td>
                    <td>{p.dosage}</td>
                    <td>{p.frequency}</td>
                    <td>{p.duration}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
      {/* Baby Growth Milestones */}
      <div className="card-modern" style={{ marginBottom: '1.5rem' }}>
        <div className="card-modern-header">
          <h2><Baby size={18} color="var(--rose-500)" /> Baby Growth Milestones & Ultrasound Tracking</h2>
          {!isAdmin && (
            <button
              className="btn-primary btn-sm"
              onClick={() => {
                setGrowthForm((p) => ({ ...p, week: p.week || String(currentWeek) }));
                setGrowthModal(true);
              }}
            >
              <Plus size={14} /> Add Growth / Ultrasound
            </button>
          )}
        </div>
        <div className="table-responsive">
          <table className="modern-table">
            <thead>
              <tr>
                <th>Gestation Week</th>
                <th>Estimated Fetal Weight</th>
                <th>Crown-to-Heel Length</th>
                <th>Sonography & Clinical Notes</th>
              </tr>
            </thead>
            <tbody>
              {(d.babyGrowths || []).length === 0 ? (
                <tr>
                  <td colSpan={4} style={{ textAlign: 'center', color: 'var(--slate-400)', padding: '1.5rem' }}>
                    No baby growth or ultrasound records yet.
                  </td>
                </tr>
              ) : (
                (d.babyGrowths || []).map((g, i) => (
                  <tr key={i}>
                    <td><strong>Week {g.week}</strong></td>
                    <td><span className="badge-pill active">{g.weight} g</span></td>
                    <td>{g.length} cm</td>
                    <td>{g.notes || '—'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Submitted Pregnancy Symptom Reports */}
      <div className="card-modern" style={{ marginBottom: '1.5rem' }}>
        <div className="card-modern-header">
          <h2><AlertTriangle size={18} color="var(--rose-500)" /> Reported Pregnancy Symptoms</h2>
        </div>
        <div className="table-responsive">
          <table className="modern-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Symptom</th>
                <th>Severity</th>
                <th>Description</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {(d.symptomReports || []).length === 0 ? (
                <tr>
                  <td colSpan={5} style={{ textAlign: 'center', color: 'var(--slate-400)', padding: '1.5rem' }}>
                    No pregnancy symptoms reported by this mother yet.
                  </td>
                </tr>
              ) : (
                (d.symptomReports || []).map((s, i) => (
                  <tr key={s.symptomId || i}>
                    <td>{s.reportedDate}</td>
                    <td><strong>{s.symptomName}</strong></td>
                    <td>
                      <span
                        className={`badge-pill ${s.severity === 'Severe'
                          ? 'high-risk'
                          : s.severity === 'Moderate'
                            ? 'pending'
                            : 'completed'
                          }`}
                      >
                        {s.severity}
                      </span>
                    </td>
                    <td style={{ maxWidth: 320 }}>{s.description || '—'}</td>
                    <td><StatusBadge status={s.status || 'Submitted'} /></td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add Vaccination Modal */}
      {!isAdmin && vaccineModal && (
        <Modal
          title={`Add Vaccination — ${m.name}`}
          onClose={() => { setVaccineModal(false); setVaccineErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setVaccineModal(false); setVaccineErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={handleSaveVaccination} disabled={savingVaccine}>
                {savingVaccine ? 'Saving...' : 'Save Vaccination'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Vaccine Name *</label>
            <input
              type="text"
              value={vaccineForm.vaccineName}
              className={vaccineErrors.vaccineName ? 'input-error' : ''}
              onChange={(e) => { setVaccineForm((p) => ({ ...p, vaccineName: e.target.value })); setVaccineErrors((p) => ({ ...p, vaccineName: '' })); }}
              placeholder="e.g. Tetanus Toxoid (TT 1), Tdap, Influenza"
            />
            {vaccineErrors.vaccineName && <span className="field-error">{vaccineErrors.vaccineName}</span>}
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Date Administered / Scheduled *</label>
              <input
                type="date"
                value={vaccineForm.vaccinationDate}
                className={vaccineErrors.vaccinationDate ? 'input-error' : ''}
                onChange={(e) => { setVaccineForm((p) => ({ ...p, vaccinationDate: e.target.value })); setVaccineErrors((p) => ({ ...p, vaccinationDate: '' })); }}
              />
              {vaccineErrors.vaccinationDate && <span className="field-error">{vaccineErrors.vaccinationDate}</span>}
            </div>
            <div className="form-group">
              <label>Next Dose Date (Optional)</label>
              <input
                type="date"
                value={vaccineForm.nextDate}
                className={vaccineErrors.nextDate ? 'input-error' : ''}
                onChange={(e) => { setVaccineForm((p) => ({ ...p, nextDate: e.target.value })); setVaccineErrors((p) => ({ ...p, nextDate: '' })); }}
              />
              {vaccineErrors.nextDate && <span className="field-error">{vaccineErrors.nextDate}</span>}
            </div>
          </div>
          <div className="form-group">
            <label>Status</label>
            <select
              value={vaccineForm.status}
              onChange={(e) => setVaccineForm((p) => ({ ...p, status: e.target.value }))}
            >
              <option value="Scheduled">Scheduled</option>
              <option value="Completed">Completed</option>
              <option value="Pending">Pending</option>
            </select>
          </div>
        </Modal>
      )}

      {/* Add Baby Growth / Ultrasound Modal */}
      {!isAdmin && growthModal && (
        <Modal
          title={`Log Baby Growth & Ultrasound — ${m.name}`}
          onClose={() => { setGrowthModal(false); setGrowthErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setGrowthModal(false); setGrowthErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={handleSaveGrowth} disabled={savingGrowth}>
                {savingGrowth ? 'Saving...' : 'Save Growth Record'}
              </button>
            </>
          }
        >
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Gestation Week *</label>
              <input
                type="number"
                min="1"
                max="42"
                value={growthForm.week}
                className={growthErrors.week ? 'input-error' : ''}
                onChange={(e) => { setGrowthForm((p) => ({ ...p, week: e.target.value })); setGrowthErrors((p) => ({ ...p, week: '' })); }}
                placeholder="e.g. 24"
              />
              {growthErrors.week && <span className="field-error">{growthErrors.week}</span>}
            </div>
            <div className="form-group">
              <label>Fetal Weight (g) *</label>
              <input
                type="number"
                step="0.1"
                value={growthForm.weight}
                className={growthErrors.weight ? 'input-error' : ''}
                onChange={(e) => { setGrowthForm((p) => ({ ...p, weight: e.target.value })); setGrowthErrors((p) => ({ ...p, weight: '' })); }}
                placeholder="e.g. 600"
              />
              {growthErrors.weight && <span className="field-error">{growthErrors.weight}</span>}
            </div>
            <div className="form-group">
              <label>Length (cm)</label>
              <input
                type="number"
                step="0.1"
                value={growthForm.length}
                className={growthErrors.length ? 'input-error' : ''}
                onChange={(e) => { setGrowthForm((p) => ({ ...p, length: e.target.value })); setGrowthErrors((p) => ({ ...p, length: '' })); }}
                placeholder="e.g. 30"
              />
              {growthErrors.length && <span className="field-error">{growthErrors.length}</span>}
            </div>
          </div>
          <div className="form-group">
            <label>Sonography & Clinical Notes</label>
            <textarea
              rows={3}
              value={growthForm.notes}
              onChange={(e) => setGrowthForm((p) => ({ ...p, notes: e.target.value }))}
              placeholder="e.g. Normal fetal heart rate 144 bpm, placenta posterior, normal amniotic fluid..."
            />
          </div>
        </Modal>
      )}

      {/* Add Health Record / Vitals Modal */}
      {!isAdmin && vitalsModal && (
        <Modal
          title={`Log Antenatal Vitals — ${m.name}`}
          onClose={() => { setVitalsModal(false); setVitalsErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setVitalsModal(false); setVitalsErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={handleSaveVitals} disabled={savingVitals}>
                {savingVitals ? 'Saving...' : 'Save Health Record'}
              </button>
            </>
          }
        >
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Maternal Weight (kg)</label>
              <input
                type="number"
                step="0.1"
                value={vitalsForm.weight}
                className={vitalsErrors.weight ? 'input-error' : ''}
                onChange={(e) => { setVitalsForm((p) => ({ ...p, weight: e.target.value })); setVitalsErrors((p) => ({ ...p, weight: '' })); }}
                placeholder="e.g. 69.2"
              />
              {vitalsErrors.weight && <span className="field-error">{vitalsErrors.weight}</span>}
            </div>
            <div className="form-group">
              <label>Blood Pressure (mmHg)</label>
              <input
                value={vitalsForm.bloodPressure}
                className={vitalsErrors.bloodPressure ? 'input-error' : ''}
                onChange={(e) => { setVitalsForm((p) => ({ ...p, bloodPressure: e.target.value })); setVitalsErrors((p) => ({ ...p, bloodPressure: '' })); }}
                placeholder="e.g. 120/80"
              />
              {vitalsErrors.bloodPressure && <span className="field-error">{vitalsErrors.bloodPressure}</span>}
            </div>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Blood Sugar</label>
              <input
                value={vitalsForm.bloodSugar}
                onChange={(e) => setVitalsForm((p) => ({ ...p, bloodSugar: e.target.value }))}
                placeholder="e.g. 92 mg/dL"
              />
            </div>
            <div className="form-group">
              <label>Daily Hydration</label>
              <input
                value={vitalsForm.waterIntake}
                onChange={(e) => setVitalsForm((p) => ({ ...p, waterIntake: e.target.value }))}
                placeholder="e.g. 2.8L"
              />
            </div>
          </div>
          <div className="form-group">
            <label>Clinical Notes & Fetal Heart Rate</label>
            <textarea
              rows={3}
              value={vitalsForm.notes}
              onChange={(e) => setVitalsForm((p) => ({ ...p, notes: e.target.value }))}
              placeholder="e.g. Fetal heart rate 144 bpm, normal fundal height..."
            />
          </div>
        </Modal>
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   DIAGNOSE FORM (With 1-Click Clinical Medication Presets)
   ═══════════════════════════════════════════════════════════════════════════ */
function DiagnoseForm({ appointment, user, onBack }) {
  const toast = useToast();
  const [form, setForm] = useState({
    diagnosis: '',
    notes: '',
    prescriptions: [{ medicineName: 'Folic Acid', dosage: '5 mg', frequency: 'Once daily (Morning)', duration: '30 days' }],
  });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [done, setDone] = useState(false);

  const presets = [
    { name: 'Folic Acid', dosage: '5 mg', freq: 'Once daily (Morning)', dur: '30 days' },
    { name: 'Ferrous Sulfate (Iron)', dosage: '200 mg', freq: 'Once daily with meals', dur: '60 days' },
    { name: 'Calcium Carbonate', dosage: '500 mg', freq: 'Twice daily', dur: '60 days' },
    { name: 'Vitamin C', dosage: '100 mg', freq: 'Once daily', dur: '30 days' },
  ];

  const applyPreset = (p) => {
    setForm((prev) => ({
      ...prev,
      prescriptions: [...prev.prescriptions, { medicineName: p.name, dosage: p.dosage, frequency: p.freq, duration: p.dur }],
    }));
  };

  const addRx = () =>
    setForm((p) => ({
      ...p,
      prescriptions: [...p.prescriptions, { medicineName: '', dosage: '', frequency: '', duration: '' }],
    }));

  const removeRx = (i) =>
    setForm((p) => ({
      ...p,
      prescriptions: p.prescriptions.filter((_, j) => j !== i),
    }));

  const updateRx = (i, key, val) =>
    setForm((p) => ({
      ...p,
      prescriptions: p.prescriptions.map((rx, j) => (j === i ? { ...rx, [key]: val } : rx)),
    }));

  const save = async () => {
    const errs = {};
    if (!form.diagnosis || form.diagnosis.trim().length < 3) {
      errs.diagnosis = 'Diagnosis summary is required (at least 3 characters).';
    }
    const nonEmptyRx = form.prescriptions.filter(
      (rx) => rx.medicineName.trim() || rx.dosage.trim() || rx.frequency.trim() || rx.duration.trim()
    );
    const incompleteIdx = nonEmptyRx.findIndex(
      (rx) => !rx.medicineName.trim() || !rx.dosage.trim() || !rx.frequency.trim() || !rx.duration.trim()
    );
    if (incompleteIdx !== -1) {
      errs.prescriptions = 'Complete all fields (Medicine, Dosage, Frequency, Duration) for each prescription row.';
    }
    if (Object.keys(errs).length > 0) {
      setErrors(errs);
      toast.warning('Validation Error', errs.diagnosis || errs.prescriptions);
      return;
    }
    setErrors({});
    setSaving(true);
    try {
      await api.createDiagnosis({
        appointmentId: appointment.appointmentId,
        doctorId: user.doctor_id,
        diagnosis: form.diagnosis.trim(),
        notes: (form.notes || '').trim(),
        prescriptions: nonEmptyRx,
      });
      toast.success('Diagnosis Recorded', 'Diagnosis and prescription saved successfully.');
      setDone(true);
    } catch (err) {
      toast.error('Save Failed', err?.message || 'Unable to save clinical diagnosis.');
    } finally {
      setSaving(false);
    }
  };

  if (done) {
    return (
      <div className="card-modern" style={{ textAlign: 'center', padding: '4rem 2rem' }}>
        <CheckCircle2 size={56} color="var(--emerald-500)" style={{ margin: '0 auto 1.5rem' }} />
        <h2 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.5rem' }}>Diagnosis Recorded Successfully!</h2>
        <p style={{ color: 'var(--slate-500)', marginBottom: '1.5rem' }}>
          Appointment has been completed and digital prescription sent to the patient portal.
        </p>
        <button className="btn-primary" onClick={onBack}>
          ← Back to Appointments Schedule
        </button>
      </div>
    );
  }

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Stethoscope size={28} color="var(--indigo-500)" /> Patient Clinical Diagnosis & Prescription</h1>
          <p>Consultation for {appointment.motherName} on {appointment.appointmentDate} at {appointment.appointmentTime}</p>
        </div>
        <button className="btn-secondary" onClick={onBack}>← Back</button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem', marginBottom: '1.5rem' }}>
        <div className="card-modern">
          <div className="card-modern-header">
            <h2>Appointment Consultation Context</h2>
          </div>
          <div className="card-modern-body">
            <div style={{ fontSize: '0.9rem', lineHeight: 1.8 }}>
              <div>Patient: <strong>{appointment.motherName}</strong></div>
              <div>Consultation Reason: <strong>{appointment.reason}</strong></div>
              <div>Time: <strong>{appointment.appointmentDate} ({appointment.appointmentTime})</strong></div>
            </div>
          </div>
        </div>

        <div className="card-modern">
          <div className="card-modern-header">
            <h2>Diagnosis & Clinical Observations</h2>
          </div>
          <div className="card-modern-body">
            <div className="form-group">
              <label>Diagnosis Summary *</label>
              <textarea
                rows={2}
                value={form.diagnosis}
                className={errors.diagnosis ? 'input-error' : ''}
                onChange={(e) => { setForm((p) => ({ ...p, diagnosis: e.target.value })); setErrors((p) => ({ ...p, diagnosis: '' })); }}
                placeholder="e.g. Normal Intrauterine Pregnancy, 26 Weeks with Stable Vitals..."
              />
              {errors.diagnosis && <span className="field-error">{errors.diagnosis}</span>}
            </div>
            <div className="form-group">
              <label>Clinical Notes & Follow-up Instructions</label>
              <textarea
                rows={3}
                value={form.notes}
                onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))}
                placeholder="e.g. Recommended routine blood count next week, continue iron supplements..."
              />
            </div>
          </div>
        </div>
      </div>

      {/* Prescription Pad with 1-Click Presets */}
      <div className="card-modern">
        <div className="card-modern-header">
          <h2><Pill size={18} color="var(--rose-500)" /> Digital Prescription Pad</h2>
          <button className="btn-secondary btn-sm" onClick={addRx}>+ Add Custom Medicine</button>
        </div>
        <div className="card-modern-body">
          <div style={{ marginBottom: '1rem' }}>
            <span style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--slate-500)', display: 'block', marginBottom: '0.5rem' }}>
              1-Click Antenatal Medication Presets:
            </span>
            <div className="preset-chips-container">
              {presets.map((p, idx) => (
                <button key={idx} type="button" className="preset-chip" onClick={() => applyPreset(p)}>
                  <Plus size={13} /> {p.name} ({p.dosage})
                </button>
              ))}
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {form.prescriptions.map((rx, i) => (
              <div
                key={i}
                style={{
                  display: 'grid',
                  gridTemplateColumns: '2fr 1.2fr 2fr 1.5fr auto',
                  gap: '0.75rem',
                  alignItems: 'center',
                  padding: '0.75rem',
                  background: 'var(--slate-50)',
                  borderRadius: 'var(--radius-md)',
                }}
              >
                <div>
                  <label style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Medicine</label>
                  <input
                    value={rx.medicineName}
                    onChange={(e) => updateRx(i, 'medicineName', e.target.value)}
                    placeholder="Medicine Name"
                  />
                </div>
                <div>
                  <label style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Dosage</label>
                  <input
                    value={rx.dosage}
                    onChange={(e) => updateRx(i, 'dosage', e.target.value)}
                    placeholder="e.g. 5 mg"
                  />
                </div>
                <div>
                  <label style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Frequency</label>
                  <input
                    value={rx.frequency}
                    onChange={(e) => updateRx(i, 'frequency', e.target.value)}
                    placeholder="e.g. Daily"
                  />
                </div>
                <div>
                  <label style={{ fontSize: '0.72rem', color: 'var(--slate-500)' }}>Duration</label>
                  <input
                    value={rx.duration}
                    onChange={(e) => updateRx(i, 'duration', e.target.value)}
                    placeholder="e.g. 30 days"
                  />
                </div>
                <div>
                  <button
                    className="btn-secondary btn-sm"
                    style={{ color: 'var(--rose-600)', marginTop: 16 }}
                    onClick={() => removeRx(i)}
                  >
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div style={{ marginTop: '2rem', textAlign: 'right' }}>
            <button className="btn-primary" onClick={save} disabled={saving}>
              <CheckCircle2 size={16} /> {saving ? 'Finalizing Diagnosis...' : 'Save Diagnosis & Complete Appointment'}
            </button>
          </div>
        </div>
      </div>
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   CONTENT CMS (Health Articles, Exercises, Nutrition Guides)
   ═══════════════════════════════════════════════════════════════════════════ */
function ContentCMS({ title, icon: Icon, fetchFn, createFn, updateFn, deleteFn, onBack }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [formErrors, setFormErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [confirmDeleteItem, setConfirmDeleteItem] = useState(null);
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
    setForm({ ...item });
    setFormErrors({});
    setModal(item);
  };
  const close = () => {
    setModal(null);
    setFormErrors({});
  };

  const descKey = title === 'Health Articles' ? 'content' : 'description';

  const save = async () => {
    const errs = {};
    if (!form.title || form.title.trim().length < 3) {
      errs.title = 'Title is required (at least 3 characters).';
    }
    if (!form[descKey] || form[descKey].trim().length < 10) {
      errs[descKey] = 'Description is required (at least 10 characters).';
    }
    if (form.imageUrl && form.imageUrl.trim() && !isValidUrl(form.imageUrl.trim())) {
      errs.imageUrl = 'Enter a valid image URL starting with http:// or https://.';
    }
    if (Object.keys(errs).length > 0) {
      setFormErrors(errs);
      return;
    }
    setFormErrors({});
    setSaving(true);
    try {
      const payload = {
        ...form,
        title: form.title.trim(),
        [descKey]: form[descKey].trim(),
        imageUrl: form.imageUrl ? form.imageUrl.trim() : '',
      };
      if (modal === 'add') {
        await createFn(payload);
        toast.success('Resource Published', `${title.slice(0, -1)} created successfully.`);
      } else {
        await updateFn(modal.articleId || modal.exerciseId || modal.nutritionId, payload);
        toast.success('Resource Updated', `${title.slice(0, -1)} updated successfully.`);
      }
      close();
      load();
    } catch (err) {
      toast.error('Save Failed', err?.message || 'Unable to save resource.');
    } finally {
      setSaving(false);
    }
  };

  const handleConfirmDelete = async () => {
    if (!confirmDeleteItem) return;
    try {
      await deleteFn(confirmDeleteItem.articleId || confirmDeleteItem.exerciseId || confirmDeleteItem.nutritionId);
      toast.info('Resource Deleted', 'The resource item has been removed.');
      setConfirmDeleteItem(null);
      load();
    } catch (err) {
      toast.error('Delete Failed', err?.message || 'Unable to delete resource.');
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Icon size={28} color="var(--rose-500)" /> {title} CMS</h1>
          <p>Educational articles, prenatal guides, and health awareness content</p>
        </div>
        <div className="btn-group">
          {onBack && (
            <button className="btn-secondary" onClick={onBack}>
              <ArrowLeft size={16} /> Back
            </button>
          )}
          <button className="btn-primary" onClick={openAdd}>
            <Plus size={16} /> Add New Entry
          </button>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError && data.length === 0 ? (
        <ErrorState message={loadError} onRetry={load} />
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '1.5rem' }}>
          {data.map((item, i) => (
            <div className="card-modern" key={i}>
              {item.imageUrl && (
                <img
                  src={item.imageUrl}
                  alt={item.title}
                  style={{ width: '100%', height: '180px', objectFit: 'cover' }}
                  onError={(e) => (e.target.style.display = 'none')}
                />
              )}
              <div className="card-modern-body">
                <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '0.5rem', color: 'var(--slate-900)' }}>
                  {item.title}
                </h3>
                <p style={{ fontSize: '0.88rem', color: 'var(--slate-600)', lineHeight: 1.6, marginBottom: '1.25rem' }}>
                  {item[descKey]}
                </p>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderTop: '1px solid var(--slate-100)', paddingTop: '0.75rem' }}>
                  <span style={{ fontSize: '0.75rem', color: 'var(--slate-400)' }}>{item.createdAt}</span>
                  <div className="btn-group">
                    <button className="btn-secondary btn-sm" onClick={() => openEdit(item)}>
                      <Edit3 size={13} />
                    </button>
                    <button className="btn-secondary btn-sm" style={{ color: 'var(--rose-600)' }} onClick={() => setConfirmDeleteItem(item)}>
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {modal !== null && (
        <Modal
          title={modal === 'add' ? `Add ${title.slice(0, -1)}` : 'Edit Resource'}
          onClose={close}
          footer={
            <>
              <button className="btn-secondary" onClick={close}>Cancel</button>
              <button className="btn-primary" onClick={save} disabled={saving}>
                {saving ? 'Publishing...' : 'Publish'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Title *</label>
            <input
              value={form.title || ''}
              className={formErrors.title ? 'input-error' : ''}
              onChange={(e) => { setForm((p) => ({ ...p, title: e.target.value })); setFormErrors((p) => ({ ...p, title: '' })); }}
            />
            {formErrors.title && <span className="field-error">{formErrors.title}</span>}
          </div>
          <div className="form-group">
            <label>{title === 'Health Articles' ? 'Full Article Content *' : 'Guideline Description *'}</label>
            <textarea
              rows={4}
              value={form[descKey] || ''}
              className={formErrors[descKey] ? 'input-error' : ''}
              onChange={(e) => { setForm((p) => ({ ...p, [descKey]: e.target.value })); setFormErrors((p) => ({ ...p, [descKey]: '' })); }}
            />
            {formErrors[descKey] && <span className="field-error">{formErrors[descKey]}</span>}
          </div>
          <div className="form-group">
            <label>Cover Image URL (Optional)</label>
            <input
              value={form.imageUrl || ''}
              className={formErrors.imageUrl ? 'input-error' : ''}
              onChange={(e) => { setForm((p) => ({ ...p, imageUrl: e.target.value })); setFormErrors((p) => ({ ...p, imageUrl: '' })); }}
              placeholder="https://..."
            />
            {formErrors.imageUrl && <span className="field-error">{formErrors.imageUrl}</span>}
          </div>
        </Modal>
      )}

      {confirmDeleteItem && (
        <ConfirmModal
          title="Delete Resource"
          message={`Are you sure you want to delete "${confirmDeleteItem.title}"? This action cannot be undone.`}
          onConfirm={handleConfirmDelete}
          onCancel={() => setConfirmDeleteItem(null)}
        />
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   NOTIFICATIONS CENTER & BROADCASTS
   ═══════════════════════════════════════════════════════════════════════════ */
function NotificationsCenter({ onBack }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ title: '', message: '' });
  const [formErrors, setFormErrors] = useState({});
  const [sending, setSending] = useState(false);
  const hasLoadedRef = useRef(false);

  const load = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    api.getNotifications()
      .then((d) => {
        setData(Array.isArray(d) ? d : []);
        hasLoadedRef.current = true;
        setLoading(false);
      })
      .catch((err) => {
        setLoadError(err?.message || 'Unable to load notifications.');
        hasLoadedRef.current = true;
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    load();
  }, [load, refreshKey]);

  const send = async () => {
    const errs = {};
    if (!form.title || form.title.trim().length < 3) {
      errs.title = 'Announcement title is required (at least 3 characters).';
    }
    if (!form.message || form.message.trim().length < 5) {
      errs.message = 'Message details are required (at least 5 characters).';
    }
    if (Object.keys(errs).length > 0) {
      setFormErrors(errs);
      return;
    }
    setFormErrors({});
    setSending(true);
    try {
      await api.sendBroadcastNotification({
        title: form.title.trim(),
        message: form.message.trim(),
      });
      toast.success('Broadcast Sent', 'Announcement has been dispatched to all recipients.');
      setShowModal(false);
      setForm({ title: '', message: '' });
      load();
    } catch (err) {
      toast.error('Broadcast Failed', err?.message || 'Unable to send broadcast notification.');
    } finally {
      setSending(false);
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Bell size={28} color="var(--rose-500)" /> Healthcare Notifications Center</h1>
          <p>National broadcasts, clinic reminders, and urgent medical alerts</p>
        </div>
        <div className="btn-group">
          {onBack && (
            <button className="btn-secondary" onClick={onBack}>
              <ArrowLeft size={16} /> Back
            </button>
          )}
          <button className="btn-primary" onClick={() => setShowModal(true)}>
            <Send size={16} /> Broadcast Alert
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
                  <th>Title</th>
                  <th>Message Content</th>
                  <th>Type</th>
                  <th>Timestamp</th>
                </tr>
              </thead>
              <tbody>
                {data.map((n, i) => (
                  <tr key={i}>
                    <td style={{ fontWeight: 700, color: 'var(--slate-900)' }}>{n.title}</td>
                    <td style={{ maxWidth: 350 }}>{n.message}</td>
                    <td>
                      <span className={`badge-pill ${n.type === 'Urgent Alert' ? 'high-risk' : n.type === 'Broadcast' ? 'completed' : 'active'}`}>
                        {n.type}{n.recipientCount > 1 ? ` (${n.recipientCount} mothers)` : ''}
                      </span>
                    </td>
                    <td>{n.createdAt}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {showModal && (
        <Modal
          title="Send National Broadcast Announcement"
          onClose={() => { setShowModal(false); setFormErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setShowModal(false); setFormErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={send} disabled={sending}>
                {sending ? 'Sending...' : 'Send Broadcast'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Announcement Title *</label>
            <input
              value={form.title}
              className={formErrors.title ? 'input-error' : ''}
              onChange={(e) => { setForm((p) => ({ ...p, title: e.target.value })); setFormErrors((p) => ({ ...p, title: '' })); }}
              placeholder="e.g. Free Tetanus Vaccine Booster Drive"
            />
            {formErrors.title && <span className="field-error">{formErrors.title}</span>}
          </div>
          <div className="form-group">
            <label>Message Details *</label>
            <textarea
              rows={4}
              value={form.message}
              className={formErrors.message ? 'input-error' : ''}
              onChange={(e) => { setForm((p) => ({ ...p, message: e.target.value })); setFormErrors((p) => ({ ...p, message: '' })); }}
              placeholder="Enter announcement instructions..."
            />
            {formErrors.message && <span className="field-error">{formErrors.message}</span>}
          </div>
        </Modal>
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   FEEDBACK REVIEWS
   ═══════════════════════════════════════════════════════════════════════════ */
function FeedbackPage({ onBack, isAdmin = true }) {
  const toast = useToast();
  const refreshKey = React.useContext(RefreshContext);
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [confirmDeleteFeedback, setConfirmDeleteFeedback] = useState(null);
  const hasLoadedRef = useRef(false);

  const load = useCallback(() => {
    if (!hasLoadedRef.current) setLoading(true);
    setLoadError('');
    api.getFeedback()
      .then((d) => {
        setData(Array.isArray(d) ? d : []);
        hasLoadedRef.current = true;
        setLoading(false);
      })
      .catch((err) => {
        setLoadError(err?.message || 'Unable to load patient feedback.');
        hasLoadedRef.current = true;
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    load();
  }, [load, refreshKey]);

  const handleDeleteFeedback = async () => {
    if (!isAdmin || !confirmDeleteFeedback) return;
    try {
      await api.deleteFeedback(confirmDeleteFeedback.feedbackId);
      toast.info('Feedback Deleted', 'The patient feedback review has been removed.');
      setConfirmDeleteFeedback(null);
      load();
    } catch (e) {
      toast.error('Delete Failed', e.message || 'Unable to delete feedback.');
    }
  };

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><Star size={28} color="var(--amber-500)" /> Patient Feedback & Care Reviews</h1>
          <p>Verified mother testimonials and maternal health quality feedback</p>
        </div>
        {onBack && (
          <button className="btn-secondary" onClick={onBack}>
            <ArrowLeft size={16} /> Back
          </button>
        )}
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : loadError && data.length === 0 ? (
        <ErrorState message={loadError} onRetry={load} />
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '1.5rem' }}>
          {data.map((f, i) => (
            <div className="card-modern" key={f.feedbackId || i}>
              <div className="card-modern-body">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
                  <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>{f.motherName}</h3>
                  <div style={{ color: 'var(--amber-500)', fontSize: '1.1rem' }}>
                    {'★'.repeat(f.rating || 5)}{'☆'.repeat(5 - (f.rating || 5))}
                  </div>
                </div>
                <p style={{ fontSize: '0.88rem', color: 'var(--slate-600)', lineHeight: 1.6, marginBottom: '1rem' }}>
                  "{f.message}"
                </p>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.75rem', color: 'var(--slate-400)', borderTop: '1px solid var(--slate-100)', paddingTop: '0.5rem' }}>
                  <span>Submitted on {f.createdAt}</span>
                  {isAdmin && (
                    <button
                      className="btn-secondary btn-sm"
                      style={{ color: 'var(--rose-600)' }}
                      onClick={() => setConfirmDeleteFeedback(f)}
                      title="Delete Feedback"
                    >
                      <Trash2 size={14} /> Delete
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {isAdmin && confirmDeleteFeedback && (
        <ConfirmModal
          title="Delete Feedback"
          message={`Are you sure you want to delete feedback from ${confirmDeleteFeedback.motherName}? This action cannot be undone.`}
          confirmLabel="Delete Feedback"
          onConfirm={handleDeleteFeedback}
          onCancel={() => setConfirmDeleteFeedback(null)}
        />
      )}
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   UNIFIED USER PROFILE MODAL (Admin & Doctor Account Management)
   ═══════════════════════════════════════════════════════════════════════════ */
function UserProfileModal({ user, onClose, onUpdateUser }) {
  const toast = useToast();
  const isAdmin = user.role === 'admin';
  const [profile, setProfile] = useState({
    name: user.name || '',
    email: user.email || '',
    phone: user.phone || '0771234567',
    specialization: user.specialization || (isAdmin ? 'System Administrator' : 'Consultant Obstetrician & Gynaecologist'),
    photoUrl: user.photoUrl || '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [saving, setSaving] = useState(false);
  const [successMsg, setSuccessMsg] = useState(false);

  useEffect(() => {
    if (isAdmin && user.admin_id) {
      api.getAdminProfile(user.admin_id).then((adm) => {
        if (adm) {
          setProfile((p) => ({
            ...p,
            name: adm.name || p.name,
            email: adm.email || p.email,
            phone: adm.phone || p.phone,
            photoUrl: adm.photoUrl !== undefined && adm.photoUrl !== null ? adm.photoUrl : p.photoUrl,
          }));
        }
      }).catch(() => { });
    } else if (!isAdmin && user.doctor_id) {
      api.getDoctorProfile(user.doctor_id).then((doc) => {
        if (doc) {
          setProfile((p) => ({
            ...p,
            name: doc.name || p.name,
            email: doc.email || p.email,
            phone: doc.phone || p.phone,
            specialization: doc.specialization || p.specialization,
            photoUrl: doc.photoUrl !== undefined && doc.photoUrl !== null ? doc.photoUrl : p.photoUrl,
          }));
        }
      }).catch(() => { });
    }
  }, [isAdmin, user.admin_id, user.doctor_id]);

  const handleSave = async (e) => {
    e.preventDefault();
    setSubmitError('');
    const errs = {};
    if (!profile.name || profile.name.trim().length < 2) {
      errs.name = 'Full display name is required (at least 2 characters).';
    }
    if (!profile.email || !isValidEmail(profile.email)) {
      errs.email = 'Enter a valid official email address.';
    }
    if (!profile.phone || !isValidPhone(profile.phone)) {
      errs.phone = 'Enter a valid phone number (e.g. 0771234567).';
    }
    if (!isAdmin && (!profile.specialization || !profile.specialization.trim())) {
      errs.specialization = 'Clinical specialization is required.';
    }
    if (profile.password && profile.password.length < 6) {
      errs.password = 'New password must be at least 6 characters.';
    }
    if (profile.password && profile.password !== profile.confirmPassword) {
      errs.confirmPassword = 'Passwords do not match.';
    }
    if (Object.keys(errs).length > 0) {
      setErrors(errs);
      return;
    }
    setErrors({});
    setSaving(true);
    try {
      const updatedUser = {
        ...user,
        name: profile.name.trim(),
        email: profile.email.trim(),
        phone: profile.phone.trim(),
        specialization: profile.specialization.trim(),
        photoUrl: profile.photoUrl || '',
      };

      if (isAdmin && user.admin_id) {
        const adminPayload = {
          name: updatedUser.name,
          email: updatedUser.email,
          phone: updatedUser.phone,
          photoUrl: updatedUser.photoUrl,
        };
        if (profile.password) {
          adminPayload.password = profile.password;
        }
        await api.updateAdminProfile(user.admin_id, adminPayload);
      } else if (!isAdmin && user.doctor_id) {
        const docPayload = {
          name: updatedUser.name,
          email: updatedUser.email,
          phone: updatedUser.phone,
          specialization: updatedUser.specialization,
          photoUrl: updatedUser.photoUrl,
        };
        if (profile.password) {
          docPayload.password = profile.password;
        }
        await api.updateDoctorProfile(user.doctor_id, docPayload);
      }

      if (onUpdateUser) {
        onUpdateUser(updatedUser);
      }

      toast.success('Profile Saved', 'Your account profile has been updated.');
      setSuccessMsg(true);
      setTimeout(() => {
        setSuccessMsg(false);
        onClose();
      }, 1200);
    } catch (err) {
      const msg = err?.message || 'Unable to save profile changes.';
      setSubmitError(msg);
      toast.error('Update Failed', msg);
    } finally {
      setSaving(false);
    }
  };

  const initials = (profile.name || user.name || 'MC')
    .split(' ')
    .map((w) => w[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <Modal
      title={isAdmin ? 'Administrator Profile & Account' : 'Doctor Profile & Clinical Credentials'}
      onClose={onClose}
      footer={
        <>
          <button className="btn-secondary" onClick={onClose} type="button">Cancel</button>
          <button className="btn-primary" onClick={handleSave} disabled={saving} type="button">
            {saving ? 'Saving...' : 'Save Profile Changes'}
          </button>
        </>
      }
    >
      {submitError && <div className="error-banner">{submitError}</div>}

      {successMsg && (
        <div
          style={{
            background: 'var(--emerald-50)',
            color: 'var(--emerald-600)',
            border: '1px solid var(--emerald-200)',
            padding: '0.75rem 1rem',
            borderRadius: 'var(--radius-md)',
            marginBottom: '1rem',
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            fontWeight: 600,
            fontSize: '0.88rem',
          }}
        >
          <CheckCircle2 size={16} /> Profile credentials updated successfully!
        </div>
      )}

      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: '1rem',
          padding: '1rem',
          background: 'var(--slate-50)',
          borderRadius: 'var(--radius-md)',
          marginBottom: '1.25rem',
          border: '1px solid var(--slate-100)',
        }}
      >
        <AvatarCircle
          name={profile.name || user.name}
          photoUrl={profile.photoUrl}
          size={64}
          fontSize="1.4rem"
          gradient="var(--grad-sunset)"
          style={{ boxShadow: 'var(--shadow-rose)' }}
        />
        <div style={{ flex: 1, minWidth: 0 }}>
          <h3 style={{ fontSize: '1.05rem', fontWeight: 800, color: 'var(--slate-900)', margin: 0 }}>
            {profile.name}
          </h3>
          <p style={{ margin: '0.2rem 0 0', fontSize: '0.8rem', color: 'var(--slate-500)' }}>
            {isAdmin ? 'System Administrator • MotherCare+ HQ' : profile.specialization}
          </p>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginTop: '0.45rem', flexWrap: 'wrap' }}>
            <span className="badge-pill active" style={{ fontSize: '0.7rem' }}>
              {isAdmin ? 'Super Admin Access' : 'Board Certified Specialist'}
            </span>
            <label className="btn-secondary btn-sm" style={{ cursor: 'pointer', display: 'inline-flex', alignItems: 'center', gap: '0.35rem', padding: '0.2rem 0.55rem', fontSize: '0.72rem' }}>
              <Camera size={12} /> {profile.photoUrl ? 'Change Photo' : 'Add Photo'}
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
                    setProfile((p) => ({ ...p, photoUrl: dataUrl }));
                  } catch (err) {
                    toast.error('Image Error', err?.message || 'Failed to load selected image.');
                  }
                }}
              />
            </label>
            {profile.photoUrl && (
              <button
                type="button"
                className="btn-secondary btn-sm"
                style={{ color: 'var(--rose-600)', padding: '0.2rem 0.55rem', fontSize: '0.72rem' }}
                onClick={() => setProfile((p) => ({ ...p, photoUrl: '' }))}
              >
                Remove
              </button>
            )}
          </div>
        </div>
      </div>

      <form noValidate onSubmit={handleSave}>
        <div className="form-group">
          <label>Full Display Name *</label>
          <input
            value={profile.name}
            className={errors.name ? 'input-error' : ''}
            onChange={(e) => { setProfile((p) => ({ ...p, name: e.target.value })); setErrors((p) => ({ ...p, name: '' })); }}
            placeholder="e.g. Dr. Nimal Wickramasinghe"
          />
          {errors.name && <span className="field-error">{errors.name}</span>}
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <div className="form-group">
            <label>Official Email Address *</label>
            <input
              type="email"
              value={profile.email}
              className={errors.email ? 'input-error' : ''}
              onChange={(e) => { setProfile((p) => ({ ...p, email: e.target.value })); setErrors((p) => ({ ...p, email: '' })); }}
              placeholder="e.g. doctor@mothercare.lk"
            />
            {errors.email && <span className="field-error">{errors.email}</span>}
          </div>
          <div className="form-group">
            <label>Contact Phone Number *</label>
            <input
              value={profile.phone}
              className={errors.phone ? 'input-error' : ''}
              onChange={(e) => { setProfile((p) => ({ ...p, phone: e.target.value })); setErrors((p) => ({ ...p, phone: '' })); }}
              placeholder="e.g. 0771234567"
            />
            {errors.phone && <span className="field-error">{errors.phone}</span>}
          </div>
        </div>

        {!isAdmin && (
          <div className="form-group">
            <label>Clinical Specialization / Department *</label>
            <input
              value={profile.specialization}
              className={errors.specialization ? 'input-error' : ''}
              onChange={(e) => { setProfile((p) => ({ ...p, specialization: e.target.value })); setErrors((p) => ({ ...p, specialization: '' })); }}
              placeholder="e.g. Consultant Obstetrician & Gynaecologist"
            />
            {errors.specialization && <span className="field-error">{errors.specialization}</span>}
          </div>
        )}

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <div className="form-group">
            <label>Update Password (Optional)</label>
            <input
              type="password"
              value={profile.password}
              className={errors.password ? 'input-error' : ''}
              onChange={(e) => { setProfile((p) => ({ ...p, password: e.target.value })); setErrors((p) => ({ ...p, password: '', confirmPassword: '' })); }}
              placeholder="Leave blank to keep existing"
            />
            {errors.password && <span className="field-error">{errors.password}</span>}
          </div>
          <div className="form-group">
            <label>Re-enter New Password</label>
            <input
              type="password"
              value={profile.confirmPassword}
              className={errors.confirmPassword ? 'input-error' : ''}
              onChange={(e) => { setProfile((p) => ({ ...p, confirmPassword: e.target.value })); setErrors((p) => ({ ...p, confirmPassword: '' })); }}
              placeholder="Re-enter new password"
            />
            {errors.confirmPassword && <span className="field-error">{errors.confirmPassword}</span>}
          </div>
        </div>

        <div
          style={{
            fontSize: '0.78rem',
            color: 'var(--slate-500)',
            background: 'var(--slate-50)',
            padding: '0.65rem 0.85rem',
            borderRadius: 'var(--radius-sm)',
            border: '1px dashed var(--slate-200)',
            marginTop: '0.5rem',
          }}
        >
          {isAdmin ? (
            <span><strong>Administrator Privilege:</strong> Full administrative rights to manage hospital records, user accounts, and maternal health registries.</span>
          ) : (
            <span><strong>Clinical License:</strong> SLMC #48291 Verified. Changes reflect on digital prescriptions and patient consultation notes.</span>
          )}
        </div>
      </form>
    </Modal>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   DOCTOR DASHBOARD (Clinical Workflow View)
   ═══════════════════════════════════════════════════════════════════════════ */
function DoctorDashboard({ user, setPage, setSelectedMother }) {
  const refreshKey = React.useContext(RefreshContext);
  const [stats, setStats] = useState(null);
  const [loadError, setLoadError] = useState('');

  const loadStats = useCallback(() => {
    setLoadError('');
    api.doctorStats(user.doctor_id)
      .then(setStats)
      .catch((err) => setLoadError(err?.message || 'Unable to load doctor dashboard statistics.'));
  }, [user.doctor_id]);

  useEffect(() => {
    loadStats();
  }, [loadStats, refreshKey]);

  if (loadError && !stats) return <ErrorState message={loadError} onRetry={loadStats} />;
  if (!stats) return <LoadingSpinner />;

  return (
    <>
      <div className="page-header">
        <div className="page-header-title">
          <h1><LayoutDashboard size={28} color="var(--rose-500)" /> Clinical Dashboard</h1>
          <p>Welcome back, {user.name} — here is your daily patient workflow overview</p>
        </div>
        <button className="btn-primary" onClick={() => setPage('appointments')}>
          <Calendar size={16} /> View Appointments
        </button>
      </div>

      {/* KPI Stats Grid */}
      <div className="stats-grid">
        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper sky"><Calendar size={22} /></div>
            <span className="stat-trend-tag positive">Today</span>
          </div>
          <div className="stat-number">{stats.todayAppointmentsCount}</div>
          <div className="stat-label-text">Today's Consultations</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper amber"><Clock size={22} /></div>
            <span className="stat-trend-tag alert">Action Needed</span>
          </div>
          <div className="stat-number" style={{ color: 'var(--amber-600)' }}>{stats.pendingAppointmentsCount}</div>
          <div className="stat-label-text">Pending Approvals</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper rose"><AlertTriangle size={22} /></div>
            <span className="stat-trend-tag alert">Monitor</span>
          </div>
          <div className="stat-number" style={{ color: 'var(--rose-600)' }}>{stats.highRiskPatientsCount}</div>
          <div className="stat-label-text">High-Risk Patients</div>
        </div>

        <div className="stat-card-modern">
          <div className="stat-card-top">
            <div className="stat-icon-wrapper emerald"><CheckCircle2 size={22} /></div>
            <span className="stat-trend-tag positive">Done</span>
          </div>
          <div className="stat-number">{stats.completedAppointmentsCount}</div>
          <div className="stat-label-text">Completed Consultations</div>
        </div>
      </div>

      {/* Dual Tables */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' }}>
        <div className="card-modern">
          <div className="card-modern-header">
            <h2><Calendar size={18} color="var(--sky-500)" /> Upcoming Appointments</h2>
            <button className="btn-secondary btn-sm" onClick={() => setPage('appointments')}>View All</button>
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Patient</th>
                  <th>Date & Time</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(stats.upcomingAppointments || []).map((a) => (
                  <tr key={a.appointmentId}>
                    <td>
                      <div style={{ fontWeight: 700, color: 'var(--rose-600)' }}>{a.motherName}</div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)' }}>{a.reason}</div>
                    </td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{a.appointmentDate}</div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)' }}>{a.appointmentTime}</div>
                    </td>
                    <td><StatusBadge status={a.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="card-modern">
          <div className="card-modern-header">
            <h2><Users size={18} color="var(--rose-500)" /> Assigned Patients</h2>
            <button className="btn-secondary btn-sm" onClick={() => setPage('patients')}>View All</button>
          </div>
          <div className="table-responsive">
            <table className="modern-table">
              <thead>
                <tr>
                  <th>Mother</th>
                  <th>Week</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(stats.assignedPatients || []).map((m) => (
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
                    <td><span style={{ fontWeight: 600 }}>Week {m.currentWeek || '—'}</span></td>
                    <td><StatusBadge status={m.pregnancyStatus || m.riskLevel} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </>
  );
}

/* ═══════════════════════════════════════════════════════════════════════════
   MAIN APP ORCHESTRATOR
   ═══════════════════════════════════════════════════════════════════════════ */
function AppContent() {
  const toast = useToast();
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('mc_user')) || null;
    } catch {
      return null;
    }
  });
  const [authView, setAuthView] = useState('landing'); // 'landing' | 'login'

  const [page, setPage] = useState('dashboard');
  const [pageHistory, setPageHistory] = useState([]);
  const [selectedMother, setSelectedMother] = useState(null);
  const [selectedAppointment, setSelectedAppointment] = useState(null);
  const [searchOpen, setSearchOpen] = useState(false);
  const [newMotherModal, setNewMotherModal] = useState(false);
  const [newMotherForm, setNewMotherForm] = useState({});
  const [newMotherErrors, setNewMotherErrors] = useState({});
  const [creatingMother, setCreatingMother] = useState(false);
  const [createdMotherCreds, setCreatedMotherCreds] = useState(null);
  const [profileModalOpen, setProfileModalOpen] = useState(false);
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // High risk, pending & notification counts
  const [highRiskCount, setHighRiskCount] = useState(0);
  const [pendingAppCount, setPendingAppCount] = useState(0);
  const [notificationsCount, setNotificationsCount] = useState(0);
  const [refreshKey, setRefreshKey] = useState(0);
  const [isRefreshing, setIsRefreshing] = useState(false);

  const refreshCounts = useCallback(() => {
    if (!user) return;
    if (user.role === 'admin') {
      api.adminStats()
        .then((stats) => {
          setHighRiskCount(stats.highRiskPregnancies || 0);
          setPendingAppCount(stats.pendingAppointments || 0);
        })
        .catch(() => { });
    } else {
      api.doctorStats(user?.doctor_id)
        .then((stats) => {
          setHighRiskCount(stats.highRiskPatientsCount || 0);
          setPendingAppCount(stats.pendingAppointmentsCount || 0);
        })
        .catch(() => { });
    }
    api.getNotifications()
      .then((list) => {
        setNotificationsCount(Array.isArray(list) ? list.length : 0);
      })
      .catch(() => { });
  }, [user]);

  const handleRefresh = useCallback((silent = false) => {
    if (!user) return;
    setRefreshKey((k) => k + 1);
    refreshCounts();
    if (!silent) {
      setIsRefreshing(true);
      setTimeout(() => {
        setIsRefreshing(false);
        toast.success('Data Refreshed', 'Latest records synced from server.');
      }, 600);
    }
  }, [user, refreshCounts, toast]);

  useEffect(() => {
    refreshCounts();
  }, [page, refreshCounts]);

  // Auto-sync every 15s and on tab focus so mobile app updates appear automatically
  useEffect(() => {
    if (!user) return;
    const intervalId = setInterval(() => {
      if (!document.hidden) handleRefresh(true);
    }, 15000);

    const onFocus = () => handleRefresh(true);
    const onVisibilityChange = () => {
      if (!document.hidden) handleRefresh(true);
    };

    window.addEventListener('focus', onFocus);
    document.addEventListener('visibilitychange', onVisibilityChange);
    return () => {
      clearInterval(intervalId);
      window.removeEventListener('focus', onFocus);
      document.removeEventListener('visibilitychange', onVisibilityChange);
    };
  }, [user, handleRefresh]);

  const getPageTitle = (p) => {
    const map = {
      dashboard: 'Dashboard Overview',
      radar: 'High-Risk Mother Radar',
      mothers: 'Registered Mothers',
      patients: 'My Assigned Patients',
      appointments: 'Clinical Appointments',
      doctors: 'Obstetricians & Doctors',
      midwives: 'Public Health Midwives',
      exercises: 'Exercise & Yoga Plans',
      nutrition: 'Nutrition & Diets',
      notifications: 'Clinical Notifications',
      feedback: 'Mother Feedback & Reviews',
      'patient-dossier': 'Patient Clinical Dossier',
      diagnose: 'Clinical Diagnosis & Rx',
    };
    return map[p] || 'MotherCare+';
  };

  const navigateTo = (targetPage, extra = {}) => {
    if (targetPage !== page) {
      setPageHistory((prev) => [...prev, page]);
      setPage(targetPage);
    }
    if (extra.motherId !== undefined) setSelectedMother(extra.motherId);
    if (extra.appointment !== undefined) setSelectedAppointment(extra.appointment);
  };

  const handleBack = () => {
    if (page === 'patient-dossier') {
      setSelectedMother(null);
    }
    if (page === 'diagnose') {
      setSelectedAppointment(null);
    }
    if (pageHistory.length > 0) {
      const prev = pageHistory[pageHistory.length - 1];
      setPageHistory((p) => p.slice(0, -1));
      setPage(prev);
    } else {
      setPage('dashboard');
    }
  };

  const handleLogin = (u) => {
    setUser(u);
    localStorage.setItem('mc_user', JSON.stringify(u));
    setPageHistory([]);
    setPage('dashboard');
  };

  const handleLogout = () => {
    setUser(null);
    localStorage.removeItem('mc_user');
    localStorage.removeItem('mc_token');
    setPageHistory([]);
    setPage('dashboard');
    setAuthView('landing');
  };

  const handleCreateMother = async () => {
    const errs = validateMotherForm(newMotherForm);
    if (Object.keys(errs).length > 0) {
      setNewMotherErrors(errs);
      toast.warning('Validation Error', Object.values(errs)[0]);
      return;
    }
    setNewMotherErrors({});
    setCreatingMother(true);
    try {
      const payload = {
        ...newMotherForm,
        name: newMotherForm.name.trim(),
        email: newMotherForm.email.trim(),
        phone: newMotherForm.phone.trim(),
        nic: newMotherForm.nic ? newMotherForm.nic.trim() : '',
        address: newMotherForm.address ? newMotherForm.address.trim() : '',
        currentWeek: newMotherForm.currentWeek ? Number(newMotherForm.currentWeek) : null,
      };
      const created = await api.createMother(payload);
      toast.success('Mother Registered', `${payload.name} has been added to MotherCare+.`);
      if (created?.tempPassword) {
        setCreatedMotherCreds({
          name: created.name || payload.name,
          email: created.email || payload.email,
          tempPassword: created.tempPassword,
        });
      }
      setNewMotherModal(false);
      setNewMotherForm({});
      setNewMotherErrors({});
      refreshCounts();
      setRefreshKey((k) => k + 1);
      navigateTo('mothers');
    } catch (err) {
      toast.error('Registration Failed', err.message || 'Could not register mother.');
    } finally {
      setCreatingMother(false);
    }
  };

  if (!user) {
    if (authView === 'login') {
      return <LoginPage onLogin={handleLogin} onBackToHome={() => setAuthView('landing')} />;
    }
    return (
      <LandingPage
        user={user}
        onSignIn={() => setAuthView('login')}
        onEnterWorkspace={() => { }}
      />
    );
  }

  const isAdmin = user.role === 'admin';

  const renderContent = () => {
    if (page === 'patient-dossier' && selectedMother) {
      return (
        <PatientDossier
          motherId={selectedMother}
          onBack={handleBack}
          isAdmin={isAdmin}
        />
      );
    }

    if (page === 'diagnose' && selectedAppointment) {
      return (
        <DiagnoseForm
          appointment={selectedAppointment}
          user={user}
          onBack={handleBack}
        />
      );
    }

    if (page === 'radar') {
      return (
        <HighRiskRadar
          setPage={navigateTo}
          setSelectedMother={(id) => {
            setSelectedMother(id);
            navigateTo('patient-dossier', { motherId: id });
          }}
          onBack={handleBack}
          isAdmin={isAdmin}
          user={user}
        />
      );
    }

    if (page === 'dashboard') {
      if (isAdmin) {
        return (
          <AdminDashboard
            setPage={navigateTo}
            setSelectedMother={(id) => {
              setSelectedMother(id);
              navigateTo('patient-dossier', { motherId: id });
            }}
          />
        );
      } else {
        return (
          <DoctorDashboard
            user={user}
            setPage={navigateTo}
            setSelectedMother={(id) => {
              setSelectedMother(id);
              navigateTo('patient-dossier', { motherId: id });
            }}
          />
        );
      }
    }

    if (page === 'mothers' || page === 'patients') {
      return (
        <AdminMothers
          setPage={navigateTo}
          setSelectedMother={(id) => {
            setSelectedMother(id);
            navigateTo('patient-dossier', { motherId: id });
          }}
          onOpenNewMother={() => setNewMotherModal(true)}
          onBack={handleBack}
          isAdmin={isAdmin}
          user={user}
        />
      );
    }

    if (page === 'appointments' && !isAdmin) {
      return (
        <AppointmentsView
          isAdmin={isAdmin}
          user={user}
          setPage={navigateTo}
          setSelectedMother={(id) => {
            setSelectedMother(id);
            navigateTo('patient-dossier', { motherId: id });
          }}
          setSelectedAppointment={(app) => {
            setSelectedAppointment(app);
            navigateTo('diagnose', { appointment: app });
          }}
          onBack={handleBack}
        />
      );
    }

    if (page === 'doctors') {
      return (
        <CrudPage
          title="Doctors"
          icon={Stethoscope}
          fetchFn={api.getDoctors}
          createFn={api.createDoctor}
          updateFn={api.updateDoctor}
          deleteFn={api.deleteDoctor}
          idKey="doctorId"
          onBack={handleBack}
          allowPasswordReset={true}
          columns={[
            {
              key: 'name',
              label: 'Doctor Name',
              render: (i) => <strong>{i.name}</strong>,
            },
            { key: 'specialization', label: 'Clinical Specialization' },
            { key: 'email', label: 'Email Address' },
            { key: 'phone', label: 'Contact Phone' },
          ]}
          formFields={[
            { key: 'name', label: 'Doctor Full Name', placeholder: 'e.g. Dr. Kasun Bandara' },
            { key: 'specialization', label: 'Clinical Specialization / Department', placeholder: 'e.g. Consultant Obstetrician & Gynaecologist' },
            { key: 'email', label: 'Official Email Address', type: 'email', placeholder: 'e.g. doctor@mothercare.lk' },
            { key: 'phone', label: 'Contact Phone Number', placeholder: 'e.g. 0771234567' },
            { key: 'password', label: 'Portal Password (Default: doctor123)', type: 'password', placeholder: 'Leave blank to keep default' },
            { key: 'confirmPassword', label: 'Re-enter Password', type: 'password', placeholder: 'Re-enter password to confirm' },
          ]}
        />
      );
    }

    if (page === 'midwives') {
      return (
        <CrudPage
          title="Midwives"
          icon={HeartPulse}
          fetchFn={api.getMidwives}
          createFn={api.createMidwife}
          updateFn={api.updateMidwife}
          deleteFn={api.deleteMidwife}
          idKey="midwifeId"
          onBack={handleBack}
          allowEdit={false}
          columns={[
            {
              key: 'name',
              label: 'Midwife Name',
              render: (i) => <strong>{i.name}</strong>,
            },
            { key: 'area', label: 'Public Health Ward / Area' },
            { key: 'email', label: 'Email Address' },
            { key: 'phone', label: 'Contact Phone' },
          ]}
          formFields={[
            { key: 'name', label: 'Midwife Full Name', placeholder: 'e.g. Kumari Perera' },
            { key: 'area', label: 'Assigned Public Health Area / MOH Ward', placeholder: 'e.g. Colombo 07 - Cinnamon Gardens Ward' },
            { key: 'email', label: 'Official Email Address', type: 'email', placeholder: 'e.g. kumari@mothercare.lk' },
            { key: 'phone', label: 'Contact Phone Number', placeholder: 'e.g. 0761122334' },
            { key: 'password', label: 'Portal Password (Default: midwife123)', type: 'password', placeholder: 'Leave blank to keep default' },
            { key: 'confirmPassword', label: 'Re-enter Password', type: 'password', placeholder: 'Re-enter password to confirm' },
          ]}
        />
      );
    }

    if (page === 'exercises') {
      return (
        <ContentCMS
          title="Exercise Plans"
          icon={Activity}
          fetchFn={api.getExercisePlans}
          createFn={api.createExercisePlan}
          updateFn={api.updateExercisePlan}
          deleteFn={api.deleteExercisePlan}
          onBack={handleBack}
        />
      );
    }

    if (page === 'nutrition') {
      return (
        <ContentCMS
          title="Nutrition Guides"
          icon={Apple}
          fetchFn={api.getNutritionGuides}
          createFn={api.createNutritionGuide}
          updateFn={api.updateNutritionGuide}
          deleteFn={api.deleteNutritionGuide}
          onBack={handleBack}
        />
      );
    }

    if (page === 'notifications') {
      return <NotificationsCenter onBack={handleBack} />;
    }

    if (page === 'feedback') {
      return <FeedbackPage isAdmin={isAdmin} onBack={handleBack} />;
    }

    return (
      <AdminDashboard
        setPage={navigateTo}
        setSelectedMother={(id) => {
          setSelectedMother(id);
          navigateTo('patient-dossier', { motherId: id });
        }}
      />
    );
  };

  return (
    <div className="app-layout">
      <Sidebar
        user={user}
        page={page}
        setPage={(p) => {
          navigateTo(p);
          setSelectedMother(null);
          setSelectedAppointment(null);
        }}
        onLogout={handleLogout}
        onOpenProfile={() => setProfileModalOpen(true)}
        highRiskCount={highRiskCount}
        pendingAppCount={pendingAppCount}
        isCollapsed={sidebarCollapsed}
        onToggleCollapse={() => setSidebarCollapsed((c) => !c)}
        isMobileOpen={mobileMenuOpen}
        onCloseMobile={() => setMobileMenuOpen(false)}
      />

      <div className={`main-wrapper ${sidebarCollapsed ? 'sidebar-collapsed' : ''}`}>
        <Topbar
          user={user}
          pageTitle={getPageTitle(page)}
          onNewMotherClick={() => setNewMotherModal(true)}
          notificationsCount={notificationsCount}
          onOpenNotifications={() => navigateTo('notifications')}
          canGoBack={page !== 'dashboard'}
          onBack={handleBack}
          onOpenSearch={() => setSearchOpen(true)}
          onOpenMobile={() => setMobileMenuOpen(true)}
          onOpenProfile={() => setProfileModalOpen(true)}
          onRefreshCounts={refreshCounts}
          onRefresh={() => handleRefresh(false)}
          isRefreshing={isRefreshing}
        />

        <RefreshContext.Provider value={refreshKey}>
          <main className="page-container">{renderContent()}</main>
        </RefreshContext.Provider>
      </div>

      {/* Role-Aware Global Search Modal (Ctrl+K) */}
      {searchOpen && (
        <GlobalSearchModal
          user={user}
          onClose={() => setSearchOpen(false)}
          onNavigate={(targetPage, motherId) => {
            if (targetPage === 'patient-dossier' && motherId) {
              setSelectedMother(motherId);
              navigateTo('patient-dossier', { motherId });
            } else {
              navigateTo(targetPage);
            }
          }}
        />
      )}

      {/* User Profile & Account Settings Modal (Admin & Doctor) */}
      {profileModalOpen && (
        <UserProfileModal
          user={user}
          onClose={() => setProfileModalOpen(false)}
          onUpdateUser={(updated) => {
            setUser(updated);
            localStorage.setItem('mc_user', JSON.stringify(updated));
          }}
        />
      )}

      {/* New Mother Registration Modal */}
      {newMotherModal && (
        <Modal
          title="Register Pregnant Mother into System"
          onClose={() => { setNewMotherModal(false); setNewMotherErrors({}); }}
          footer={
            <>
              <button className="btn-secondary" onClick={() => { setNewMotherModal(false); setNewMotherErrors({}); }}>Cancel</button>
              <button className="btn-primary" onClick={handleCreateMother} disabled={creatingMother}>
                {creatingMother ? 'Registering...' : 'Save & Register'}
              </button>
            </>
          }
        >
          <div className="form-group">
            <label>Mother Full Name *</label>
            <input
              value={newMotherForm.name || ''}
              className={newMotherErrors.name ? 'input-error' : ''}
              onChange={(e) => { setNewMotherForm((p) => ({ ...p, name: e.target.value })); setNewMotherErrors((p) => ({ ...p, name: '' })); }}
              placeholder="e.g. Kasuni Jayawardena"
            />
            {newMotherErrors.name && <span className="field-error">{newMotherErrors.name}</span>}
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Email Address *</label>
              <input
                type="email"
                value={newMotherForm.email || ''}
                className={newMotherErrors.email ? 'input-error' : ''}
                onChange={(e) => { setNewMotherForm((p) => ({ ...p, email: e.target.value })); setNewMotherErrors((p) => ({ ...p, email: '' })); }}
                placeholder="e.g. kasuni@gmail.com"
              />
              {newMotherErrors.email && <span className="field-error">{newMotherErrors.email}</span>}
            </div>
            <div className="form-group">
              <label>Contact Phone *</label>
              <input
                value={newMotherForm.phone || ''}
                className={newMotherErrors.phone ? 'input-error' : ''}
                onChange={(e) => { setNewMotherForm((p) => ({ ...p, phone: e.target.value })); setNewMotherErrors((p) => ({ ...p, phone: '' })); }}
                placeholder="07xxxxxxxx"
              />
              {newMotherErrors.phone && <span className="field-error">{newMotherErrors.phone}</span>}
            </div>
          </div>
          <div className="form-group">
            <label>Residential Address</label>
            <input
              value={newMotherForm.address || ''}
              onChange={(e) => setNewMotherForm((p) => ({ ...p, address: e.target.value }))}
              placeholder="No, Street, City"
            />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Date of Birth</label>
              <input
                type="date"
                value={newMotherForm.dateOfBirth || ''}
                className={newMotherErrors.dateOfBirth ? 'input-error' : ''}
                onChange={(e) => { setNewMotherForm((p) => ({ ...p, dateOfBirth: e.target.value })); setNewMotherErrors((p) => ({ ...p, dateOfBirth: '' })); }}
              />
              {newMotherErrors.dateOfBirth && <span className="field-error">{newMotherErrors.dateOfBirth}</span>}
            </div>
            <div className="form-group">
              <label>NIC Number</label>
              <input
                value={newMotherForm.nic || ''}
                className={newMotherErrors.nic ? 'input-error' : ''}
                onChange={(e) => { setNewMotherForm((p) => ({ ...p, nic: e.target.value })); setNewMotherErrors((p) => ({ ...p, nic: '' })); }}
                placeholder="e.g. 199612345678"
              />
              {newMotherErrors.nic && <span className="field-error">{newMotherErrors.nic}</span>}
            </div>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Blood Group</label>
              <select
                value={newMotherForm.bloodGroup || ''}
                onChange={(e) => setNewMotherForm((p) => ({ ...p, bloodGroup: e.target.value }))}
              >
                <option value="">Select blood group...</option>
                <option value="O+">O+</option>
                <option value="O-">O-</option>
                <option value="A+">A+</option>
                <option value="A-">A-</option>
                <option value="B+">B+</option>
                <option value="B-">B-</option>
                <option value="AB+">AB+</option>
                <option value="AB-">AB-</option>
              </select>
            </div>
            <div className="form-group">
              <label>Current Gestational Week</label>
              <input
                type="number"
                min="1"
                max="42"
                value={newMotherForm.currentWeek || ''}
                className={newMotherErrors.currentWeek ? 'input-error' : ''}
                onChange={(e) => { setNewMotherForm((p) => ({ ...p, currentWeek: e.target.value })); setNewMotherErrors((p) => ({ ...p, currentWeek: '' })); }}
                placeholder="e.g. 24"
              />
              {newMotherErrors.currentWeek && <span className="field-error">{newMotherErrors.currentWeek}</span>}
            </div>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label>Estimated Due Date</label>
              <input
                type="date"
                value={newMotherForm.dueDate || ''}
                onChange={(e) => setNewMotherForm((p) => ({ ...p, dueDate: e.target.value }))}
              />
            </div>
            <div className="form-group">
              <label>Risk Classification</label>
              <select
                value={newMotherForm.pregnancyStatus || 'Active'}
                onChange={(e) => setNewMotherForm((p) => ({ ...p, pregnancyStatus: e.target.value }))}
              >
                <option value="Active">Normal / Active</option>
                <option value="High Risk">High Risk (Requires Monitoring)</option>
              </select>
            </div>
          </div>
        </Modal>
      )}

      {/* Generated Mother Credentials Modal */}
      {createdMotherCreds && (
        <Modal
          title="Mother Account Created"
          onClose={() => setCreatedMotherCreds(null)}
          footer={
            <>
              <button
                className="btn-secondary"
                onClick={() => {
                  navigator.clipboard?.writeText(createdMotherCreds.tempPassword);
                  toast.success('Copied', 'Temporary password copied to clipboard.');
                }}
              >
                Copy Password
              </button>
              <button className="btn-primary" onClick={() => setCreatedMotherCreds(null)}>
                Done
              </button>
            </>
          }
        >
          <p style={{ marginBottom: '1rem', color: 'var(--text-secondary)' }}>
            Please share these login credentials with <strong>{createdMotherCreds.name}</strong>. This temporary password is only shown once.
          </p>
          <div className="form-group">
            <label>Email</label>
            <input value={createdMotherCreds.email || ''} readOnly />
          </div>
          <div className="form-group">
            <label>Temporary Password</label>
            <input
              value={createdMotherCreds.tempPassword}
              readOnly
              style={{ fontFamily: 'monospace', fontWeight: 700, letterSpacing: '0.05em' }}
            />
          </div>
        </Modal>
      )}
    </div>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <ToastProvider>
        <AppContent />
      </ToastProvider>
    </ErrorBoundary>
  );
}
