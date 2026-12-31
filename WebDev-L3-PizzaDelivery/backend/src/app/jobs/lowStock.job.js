import cron from 'node-cron';
import { env } from '../../config/env.js';
import { notifyLowStock } from '../features/inventory/inventory.service.js';

export function startLowStockJob() {
  return cron.schedule(env.LOW_STOCK_CRON, async () => {
    try {
      const count = await notifyLowStock();
      if (count) console.log(`Low-stock email sent for ${count} item(s)`);
    } catch (error) {
      console.error('Low-stock check failed:', error);
    }
  });
}
