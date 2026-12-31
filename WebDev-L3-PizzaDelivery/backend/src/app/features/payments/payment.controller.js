import * as paymentService from './payment.service.js';

export async function verify(req, res) {
  res.json({ order: await paymentService.verifyPayment(req.user._id, req.body) });
}

export async function demoSuccess(req, res) {
  res.json({ order: await paymentService.completeDemoPayment(req.user._id, req.body.orderId) });
}
