import { useState } from 'react';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { formatDate, formatPrice } from '../../../shared/utils/format.js';
import { KITCHEN_STATUSES } from '../../orders/status.js';
import { getOrders, setOrderStatus } from '../admin.api.js';

const COLUMNS = [...KITCHEN_STATUSES, 'Cancelled'];

export function OrdersAdminPage() {
  const { data: orders, error, loading, reload } = useRequest(getOrders);
  const [problem, setProblem] = useState(null);
  useOrderUpdates(reload);

  async function move(order, status) {
    setProblem(null);
    try {
      await setOrderStatus(order._id, status);
    } catch (e) {
      setProblem(e.message);
    }
    reload();
  }

  return (
    <>
      <h1>Orders</h1>
      <Notice tone="error">{problem ?? error}</Notice>
      {loading && <Loading />}
      <div className="board">
        {orders &&
          COLUMNS.map((status, i) => {
            const list = orders.filter((o) => o.status === status);
            const next = KITCHEN_STATUSES[i + 1];
            if (status === 'Cancelled' && !list.length) return null;
            return (
              <section key={status} aria-label={status}>
                <h2>
                  {status} <span className="muted">{list.length}</span>
                </h2>
                {!list.length && <p className="empty">Nothing here</p>}
                {list.map((order) => (
                  <article key={order._id} className="ticket">
                    <h3>
                      {order.quantity} × {order.pizzaName}
                    </h3>
                    <p>{[order.base, order.sauce, order.cheese, ...order.vegetables].map((p) => p.name).join(', ')}</p>
                    <p className="muted">
                      {order.user?.name}, {order.phone}
                      <br />
                      {order.address}
                      <br />
                      {formatDate(order.createdAt)}, {formatPrice(order.total)}
                    </p>
                    {order.paymentStatus === 'refund_due' && <span className="badge badge--low">Refund due</span>}
                    {next && status !== 'Cancelled' && (
                      <button className="button button--small" onClick={() => move(order, next)}>
                        Move to {next}
                      </button>
                    )}
                  </article>
                ))}
              </section>
            );
          })}
      </div>
    </>
  );
}
