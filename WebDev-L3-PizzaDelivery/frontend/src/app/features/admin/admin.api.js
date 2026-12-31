import { request } from '../../shared/api/http.js';

export const getOrders = async () => (await request('/orders')).orders;
export const setOrderStatus = (id, status) => request(`/orders/${id}/status`, { method: 'PATCH', body: { status } });
export const getInventory = async () => (await request('/inventory')).items;
export const updateItem = async (id, changes) =>
  (await request(`/inventory/${id}`, { method: 'PATCH', body: changes })).item;
