import { PizzaPicture } from '../../../shared/components/PizzaPicture.jsx';
import { Stepper } from '../../../shared/components/Stepper.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { MAX_QUANTITY, useCart } from '../../cart/CartContext.jsx';

export function PizzaCard({ pizza }) {
  const { lines, add, setQuantity, isFull } = useCart();
  const line = lines.find((l) => l.key === pizza.id);
  return (
    <article className={`pizza-card ${pizza.available ? '' : 'pizza-card--out'}`}>
      <PizzaPicture {...pizza} />
      <div className="pizza-card__body">
        <h2>
          <span className="veg" role="img" aria-label="Vegetarian" /> {pizza.name}
        </h2>
        <p className="muted">{pizza.description}</p>
        <div className="pizza-card__foot">
          <strong className="price">{formatPrice(pizza.price)}</strong>
          {line ? (
            <Stepper label={pizza.name} value={line.quantity} max={MAX_QUANTITY} onChange={(q) => setQuantity(line.key, q)} />
          ) : (
            <button className="add" disabled={!pizza.available || isFull} onClick={() => add('menu', pizza)}>
              {pizza.available ? 'Add' : 'Sold out'}
              <span className="sr-only"> {pizza.name}</span>
            </button>
          )}
        </div>
      </div>
    </article>
  );
}
