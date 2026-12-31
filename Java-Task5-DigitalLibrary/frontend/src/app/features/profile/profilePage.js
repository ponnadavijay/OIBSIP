import { h, toast } from '../../shared/dom.js';
import { field, form } from '../../shared/forms.js';
import { changePassword, saveProfile, session } from '../../shared/session.js';

export function profilePage({ refresh }) {
  const { user } = session;
  return h('section', null,
    h('div', { class: 'profile-head' },
      h('span', { class: 'avatar' }, user.name[0].toUpperCase()),
      h('div', null, h('h1', null, user.name), h('p', null, `${user.email}, ${user.role === 'ADMIN' ? 'librarian' : 'member'}`))),
    h('div', { class: 'two' },
      h('article', { class: 'card' },
        h('h2', null, 'Your details'),
        form('Save profile', [
          field('Name', { name: 'name', value: user.name, autocomplete: 'name', maxlength: 80, required: true }),
        ], async (values) => {
          await saveProfile(values);
          toast('Profile saved');
          refresh();
        })),
      h('article', { class: 'card' },
        h('h2', null, 'Change password'),
        form('Change password', [
          field('Current password', { name: 'currentPassword', type: 'password', autocomplete: 'current-password', required: true }),
          field('New password (8 or more characters, with a number)', {
            name: 'password', type: 'password', autocomplete: 'new-password',
            minlength: 8, maxlength: 72, pattern: '.*\\d.*', title: 'Include at least one number', required: true,
          }),
        ], async (values, element) => {
          await changePassword(values);
          element.reset();
          toast('Password changed. Other devices have been logged out.');
        }))));
}
