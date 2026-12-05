# 3. Data Model (PostgreSQL 17)

Conventions:
- Primary keys are `uuid`, generated as UUIDv7 in the application (time-ordered, index-friendly).
- Every user-owned table has `user_id uuid not null references users(id) on delete cascade` and an
  index whose leading column is `user_id`. Account deletion is one `DELETE FROM users`.
- `created_at`/`updated_at timestamptz`, and `version int` for optimistic locking on mutable aggregates.
- JSONB only for structures that are read and written as a unit (rendered resume content, AI raw
  results, stats). Queryable facts are relational.
- Enum-like columns are `text` + `CHECK`, which is easier to migrate than PG enums.

This is the logical schema. Phase migrations (`V1__…sql`, …) implement it incrementally.

> **Phase 1 deviation.** The profile is stored as one validated JSONB document per profile
> (`career_profiles.content`) with `profile_snapshots`, and the skill taxonomy is a versioned resource file rather than
> the `skills` / `skill_relations` tables. The `employments`, `achievements`, `profile_skills`, `educations`,
> `certifications`, `projects` and `career_tracks` tables below were **not** created. The reasons and the consequences
> are in [ADR-002](adr/002-profile-aggregate-jsonb.md). The implemented schema is
> `backend/src/main/resources/db/migration/V1__foundation.sql`.

## ER overview

```mermaid
erDiagram
  users ||--o| user_settings : has
  users ||--o{ career_profiles : owns
  career_profiles ||--o{ employments : has
  employments ||--o{ achievements : has
  career_profiles ||--o{ profile_skills : has
  skills ||--o{ profile_skills : "normalised as"
  career_profiles ||--o{ educations : has
  career_profiles ||--o{ certifications : has
  career_profiles ||--o{ projects : has
  career_profiles ||--o{ career_tracks : has
  career_profiles ||--o{ profile_snapshots : "frozen as"
  users ||--o{ resumes : owns
  resumes ||--o{ resume_versions : has
  resume_versions }o--|| profile_snapshots : "generated from"
  resume_versions }o--o| job_descriptions : "targets"
  users ||--o{ job_descriptions : owns
  job_descriptions ||--o{ job_requirements : has
  resume_versions ||--o{ resume_validations : "validated by"
  resume_validations ||--o{ requirement_assessments : has
  resume_validations ||--o{ optimization_suggestions : yields
  users ||--o{ skill_gap_reports : owns
  skill_gap_reports ||--o{ skill_gaps : has
  market_snapshots ||--o{ market_postings : aggregates
  market_sources ||--o{ market_postings : provides
  users ||--o{ job_applications : tracks
  job_applications ||--o{ application_events : has
  users ||--o{ ai_usage_logs : incurs
```

## DDL (logical)

