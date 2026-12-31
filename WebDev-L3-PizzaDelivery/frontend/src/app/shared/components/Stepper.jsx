import { Icon } from './Icon.jsx';

/** Minus, number, plus. Used for cart quantities. */
export function Stepper({ label, value, max, onChange }) {
  return (
    <div className="stepper" role="group" aria-label={`${label} quantity`}>
      <button type="button" aria-label={`Remove one ${label}`} onClick={() => onChange(value - 1)}>
        <Icon name="minus" />
      </button>
      <output>{value}</output>
      <button type="button" aria-label={`Add one ${label}`} disabled={value >= max} onClick={() => onChange(value + 1)}>
        <Icon name="plus" />
      </button>
    </div>
  );
}
