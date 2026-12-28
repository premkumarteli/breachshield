/**
 * @file services/runtimeSettings.js
 * @description Shared mutable runtime configuration store synchronized between
 * Admin Control API, Auth/OTP routes, Search feeds, and Session tracking.
 */

const fs = require('fs');
const path = require('path');

const SETTINGS_PATH = path.resolve(__dirname, '..', '..', 'instance', 'runtime_settings.json');

const runtimeSettings = {
  enableTelegramScraper: process.env.ENABLE_TELEGRAM_SCRAPER === 'true',
  fallbackToEmail: true,
  maintenanceMode: false,
  otpExpiryMinutes: Number(process.env.OTP_EXPIRY_MINUTES) || 5,
  sessionTimeoutMin: 15,
  heartbeatIntervalSec: 30,
  smsOtpTemplate: process.env.SMS_OTP_TEMPLATE || 'Your BreachShield OTP is {OTP}. Valid for 5 minutes.'
};

function loadPersistedSettings() {
  if (process.env.NODE_ENV === 'test') return;
  try {
    if (!fs.existsSync(SETTINGS_PATH)) return;
    const saved = JSON.parse(fs.readFileSync(SETTINGS_PATH, 'utf8') || '{}');
    if (typeof saved.enableTelegramScraper === 'boolean') {
      runtimeSettings.enableTelegramScraper = saved.enableTelegramScraper;
      process.env.ENABLE_TELEGRAM_SCRAPER = String(saved.enableTelegramScraper);
    }
    if (typeof saved.fallbackToEmail === 'boolean') runtimeSettings.fallbackToEmail = saved.fallbackToEmail;
    if (typeof saved.maintenanceMode === 'boolean') runtimeSettings.maintenanceMode = saved.maintenanceMode;
    if (Number(saved.otpExpiryMinutes) > 0) runtimeSettings.otpExpiryMinutes = Number(saved.otpExpiryMinutes);
    if (Number(saved.sessionTimeoutMin) > 0) runtimeSettings.sessionTimeoutMin = Number(saved.sessionTimeoutMin);
    if (Number(saved.heartbeatIntervalSec) > 0) runtimeSettings.heartbeatIntervalSec = Number(saved.heartbeatIntervalSec);
    if (typeof saved.smsOtpTemplate === 'string' && saved.smsOtpTemplate.trim()) {
      runtimeSettings.smsOtpTemplate = saved.smsOtpTemplate;
    }
  } catch (err) {
    console.warn('[Settings] Failed to load persisted settings:', err.message);
  }
}

loadPersistedSettings();

function getRuntimeSettings() {
  return runtimeSettings;
}

function updateRuntimeSettings(updates = {}) {
  if (typeof updates.enableTelegramScraper === 'boolean') {
    runtimeSettings.enableTelegramScraper = updates.enableTelegramScraper;
    process.env.ENABLE_TELEGRAM_SCRAPER = String(updates.enableTelegramScraper);
  }
  if (typeof updates.fallbackToEmail === 'boolean') {
    runtimeSettings.fallbackToEmail = updates.fallbackToEmail;
  }
  if (typeof updates.maintenanceMode === 'boolean') {
    runtimeSettings.maintenanceMode = updates.maintenanceMode;
  }
  if (updates.otpExpiryMinutes && Number(updates.otpExpiryMinutes) > 0) {
    runtimeSettings.otpExpiryMinutes = Number(updates.otpExpiryMinutes);
  }
  if (updates.sessionTimeoutMin && Number(updates.sessionTimeoutMin) > 0) {
    runtimeSettings.sessionTimeoutMin = Number(updates.sessionTimeoutMin);
  }
  if (updates.heartbeatIntervalSec && Number(updates.heartbeatIntervalSec) > 0) {
    runtimeSettings.heartbeatIntervalSec = Number(updates.heartbeatIntervalSec);
  }
  if (updates.smsOtpTemplate && typeof updates.smsOtpTemplate === 'string') {
    runtimeSettings.smsOtpTemplate = updates.smsOtpTemplate;
  }

  try {
    fs.mkdirSync(path.dirname(SETTINGS_PATH), { recursive: true });
    fs.writeFileSync(SETTINGS_PATH, JSON.stringify(runtimeSettings, null, 2));
  } catch (err) {
    console.warn('[Settings] Failed to persist settings:', err.message);
  }
  return runtimeSettings;
}

module.exports = {
  runtimeSettings,
  getRuntimeSettings,
  updateRuntimeSettings
};
