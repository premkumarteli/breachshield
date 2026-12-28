const { describe, it, after } = require('node:test');
const assert = require('node:assert/strict');
const http = require('node:http');
const jwt = require('jsonwebtoken');

process.env.NODE_ENV = 'test';
const { app, stopServer } = require('../server');
const { JWT_SECRET } = require('../config/env');
const { closePool } = require('../auth/db');
const {
  createPairingSession,
  consumePairingCode,
  generatePairingQrData
} = require('../services/pairingService');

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

describe('QR Pairing Service & Endpoints', () => {
  let testServer = null;

  after(async () => {
    if (testServer && testServer.listening) {
      await new Promise((resolve) => testServer.close(() => resolve()));
    }
    await stopServer();
    await closePool();
  });

  it('creates single-use QR payload and enforces expiration', async () => {
    const qr = await generatePairingQrData('http://192.168.1.50:5000');
    assert.ok(qr.pairUri.startsWith('breachshield://pair?'));
    assert.ok(qr.svg.includes('<svg'));
    assert.ok(qr.dataUrl.startsWith('data:image/png;base64,'));
    assert.ok(qr.terminal.length > 20);

    const first = consumePairingCode(qr.code.replace('-', ''));
    assert.equal(first.valid, true);
    assert.equal(first.serverUrl, 'http://192.168.1.50:5000');

    const second = consumePairingCode(qr.code);
    assert.equal(second.valid, false);

    const expired = createPairingSession('http://192.168.1.50:5000', -1000);
    const expiredCheck = consumePairingCode(expired.code);
    assert.equal(expiredCheck.valid, false);
  });

  it('POST /api/gateway/pair registers device once and rejects reused codes', async () => {
    testServer = http.createServer(app);
    await new Promise((resolve) => testServer.listen(0, '127.0.0.1', resolve));

    const session = createPairingSession('http://192.168.1.50:5000');
    const okRes = await requestJson(testServer, 'POST', '/api/gateway/pair', {
      pairCode: session.code,
      deviceId: 'BSHIELD-TEST-PAIR-01',
      deviceName: 'Pixel Test Relay',
      manufacturer: 'Google',
      model: 'Pixel',
      androidVersion: '15',
      androidId: 'test-aid',
      simReady: true
    });
    assert.equal(okRes.status, 200);
    assert.equal(okRes.body.success, true);
    assert.ok(okRes.body.gatewayToken);
    assert.equal(okRes.body.serverUrl, 'http://192.168.1.50:5000');

    const reuseRes = await requestJson(testServer, 'POST', '/api/gateway/pair', {
      pairCode: session.code,
      deviceId: 'BSHIELD-TEST-PAIR-02'
    });
    assert.equal(reuseRes.status, 401);
    assert.equal(reuseRes.body.success, false);
  });

  it('GET /api/admin/pairing-qr requires admin auth and mints QR payload', async () => {
    if (!testServer || !testServer.listening) {
      testServer = http.createServer(app);
      await new Promise((resolve) => testServer.listen(0, '127.0.0.1', resolve));
    }

    const unauth = await requestJson(testServer, 'GET', '/api/admin/pairing-qr');
    assert.equal(unauth.status, 401);

    const adminToken = jwt.sign(
      { sub: 'admin@breachshield.io', email: 'admin@breachshield.io', role: 'admin' },
      JWT_SECRET,
      { expiresIn: '1h' }
    );
    const authed = await requestJson(testServer, 'GET', '/api/admin/pairing-qr', null, {
      Authorization: `Bearer ${adminToken}`
    });
    assert.equal(authed.status, 200);
    assert.equal(authed.body.success, true);
    assert.ok(authed.body.pairUri.startsWith('breachshield://pair?'));
    assert.ok(authed.body.dataUrl.startsWith('data:image/png;base64,'));
  });
});
