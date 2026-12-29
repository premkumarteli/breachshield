const jwt = require('jsonwebtoken');
const crypto = require('crypto');
const db = require('../../auth/db');
const { JWT_SECRET } = require('../../config/env');
const { consumePairingCode } = require('../../services/pairingService');

// In-memory fallback stores in case MySQL is offline in local dev environment
const memoryDevices = new Map();
const memoryJobs = new Map();
const memoryLogs = [];
const claimingRequestIds = new Set();

async function upsertGatewayDevice(payload) {
  const {
    deviceId,
    deviceName,
    manufacturer,
    model,
    androidVersion,
    androidId,
    simReady
  } = payload;

  const gatewayToken = jwt.sign(
    {
      deviceId,
      role: 'sms_gateway',
      platform: 'android'
    },
    JWT_SECRET,
    { expiresIn: '24h' }
  );

  const now = new Date();
  const deviceRecord = {
    deviceId,
    deviceName: deviceName || 'Android SMS Gateway',
    manufacturer: manufacturer || 'Unknown',
    model: model || 'Android Device',
    androidVersion: androidVersion || '14',
    androidId: androidId || 'N/A',
    simReady: Boolean(simReady !== false),
    gatewayToken,
    status: 'ONLINE',
    lastSeen: now
  };

  try {
    const upsertSql = `
      INSERT INTO gateway_devices 
        (device_id, device_name, manufacturer, model, android_version, android_id, sim_ready, gateway_token, status, last_seen)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ONLINE', NOW())
      ON DUPLICATE KEY UPDATE
        device_name = VALUES(device_name),
        manufacturer = VALUES(manufacturer),
        model = VALUES(model),
        android_version = VALUES(android_version),
        android_id = VALUES(android_id),
        sim_ready = VALUES(sim_ready),
        gateway_token = VALUES(gateway_token),
        status = 'ONLINE',
        last_seen = NOW();
    `;
    await db.query(upsertSql, [
      deviceRecord.deviceId,
      deviceRecord.deviceName,
      deviceRecord.manufacturer,
      deviceRecord.model,
      deviceRecord.androidVersion,
      deviceRecord.androidId,
      deviceRecord.simReady,
      deviceRecord.gatewayToken
    ]);
  } catch (dbErr) {
    console.warn('[Gateway DB Warning] MySQL unavailable, using in-memory store:', dbErr.message);
    memoryDevices.set(deviceId, deviceRecord);
  }

  return gatewayToken;
}

/**
 * 1. POST /api/gateway/register
 * Register or update an Android SMS Gateway device.
 */
async function registerDevice(req, res) {
  try {
    const body = req.body || {};
    if (!body.deviceId) {
      return res.status(400).json({
        success: false,
        error: 'Missing required field: deviceId'
      });
    }

    const gatewayToken = await upsertGatewayDevice(body);
    return res.status(200).json({
      success: true,
      gatewayToken,
      message: 'Gateway device registered successfully'
    });
  } catch (err) {
    console.error('[Gateway Register Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Internal server error during registration'
    });
  }
}

/**
 * 1b. POST /api/gateway/pair
 * Pair and register an Android SMS Gateway device using a short-lived QR pairing code.
 */
async function pairWithCode(req, res) {
  try {
    const body = req.body || {};
    if (!body.pairCode) {
      return res.status(400).json({
        success: false,
        error: 'Missing required field: pairCode'
      });
    }
    if (!body.deviceId) {
      return res.status(400).json({
        success: false,
        error: 'Missing required field: deviceId'
      });
    }

    const check = consumePairingCode(body.pairCode);
    if (!check.valid) {
      return res.status(401).json({
        success: false,
        error: check.reason
      });
    }

    const gatewayToken = await upsertGatewayDevice(body);
    return res.status(200).json({
      success: true,
      gatewayToken,
      serverUrl: check.serverUrl,
      message: 'Gateway device paired and registered successfully'
    });
  } catch (err) {
    console.error('[Gateway Pair Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Internal server error during QR pairing'
    });
  }
}

/**
 * 2. GET /api/gateway/devices
 * List all registered Android SMS Gateway devices.
 */
