#!/usr/bin/env node
// Prepares a Firebase Hosting deploy of the built web app (run after `npm run build` in web/).
//  1. Writes the runtime config (web/dist/.../config.json) for this environment.
//  2. Writes firebase.deploy.json: firebase.json with the API and auth origins added to the CSP.
// Then deploy with:  firebase deploy --only hosting --config firebase.deploy.json
//
// Environment:
//   CF_FIREBASE_CONFIG    required. Firebase web-app config as JSON (apiKey, authDomain, projectId, appId; public values)
//   CF_API_ORIGIN         origin of the API, e.g. https://api.example.com. Empty = same origin (Hosting rewrite to Cloud Run)
//   CF_AUTH_EMULATOR_URL  local development only, e.g. http://127.0.0.1:9099
//   CF_RUN_SERVICE        Plan B: Cloud Run service that serves /api/** through a Hosting rewrite (same origin;
//                         leave CF_API_ORIGIN empty). CF_RUN_REGION sets its region (default us-central1).
import { readFileSync, writeFileSync, existsSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const fail = msg => { console.error(`prepare-hosting: ${msg}`); process.exit(1); };
const origin = (name, value) => {
  if (!value) return '';
  let u;
  try { u = new URL(value); } catch { fail(`${name} is not a URL: ${value}`); }
  if (u.pathname !== '/' || u.search || u.hash) fail(`${name} must be an origin without a path: ${value}`);
  return u.origin;
};

let firebase;
try { firebase = JSON.parse(process.env.CF_FIREBASE_CONFIG ?? ''); } catch { fail('CF_FIREBASE_CONFIG must be JSON'); }
for (const k of ['apiKey', 'authDomain', 'projectId', 'appId']) if (!firebase?.[k]) fail(`CF_FIREBASE_CONFIG lacks ${k}`);
const api = origin('CF_API_ORIGIN', process.env.CF_API_ORIGIN);
const emulator = origin('CF_AUTH_EMULATOR_URL', process.env.CF_AUTH_EMULATOR_URL);
if (api.startsWith('http:') && !/^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?$/.test(api)) fail('CF_API_ORIGIN must use https');

const runService = process.env.CF_RUN_SERVICE ?? '';
if (runService && api) fail('use either CF_API_ORIGIN (separate API host) or CF_RUN_SERVICE (same-origin rewrite), not both');
if (runService && !/^[a-z]([-a-z0-9]{0,61}[a-z0-9])?$/.test(runService)) fail(`invalid Cloud Run service name: ${runService}`);

const config = JSON.parse(readFileSync(join(root, 'firebase.json'), 'utf8'));
if (runService) {
  const region = process.env.CF_RUN_REGION || 'us-central1';
  config.hosting.rewrites.unshift({ source: '/api/**', run: { serviceId: runService, region } });
  console.log(`Rewrite: /api/** -> Cloud Run ${runService} (${region})`);
}
const dist = join(root, config.hosting.public);
if (!existsSync(join(dist, 'index.html'))) fail(`no build at ${dist}; run "npm run build" in web/ first`);
writeFileSync(join(dist, 'config.json'), JSON.stringify({ apiBaseUrl: api, firebase, authEmulatorUrl: emulator }, null, 2) + '\n');

const authOrigin = `https://${firebase.authDomain}`;
for (const block of config.hosting.headers) {
  for (const h of block.headers) {
    if (h.key !== 'Content-Security-Policy') continue;
    const directives = h.value.split(';').map(s => s.trim()).filter(Boolean).map(d => d.split(/\s+/));
    const add = (name, ...sources) => {
      const d = directives.find(x => x[0] === name);
      for (const s of sources) if (s && !d.includes(s)) d.push(s);
    };
    add('connect-src', api, emulator);
    add('frame-src', authOrigin);
    h.value = directives.map(d => d.join(' ')).join('; ');
    console.log(`CSP: ${h.value}`);
  }
}
writeFileSync(join(root, 'firebase.deploy.json'), JSON.stringify(config, null, 2) + '\n');
console.log(`Wrote ${join(dist, 'config.json')} and firebase.deploy.json`);
