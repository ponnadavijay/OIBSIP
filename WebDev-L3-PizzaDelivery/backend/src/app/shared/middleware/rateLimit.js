import { rateLimit } from 'express-rate-limit';
import { env } from '../../../config/env.js';

/** Slows down password guessing and email flooding. */
export const authLimiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  limit: 30,
  standardHeaders: true,
  legacyHeaders: false,
  skip: () => env.NODE_ENV === 'test',
  message: { message: 'Too many attempts. Please try again in 15 minutes.' },
});
