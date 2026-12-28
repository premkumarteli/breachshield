import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation, Navigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import BreachTimeline from '../components/BreachTimeline';
import AIIntelligenceCards from '../components/AIIntelligenceCards';
import { checkProtectedGuard } from '../lib/authGuards';
import { maskIdentifier } from '../lib/maskIdentifier';
import { sanitizeRecordContent } from '../lib/sanitizeRecordContent';
import { parseTelegramPage, formatCleanTelegramText } from '../lib/parseTelegramData';
import { CyberShieldIcon, CyberEmptyShieldIcon } from '../components/CyberShieldIcon';
import '../App.css';
import '../auth.css';
import './search_concept.css';
import '../results.css';

const bgVideo2 = '/bg2.mp4';

// Plain-language remediation steps keyed to the kinds of data exposed.
function buildActions(records, exposure) {
  if (Array.isArray(exposure?.advice) && exposure.advice.length > 0) {
    return exposure.advice.map((a) => ({ title: a.title, body: a.body }));
  }
  const e = exposure?.entities || {};
  const classes = records.flatMap((r) => r.dataClasses || []).map((c) => String(c).toUpperCase());
  const has = (re) => classes.some((c) => re.test(c));
  const out = [];
  if (e.passwordCount > 0 || has(/PASSWORD|CREDENTIAL/)) {
    out.push({
      title: 'Change the password and turn on two-step verification',
      body: 'Start with the leaked account, then change it on every other account that used the same password.'
    });
  }
  if (e.hasDocument || has(/GOVERNMENT|DOCUMENT|AADHAAR|PASSPORT/)) {
    out.push({
      title: 'Treat your ID number as exposed',
      body: 'Lock your Aadhaar biometrics in the mAadhaar app and watch for loans or SIM cards opened in your name. Report fraud at cybercrime.gov.in or call 1930.'
    });
  }
  if (e.phoneCount > 0 || has(/PHONE/)) {
    out.push({
      title: 'Expect scam calls and texts',
      body: 'Never share a one-time code with a caller. Ask your mobile carrier about protection against SIM swaps.'
    });
  }
  out.push({
    title: 'Be careful with messages that mention this breach',
    body: 'Scammers reuse leaked details to sound convincing. Do not click links or share codes, even if the sender knows your name.'
  });
  return out.slice(0, 5);
}

function yearSpan(records) {
  const ys = records.map((r) => parseInt(r.year, 10)).filter((y) => Number.isFinite(y));
  if (!ys.length) return 'No dates recorded';
  const lo = Math.min(...ys);
  const hi = Math.max(...ys);
  return lo === hi ? `Dated ${lo}` : `Dated ${lo} to ${hi}`;
}

