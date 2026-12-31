// Runs the API against a temporary in-memory MongoDB, so you can try the app
// without installing a database. All data is lost when it stops.
import { randomBytes } from 'node:crypto';
import { MongoMemoryServer } from 'mongodb-memory-server';

const mongo = await MongoMemoryServer.create();
process.env.MONGO_URI = mongo.getUri('pizza');
process.env.JWT_SECRET ||= randomBytes(48).toString('hex');
process.env.ADMIN_EMAIL ||= 'admin@example.com';
process.env.ADMIN_PASSWORD ||= 'admin-demo-1';

await import('../src/server.js');
const { seedDatabase } = await import('../src/seed/seedDatabase.js');
await seedDatabase({ adminEmail: process.env.ADMIN_EMAIL, adminPassword: process.env.ADMIN_PASSWORD });
console.log(`Demo data ready. Admin: ${process.env.ADMIN_EMAIL} / ${process.env.ADMIN_PASSWORD}`);
