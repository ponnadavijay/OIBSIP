import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { getMyOrders } from '../orders.api.js';
import { isActive, titleOf } from '../status.js';
import { StatusTracker } from './StatusTracker.jsx';

/** Live progress for the newest order that is still being made. */
export function ActiveOrder() {
  const { data: orders, reload } = useRequest(getMyOrders);
  useOrderUpdates(reload);
  const order = orders?.find(isActive);
  if (!order) return null;
  return (
    <section className="card active-order" aria-label="Current order">
      <div>
        <strong>{titleOf(order)}</strong>
        <Link to={paths.orders}>Track order</Link>
      </div>
      <StatusTracker status={order.status} />
    </section>
  );
}
