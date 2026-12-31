import { createHash, randomBytes } from 'node:crypto';
import jwt from 'jsonwebtoken';
import { env } from '../../../config/env.js';

export const hashToken = (token) => createHash('sha256').update(token).digest('hex');

/** The raw token goes in the email; only its hash is stored. */
export function createEmailToken() {
  const token = randomBytes(32).toString('hex');
  return { token, hash: hashToken(token) };
}

export const signJwt = (user) =>
  jwt.sign({ sub: user.id, v: user.tokenVersion }, env.JWT_SECRET, {
    algorithm: 'HS256',
    expiresIn: env.JWT_EXPIRES_IN,
  });

export const verifyJwt = (token) => jwt.verify(token, env.JWT_SECRET, { algorithms: ['HS256'] });
