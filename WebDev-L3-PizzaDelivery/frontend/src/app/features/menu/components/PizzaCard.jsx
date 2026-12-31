import { PizzaArt } from '../../../shared/components/PizzaArt.jsx';
import { formatPrice } from '../../../shared/utils/format.js';

export function PizzaCard({ pizza, onOrder }) {
  return (
    <article className="pizza-card">
      <PizzaArt {...pizza} />
      <h2>{pizza.name}</h2>
      <p className="muted">{pizza.description}</p>
      <div className="pizza-card__foot">
        <strong className="price">{formatPrice(pizza.price)}</strong>
        <button className="button" disabled={!pizza.available} onClick={() => onOrder(pizza)}>
          {pizza.available ? 'Order' : 'Sold out'}
        </button>
      </div>
    </article>
  );
}
