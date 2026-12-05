# End-to-end smoke test

`smoke.cjs` drives the real app in Chromium through the main Phase 1 journeys: register → verify e-mail → AI consent
and BYOK provider (connection test, key never shown) → DOCX import with AI extraction (fabricated items must be
dropped) → apply to profile → generate a résumé with AI polish (an invented number must be rejected by the fact guard)
→ edit a bullet with live preview → save a version → export PDF and DOCX → export account data → delete the account.
It fails on any page error, console error or HTTP 5xx from the API.

The AI provider is `stub-ai.cjs`, a deterministic OpenAI-compatible server; no real AI calls are made.
The résumé fixture is synthetic (`fixtures/make_fixture.py`).

## Run

```bash
# 1. Postgres with an empty database, e.g. careerforge_e2e (see ../../scripts/local-test-db.sh)
# 2. Firebase Auth emulator (from the careerforge/ directory)
firebase emulators:start --only auth --project demo-careerforge
# 3. API in emulator mode, allowing the local stub provider
CF_DB_URL=jdbc:postgresql://127.0.0.1:55432/careerforge_e2e CF_DB_USER=careerforge \
CF_FIREBASE_PROJECT_ID=demo-careerforge CF_KEY_ENCRYPTION_KEY=$(openssl rand -base64 32) \
java -jar ../backend/build/libs/careerforge-api.jar --careerforge.auth.emulator=true --careerforge.ai.allow-private-base-urls=true
# 4. Stub AI provider and the web app
node e2e/stub-ai.cjs 18081 &
npm start &
# 5. The test (needs the `playwright` package and Chromium)
node e2e/smoke.cjs /tmp/e2e-out
```

`pdftotext`/`pdfinfo` (poppler-utils) are used when installed to check the exported PDF's text and page count.