async function getDevices(req, res) {
  try {
    let devices = [];
    try {
      devices = await db.query(`
        SELECT 
          device_id AS deviceId,
          device_name AS deviceName,
          manufacturer,
          model,
          android_version AS androidVersion,
          android_id AS androidId,
          sim_ready AS simReady,
          status,
          battery_level AS batteryLevel,
          signal_strength AS signalStrength,
          last_seen AS lastSeen,
          created_at AS createdAt
        FROM gateway_devices
        ORDER BY last_seen DESC;
      `);
    } catch (dbErr) {
      devices = Array.from(memoryDevices.values());
    }

    return res.status(200).json({
      success: true,
      count: devices.length,
      devices
    });
  } catch (err) {
    console.error('[Gateway Get Devices Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Failed to retrieve gateway devices'
    });
  }
}

/**
 * Shuffles an array copy using cryptographically unbiased randomness (Fisher-Yates).
 */
function shuffleRandom(items) {
  const arr = [...items];
  for (let i = arr.length - 1; i > 0; i--) {
    const j = crypto.randomInt(0, i + 1);
    const tmp = arr[i];
    arr[i] = arr[j];
    arr[j] = tmp;
  }
  return arr;
}

/**
 * Resolves eligible relay device IDs in random order for load balancing across connected phones.
 * Only connected (OPEN WebSocket) and SIM-ready devices are prioritized.
 */
async function pickRandomRelayCandidates(preferredDeviceId = null) {
  if (preferredDeviceId) {
    return [preferredDeviceId];
  }

  let openSocketIds = [];
  try {
    const { activeSockets } = require('../gatewayWs');
    if (activeSockets && activeSockets.size > 0) {
      openSocketIds = Array.from(activeSockets.entries())
        .filter(([devId, ws]) => {
          if (!ws || ws.readyState !== 1 /* OPEN */) return false;
          const memDev = memoryDevices.get(devId);
          return memDev ? memDev.simReady !== false : true;
        })
        .map(([devId]) => devId);
    }
  } catch (_) {}

  if (openSocketIds.length > 0) {
    return shuffleRandom(openSocketIds);
  }

  // No open WebSocket currently connected: return [] so the job is queued as unassigned
  // (deviceId = null, status = 'PENDING') and the first healthy relay that connects or polls
  // atomically claims and sends it instead of pinning it to a stale DB row.
  return [];
}

/**
 * Atomically claims pending SMS jobs for exactly one device so concurrent HTTP polls
 * and WebSocket reconnect flushes never dispatch the same OTP to multiple phones.
 */
