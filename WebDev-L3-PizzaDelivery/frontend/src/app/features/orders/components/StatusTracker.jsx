import { KITCHEN_STATUSES } from '../status.js';

export function StatusTracker({ status }) {
  const current = KITCHEN_STATUSES.indexOf(status);
  return (
    <ol className="tracker" aria-label={`Status: ${status}`}>
      {KITCHEN_STATUSES.map((name, i) => (
        <li key={name} className={i <= current ? 'is-done' : ''} aria-current={i === current ? 'step' : undefined}>
          {name}
        </li>
      ))}
    </ol>
  );
}
