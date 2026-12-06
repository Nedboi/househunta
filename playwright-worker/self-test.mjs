// Worker self-test — no browser required. Run: node self-test.mjs
import fs from 'node:fs';
import fsp from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import assert from 'node:assert';

const dir = await fsp.mkdtemp(path.join(os.tmpdir(), 'wa-queue-'));
process.env.WORKER_NO_START = '1';
process.env.QUEUE_DIR = dir;
process.env.WORKER_API_TOKEN = 'test-token';

const w = await import('./server.js');

// 1. SSRF: private / loopback / non-http rejected
assert.equal(w.isPrivateIp('127.0.0.1'), true);
assert.equal(w.isPrivateIp('10.1.2.3'), true);
assert.equal(w.isPrivateIp('192.168.0.1'), true);
assert.equal(w.isPrivateIp('169.254.169.254'), true);
assert.equal(w.isPrivateIp('8.8.8.8'), false);
for (const bad of ['http://localhost/x', 'http://127.0.0.1/x', 'http://169.254.169.254/', 'ftp://example.com/x']) {
  await assert.rejects(() => w.assertSafeUrl(bad));
}

// 2. Queue persistence: enqueue then list
const id = await w.enqueue({ jobId: 'job-1', url: 'https://example.com/x', callbackUrl: '' });
let queued = await w.listQueued();
assert.equal(queued.length, 1);
assert.equal(queued[0].job.jobId, 'job-1');

// 3. Retry promotion: a due retry moves back to queued
const retryFile = path.join(dir, 'retry', 'r1.json');
await fsp.writeFile(retryFile, JSON.stringify({ jobId: 'job-2', url: 'https://example.com/y', attempts: 1, availableAt: Date.now() - 1000 }));
await w.promoteRetries();
queued = await w.listQueued();
assert.ok(queued.some(q => q.job.jobId === 'job-2'), 'retry should be promoted');

// 4. Adapters are honest (no fabricated records when unauthorised)
const generic = w.adapterFor('https://example.com/x');
const res = await generic({ $$eval: async () => [] });
assert.equal(res.requiresAuthorisation, true);
assert.equal(res.records.length, 0);

await fsp.rm(dir, { recursive: true, force: true });
console.log('worker self-test: OK');