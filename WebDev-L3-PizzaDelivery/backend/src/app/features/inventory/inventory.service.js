import { env } from '../../../config/env.js';
import { sendMail } from '../../shared/services/mailer.js';
import { ApiError } from '../../shared/utils/ApiError.js';
import { InventoryItem } from './inventory.model.js';

export const listInventory = () => InventoryItem.find().sort('category name');

export async function updateItem(id, changes) {
  const item = await InventoryItem.findByIdAndUpdate(id, { $set: changes }, { returnDocument: 'after' });
  if (!item) throw new ApiError(404, 'Inventory item not found');
  if (item.alertSent && item.stock >= item.threshold) {
    item.alertSent = false;
    await InventoryItem.updateOne({ _id: id }, { $set: { alertSent: false } });
  }
  return item;
}

/**
 * Takes stock for an order. `needs` maps ingredient id to amount. Each update
 * only succeeds while enough is left, so two orders at once cannot push stock
 * below zero. If one ingredient is short, whatever was already taken is put back.
 */
export async function takeStock(needs) {
  const taken = [];
  for (const [id, amount] of needs) {
    const { modifiedCount } = await InventoryItem.updateOne(
      { _id: id, stock: { $gte: amount } },
      { $inc: { stock: -amount } },
    );
    if (!modifiedCount) {
      for (const [takenId, back] of taken) {
        await InventoryItem.updateOne({ _id: takenId }, { $inc: { stock: back } });
      }
      return false;
    }
    taken.push([id, amount]);
  }
  return true;
}

/** Called by the scheduled job. Emails one summary per newly low item. */
export async function notifyLowStock() {
  const items = await InventoryItem.find({
    alertSent: false,
    $expr: { $lt: ['$stock', '$threshold'] },
  }).sort('category name');
  if (!items.length) return 0;

  const lines = items.map((i) => `- ${i.name} (${i.category}): ${i.stock} left, alert level ${i.threshold}`);
  await sendMail({
    to: env.ADMIN_EMAIL,
    subject: `Low stock: ${items.length} item${items.length === 1 ? '' : 's'} to reorder`,
    text: `These items are below their alert level:\n\n${lines.join('\n')}\n\nUpdate stock: ${env.CLIENT_URL}/admin/inventory`,
  });
  await InventoryItem.updateMany({ _id: { $in: items.map((i) => i._id) } }, { $set: { alertSent: true } });
  return items.length;
}
