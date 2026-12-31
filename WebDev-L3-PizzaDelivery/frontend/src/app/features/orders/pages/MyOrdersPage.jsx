import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { OrderCard } from '../components/OrderCard.jsx';
import { getMyOrders } from '../orders.api.js';

export function MyOrdersPage() {
  const { data: orders, error, loading, reload } = useRequest(getMyOrders);
  useOrderUpdates(reload);

  return (
    <>
      <h1>My orders</h1>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      {orders?.length === 0 && (
        <p className="empty">
          No orders yet. <Link to={paths.menu}>Choose a pizza</Link>
        </p>
      )}
      <div className="stack">
        {orders?.map((order) => (
          <OrderCard key={order._id} order={order} />
        ))}
      </div>
    </>
  );
}
