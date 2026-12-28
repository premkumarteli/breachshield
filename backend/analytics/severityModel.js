/**
 * Severity model runtime (severity-v1).
 *
 * Additive, non-negative ridge model trained by scraper/ai/severity_train.py on 250 rated
 * breaches. Every extra sensitive data class can only RAISE the score. A guardrail floors any
 * breach that contains a high-impact class (government ID, bank/card data, health ...) at HIGH.
 * Pure function, no network or Python needed at runtime.
 */
const model = require('./severityModel.json');

const W = model.weights;
const CRITICAL = new Set(model.critical_classes);

// Names used by the live sources / local store -> catalog class names the model was trained on.
const ALIASES = {
  EMAIL: 'Email addresses', EMAILS: 'Email addresses', EMAIL_ADDRESS: 'Email addresses', EMAIL_ADDRESSES: 'Email addresses',
  PHONE: 'Phone numbers', PHONES: 'Phone numbers', PHONE_NUMBER: 'Phone numbers', PHONE_NUMBERS: 'Phone numbers', MOBILE: 'Phone numbers',
  PASSWORD: 'Passwords', PASSWORDS: 'Passwords', PASSWORD_HASH: 'Passwords', PASSWORD_HASHES: 'Passwords', CREDENTIALS: 'Passwords',
  NATIONAL_ID: 'Government issued IDs', GOVERNMENT_ID: 'Government issued IDs', GOVERNMENT_ISSUED_IDS: 'Government issued IDs', AADHAAR: 'Government issued IDs', DOCUMENT: 'Government issued IDs',
  PASSPORT: 'Passport numbers', PASSPORT_NUMBERS: 'Passport numbers',
  PHYSICAL_ADDRESS: 'Physical addresses', PHYSICAL_ADDRESSES: 'Physical addresses', ADDRESS: 'Physical addresses',
  IDENTITY: 'Names', NAME: 'Names', NAMES: 'Names',
  DOB: 'Dates of birth', DATE_OF_BIRTH: 'Dates of birth', DATES_OF_BIRTH: 'Dates of birth',
  CREDIT_CARD: 'Credit cards', CREDIT_CARDS: 'Credit cards', CARD: 'Credit cards',
  BANK_ACCOUNT: 'Bank account numbers', BANK_ACCOUNTS: 'Bank account numbers', BANK_ACCOUNT_NUMBERS: 'Bank account numbers',
  IP: 'IP addresses', IP_ADDRESS: 'IP addresses', IP_ADDRESSES: 'IP addresses',
  USERNAME: 'Usernames', USERNAMES: 'Usernames',
};

const CANONICAL = new Map();
for (const k of [...Object.keys(W), ...model.critical_classes]) CANONICAL.set(k.toLowerCase(), k);

function canonicalize(raw) {
  const s = String(raw || '').trim();
  if (!s) return null;
  const key = s.toUpperCase().replace(/[\s-]+/g, '_');
  if (ALIASES[key]) return ALIASES[key];
  return CANONICAL.get(s.toLowerCase()) || CANONICAL.get(s.toLowerCase().replace(/_/g, ' ')) || null;
}

const PW_FEATURES = ['plaintext', 'unsalted_fast', 'weak_salted', 'strong', 'unknown_hash'];

function levelFromExpected(e) {
  if (e >= model.level_cutoffs_expected.CRITICAL) return 'CRITICAL';
  if (e >= model.level_cutoffs_expected.HIGH) return 'HIGH';
  if (e >= model.level_cutoffs_expected.MEDIUM) return 'MEDIUM';
  return 'LOW';
}

// Piecewise-linear so the 0-100 score always agrees with the level band:
// LOW 0-24, MEDIUM 25-49, HIGH 50-74, CRITICAL 75-100.
function scoreFromExpected(e) {
  const c = model.level_cutoffs_expected; // MEDIUM 1.5, HIGH 2.5, CRITICAL 3.5
  const seg = (x, lo, hi, a, b) => a + ((x - lo) / (hi - lo)) * (b - a);
  let s;
  if (e < c.MEDIUM) s = seg(e, 1, c.MEDIUM, 0, 24.49);
  else if (e < c.HIGH) s = seg(e, c.MEDIUM, c.HIGH, 24.5, 49.49);
  else if (e < c.CRITICAL) s = seg(e, c.HIGH, c.CRITICAL, 49.5, 74.49);
  else s = seg(e, c.CRITICAL, 4, 74.5, 100);
  return Math.max(0, Math.min(100, Math.round(s)));
}

/**
 * @param {string[]} classes  data classes (catalog names or live aliases)
 * @param {{pwStorage?: string, isSensitive?: boolean}} [opts]  password storage if known
 */
function scoreDataClasses(classes = [], opts = {}) {
  const known = [...new Set((classes || []).map(canonicalize).filter(Boolean))];
  const unknown = [...new Set((classes || []).filter((c) => !canonicalize(c)))];
  let e = model.intercept;
  const contributions = [];
  const hasPw = known.includes('Passwords');
  const pwKey = hasPw ? 'pw_' + (PW_FEATURES.includes(opts.pwStorage) ? opts.pwStorage : 'unknown_hash') : null;

  for (const c of known) {
    const w = W[c] || 0;
    if (w > 0) { e += w; contributions.push({ factor: c, weight: w }); }
  }
  if (pwKey && W[pwKey]) { e += W[pwKey]; contributions.push({ factor: `Password storage: ${pwKey.slice(3).replace(/_/g, ' ')}`, weight: W[pwKey] }); }
  if (opts.isSensitive && W.IsSensitive) { e += W.IsSensitive; contributions.push({ factor: 'Sensitive-context service', weight: W.IsSensitive }); }

  const guardrail = known.some((c) => CRITICAL.has(c));
  if (guardrail && e < model.critical_floor) e = model.critical_floor;

  const expected = Math.min(4, Math.max(1, e));
  const score = scoreFromExpected(expected);
  contributions.sort((a, b) => b.weight - a.weight);
  return {
    model: model.version,
    expected: Math.round(expected * 1000) / 1000,
    score,
    level: levelFromExpected(expected),
    guardrailApplied: guardrail,
    contributions: contributions.map((c) => ({ factor: c.factor, points: Math.round((c.weight / 3) * 100) })), // relative weight, 100 = one full severity level x3
    knownClasses: known,
    unknownClasses: unknown,
  };
}

module.exports = { scoreDataClasses, canonicalize, levelFromExpected, model };