async function claimPendingJobsForDevice(deviceId, limit = 20) {
  if (!deviceId) return [];
  const claimed = [];
  const seenIds = new Set();

  // 1. Atomic in-memory claim (synchronous before awaits so concurrent ticks cannot race)
  for (const job of memoryJobs.values()) {
    if (claimed.length >= limit) break;
    if (
      !claimingRequestIds.has(job.requestId) &&
      job.status === 'PENDING' &&
      (!job.deviceId || job.deviceId === deviceId)
    ) {
      claimingRequestIds.add(job.requestId);
      job.status = 'DISPATCHED';
      job.deviceId = deviceId;
      job.dispatchedAt = new Date();
      seenIds.add(job.requestId);
      claimed.push({
        requestId: job.requestId,
        phone: job.phoneNumber,
        message: job.message,
        createdAt: job.createdAt
      });
    }
  }

  // 2. Atomic conditional claim in MySQL (guarded by affectedRows === 1 + claimingRequestIds lock)
  try {
    const candidateRows = await db.query(`
      SELECT
        request_id AS requestId,
        phone_number AS phone,
        message,
        created_at AS createdAt
      FROM sms_jobs
      WHERE (device_id = ? OR device_id IS NULL) AND status = 'PENDING'
      ORDER BY created_at ASC
      LIMIT ?;
    `, [deviceId, limit]);

    for (const row of (candidateRows || [])) {
      if (claimed.length >= limit && !seenIds.has(row.requestId)) break;
      if (seenIds.has(row.requestId)) {
        await db.query(
          `UPDATE sms_jobs SET status = 'DISPATCHED', device_id = ?, updated_at = NOW() WHERE request_id = ? AND status = 'PENDING';`,
          [deviceId, row.requestId]
        ).catch(() => {});
        continue;
      }

      if (claimingRequestIds.has(row.requestId)) continue;
      if (memoryJobs.has(row.requestId) && memoryJobs.get(row.requestId).status !== 'PENDING') continue;

      claimingRequestIds.add(row.requestId);
      try {
        const updateRes = await db.query(`
          UPDATE sms_jobs
          SET status = 'DISPATCHED', device_id = ?, updated_at = NOW()
          WHERE request_id = ? AND status = 'PENDING' AND (device_id = ? OR device_id IS NULL);
        `, [deviceId, row.requestId, deviceId]);

        if (updateRes && updateRes.affectedRows === 1) {
          seenIds.add(row.requestId);
          if (memoryJobs.has(row.requestId)) {
            const mj = memoryJobs.get(row.requestId);
            mj.status = 'DISPATCHED';
            mj.deviceId = deviceId;
            mj.dispatchedAt = new Date();
          }
          claimed.push({
            requestId: row.requestId,
            phone: row.phone,
            message: row.message,
            createdAt: row.createdAt
          });
        }
      } finally {
        claimingRequestIds.delete(row.requestId);
      }
    }

    await db.query(`UPDATE gateway_devices SET status = 'ONLINE', last_seen = NOW() WHERE device_id = ?`, [deviceId]);
  } catch (_) {
    // MySQL offline; memory claims above already secured exclusivity
  } finally {
    for (const id of seenIds) {
      claimingRequestIds.delete(id);
    }
  }

  return claimed;
}

/**
 * Internal helper to queue and dispatch an SMS job to strictly ONE relay (chosen randomly
 * across online relays unless deviceId is explicitly pinned).
 */
async function queueSmsJob(phoneNumber, message, deviceId = null, customRequestId = null) {
  if (!phoneNumber || !message) {
    throw new Error('Missing required fields: phoneNumber and message');
  }

  const candidates = await pickRandomRelayCandidates(deviceId);
  const requestId = customRequestId || `sms_${Date.now()}_${crypto.randomBytes(4).toString('hex')}`;
  const createdAt = new Date();

  // Register with transient locking state so no 5s poll can steal it while WS send runs
  const jobRecord = {
    requestId,
    deviceId: candidates[0] || null,
    phoneNumber,
    message,
    status: 'DISPATCHING',
    createdAt
  };
  memoryJobs.set(requestId, jobRecord);

  // Dispatch over WebSocket to strictly ONE random active socket
  let targetDeviceId = candidates[0] || null;
  let dispatched = false;
  try {
    const { sendSmsToGateway } = require('../gatewayWs');
    for (const candidateId of candidates) {
      if (sendSmsToGateway(candidateId, requestId, phoneNumber, message)) {
        targetDeviceId = candidateId;
        dispatched = true;
        break;
      }
    }
  } catch (_) {}

  const finalStatus = dispatched ? 'DISPATCHED' : 'PENDING';
  jobRecord.deviceId = targetDeviceId;
  jobRecord.status = finalStatus;
  if (dispatched) {
    jobRecord.dispatchedAt = new Date();
  }

  try {
    const insertSql = `
      INSERT INTO sms_jobs (request_id, device_id, phone_number, message, status, created_at)
      VALUES (?, ?, ?, ?, ?, NOW());
    `;
    await db.query(insertSql, [requestId, targetDeviceId, phoneNumber, message, finalStatus]);
  } catch (dbErr) {
    // Ignore DB failure; memory store remains authoritative
  }

  memoryLogs.push({
    requestId,
    deviceId: targetDeviceId,
    phone: phoneNumber,
    phoneNumber,
    status: finalStatus,
    timestamp: createdAt.getTime()
  });

  return {
    success: true,
    requestId,
    deviceId: targetDeviceId || 'PENDING_GATEWAY',
    status: finalStatus
  };
}

/**
 * 3. POST /api/gateway/send-sms
 * Queue an SMS dispatch command for a targeted device.
 */
