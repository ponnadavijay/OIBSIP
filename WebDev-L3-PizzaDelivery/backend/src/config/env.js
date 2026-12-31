import 'dotenv/config';
import { z } from 'zod';

const optional = z.string().trim().default('');

const schema = z
  .object({
    NODE_ENV: z.enum(['development', 'test', 'production']).default('development'),
    PORT: z.coerce.number().int().default(5050),
    CLIENT_URL: z.url().default('http://localhost:5173'),
    MONGO_URI: z.string().min(1),
    JWT_SECRET: z.string().min(32, 'must be at least 32 characters'),
    JWT_EXPIRES_IN: z.string().default('1d'),
    ADMIN_EMAIL: z.email(),
    ADMIN_PASSWORD: optional,
    RAZORPAY_KEY_ID: optional,
    RAZORPAY_KEY_SECRET: optional,
    SMTP_HOST: optional,
    SMTP_PORT: z.coerce.number().int().default(587),
    SMTP_USER: optional,
    SMTP_PASS: optional,
    MAIL_FROM: z.string().default('Slice Street <no-reply@example.com>'),
    LOW_STOCK_CRON: z.string().default('*/15 * * * *'),
  })
  .refine((e) => e.NODE_ENV !== 'production' || (e.RAZORPAY_KEY_ID && e.RAZORPAY_KEY_SECRET), {
    message: 'Razorpay keys are required in production',
    path: ['RAZORPAY_KEY_ID'],
  })
  .refine((e) => e.NODE_ENV !== 'production' || e.SMTP_HOST, {
    message: 'SMTP is required in production',
    path: ['SMTP_HOST'],
  });

const result = schema.safeParse(process.env);
if (!result.success) {
  const lines = result.error.issues.map((i) => `  ${i.path.join('.')}: ${i.message}`);
  throw new Error(`Invalid environment. Check your .env file:\n${lines.join('\n')}`);
}

export const env = result.data;
