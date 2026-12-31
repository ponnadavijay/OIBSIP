import { z } from 'zod';
import { objectId } from '../../shared/utils/schemas.js';
import { KITCHEN_STATUSES } from './order.model.js';

const delivery = {
  quantity: z.number().int().min(1).max(10, 'You can order up to 10 at a time'),
  address: z.string().trim().min(10, 'Enter your full delivery address').max(300),
  phone: z.string().trim().regex(/^[6-9]\d{9}$/, 'Enter a 10-digit mobile number'),
};

export const createBody = z.discriminatedUnion('kind', [
  z.object({ kind: z.literal('menu'), pizzaId: objectId, ...delivery }),
  z.object({
    kind: z.literal('custom'),
    baseId: objectId,
    sauceId: objectId,
    cheeseId: objectId,
    vegetableIds: z.array(objectId).max(12),
    ...delivery,
  }),
]);

export const statusBody = z.object({ status: z.enum(KITCHEN_STATUSES) });