```sql
-- ===== identity =====
create table users (
  id uuid primary key,
  firebase_uid text not null unique,
  email text,                          -- copied from token for display; not used for auth
  display_name text,
  status text not null default 'active' check (status in ('active','suspended')),
  created_at timestamptz not null, last_seen_at timestamptz
);

create table user_settings (
  user_id uuid primary key references users(id) on delete cascade,
  theme text not null default 'system',
  ai_consent_at timestamptz,           -- informed consent to send docs to configured provider
  ai_consent_version text,
  raw_upload_retention_days int not null default 0,
  document_retention_days int,          -- null = keep until deleted
  daily_ai_token_quota int,             -- null = platform default
  scoring_weights jsonb,                -- user overrides of default category weights
  updated_at timestamptz not null
);

create table ai_provider_configs (       -- user BYOK and platform providers (user_id null = platform)
  id uuid primary key,
  user_id uuid references users(id) on delete cascade,
  provider_kind text not null check (provider_kind in ('openai_compatible','anthropic')),
  display_name text not null,
  base_url text not null,
  enabled boolean not null default true,
  priority int not null default 100,    -- fallback order
  model_small text, model_large text,   -- per-tier routing
  price_in_per_mtok numeric(10,4), price_out_per_mtok numeric(10,4), -- user-entered, for cost estimates
  api_key_ciphertext bytea,             -- AES-256-GCM, key from server secret; never returned
  api_key_last4 text,
  max_input_tokens int, max_output_tokens int,
  created_at timestamptz not null, updated_at timestamptz not null
);
create index on ai_provider_configs (user_id);

-- ===== taxonomy (global, read-mostly) =====
create table skills (
  id text primary key,                  -- slug, e.g. 'spring-boot'
  name text not null,
  category text not null,               -- language|framework|cloud|devops|data|ml|practice|soft|domain|tool
  parent_id text references skills(id),
  aliases text[] not null default '{}',
  ambiguity_rule text,                  -- e.g. 'requires_context' for Go, R, C, Swift
  taxonomy_version text not null
);
create table skill_relations (           -- transferable/implied skills
  from_skill text references skills(id), to_skill text references skills(id),
  relation text not null check (relation in ('implies','related','transferable')),
  strength numeric(3,2) not null, primary key (from_skill,to_skill,relation)
);

-- ===== profile =====
create table career_profiles (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  full_name text, email text, phone text, location text,
  headline text, summary text,
  links jsonb not null default '[]',    -- [{kind:'github'|'linkedin'|'portfolio'|'other', url}]
  preferred_industries text[] default '{}', preferred_locations text[] default '{}',
  target_titles text[] default '{}',
  is_master boolean not null default true,
  revision int not null default 1,      -- bumps on any change to the aggregate
  version int not null default 0, created_at timestamptz not null, updated_at timestamptz not null
);
create index on career_profiles (user_id);

create table employments (
  id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade,
  user_id uuid not null,
  company text not null, title text not null, location text,
  employment_type text,                 -- full_time|contract|intern|...
  start_date date not null, start_precision text not null default 'month', -- 'year'|'month'|'day'
  end_date date, is_current boolean not null default false,
  description text,
  verification_status text not null default 'user_confirmed'
    check (verification_status in ('user_confirmed','imported_unconfirmed')),
  source_snippet text,                  -- provenance from import
  sort_order int not null default 0
);
create index on employments (user_id, profile_id);

create table achievements (
  id uuid primary key, employment_id uuid references employments(id) on delete cascade,
  project_id uuid,                      -- achievements can belong to a project instead
  user_id uuid not null,
  text text not null,
  kind text not null default 'responsibility' check (kind in ('responsibility','achievement','leadership','architecture')),
  metrics jsonb default '[]',           -- [{value: 40, unit:'%', what:'latency reduction'}] — only user-stated numbers
  skill_ids text[] default '{}',
  verification_status text not null default 'user_confirmed',
  source_snippet text, sort_order int not null default 0
);
create index on achievements (user_id, employment_id);

create table profile_skills (
  profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  skill_id text references skills(id),  -- null when not in taxonomy
  raw_name text not null,
  proficiency text check (proficiency in ('familiar','working','advanced','expert')),
  first_used date, last_used date,      -- derived, overridable
  evidence_count int not null default 0,-- # achievements/projects referencing it (derived)
  is_soft boolean not null default false,
  primary key (profile_id, raw_name)
);

create table educations (id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  institution text not null, degree text, field text, start_date date, end_date date, grade text, sort_order int default 0);
create table certifications (id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  name text not null, issuer text, issued_on date, expires_on date, credential_url text, skill_ids text[] default '{}');
create table projects (id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  name text not null, role text, description text, url text, repo_url text, start_date date, end_date date,
  skill_ids text[] default '{}', verification_status text not null default 'user_confirmed', sort_order int default 0);

create table career_tracks (            -- e.g. 'Backend', 'Engineering Manager'
  id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  name text not null, headline text, summary text,
  included_fact_ids uuid[] not null default '{}', section_order text[] default '{}'
);

create table profile_snapshots (        -- immutable copy used for generation traceability
  id uuid primary key, profile_id uuid not null references career_profiles(id) on delete cascade, user_id uuid not null,
  profile_revision int not null, content jsonb not null, content_sha256 text not null,
  created_at timestamptz not null, unique (profile_id, profile_revision)
);

create table document_uploads (         -- metadata; raw bytes deleted per retention
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  purpose text not null check (purpose in ('resume_import','jd_import','resume_validate')),
  filename text, mime_type text not null, size_bytes int not null, sha256 text not null,
  page_count int, extracted_text text, extraction_warnings jsonb default '[]',
  raw_bytes bytea,                      -- null unless retention > 0
  delete_raw_after timestamptz, created_at timestamptz not null
);
create index on document_uploads (user_id, created_at desc);

-- ===== jobs (JDs) =====
create table job_descriptions (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  source_kind text not null check (source_kind in ('text','pdf','docx','url','market')),
  source_url text, raw_text text not null, normalized_sha256 text not null,
  title text, company text, location text, employment_type text, seniority text,
  min_years numeric(4,1), max_years numeric(4,1),
  salary jsonb,                         -- {min,max,currency,period,source:'stated'}
  education jsonb, responsibilities text[] default '{}', domains text[] default '{}',
  leadership_expectations text, architecture_expectations text,
  analysis_status text not null default 'pending', -- pending|ready|failed|edited
  prompt_version text, ai_model text, revision int not null default 1,
  created_at timestamptz not null, updated_at timestamptz not null
);
create index on job_descriptions (user_id, created_at desc);
create index on job_descriptions (user_id, normalized_sha256);

create table job_requirements (
  id uuid primary key, jd_id uuid not null references job_descriptions(id) on delete cascade, user_id uuid not null,
  text text not null,                   -- verbatim/condensed requirement
  source_quote text,                    -- exact span from JD (grounded)
  category text not null check (category in ('technical','experience','responsibility','project','architecture','domain','leadership','education','certification','soft')),
  classification text not null check (classification in ('mandatory','preferred','bonus','implied')),
  is_hard boolean not null default false,  -- gate (years, degree, clearance, work auth, license)
  weight smallint not null check (weight between 1 and 5),
  skill_ids text[] default '{}', min_years numeric(4,1),
  user_edited boolean not null default false, sort_order int default 0
);
create index on job_requirements (jd_id);

-- ===== resumes =====
create table resumes (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  name text not null, is_master boolean not null default false,
  target_title text, target_company text, jd_id uuid references job_descriptions(id) on delete set null,
  current_version_id uuid, created_at timestamptz not null, updated_at timestamptz not null
);
create index on resumes (user_id, updated_at desc);

create table resume_versions (
  id uuid primary key, resume_id uuid not null references resumes(id) on delete cascade, user_id uuid not null,
  version_no int not null, parent_version_id uuid references resume_versions(id),
  origin text not null check (origin in ('generated','imported','edited','optimized')),
  content jsonb not null,               -- ResumeDocument: sections → items → bullets{text, fact_ids[]}
  template_id text not null, style jsonb not null,  -- fonts, spacing, accent, section order
  -- traceability (required by spec §9)
  source_snapshot_id uuid references profile_snapshots(id),
  target_jd_id uuid references job_descriptions(id) on delete set null,
  target_title text, target_level text, market_snapshot_id uuid,
  prompt_id text, prompt_version text, ai_provider text, ai_model text,
  generated_at timestamptz not null, unique (resume_id, version_no)
);
create index on resume_versions (user_id, resume_id);

-- ===== validation =====
create table resume_validations (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  resume_version_id uuid references resume_versions(id) on delete cascade,
  upload_id uuid references document_uploads(id) on delete set null, -- validating an external resume
  mode text not null check (mode in ('jd','title')),
  jd_id uuid references job_descriptions(id) on delete set null, jd_revision int,
  market_snapshot_id uuid, target_title text, target_level text,
  overall_score numeric(5,2) not null,
  category_scores jsonb not null,       -- {technical:{weight,score,coverage}, ...}
  weights_used jsonb not null,
  mandatory_coverage numeric(5,2), preferred_coverage numeric(5,2), experience_coverage numeric(5,2),
  hard_gates jsonb not null,            -- [{requirement_id, status:'met'|'not_met'|'unknown', evidence}]
  ats_findings jsonb not null default '[]',
  engine_version text not null, prompt_version text, ai_model text,
  created_at timestamptz not null
);
create index on resume_validations (user_id, created_at desc);

create table requirement_assessments (
  id uuid primary key, validation_id uuid not null references resume_validations(id) on delete cascade, user_id uuid not null,
  requirement_id uuid, requirement_text text not null, classification text not null, weight smallint not null,
  status text not null check (status in ('demonstrated','partial','not_demonstrated','unverified')),
  in_profile_not_in_resume boolean not null default false,  -- FR-D4
  method text not null check (method in ('exact','alias','semantic','computed')),
  evidence jsonb not null default '[]', -- [{quote, location:'experience[2].bullets[1]', verified:true}]
  rationale text, transferable_from text[]
);
create index on requirement_assessments (validation_id);

create table optimization_suggestions (
  id uuid primary key, validation_id uuid not null references resume_validations(id) on delete cascade, user_id uuid not null,
  target_path text not null,            -- JSON pointer into ResumeDocument
  original_text text, suggested_text text not null, reason text not null,
  requirement_ids uuid[] default '{}', fact_ids uuid[] default '{}',
  needs_confirmation boolean not null, guard_result text not null, -- 'grounded'|'new_fact_blocked'
  status text not null default 'pending' check (status in ('pending','accepted','rejected')),
  decided_at timestamptz, applied_version_id uuid
);

-- ===== gaps =====
create table skill_gap_reports (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  profile_snapshot_id uuid references profile_snapshots(id), jd_id uuid, market_snapshot_id uuid,
  target_title text, roadmap jsonb not null, prompt_version text, created_at timestamptz not null
);
create table skill_gaps (
  id uuid primary key, report_id uuid not null references skill_gap_reports(id) on delete cascade, user_id uuid not null,
  skill_id text, skill_name text not null,
  state text not null check (state in ('possessed','needs_evidence','missing')),
  priority text not null check (priority in ('essential','high','medium','optional')),
  origin text not null check (origin in ('job_requirement','market_trend')),
  effort_hours_estimate int, suggestions jsonb
);

-- ===== market (global, not user-owned; user queries reference snapshots) =====
create table market_sources (
  id text primary key,                  -- 'greenhouse','lever','ashby','adzuna',...
  name text not null, kind text not null check (kind in ('ats_board','job_api','user_provided')),
  base_url text not null, terms_url text, terms_reviewed_on date, terms_notes text,
  attribution_required boolean not null default false,
  rate_limit_per_min int not null, enabled boolean not null default false
);
create table market_source_targets (    -- curated employer boards per source
  id uuid primary key, source_id text not null references market_sources(id),
  board_token text not null, company text not null, regions text[] not null, enabled boolean default true,
  unique (source_id, board_token)
);
create table market_postings (
  id uuid primary key, source_id text not null references market_sources(id),
  external_id text not null, url text, company text, title text not null, normalized_title text not null,
  location text, country text, remote boolean, seniority text, posted_at timestamptz, collected_at timestamptz not null,
  text_sha256 text not null, simhash bigint not null,
  skill_ids text[] not null default '{}', min_years numeric(4,1),
  salary jsonb,                         -- only if structured and not predicted
  raw_text text,                        -- retained ≤ 90 days, then nulled (stats keep)
  unique (source_id, external_id)
);
create index on market_postings (normalized_title, country, posted_at desc);
create index on market_postings using gin (skill_ids);

create table market_snapshots (
  id uuid primary key, query_key text not null, -- normalised title|level|country|industry|range
  title text not null, level text, country text, industry text, date_from date, date_to date,
  sample_size int not null, sources jsonb not null, -- [{source_id, count, collected_from, collected_to}]
  stats jsonb not null,                 -- deterministic: top_skills, cooccurrence, years_hist, salary
  interpretation jsonb,                 -- AI-generated, labelled; nullable
  is_limited boolean not null, created_at timestamptz not null
);
create index on market_snapshots (query_key, created_at desc);

-- ===== applications =====
create table job_applications (
  id uuid primary key, user_id uuid not null references users(id) on delete cascade,
  company text not null, title text not null, jd_id uuid references job_descriptions(id) on delete set null,
  resume_version_id uuid references resume_versions(id) on delete set null,
  application_url text, applied_on date,
  status text not null check (status in ('interested','resume_generated','ready_to_apply','applied','interview','rejected','selected')),
  notes text, created_at timestamptz not null, updated_at timestamptz not null
);
create index on job_applications (user_id, status, updated_at desc);
create table application_events (
  id uuid primary key, application_id uuid not null references job_applications(id) on delete cascade, user_id uuid not null,
  from_status text, to_status text not null, note text, created_at timestamptz not null
);

-- ===== AI infra =====
create table ai_usage_logs (
  id uuid primary key, user_id uuid references users(id) on delete set null,
  task text not null, prompt_id text not null, prompt_version text not null,
  provider text not null, model text not null, key_source text not null check (key_source in ('platform','byok')),
  input_tokens int, output_tokens int, latency_ms int, cache_hit boolean not null,
  attempt int not null, outcome text not null, -- ok|invalid_json|schema_fail|grounding_fail|provider_error|quota
  estimated_cost numeric(12,6), created_at timestamptz not null
);
create index on ai_usage_logs (user_id, created_at desc);

create table ai_result_cache (
  cache_key text primary key,           -- sha256(task|prompt_version|model|normalised input)
  task text not null, result jsonb not null, created_at timestamptz not null, expires_at timestamptz not null,
  hit_count int not null default 0
);

-- ===== background jobs =====
create table background_jobs (
  id uuid primary key, user_id uuid references users(id) on delete cascade,
  type text not null, dedupe_key text, payload jsonb not null,
  status text not null check (status in ('queued','running','succeeded','failed','cancelled')),
  progress smallint default 0, result_ref jsonb, error jsonb,
  attempts int not null default 0, max_attempts int not null default 3,
  run_after timestamptz not null, locked_at timestamptz, created_at timestamptz not null, finished_at timestamptz
);
create unique index on background_jobs (dedupe_key) where status in ('queued','running');
create index on background_jobs (status, run_after);
```

