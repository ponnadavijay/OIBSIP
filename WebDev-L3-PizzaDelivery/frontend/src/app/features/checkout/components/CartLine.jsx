import { PizzaPicture } from '../../../shared/components/PizzaPicture.jsx';
import { Stepper } from '../../../shared/components/Stepper.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { MAX_QUANTITY, useCart } from '../../cart/CartContext.jsx';

export function CartLine({ line: { key, pizza, quantity } }) {
  const { setQuantity } = useCart();
  const parts = [pizza.base, pizza.sauce, pizza.cheese, ...pizza.vegetables].map((p) => p.name).join(', ');
  return (
    <li className="cart-line">
      <PizzaPicture {...pizza} />
      <div>
        <strong>{pizza.name}</strong>
        <p className="muted">{parts}</p>
        <div className="cart-line__foot">
          <Stepper label={pizza.name} value={quantity} max={MAX_QUANTITY} onChange={(q) => setQuantity(key, q)} />
          <span>{formatPrice(pizza.price * quantity)}</span>
        </div>
      </div>
    </li>
  );
}
