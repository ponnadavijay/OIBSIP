import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { getMyOrders } from '../orders.api.js';
import { isActive } from '../status.js';
import { StatusTracker } from './StatusTracker.jsx';

/** Live progress for the newest order that is still being made. */
export function ActiveOrder() {
  const { data: orders, reload } = useRequest(getMyOrders);
  useOrderUpdates(reload);
  const order = orders?.find(isActive);
  if (!order) return null;
  return (
    <section className="active-order" aria-label="Current order">
      <p>
        <strong>{order.pizzaName}</strong> is on its way through the kitchen
      </p>
      <StatusTracker status={order.status} />
    </section>
  );
}
