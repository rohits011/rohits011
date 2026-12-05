// End-to-end smoke test of the main Phase 1 journeys against a running stack:
//   Firebase Auth emulator (9099) · API with careerforge.auth.emulator=true (8080) · ng serve (4200) · stub-ai.cjs (18081)
// Usage: node e2e/smoke.cjs [outDir]   — screenshots and downloads are written to outDir.
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const BASE = process.env.E2E_BASE ?? 'http://localhost:4200';
const AUTH_EMU = process.env.E2E_AUTH_EMULATOR ?? 'http://127.0.0.1:9099';
const PROJECT = process.env.E2E_PROJECT ?? 'demo-careerforge';
const STUB_AI = process.env.E2E_STUB_AI ?? 'http://127.0.0.1:18081/v1';
const OUT = path.resolve(process.argv[2] ?? 'e2e-out');
const FIXTURE = path.join(__dirname, 'fixtures', 'priya-sharma.docx');
const EMAIL = `e2e-${Date.now()}@example.test`;
const PASSWORD = 'e2e-Passw0rd!';
const API_KEY = 'sk-e2e-secret-key-9876';

fs.mkdirSync(OUT, { recursive: true });
const problems = [];
let page;

async function step(name, fn) {
  const t = Date.now();
  try {
    await fn();
    console.log(`✔ ${name} (${Date.now() - t} ms)`);
  } catch (e) {
    console.log(`✘ ${name}: ${e.message}`);
    await page?.screenshot({ path: path.join(OUT, 'failure.png'), fullPage: true }).catch(() => {});
    throw e;
  }
}
const shot = name => page.screenshot({ path: path.join(OUT, `${name}.png`), fullPage: false });
const fieldValues = () => page.evaluate(() => [...document.querySelectorAll('input, textarea')].map(e => e.value).join('\n'));
function expect(cond, msg) { if (!cond) throw new Error(msg); }

