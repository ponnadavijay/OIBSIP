import { Router } from 'express';
import { authRoutes } from './features/auth/auth.routes.js';
import { inventoryRoutes } from './features/inventory/inventory.routes.js';
import { menuRoutes } from './features/menu/menu.routes.js';
import { orderRoutes } from './features/orders/order.routes.js';
import { paymentRoutes } from './features/payments/payment.routes.js';

export const apiRoutes = Router();

apiRoutes.get('/health', (_req, res) => res.json({ status: 'ok' }));
apiRoutes.use('/auth', authRoutes);
apiRoutes.use('/menu', menuRoutes);
apiRoutes.use('/inventory', inventoryRoutes);
apiRoutes.use('/orders', orderRoutes);
apiRoutes.use('/payments', paymentRoutes);
