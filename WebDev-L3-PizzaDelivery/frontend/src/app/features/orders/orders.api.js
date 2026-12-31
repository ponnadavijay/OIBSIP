import { request } from '../../shared/api/http.js';

export const getMyOrders = async () => (await request('/orders/mine')).orders;
