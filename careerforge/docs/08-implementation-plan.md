# 8. Implementation Plan, Risks & Quality Strategy

## 1. Repository layout (created in Phase 1)

```
careerforge/
├── backend/                 Gradle (Kotlin DSL), Spring Boot 4.1, Java 21
│   ├── src/main/java/com/careerforge/<modules>
│   ├── src/main/resources/{db/migration, prompts, taxonomy, templates, fonts}
│   └── src/test/{java, resources/eval}
├── web/                     Angular 22 workspace
├── infra/
│   ├── docker/              Dockerfile (multi-stage, layered jar, non-root), compose.yml (prod), compose.dev.yml
│   ├── nginx/               conf + certbot hooks
│   ├── oracle/              inspect.sh, bootstrap.sh (hardening), backup scripts
│   └── cloudrun/            Plan B service.yaml
├── firebase/                firebase.json, firestore.rules, storage.rules, .firebaserc.example
├── eval/                    golden dataset: resumes/, jds/, labels/*.json, README (licence: synthetic data only)
├── docs/                    these documents + ADRs (docs/adr/NNN-*.md)
└── .github/workflows/       ci.yml, deploy-api.yml, deploy-web.yml
```

**As built in Phase 1.** The layout differs in a few places. `firebase.json` sits at the `careerforge/` root, and
`firebase/` holds only the rules and `.firebaserc.example`. CI is one workflow at the **repository root**
(`.github/workflows/careerforge-ci.yml`), because GitHub reads workflows only from there. It contains no deploy jobs
yet. There is a `scripts/` directory (`e2e.sh`, `prepare-hosting.mjs`, `local-test-db.sh`), and the browser smoke test
lives in `web/e2e/`. Not created yet: `eval/` (golden dataset), `infra/cloudrun/` (Plan B is documented as `gcloud`
commands in `docs/deploy.md`), the Oracle `bootstrap.sh`, and the backup scripts. See
[phase-1-report.md](phase-1-report.md).

## 2. Phases

Each phase ends with a **verification gate**: all tests green, demo script run end-to-end against
docker compose, docs updated, and a short report to you listing what works, what was tested, and
known gaps. I will not mark a feature done unless it was exercised.

