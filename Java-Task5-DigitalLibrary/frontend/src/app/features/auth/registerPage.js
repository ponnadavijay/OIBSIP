import { h, toast } from '../../shared/dom.js';
import { field, form } from '../../shared/forms.js';
import { post } from '../../shared/http.js';
import { authFrame } from './authFrame.js';

export const registerPage = ({ go }) =>
  authFrame(
    h('h1', null, 'Become a member'),
    form('Create account', [
      field('Name', { name: 'name', autocomplete: 'name', maxlength: 80, required: true }),
      field('Email', { name: 'email', type: 'email', autocomplete: 'email', required: true }),
      field('Password (8 or more characters, with a number)', {
        name: 'password', type: 'password', autocomplete: 'new-password',
        minlength: 8, maxlength: 72, pattern: '.*\\d.*', title: 'Include at least one number', required: true,
      }),
    ], async (values) => {
      await post('/auth/register', values);
      toast('Account created. You can log in now.');
      go('/login');
    }),
    h('p', null, 'Already a member? ', h('a', { href: '#/login' }, 'Log in')));
