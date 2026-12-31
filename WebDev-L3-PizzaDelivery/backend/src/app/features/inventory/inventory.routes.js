import { Router } from 'express';
import { z } from 'zod';
import { requireAuth, requireRole } from '../../shared/middleware/auth.js';
import { validate } from '../../shared/middleware/validate.js';
import { idParams } from '../../shared/utils/schemas.js';
import * as controller from './inventory.controller.js';

const amount = z.number('Enter a whole number').int('Enter a whole number').min(0, 'Cannot be negative').max(100000);
const patchBody = z
  .object({ stock: amount.optional(), threshold: amount.optional() })
  .refine((b) => b.stock !== undefined || b.threshold !== undefined, 'Nothing to update');

export const inventoryRoutes = Router();

inventoryRoutes.use(requireAuth, requireRole('admin'));
inventoryRoutes.get('/', controller.getInventory);
inventoryRoutes.patch('/:id', validate({ params: idParams, body: patchBody }), controller.patchItem);
