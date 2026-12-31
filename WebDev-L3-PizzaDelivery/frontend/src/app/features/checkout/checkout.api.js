import { request } from '../../shared/api/http.js';

const post = (path, body) => request(path, { method: 'POST', body });

export const createOrder = (body) => post('/orders', body);
export const verifyPayment = (body) => post('/payments/verify', body);
export const completeDemoPayment = (orderId) => post('/payments/demo-success', { orderId });
