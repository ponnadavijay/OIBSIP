const readCookie = (name) =>
  document.cookie.split('; ').find((c) => c.startsWith(`${name}=`))?.slice(name.length + 1);

export async function request(path, { method = 'GET', body } = {}) {
  let response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers: {
        ...(body && { 'Content-Type': 'application/json' }),
        ...(method !== 'GET' && { 'X-XSRF-TOKEN': readCookie('XSRF-TOKEN') ?? '' }),
      },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('Cannot reach the library. Check your connection and try again.');
  }
  const text = await response.text();
  let data = null;
  try {
    data = text && JSON.parse(text);
  } catch {
    // Not JSON; the status code below still tells us what happened.
  }
  if (response.ok) return data;
  const error = new Error(data?.message || 'Something went wrong. Please try again.');
  error.status = response.status;
  throw error;
}

export const get = (path) => request(path);
export const post = (path, body) => request(path, { method: 'POST', body });
