# 1. Product Requirement Document — CareerForge AI

## 1. Problem

Candidates tailor resumes by hand for each role. They cannot tell objectively which requirements their
resume actually demonstrates, and generic AI resume tools invent experience. Recruiters and ATS
filters penalise both weak evidence and fabricated claims.

## 2. Product vision

CareerForge AI is an **evidence-first** career workspace. One verified master profile feeds tailored,
ATS-safe resumes. Every score is explainable and traceable to evidence, and every AI suggestion needs
the candidate's approval. Market insights come only from data whose source and date are shown.

### Product principles (non-negotiable)

| Principle | Concrete rule |
|-----------|---------------|
| Evidence over eloquence | Every resume claim maps to a profile fact. Unmapped AI text cannot enter a final resume |
| Explainability | Every score shows its formula, weights, per-requirement status and evidence quote |
| Honesty about limits | No claims about ATS ranking or hiring probability. Market views show sample size and source dates, or "insufficient data" |
| Deterministic first | LLM calls only where semantics are required. Results are cached and deduplicated |
| Privacy by default | Raw uploads are deleted after parsing (configurable). Logs carry no resume text. The UI shows the third-party AI data flow before first use |
| Cheap to run | One backend process, one database, $0 infrastructure baseline |

## 3. Personas

| Persona | Need | Primary modules |
|---------|------|-----------------|
| P1: IC software engineer (2–8 yrs) applying broadly | Fast tailoring per JD, keyword coverage | Studio, Validate, Optimizer |
| P2: Senior/lead engineer moving to architect/EM | Show leadership and architecture evidence; find gaps | Validate (title mode), Gap Analyzer |
| P3: Career switcher (e.g. QA → SDET, backend → ML) | Learn which skills are missing and what to learn first | Market Intel, Gap Analyzer |
| P4: Non-technical professional (future) | Same workflow with a non-tech taxonomy | Profile, Studio |

## 4. User journeys

### J1: First run, import an existing resume (Definition of Success, steps 1–2)
1. Sign in with Google or email → consent screen explaining what is sent to the configured AI provider.
2. Upload a PDF/DOCX (≤ 5 MB). The file is validated, then text is extracted (PDFBox/POI).
3. Deterministic section splitter → AI structured extraction → schema validation → grounding check.
   Every extracted field must quote source text, or it is flagged.
4. Review screen: extracted profile on the left, source text with highlighted provenance on the right.
   Flagged items are marked "needs confirmation".
5. The user edits and confirms → master profile v1 is saved. The raw file is deleted, per retention settings.

### J2: Tailor a resume to a pasted JD (steps 3–10)
1. Job Analyzer: paste text, upload a file, or give a URL. URL fetch is supported for known ATS hosts
   and JSON-LD JobPosting pages; anything else gets "please paste the JD".
2. Structured JD shown as an editable form: requirements with category
   (mandatory/preferred/bonus/implied), weight, and hard-requirement flag. The user adjusts and confirms.
3. Resume Studio: choose profile, JD, length, and template → generate. The generator may only *select
   and rephrase* profile facts. Each bullet stores the profile fact IDs it derives from.
4. Validation runs automatically → score, coverage, hard-requirement gates, evidence.
5. Optimizer lists suggestions (original / suggested / reason / requirement / needs-confirmation).
   The user accepts or rejects each one. A suggestion that introduces a new fact asks the user to add
   it to the profile first.
6. Export PDF/DOCX → a ResumeVersion is saved with full provenance → optionally linked to an Application.

### J3: Validate an existing resume against a job title (no JD)
1. Validate → Mode 2 → title "Senior Backend Engineer", level, location, industry.
2. The system loads the latest MarketSnapshot for that query. If none exists or it is stale, it offers
   to build one, which runs as a background job.
3. The requirement set comes from observed skill frequencies (≥ threshold) plus explicitly labelled
   AI-inferred expectations.
4. The report shows sample size, sources, collection dates, and a "limited data" banner when N < 30.

### J4: Gap analysis and roadmap
1. Choose a target title, or a JD → the Gap Analyzer compares the profile with the requirement set.
2. Output: possessed / needs stronger evidence / missing, each with a priority tier, plus project ideas,
   certifications, and a sequenced roadmap with effort estimates (AI-estimated, labelled as such).

