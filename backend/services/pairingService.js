/**
 * @file services/pairingService.js
 * @description Manages short-lived single-use QR pairing tokens, LAN IP detection,
 * terminal ASCII QR startup display, and mDNS (_breachshield._tcp) advertisement.
 */

const os = require('os');
const crypto = require('crypto');
const QRCode = require('qrcode');

const CODE_ALPHABET = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
const DEFAULT_TTL_MS = 5 * 60 * 1000;

const activePairingCodes = new Map();
let bonjourInstance = null;
let publishedService = null;

function isVirtualInterfaceName(name = '') {
  return /(vethernet|wsl|hyper-v|virtual|vmware|vbox|docker|loopback|tailscale|hamachi|tun|tap)/i.test(name);
}

/**
 * Picks the most likely LAN IPv4 address reachable from a phone on the same Wi-Fi/subnet.
 */
function getPrimaryLanIpv4() {
  const override = (process.env.PUBLIC_SERVER_URL || process.env.LAN_HOST || '').trim();
  if (override) {
    return override.replace(/^https?:\/\//i, '').replace(/[:/].*$/, '');
  }

  const nets = os.networkInterfaces();
  const candidates = [];

  for (const [ifName, entries] of Object.entries(nets)) {
    if (!entries) continue;
    for (const info of entries) {
      if (info.family !== 'IPv4' || info.internal) continue;
      let score = 0;
      if (!isVirtualInterfaceName(ifName)) score += 50;
      if (/(wi-?fi|wlan|en0|eth)/i.test(ifName)) score += 30;
      if (info.address.startsWith('192.168.')) score += 20;
      else if (info.address.startsWith('10.')) score += 15;
      else if (/^172\.(1[6-9]|2\d|3[01])\./.test(info.address)) score += 10;
      candidates.push({ address: info.address, score });
    }
  }

  candidates.sort((a, b) => b.score - a.score);
  return candidates[0]?.address || '127.0.0.1';
}

function getDefaultServerUrl(port = Number(process.env.PORT || 5000)) {
  const explicit = (process.env.PUBLIC_SERVER_URL || '').trim().replace(/\/+$/, '');
  if (explicit) return explicit;
  const host = getPrimaryLanIpv4();
  return `http://${host}:${port}`;
}

function pruneExpiredCodes(now = Date.now()) {
  for (const [code, entry] of activePairingCodes.entries()) {
    if (entry.expiresAt <= now) {
      activePairingCodes.delete(code);
    }
  }
}

function generateRawCode(length = 8) {
  let out = '';
  for (let i = 0; i < length; i++) {
    out += CODE_ALPHABET[crypto.randomInt(0, CODE_ALPHABET.length)];
  }
  return `${out.slice(0, 4)}-${out.slice(4)}`;
}

function createPairingSession(serverUrl, ttlMs = DEFAULT_TTL_MS) {
  const now = Date.now();
  pruneExpiredCodes(now);

  const normalizedUrl = String(serverUrl || getDefaultServerUrl()).trim().replace(/\/+$/, '');
  const code = generateRawCode(8);
  const expiresAt = now + ttlMs;

  activePairingCodes.set(code, {
    serverUrl: normalizedUrl,
    createdAt: now,
    expiresAt
  });

  const pairUri = `breachshield://pair?url=${encodeURIComponent(normalizedUrl)}&code=${encodeURIComponent(code)}&exp=${expiresAt}`;
  return { code, serverUrl: normalizedUrl, expiresAt, pairUri };
}

function consumePairingCode(rawCode) {
  const now = Date.now();
  pruneExpiredCodes(now);

  const clean = String(rawCode || '').trim().toUpperCase();
  const normalized = clean.includes('-') || clean.length !== 8
    ? clean
    : `${clean.slice(0, 4)}-${clean.slice(4)}`;

  const entry = activePairingCodes.get(normalized);
  if (!entry) {
    return { valid: false, reason: 'Invalid or already used pairing code.' };
  }
  activePairingCodes.delete(normalized);
  if (entry.expiresAt <= now) {
    return { valid: false, reason: 'Pairing code expired. Generate a fresh QR from the server.' };
  }
  return { valid: true, ...entry, code: normalized };
}

async function generatePairingQrData(serverUrl) {
  const session = createPairingSession(serverUrl);
  const [svg, dataUrl, terminal] = await Promise.all([
    QRCode.toString(session.pairUri, { type: 'svg', margin: 1 }),
    QRCode.toDataURL(session.pairUri, { margin: 2, width: 320 }),
    QRCode.toString(session.pairUri, { type: 'terminal', small: true })
  ]);
  return { ...session, svg, dataUrl, terminal };
}

async function printStartupPairingBanner(port) {
  try {
    const serverUrl = getDefaultServerUrl(port);
    const qr = await generatePairingQrData(serverUrl);
    const mins = Math.round((qr.expiresAt - Date.now()) / 60000);
    console.log('\n================================================================');
    console.log('  ANDROID GATEWAY QR PAIRING (Scan in BreachShield App)');
    console.log(`  Server URL   : ${qr.serverUrl}`);
    console.log(`  Pairing Code : ${qr.code} (single-use, expires in ${mins} min)`);
    console.log('================================================================');
    console.log(qr.terminal);
    console.log('================================================================\n');
    return qr;
  } catch (err) {
    console.warn('[PAIRING] Could not render startup QR:', err.message || err);
    return null;
  }
}

function startMdnsBroadcast(port) {
  if (process.env.NODE_ENV === 'test' || process.env.DISABLE_MDNS === 'true') {
    return;
  }
  try {
    const { Bonjour } = require('bonjour-service');
    stopMdnsBroadcast();
    bonjourInstance = new Bonjour();
    publishedService = bonjourInstance.publish({
      name: `BreachShield-${os.hostname()}`,
      type: 'breachshield',
      port: Number(port),
      txt: {
        api: '/api',
        ws: '/ws/gateway',
        v: '2'
      }
    });
    console.log(`[mDNS] Broadcasting _breachshield._tcp on port ${port} for Wi-Fi auto-discovery`);
  } catch (err) {
    console.warn('[mDNS] Could not start Bonjour broadcast:', err.message || err);
  }
}

function stopMdnsBroadcast() {
  try {
    if (publishedService && typeof publishedService.stop === 'function') {
      publishedService.stop();
    }
    if (bonjourInstance && typeof bonjourInstance.destroy === 'function') {
      bonjourInstance.destroy();
    }
  } catch (_) {
    // Ignore cleanup errors during shutdown
  } finally {
    publishedService = null;
    bonjourInstance = null;
  }
}

module.exports = {
  getPrimaryLanIpv4,
  getDefaultServerUrl,
  createPairingSession,
  consumePairingCode,
  generatePairingQrData,
  printStartupPairingBanner,
  startMdnsBroadcast,
  stopMdnsBroadcast,
  activePairingCodes
};
