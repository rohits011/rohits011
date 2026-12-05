#!/usr/bin/env bash
# Starts a local stack and runs the browser smoke test (web/e2e/smoke.cjs). Used by CI; works locally too.
#   Firebase Auth + Hosting emulators (production web build, real CSP) · API jar in emulator mode · stub AI provider
# Prerequisites: backend/build/libs/careerforge-api.jar, web/dist (npm run build), `npm ci` in web/ (Playwright +
# Chromium), firebase-tools on PATH, and an EMPTY Postgres database given by CF_DB_URL (+ CF_DB_USER, CF_DB_PASSWORD).
# Usage: scripts/e2e.sh [output-dir]
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
OUT=$(mkdir -p "${1:-$ROOT/e2e-out}" && cd "${1:-$ROOT/e2e-out}" && pwd)
: "${CF_DB_URL:?set CF_DB_URL to an empty database}"

pids=()
cleanup() { for p in "${pids[@]}"; do kill "$p" 2>/dev/null || true; done; wait 2>/dev/null || true; }
trap cleanup EXIT

CF_FIREBASE_CONFIG='{"apiKey":"demo-key","authDomain":"demo-careerforge.firebaseapp.com","projectId":"demo-careerforge","appId":"demo-app"}' \
CF_API_ORIGIN=http://localhost:8080 CF_AUTH_EMULATOR_URL=http://127.0.0.1:9099 node "$ROOT/scripts/prepare-hosting.mjs" > /dev/null

(cd "$ROOT" && exec firebase emulators:start --only auth,hosting --project demo-careerforge --config firebase.deploy.json) \
  > "$OUT/emulators.log" 2>&1 & pids+=($!)
CF_FIREBASE_PROJECT_ID=demo-careerforge CF_KEY_ENCRYPTION_KEY=$(openssl rand -base64 32) CF_CORS_ORIGINS=http://localhost:5002 \
  java -jar "$ROOT/backend/build/libs/careerforge-api.jar" \
  --careerforge.auth.emulator=true --careerforge.ai.allow-private-base-urls=true > "$OUT/api.log" 2>&1 & pids+=($!)
node "$ROOT/web/e2e/stub-ai.cjs" 18081 > "$OUT/stub.log" 2>&1 & pids+=($!)

wait_for() {
  for _ in $(seq 1 120); do curl -sf --noproxy '*' -o /dev/null "$1" && return 0; sleep 1; done
  echo "Timed out waiting for $1"; tail -20 "$OUT"/*.log; return 1
}
wait_for http://localhost:8080/actuator/health
wait_for http://127.0.0.1:9099/
wait_for http://localhost:5002/
wait_for http://127.0.0.1:18081/health

cd "$ROOT/web"
E2E_BASE=http://localhost:5002 node e2e/smoke.cjs "$OUT"
