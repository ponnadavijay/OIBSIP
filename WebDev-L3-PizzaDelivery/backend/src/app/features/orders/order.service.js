import { broadcastOrder } from '../../shared/services/realtime.js';
import { ApiError } from '../../shared/utils/ApiError.js';
import { InventoryItem } from '../inventory/inventory.model.js';
import { takeStock } from '../inventory/inventory.service.js';
import { Pizza } from '../menu/pizza.model.js';
import { KITCHEN_STATUSES, Order } from './order.model.js';

const toPart = (item) => ({ item: item._id, name: item.name, color: item.color, shape: item.shape });
const partIds = (order) => [order.base, order.sauce, order.cheese, ...order.vegetables].map((p) => p.item);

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
export async function createOrder(userId, input) {
  const pizza = await resolvePizza(input);
  const short = [pizza.base, pizza.sauce, pizza.cheese, ...pizza.vegetables].find((i) => i.stock < input.quantity);
  if (short) throw new ApiError(409, `Not enough ${short.name} left for this order`);

  return Order.create({
    user: userId,
    pizzaName: pizza.name,
    base: toPart(pizza.base),
    sauce: toPart(pizza.sauce),
    cheese: toPart(pizza.cheese),
    vegetables: pizza.vegetables.map(toPart),
    quantity: input.quantity,
    total: pizza.price * input.quantity,
    address: input.address,
    phone: input.phone,
  });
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

  if (!(await takeStock(partIds(order), order.quantity))) {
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
