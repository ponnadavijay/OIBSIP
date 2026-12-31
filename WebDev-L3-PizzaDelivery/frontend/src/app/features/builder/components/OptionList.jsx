import { PizzaArt } from '../../../shared/components/PizzaArt.jsx';
import { formatPrice } from '../../../shared/utils/format.js';

/** The pizza so far, with this option added. */
const previewOf = (step, pizza, option) => ({
  ...pizza,
  ...(step.multiple ? { vegetables: [option] } : { vegetables: [], [step.key]: option }),
});

export function OptionList({ step, options, pizza, isSelected, onSelect }) {
  return (
    <fieldset className="options">
      <legend>{step.title}</legend>
      {step.multiple && <p className="muted">Add as many as you like, or none.</p>}
      <div className="options__grid">
        {options.map((option) => (
          <label key={option.id} className="option">
            <input
              type={step.multiple ? 'checkbox' : 'radio'}
              name={step.key}
              checked={isSelected(option)}
              disabled={!option.available}
              onChange={() => onSelect(option)}
            />
            <PizzaArt {...previewOf(step, pizza, option)} />
            <span className="option__name">{option.name}</span>
            <span className="option__price">{option.available ? formatPrice(option.price) : 'Sold out'}</span>
          </label>
        ))}
      </div>
    </fieldset>
  );
}
