# Local development setup

Everything runs on a laptop without any cloud account: PostgreSQL in Docker, the Firebase Auth **emulator** for
sign-in, and the API and web app from source. AI features are optional; you can point them at any
OpenAI-compatible endpoint, including a local one.

## Prerequisites

| Tool | Version | Used for |
|------|---------|----------|
| JDK | 21 | API (`backend/`, Gradle wrapper included) |
| Node.js | 22 | Web app (`web/`), Firebase CLI |
| Docker | 24+ | Local PostgreSQL; backend tests use Testcontainers when `CF_TEST_DB_URL` is not set |
| firebase-tools | 15.x (`npm i -g firebase-tools`) | Auth emulator (no Firebase project or login needed) |

## 1. Database

```bash
docker compose -f infra/docker/compose.dev.yml up -d      # postgres:17 on 127.0.0.1:5432, user/password careerforge
```

Without Docker, `source scripts/local-test-db.sh` starts a throwaway PostgreSQL from a local installation
(port 55432) and exports `CF_TEST_DB_URL` for the tests.

## 2. Sign-in

Start the Auth emulator from the `careerforge/` directory:

```bash
firebase emulators:start --only auth --project demo-careerforge
```

`web/public/config.json` already points the web app at it. The API must accept the emulator's unsigned tokens, which
is a development-only switch (`careerforge.auth.emulator=true`); the API refuses to start with it under the `prod`
profile.

To use a real Firebase project instead: enable the Google and Email/Password providers, add `localhost` to the
authorised domains, put the web-app config into `web/public/config.json` (remove `authEmulatorUrl`), and run the
API without the emulator switch, with `CF_FIREBASE_PROJECT_ID` set to the project id.

## 3. API

```bash
cd backend
export CF_DB_URL=jdbc:postgresql://localhost:5432/careerforge CF_DB_USER=careerforge CF_DB_PASSWORD=careerforge
export CF_FIREBASE_PROJECT_ID=demo-careerforge
export CF_KEY_ENCRYPTION_KEY=$(openssl rand -base64 32)    # keep it stable if you want stored API keys to stay readable
./gradlew bootRun --args='--careerforge.auth.emulator=true'
```

Flyway creates the schema on start. Health: <http://localhost:8080/actuator/health>.
Set `CF_API_DOCS=true` (and `CF_SWAGGER_UI=true`) for the OpenAPI document at `/v3/api-docs` and Swagger UI.

## 4. Web app

```bash
cd web
npm ci
npm start          # http://localhost:4200 — /api is proxied to http://127.0.0.1:8080
```

Create an account on the sign-in page. The emulator "sends" the verification e-mail to its own log; open the link
printed in the emulator output (or `GET http://127.0.0.1:9099/emulator/v1/projects/demo-careerforge/oobCodes`), then
click **I have verified** in the app.

## 5. AI (optional)

AI features need a verified e-mail, consent in **Settings**, and a provider. Add your own provider in
**Settings → Your AI providers** (any OpenAI-compatible base URL, two model names and your key). Keys are encrypted
with `CF_KEY_ENCRYPTION_KEY` and are never shown again.

Provider URLs must be public HTTPS addresses. For a local model server (for example Ollama at
`http://localhost:11434/v1`) start the API with `--careerforge.ai.allow-private-base-urls=true`; this switch is for
development and tests only, and the API refuses to start with it under the `prod` profile.

A platform-wide provider (paid by the operator, subject to the daily token quota) can be configured instead:

```yaml
careerforge:
  ai:
    platform-providers:
      - name: main
        base-url: https://api.example.com/v1
        api-key: ${CF_PLATFORM_AI_KEY}
        model-small: <small model>
        model-large: <large model>
        supports-json-schema: true
```

## Tests

```bash
cd backend && ./gradlew check                  # unit + integration (Testcontainers, or CF_TEST_DB_URL) + modularity
cd web && npx ng test --watch=false            # Vitest unit tests
```

Browser end-to-end smoke test (production web build behind the Hosting emulator with the real CSP, API jar in
emulator mode, deterministic stub AI provider):

```bash
cd backend && ./gradlew bootJar && cd ../web && npm run build && cd ..
docker compose -f infra/docker/compose.dev.yml exec db createdb -U careerforge careerforge_e2e   # any EMPTY database
CF_DB_URL=jdbc:postgresql://localhost:5432/careerforge_e2e CF_DB_USER=careerforge CF_DB_PASSWORD=careerforge \
  scripts/e2e.sh /tmp/e2e-out
```

It needs `npx playwright install chromium` once. Screenshots, downloads and logs land in the output directory.
See [web/e2e/README.md](../web/e2e/README.md).

## Configuration reference

| Variable / property | Default | Meaning |
|---------------------|---------|---------|
| `CF_DB_URL`, `CF_DB_USER`, `CF_DB_PASSWORD` | `jdbc:postgresql://localhost:5432/careerforge`, `careerforge`, empty | Database |
| `CF_FIREBASE_PROJECT_ID` | — | Required. Firebase project whose ID tokens are accepted (audience and issuer) |
| `CF_KEY_ENCRYPTION_KEY` | — | Base64 AES-256 key for BYOK API keys at rest |
| `CF_CORS_ORIGINS` | `http://localhost:4200` | Comma-separated web origins allowed to call the API |
| `CF_AI_DAILY_TOKENS` | `200000` | Per-user daily token quota on platform providers (BYOK is limited only by the user's own cap) |
| `CF_AI_JOBS_PER_HOUR` | `30` | Per-user AI job rate limit |
| `CF_API_DOCS`, `CF_SWAGGER_UI` | `false` | OpenAPI document and Swagger UI |
| `PORT` | `8080` | HTTP port |
| `careerforge.auth.reauth-max-age` | `5m` | Recent sign-in required for data export and account deletion |
| `careerforge.limits.*` | 5 MB upload, 10 pages, 50 000 chars, 120 req/min, 2 concurrent PDF renders | Abuse and resource limits |
| `careerforge.jobs.enabled` | `true` | Background job worker (tests disable it and drain the queue explicitly) |
| `careerforge.auth.emulator` | `false` | Accept Auth-emulator tokens. Development only; refused under the `prod` profile |
| `careerforge.ai.allow-private-base-urls` | `false` | Allow `http` and private-network AI endpoints. Development only; refused under the `prod` profile |

In containers, secrets can be supplied as files instead of environment variables through Spring Boot's config tree
(`SPRING_CONFIG_IMPORT=optional:configtree:/run/secrets/`, one file per property, e.g.
`/run/secrets/spring.datasource.password`); see [deploy.md](deploy.md).
