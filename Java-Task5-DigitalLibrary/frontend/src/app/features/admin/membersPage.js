import { h, toast } from '../../shared/dom.js';
import { actionButton } from '../../shared/forms.js';
import { get, request } from '../../shared/http.js';
import { table } from '../../shared/table.js';

export async function membersPage({ refresh }) {
  const members = await get('/admin/members');
  return h('section', null,
    h('h1', null, 'Members'),
    table([
      ['Name', (m) => m.name],
      ['Email', (m) => m.email],
      ['Status', (m) => (m.active ? h('span', { class: 'pill pill--ok' }, 'Active') : h('span', { class: 'pill pill--low' }, 'Blocked'))],
      ['', (m) => actionButton(m.active ? 'Block' : 'Unblock', async () => {
        await request(`/admin/members/${m.id}`, { method: 'PATCH', body: { active: !m.active } });
        toast(m.active ? `${m.name} is blocked` : `${m.name} can use the library again`);
        refresh();
      }, { class: 'quiet' })],
    ], members, 'Nobody has registered yet.'));
}
