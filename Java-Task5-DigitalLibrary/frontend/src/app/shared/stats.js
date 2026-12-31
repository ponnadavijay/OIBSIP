import { h } from './dom.js';
import { icon } from './icon.js';

/** items: [icon, label, value, needsAttention] */
export const stats = (items) =>
  h('div', { class: 'stats' }, items.map(([name, label, value, warn]) =>
    h('div', { class: `stat ${warn ? 'stat--warn' : ''}` },
      icon(name),
      h('div', null, h('strong', null, String(value)), h('span', null, label)))));
