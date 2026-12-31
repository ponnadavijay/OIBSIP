import assert from 'node:assert/strict';
import { createHmac } from 'node:crypto';
import { after, before, test } from 'node:test';
import { startApp } from './helpers.js';

const SECRET = 'test_secret';
let t;
let user;
before(async () => {
  t = await startApp({ RAZORPAY_KEY_ID: 'rzp_test_x', RAZORPAY_KEY_SECRET: SECRET });
  user = await t.newUser('payer@test.dev');
});
after(() => t.stop());

test('only a correctly signed Razorpay payment confirms the order', async () => {
  const { Order } = await import('../src/app/features/orders/order.model.js');
  const { User } = await import('../src/app/features/auth/user.model.js');
  const { InventoryItem } = await import('../src/app/features/inventory/inventory.model.js');
  const { createOrder } = await import('../src/app/features/orders/order.service.js');
  const { Pizza } = await import('../src/app/features/menu/pizza.model.js');

  const owner = await User.findOne({ email: 'payer@test.dev' });
  const pizza = await Pizza.findOne({ name: 'Margherita' });
  const order = await createOrder(owner._id, {
    items: [{ kind: 'menu', pizzaId: pizza.id, quantity: 2 }], address: '12 Lake Road, Vizag', phone: '9876543210',
  });
  await Order.updateOne({ _id: order._id }, { razorpayOrderId: 'order_1' });

  const body = { orderId: 'order_1', paymentId: 'pay_1' };
  const good = createHmac('sha256', SECRET).update('order_1|pay_1').digest('hex');
  const verify = (signature) => t.api('POST', '/payments/verify', { token: user, body: { ...body, signature } });

  assert.equal((await verify('ab'.repeat(32))).status, 400);
  assert.equal((await verify('ab')).status, 400);
  assert.equal((await Order.findById(order._id)).paymentStatus, 'pending');

  const ok = await verify(good);
  assert.equal(ok.data.order.status, 'Order Received');
  assert.equal((await InventoryItem.findOne({ name: 'Basil leaves' })).stock, 98);
});

test('the demo payment route does not exist when Razorpay is configured', async () => {
  assert.equal((await t.api('POST', '/payments/demo-success', { token: user, body: { orderId: 'order_1' } })).status, 404);
});
