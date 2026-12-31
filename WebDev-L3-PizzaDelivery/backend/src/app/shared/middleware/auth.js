import { User } from '../../features/auth/user.model.js';
import { ApiError } from '../utils/ApiError.js';
import { verifyJwt } from '../utils/tokens.js';

/** Resolves a JWT to its user. Shared by the HTTP API and the socket server. */
export async function userFromToken(token) {
  try {
    const payload = verifyJwt(token);
    const user = await User.findById(payload.sub);
    // tokenVersion changes on password reset, which signs out old sessions.
    if (user && user.tokenVersion === payload.v) return user;
  } catch (error) {
    if (!['JsonWebTokenError', 'TokenExpiredError', 'NotBeforeError'].includes(error.name)) throw error;
  }
  throw new ApiError(401, 'Please log in to continue');
}

export async function requireAuth(req, _res, next) {
  const [scheme, token] = (req.headers.authorization ?? '').split(' ');
  if (scheme !== 'Bearer' || !token) throw new ApiError(401, 'Please log in to continue');
  req.user = await userFromToken(token);
  next();
}

export const requireRole = (role) => (req, _res, next) => {
  if (req.user.role !== role) throw new ApiError(403, 'You do not have access to this');
  next();
};
