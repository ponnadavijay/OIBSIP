import { useState } from 'react';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { Tabs } from '../../../shared/components/Tabs.jsx';
import { useSearchFilter } from '../../../shared/utils/search.js';
import { getInventory, isLow } from '../admin.api.js';
import { InventoryRow } from '../components/InventoryRow.jsx';
import { StatTile } from '../components/StatTile.jsx';

const GROUPS = { 'Pizza bases': 'base', Sauces: 'sauce', Cheeses: 'cheese', Vegetables: 'vegetable' };
const VIEWS = ['All', 'Low stock', ...Object.keys(GROUPS)];

export function InventoryPage() {
  const { data: items, error, loading, reload } = useRequest(getInventory);
  const matchesSearch = useSearchFilter();
  const [view, setView] = useState('All');
  const [message, setMessage] = useState(null);
  useOrderUpdates(reload);

  const saved = (item) => {
    setMessage({ tone: 'success', text: `${item.name} saved` });
    reload();
  };
  const inView = (item) => view === 'All' || (view === 'Low stock' ? isLow(item) : item.category === GROUPS[view]);
  const shown = items?.filter(inView).filter((i) => matchesSearch(i.name, i.category)) ?? [];

  return (
    <>
      <h1>Inventory</h1>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      {items && (
        <>
          <div className="stats">
            <StatTile icon="inventory" label="Ingredients" value={items.length} />
            <StatTile icon="alert" label="Below alert level" value={items.filter(isLow).length} tone={items.some(isLow) ? 'warn' : ''} />
            <StatTile icon="minus" label="Out of stock" value={items.filter((i) => i.stock === 0).length} />
          </div>
          <section className="card inventory">
            <div className="card__head">
              <Tabs label="Show" options={VIEWS} value={view} onChange={setView} />
              <p className="muted">Low items are emailed to you automatically.</p>
            </div>
            <Notice tone={message?.tone}>{message?.text}</Notice>
            {!shown.length && <p className="muted">No ingredients to show.</p>}
            {shown.length > 0 && (
              <table>
                <thead>
                  <tr>
                    <th scope="col">Ingredient</th>
                    <th scope="col">Status</th>
                    <th scope="col">In stock</th>
                    <th scope="col">Alert below</th>
                    <th scope="col">
                      <span className="sr-only">Save</span>
                    </th>
                  </tr>
                </thead>
                {Object.entries(GROUPS).map(([title, category]) => {
                  const list = shown.filter((i) => i.category === category);
                  if (!list.length) return null;
                  return (
                    <tbody key={category}>
                      <tr className="group">
                        <th colSpan="5" scope="rowgroup">
                          {title}
                        </th>
                      </tr>
                      {list.map((item) => (
                        <InventoryRow
                          key={`${item._id}-${item.stock}-${item.threshold}`}
                          item={item}
                          onSaved={saved}
                          onError={(text) => setMessage({ tone: 'error', text })}
                        />
                      ))}
                    </tbody>
                  );
                })}
              </table>
            )}
          </section>
        </>
      )}
    </>
  );
}
