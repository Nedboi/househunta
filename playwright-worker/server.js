// HouseHunta social acquisition worker — independently deployable (Render/Railway).
// Performs ONLY source-authorised collection. No CAPTCHA/anti-bot circumvention.
import express from 'express';
import { chromium } from 'playwright';
import crypto from 'node:crypto';
import fs from 'node:fs';
import fsp from 'node:fs/promises';
import path from 'node:path';
import dns from 'node:dns/promises';
import net from 'node:net';

const PORT = Number(process.env.WORKER_PORT || 4300);
const API_TOKEN = process.env.WORKER_API_TOKEN || '';
const QUEUE_DIR = process.env.QUEUE_DIR || '/data/queue';
const SESSION_DIR = process.env.SESSION_DIR || '/data/sessions';
const CONCURRENCY = Math.max(1, Number(process.env.WORKER_CONCURRENCY || 1));
const MAX_ATTEMPTS = Math.max(1, Number(process.env.WORKER_MAX_ATTEMPTS || 3));
const JOB_TIMEOUT_MS = Number(process.env.JOB_TIMEOUT_MS || 120000);
const HEADLESS = String(process.env.HEADLESS || 'true') === 'true';
const TIKTOK_ADAPTER_ENABLED = String(process.env.TIKTOK_ADAPTER_ENABLED || 'false') === 'true';

const QUEUE = path.join(QUEUE_DIR, 'queued');
const PROCESSING = path.join(QUEUE_DIR, 'processing');
const RETRY = path.join(QUEUE_DIR, 'retry');
const HEARTBEAT = path.join(QUEUE_DIR, 'heartbeat.json');
for (const d of [QUEUE, PROCESSING, RETRY, SESSION_DIR]) fs.mkdirSync(d, { recursive: true });

const started = Date.now();
const metrics = { processed: 0, succeeded: 0, failed: 0, callbacks: 0 };
let active = 0;
let browser = null;
let context = null;
let shuttingDown = false;

const app = express();
app.use(express.json({ limit: '2mb' }));

function timingSafeEqual(a, b) {
  const ba = Buffer.from(a || ''); const bb = Buffer.from(b || '');
  return ba.length === bb.length && crypto.timingSafeEqual(ba, bb);
}
function auth(req, res, next) {
  const h = req.headers['authorization'] || '';
  const provided = h.startsWith('Bearer ') ? h.slice(7) : '';
  if (timingSafeEqual(provided, API_TOKEN)) return next();
  const wt = req.headers['x-worker-token'] || '';
  if (timingSafeEqual(wt, API_TOKEN)) return next();
  return res.status(401).json({ error: 'unauthorized' });
}

// ---------- SSRF guard ----------
function isPrivateIp(ip) {
  if (net.isIPv4(ip)) {
    const p = ip.split('.').map(Number);
    if (p[0] === 10 || p[0] === 127 || p[0] === 0) return true;
    if (p[0] === 192 && p[1] === 168) return true;
    if (p[0] === 172 && p[1] >= 16 && p[1] <= 31) return true;
    if (p[0] === 169 && p[1] === 254) return true;
    return false;
  }
  if (net.isIPv6(ip)) {
    const l = ip.toLowerCase();
    return l === '::1' || l.startsWith('fe80') || l.startsWith('fc') || l.startsWith('fd');
  }
  return false;
}
async function assertSafeUrl(raw) {
  let u;
  try { u = new URL(raw); } catch { throw new Error('invalid url'); }
  if (!['http:', 'https:'].includes(u.protocol)) throw new Error('only http/https allowed');
  const host = u.hostname.toLowerCase();
  if (host === 'localhost' || host.endsWith('.internal') || host.endsWith('.local')) throw new Error('restricted host');
  let addrs;
  try { addrs = await dns.lookup(host, { all: true }); } catch { throw new Error('unresolvable host'); }
  for (const a of addrs) if (isPrivateIp(a.address)) throw new Error('restricted address');
  return u.toString();
}

