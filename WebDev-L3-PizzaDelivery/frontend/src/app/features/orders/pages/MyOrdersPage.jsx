import { useState } from 'react';
import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { Tabs } from '../../../shared/components/Tabs.jsx';
import { useSearchFilter } from '../../../shared/utils/search.js';
import { OrderCard } from '../components/OrderCard.jsx';
import { getMyOrders } from '../orders.api.js';
import { isActive, orderNumber, titleOf } from '../status.js';

const VIEWS = { All: () => true, 'Being made': isActive, 'Past orders': (order) => !isActive(order) };

export function MyOrdersPage() {
  const { data: orders, error, loading, reload } = useRequest(getMyOrders);
  const matchesSearch = useSearchFilter();
  const [view, setView] = useState('All');
  useOrderUpdates(reload);
  const shown = orders?.filter(VIEWS[view]).filter((o) => matchesSearch(titleOf(o), orderNumber(o), o.status));

  return (
    <>
      <div className="heading">
        <h1>My orders</h1>
        <Tabs label="Show" options={Object.keys(VIEWS)} value={view} onChange={setView} />
      </div>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      {orders?.length === 0 && (
        <p className="empty">
          No orders yet. <Link to={paths.menu}>Choose a pizza</Link>
        </p>
      )}
      {orders?.length > 0 && !shown.length && <p className="empty">Nothing to show here.</p>}
      <div className="order-list">
        {shown?.map((order) => (
          <OrderCard key={order._id} order={order} />
        ))}
      </div>
    </>
  );
}
