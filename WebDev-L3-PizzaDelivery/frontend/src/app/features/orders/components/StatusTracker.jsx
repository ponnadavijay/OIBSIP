import { KITCHEN_STATUSES } from '../status.js';

const ICONS = {
  'Order Received': 'M6 3h12v18l-3-2-3 2-3-2-3 2V3ZM9 8h6M9 12h6',
  'In Kitchen': 'M12 3c1 4 5 5 5 10a5 5 0 0 1-10 0c0-2 1-3 2-4 0 2 1 3 2 3 1-3-1-5 1-9Z',
  'Sent to Delivery': 'M3 7h10v9H3V7ZM13 10h4l4 3v3h-8v-6ZM7 16a2 2 0 1 0 0 4 2 2 0 0 0 0-4ZM17 16a2 2 0 1 0 0 4 2 2 0 0 0 0-4Z',
};

export function StatusTracker({ status }) {
  const current = KITCHEN_STATUSES.indexOf(status);
  return (
    <ol className="tracker" aria-label={`Status: ${status}`}>
      {KITCHEN_STATUSES.map((name, i) => (
        <li key={name} className={i <= current ? 'is-done' : ''} aria-current={i === current ? 'step' : undefined}>
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d={ICONS[name]} />
          </svg>
          {name}
        </li>
      ))}
    </ol>
  );
}
