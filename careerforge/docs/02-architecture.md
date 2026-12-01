# 2. System Architecture

## 1. Context diagram

```mermaid
flowchart LR
  U[User browser<br/>Angular SPA] -- HTTPS static --> FH[Firebase Hosting<br/>CDN]
  U -- Sign-in --> FA[Firebase Auth<br/>Google + Email/Password]
  U -- "HTTPS REST<br/>Bearer Firebase ID token" --> NX

  subgraph VM[Oracle Cloud VM — Docker Compose]
    NX[Nginx<br/>TLS, gzip, rate limit, body size] --> API[CareerForge API<br/>Spring Boot 4.1, Java 21<br/>single modular monolith]
    API --> PG[(PostgreSQL 17)]
    BK[Backup cron<br/>pg_dump + age encryption] --> PG
  end

  API -- "JWKS fetch (cached)" --> GK[Google securetoken JWKS]
  API -- "LLM calls (server-side keys)" --> AI1[OpenAI-compatible APIs<br/>incl. local Ollama / vLLM]
  API --> AI2[Anthropic Messages API]
  API -- "Job data (permitted APIs only)" --> JS[Greenhouse / Lever / Ashby /<br/>Workable / SmartRecruiters boards<br/>Adzuna API]
  BK --> OS[(OCI Object Storage<br/>encrypted backups)]
```

