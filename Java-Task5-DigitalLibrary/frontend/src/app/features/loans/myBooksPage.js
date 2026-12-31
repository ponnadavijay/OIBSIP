import { formatDate, h, toast } from '../../shared/dom.js';
import { actionButton } from '../../shared/forms.js';
import { get, post, request } from '../../shared/http.js';
import { table } from '../../shared/table.js';

/** Styled after the date slip glued inside a library book. */
const dateSlip = (loan, refresh) =>
  h('article', { class: `slip ${loan.fine ? 'slip--late' : ''}` },
    h('h3', null, loan.bookTitle),
    h('p', { class: 'slip__label' }, 'Date due'),
    h('p', { class: 'stamp' }, formatDate(loan.dueOn)),
    loan.fine ? h('p', { class: 'out' }, `Overdue. Fine so far: ₹${loan.fine}`) : null,
    actionButton('Return book', async () => {
      const { fine } = await post(`/loans/${loan.id}/return`);
      toast(fine ? `Returned late. Please pay ₹${fine} at the desk.` : 'Returned. Thank you!');
      refresh();
    }));

const fineText = (loan) => (!loan.fine ? 'None' : `₹${loan.fine}, ${loan.finePaid ? 'paid' : 'unpaid'}`);

export async function myBooksPage({ refresh }) {
  const [loans, bookings] = await Promise.all([get('/loans'), get('/reservations')]);
  const open = loans.filter((l) => !l.returnedOn);
  const closed = loans.filter((l) => l.returnedOn);

  return h('section', null,
    h('h1', null, 'My books'),
    open.length
      ? h('div', { class: 'slips' }, open.map((loan) => dateSlip(loan, refresh)))
      : h('p', { class: 'empty' }, 'You have no books on loan. ', h('a', { href: '#/catalogue' }, 'Browse the catalogue')),
    h('h2', null, 'Advance bookings'),
    table([
      ['Book', (b) => b.title],
      ['Status', (b) => (b.ready ? 'Ready to issue from the catalogue' : `Number ${b.position} in line`)],
      ['', (b) => actionButton('Cancel booking', async () => {
        await request(`/reservations/${b.bookId}`, { method: 'DELETE' });
        refresh();
      }, { class: 'quiet' })],
    ], bookings, 'No advance bookings.'),
    h('h2', null, 'Returned'),
    table([
      ['Book', (l) => l.bookTitle],
      ['Returned on', (l) => formatDate(l.returnedOn)],
      ['Fine', fineText],
    ], closed, 'Books you return are listed here.'));
}
