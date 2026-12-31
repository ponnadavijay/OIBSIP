import { request } from '../../shared/api/http.js';

const post = (path) => (body) => request(`/auth${path}`, { method: 'POST', body });

export const authApi = {
  me: () => request('/auth/me'),
  updateMe: (body) => request('/auth/me', { method: 'PATCH', body }),
  changePassword: post('/change-password'),
  register: post('/register'),
  verifyEmail: post('/verify-email'),
  resendVerification: post('/resend-verification'),
  login: { user: post('/login'), admin: post('/admin/login') },
  forgotPassword: post('/forgot-password'),
  resetPassword: post('/reset-password'),
};
