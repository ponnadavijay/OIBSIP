import { cover } from '../../shared/bookArt.js';
import { h, toast } from '../../shared/dom.js';
import { actionButton } from '../../shared/forms.js';
import { get, post } from '../../shared/http.js';

function bookAction(book, mine, refresh) {
  if (mine.loans.has(book.id)) return h('p', { class: 'muted' }, 'You have this book');
  const booking = mine.bookings.get(book.id);
  const issue = () =>
    actionButton('Issue book', async () => {
      await post('/loans', { bookId: book.id });
      toast(`${book.title} is yours. Find the due date in My books.`);
      refresh();
    });
  if (booking) return booking.ready ? issue() : h('p', { class: 'muted' }, `Booked. You are number ${booking.position} in line`);
  if (book.available > book.waiting) return issue();
  return actionButton('Book in advance', async () => {
    await post(`/reservations/${book.id}`);
    toast(`You are in line for ${book.title}`);
    refresh();
  }, { class: 'quiet' });
}

const bookCard = (book, mine, refresh) =>
  h('article', { class: 'book' },
    h('div', { class: 'book__cover' }, cover(book)),
    h('h2', null, book.title),
    h('p', { class: 'muted' }, book.author),
    h('p', { class: book.available ? 'in' : 'out' },
      book.available ? `${book.available} of ${book.quantity} on the shelf` : 'All copies on loan',
      book.waiting ? `, ${book.waiting} waiting` : ''),
    bookAction(book, mine, refresh));

export async function cataloguePage({ params, go, refresh }) {
  const search = params.get('search') ?? '';
  const category = params.get('category') ?? '';
  const [books, categories, loans, bookings] = await Promise.all([
    get(`/books?${new URLSearchParams({ search, category })}`),
    get('/books/categories'),
    get('/loans'),
    get('/reservations'),
  ]);
  const mine = {
    loans: new Set(loans.filter((l) => !l.returnedOn).map((l) => l.bookId)),
    bookings: new Map(bookings.map((b) => [b.bookId, b])),
  };
  const open = (next) => go(`/catalogue?${new URLSearchParams({ search, category, ...next })}`);

  return h('section', null,
    h('div', { class: 'head' },
      h('h1', null, search ? `Results for “${search}”` : 'Find your next read'),
      h('p', null, `${books.length} ${books.length === 1 ? 'title' : 'titles'}`)),
    h('div', { class: 'chips', role: 'group', 'aria-label': 'Category' },
      ['', ...categories].map((name) =>
        h('button', { type: 'button', class: 'chip', 'aria-pressed': String(name === category), onclick: () => open({ category: name }) },
          name || 'All'))),
    books.length
      ? h('div', { class: 'books' }, books.map((book) => bookCard(book, mine, refresh)))
      : h('p', { class: 'empty' }, 'No books match. Try another word or category.'));
}
