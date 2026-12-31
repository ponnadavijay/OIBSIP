import assert from 'node:assert/strict';
import { once } from 'node:events';
import { after, before, test } from 'node:test';
import { io as connect } from 'socket.io-client';
import { startApp } from './helpers.js';

let t;
let user;
let admin;
before(async () => {
  t = await startApp();
  user = await t.newUser('buyer@test.dev');
  admin = await t.adminToken();
});
after(() => t.stop());

const delivery = { address: '12 Lake Road, Vizag', phone: '9876543210' };
const inventory = async () => (await t.api('GET', '/inventory', { token: admin })).data.items;
const stockOf = async (name) => (await inventory()).find((i) => i.name === name).stock;
const setStock = async (name, stock) => {
  const item = (await inventory()).find((i) => i.name === name);
  return t.api('PATCH', `/inventory/${item._id}`, { token: admin, body: { stock } });
};
const placeAll = (items, token = user) => t.api('POST', '/orders', { token, body: { ...delivery, items } });
const place = (item, token) => placeAll([{ quantity: 1, ...item }], token);
const pay = (orderId, token = user) => t.api('POST', '/payments/demo-success', { token, body: { orderId } });
const margherita = async () => (await t.api('GET', '/menu/pizzas')).data.pizzas.find((p) => p.name === 'Margherita');

test('menu has pizzas and five bases and sauces', async () => {
  const { ingredients } = (await t.api('GET', '/menu/ingredients')).data;
  assert.equal(ingredients.base.length, 5);
  assert.equal(ingredients.sauce.length, 5);
  assert.equal(ingredients.base[0].stock, undefined);
  assert.equal((await t.api('GET', '/menu/pizzas')).data.pizzas.length, 6);
});

test('custom order is priced on the server and takes stock once', async () => {
  const { ingredients: g } = (await t.api('GET', '/menu/ingredients')).data;
  const [v1, v2] = g.vegetable;
  const before1 = await stockOf(v1.name);
  const res = await place({
    kind: 'custom', baseId: g.base[0].id, sauceId: g.sauce[0].id, cheeseId: g.cheese[0].id,
    vegetableIds: [v1.id, v2.id, v1.id], quantity: 3, total: 1,
  });
  assert.equal(res.status, 201);
  const unit = g.base[0].price + g.sauce[0].price + g.cheese[0].price + v1.price + v2.price;
  assert.equal(res.data.order.total, unit * 3);
  assert.equal(await stockOf(v1.name), before1);

  const paid = await Promise.all([pay(res.data.payment.orderId), pay(res.data.payment.orderId)]);
  assert.deepEqual(paid.map((p) => p.status), [200, 200]);
  assert.equal(await stockOf(v1.name), before1 - 3);
  assert.equal((await t.api('GET', '/orders/mine', { token: user })).data.orders[0].status, 'Order Received');
});

test('ingredients in the wrong step are rejected', async () => {
  const { ingredients: g } = (await t.api('GET', '/menu/ingredients')).data;
  const res = await place({ kind: 'custom', baseId: g.sauce[0].id, sauceId: g.sauce[0].id, cheeseId: g.cheese[0].id, vegetableIds: [] });
  assert.equal(res.status, 400);
});

test('a cart is one order, and shared ingredients are added up', async () => {
  const { pizzas } = (await t.api('GET', '/menu/pizzas')).data;
  const [a, b] = ['Margherita', 'Farm Stand'].map((name) => pizzas.find((p) => p.name === name));
  const items = [
    { kind: 'menu', pizzaId: a.id, quantity: 2 },
    { kind: 'menu', pizzaId: b.id, quantity: 1 },
  ];
  const mozzarella = await stockOf('Mozzarella');
  await setStock('Mozzarella', 2);
  assert.equal((await placeAll(items)).status, 409);
  await setStock('Mozzarella', mozzarella);

  const res = await placeAll(items);
  assert.equal(res.data.order.total, a.price * 2 + b.price);
  await pay(res.data.payment.orderId);
  assert.equal(await stockOf('Mozzarella'), mozzarella - 3);
  assert.equal((await placeAll([])).status, 400);

  const { summary } = (await t.api('GET', '/orders/summary', { token: admin })).data;
  assert.ok(summary.ordersToday >= 1 && summary.salesToday >= res.data.order.total && summary.received >= 1);
  assert.equal((await t.api('GET', '/orders/summary', { token: user })).status, 403);
});

test('the last ingredient can only be sold once', async () => {
  const pizza = await margherita();
  await setStock('Basil leaves', 1);
  const orders = await Promise.all([1, 2].map(() => place({ kind: 'menu', pizzaId: pizza.id })));
  const mozzarella = await stockOf('Mozzarella');
  const results = await Promise.all(orders.map((o) => pay(o.data.payment.orderId)));
  assert.deepEqual(results.map((r) => r.data.order.paymentStatus).sort(), ['paid', 'refund_due']);
  assert.equal(await stockOf('Basil leaves'), 0);
  assert.equal(await stockOf('Mozzarella'), mozzarella - 1);
  assert.equal((await place({ kind: 'menu', pizzaId: pizza.id })).status, 409);
  await setStock('Basil leaves', 100);
});

test('users cannot reach admin routes or pay for other people', async () => {
  const other = await t.newUser('other@test.dev');
  const order = await place({ kind: 'menu', pizzaId: (await margherita()).id });
  assert.equal((await pay(order.data.payment.orderId, other)).status, 404);
  assert.equal((await t.api('GET', '/orders', { token: user })).status, 403);
  assert.equal((await t.api('GET', '/inventory', { token: user })).status, 403);
  assert.equal((await t.api('GET', '/orders/mine')).status, 401);
});

test('admin status changes reach the customer live and only move forward', async () => {
  const order = await place({ kind: 'menu', pizzaId: (await margherita()).id });
  const { data } = await pay(order.data.payment.orderId);
  const path = `/orders/${data.order._id}/status`;
  const socket = connect(t.url, { auth: { token: user } });
  await once(socket, 'connect');
  const event = once(socket, 'order:updated');
  assert.equal((await t.api('PATCH', path, { token: admin, body: { status: 'In Kitchen' } })).status, 200);
  assert.deepEqual((await event)[0], { id: data.order._id, status: 'In Kitchen' });
  socket.close();
  assert.equal((await t.api('PATCH', path, { token: admin, body: { status: 'Order Received' } })).status, 409);
});

test('sockets need a valid token', async () => {
  const socket = connect(t.url, { auth: { token: 'nope' }, reconnection: false });
  const [error] = await once(socket, 'connect_error');
  assert.match(error.message, /log in/);
  socket.close();
});

test('low-stock email is sent once until the item is restocked', async () => {
  const { notifyLowStock } = await import('../src/app/features/inventory/inventory.service.js');
  await setStock('Mushroom', 19);
  assert.equal(await notifyLowStock(), 1);
  assert.match(t.outbox.at(-1).text, /Mushroom \(vegetable\): 19 left/);
  assert.equal(await notifyLowStock(), 0);
  await setStock('Mushroom', 50);
  await setStock('Mushroom', 5);
  assert.equal(await notifyLowStock(), 1);
});
