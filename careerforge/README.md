# CareerForge AI

A résumé workspace built around one rule: **every line of a generated résumé traces back to something the user
actually said about themselves.** Users keep one master career profile, import existing résumés into it, and generate
tailored résumés from it. AI is optional and is used to read and reword, never to invent experience.

**Status: Phase 1 (Foundation) is implemented and verified locally. It has not been deployed yet.** See the
[Phase 1 report](docs/phase-1-report.md) for what works, how it was tested and the known gaps.

## What Phase 1 does

- **Sign-in** with Firebase Auth (Google, or e-mail and password with verification). The API verifies Firebase ID
  tokens itself. Exporting data and deleting the account require a recent sign-in.
- **Master career profile:** contact details, summary, employments with achievements, skills (matched against a skill
  taxonomy), education, certifications and projects. Experience is calculated from dates, with overlapping jobs
  counted once. Concurrent edits are detected.
- **Résumé import (PDF/DOCX)** with a deterministic parser. Optional AI extraction drops anything not found in the
  document (grounding). Imported items are marked *unconfirmed* until the user reviews them.
- **Résumé Studio:** generate a résumé from the profile with three ATS-safe templates, design controls and a live
  preview. Edits are saved as immutable versions. Optional AI polish rejects any rewording that adds facts not in the
  profile. Export to PDF and DOCX.
- **AI on the user's terms:** explicit consent, bring-your-own-key for any OpenAI-compatible provider (keys encrypted
  at rest, never returned), optional operator-paid providers with quotas, and a usage view.
- **Data rights:** full JSON export, account deletion, and configurable retention of uploaded files.

The modules for job-description analysis, validation and scoring, the optimiser, market intelligence, gap analysis
and the application tracker are Phases 2–5 of the [plan](docs/08-implementation-plan.md).

## Layout

```text
careerforge/
├── backend/      Spring Boot 4.1 / Java 21 modular monolith: ai, documents, identity, jobs, profile, resume, shared, taxonomy
├── web/          Angular 22 app (Material, signals, zoneless); web/e2e holds the browser smoke test
├── infra/        Dockerfile, compose files, nginx template, Oracle inspection script
├── firebase/     Firestore/Storage deny-all rules, .firebaserc example (firebase.json is at this level)
├── scripts/      e2e.sh, prepare-hosting.mjs, local-test-db.sh
└── docs/         design documents, ADRs, setup, deployment, Phase 1 report
```

CI: [`.github/workflows/careerforge-ci.yml`](../.github/workflows/careerforge-ci.yml) at the repository root runs
backend tests, web tests, the npm audit and build, the browser end-to-end smoke test and a container build.

## Quick start

Everything runs locally against the Firebase Auth emulator, so no cloud account is needed:

```bash
docker compose -f infra/docker/compose.dev.yml up -d                  # PostgreSQL
firebase emulators:start --only auth --project demo-careerforge       # sign-in
# API and web app: see docs/setup.md
```

Full instructions: [docs/setup.md](docs/setup.md). Deployment: [docs/deploy.md](docs/deploy.md).

## Ground rules the code enforces

- No fabricated qualifications. AI output is checked against the source document or the profile, and unsupported
  items are dropped or rejected with a visible count.
- No score is presented as a prediction of hiring outcomes. Scoring arrives in Phase 4 with that wording built in.
- No scraping that violates a site's terms. Market data in Phase 3 uses permitted APIs only.
- Users' data stays theirs. Every query is scoped to the signed-in user, and another user's id returns `404`. A test
  covers every endpoint that takes an id.
