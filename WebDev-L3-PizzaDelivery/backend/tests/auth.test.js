import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { ADMIN, startApp } from './helpers.js';

let t;
before(async () => { t = await startApp(); });
after(() => t.stop());

const user = { name: 'Asha', email: 'asha@test.dev', password: 'password1' };

test('registration, email verification and login', async () => {
  assert.equal((await t.api('POST', '/auth/register', { body: user })).status, 201);
  assert.equal((await t.api('POST', '/auth/login', { body: user })).status, 403);

  const token = t.lastToken();
  assert.equal((await t.api('POST', '/auth/verify-email', { body: { token } })).status, 200);
  assert.equal((await t.api('POST', '/auth/verify-email', { body: { token } })).status, 400);

  const login = await t.api('POST', '/auth/login', { body: user });
  assert.equal(login.status, 200);
  const me = await t.api('GET', '/auth/me', { token: login.data.token });
  assert.equal(me.data.user.role, 'user');
  assert.equal(me.data.user.passwordHash, undefined);
});

test('rejects duplicates, weak passwords and role injection', async () => {
  assert.equal((await t.api('POST', '/auth/register', { body: { ...user, email: 'ASHA@test.dev' } })).status, 409);
  for (const password of ['short1', 'nonumbershere']) {
    assert.equal((await t.api('POST', '/auth/register', { body: { ...user, email: 'x@test.dev', password } })).status, 400);
  }
  await t.api('POST', '/auth/register', { body: { ...user, email: 'sneaky@test.dev', role: 'admin' } });
  await t.api('POST', '/auth/verify-email', { body: { token: t.lastToken() } });
  assert.equal((await t.api('POST', '/auth/admin/login', { body: { ...user, email: 'sneaky@test.dev' } })).status, 401);
});

test('user and admin logins are separate', async () => {
  assert.equal((await t.api('POST', '/auth/login', { body: ADMIN })).status, 401);
  assert.equal((await t.api('POST', '/auth/admin/login', { body: ADMIN })).status, 200);
  const injection = { email: { $gt: '' }, password: { $gt: '' } };
  assert.equal((await t.api('POST', '/auth/admin/login', { body: injection })).status, 400);
});

test('password reset signs out old sessions and hides unknown emails', async () => {
  const old = await t.newUser('reset@test.dev');
  const known = await t.api('POST', '/auth/forgot-password', { body: { email: 'reset@test.dev' } });
  const token = t.lastToken();
  const unknown = await t.api('POST', '/auth/forgot-password', { body: { email: 'nobody@test.dev' } });
  assert.deepEqual(known, unknown);

  const body = { token, password: 'newpassword2' };
  assert.equal((await t.api('POST', '/auth/reset-password', { body })).status, 200);
  assert.equal((await t.api('POST', '/auth/reset-password', { body })).status, 400);
  assert.equal((await t.api('GET', '/auth/me', { token: old })).status, 401);
  assert.equal((await t.api('POST', '/auth/login', { body: { email: 'reset@test.dev', password: 'password1' } })).status, 401);
  assert.equal((await t.api('POST', '/auth/login', { body: { email: 'reset@test.dev', password: 'newpassword2' } })).status, 200);
});

test('users and admins can edit their own profile, but not their role or email', async () => {
  const token = await t.newUser('profile@test.dev');
  const details = { name: 'Asha Rao', phone: '9876543210', address: '12 Lake Road, Vizag' };
  const save = (body, as = token) => t.api('PATCH', '/auth/me', { token: as, body });
  const { data } = await save({ ...details, role: 'admin', email: 'new@test.dev' });
  assert.deepEqual({ ...data.user, id: null }, { ...details, id: null, role: 'user', email: 'profile@test.dev' });
  assert.equal((await save({ ...details, phone: '123' })).status, 400);
  assert.equal((await save({ name: 'Head chef', phone: '', address: '' }, await t.adminToken())).data.user.name, 'Head chef');
});

test('changing the password needs the old one and logs out other sessions', async () => {
  const token = await t.newUser('change@test.dev');
  const change = (currentPassword) =>
    t.api('POST', '/auth/change-password', { token, body: { currentPassword, password: 'newpassword2' } });
  assert.equal((await change('wrong')).status, 400);
  const { data } = await change('password1');
  assert.equal((await t.api('GET', '/auth/me', { token })).status, 401);
  assert.equal((await t.api('GET', '/auth/me', { token: data.token })).status, 200);
});
