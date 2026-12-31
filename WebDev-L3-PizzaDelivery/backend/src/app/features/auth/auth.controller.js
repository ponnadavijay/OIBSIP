import * as authService from './auth.service.js';

export async function register(req, res) {
  await authService.register(req.body);
  res.status(201).json({ message: 'Account created. Check your email to confirm it.' });
}

export async function verifyEmail(req, res) {
  await authService.verifyEmail(req.body.token);
  res.json({ message: 'Email confirmed. You can log in now.' });
}

export async function resendVerification(req, res) {
  await authService.resendVerification(req.body.email);
  res.json({ message: 'If that account still needs confirming, a new link is on its way.' });
}

export async function loginUser(req, res) {
  res.json(await authService.login(req.body, 'user'));
}

export async function loginAdmin(req, res) {
  res.json(await authService.login(req.body, 'admin'));
}

export async function forgotPassword(req, res) {
  await authService.requestPasswordReset(req.body.email);
  res.json({ message: 'If that email has an account, a reset link is on its way.' });
}

export async function resetPassword(req, res) {
  await authService.resetPassword(req.body);
  res.json({ message: 'Password changed. You can log in now.' });
}

export function me(req, res) {
  res.json({ user: req.user.toPublic() });
}

export async function updateMe(req, res) {
  res.json({ user: await authService.updateProfile(req.user, req.body) });
}

export async function changePassword(req, res) {
  res.json(await authService.changePassword(req.user, req.body));
}
