import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { formatDate, formatPrice } from '../../../shared/utils/format.js';
import { orderNumber, titleOf } from '../../orders/status.js';
import { getInventory, getOrders, getSummary, isLow } from '../admin.api.js';
import { StatTile } from '../components/StatTile.jsx';

const load = async () => {
  const [summary, orders, items] = await Promise.all([getSummary(), getOrders(), getInventory()]);
  return { summary, recent: orders.slice(0, 6), low: items.filter(isLow) };
};

export function OverviewPage() {
  const { data, error, loading, reload } = useRequest(load);
  useOrderUpdates(reload);

  return (
    <>
      <h1>Overview</h1>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      {data && (
        <>
          <div className="stats">
            <StatTile icon="orders" label="Orders today" value={data.summary.ordersToday} />
            <StatTile icon="rupee" label="Sales today" value={formatPrice(data.summary.salesToday)} />
            <StatTile icon="fire" label="Being made" value={data.summary.received + data.summary.inKitchen} />
            <StatTile icon="alert" label="Low stock items" value={data.low.length} tone={data.low.length ? 'warn' : ''} />
          </div>
          <div className="two two--wide">
            <section className="card">
              <div className="card__head">
                <h2>Latest orders</h2>
                <Link to={paths.adminOrders}>All orders</Link>
              </div>
              {!data.recent.length && <p className="muted">New orders appear here as they are paid.</p>}
              <ul className="rows">
                {data.recent.map((order) => (
                  <li key={order._id}>
                    <div>
                      <strong>{titleOf(order)}</strong>
                      <span className="muted">
                        {orderNumber(order)}, {order.user?.name}, {formatDate(order.createdAt)}
                      </span>
                    </div>
                    <span className={`pill pill--${order.status.toLowerCase().replaceAll(' ', '-')}`}>{order.status}</span>
                    <strong>{formatPrice(order.total)}</strong>
                  </li>
                ))}
              </ul>
            </section>
            <section className="card">
              <div className="card__head">
                <h2>Needs restocking</h2>
                <Link to={paths.adminInventory}>Inventory</Link>
              </div>
              {!data.low.length && <p className="muted">Everything is above its alert level.</p>}
              <ul className="rows">
                {data.low.map((item) => (
                  <li key={item._id}>
                    <strong>{item.name}</strong>
                    <span className="pill pill--low">{item.stock} left</span>
                  </li>
                ))}
              </ul>
            </section>
          </div>
        </>
      )}
    </>
  );
}
