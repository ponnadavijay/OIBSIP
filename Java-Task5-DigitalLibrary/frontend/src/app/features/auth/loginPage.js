import { homeOf } from '../../routes.js';
import { h } from '../../shared/dom.js';
import { field, form } from '../../shared/forms.js';
import { login, session } from '../../shared/session.js';

export const loginPage = ({ go }) =>
  h('section', { class: 'narrow' },
    h('h1', null, 'Log in to the library'),
    form('Log in', [
      field('Email', { name: 'email', type: 'email', autocomplete: 'email', required: true }),
      field('Password', { name: 'password', type: 'password', autocomplete: 'current-password', required: true }),
    ], async (values) => {
      await login(values);
      go(homeOf(session.user));
    }),
    h('p', null, 'New here? ', h('a', { href: '#/register' }, 'Create an account')));
