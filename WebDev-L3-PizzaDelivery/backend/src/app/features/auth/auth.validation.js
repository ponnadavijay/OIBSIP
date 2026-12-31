import { z } from 'zod';

const email = z.string().trim().toLowerCase().pipe(z.email('Enter a valid email address'));
const token = z.string().regex(/^[a-f\d]{64}$/, 'This link is not valid');
const newPassword = z
  .string()
  .min(8, 'Password must be at least 8 characters')
  .regex(/\d/, 'Password must include a number')
  // bcrypt ignores everything after 72 bytes
  .refine((value) => Buffer.byteLength(value) <= 72, 'Password is too long');

export const registerBody = z.object({
  name: z.string().trim().min(2, 'Enter your name').max(60),
  email,
  password: newPassword,
});
export const loginBody = z.object({ email, password: z.string().min(1, 'Enter your password') });
export const emailBody = z.object({ email });
export const tokenBody = z.object({ token });
export const resetBody = z.object({ token, password: newPassword });