## Spec entity → table mapping

| Spec entity | Table(s) |
|-------------|----------|
| User | `users` |
| CareerProfile | `career_profiles`, `career_tracks`, `profile_snapshots` |
| Employment | `employments` |
| Achievement | `achievements` |
| Skill | `skills` (taxonomy), `profile_skills` (user's) |
| Education / Certification / Project | `educations` / `certifications` / `projects` |
| Resume / ResumeVersion | `resumes` / `resume_versions` |
| JobDescription / JobRequirement | `job_descriptions` / `job_requirements` |
| ResumeValidation | `resume_validations`, `requirement_assessments`, `optimization_suggestions` |
| SkillGap | `skill_gap_reports`, `skill_gaps` |
| MarketSnapshot / MarketSource | `market_snapshots`, `market_postings` / `market_sources`, `market_source_targets` |
| JobApplication | `job_applications`, `application_events` |
| AIUsageLog | `ai_usage_logs` (+ `ai_result_cache`) |
| UserSettings | `user_settings`, `ai_provider_configs` |

## Storage sizing estimate

A profile is about 20 KB. A resume version is about 15 KB (JSONB). A JD is about 10 KB. A validation
with assessments is about 25 KB. A heavy user (20 JDs, 40 versions, 40 validations) needs about 2 MB.
500 users ≈ 1 GB. Market postings ≈ 8 KB each with text and 1 KB after the text is pruned.
50k postings ≈ 400 MB → 50 MB. This fits a 50 GB block volume, and also the 1 GB Neon free tier in
Plan B if market text retention is shortened.
