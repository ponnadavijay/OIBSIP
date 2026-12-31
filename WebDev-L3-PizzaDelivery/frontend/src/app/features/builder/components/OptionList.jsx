import { formatPrice } from '../../../shared/utils/format.js';

export function OptionList({ step, options, isSelected, onSelect }) {
  return (
    <fieldset className="options">
      <legend>{step.title}</legend>
      {step.multiple && <p className="muted">Add as many as you like, or none.</p>}
      {options.map((option) => (
        <label key={option.id} className="option">
          <input
            type={step.multiple ? 'checkbox' : 'radio'}
            name={step.key}
            checked={isSelected(option)}
            disabled={!option.available}
            onChange={() => onSelect(option)}
          />
          <span className="option__swatch" style={{ background: option.color }} />
          <span>{option.name}</span>
          <span className="option__price">{option.available ? formatPrice(option.price) : 'Sold out'}</span>
        </label>
      ))}
    </fieldset>
  );
}