export default function ResultsPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [copied, setCopied] = useState(false);

  // Ensure vertical page scrolling works cleanly on /results
  useEffect(() => {
    const prevBodyOverflow = document.body.style.overflowY;
    const prevBodyHeight = document.body.style.height;
    const prevHtmlOverflow = document.documentElement.style.overflowY;
    const prevHtmlHeight = document.documentElement.style.height;

    document.body.style.overflowY = 'auto';
    document.body.style.height = 'auto';
    document.documentElement.style.overflowY = 'auto';
    document.documentElement.style.height = 'auto';

    return () => {
      document.body.style.overflowY = prevBodyOverflow;
      document.body.style.height = prevBodyHeight;
      document.documentElement.style.overflowY = prevHtmlOverflow;
      document.documentElement.style.height = prevHtmlHeight;
    };
  }, []);

  // Guard check: ensures valid session credentials exist
  const guard = checkProtectedGuard();
  if (!guard.allow) {
    return <Navigate to={guard.redirectTo || '/search'} replace />;
  }

  // Missing state (e.g. page refresh) redirects to /scanning to refetch.
  const resultData = location.state?.result;
  if (!resultData) {
    return <Navigate to="/scanning" replace />;
  }

  const verifiedTarget = sessionStorage.getItem('osint_verified_email') || '';
  const targetType = sessionStorage.getItem('osint_target_type') || (verifiedTarget.includes('@') ? 'email' : 'phone');
  const maskedTarget = maskIdentifier(verifiedTarget, targetType);

  const handleNewSearch = () => {
    sessionStorage.removeItem('osint_verified_email');
    sessionStorage.removeItem('osint_target_email');
    sessionStorage.removeItem('osint_target_type');
    sessionStorage.removeItem('osint_token');
    navigate('/search');
  };

  const data = resultData || {};
  const exposure = data?.analytics?.exposure || { score: 0, riskLevel: 'LOW', riskColor: '#00f0ff', breakdown: [], entities: {} };
  const rawTimelineEvents = data?.analytics?.timeline || [];
  const timelineEvents = rawTimelineEvents.map((evt) => ({
    ...evt,
    source: sanitizeRecordContent(evt.source || '', verifiedTarget, maskedTarget),
    description: sanitizeRecordContent(evt.description || '', verifiedTarget, maskedTarget)
  }));
  const rawPackets = data?.packets || [];
  const auditData = data?.auditLedger || data?.blockchainAudit || null;
  const kAnonymity = data?.kAnonymity || null;
  const sessionToken = sessionStorage.getItem('osint_token') || '';

  // Sanitize all packet info strings
  const packets = rawPackets.map((pkt) => ({
    ...pkt,
    info: sanitizeRecordContent(pkt.info || '', verifiedTarget, maskedTarget)
  }));

  // Synthesize structured breach records from timeline or packets if records is empty
  let rawRecords = Array.isArray(data?.records) && data.records.length > 0 ? [...data.records] : [];
  if (rawRecords.length === 0 && timelineEvents.length > 0) {
    rawRecords = timelineEvents.map((evt, idx) => ({
      id: `derived-tl-${idx + 1}`,
      source: evt.source || 'Compromised Database Spill',
      title: evt.source ? `${evt.source}` : `Threat Incident #${idx + 1}`,
      year: evt.year || '2024',
      category: evt.category || 'Credential Dump',
      sourceType: 'THREAT_FEED',
      isSimulated: Boolean(evt.isSimulated),
      dataClasses: Array.isArray(evt.dataClasses) && evt.dataClasses.length
        ? evt.dataClasses
        : (evt.severity === 'critical' ? ['PASSWORDS', 'PHONE', 'EMAIL', 'CREDENTIALS'] : ['EMAIL', 'IDENTITY']),
      details: evt.description || 'Breach record identified across multi-source intelligence feeds.'
    }));
  } else if (rawRecords.length === 0 && packets.length > 0) {
    const validPackets = packets.filter((p) => p.info && !p.info.includes('No threat records detected'));
    if (validPackets.length > 0) {
      rawRecords = validPackets
        .map((pkt, idx) => {
          const parsed = parseTelegramPage(pkt.info || '');
          if (parsed.isSummary) return null;

          const dataClasses = [];
          if (parsed.fields.some((f) => f.type === 'phone')) dataClasses.push('PHONE');
          if (parsed.fields.some((f) => f.type === 'document')) dataClasses.push('GOVERNMENT_ID');
          if (parsed.fields.some((f) => f.type === 'name')) dataClasses.push('FULL_NAME');
          if (parsed.fields.some((f) => f.type === 'address')) dataClasses.push('PHYSICAL_ADDRESS');
          if (parsed.fields.some((f) => f.type === 'date')) dataClasses.push('REGISTRATION_DATE');
          if (!dataClasses.length) dataClasses.push('CREDENTIALS');

          const yearMatch = (parsed.description || '').match(/\b(20[12]\d)\b/);
          const year = yearMatch ? yearMatch[1] : (pkt.year || new Date().getFullYear().toString());
          const displayTitle = parsed.title || (pkt.name ? `Identity Exposure: ${pkt.name}` : `Telegram Leak Record #${idx + 1}`);

          return {
            id: `derived-pkt-${idx + 1}`,
            source: parsed.title ? `Telegram OSINT: ${parsed.title}` : 'Telegram OSINT Feed',
            title: displayTitle,
            year,
            category: parsed.title && parsed.title.toLowerCase().includes('caller') ? 'Caller ID & Contact Leak' : (parsed.title ? 'Compromised Database Spill' : 'Telecom / Dark Web Spill'),
            sourceType: 'LIVE_FEED',
            isSimulated: Boolean(pkt.isSimulated),
            dataClasses,
            details: parsed.description || (parsed.fields.map((f) => `${f.key}: ${f.value}`).slice(0, 3).join(' • ')) || 'Compromised record identified in Telegram packet stream.'
          };
        })
        .filter(Boolean);

      if (rawRecords.length === 0 && validPackets.length > 0) {
        rawRecords = [{
          id: 'derived-pkt-1',
          source: 'Telegram OSINT Feed',
          title: 'Telegram Intelligence Stream',
          year: new Date().getFullYear().toString(),
          category: 'Dark Web Search Overview',
          sourceType: 'LIVE_FEED',
          isSimulated: Boolean(validPackets[0]?.isSimulated),
          dataClasses: ['PHONE', 'IDENTITY'],
          details: 'Intelligence results identified across Telegram breach channels.'
        }];
      }
    }
  }

  // Sanitize all record fields so full identifiers never appear
  const records = rawRecords.map((rec) => ({
    ...rec,
    source: sanitizeRecordContent(rec.source || '', verifiedTarget, maskedTarget),
    title: sanitizeRecordContent(rec.title || '', verifiedTarget, maskedTarget),
    details: sanitizeRecordContent(rec.details || '', verifiedTarget, maskedTarget)
  }));

  const levelToneMap = {
    LOW: { ring: '#10b981', badge: 'linear-gradient(135deg, rgba(16, 185, 129, 0.22) 0%, rgba(34, 211, 238, 0.25) 100%)' },
    MEDIUM: { ring: '#f59e0b', badge: 'linear-gradient(135deg, rgba(245, 158, 11, 0.24) 0%, rgba(234, 179, 8, 0.22) 100%)' },
    HIGH: { ring: '#f97316', badge: 'linear-gradient(135deg, rgba(249, 115, 22, 0.25) 0%, rgba(245, 158, 11, 0.25) 100%)' },
    CRITICAL: { ring: '#f43f5e', badge: 'linear-gradient(135deg, rgba(244, 63, 94, 0.25) 0%, rgba(249, 115, 22, 0.25) 100%)' }
  };
  const activeTone = levelToneMap[String(exposure.riskLevel || 'LOW').toUpperCase()] || {
    ring: '#00f0ff',
    badge: 'linear-gradient(135deg, rgba(34, 211, 238, 0.25) 0%, rgba(59, 130, 246, 0.35) 100%)'
  };

  const handleCopyPackets = () => {
    const formatted = packets
      .map((p, idx) => `${packets.length > 1 ? `--- PAGE ${p.page || idx + 1} ---\n` : ''}${formatCleanTelegramText(p.info || '')}`)
      .join('\n\n')
      .trim();
    if (navigator?.clipboard?.writeText) {
      navigator.clipboard.writeText(formatted).catch(() => {});
    }
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const hasTechnicalDetails = Boolean(
    auditData ||
    kAnonymity ||
    exposure?.mlRisk ||
    (data?.analytics?.aiAnalysis?.url_analyses?.length > 0) ||
    packets.length > 0
  );

  return (
    <div className="concept-page-wrapper results-page-wrapper">
      {/* Background Animated Video (softened by .concept-background scrim) */}
      <video
        key="report-bg"
        className="concept-bg-video"
        src={bgVideo2}
        autoPlay
        muted
        loop
        playsInline
        preload="auto"
        onEnded={(e) => {
          e.target.currentTime = 0;
          e.target.play().catch(() => {});
        }}
        aria-hidden
      />

      <div className="concept-background" aria-hidden="true" />
      <Navbar />

      <main className="concept-main results-main">
        <section className="concept-hero results-hero">
          <h1 className="concept-hero-title results-hero-title">INTELLIGENCE REPORT</h1>
          <div className="results-target-pill">
            <span className="hero-label">TARGET</span>
            <span className="hero-email">{maskedTarget}</span>
          </div>
        </section>

        <div className="results-container">
          {records.length === 0 && packets.length === 0 ? (
            <div className="empty-state no-breaches-card" style={{ textAlign: 'center', padding: '48px 24px' }}>
              <div className="empty-icon" style={{ marginBottom: '16px' }}>
                <CyberEmptyShieldIcon size={52} />
              </div>
              <h2 style={{ fontSize: '20px', fontWeight: 600, color: '#f8fafc', marginBottom: '8px' }}>
                No Breaches Found
              </h2>
              <p style={{ fontSize: '14px', color: '#94a3b8', maxWidth: '440px', margin: '0 auto 24px', lineHeight: 1.5 }}>
                No compromise records detected for <strong style={{ color: '#22D3EE' }}>{maskedTarget}</strong> across known breach databases or threat intelligence feeds.
              </p>
              <button
                type="button"
                className="search-btn"
                onClick={handleNewSearch}
                aria-label="new-search"
                style={{ minWidth: '140px' }}
              >
                Search again
              </button>
            </div>
          ) : (
            <>
              {/* 1. Primary Exposure Score Card */}
              <div className="results-top-grid">
                <div className="risk-hero">
                  <div className="risk-score-ring" style={{ borderColor: activeTone.ring }}>
                    <span className="risk-icon" aria-hidden="true">
                      <CyberShieldIcon size={24} />
                      <span style={{ display: 'none' }}>🛡️</span>
                    </span>
                    <span className="risk-score-num">{exposure.score}</span>
                    <span className="risk-score-max">/100</span>
                  </div>
                  <div className="risk-info">
                    <div className="risk-level-badge" style={{ background: activeTone.badge }}>
                      EXPOSURE LEVEL: {exposure.riskLevel}
                    </div>
                    <div className="risk-score-meta">
                      <span className="risk-score-title">Indicative score</span>
                      <p className="risk-score-note">
                        Estimated from the types of data found in matched records; not a full identity audit.
                      </p>
                    </div>
                    <div className="risk-subtitle">
                      Exposure for <strong>{maskedTarget}</strong>
                    </div>
                    <div className="entity-chips">
                      {exposure.entities?.hasDocument && (
                        <span className="entity-chip neutral-chip">National Document / Aadhaar Exposed</span>
                      )}
                      {exposure.entities?.passwordCount > 0 && (
                        <span className="entity-chip neutral-chip">{exposure.entities.passwordCount} Password(s) Leaked</span>
                      )}
                      {exposure.entities?.phoneCount > 0 && (
                        <span className="entity-chip neutral-chip">{exposure.entities.phoneCount} Phone numbers found in matched records</span>
                      )}
                      {exposure.entities?.recordCount > 0 && (
                        <span className="entity-chip neutral-chip">{exposure.entities.recordCount} Record(s) Found</span>
                      )}
                      {exposure.entities?.correlatedRecordPairs > 0 && (
                        <span className="entity-chip neutral-chip">
                          {exposure.entities.correlatedRecordPairs} Records sharing fields:{' '}
                          {(exposure.entities.sharedFieldTypes || []).map((f) => f.charAt(0).toUpperCase() + f.slice(1)).join(', ')}
                        </span>
                      )}
                    </div>
                  </div>
                </div>
              </div>

              {records.some((r) => r.isSimulated) && (
                <div>
                  <span className="simulated-badge">SIMULATED</span>
                </div>
              )}

              {/* 2. Clear Action Steps */}
              <section className="actions-section" aria-labelledby="actions-title">
                <h2 id="actions-title" className="section-title">What to do now</h2>
                <ol className="actions-list">
                  {buildActions(records, exposure).map((a, i) => (
                    <li key={i} className="action-item">
                      <span className="action-num" aria-hidden="true">{i + 1}</span>
                      <div>
                        <div className="action-title">{a.title}</div>
                        <p className="action-body">{a.body}</p>
                      </div>
                    </li>
                  ))}
                </ol>
              </section>

              {/* 3. Side-by-Side Breach Data & Timeline */}
              <div className="results-split">
                <section className="split-col" aria-labelledby="breach-title">
                  <div className="split-head">
                    <h2 id="breach-title" className="section-title">Breach data</h2>
                    <span className="breach-count-pill">{records.length} found</span>
                  </div>
                  <div className="breach-list">
                    {records.map((rec, idx) => (
                      <div key={rec.id || `rec-${idx}`} className="breach-card">
                        <div className="card-header">
                          <div>
                            <div className="card-title">{rec.title}</div>
                            <div className="card-category-tag">{rec.category || 'Security Spill'}</div>
                          </div>
                          <span className="card-year-badge">{rec.year}</span>
                        </div>
                        <div className="card-pills-row">
                          {(rec.dataClasses || []).map((dc, dcIdx) => {
                            const cleanDc = String(dc).toLowerCase().replace(/_/g, '-');
                            return (
                              <span key={dcIdx} className={`data-pill pill-${cleanDc}`}>
                                {String(dc).replace(/_/g, ' ')}
                              </span>
                            );
                          })}
                        </div>
                        <p className="card-details-text">{rec.details}</p>
                      </div>
                    ))}
                  </div>
                </section>

                <section className="split-col" aria-labelledby="timeline-title">
                  <div className="split-head">
                    <h2 id="timeline-title" className="section-title">Timeline</h2>
                    <span className="timeline-note">{yearSpan(records)}</span>
                  </div>
                  <div className="timeline-section">
                    <BreachTimeline events={timelineEvents} />
                  </div>
                </section>
              </div>

              {/* 4. On-Demand Technical Proof & Audit Drawer (Collapsed by default) */}
              {hasTechnicalDetails && (
                <details className="tech-audit-disclosure">
                  <summary className="tech-audit-summary">
                    <div className="tech-summary-title-group">
                      <span className="tech-summary-heading">Verification, Privacy Proof &amp; Technical Details</span>
                      <span className="tech-summary-sub">
                        k-Anonymity range check, Blockchain Merkle proof, ML model reference, and raw parsed stream
                      </span>
                    </div>
                    <div className="tech-summary-badges">
                      {kAnonymity && (
                        <span className="tech-mini-pill">k-Anonymity 0x{kAnonymity.prefix}</span>
                      )}
                      {auditData && (
                        <span className="tech-mini-pill tech-mini-green">Blockchain Audit</span>
                      )}
                      {exposure?.mlRisk?.scoringMode && (
                        <span className="tech-mini-pill tech-mini-purple">{exposure.mlRisk.scoringMode}</span>
                      )}
                      <span className="tech-chevron" aria-hidden="true">▾</span>
                    </div>
                  </summary>

                  <div className="tech-audit-body">
                    <AIIntelligenceCards
                      analytics={data?.analytics}
                      auditLedger={auditData}
                      kAnonymity={kAnonymity}
                      token={sessionToken}
                    />

                    {packets.length > 0 && (
                      <div className="terminal-section" style={{ marginTop: '18px' }}>
                        <div className="terminal-header">
                          <div className="terminal-dots" aria-hidden="true">
                            <span className="dot red"></span>
                            <span className="dot yellow"></span>
                            <span className="dot green"></span>
                          </div>
                          <span className="terminal-title">
                            Parsed Feed Stream ({packets.length} {packets.length === 1 ? 'packet' : 'packets'})
                          </span>
                          <button type="button" className="copy-btn" onClick={handleCopyPackets}>
                            {copied ? 'Copied' : 'Copy'}
                          </button>
                        </div>
                        <div className="terminal-body">
                          {packets.map((pkt, pIdx) => (
                            <div key={pIdx} className="terminal-page-block">
                              {packets.length > 1 && (
                                <div className="terminal-page-divider">
                                  <span>--- PAGE {pkt.page || pIdx + 1} ---</span>
                                </div>
                              )}
                              <pre className="terminal-output">
                                {formatCleanTelegramText(pkt.info || '') || 'No details available.'}
                              </pre>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>
                </details>
              )}

              <div className="results-footer-actions">
                <button
                  type="button"
                  className="search-btn"
                  aria-label="new-search"
                  onClick={handleNewSearch}
                >
                  Search again
                </button>
              </div>
            </>
          )}
        </div>
      </main>

      <footer className="concept-footer">
        <div className="footer-left">
          <img src="/logo-icon.png" alt="" className="footer-brand-icon" aria-hidden="true" />
          <span className="footer-brand-title">
            <span className="brand-text-white">BREACH</span>
            <span className="brand-text-blue">SHIELD</span>
          </span>
          <span className="footer-divider">•</span>
          <span className="footer-copyright">© 2026 BreachShield. All rights reserved.</span>
        </div>
        <div className="footer-links">
          <a href="#privacy" className="footer-link">Privacy Policy</a>
          <span className="footer-link-divider">|</span>
          <a href="#terms" className="footer-link">Terms of Use</a>
          <span className="footer-link-divider">|</span>
          <a href="#disclaimer" className="footer-link">Disclaimer</a>
        </div>
      </footer>
    </div>
  );
}
