import { s } from './dom.js';

const PATHS = {
  overview: 'M4 13h6V4H4v9ZM14 20h6v-9h-6v9ZM14 4v3h6V4h-6ZM4 20h6v-3H4v3Z',
  catalogue: 'M4 4h5v16H4V4ZM9 4h5v16H9V4ZM14.5 5l4-1 3 15-4 1-3-15Z',
  loans: 'M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3V4ZM5 17a3 3 0 0 1 3-3h11',
  members: 'M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8ZM2 20c.6-4 3.4-6 7-6s6.4 2 7 6M16 3.5a4 4 0 0 1 0 7M18.5 14.5c2 .8 3.2 2.7 3.5 5.5',
  message: 'M3 5h18v12H9l-5 4v-4H3V5Z',
  profile: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8ZM4 21c1-4 4-6 8-6s7 2 8 6',
  logout: 'M14 4H5v16h9M10 12h11M17 8l4 4-4 4',
  search: 'M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14ZM16 16l5 5',
  down: 'M6 9l6 6 6-6',
  eye: 'M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12ZM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z',
  alert: 'M12 4 2 20h20L12 4ZM12 10v4M12 17h.01',
  rupee: 'M7 4h10M7 8h10M7 4h3a4 4 0 0 1 0 8H7l7 8',
  clock: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM12 7v5l3 2',
};

export const icon = (name) => s('svg', { class: 'icon', viewBox: '0 0 24 24', 'aria-hidden': 'true' }, s('path', { d: PATHS[name] }));
