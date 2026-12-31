import { Router } from 'express';
import { requireAuth, requireRole } from '../../shared/middleware/auth.js';
import { validate } from '../../shared/middleware/validate.js';
import { idParams } from '../../shared/utils/schemas.js';
import * as controller from './order.controller.js';
import { createBody, statusBody } from './order.validation.js';

export const orderRoutes = Router();

orderRoutes.use(requireAuth);
orderRoutes.post('/', requireRole('user'), validate({ body: createBody }), controller.createOrder);
orderRoutes.get('/mine', requireRole('user'), controller.getMyOrders);
orderRoutes.get('/', requireRole('admin'), controller.getAllOrders);
orderRoutes.get('/summary', requireRole('admin'), controller.getSummary);
orderRoutes.patch(
  '/:id/status',
  requireRole('admin'),
  validate({ params: idParams, body: statusBody }),
  controller.patchStatus,
);
