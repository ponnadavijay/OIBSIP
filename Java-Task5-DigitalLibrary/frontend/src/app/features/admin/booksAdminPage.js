import { cover } from '../../shared/bookArt.js';
import { h, toast } from '../../shared/dom.js';
import { actionButton } from '../../shared/forms.js';
import { get, request } from '../../shared/http.js';
import { table } from '../../shared/table.js';

export async function booksAdminPage({ params, refresh }) {
  const books = await get(`/books?${new URLSearchParams({ search: params.get('search') ?? '' })}`);
  return h('section', null,
    h('div', { class: 'head' }, h('h1', null, 'Books'), h('a', { class: 'button', href: '#/admin/book' }, 'Add book')),
    table([
      ['Title', (b) => h('span', { class: 'with-cover' }, cover(b), b.title)],
      ['Author', (b) => b.author],
      ['ISBN', (b) => b.isbn],
      ['Category', (b) => b.category],
      ['Available', (b) => `${b.available} of ${b.quantity}`],
      ['', (b) => h('div', { class: 'actions' },
        h('a', { href: `#/admin/book?id=${b.id}`, 'aria-label': `Edit ${b.title}` }, 'Edit'),
        actionButton('Delete', async () => {
          if (!confirm(`Delete "${b.title}"? This cannot be undone.`)) return;
          await request(`/admin/books/${b.id}`, { method: 'DELETE' });
          toast('Book deleted');
          refresh();
        }, { class: 'quiet', 'aria-label': `Delete ${b.title}` }))],
    ], books, 'No books here.'));
}