### J5: Track applications and compare versions
1. Applications board: create from a generated resume, set status, link, date, and notes.
2. Compare two ResumeVersions: side-by-side diff of text and section order, plus a score delta if both
   were validated against the same JD.

### J6: Account control
1. Settings → Export my data (JSON + generated documents ZIP) or Delete account. Deletion needs
   recent re-authentication, purges all rows, then deletes the Firebase user.

## 5. Functional requirements

IDs are referenced by tests and the implementation plan. Priority: **M** = must, **S** = should, **C** = could.

### A. Career profile
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-A1 | CRUD for contact, headline, summary, employment, achievements, skills, education, certifications, projects, links, preferences | M | 1 |
| FR-A2 | Import PDF/DOCX → structured draft with per-field provenance (source snippet) | M | 1 |
| FR-A3 | Deterministic parse fallback (sections, dates, emails, links, skills via taxonomy) when no AI provider is configured | M | 1 |
| FR-A4 | Total experience computed from employment intervals, with overlaps merged | M | 1 |
| FR-A5 | Skill history: first used / last used / years derived from linked employments and projects | S | 1 |
| FR-A6 | Multiple career tracks (e.g. "Backend", "Engineering Manager"), each with a selection of facts and a headline | S | 1 |
| FR-A7 | Profile versioning: an immutable snapshot is captured whenever a resume is generated | M | 1 |
| FR-A8 | Every fact has `verification_status` (user_confirmed / imported_unconfirmed) | M | 1 |

### B. Resume Studio
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-B1 | Generate from: master profile, existing resume, JD, title, company+title, market snapshot | M | 1 (profile) / 2 (JD) / 3 (market) |
| FR-B2 | Options: target title, level, length (1/2 pages), template, section order | M | 1 |
| FR-B3 | Seven templates; default single-column ATS-safe; font, spacing, accent, heading style customisable | M | 1 (3 templates) / 4 (all 7) |
| FR-B4 | Rich editor for generated content, with bullet ↔ source-fact linkage shown | M | 1 |
| FR-B5 | Export PDF (text-selectable, embedded fonts, no images for text) and DOCX (real paragraphs and lists, no text boxes or tables) | M | 1 |
| FR-B6 | Generation never introduces facts that are not in the profile snapshot (enforced in code, see AI doc §6) | M | 1 |

### C. Job Description Analyzer
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-C1 | Input via text, PDF, DOCX, URL | M | 2 |
| FR-C2 | URL: Greenhouse/Lever/Ashby/Workable/SmartRecruiters adapters + schema.org JobPosting JSON-LD + readable-text extraction; otherwise show "paste the JD" | M | 2 |
| FR-C3 | Extract title, company, location, employment type, seniority, years, salary, education, certifications, responsibilities, skills | M | 2 |
| FR-C4 | Requirement classification: mandatory / preferred / bonus / implied; importance weight 1–5; hard-requirement flag | M | 2 |
| FR-C5 | Editable structured JD before downstream use; edits are versioned | M | 2 |
| FR-C6 | Cache by normalised-text hash: an identical JD is never re-analysed | M | 2 |

### D. Validation engine
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-D1 | Mode 1: resume vs JD | M | 2 |
| FR-D2 | Mode 2: resume vs title + market snapshot | M | 3 |
| FR-D3 | Per-requirement status: Demonstrated / Partially / Not demonstrated / Unverified, with evidence quote and location | M | 2 |
| FR-D4 | Distinguish "missing from profile" from "in profile but not in this resume" | M | 2 |
| FR-D5 | Score /100 with configurable category weights; absent categories redistributed; formula shown | M | 2 |
| FR-D6 | Hard requirements reported as a separate gate list (met / not met / unknown) | M | 2 |
| FR-D7 | ATS lint: parseable text, single column, standard headings, date consistency, no tables or images for text, contact info present, length | M | 2 |
| FR-D8 | Disclaimer on every report: the score is a relevance heuristic, not a predictor | M | 2 |

### E. Optimizer
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-E1 | Suggestions with original, suggested, reason, addressed requirement, needs-confirmation flag | M | 2 |
| FR-E2 | Per-suggestion accept/reject; accepted changes create a new ResumeVersion | M | 2 |
| FR-E3 | A suggestion that references unknown facts is blocked from auto-apply and routed to "add to profile" | M | 2 |

