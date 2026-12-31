import * as paymentService from '../payments/payment.service.js';
import * as orderService from './order.service.js';

export async function createOrder(req, res) {
  const order = await orderService.createOrder(req.user._id, req.body);
  const payment = await paymentService.startPayment(order);
  res.status(201).json({ order, payment });
}

export async function getMyOrders(req, res) {
  res.json({ orders: await orderService.listUserOrders(req.user._id) });
}

export async function getAllOrders(_req, res) {
  res.json({ orders: await orderService.listAllOrders() });
}

export async function getSummary(_req, res) {
  res.json({ summary: await orderService.summarise() });
}

export async function patchStatus(req, res) {
  res.json({ order: await orderService.updateStatus(req.params.id, req.body.status) });
}
