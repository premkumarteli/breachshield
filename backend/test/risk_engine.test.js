const { describe, it } = require('node:test');
const assert = require('node:assert/strict');
const { analyzeExposure } = require('../analytics/riskEngine');

describe('Risk Engine - Cross-Record Entity Correlation', () => {
  it('8.1: reports zero correlation when a single record is present', () => {
    const result = analyzeExposure('Password: secret123\ndocument number: AADHAAR-1234-5678', 'victim@example.com');
    assert.equal(result.entities.correlatedRecordPairs, 0);
    assert.equal(result.factors.correlation_score, 0);
    assert.ok(!result.breakdown.some(f => f.factor === 'Cross-Record Entity Correlation'));
  });

  it('8.2: detects shared identity fields across two records and adds correlation points', () => {
    const text = [
      '**💾 Canva**',
      'email: victim@example.com',
      'password: abc123',
      '',
      '**💾 Dominos**',
      'email: victim@example.com',
      'password: xyz789'
    ].join('\n');

    const result = analyzeExposure(text, 'victim@example.com');
    assert.equal(result.entities.correlatedRecordPairs, 1);
    assert.equal(result.entities.totalRecordPairs, 1);
    assert.ok(result.entities.sharedFieldTypes.includes('email'));
    assert.equal(result.factors.correlation_score, 1);

    // severity-v1: correlation is reported as evidence but is not an input to the score
    assert.ok(!result.breakdown.some(f => f.factor === 'Cross-Record Entity Correlation'));
    assert.equal(result.mlRisk.scoringMode, 'SEVERITY_MODEL_V1');
  });

  it('8.3: distinguishes independent (non-sharing) records from correlated ones', () => {
    const text = [
      '**💾 Canva**',
      'email: alice@example.com',
      'password: abc123',
      '',
      '**💾 Dominos**',
      'email: bob@example.com',
      'password: xyz789'
    ].join('\n');

    const result = analyzeExposure(text, 'alice@example.com');
    assert.equal(result.entities.correlatedRecordPairs, 0);
    assert.equal(result.factors.correlation_score, 0);
    assert.ok(!result.breakdown.some(f => f.factor === 'Cross-Record Entity Correlation'));
  });

  it('8.4: clean / no-results response keeps consistent correlation shape', () => {
    const result = analyzeExposure('No results found for target query.', 'victim@example.com');
    assert.equal(result.entities.correlatedRecordPairs, 0);
    assert.equal(result.entities.totalRecordPairs, 0);
    assert.deepEqual(result.entities.sharedFieldTypes, []);
    assert.equal(result.factors.correlation_score, 0);
    assert.equal(result.mlRisk.scoringMode, 'CLEAN_NO_BREACH');
  });

  it('8.5: reports the ML ensemble score for reference but scores from the severity model', () => {
    const text = 'Email: victim@example.com\nPassword: secret123\nPhone: +919876543210';
    const aiAnalysis = {
      ml_risk_score: 88.5,
      ml_severity: 'CRITICAL',
      max_phishing_probability: 0.12,
      models_used: ['XGBoost-HIBP-Severity', 'Text-CNN'],
      xgboost_analysis: { success: true, severity: 'CRITICAL', ml_severity_score: 91.0 },
    };
    const result = analyzeExposure(text, 'victim@example.com', aiAnalysis);
    assert.equal(result.mlRisk.scoringMode, 'SEVERITY_MODEL_V1');
    assert.equal(result.mlRisk.mlScore, 88.5);
    const withoutMl = analyzeExposure(text, 'victim@example.com');
    assert.equal(result.score, withoutMl.score, 'ml_risk_score must not change the score');
    assert.ok(result.score >= 25, 'plaintext password + phone is at least MEDIUM');
  });

  it('8.6: scores k-Anonymity PUBLIC BREACH CATALOG MATCH from its Exposed Categories', () => {
    const text = [
      '[PUBLIC BREACH CATALOG MATCH]',
      'Sources: RegistryTestBreach',
      'Discovered Year: 2025',
      'Exposed Categories: EMAIL, PASSWORD_HASH'
    ].join('\n');
    const aiAnalysis = {
      ml_risk_score: 68.0,
      ml_severity: 'HIGH',
      max_phishing_probability: 0.0,
      models_used: ['XGBoost-HIBP-Severity', 'Text-CNN'],
      xgboost_analysis: { success: true, severity: 'HIGH', ml_severity_score: 72.0 },
    };
    const result = analyzeExposure(text, 'kanon@example.com', aiAnalysis);
    assert.equal(result.mlRisk.scoringMode, 'SEVERITY_MODEL_V1');
    assert.ok(result.score >= 25, 'catalog password exposure is at least MEDIUM');
    assert.ok(result.breakdown.some(f => f.factor.includes('Passwords')));
  });
});

describe('Severity model v1 - regression and monotonicity', () => {
  const cat = (cls) => `[PUBLIC BREACH CATALOG MATCH]\nExposed Categories: ${cls}\n`;
  it('9.1: an email-only breach is not scored as a physical-address leak (EMAIL_ADDRESSES substring bug)', () => {
    const r = analyzeExposure(cat('EMAIL_ADDRESSES'), 'a@b.com');
    assert.equal(r.riskLevel, 'LOW');
    assert.ok(!r.breakdown.some(f => /address/i.test(f.factor)));
  });
  it('9.2: harmless text containing "address book" does not add exposure', () => {
    const r = analyzeExposure(cat('EMAIL') + 'Please update your address book', 'a@b.com');
    assert.equal(r.riskLevel, 'LOW');
  });
  it('9.3: adding a sensitive class never lowers the score (monotone)', () => {
    const base = analyzeExposure(cat('EMAIL'), 'a@b.com').score;
    for (const extra of ['PASSWORD_HASH', 'PHONE', 'PHYSICAL_ADDRESS', 'NATIONAL_ID', 'Credit cards', 'Dates of birth']) {
      const s = analyzeExposure(cat('EMAIL, ' + extra), 'a@b.com').score;
      assert.ok(s >= base, `${extra} lowered the score (${s} < ${base})`);
    }
  });
  it('9.4: government ID or card data is at least HIGH (guardrail)', () => {
    for (const c of ['NATIONAL_ID', 'Passport numbers', 'Credit cards', 'Bank account numbers']) {
      const r = analyzeExposure(cat(c), 'a@b.com');
      assert.ok(['HIGH', 'CRITICAL'].includes(r.riskLevel), `${c} -> ${r.riskLevel}`);
    }
  });
  it('9.5: score and level agree (LOW<25<=MEDIUM<50<=HIGH<75<=CRITICAL)', () => {
    for (const c of ['EMAIL', 'EMAIL, PASSWORDS', 'PHONE, PASSWORD_HASH, NATIONAL_ID', 'Government issued IDs, Credit cards, Passwords']) {
      const r = analyzeExposure(cat(c), 'a@b.com');
      const band = r.score < 25 ? 'LOW' : r.score < 50 ? 'MEDIUM' : r.score < 75 ? 'HIGH' : 'CRITICAL';
      assert.equal(r.riskLevel, band);
    }
  });
  it('9.6: advice is returned and matches the exposed data', () => {
    const r = analyzeExposure(cat('PHONE, PASSWORD_HASH, NATIONAL_ID'), 'a@b.com');
    const ids = r.advice.map(a => a.id);
    assert.ok(ids.includes('govid') && ids.includes('phone') && ids.some(i => i.startsWith('pw')));
  });
});
