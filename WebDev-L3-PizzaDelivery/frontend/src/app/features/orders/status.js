export const KITCHEN_STATUSES = ['Order Received', 'In Kitchen', 'Sent to Delivery'];
export const isActive = (order) => KITCHEN_STATUSES.slice(0, 2).includes(order.status);