// ---------- source adapters ----------
// Each adapter receives a Playwright page already navigated to the URL and
// returns { records: [...], requiresAuthorisation?: boolean, message?: string }.
const adapters = {
  async tiktok(page) {
    if (!TIKTOK_ADAPTER_ENABLED) {
      return { records: [], requiresAuthorisation: true, message: 'TikTok adapter disabled. Enable only with an authorised source and approved collection method.' };
    }
    // Minimal, source-authorised extraction scaffold. Extend only as permitted.
    const items = await page.$$eval('[data-e2e="comment-level-1"]', els =>
      els.slice(0, 50).map(e => (e.textContent || '').trim()).filter(Boolean));
    return { records: items.map((text, i) => ({ commentId: `tt-${Date.now()}-${i}`, commentText: text })), message: 'Collected from authorised TikTok page.' };
  },
  async generic() {
    return { records: [], requiresAuthorisation: true, message: 'No authorised adapter for this source. Use manual import or configure an approved provider.' };
  }
};
function adapterFor(url) {
  if (url.includes('tiktok.com')) return adapters.tiktok;
  return adapters.generic;
}

// ---------- browser ----------
async function ensureBrowser() {
  if (browser) return;
  browser = await chromium.launch({ headless: HEADLESS, args: ['--disable-dev-shm-usage', '--no-sandbox'] });
  context = await browser.newContext({ viewport: { width: 1280, height: 900 } });
}
async function recycleBrowser() {
  try { if (context) await context.close(); } catch {}
  try { if (browser) await browser.close(); } catch {}
  context = null; browser = null;
}

// ---------- queue ----------
async function writeJson(file, obj) {
  const tmp = file + '.tmp';
  await fsp.writeFile(tmp, JSON.stringify(obj));
  await fsp.rename(tmp, file);
}
async function enqueue(job) {
  const id = crypto.randomUUID();
  await writeJson(path.join(QUEUE, id + '.json'), { ...job, attempts: 0, queuedAt: Date.now() });
  return id;
}
async function listQueued() {
  const files = (await fsp.readdir(QUEUE)).filter(f => f.endsWith('.json'));
  return Promise.all(files.map(async f => ({ file: path.join(QUEUE, f), job: JSON.parse(await fsp.readFile(path.join(QUEUE, f), 'utf8')) })));
}
async function callback(job, payload) {
  if (!job.callbackUrl) return;
  try {
    metrics.callbacks++;
    await fetch(job.callbackUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-Worker-Token': API_TOKEN },
      body: JSON.stringify({ jobId: job.jobId, ...payload })
    });
  } catch (e) { console.error(JSON.stringify({ level: 'error', msg: 'callback failed', jobId: job.jobId, err: String(e) })); }
}

async function processOne(entry) {
  const job = entry.job;
  const procFile = path.join(PROCESSING, path.basename(entry.file));
  await fsp.rename(entry.file, procFile); // lock
  active++; metrics.processed++;
  const timeout = new Promise((_, rej) => setTimeout(() => rej(new Error('job timeout')), JOB_TIMEOUT_MS));
  try {
    await assertSafeUrl(job.url);
    await ensureBrowser();
    const page = await context.newPage();
    await Promise.race([
      page.goto(job.url, { waitUntil: 'domcontentloaded', timeout: JOB_TIMEOUT_MS }),
      timeout
    ]);
    const adapter = adapterFor(job.url);
    const result = await Promise.race([adapter(page), timeout]);
    await page.close();
    if (result.requiresAuthorisation) {
      metrics.failed++;
      await callback(job, { status: 'REQUIRES_AUTHORISATION', recordsFound: 0, recordsSaved: 0, duplicates: 0, message: result.message });
    } else {
      const records = result.records || [];
      metrics.succeeded++;
      await callback(job, { status: records.length ? 'COMPLETED' : 'FAILED', recordsFound: records.length, recordsSaved: 0, duplicates: 0, message: result.message || '', records });
    }
    await fsp.rm(procFile, { force: true });
  } catch (e) {
    metrics.failed++;
    const attempts = (job.attempts || 0) + 1;
    if (attempts < MAX_ATTEMPTS) {
      const delay = 1000 * Math.pow(2, attempts);
      await writeJson(path.join(RETRY, path.basename(entry.file)), { ...job, attempts, availableAt: Date.now() + delay });
      console.warn(JSON.stringify({ level: 'warn', msg: 'retry scheduled', jobId: job.jobId, attempts, delay }));
    } else {
      await callback(job, { status: 'FAILED', recordsFound: 0, recordsSaved: 0, duplicates: 0, message: String(e) });
      console.error(JSON.stringify({ level: 'error', msg: 'job failed', jobId: job.jobId, err: String(e) }));
    }
    await fsp.rm(procFile, { force: true });
  } finally {
    active--;
    if (active === 0 && metrics.processed % 10 === 0) await recycleBrowser();
  }
}

