import { Router } from 'express';
import { z } from 'zod';
import { requireAuth, requireRole } from '../../shared/middleware/auth.js';
import { validate } from '../../shared/middleware/validate.js';
import * as controller from './payment.controller.js';
import { isDemo } from './payment.service.js';

const verifyBody = z.object({
  orderId: z.string().min(1),
  paymentId: z.string().min(1),
  signature: z.string().regex(/^[a-f\d]+$/i),
});
const demoBody = z.object({ orderId: z.string().min(1) });

export const paymentRoutes = Router();

paymentRoutes.use(requireAuth, requireRole('user'));
paymentRoutes.post('/verify', validate({ body: verifyBody }), controller.verify);
if (isDemo) paymentRoutes.post('/demo-success', validate({ body: demoBody }), controller.demoSuccess);
