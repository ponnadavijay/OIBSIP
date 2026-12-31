import { z } from 'zod';
import { address, phone } from '../../shared/utils/schemas.js';

const email = z.string().trim().toLowerCase().pipe(z.email('Enter a valid email address'));
const token = z.string().regex(/^[a-f\d]{64}$/, 'This link is not valid');
const newPassword = z
  .string()
  .min(8, 'Password must be at least 8 characters')
  .regex(/\d/, 'Password must include a number')
  // bcrypt ignores everything after 72 bytes
  .refine((value) => Buffer.byteLength(value) <= 72, 'Password is too long');

const name = z.string().trim().min(2, 'Enter your name').max(60);

export const registerBody = z.object({
  name,
  email,
  password: newPassword,
});
export const loginBody = z.object({ email, password: z.string().min(1, 'Enter your password') });
export const emailBody = z.object({ email });
export const tokenBody = z.object({ token });
export const resetBody = z.object({ token, password: newPassword });
export const passwordBody = z.object({
  currentPassword: z.string().min(1, 'Enter your current password'),
  password: newPassword,
});
const orEmpty = (schema) => z.union([z.literal(''), schema]);
export const profileBody = z.object({ name, phone: orEmpty(phone), address: orEmpty(address) });