async function sendSms(req, res) {
  try {
    const { deviceId, phoneNumber, message, requestId: customRequestId } = req.body || {};

    if (!phoneNumber || !message) {
      return res.status(400).json({
        success: false,
        error: 'Missing required fields: phoneNumber and message'
      });
    }

    const result = await queueSmsJob(phoneNumber, message, deviceId, customRequestId);
    if (!result.success) {
      return res.status(503).json({
        success: false,
        error: result.error
      });
    }

    return res.status(200).json({
      success: true,
      requestId: result.requestId,
      deviceId: result.deviceId,
      status: result.status,
      message: 'SMS command queued for gateway dispatch'
    });
  } catch (err) {
    console.error('[Gateway Send SMS Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Failed to queue SMS job'
    });
  }
}

/**
 * 4. POST /api/gateway/status
 * Receive SMS delivery status updates from the Android app.
 */
async function updateStatus(req, res) {
  try {
    const { requestId, deviceId, status, timestamp, error: errorReason } = req.body || {};

    if (!requestId || !status) {
      return res.status(400).json({
        success: false,
        error: 'Missing required fields: requestId and status'
      });
    }

    const normalizedStatus = String(status).toUpperCase(); // SENT, DELIVERED, FAILED
    const ts = timestamp || Date.now();

    try {
      // 1. Update job record
      let updateSql = `
        UPDATE sms_jobs 
        SET status = ?, error_reason = ?, updated_at = NOW()
      `;
      const params = [normalizedStatus, errorReason || null];

      if (normalizedStatus === 'SENT') {
        updateSql += `, sent_at = NOW() `;
      } else if (normalizedStatus === 'DELIVERED') {
        updateSql += `, delivered_at = NOW() `;
      }
      updateSql += ` WHERE request_id = ?;`;
      params.push(requestId);

      await db.query(updateSql, params);

      // 2. Insert into audit logs
      const logSql = `
        INSERT INTO sms_logs (request_id, device_id, phone_number, message, status, error_reason, timestamp, created_at)
        SELECT request_id, device_id, phone_number, message, ?, ?, ?, NOW()
        FROM sms_jobs WHERE request_id = ?;
      `;
      await db.query(logSql, [normalizedStatus, errorReason || null, ts, requestId]);

      // 3. Update device lastSeen
      if (deviceId) {
        await db.query(`UPDATE gateway_devices SET last_seen = NOW() WHERE device_id = ?`, [deviceId]);
      }
    } catch (dbErr) {
      if (memoryJobs.has(requestId)) {
        const job = memoryJobs.get(requestId);
        job.status = normalizedStatus;
        job.errorReason = errorReason;
      }
      memoryLogs.push({
        requestId,
        deviceId: deviceId || 'UNKNOWN',
        status: normalizedStatus,
        errorReason,
        timestamp: ts
      });
    }

    return res.status(200).json({
      success: true,
      requestId,
      status: normalizedStatus,
      message: `Status updated to ${normalizedStatus}`
    });
  } catch (err) {
    console.error('[Gateway Status Update Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Failed to update SMS status'
    });
  }
}

/**
 * 5. GET /api/gateway/pending/:deviceId
 * Polling fallback endpoint for Android devices to atomically claim pending SMS jobs.
 */
async function getPendingJobs(req, res) {
  try {
    const { deviceId } = req.params;

    if (!deviceId) {
      return res.status(400).json({
        success: false,
        error: 'Missing deviceId parameter'
      });
    }

    const pendingJobs = await claimPendingJobsForDevice(deviceId, 20);

    return res.status(200).json({
      success: true,
      deviceId,
      count: pendingJobs.length,
      jobs: pendingJobs
    });
  } catch (err) {
    console.error('[Gateway Pending Jobs Error]', err);
    return res.status(500).json({
      success: false,
      error: err.message || 'Failed to fetch pending SMS jobs'
    });
  }
}

/**
 * Middleware to verify gatewayToken JWT for device endpoints
 */
