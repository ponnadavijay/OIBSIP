import { broadcastOrder } from '../../shared/services/realtime.js';
import { ApiError } from '../../shared/utils/ApiError.js';
import { InventoryItem } from '../inventory/inventory.model.js';
import { takeStock } from '../inventory/inventory.service.js';
import { Pizza } from '../menu/pizza.model.js';
import { KITCHEN_STATUSES, Order } from './order.model.js';

const toPart = (item) => ({ item: item._id, name: item.name, color: item.color, shape: item.shape });
const partsOf = ({ base, sauce, cheese, vegetables }) => [base, sauce, cheese, ...vegetables];

/** Adds up what a whole cart uses: ingredient id -> amount. */
function countIngredients(lines) {
  const needs = new Map();
  for (const line of lines) {
    for (const part of partsOf(line)) {
      const id = String(part.item);
      needs.set(id, (needs.get(id) ?? 0) + line.quantity);
    }
  }
  return needs;
}

async function resolvePizza(input) {
  if (input.kind === 'menu') {
    const pizza = await Pizza.findById(input.pizzaId).populate('base sauce cheese vegetables');
    if (!pizza) throw new ApiError(404, 'That pizza is no longer on the menu');
    return pizza;
  }

  const wanted = { base: input.baseId, sauce: input.sauceId, cheese: input.cheeseId };
  const vegetableIds = [...new Set(input.vegetableIds)];
  const items = await InventoryItem.find({ _id: { $in: [...Object.values(wanted), ...vegetableIds] } });
  const pick = (id, category) => {
    const item = items.find((i) => i.id === id && i.category === category);
    if (!item) throw new ApiError(400, `Choose a valid ${category}`);
    return item;
  };
  const base = pick(wanted.base, 'base');
  const sauce = pick(wanted.sauce, 'sauce');
  const cheese = pick(wanted.cheese, 'cheese');
  const vegetables = vegetableIds.map((id) => pick(id, 'vegetable'));
  const price = [base, sauce, cheese, ...vegetables].reduce((sum, i) => sum + i.price, 0);
  return { name: 'Custom pizza', base, sauce, cheese, vegetables, price };
}

/** The price always comes from the database, never from the browser. */
export async function createOrder(userId, { items, address, phone }) {
  const pizzas = [];
  for (const item of items) pizzas.push({ pizza: await resolvePizza(item), quantity: item.quantity });

  const lines = pizzas.map(({ pizza, quantity }) => ({
    pizzaName: pizza.name,
    base: toPart(pizza.base),
    sauce: toPart(pizza.sauce),
    cheese: toPart(pizza.cheese),
    vegetables: pizza.vegetables.map(toPart),
    price: pizza.price,
    quantity,
  }));

  const needs = countIngredients(lines);
  const short = pizzas.flatMap(({ pizza }) => partsOf(pizza)).find((i) => i.stock < needs.get(i.id));
  if (short) throw new ApiError(409, `Not enough ${short.name} left for this order`);

  const total = lines.reduce((sum, line) => sum + line.price * line.quantity, 0);
  return Order.create({ user: userId, items: lines, total, address, phone });
}

/**
 * Marks an order paid and takes its stock. The pending -> paid switch happens
 * in one update, so a repeated confirmation cannot take stock twice.
 */
export async function confirmPaid(filter, paymentId) {
  const order = await Order.findOneAndUpdate(
    { ...filter, paymentStatus: 'pending' },
    { $set: { paymentStatus: 'paid', status: 'Order Received', razorpayPaymentId: paymentId } },
    { returnDocument: 'after' },
  );
  if (!order) {
    const existing = await Order.findOne(filter);
    if (!existing) throw new ApiError(404, 'Order not found');
    return existing;
  }

  if (!(await takeStock(countIngredients(order.items)))) {
    // Someone bought the last of an ingredient while this customer was paying.
    order.status = 'Cancelled';
    order.paymentStatus = 'refund_due';
    await order.save();
  }
  broadcastOrder(order);
  return order;
}

export const listUserOrders = (userId) =>
  Order.find({ user: userId, status: { $ne: 'Awaiting Payment' } }).sort('-createdAt').limit(50);

export const listAllOrders = () =>
  Order.find({ status: { $ne: 'Awaiting Payment' } })
    .sort('-createdAt')
    .limit(200)
    .populate('user', 'name email');

/** Figures for the admin overview. */
export async function summarise() {
  const startOfDay = new Date();
  startOfDay.setHours(0, 0, 0, 0);
  const [today] = await Order.aggregate([
    { $match: { createdAt: { $gte: startOfDay }, paymentStatus: 'paid' } },
    { $group: { _id: null, orders: { $sum: 1 }, sales: { $sum: '$total' } } },
  ]);
  const [received, inKitchen] = await Promise.all(
    KITCHEN_STATUSES.slice(0, 2).map((status) => Order.countDocuments({ status })),
  );
  return { ordersToday: today?.orders ?? 0, salesToday: today?.sales ?? 0, received, inKitchen };
}

export async function updateStatus(id, status) {
  const earlier = KITCHEN_STATUSES.slice(0, KITCHEN_STATUSES.indexOf(status));
  const order = await Order.findOneAndUpdate(
    { _id: id, status: { $in: earlier } },
    { $set: { status } },
    { returnDocument: 'after' },
  ).populate('user', 'name email');
  if (!order) {
    if (!(await Order.exists({ _id: id }))) throw new ApiError(404, 'Order not found');
    throw new ApiError(409, `This order cannot be moved to "${status}"`);
  }
  broadcastOrder(order);
  return order;
}
