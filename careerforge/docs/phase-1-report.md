# Phase 1 report: Foundation

Date: 2026-12-05 · Branch: `claude/exciting-rubin-n0cbc2`

## Summary

Phase 1 is implemented and verified **locally**: sign-in, the master profile, résumé import (deterministic, and
optionally AI with grounding), Résumé Studio with versioning, the AI fact guard, PDF/DOCX export, BYOK AI settings,
data export and account deletion. 177 backend tests and 19 web unit tests pass. A browser smoke test drives the whole
user journey against the production web build and the production container. It passed in five set-ups, including the
full Plan A topology with nginx and TLS.

It has **not** been deployed to Oracle Cloud, a real Firebase project or Cloud Run. Several plan items are only partly
done; they are listed under [Known gaps](#known-gaps).

## Work items against the plan's "done when"

| Work item ([plan](08-implementation-plan.md)) | Status | Evidence |
|---|---|---|
| Compatibility spike and ADR-001 | **Met, except the arm64 build** | [ADR-001](adr/001-platform-compatibility.md). Every library works on Boot 4.1 / Jackson 3; none needed replacing. Only an amd64 image was built |
| Scaffolds, Modulith verification, CI, compose dev stack | Met | `ModularityTest` passes. CI runs backend, web, browser e2e and image jobs |
| Auth: Firebase JWT, provisioning, re-auth guard, Angular login | Met | `AuthIntegrationTest`: valid, expired, wrong audience, wrong issuer, tampered and missing tokens, recent sign-in for delete. Interceptor tests: token sent only to the API; one retry with a refreshed token on 401; no retry on `reauth-required` |
| Isolation framework and cross-tenant harness | Met | `CrossTenantIsolationIntegrationTest` calls all 22 id-scoped endpoints with another user's ids → 404, plus 3 cases with ids smuggled in request bodies. The endpoint list is checked against the live route table |
| Profile CRUD, experience calculator, snapshots | **Met with a design change** | The profile is one validated document with optimistic locking, not per-section CRUD ([ADR-002](adr/002-profile-aggregate-jsonb.md)). `ExperienceCalculatorTest` (overlaps, gaps, current role, year-only dates, internships) |
| Taxonomy v1 (~800 skills) and matcher | **Partly** | **293** skills, not ~800. False-positive suite covers Go, R, Swift, C, "spring" and others, plus context rules and longest-match. No precision/recall measurement on a labelled sentence set |
| Upload and extraction with limits and malicious samples | Met | `DocumentExtractorTest`: zip bomb, non-DOCX zip, encrypted PDF, too many pages, mislabelled or legacy files, oversized file, image-only PDF, hidden text and prompt-injection flags |
| Deterministic parser, AI extraction with grounding, review UI | **Partly** | `AiImportIntegrationTest` (11 tests): consent and provider gating, schema repair, ungrounded items dropped, failure paths, BYOK cap. The tests use a stub provider with hand-written responses. There is **no golden dataset of recorded real-model responses** (`eval/` does not exist yet) |
| Generator with fact links, fact guard, editor | Met | `FactGuardTest`: injected numbers, technologies and employers rejected; word-form numbers handled. `ResumeApiIntegrationTest`: every bullet linked to a profile fact; edited text marked as the user's own; unknown fact ids rejected; the AI polish keeps guarded rewrites and falls back to the original wording |
| Three templates, PDF and DOCX export | Met | `ResumeRenderingTest`: PDF text re-extracted by PDFBox comes back in reading order; DOCX re-read by POI has the right structure and no tables or text boxes; user content is HTML-escaped |
| AI settings (BYOK encrypted, test connection), consent, export, delete | Met | The key does not appear in API responses, logs, outbound request bodies or the stored database column (asserted). Export and delete are covered by an integration test and by the browser test |

## How it was tested

**Backend:** `./gradlew check` gives 177 tests in 18 classes, 0 failures. Integration tests run against PostgreSQL 17
through Testcontainers, or a local server via `CF_TEST_DB_URL`. They also cover:

- Every `@Scheduled` maintenance task against the real schema: stale-job recovery, job purge, cache eviction and
  upload purge.
- Configuration binding with an empty configuration.
- Emulator mode refused under `prod`.
- Private-network AI endpoints refused under `prod`.

**Web:** 19 Vitest unit tests: problem parsing, API helpers, the auth interceptor, job polling, profile normalisation,
profile editor and studio logic. Production build and `npm audit` are clean.

**Browser end-to-end** (`web/e2e/smoke.cjs`, Playwright and Chromium). The test fails on any page error, any console
error, or any 5xx response from the API. It runs these steps:

1. Register.
2. Verify the e-mail address through the emulator.
3. Give AI consent, add a BYOK provider and test it. Check that the key is masked.
4. Import a DOCX with AI: two fabricated items in the stubbed model output must be dropped.
5. Confirm all items and save the profile.
6. Generate with AI polish: an injected "for 50 banks" must be rejected and must not appear in the preview.
7. Edit a bullet, see the live preview change, and save a new version.
8. Export PDF and DOCX: check the file signatures, extract the PDF text and check it is one page.
9. Export the data and check that no key is in it.
10. Delete the account, then check that sign-in fails.

It passed in five set-ups:

1. Angular dev server and the API jar.
2. Dev server and the API container.
3. Firebase Hosting emulator serving the production build with the real CSP, calling the cross-origin API container.
4. **The full Plan A topology:** Hosting emulator → nginx (TLS, HTTP/2) → API container (read-only filesystem, secrets
   as files) → PostgreSQL container, all from `infra/docker/compose.yml`.
5. `scripts/e2e.sh`, the path CI uses.

**nginx checks in set-up 4:**

- Health over HTTP/2 returns 200, and HTTP gets a 301 redirect.
- Other `/actuator/*` paths return 404; unauthenticated API calls return 401.
- CORS preflight is accepted only from the configured origin (other origins get 403).
- A 7 MB upload gets 413, and TLS 1.1 is refused.

**CI** (GitHub Actions, `careerforge-ci.yml`): all four jobs pass on GitHub's runners: backend, web, browser e2e and
container image. See [CI status](#ci-status).

## Bugs found by verification and fixed

| Found by | Problem | Fix |
|---|---|---|
| Running the packaged jar | The API crashed on start when `careerforge.limits` was absent: nested config records were `null` | `@DefaultValue` on the nested records, plus a binding test |
| Container logs | Stale-job recovery failed every minute: an untyped timestamp inside `CASE` resolved to `text`. Tests had missed it because they disable the scheduler | Explicit cast, plus a test that runs every scheduled task |
| Browser e2e | Deleting the account left the Firebase sign-in account in place | The client deletes it after the API call; e2e checks that sign-in then fails |
| Browser e2e | AI polish reported "5 bullets reworded" when nothing changed | Counts only changed lines; rejections are mentioned only when they happened |
| Screenshots | Preview had no page margins on screen; stacked form fields touched | Screen-only padding; form-field spacing |
| `npm audit` | 4 high-severity advisories in `@grpc/grpc-js` (pulled in by the Firebase SDK) | Version override; audit clean |
| Hosting emulator with the real CSP | Angular's inlined critical-CSS loader was blocked by the CSP | `inlineCritical: false` |
| Review | OpenAPI docs were public by default | Opt-in (`CF_API_DOCS`) |
| Review | The private-network AI switch (an SSRF bypass) could be set in production | The API refuses to start with it under `prod` |

## Deviations from the plan

- **Profile storage:** one JSONB document per profile with snapshots, not normalised section tables
  ([ADR-002](adr/002-profile-aggregate-jsonb.md)).
- **API surface:** whole-document profile `PUT`, synchronous JSON export, and a few added endpoints
  ([04-api-spec.md § Phase 1 as built](04-api-spec.md#phase-1-as-built)).
- **Angular API client:** hand-written, not generated from `openapi.yaml`, which is not committed yet.
- **Repository layout:** see the note in [08-implementation-plan.md](08-implementation-plan.md#1-repository-layout-created-in-phase-1).

## Known gaps

Not done:

- **Golden evaluation dataset** (`eval/`) and the extraction precision/recall gate. AI behaviour is tested only with
  stubbed responses, and output quality from real models has not been measured.
- **Taxonomy size:** 293 skills, not ~800, and no labelled precision/recall set.
- **Accessibility audit:** axe has not been run, and keyboard and screen-reader use have not been tested.
- **arm64 image build** for the Ampere VM.
- **Anthropic adapter:** Phase 2. Phase 1 supports OpenAI-compatible endpoints.
- **Automated backups and a restore drill:** Phase 5. [deploy.md](deploy.md) gives an interim manual dump.
- **Export:** JSON only. Generated documents are re-exported from their versions, not bundled.
- **OCR:** image-only PDFs are detected and reported, not read.

Not verified:

- **Real infrastructure:** Oracle VM and firewall, Let's Encrypt, a real Firebase project (Google sign-in pop-up, real
  verification and password-reset e-mails, `firebase deploy`), GHCR, Cloud Run and Neon. [deploy.md](deploy.md)
  separates what was verified locally from what was not.
- **Real AI providers:** no call to a real model has been made.
- **Breadth:** Chromium only, a single user, no load test. Memory was measured at idle after the smoke test (API
  ≈ 350–380 MiB). Parser quality on varied real-world résumés has been checked only on the fixtures.
- **Mobile:** the layout was not checked systematically at phone widths.

## CI status

[Run 47533653229](https://github.com/rohits011/rohits011/actions/runs/47533653229) on commit `fa51d93` passed:

| Job | Result |
|---|---|
| Backend (tests, modularity, jar) | passed |
| Web (unit tests, audit, build) | passed |
| End-to-end smoke (browser): `scripts/e2e.sh` with the Hosting and Auth emulators, the API jar and the stub AI provider | passed |
| Container image (build only, amd64) | passed |

The commits after it change only documentation.

## What I need from you to deploy

From [README](README.md#information-still-needed-before-deployment):

- the `inspect.sh` output from your Oracle VM, or a decision to use Plan B (Cloud Run);
- a domain for the API (Plan A);
- the Firebase project;
- which AI provider you will use first;
- whether sign-up is personal or invite-only, or public.
