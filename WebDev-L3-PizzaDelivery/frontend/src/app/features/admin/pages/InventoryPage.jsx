import { useState } from 'react';
import { useOrderUpdates } from '../../../shared/api/useOrderUpdates.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { getInventory } from '../admin.api.js';
import { InventoryRow } from '../components/InventoryRow.jsx';

const GROUPS = [
  ['base', 'Pizza bases'],
  ['sauce', 'Sauces'],
  ['cheese', 'Cheeses'],
  ['vegetable', 'Vegetables'],
];

export function InventoryPage() {
  const { data: items, error, loading, reload } = useRequest(getInventory);
  const [message, setMessage] = useState(null);
  useOrderUpdates(reload);

  const lowCount = items?.filter((i) => i.stock < i.threshold).length ?? 0;
  const saved = (item) => {
    setMessage({ tone: 'success', text: `${item.name} saved` });
    reload();
  };

  return (
    <>
      <h1>Inventory</h1>
      <p className="muted">
        {lowCount ? `${lowCount} below their alert level.` : 'Everything is above its alert level.'} Low items are emailed to you automatically.
      </p>
      <Notice tone="error">{error}</Notice>
      <Notice tone={message?.tone}>{message?.text}</Notice>
      {loading && <Loading />}
      {items && (
        <div className="inventory">
          {GROUPS.map(([category, title]) => (
            <section key={category}>
              <h2>{title}</h2>
              <table>
                <thead>
                  <tr>
                    <th scope="col">Item</th>
                    <th scope="col">In stock</th>
                    <th scope="col">Alert below</th>
                    <th scope="col">
                      <span className="sr-only">Save</span>
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {items
                    .filter((i) => i.category === category)
                    .map((item) => (
                      <InventoryRow
                        key={`${item._id}-${item.stock}-${item.threshold}`}
                        item={item}
                        onSaved={saved}
                        onError={(text) => setMessage({ tone: 'error', text })}
                      />
                    ))}
                </tbody>
              </table>
            </section>
          ))}
        </div>
      )}
    </>
  );
}
