import { h } from './dom.js';

/** columns: [heading, row => content]. The first column names the row. */
export function table(columns, rows, emptyText) {
  if (!rows.length) return h('p', { class: 'empty' }, emptyText);
  return h('div', { class: 'table-wrap' },
    h('table', null,
      h('thead', null, h('tr', null, columns.map(([heading]) => h('th', { scope: 'col' }, heading)))),
      h('tbody', null, rows.map((row) =>
        h('tr', null, columns.map(([heading, cell], i) =>
          i === 0 ? h('th', { scope: 'row' }, cell(row)) : h('td', { 'data-label': heading }, cell(row))))))));
}
