import { clearToken, getToken } from './session.js';

/** Fired when the server rejects our token, so the app can return to login. */
export const SESSION_ENDED = 'session-ended';

export async function request(path, { method = 'GET', body } = {}) {
  const token = getToken();
  let response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers: {
        ...(body && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('Cannot reach the server. Check your connection and try again.');
  }

  const data = await response.json().catch(() => ({}));
  if (response.ok) return data;
  if (response.status === 401 && token) {
    clearToken();
    window.dispatchEvent(new Event(SESSION_ENDED));
  }
  const error = new Error(data.message ?? 'The server had a problem. Please try again.');
  error.status = response.status;
  throw error;
}
