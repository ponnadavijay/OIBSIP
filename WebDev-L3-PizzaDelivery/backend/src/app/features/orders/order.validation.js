import { z } from 'zod';
import { address, objectId, phone } from '../../shared/utils/schemas.js';
import { KITCHEN_STATUSES } from './order.model.js';

const quantity = z.number().int().min(1).max(10, 'You can order up to 10 of each pizza');

const cartItem = z.discriminatedUnion('kind', [
  z.object({ kind: z.literal('menu'), pizzaId: objectId, quantity }),
  z.object({
    kind: z.literal('custom'),
    baseId: objectId,
    sauceId: objectId,
    cheeseId: objectId,
    vegetableIds: z.array(objectId).max(12),
    quantity,
  }),
]);

export const createBody = z.object({
  items: z.array(cartItem).min(1, 'Your cart is empty').max(10, 'Your cart is full'),
  address,
  phone,
});

export const statusBody = z.object({ status: z.enum(KITCHEN_STATUSES) });