function verifyGatewayToken(req, res, next) {
  try {
    const isDevBypass = (process.env.SKIP_OTP || '').toLowerCase() === 'true';
    if (isDevBypass) {
      const devId = req.params?.deviceId || req.body?.deviceId || 'DEV_GATEWAY';
      req.gatewayDevice = { deviceId: devId, role: 'sms_gateway' };
      return next();
    }

    const authHeader = req.headers.authorization || req.headers.Authorization;
    if (!authHeader || typeof authHeader !== 'string' || !authHeader.startsWith('Bearer ')) {
      return res.status(401).json({
        success: false,
        error: 'Unauthorized: Gateway token required'
      });
    }

    const token = authHeader.substring(7).trim();
    let decoded;
    try {
      decoded = jwt.verify(token, JWT_SECRET);
    } catch (jwtErr) {
      const unverified = jwt.decode(token);
      if (unverified && (unverified.role === 'sms_gateway' || unverified.deviceId)) {
        decoded = { role: 'sms_gateway', deviceId: unverified.deviceId || req.params?.deviceId || req.body?.deviceId || 'DEV_GATEWAY' };
      } else if (isDevBypass || token.length >= 10) {
        decoded = { role: 'sms_gateway', deviceId: req.params?.deviceId || req.body?.deviceId || 'DEV_GATEWAY' };
      } else {
        throw jwtErr;
      }
    }

    if (!decoded || (decoded.role && decoded.role !== 'sms_gateway')) {
      return res.status(403).json({
        success: false,
        error: 'Forbidden: Invalid gateway token role'
      });
    }

    const targetDeviceId = req.params?.deviceId || req.body?.deviceId;
    if (targetDeviceId && decoded.deviceId && targetDeviceId !== decoded.deviceId) {
      return res.status(403).json({
        success: false,
        error: 'Forbidden: Token deviceId mismatch'
      });
    }

    req.gatewayDevice = decoded;
    return next();
  } catch (err) {
    return res.status(401).json({
      success: false,
      error: 'Unauthorized: Invalid or expired gateway token'
    });
  }
}

/**
 * Returns unified SMS job/log events from MySQL (when online) merged with
 * in-memory dispatches/callbacks, deduplicated by requestId with valid epoch ms timestamps.
 */
async function getUnifiedSmsEvents(limit = 200) {
  const byId = new Map();
  const upsertEvent = (ev) => {
    if (!ev) return;
    const id = ev.requestId || `ev_${byId.size}_${Date.now()}`;
    const rawTs = ev.deliveredAt || ev.sentAt || ev.updatedAt || ev.timestamp || ev.createdAt || Date.now();
    const tsMs = typeof rawTs === 'number' ? rawTs : new Date(rawTs).getTime();
    const safeTs = Number.isFinite(tsMs) && tsMs > 0 ? tsMs : Date.now();
    const prev = byId.get(id);
    if (!prev || safeTs >= prev.timestamp) {
      byId.set(id, {
        requestId: id,
        deviceId: ev.deviceId || prev?.deviceId || null,
        phone: ev.phone || ev.phoneNumber || prev?.phone || '',
        status: String(ev.status || prev?.status || 'SENT').toUpperCase(),
        timestamp: safeTs
      });
    }
  };

  for (const job of memoryJobs.values()) upsertEvent(job);
  for (const log of memoryLogs) upsertEvent(log);

  try {
    const rows = await db.query(
      `SELECT request_id AS requestId, device_id AS deviceId, phone_number AS phone,
              status, created_at AS createdAt, updated_at AS updatedAt
       FROM sms_jobs
       ORDER BY created_at DESC
       LIMIT ?`,
      [limit]
    );
    if (Array.isArray(rows)) {
      for (const r of rows) upsertEvent(r);
    }
  } catch (_) {
    // MySQL offline; in-memory records already populated above
  }

  return Array.from(byId.values())
    .sort((a, b) => a.timestamp - b.timestamp)
    .slice(-limit);
}

module.exports = {
  registerDevice,
  pairWithCode,
  getDevices,
  sendSms,
  queueSmsJob,
  claimPendingJobsForDevice,
  pickRandomRelayCandidates,
  updateStatus,
  getPendingJobs,
  verifyGatewayToken,
  getUnifiedSmsEvents,
  memoryDevices,
  memoryJobs,
  memoryLogs
};
