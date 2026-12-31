import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { PizzaArt } from '../../../shared/components/PizzaArt.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { saveDraft } from '../../checkout/draft.js';
import { getIngredients } from '../../menu/menu.api.js';
import { OptionList } from '../components/OptionList.jsx';
import { buildPrice, STEPS } from '../steps.js';

const EMPTY = { base: null, sauce: null, cheese: null, vegetables: [] };

export function BuilderPage() {
  const navigate = useNavigate();
  const { data: ingredients, error, loading } = useRequest(getIngredients);
  const [index, setIndex] = useState(0);
  const [pizza, setPizza] = useState(EMPTY);

  if (loading) return <Loading />;
  if (error) return <Notice tone="error">{error}</Notice>;

  const step = STEPS[index];
  const isLast = index === STEPS.length - 1;
  const isDone = ({ key, multiple }) => multiple || Boolean(pizza[key]);
  const isSelected = (option) =>
    step.multiple ? pizza.vegetables.some((v) => v.id === option.id) : pizza[step.key]?.id === option.id;

  function select(option) {
    setPizza((current) => {
      if (!step.multiple) return { ...current, [step.key]: option };
      const without = current.vegetables.filter((v) => v.id !== option.id);
      const wasSelected = without.length < current.vegetables.length;
      return { ...current, vegetables: wasSelected ? without : [...current.vegetables, option] };
    });
  }

  function next() {
    if (!isLast) return setIndex(index + 1);
    saveDraft({ kind: 'custom', pizza: { ...pizza, name: 'Custom pizza', price: buildPrice(pizza) } });
    return navigate(paths.checkout);
  }

  return (
    <div className="builder">
      <div className="builder__preview">
        <PizzaArt {...pizza} />
        <p className="price price--large" aria-live="polite">
          {formatPrice(buildPrice(pizza))}
        </p>
      </div>
      <div>
        <h1>Build your own</h1>
        <ol className="steps">
          {STEPS.map((s, i) => (
            <li key={s.key}>
              <button
                type="button"
                aria-current={i === index ? 'step' : undefined}
                disabled={!STEPS.slice(0, i).every(isDone)}
                onClick={() => setIndex(i)}
              >
                {i + 1}. {s.label}
              </button>
            </li>
          ))}
        </ol>
        <OptionList step={step} options={ingredients[step.key]} isSelected={isSelected} onSelect={select} />
        <div className="row">
          {index > 0 && (
            <button type="button" className="button button--quiet" onClick={() => setIndex(index - 1)}>
              Back
            </button>
          )}
          <button type="button" className="button" disabled={!isDone(step)} onClick={next}>
            {isLast ? 'Review order' : 'Next'}
          </button>
        </div>
      </div>
    </div>
  );
}
