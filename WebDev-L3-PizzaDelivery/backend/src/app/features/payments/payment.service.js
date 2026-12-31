import { createHmac, timingSafeEqual } from 'node:crypto';
import Razorpay from 'razorpay';
import { env } from '../../../config/env.js';
import { ApiError } from '../../shared/utils/ApiError.js';
import { confirmPaid } from '../orders/order.service.js';

const razorpay =
  env.RAZORPAY_KEY_ID && env.RAZORPAY_KEY_SECRET
    ? new Razorpay({ key_id: env.RAZORPAY_KEY_ID, key_secret: env.RAZORPAY_KEY_SECRET })
    : null;

/** Without keys, development uses a demo screen. env.js forbids this in production. */
export const isDemo = !razorpay;

export async function startPayment(order) {
  if (isDemo) {
    order.razorpayOrderId = `order_demo_${order.id}`;
    await order.save();
    return { mode: 'demo', orderId: order.razorpayOrderId, amount: order.total * 100, currency: 'INR' };
  }

  let created;
  try {
    // Razorpay works in paise
    created = await razorpay.orders.create({ amount: order.total * 100, currency: 'INR', receipt: order.id });
  } catch (error) {
    console.error('Razorpay order failed:', error.error?.description ?? error);
    throw new ApiError(502, 'The payment service is not responding. Please try again.');
  }
  order.razorpayOrderId = created.id;
  await order.save();
  return {
    mode: 'razorpay',
    keyId: env.RAZORPAY_KEY_ID,
    orderId: created.id,
    amount: created.amount,
    currency: created.currency,
  };
}

export function isValidSignature({ orderId, paymentId, signature }, secret) {
  const expected = createHmac('sha256', secret).update(`${orderId}|${paymentId}`).digest();
  const received = Buffer.from(signature, 'hex');
  return received.length === expected.length && timingSafeEqual(received, expected);
}

export async function verifyPayment(userId, payment) {
  if (isDemo || !isValidSignature(payment, env.RAZORPAY_KEY_SECRET)) {
    throw new ApiError(400, 'We could not verify this payment');
  }
  return confirmPaid({ user: userId, razorpayOrderId: payment.orderId }, payment.paymentId);
}

export const completeDemoPayment = (userId, orderId) =>
  confirmPaid({ user: userId, razorpayOrderId: orderId }, `pay_demo_${Date.now()}`);
