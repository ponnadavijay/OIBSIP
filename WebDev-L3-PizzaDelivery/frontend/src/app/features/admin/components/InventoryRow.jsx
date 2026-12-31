import { useState } from 'react';
import { updateItem } from '../admin.api.js';

export function InventoryRow({ item, onSaved, onError }) {
  const [stock, setStock] = useState(String(item.stock));
  const [threshold, setThreshold] = useState(String(item.threshold));
  const [busy, setBusy] = useState(false);

  // Only send what the admin edited, so an order placed meanwhile is not undone.
  const changes = {};
  if (stock !== String(item.stock)) changes.stock = Number(stock);
  if (threshold !== String(item.threshold)) changes.threshold = Number(threshold);
  const valid = [stock, threshold].every((v) => /^\d+$/.test(v));
  const low = item.stock < item.threshold;

  async function save() {
    setBusy(true);
    try {
      onSaved(await updateItem(item._id, changes));
    } catch (error) {
      onError(error.message);
      setBusy(false);
    }
  }

  return (
    <tr>
      <th scope="row">
        {item.name}
        {low && <span className="badge badge--low">Low</span>}
      </th>
      <td>
        <input type="number" min="0" aria-label={`${item.name} stock`} value={stock} onChange={(e) => setStock(e.target.value)} />
      </td>
      <td>
        <input type="number" min="0" aria-label={`${item.name} alert level`} value={threshold} onChange={(e) => setThreshold(e.target.value)} />
      </td>
      <td>
        <button className="button button--small" disabled={busy || !valid || !Object.keys(changes).length} onClick={save}>
          Save
        </button>
      </td>
    </tr>
  );
}
