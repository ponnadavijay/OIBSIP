import { formatDate, h, toast } from '../../shared/dom.js';
import { actionButton } from '../../shared/forms.js';
import { get, post } from '../../shared/http.js';
import { table } from '../../shared/table.js';

function fineCell(loan, refresh) {
  if (!loan.fine) return 'None';
  if (loan.finePaid) return `₹${loan.fine}, paid`;
  if (!loan.returnedOn) return h('span', { class: 'out' }, `₹${loan.fine} so far`);
  return h('div', { class: 'actions' }, h('span', { class: 'out' }, `₹${loan.fine}`),
    actionButton('Mark paid', async () => {
      await post(`/admin/loans/${loan.id}/fine-paid`);
      toast('Fine marked as paid');
      refresh();
    }));
}

export async function loansAdminPage({ refresh }) {
  const loans = await get('/admin/loans');
  const columns = [
    ['Book', (l) => l.bookTitle],
    ['Member', (l) => l.memberName],
    ['Issued', (l) => formatDate(l.issuedOn)],
    ['Due', (l) => formatDate(l.dueOn)],
  ];
  return h('section', null,
    h('h1', null, 'Loans and fines'),
    h('h2', null, 'Out now'),
    table([...columns, ['Fine', (l) => fineCell(l, refresh)]], loans.filter((l) => !l.returnedOn), 'No books are on loan.'),
    h('h2', null, 'Returned'),
    table([...columns, ['Returned', (l) => formatDate(l.returnedOn)], ['Fine', (l) => fineCell(l, refresh)]],
      loans.filter((l) => l.returnedOn), 'Nothing has been returned yet.'));
}
