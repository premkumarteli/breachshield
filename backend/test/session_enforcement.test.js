const { describe, it, after } = require('node:test');
const assert = require('node:assert/strict');
const http = require('node:http');
const jwt = require('jsonwebtoken');

process.env.NODE_ENV = 'test';
process.env.SKIP_OTP = 'true';
const { app, stopServer } = require('../server');
const { JWT_SECRET } = require('../config/env');
const { closePool } = require('../auth/db');
const { unblacklistTarget } = require('../services/sessionTracker');
const { updateRuntimeSettings } = require('../services/runtimeSettings');

function requestJson(server, method, path, body = null, headers = {}) {
  return new Promise((resolve, reject) => {
    const addr = server.address();
    const payload = body ? JSON.stringify(body) : null;
    const req = http.request(
      {
        hostname: '127.0.0.1',
        port: addr.port,
        path,
        method,
        headers: {
          ...(payload ? { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(payload) } : {}),
          ...headers
        }
      },
      (res) => {
        let data = '';
        res.on('data', (chunk) => { data += chunk; });
        res.on('end', () => {
          try {
            resolve({ status: res.statusCode, body: JSON.parse(data) });
          } catch {
            resolve({ status: res.statusCode, body: data });
          }
        });
      }
    );
    req.on('error', reject);
    if (payload) req.write(payload);
    req.end();
  });
}

describe('Mobile Admin -> Server Session & Settings Enforcement', () => {
  let server = null;
  const targetEmail = `enforce_${Date.now()}@example.com`;
  const blacklistEmail = `blocked_${Date.now()}@example.com`;
  const adminToken = jwt.sign({ email: 'admin@breachshield.io', role: 'admin' }, JWT_SECRET, { expiresIn: '1h' });

  after(async () => {
    updateRuntimeSettings({ maintenanceMode: false });
    unblacklistTarget(blacklistEmail);
    if (server && server.listening) {
      await new Promise((resolve) => server.close(() => resolve()));
    }
    await stopServer();
    await closePool();
  });

  it('terminating a session from admin immediately revokes /api/auth/me, /api/search, and heartbeat', async () => {
    server = http.createServer(app);
    await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));

    const sendRes = await requestJson(server, 'POST', '/api/auth/send-otp', { email: targetEmail });
    assert.equal(sendRes.status, 200);

    const verifyRes = await requestJson(server, 'POST', '/api/auth/verify-otp', {
      email: targetEmail,
      otp: '123456'
    });
    assert.equal(verifyRes.status, 200);
    assert.ok(verifyRes.body.token);
    assert.ok(verifyRes.body.sessionId);

    const userHeaders = { Authorization: `Bearer ${verifyRes.body.token}` };
    const meBefore = await requestJson(server, 'GET', '/api/auth/me', null, userHeaders);
    assert.equal(meBefore.status, 200);

    const termRes = await requestJson(
      server,
      'POST',
      `/api/admin/users/${verifyRes.body.sessionId}/terminate`,
      {},
      { Authorization: `Bearer ${adminToken}` }
    );
    assert.equal(termRes.status, 200);

    const meAfter = await requestJson(server, 'GET', '/api/auth/me', null, userHeaders);
    assert.equal(meAfter.status, 401);
    assert.equal(meAfter.body.code, 'SESSION_TERMINATED');

    const searchAfter = await requestJson(
      server,
      'POST',
      '/api/search',
      { query: targetEmail },
      userHeaders
    );
    assert.equal(searchAfter.status, 403);
    assert.equal(searchAfter.body.code, 'SESSION_TERMINATED');

    const hbAfter = await requestJson(server, 'POST', '/api/session/heartbeat', {
      sessionId: verifyRes.body.sessionId,
      currentPage: '/results'
    });
    assert.equal(hbAfter.status, 200);
    assert.equal(hbAfter.body.active, false);
    assert.equal(hbAfter.body.terminated, true);
  });

  it('blacklisting a target terminates active sessions and blocks /api/auth/send-otp', async () => {
    const sendRes = await requestJson(server, 'POST', '/api/auth/send-otp', { email: blacklistEmail });
    assert.equal(sendRes.status, 200);

    const verifyRes = await requestJson(server, 'POST', '/api/auth/verify-otp', {
      email: blacklistEmail,
      otp: '123456'
    });
    assert.equal(verifyRes.status, 200);

    const blRes = await requestJson(
      server,
      'POST',
      '/api/admin/users/blacklist',
      { target: blacklistEmail, reason: 'Policy violation' },
      { Authorization: `Bearer ${adminToken}` }
    );
    assert.equal(blRes.status, 200);
    assert.ok(blRes.body.terminatedCount >= 1);

    const otpBlocked = await requestJson(server, 'POST', '/api/auth/send-otp', {
      email: blacklistEmail
    });
    assert.equal(otpBlocked.status, 403);
    assert.equal(otpBlocked.body.code, 'TARGET_BLACKLISTED');
  });

  it('toggling maintenanceMode via PUT /api/admin/settings blocks citizen auth & search with 503', async () => {
    const onRes = await requestJson(
      server,
      'PUT',
      '/api/admin/settings',
      { maintenanceMode: true },
      { Authorization: `Bearer ${adminToken}` }
    );
    assert.equal(onRes.status, 200);
    assert.equal(onRes.body.settings.maintenanceMode, true);

    const blockedOtp = await requestJson(server, 'POST', '/api/auth/send-otp', {
      email: 'citizen@example.com'
    });
    assert.equal(blockedOtp.status, 503);
    assert.equal(blockedOtp.body.code, 'MAINTENANCE_MODE');

    const offRes = await requestJson(
      server,
      'PUT',
      '/api/admin/settings',
      { maintenanceMode: false },
      { Authorization: `Bearer ${adminToken}` }
    );
    assert.equal(offRes.status, 200);
    assert.equal(offRes.body.settings.maintenanceMode, false);
  });
});
