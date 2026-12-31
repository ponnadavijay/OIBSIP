import { Notice } from '../../../shared/components/Feedback.jsx';
import { PizzaArt } from '../../../shared/components/PizzaArt.jsx';
import { formatDate, formatPrice } from '../../../shared/utils/format.js';
import { StatusTracker } from './StatusTracker.jsx';

export function OrderCard({ order }) {
  const parts = [order.base, order.sauce, order.cheese, ...order.vegetables].map((p) => p.name);
  return (
    <article className="order">
      <PizzaArt {...order} />
      <div>
        <div className="order__head">
          <h2>
            {order.quantity} × {order.pizzaName}
          </h2>
          <strong className="price">{formatPrice(order.total)}</strong>
        </div>
        <p className="muted">
          {formatDate(order.createdAt)}. {parts.join(', ')}
        </p>
        {order.status === 'Cancelled' ? (
          <Notice tone="error">
            Cancelled: an ingredient ran out while you were paying. Your {formatPrice(order.total)} will be refunded.
          </Notice>
        ) : (
          <StatusTracker status={order.status} />
        )}
      </div>
    </article>
  );
}
