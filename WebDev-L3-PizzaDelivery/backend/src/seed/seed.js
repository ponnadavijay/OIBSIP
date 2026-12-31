import { connectDb, disconnectDb } from '../config/db.js';
import { env } from '../config/env.js';
import { seedDatabase } from './seedDatabase.js';

if (env.ADMIN_PASSWORD.length < 8) throw new Error('Set ADMIN_PASSWORD (8+ characters) in .env first');

await connectDb(env.MONGO_URI);
await seedDatabase({ adminEmail: env.ADMIN_EMAIL, adminPassword: env.ADMIN_PASSWORD });
await disconnectDb();
console.log(`Menu, stock and admin account (${env.ADMIN_EMAIL}) are ready`);
