import { h, toast } from '../../shared/dom.js';
import { field, form } from '../../shared/forms.js';
import { get, request } from '../../shared/http.js';

export async function bookFormPage({ params, go }) {
  const id = Number(params.get('id'));
  const book = id ? (await get('/books')).find((b) => b.id === id) : { title: '', author: '', isbn: '', category: '', quantity: 1 };
  if (!book) return h('p', { class: 'empty' }, 'This book no longer exists.');

  return h('section', { class: 'card narrow' },
    h('h1', null, id ? 'Edit book' : 'Add a book'),
    form('Save book', [
      field('Title', { name: 'title', value: book.title, maxlength: 200, required: true }),
      field('Author', { name: 'author', value: book.author, maxlength: 200, required: true }),
      field('ISBN (without dashes)', { name: 'isbn', value: book.isbn, pattern: '\\d{9}[\\dX]|\\d{13}', title: '10 or 13 digits', required: true }),
      field('Category', { name: 'category', value: book.category, maxlength: 60, required: true }),
      field('Quantity', { name: 'quantity', type: 'number', min: 1, max: 10000, value: book.quantity, required: true }),
    ], async (values) => {
      const body = { ...values, quantity: Number(values.quantity) };
      await request(id ? `/admin/books/${id}` : '/admin/books', { method: id ? 'PUT' : 'POST', body });
      toast('Book saved');
      go('/admin/books');
    }),
    h('p', null, h('a', { href: '#/admin/books' }, 'Back to books')));
}
