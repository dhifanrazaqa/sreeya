import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url || '';
    const isAuthCheck = url.includes('/api/auth/login') || url.includes('/api/auth/profile');
    if (status === 401 && !isAuthCheck && window.location.pathname !== '/login') {
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export function getErrorMessage(error, fallback = 'Terjadi kesalahan. Silakan coba lagi.') {
  const data = error?.response?.data;
  if (data?.errors && typeof data.errors === 'object') {
    const firstFieldError = Object.values(data.errors)[0];
    if (firstFieldError) return firstFieldError;
  }
  if (data?.message) return data.message;
  return fallback;
}

export default api;
