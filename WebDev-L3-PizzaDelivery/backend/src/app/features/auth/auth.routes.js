import { Router } from 'express';
import { requireAuth } from '../../shared/middleware/auth.js';
import { authLimiter } from '../../shared/middleware/rateLimit.js';
import { validate } from '../../shared/middleware/validate.js';
import * as controller from './auth.controller.js';
import { emailBody, loginBody, registerBody, resetBody, tokenBody } from './auth.validation.js';

export const authRoutes = Router();

authRoutes.get('/me', requireAuth, controller.me);

authRoutes.use(authLimiter);
authRoutes.post('/register', validate({ body: registerBody }), controller.register);
authRoutes.post('/verify-email', validate({ body: tokenBody }), controller.verifyEmail);
authRoutes.post('/resend-verification', validate({ body: emailBody }), controller.resendVerification);
authRoutes.post('/login', validate({ body: loginBody }), controller.loginUser);
authRoutes.post('/admin/login', validate({ body: loginBody }), controller.loginAdmin);
authRoutes.post('/forgot-password', validate({ body: emailBody }), controller.forgotPassword);
authRoutes.post('/reset-password', validate({ body: resetBody }), controller.resetPassword);
