import { homeOf, routes } from './routes.js';
import { drawShell } from './shell.js';
import { h } from './shared/dom.js';
import { loadUser, session } from './shared/session.js';

const main = document.getElementById('page');
let latest = 0;

export const go = (path) => {
  if (location.hash === `#${path}`) render();
  else location.hash = path;
};

function readHash() {
  const [path, query] = location.hash.slice(1).split('?');
  return { path, params: new URLSearchParams(query) };
}

async function render() {
  const turn = ++latest;
  const { path, params } = readHash();
  const route = routes[path];
  // The API checks roles as well; this only picks a page the user can use.
  if (!route || route.role !== (session.user?.role ?? null)) {
    location.replace(`#${homeOf(session.user)}`);
    return;
  }
  drawShell({ path, params, go });
  let content;
  try {
    content = await route.page({ params, go, refresh: render });
  } catch (error) {
    if (error.status === 401) return;
    content = h('p', { class: 'message message--error', role: 'alert' }, error.message);
  }
  // Ignore a slow page if the user has already moved on.
  if (turn === latest) main.replaceChildren(content);
}

export async function startRouter() {
  await loadUser();
  window.addEventListener('hashchange', render);
  window.addEventListener('session-ended', () => go('/login'));
  render();
}
