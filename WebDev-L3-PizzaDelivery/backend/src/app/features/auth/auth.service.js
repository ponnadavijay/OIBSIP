import bcrypt from 'bcryptjs';
import { env } from '../../../config/env.js';
import { sendMail } from '../../shared/services/mailer.js';
import { ApiError } from '../../shared/utils/ApiError.js';
import { createEmailToken, hashToken, signJwt } from '../../shared/utils/tokens.js';
import { User } from './user.model.js';

const HOUR = 60 * 60 * 1000;
// Compared when no account exists, so both cases take about the same time.
const DUMMY_HASH = bcrypt.hashSync('no-such-account', 12);

async function sendVerification(user) {
  const { token, hash } = createEmailToken();
  user.verifyTokenHash = hash;
  user.verifyTokenExpires = new Date(Date.now() + 24 * HOUR);
  await user.save();
  await sendMail({
    to: user.email,
    subject: 'Confirm your Slice Street account',
    text: `Hi ${user.name},\n\nConfirm your email address to start ordering:\n${env.CLIENT_URL}/verify-email?token=${token}\n\nThis link works for 24 hours.`,
  });
}

export async function register({ name, email, password }) {
  const user = new User({ name, email });
  await user.setPassword(password);
  try {
    await user.save();
  } catch (error) {
    if (error.code === 11000) throw new ApiError(409, 'An account with this email already exists');
    throw error;
  }
  await sendVerification(user);
}

export async function verifyEmail(token) {
  const user = await User.findOneAndUpdate(
    { verifyTokenHash: hashToken(token), verifyTokenExpires: { $gt: new Date() } },
    { $set: { isVerified: true }, $unset: { verifyTokenHash: 1, verifyTokenExpires: 1 } },
  );
  if (!user) throw new ApiError(400, 'This link has expired or was already used');
}

export async function resendVerification(email) {
  const user = await User.findOne({ email, role: 'user', isVerified: false });
  if (user) await sendVerification(user);
}

/** One function for both logins; each only accepts accounts of its own role. */
export async function login({ email, password }, role) {
  const user = await User.findOne({ email, role }).select('+passwordHash');
  const matches = user ? await user.checkPassword(password) : await bcrypt.compare(password, DUMMY_HASH);
  if (!user || !matches) throw new ApiError(401, 'Email or password is incorrect');
  if (!user.isVerified) throw new ApiError(403, 'Please confirm your email before logging in');
  return { token: signJwt(user), user: user.toPublic() };
}

export async function requestPasswordReset(email) {
  const user = await User.findOne({ email });
  if (!user) return;
  const { token, hash } = createEmailToken();
  user.resetTokenHash = hash;
  user.resetTokenExpires = new Date(Date.now() + HOUR);
  await user.save();
  await sendMail({
    to: user.email,
    subject: 'Reset your Slice Street password',
    text: `Hi ${user.name},\n\nChoose a new password here:\n${env.CLIENT_URL}/reset-password?token=${token}\n\nThis link works for 1 hour. If you did not ask for it, ignore this email.`,
  });
}

export async function resetPassword({ token, password }) {
  const user = await User.findOne({
    resetTokenHash: hashToken(token),
    resetTokenExpires: { $gt: new Date() },
  });
  if (!user) throw new ApiError(400, 'This link has expired or was already used');
  await user.setPassword(password);
  user.resetTokenHash = undefined;
  user.resetTokenExpires = undefined;
  user.tokenVersion += 1;
  await user.save();
}

export async function updateProfile(user, changes) {
  user.set(changes);
  await user.save();
  return user.toPublic();
}

/** Signs out every other session. The caller gets a new token to stay logged in. */
export async function changePassword({ _id }, { currentPassword, password }) {
  const user = await User.findById(_id).select('+passwordHash');
  if (!(await user.checkPassword(currentPassword))) throw new ApiError(400, 'Your current password is incorrect');
  await user.setPassword(password);
  user.tokenVersion += 1;
  await user.save();
  return { token: signJwt(user), message: 'Password changed. Other devices have been logged out.' };
}