async function promoteRetries() {
  const now = Date.now();
  for (const f of (await fsp.readdir(RETRY)).filter(x => x.endsWith('.json'))) {
    const p = path.join(RETRY, f);
    try {
      const job = JSON.parse(await fsp.readFile(p, 'utf8'));
      if (job.availableAt && job.availableAt <= now) {
        await fsp.rename(p, path.join(QUEUE, f));
      }
    } catch {}
  }
}

async function scheduler() {
  if (shuttingDown) return;
  try {
    await promoteRetries();
    while (active < CONCURRENCY) {
      const queued = await listQueued();
      if (!queued.length) break;
      queued.sort((a, b) => (a.job.queuedAt || 0) - (b.job.queuedAt || 0));
      processOne(queued[0]).catch(e => console.error(JSON.stringify({ level: 'error', msg: 'processOne crashed', err: String(e) })));
      if (active >= CONCURRENCY) break;
    }
    await writeJson(HEARTBEAT, { ts: Date.now(), active, queued: (await fsp.readdir(QUEUE)).length, metrics });
  } catch (e) {
    console.error(JSON.stringify({ level: 'error', msg: 'scheduler error', err: String(e) }));
  }
}

// ---------- HTTP ----------
app.get('/health', (req, res) => res.json({ ok: true, service: 'social-worker', uptimeSec: Math.floor((Date.now() - started) / 1000), active, concurrency: CONCURRENCY }));
app.get('/status', auth, async (req, res) => {
  res.json({ active, concurrency: CONCURRENCY, queued: (await fsp.readdir(QUEUE)).length, retry: (await fsp.readdir(RETRY)).length, metrics });
});
app.post('/submit', auth, async (req, res) => {
  try {
    const { jobId, url, callbackUrl } = req.body || {};
    if (!jobId || !url) return res.status(400).json({ error: 'jobId and url are required' });
    await assertSafeUrl(url);
    const id = await enqueue({ jobId, url, callbackUrl });
    res.json({ ok: true, queued: true, queueId: id });
  } catch (e) {
    res.status(400).json({ error: String(e) });
  }
});
app.post('/run', auth, async (req, res) => {
  try {
    const { jobId, url, callbackUrl } = req.body || {};
    await assertSafeUrl(url);
    await processOne({ file: path.join(QUEUE, 'manual.json'), job: { jobId, url, callbackUrl, attempts: 0 } });
    res.json({ ok: true });
  } catch (e) { res.status(500).json({ error: String(e) }); }
});

let server = null;
async function shutdown(sig) {
  shuttingDown = true;
  console.log(JSON.stringify({ level: 'info', msg: 'shutting down', sig }));
  if (server) server.close();
  const deadline = Date.now() + 20000;
  while (active > 0 && Date.now() < deadline) await new Promise(r => setTimeout(r, 500));
  await recycleBrowser();
  process.exit(0);
}

if (process.env.WORKER_NO_START !== '1') {
  server = app.listen(PORT, () => console.log(JSON.stringify({ level: 'info', msg: 'worker listening', port: PORT, concurrency: CONCURRENCY })));
  setInterval(scheduler, 1000);
  process.on('SIGTERM', () => shutdown('SIGTERM'));
  process.on('SIGINT', () => shutdown('SIGINT'));
}

export { app, assertSafeUrl, isPrivateIp, enqueue, listQueued, promoteRetries, adapters, adapterFor, shutdown };