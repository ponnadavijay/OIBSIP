import { homeOf, routes } from './routes.js';
import { h } from './shared/dom.js';
import { icon } from './shared/icon.js';
import { logout, session } from './shared/session.js';

const sidebar = document.getElementById('sidebar');
const toolbar = document.getElementById('toolbar');

const profileOf = (user) => (user.role === 'ADMIN' ? '/admin/profile' : '/profile');

/** The search box opens the member catalogue, or the book list for a librarian. */
function searchForm(user, params, go) {
  const isAdmin = user.role === 'ADMIN';
  return h('form', {
    class: 'search', role: 'search',
    onsubmit: (event) => {
      event.preventDefault();
      go(`${isAdmin ? '/admin/books' : '/catalogue'}?${new URLSearchParams(new FormData(event.target))}`);
    },
  },
  icon('search'),
  h('input', {
    type: 'search', name: 'search', value: params.get('search'),
    'aria-label': 'Title or author', placeholder: isAdmin ? 'Search the book list' : 'Search by title or author',
  }),
  h('button', null, 'Search'));
}

const accountMenu = (user, signOut) =>
  h('details', { class: 'account' },
    h('summary', null, h('span', { class: 'avatar' }, user.name[0].toUpperCase()), h('span', { class: 'account__name' }, user.name), icon('down')),
    h('div', { class: 'account__menu' },
      h('p', null, h('strong', null, user.name), h('span', { class: 'muted' }, user.email)),
      h('a', { href: `#${profileOf(user)}` }, 'Your profile'),
      user.role === 'USER' && h('a', { href: '#/my-books' }, 'Your loans'),
      h('button', { type: 'button', onclick: signOut }, 'Log out')));

/** Draws the sidebar and toolbar. Visitors who are not logged in see neither. */
export function drawShell({ path, params, go }) {
  const { user } = session;
  document.body.classList.toggle('guest', !user);
  if (!user) {
    sidebar.replaceChildren();
    toolbar.replaceChildren();
    return;
  }
  const signOut = () => logout().then(() => go('/login'));
  const links = Object.entries(routes)
    .filter(([, route]) => route.nav && route.role === user.role)
    .map(([to, route]) =>
      h('a', { href: `#${to}`, 'aria-current': to === path ? 'page' : null }, icon(route.icon), h('span', null, route.nav)));

  sidebar.replaceChildren(
    h('a', { class: 'brand', href: `#${homeOf(user)}` },
      h('img', { src: 'favicon.svg', alt: '', width: 36, height: 36 }),
      h('span', null, 'Reading Room', user.role === 'ADMIN' && h('small', null, 'Librarian'))),
    h('nav', { 'aria-label': 'Main' }, links),
    h('button', { type: 'button', class: 'sidebar__logout', onclick: signOut }, icon('logout'), h('span', null, 'Log out')));
  toolbar.replaceChildren(searchForm(user, params, go), accountMenu(user, signOut));
}