### Phase 1: Foundation
| Work item | Done when |
|-----------|-----------|
| Spike (day 1): Spring Boot 4.1 + Jackson 3 compatibility with PDFBox 3, POI 5, OpenHTMLtoPDF, json-schema-validator, springdoc; arm64 image build | Spike report committed (ADR-001). Incompatible libraries are replaced before building on them |
| Gradle/Angular scaffolds, Modulith verification, CI pipeline, compose dev stack | `./gradlew check` and `ng test` green in CI |
| Auth: Firebase JWT resource server, user provisioning, re-auth guard; Angular login (Google + email), interceptor, guards | Tests with locally signed JWTs (mock JWKS) for valid, expired, wrong-audience and wrong-issuer tokens |
| Data isolation framework + cross-tenant test harness | A test generates user A/B fixtures and asserts 404 for every user-owned endpoint |
| Profile CRUD (all sub-entities), experience calculator, snapshots | Unit tests for interval merging (overlaps, gaps, current, year-precision) |
| Taxonomy v1 (~800 tech skills + aliases + ambiguity rules) and matcher | Precision/recall test on labelled sentences; false-positive suite (Go/Java/JavaScript/C/C#/R/Swift/"spring" season…) |
| Document upload + extraction (PDF/DOCX), limits, zip-bomb/encryption/image-only detection | Fixture tests incl. malicious samples (zip bomb, encrypted PDF, 100-page PDF, mislabelled MIME) |
| Deterministic resume parser + AI extraction (OpenAI-compatible adapter, prompt v1, schema, grounding) + import review UI | Golden-dataset extraction tests with recorded LLM responses; grounding drops fabricated fields |
| Basic resume generator from profile (fact-ID linked) + fact guard + editor | Fact-guard tests: injected numbers, technologies or employers are rejected |
| Templates: Classic ATS, Modern minimal, Senior engineering; PDF + DOCX export | PDF text re-extracted by PDFBox matches content in order; DOCX re-read by POI matches; no tables or text boxes |
| AI provider settings (BYOK encrypted, test connection), consent, basic data export + delete | Key never appears in any API response or log (test asserts) |

### Phase 2: Resume intelligence
JD input (text/file/URL with ATS adapters + JSON-LD + SSRF guard), JD analysis + editable requirements,
validation engine (deterministic + semantic batch + grounding), scoring with weights and gates,
ATS lint, validation report UI, optimizer with accept/reject → new version, Anthropic adapter,
result cache and dedupe, matching regression suite gate in CI.

### Phase 3: Market intelligence
Source registry with ToS notes, Greenhouse/Lever/Ashby collectors + curated target list (seeded with
~50 employers per region, editable), Adzuna collector (behind a flag until its terms are reviewed),
dedupe, snapshot aggregation, limited-data rules, Mode 2 validation, market UI, gap analyzer and
roadmap, generation from title/market.

### Phase 4: Application management
Application tracker (table + board), status events, version compare (structured diff), validation
history, dashboard widgets, remaining 4 templates, style customiser.

### Phase 5: Hardening and deployment
Usage page and quotas UI, admin endpoints, Postgres RLS evaluation, performance tuning (Java 25 + AOT
cache trial, heap sizing under load test with k6), security review (OWASP ZAP baseline, dependency
audit), backup/restore drill, Oracle deployment (or Plan B), runbook, user documentation.

## 3. Quality strategy

| Layer | Tooling | Scope |
|-------|---------|-------|
| Unit | JUnit 5 + AssertJ | Date parsing, experience, taxonomy matcher, scorer, grounding, fact guard, ATS lint |
| Integration | Testcontainers Postgres, MockMvc, WireMock | Repositories, isolation, endpoints, AI adapters (incl. invalid JSON, timeouts, 429, partial output) |
| Contract | OpenAPI diff in CI | Breaking-change detection |
| Architecture | Spring Modulith verify | Module boundaries |
| Document round-trip | PDFBox/POI re-extraction | Export correctness, ATS parseability |
| Regression (matching) | `eval/` golden dataset | Precision/recall thresholds, fabricated-fact count must be 0, score drift ≤ ±2 points unless the engine version changes |
| Frontend | Vitest + Angular Testing Library; Playwright e2e | Flows J1–J6 against compose stack with a stub AI provider |
| Accessibility | axe-core in Playwright | No serious/critical violations on main screens |

**Evaluation dataset (synthetic, no real personal data):** 30 resumes (10 role families × junior /
mid / senior), 40 JDs (incl. ambiguous wording, implied skills, keyword-stuffed, prompt-injection
attempts), 120 labelled resume×JD pairs with expected per-requirement status, plus experience-
calculation edge cases (overlapping jobs, gaps, "Present", year-only dates, internships). Labels are
written by hand and reviewed. The dataset is versioned with its own changelog.

## 4. Risk register

| # | Risk | Likelihood | Impact | Mitigation |
|---|------|-----------|--------|------------|
| R1 | Oracle A1 capacity reduced or unavailable in your region ("out of capacity") | High | High | Run inspection first; Plan B/C ready; same image everywhere |
| R2 | Idle reclamation of Always Free instance | Medium | High | Realistic memory footprint; consider PAYG; backups off-box; documented rebuild in < 2 h |
| R3 | LLM fabricates or overstates evidence | High | High | Grounding verifier, fact guard, regression gate with 0 fabrications |
| R4 | Skill matching false positives/negatives (Go, R, C, Spring, "lead") | High | Medium | Ambiguity rules + context windows + labelled regression set |
| R5 | Market data too thin (especially India) or ToS changes | High | Medium | Transparent sample sizes, "limited" mode, per-source enable flags, ToS review dates |
| R6 | JD URLs on unsupported sites | High | Low | Honest 422 + paste fallback |
| R7 | OpenHTMLtoPDF fork maintenance or Jackson 3 incompatibilities | Medium | Medium | Phase 1 spike; renderer behind a `PdfRenderer` port; PDFBox-direct fallback |
| R8 | Spring Boot 4 ecosystem gaps (springdoc, Modulith, libs) | Low-Med | Medium | Spike on day 1; pin versions; drop Modulith if needed (ArchUnit fallback) |
| R9 | Small VM CPU starved by PDF rendering or parsing bursts | Medium | Medium | Semaphores, page limits, async jobs, per-user rate limits |
| R10 | AI cost overrun | Medium | Medium | Quotas, caching, BYOK, tiering, usage visibility |
| R11 | Personal-data compliance (GDPR, India DPDP Act) for a public launch | Medium | High | Export/delete, retention, consent, no training use; privacy policy before public sign-up (your decision) |
| R12 | Prompt injection via resumes/JDs | Medium | Medium | Untrusted-data framing, no tools, schema-only output, grounding, injection flags |
| R13 | Firebase plan changes (Spark limits) | Low | Medium | Only Auth + Hosting used; Hosting is replaceable by any static host |

## 5. Rough effort (single engineer-equivalent, for planning only)

| Phase | Relative size |
|-------|---------------|
| 1 Foundation | L (largest: scaffolding, auth, parsing, templates) |
| 2 Resume intelligence | L |
| 3 Market intelligence | M |
| 4 Application management | S–M |
| 5 Hardening and deployment | M |

## 6. What happens after approval

1. Apply your answers to the decisions in [README](README.md#decisions-that-need-your-approval).
2. Phase 1, step 1: the compatibility spike (ADR-001), reported back before the full build.
3. Phase 1 build with the verification gate; report with test results.
