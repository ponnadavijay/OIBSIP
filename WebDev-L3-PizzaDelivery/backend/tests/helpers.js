import { createServer } from 'node:http';
import { MongoMemoryServer } from 'mongodb-memory-server';

export const ADMIN = { email: 'admin@test.dev', password: 'admin-pass-1' };

/** Starts the real app on a free port with its own in-memory database. */
export async function startApp(extraEnv = {}) {
  const mongo = await MongoMemoryServer.create();
  Object.assign(process.env, {
    NODE_ENV: 'test',
    MONGO_URI: mongo.getUri('test'),
    JWT_SECRET: 'test-secret-that-is-at-least-32-characters',
    ADMIN_EMAIL: ADMIN.email,
    RAZORPAY_KEY_ID: '',
    RAZORPAY_KEY_SECRET: '',
    ...extraEnv,
  });
  const { app } = await import('../src/app/app.js');
  const { connectDb, disconnectDb } = await import('../src/config/db.js');
  const { startRealtime } = await import('../src/app/shared/services/realtime.js');
  const { seedDatabase } = await import('../src/seed/seedDatabase.js');
  const { outbox } = await import('../src/app/shared/services/mailer.js');

  await connectDb(process.env.MONGO_URI);
  await seedDatabase({ adminEmail: ADMIN.email, adminPassword: ADMIN.password });
  const server = createServer(app);
  const io = startRealtime(server);
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const url = `http://127.0.0.1:${server.address().port}`;

  async function api(method, path, { body, token } = {}) {
    const res = await fetch(`${url}/api${path}`, {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body && JSON.stringify(body),
    });
    return { status: res.status, data: await res.json() };
  }

  const lastToken = () => outbox.at(-1).text.match(/token=([a-f\d]{64})/)[1];

  async function newUser(email) {
    await api('POST', '/auth/register', { body: { name: 'Test User', email, password: 'password1' } });
    await api('POST', '/auth/verify-email', { body: { token: lastToken() } });
    const { data } = await api('POST', '/auth/login', { body: { email, password: 'password1' } });
    return data.token;
  }

  const adminToken = async () => (await api('POST', '/auth/admin/login', { body: ADMIN })).data.token;

  async function stop() {
    await io.close();
    await disconnectDb();
    await mongo.stop();
  }

  return { url, api, outbox, lastToken, newUser, adminToken, stop };
}
