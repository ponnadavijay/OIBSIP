import { formatDate, h } from '../../shared/dom.js';
import { get } from '../../shared/http.js';

export async function queriesPage() {
  const queries = await get('/admin/queries');
  return h('section', null,
    h('h1', null, 'Queries'),
    queries.length
      ? queries.map((q) =>
          h('article', { class: 'card query' },
            h('h2', null, q.subject),
            h('p', { class: 'muted' }, `${q.memberName}, `, h('a', { href: `mailto:${q.memberEmail}` }, q.memberEmail), `, ${formatDate(q.createdOn)}`),
            h('p', { class: 'query__text' }, q.message)))
      : h('p', { class: 'empty' }, 'No messages from members.'));
}
