const PATHS = {
  menu: 'M4 5h16M4 12h16M4 19h10',
  build: 'M12 3a9 9 0 1 0 9 9h-9V3ZM16 3.6A9 9 0 0 1 20.4 8H16V3.6Z',
  orders: 'M6 3h12v18l-3-2-3 2-3-2-3 2V3ZM9 8h6M9 12h6',
  cart: 'M3 4h2l2.4 11h10.2L20 7H6M9 20h.01M17 20h.01',
  profile: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8ZM4 21c1-4 4-6 8-6s7 2 8 6',
  overview: 'M4 13h6V4H4v9ZM14 20h6v-9h-6v9ZM14 4v3h6V4h-6ZM4 20h6v-3H4v3Z',
  inventory: 'M3 7l9-4 9 4v10l-9 4-9-4V7ZM3 7l9 4 9-4M12 11v10',
  logout: 'M14 4H5v16h9M10 12h11M17 8l4 4-4 4',
  search: 'M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14ZM16 16l5 5',
  down: 'M6 9l6 6 6-6',
  right: 'M9 6l6 6-6 6',
  plus: 'M12 5v14M5 12h14',
  minus: 'M5 12h14',
  eye: 'M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12ZM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z',
  alert: 'M12 4 2 20h20L12 4ZM12 10v4M12 17h.01',
  rupee: 'M7 4h10M7 8h10M7 4h3a4 4 0 0 1 0 8H7l7 8',
  fire: 'M12 3c1 4 5 5 5 10a5 5 0 0 1-10 0c0-2 1-3 2-4 0 2 1 3 2 3 1-3-1-5 1-9Z',
  delivery: 'M3 7h10v9H3V7ZM13 10h4l4 3v3h-8v-6ZM7 16a2 2 0 1 0 0 4 2 2 0 0 0 0-4ZM17 16a2 2 0 1 0 0 4 2 2 0 0 0 0-4Z',
};

export const Icon = ({ name }) => (
  <svg className="icon" viewBox="0 0 24 24" aria-hidden="true">
    <path d={PATHS[name]} />
  </svg>
);
