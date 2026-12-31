import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { Icon } from '../../../shared/components/Icon.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { useCart } from '../CartContext.jsx';

/** Stays at the bottom of the menu while there is something in the cart. */
export function CartBar() {
  const { count, total } = useCart();
  if (!count) return null;
  return (
    <Link to={paths.checkout} className="cart-bar">
      <span>
        {count} {count === 1 ? 'item' : 'items'} <i aria-hidden="true" /> {formatPrice(total)}
      </span>
      <strong>
        View cart <Icon name="right" />
      </strong>
    </Link>
  );
}
