import { useState } from 'react';
import { formatPrice } from '../../../shared/utils/format.js';
import { isLow, updateItem } from '../admin.api.js';

const RESTOCK = 50;

export function InventoryRow({ item, onSaved, onError }) {
  const [stock, setStock] = useState(String(item.stock));
  const [threshold, setThreshold] = useState(String(item.threshold));
  const [busy, setBusy] = useState(false);

  // Only send what the admin edited, so an order placed meanwhile is not undone.
  const changes = {};
  if (stock !== String(item.stock)) changes.stock = Number(stock);
  if (threshold !== String(item.threshold)) changes.threshold = Number(threshold);
  const valid = [stock, threshold].every((v) => /^\d+$/.test(v));
  const low = isLow(item);
  const state = item.stock === 0 ? 'Out of stock' : low ? 'Low' : 'In stock';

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
    <tr className={low ? 'is-low' : ''}>
      <th scope="row">
        <span className="swatch" style={{ background: item.color }} />
        <span>
          {item.name}
          <small className="muted">{formatPrice(item.price)} per pizza</small>
        </span>
      </th>
      <td>
        <span className={`pill ${low ? 'pill--low' : 'pill--ok'}`}>{state}</span>
        <span className="level">
          <span style={{ width: `${Math.min(100, (item.stock / Math.max(100, item.threshold)) * 100)}%` }} />
        </span>
      </td>
      <td data-label="Stock">
        <span className="restock">
          <input type="number" min="0" aria-label={`${item.name} stock`} value={stock} onChange={(e) => setStock(e.target.value)} />
          <button type="button" aria-label={`Add ${RESTOCK} to ${item.name}`} disabled={!valid} onClick={() => setStock(String(Number(stock) + RESTOCK))}>
            +{RESTOCK}
          </button>
        </span>
      </td>
      <td data-label="Alert below">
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