Plan B, the fallback when Oracle resources are insufficient, is the same container on Google Cloud Run
with a Neon Postgres database. See [07](07-infrastructure-deployment-cost.md#5-plan-b--fallback-deployment).

## 2. Backend: modular monolith

One deployable JAR. Modules are top-level packages. Spring Modulith's `ApplicationModules.verify()`
runs as a unit test, so illegal cross-module dependencies fail the build. Modules talk through
published service interfaces and application events, never through each other's repositories.

```
com.careerforge
├── shared/          kernel: security (JWT→UserPrincipal), ProblemDetail errors, rate limiting,
│                    crypto (AES-GCM for BYOK keys), ids (UUIDv7), clock, pagination
├── identity/        User, UserSettings, consent, account export/delete, retention policies
├── taxonomy/        skill taxonomy (versioned JSON resource), alias matcher, normaliser,
│                    ambiguity rules (Go/R/C/Swift/Spring…), seniority lexicon
├── documents/       upload validation, PDF/DOCX text extraction, section splitter,
│                    date parser, contact/link extractor, sanitisation
├── profile/         CareerProfile + children, career tracks, snapshots, experience calculator
├── ai/              AIProvider port, adapters (openai-compatible, anthropic), model router,
│                    prompt registry (versioned), JSON schema validation, retry/repair,
│                    result cache, usage log, quotas
├── jobs/            JobDescription, requirements, URL fetch (SSRF-safe), ATS adapters,
│                    JSON-LD extraction, JD analysis orchestration
├── resume/          Resume, ResumeVersion, generator, templates, renderer (PDF/DOCX), diff
├── matching/        validation engine: deterministic matcher, semantic assessor,
│                    grounding verifier, scorer, ATS linter, reports
├── optimizer/       suggestion generation, fact guard, apply/reject → new version
├── market/          MarketSource registry, collectors, dedupe, aggregation, snapshots
├── gaps/            gap classification, roadmap generation
├── applications/    JobApplication tracker, status history
├── dashboard/       read-model queries for widgets
└── jobsrunner/      Postgres-backed background job queue (SKIP LOCKED), virtual-thread workers
```

### Layering inside each module (hexagonal-lite)

```
api/        @RestController + request/response DTOs (records) + validation
app/        use-case services, transactions, authorisation checks
domain/     entities/records, domain services (pure Java, no Spring)
infra/      JPA entities/repositories (adapters for domain ports), HTTP clients
```

Domain ports (e.g. `ProfileRepository`) are interfaces. The JPA adapter implements them. Swapping to
Firestore or another store means writing new adapters without touching use cases. This is the
"persistence behind repository interfaces" requirement.

## 3. Technology choices

| Concern | Choice | Version line* | Why / alternatives rejected |
|---------|--------|---------------|-----------------------------|
| Language | Java | 21 LTS (25 LTS runtime evaluated in Phase 5) | Requested; JDK 21 available in CI; 25 gives compact object headers (smaller heap) |
| Framework | Spring Boot | 4.1.x | 3.5 OSS support ended 2026-06-30. 4.x keeps the Java 17+ baseline, Jakarta EE 11, Jackson 3 |
| Module boundaries | Spring Modulith | 2.x (Boot-4 line) | Build-time verification of module boundaries; event publication registry |
| Web | Spring MVC + virtual threads | — | Blocking I/O to LLMs is simple with virtual threads; no reactive complexity |
| Security | Spring Security OAuth2 Resource Server | — | Validates Firebase ID tokens as standard JWTs (issuer `https://securetoken.google.com/<project>`, audience = project ID, Google JWKS). **Avoids firebase-admin** (pulls gRPC + Google Cloud libraries, roughly 40–60 MB more heap) |
| Persistence | PostgreSQL + Spring Data JPA (Hibernate 7) + Flyway | PG 17 | Relational integrity + JSONB for flexible structures; Flyway for migrations |
| Cache | Caffeine (in-proc) + `ai_result_cache` table | — | No Redis process on a small VM |
| Rate limit | Bucket4j (Caffeine-backed) + Nginx `limit_req` | — | Two layers: per-user (app) and per-IP (edge) |
| Background jobs | Own Postgres job table + virtual-thread pollers | — | JobRunr/Quartz are heavier than needed; at-least-once with idempotent handlers |
| PDF parse | Apache PDFBox | 3.0.x | Requested; temp-file-backed memory settings for large docs |
| DOCX parse/generate | Apache POI (XWPF) | 5.x | Requested; ZipSecureFile limits against zip bombs |
| PDF generate | OpenHTMLtoPDF (community fork, PDFBox 3 backend) | 1.1.x | HTML/CSS templates → tagged, text-selectable PDF with embedded fonts. Fallback: direct PDFBox layout if the fork stalls (risk R7) |
| HTML templating | Thymeleaf (templates only, not page rendering) | — | Same template model for PDF and preview |
| HTML parsing (URL import) | jsoup | 1.x | JSON-LD extraction, readable text, sanitisation |
| JSON schema | networknt json-schema-validator (or Bean Validation fallback) | — | Validate every LLM output before mapping; compatibility with Jackson 3 checked in Phase 1 spike |
| API docs | springdoc-openapi | Boot-4 line | Generated OpenAPI 3.1 contract; frontend client generated from it |
| Frontend | Angular (standalone, signals, zoneless) | 22.x | Requested; zoneless is default since v21 |
| UI kit | Angular Material 3 + CDK, custom design tokens | 22.x | Accessible primitives; restyled for a Linear/Vercel feel |
| Charts | Apache ECharts (modular imports) via a small in-house directive | 6.x | Radar/heatmap/sankey support; no dependency on a wrapper library's release cadence |
| Auth client | Firebase JS SDK (modular) used directly | 12.x | Avoids `@angular/fire` lagging Angular majors |
| Testing (BE) | JUnit 5, AssertJ, Testcontainers (Postgres), WireMock (LLM + job APIs), ArchUnit/Modulith | — | — |
| Testing (FE) | Vitest (Angular default runner) + Playwright e2e | — | Playwright already available in CI images |

\*Version lines verified by web search on 2026-12-01. Exact patch versions are pinned in Phase 1 and
recorded in `gradle/libs.versions.toml` and `package.json`.

## 4. Request flow (synchronous vs asynchronous)

| Operation | Mode | Reason |
|-----------|------|--------|
| CRUD (profile, applications, settings) | Sync | Fast |
| Upload + deterministic extraction | Sync (≤ 3 s budget) | Shows parsed text immediately |
| AI extraction / JD analysis / generation / validation (semantic) / optimisation | **Async job** → `202 {jobId}`; client polls `GET /api/v1/jobs/{id}` | LLM latency is 5–60 s; avoids holding Nginx/upstream timeouts; enables dedupe |
| Market collection | Async, scheduled + on-demand, low priority | Rate-limited external APIs |
| PDF/DOCX export | Sync, max 2 concurrent renders (semaphore) | CPU-bound; bounded to protect a small VM |

Async jobs are idempotent by `dedupe_key = sha256(user, task, normalised input, prompt version)`.
A duplicate submission returns the existing job.

## 5. Cross-cutting concerns

- **AuthN:** a Bearer Firebase ID token on every `/api/**` call. Spring Security validates the
  signature (cached JWKS), `iss`, `aud`, `exp`, `auth_time`. On the first request a `users` row is
  created, keyed by `firebase_uid`.
- **AuthZ:** every user-owned aggregate carries `user_id`. Application services load through
  `findByIdAndUserId`. A missing row returns 404, never 403, so the existence of other users' data is
  not leaked. Integration tests cover cross-user access for every endpoint (§ QA). Postgres RLS is
  evaluated as defence-in-depth in Phase 5.
- **Sensitive operations** (delete account, export, change BYOK key) require `auth_time` ≤ 5 minutes,
  otherwise the API returns `401 reauth_required`.
- **Errors:** RFC 9457 `application/problem+json` with stable `type` URIs and a request ID.
- **Logging:** JSON logs. Bodies are never logged. Resume and JD text never appear in logs. AI usage
  log stores token counts and hashes, not content.
- **Config:** Spring profiles `local`, `test`, `prod`. Secrets only from environment or a mounted file
  (`/run/secrets`). The 12-factor style allows the same image for Plan A and Plan B.

## 6. Frontend architecture

```
web/src/app
├── core/          auth (Firebase SDK wrapper, ID-token interceptor, guards), api client
│                  (generated from OpenAPI), error handling, theme service, job poller
├── shared/        ui primitives (empty state, skeleton, score ring, evidence chip,
│                  diff viewer, requirement table), pipes, echarts directive
├── features/
│   ├── dashboard/
│   ├── profile/           (editor, import wizard, provenance review)
│   ├── studio/            (generator form, editor, live preview, template customiser)
│   ├── validate/          (mode select, report, ATS lint)
│   ├── jobs/              (JD analyzer, structured JD editor)
│   ├── optimizer/         (suggestion review)
│   ├── market/
│   ├── gaps/
│   ├── applications/      (table + board, version compare)
│   └── settings/          (account, AI providers, usage, privacy)
└── app.routes.ts          lazy routes per feature
```

State lives in signal-based feature stores (services). No NgRx: the scope does not need it.
Resume preview reuses backend-rendered HTML from the same Thymeleaf template as the PDF, so the
preview matches the export exactly.
