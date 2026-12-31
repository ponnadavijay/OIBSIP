import { get, post, request } from './http.js';

export const session = { user: null };

export async function loadUser() {
  session.user = await get('/auth/me').catch(() => null);
}

export async function login(credentials) {
  session.user = await post('/auth/login', credentials);
}

export async function saveProfile(values) {
  session.user = await request('/auth/me', { method: 'PUT', body: values });
}

export const changePassword = (values) => request('/auth/password', { method: 'PUT', body: values });

export async function logout() {
  await post('/auth/logout').catch(() => {});
  session.user = null;
}

/** Called when the server no longer accepts our session. */
export function endSession() {
  session.user = null;
  window.dispatchEvent(new Event('session-ended'));
}
