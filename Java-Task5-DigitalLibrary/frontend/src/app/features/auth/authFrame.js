import { h } from '../../shared/dom.js';

/** Shared frame for the account pages: a welcome beside the form. */
export const authFrame = (...content) =>
  h('section', { class: 'auth' },
    h('div', { class: 'auth__pitch' },
      h('p', { class: 'brand' }, h('img', { src: 'favicon.svg', alt: '', width: 44, height: 44 }), 'Reading Room'),
      h('p', { class: 'auth__line' }, 'Borrow a book. Bring back a story.'),
      h('p', null, 'Search the shelves, issue a book, and join the line when every copy is out.')),
    h('div', { class: 'auth__form' }, content));
