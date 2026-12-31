export const KITCHEN_STATUSES = ['Order Received', 'In Kitchen', 'Sent to Delivery'];
export const isActive = (order) => KITCHEN_STATUSES.slice(0, 2).includes(order.status);

export const partNames = (item) => [item.base, item.sauce, item.cheese, ...item.vegetables].map((p) => p.name).join(', ');
export const titleOf = (order) => order.items.map((i) => `${i.quantity} × ${i.pizzaName}`).join(', ');
export const orderNumber = (order) => `#${order._id.slice(-6).toUpperCase()}`;
