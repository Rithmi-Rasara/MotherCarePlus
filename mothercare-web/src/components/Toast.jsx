import React, { createContext, useContext, useState, useCallback } from 'react';
import { CheckCircle2, AlertTriangle, Info, X, XCircle } from 'lucide-react';

const ToastContext = createContext(null);

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const remove = useCallback((id) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const push = useCallback((type, title, message = '') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, type, title, message }]);
    setTimeout(() => remove(id), 3800);
  }, [remove]);

  const toast = {
    success: (title, msg) => push('success', title, msg),
    error: (title, msg) => push('error', title, msg),
    warning: (title, msg) => push('warning', title, msg),
    info: (title, msg) => push('info', title, msg),
  };

  const icons = {
    success: <CheckCircle2 size={18} color="#10b981" style={{ flexShrink: 0, marginTop: 2 }} />,
    error: <XCircle size={18} color="#ef4444" style={{ flexShrink: 0, marginTop: 2 }} />,
    warning: <AlertTriangle size={18} color="#f59e0b" style={{ flexShrink: 0, marginTop: 2 }} />,
    info: <Info size={18} color="#a855f7" style={{ flexShrink: 0, marginTop: 2 }} />,
  };

  return (
    <ToastContext.Provider value={toast}>
      {children}
      <div className="toast-stack" aria-live="polite">
        {toasts.map((t) => (
          <div key={t.id} className={`toast-item ${t.type}`}>
            {icons[t.type]}
            <div style={{ flex: 1, minWidth: 0 }}>
              <div style={{ fontWeight: 700, fontSize: '0.88rem', color: 'var(--slate-900)' }}>{t.title}</div>
              {t.message && (
                <div style={{ fontSize: '0.78rem', color: 'var(--slate-500)', marginTop: 2 }}>{t.message}</div>
              )}
            </div>
            <button
              onClick={() => remove(t.id)}
              style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--slate-400)', padding: 2 }}
              aria-label="Dismiss notification"
            >
              <X size={14} />
            </button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const ctx = useContext(ToastContext);
  if (!ctx) {
    return {
      success: () => {},
      error: () => {},
      warning: () => {},
      info: () => {},
    };
  }
  return ctx;
}
