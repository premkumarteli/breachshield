const { describe, it, beforeEach, afterEach } = require('node:test');
const assert = require('node:assert/strict');

process.env.NODE_ENV = 'test';
process.env.JWT_SECRET = process.env.JWT_SECRET || 'test_secret_for_automated_testing_12345';

const {
  queueSmsJob,
  claimPendingJobsForDevice,
  memoryDevices,
  memoryJobs,
  memoryLogs
} = require('../gateway/controllers/gatewayController');
const { activeSockets } = require('../gateway/gatewayWs');

function makeMockSocket(sentLog, deviceId, readyState = 1) {
  return {
    readyState,
    send(payload) {
      sentLog.push({ deviceId, payload: JSON.parse(payload) });
    },
    close() {}
  };
}

describe('Multi-Phone Single-Relay Random OTP Dispatch', () => {
  beforeEach(() => {
    activeSockets.clear();
    memoryDevices.clear();
    memoryJobs.clear();
    memoryLogs.length = 0;
  });

  afterEach(() => {
    activeSockets.clear();
    memoryDevices.clear();
    memoryJobs.clear();
    memoryLogs.length = 0;
  });

  it('dispatches each OTP to strictly ONE connected phone in random order across multiple phones', async () => {
    const sentLog = [];
    activeSockets.set('phone-alpha', makeMockSocket(sentLog, 'phone-alpha'));
    activeSockets.set('phone-beta', makeMockSocket(sentLog, 'phone-beta'));

    memoryDevices.set('phone-alpha', { deviceId: 'phone-alpha', status: 'ONLINE', simReady: true, lastSeen: new Date() });
    memoryDevices.set('phone-beta', { deviceId: 'phone-beta', status: 'ONLINE', simReady: true, lastSeen: new Date() });

    const counts = { 'phone-alpha': 0, 'phone-beta': 0 };
    const totalDispatches = 30;

    for (let i = 0; i < totalDispatches; i++) {
      const beforeCount = sentLog.length;
      const res = await queueSmsJob('+919876543210', `Your OTP is 1234${String(i).padStart(2, '0')}`);

      assert.equal(res.success, true);
      assert.equal(res.status, 'DISPATCHED');

      // Strictly 1 WebSocket frame emitted across the entire cluster per OTP
      assert.equal(sentLog.length - beforeCount, 1, 'Expected strictly one relay socket send per OTP');

      const deliveredTo = sentLog[sentLog.length - 1].deviceId;
      assert.equal(res.deviceId, deliveredTo);
      counts[deliveredTo]++;

      // Verify neither phone can claim it via 5s HTTP polling afterwards
      const [pollAlpha, pollBeta] = await Promise.all([
        claimPendingJobsForDevice('phone-alpha'),
        claimPendingJobsForDevice('phone-beta')
      ]);
      assert.equal(pollAlpha.length, 0);
      assert.equal(pollBeta.length, 0);
    }

    assert.equal(counts['phone-alpha'] + counts['phone-beta'], totalDispatches);
    assert.ok(counts['phone-alpha'] > 0, 'Expected phone-alpha to be selected randomly at least once');
    assert.ok(counts['phone-beta'] > 0, 'Expected phone-beta to be selected randomly at least once');
  });

  it('prevents both phones from claiming an offline PENDING job during simultaneous polls', async () => {
    // Queue when both phones are temporarily disconnected -> status PENDING
    const res = await queueSmsJob('+919876543210', 'Your OTP is 998877');
    assert.equal(res.success, true);
    assert.equal(res.status, 'PENDING');

    const [claimAlpha, claimBeta] = await Promise.all([
      claimPendingJobsForDevice('phone-alpha'),
      claimPendingJobsForDevice('phone-beta')
    ]);

    assert.equal(claimAlpha.length + claimBeta.length, 1, 'Exactly one phone must claim a queued PENDING job');

    // Follow-up poll from both must return empty
    const [againAlpha, againBeta] = await Promise.all([
      claimPendingJobsForDevice('phone-alpha'),
      claimPendingJobsForDevice('phone-beta')
    ]);
    assert.equal(againAlpha.length, 0);
    assert.equal(againBeta.length, 0);
  });

  it('falls back to another connected phone when a randomly picked socket is not OPEN', async () => {
    const sentLog = [];
    activeSockets.set('phone-stale', makeMockSocket(sentLog, 'phone-stale', 3 /* CLOSED */));
    activeSockets.set('phone-healthy', makeMockSocket(sentLog, 'phone-healthy', 1 /* OPEN */));

    const res = await queueSmsJob('+919876543210', 'Your OTP is 554433');
    assert.equal(res.success, true);
    assert.equal(res.status, 'DISPATCHED');
    assert.equal(res.deviceId, 'phone-healthy');
    assert.equal(sentLog.length, 1);
    assert.equal(sentLog[0].deviceId, 'phone-healthy');
  });
});
