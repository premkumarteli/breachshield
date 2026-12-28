import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate, useLocation, useNavigate } from 'react-router-dom';
import api, { clearClientSession } from './lib/api';
import SearchPage from './pages/SearchPage';
import VerifyOtpPage from './pages/VerifyOtpPage';
import ScanningPage from './pages/ScanningPage';
import ResultsPage from './pages/ResultsPage';

export function VerifyOtpRedirect() {
  const location = useLocation();
  return <Navigate to="/verify" state={location.state} replace />;
}

function SessionWatcher() {
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    const endSession = (reason) => {
      if (typeof clearClientSession === 'function') {
        clearClientSession(reason);
      } else {
        sessionStorage.removeItem('osint_token');
        sessionStorage.removeItem('osint_verified_email');
        sessionStorage.removeItem('osint_target_email');
        sessionStorage.removeItem('osint_target_type');
        sessionStorage.removeItem('osint_session_id');
        if (reason) sessionStorage.setItem('osint_session_notice', reason);
      }
      navigate('/search', { replace: true });
    };

    const onSessionEnded = () => {
      navigate('/search', { replace: true });
    };
    window.addEventListener('breachshield:session-ended', onSessionEnded);

    if (process.env.NODE_ENV === 'test') {
      return () => window.removeEventListener('breachshield:session-ended', onSessionEnded);
    }

    const pingSession = async () => {
      const sessionId = sessionStorage.getItem('osint_session_id');
      const token = sessionStorage.getItem('osint_token');
      if (!sessionId && !token) return;

      try {
        if (sessionId && typeof api?.post === 'function') {
          const res = await api.post('/api/session/heartbeat', {
            sessionId,
            currentPage: location.pathname
          });
          if (res?.data?.terminated === true || (res?.data && res.data.active === false)) {
            await api.post('/api/auth/logout').catch(() => {});
            endSession('Session terminated by administrator.');
            return;
          }
        }
        if (token && typeof api?.get === 'function') {
          await api.get('/api/auth/me');
        }
      } catch (err) {
        const status = err?.response?.status;
        const code = err?.response?.data?.code;
        if (status === 401 || code === 'SESSION_TERMINATED' || code === 'TARGET_BLACKLISTED') {
          endSession(err?.response?.data?.error || 'Session ended by administrator.');
        }
      }
    };

    pingSession();
    const timer = setInterval(pingSession, 6000);
    return () => {
      clearInterval(timer);
      window.removeEventListener('breachshield:session-ended', onSessionEnded);
    };
  }, [location.pathname, navigate]);

  return null;
}

export default function AppRouter() {
  return (
    <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <SessionWatcher />
      <Routes>
        <Route path="/" element={<SearchPage />} />
        <Route path="/search" element={<SearchPage />} />
        <Route path="/verify" element={<VerifyOtpPage />} />
        <Route path="/verify-otp" element={<VerifyOtpRedirect />} />
        <Route path="/scanning" element={<ScanningPage />} />
        <Route path="/results" element={<ResultsPage />} />
        {/* Wildcard fallback redirects unknown routes directly to / */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
