import axios from 'axios';

const API_BASE = process.env.REACT_APP_API_BASE || (typeof window !== 'undefined' && window.location?.hostname ? `http://${window.location.hostname}:5000` : 'http://localhost:5000');

export const api = axios.create({
  baseURL: API_BASE,
  withCredentials: true,
  timeout: 120000,
});

export function clearClientSession(notice = null) {
  if (typeof sessionStorage === 'undefined') return;
  sessionStorage.removeItem('osint_token');
  sessionStorage.removeItem('osint_verified_email');
  sessionStorage.removeItem('osint_target_email');
  sessionStorage.removeItem('osint_target_type');
  sessionStorage.removeItem('osint_session_id');
  if (notice) {
    sessionStorage.setItem('osint_session_notice', notice);
  }
  if (typeof window !== 'undefined' && typeof window.dispatchEvent === 'function') {
    window.dispatchEvent(new CustomEvent('breachshield:session-ended', { detail: { notice } }));
  }
}

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('osint_token');
  if (token && !config.headers['Authorization']) {
    config.headers['Authorization'] = `Bearer ${token}`;
  }
  return config;
}, (error) => Promise.reject(error));

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const code = error?.response?.data?.code;
    const msg = error?.response?.data?.error;
    if (code === 'SESSION_TERMINATED' || code === 'TARGET_BLACKLISTED' || code === 'MAINTENANCE_MODE') {
      clearClientSession(msg || 'Your session was ended by an administrator.');
      api.post('/api/auth/logout').catch(() => {});
    }
    return Promise.reject(error);
  }
);

export default api;

