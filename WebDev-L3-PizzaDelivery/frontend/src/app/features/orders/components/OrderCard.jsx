import { Notice } from '../../../shared/components/Feedback.jsx';
import { PizzaPicture } from '../../../shared/components/PizzaPicture.jsx';
import { formatDate, formatPrice } from '../../../shared/utils/format.js';
import { orderNumber, partNames } from '../status.js';
import { StatusTracker } from './StatusTracker.jsx';

export function OrderCard({ order }) {
  return (
    <article className="card order">
      <header>
        <div>
          <h2>Order {orderNumber(order)}</h2>
          <p className="muted">{formatDate(order.createdAt)}</p>
        </div>
        <strong className="price">{formatPrice(order.total)}</strong>
      </header>
      <ul>
        {order.items.map((item, i) => (
          <li key={i} className="order__item">
            <PizzaPicture name={item.pizzaName} {...item} />
            <div>
              <strong>
                {item.quantity} × {item.pizzaName}
              </strong>
              <p className="muted">{partNames(item)}</p>
            </div>
          </li>
        ))}
      </ul>
      {order.status === 'Cancelled' ? (
        <Notice tone="error">
          Cancelled: an ingredient ran out while you were paying. Your {formatPrice(order.total)} will be refunded.
        </Notice>
      ) : (
        <StatusTracker status={order.status} />
      )}
      <p className="muted">Delivering to {order.address}</p>
    </article>
  );
}