### F. Market Intelligence
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-F1 | Query by title, level, location (India/USA/UK/Europe/other), industry, date range | M | 3 |
| FR-F2 | Collectors only for permitted sources; each source has recorded ToS notes, rate limit, attribution | M | 3 |
| FR-F3 | Deduplicate postings (company + normalised title + location + text simhash) | M | 3 |
| FR-F4 | Deterministic stats: top skills, co-occurrence pairs, experience distribution, salary (only from structured, non-predicted fields) | M | 3 |
| FR-F5 | Trends only when ≥ 2 comparable snapshots ≥ 28 days apart, each with N ≥ 30 | M | 3 |
| FR-F6 | Observed data and AI interpretation shown in visually distinct, labelled sections | M | 3 |

### G. Gap Analyzer
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-G1 | Possessed / needs evidence / missing; priority Essential/High/Medium/Optional | M | 3 |
| FR-G2 | Roadmap: sequence, effort estimate, suggested projects and certifications; job requirements separated from market trends | M | 3 |

### H. History & applications
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-H1 | Store resume versions, JDs, validations, and applications with the listed statuses | M | 4 |
| FR-H2 | Version comparison (text diff + score delta) | M | 4 |
| FR-H3 | Dashboard widgets as specified | M | 4 |

### S. Settings, AI configuration, account
| ID | Requirement | P | Phase |
|----|-------------|---|-------|
| FR-S1 | AI providers: enable/disable, base URL, model per tier, BYOK key (write-only), test connection | M | 1 (basic) / 5 (full) |
| FR-S2 | Usage page: tokens and estimated cost per day and per task, quota remaining | M | 5 |
| FR-S3 | Data export, account deletion, retention settings, AI data-flow consent | M | 1 (delete/export basic) / 5 |

## 6. Non-functional requirements

| ID | Area | Requirement |
|----|------|-------------|
| NFR-1 | Footprint | Backend RSS ≤ 768 MB under normal load; whole stack (app + Postgres + Nginx) ≤ 1.5 GB |
| NFR-2 | Latency | Non-AI API p95 ≤ 300 ms on 1 A1 OCPU; PDF export p95 ≤ 2 s; AI calls async, with progress after 2 s |
| NFR-3 | Throughput | Designed for ≤ 500 registered users and ≤ 20 concurrent; scale-up path documented |
| NFR-4 | Availability | Best-effort single VM; nightly encrypted backups; RPO 24 h, RTO 2 h |
| NFR-5 | Security | OWASP ASVS L2 controls relevant to the stack; every endpoint authorised; user-scoped queries; secrets only server-side |
| NFR-6 | Privacy | No resume text in logs; raw upload retention default 0 days; export and delete within the app; no training use |
| NFR-7 | Accessibility | WCAG 2.2 AA: keyboard navigable, visible focus, contrast ≥ 4.5:1, ARIA on charts (table fallback) |
| NFR-8 | Explainability | Every score reproducible from stored inputs + weights + engine version |
| NFR-9 | Portability | No provider lock-in for AI; DB behind repository ports; Docker image runs on arm64 and amd64 |
| NFR-10 | Cost | $0 infrastructure baseline; AI spend capped per user per day; cache-hit rate visible |
| NFR-11 | Observability | Structured JSON logs, Actuator health/metrics, AI usage log, request IDs |
| NFR-12 | Quality | ≥ 80 % line coverage on scoring, parsing, and taxonomy; matching regression suite gated in CI |

## 7. Out of scope (initially)

Auto-applying to jobs, browser extensions, recruiter-side features, cover letters (could be added in
Phase 4+), OCR for scanned PDFs (detected and reported as "image-only PDF, please upload a text PDF
or DOCX"), payments.

## 8. Success metrics

- The import → tailored resume → export flow completes in < 10 minutes for a first-time user.
- 0 fabricated facts in the evaluation dataset (hard gate).
- Skill matching precision ≥ 0.95, recall ≥ 0.90 on the labelled dataset.
- Experience calculation exact (±0 months) on all dataset cases.
- AI cache-hit rate ≥ 40 % for JD analysis after the first month (observed, not promised).