(async () => {
  // E2E_HOST_RULES / E2E_IGNORE_HTTPS_ERRORS let the test reach a local TLS reverse proxy with a self-signed certificate.
  const browser = await chromium.launch({ args: process.env.E2E_HOST_RULES ? [`--host-resolver-rules=${process.env.E2E_HOST_RULES}`] : [] });
  const context = await browser.newContext({ viewport: { width: 1400, height: 900 }, deviceScaleFactor: 1, acceptDownloads: true,
    ignoreHTTPSErrors: process.env.E2E_IGNORE_HTTPS_ERRORS === '1' });
  page = await context.newPage();
  page.on('pageerror', e => problems.push(`pageerror: ${e.message}`));
  page.on('console', m => { if (m.type() === 'error') problems.push(`console: ${m.text()}`); });
  page.on('response', r => { if (r.url().includes('/api/') && r.status() >= 500) problems.push(`HTTP ${r.status()} ${r.request().method()} ${r.url()}`); });

  await step('register with e-mail and password', async () => {
    await page.goto(`${BASE}/login`);
    await page.locator('mat-button-toggle', { hasText: 'Create account' }).click();
    await page.getByLabel('E-mail').fill(EMAIL);
    await page.getByLabel('Password').fill(PASSWORD);
    await page.locator('form button[type=submit]').click();
    await page.waitForURL(`${BASE}/`);
    await page.locator('.verify').waitFor();
  });

  await step('verify e-mail through the emulator and refresh', async () => {
    const codes = await (await fetch(`${AUTH_EMU}/emulator/v1/projects/${PROJECT}/oobCodes`)).json();
    const code = codes.oobCodes.find(c => c.email === EMAIL && c.requestType === 'VERIFY_EMAIL');
    expect(code, 'no verification e-mail was sent');
    await fetch(code.oobLink);
    await page.getByRole('button', { name: 'I have verified' }).click();
    await page.locator('.verify').waitFor({ state: 'detached' });
    await shot('01-dashboard');
  });

  await step('give AI consent and add a BYOK provider', async () => {
    await page.goto(`${BASE}/settings`);
    await page.getByRole('switch', { name: /I agree/ }).click();
    await page.getByText('No AI provider configured.').waitFor();
    await page.getByRole('button', { name: 'Other…' }).click();
    await page.getByLabel('Name', { exact: true }).fill('Local stub');
    await page.getByLabel('Base URL').fill(STUB_AI);
    await page.getByLabel('Model for simple tasks').fill('stub-small');
    await page.getByLabel('Model for writing tasks').fill('stub-large');
    await page.getByLabel('API key').fill(API_KEY);
    await page.getByRole('button', { name: 'Save', exact: true }).click();
    await page.getByText('AI features are available.').waitFor();
    await page.getByRole('button', { name: 'Test' }).click();
    await page.getByText(/Connected to stub-small/).waitFor();
    const html = await page.content();
    expect(!html.includes(API_KEY), 'API key is visible on the page');
    expect(html.includes('••••9876'), 'last 4 of the key not shown');
    await shot('02-settings-provider');
  });

  let importUrl;
  await step('import a DOCX résumé with AI extraction', async () => {
    await page.goto(`${BASE}/import`);
    await page.getByRole('switch', { name: /Use AI/ }).click();
    await page.setInputFiles('input[type=file]', FIXTURE);
    await page.waitForURL(/\/import\/[0-9a-f-]{36}/);
    importUrl = page.url();
    await page.getByText('Extracted with AI (grounded)').waitFor({ timeout: 60000 });
    await page.getByRole('heading', { name: 'Proposed profile entries' }).waitFor();
    const values = await fieldValues();
    expect(values.includes('Finly Payments'), 'employer missing from draft');
    expect(values.includes('Reduced p95 API latency from 800ms to 200ms'), 'achievement missing from draft');
    expect(!values.includes('Increased company revenue'), 'fabricated achievement was NOT dropped');
    const chips = await page.locator('mat-chip-row').allTextContents();
    expect(chips.some(c => c.includes('Kubernetes')), 'skill missing');
    expect(!chips.some(c => /\bRust\b/.test(c)), 'fabricated skill was NOT dropped');
    const warnings = await page.locator('.warning-box li').allTextContents();
    console.log('    import warnings:', JSON.stringify(warnings));
    await shot('03-import-review');
  });

  await step('apply the import and confirm facts in the profile', async () => {
    await page.getByRole('button', { name: 'Apply to profile' }).click();
    await page.waitForURL(`${BASE}/profile`);
    await page.getByRole('heading', { name: 'Master profile' }).waitFor();
    await page.getByText(/% complete/).waitFor();
    if (await page.getByRole('button', { name: 'Confirm all' }).count()) {
      await page.getByRole('button', { name: 'Confirm all' }).click();
      await page.getByRole('button', { name: /Save changes/ }).click();
      await page.getByRole('button', { name: 'Saved', exact: true }).waitFor();
    }
    const values = await fieldValues();
    expect(values.includes('Ledgerly'), 'second employer missing from profile');
    await shot('04-profile');
  });

  let studioUrl;
  await step('generate a one-page résumé with AI polish', async () => {
    await page.goto(`${BASE}/resumes?new=1`);
    await page.getByLabel('Target job title').fill('Senior Java Developer');
    await page.getByRole('checkbox', { name: /Polish wording with AI/ }).check();
    await page.getByRole('button', { name: /Generate/ }).click();
    await page.waitForURL(/\/resumes\/[0-9a-f-]{36}/);
    studioUrl = page.url().split('?')[0];
    await page.getByText(/^Version 2 · Generated \(AI\)/).waitFor({ timeout: 60000 });
    const frame = page.frameLocator('iframe[title="Résumé preview"]');
    await frame.getByText('Finly Payments').first().waitFor();
    const text = await frame.locator('body').textContent();
    expect(!text.includes('50 banks'), 'fact guard let an invented number through');
    expect(text.includes('2M events/day'), 'verbatim fact missing from résumé');
    await shot('05-studio-polished');
  });

  await step('edit a bullet, see the live preview, save a new version', async () => {
    const bullet = page.locator('.editor .bullet textarea:visible').first();
    const original = await bullet.inputValue();
    await bullet.fill(original.replace(/\.$/, '') + ', documented in an internal design guide.');
    const frame = page.frameLocator('iframe[title="Résumé preview"]');
    await frame.getByText('documented in an internal design guide').waitFor({ timeout: 10000 });
    await page.getByRole('button', { name: /Save version/ }).click();
    await page.getByText(/^Version 3 · Edited/).waitFor();
    await shot('06-studio-edited');
  });

  await step('export PDF and DOCX', async () => {
    for (const [fmt, magic] of [['PDF', '%PDF'], ['Word (DOCX)', 'PK']]) {
      await page.getByRole('button', { name: /Export/ }).click();
      const [dl] = await Promise.all([page.waitForEvent('download'), page.getByRole('menuitem', { name: fmt }).click()]);
      const file = path.join(OUT, dl.suggestedFilename());
      await dl.saveAs(file);
      const head = fs.readFileSync(file).subarray(0, 4).toString('latin1');
      expect(head.startsWith(magic), `${fmt} download is not a ${magic} file`);
      console.log(`    ${dl.suggestedFilename()} ${fs.statSync(file).size} bytes`);
      if (fmt === 'PDF') {
        try {
          const txt = execFileSync('pdftotext', ['-layout', file, '-'], { encoding: 'utf8' });
          expect(txt.includes('documented in an internal design guide'), 'edited text missing from PDF');
          expect(!txt.includes('50 banks'), 'invented number in PDF');
          const pages = execFileSync('pdfinfo', [file], { encoding: 'utf8' }).match(/Pages:\s+(\d+)/)[1];
          console.log(`    PDF pages: ${pages}`);
        } catch (e) { if (e.code !== 'ENOENT') throw e; }
      }
    }
  });

  await step('export account data', async () => {
    await page.goto(`${BASE}/settings`);
    const [dl] = await Promise.all([page.waitForEvent('download'), page.getByRole('button', { name: /Export data/ }).click()]);
    const file = path.join(OUT, 'export.json');
    await dl.saveAs(file);
    const json = JSON.parse(fs.readFileSync(file, 'utf8'));
    expect(Array.isArray(json.resumes) && json.resumes.length === 1, 'export lacks the résumé');
    expect(!fs.readFileSync(file, 'utf8').includes(API_KEY), 'export contains the API key');
    console.log(`    export sections: ${Object.keys(json).join(', ')}`);
  });

  await step('delete the account', async () => {
    await page.getByLabel('Type DELETE to confirm').fill('DELETE');
    await page.getByRole('button', { name: 'Delete my account' }).click();
    await page.waitForURL(`${BASE}/login`);
    const r = await fetch(`${AUTH_EMU}/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=demo-key`, {
      method: 'POST', headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ email: EMAIL, password: PASSWORD, returnSecureToken: true }),
    });
    const body = await r.json();
    expect(body.error?.message?.startsWith('EMAIL_NOT_FOUND') || body.error?.message?.startsWith('INVALID_LOGIN_CREDENTIALS'),
      `sign-in account still exists: ${JSON.stringify(body).slice(0, 200)}`);
    await shot('07-after-delete');
  });

  await browser.close();
  const unexpected = problems.filter(p => !/favicon|Failed to load resource: the server responded with a status of 401/.test(p));
  if (unexpected.length) {
    console.log('Problems observed:\n  ' + unexpected.join('\n  '));
    process.exit(1);
  }
  console.log(`All steps passed. Output: ${OUT}`);
})().catch(() => process.exit(1));
