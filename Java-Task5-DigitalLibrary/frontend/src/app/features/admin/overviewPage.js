import { cover } from '../../shared/bookArt.js';
import { formatDate, h } from '../../shared/dom.js';
import { get } from '../../shared/http.js';
import { stats } from '../../shared/stats.js';

const list = (title, link, linkText, rows, emptyText) =>
  h('article', { class: 'card' },
    h('div', { class: 'head' }, h('h2', null, title), h('a', { href: link }, linkText)),
    rows.length ? h('ul', { class: 'rows' }, rows) : h('p', { class: 'muted' }, emptyText));

export async function overviewPage() {
  const [books, loans, members, queries] = await Promise.all([
    get('/books'), get('/admin/loans'), get('/admin/members'), get('/admin/queries'),
  ]);
  const out = loans.filter((l) => !l.returnedOn);
  const overdue = out.filter((l) => l.fine);

  return h('section', null,
    h('h1', null, 'Overview'),
    stats([
      ['catalogue', 'Titles', books.length],
      ['loans', 'Books out', out.length],
      ['alert', 'Overdue', overdue.length, overdue.length > 0],
      ['members', 'Members', members.length],
    ]),
    h('div', { class: 'two' },
      list('Books out', '#/admin/loans', 'All loans',
        // Overdue books first, then whatever is due soonest.
        out.toSorted((a, b) => a.dueOn.localeCompare(b.dueOn)).slice(0, 5).map((l) =>
          h('li', null,
            cover({ title: l.bookTitle }),
            h('div', null, h('strong', null, l.bookTitle), h('span', { class: 'muted' }, l.memberName)),
            h('span', { class: `pill ${l.fine ? 'pill--low' : ''}` }, `Due ${formatDate(l.dueOn)}`))),
        'Every book is on the shelf.'),
      list('Messages', '#/admin/queries', 'All queries',
        queries.slice(0, 5).map((q) =>
          h('li', null, h('div', null, h('strong', null, q.subject), h('span', { class: 'muted' }, `${q.memberName}, ${formatDate(q.createdOn)}`)))),
        'No messages from members.')));
}
