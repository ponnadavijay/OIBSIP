import { useState } from 'react';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { formatDate, formatPrice } from '../../../shared/utils/format.js';
import { useSearchFilter } from '../../../shared/utils/search.js';
import { KITCHEN_STATUSES, orderNumber, partNames, titleOf } from '../../orders/status.js';
import { getOrders, setOrderStatus } from '../admin.api.js';

const COLUMNS = [...KITCHEN_STATUSES, 'Cancelled'];

export function OrdersAdminPage() {
  const { data: orders, error, loading, reload } = useRequest(getOrders);
  const matchesSearch = useSearchFilter();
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
            const list = orders
              .filter((o) => o.status === status)
              .filter((o) => matchesSearch(titleOf(o), orderNumber(o), o.user?.name, o.phone));
            const next = KITCHEN_STATUSES[i + 1];
            if (status === 'Cancelled' && !list.length) return null;
            return (
              <section key={status} aria-label={status}>
                <h2>
                  {status} <span className="count">{list.length}</span>
                </h2>
                {!list.length && <p className="board__none">Nothing here</p>}
                {list.map((order) => (
                  <article key={order._id} className="ticket">
                    <header>
                      <strong>{orderNumber(order)}</strong>
                      <span>{formatPrice(order.total)}</span>
                    </header>
                    {order.items.map((item, i) => (
                      <div key={i}>
                        <h3>
                          {item.quantity} × {item.pizzaName}
                        </h3>
                        <p className="muted">{partNames(item)}</p>
                      </div>
                    ))}
                    <p className="ticket__who">
                      <strong>{order.user?.name}</strong>, {order.phone}
                      <br />
                      {order.address}
                      <br />
                      <span className="muted">{formatDate(order.createdAt)}</span>
                    </p>
                    {order.paymentStatus === 'refund_due' && <span className="pill pill--low">Refund due</span>}
                    {next && status !== 'Cancelled' && (
                      <button className="button button--wide" onClick={() => move(order, next)}>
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
