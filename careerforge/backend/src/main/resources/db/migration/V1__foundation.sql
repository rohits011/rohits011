-- CareerForge Phase 1 schema. See docs/03-data-model.md and docs/adr/002-profile-aggregate-jsonb.md.

create table users (
    id            uuid primary key,
    firebase_uid  text not null unique,
    email         text,
    display_name  text,
    status        text not null default 'active' check (status in ('active', 'suspended')),
    created_at    timestamptz not null,
    last_seen_at  timestamptz
);

create table user_settings (
    user_id                    uuid primary key references users (id) on delete cascade,
    theme                      text not null default 'system' check (theme in ('system', 'light', 'dark')),
    ai_consent_at              timestamptz,
    ai_consent_version         text,
    raw_upload_retention_days  int  not null default 0 check (raw_upload_retention_days between 0 and 90),
    daily_ai_token_quota       int,
    updated_at                 timestamptz not null
);

create table ai_provider_configs (
    id                  uuid primary key,
    user_id             uuid not null references users (id) on delete cascade,
    provider_kind       text not null check (provider_kind in ('openai_compatible')),
    display_name        text not null,
    base_url            text not null,
    enabled             boolean not null default true,
    priority            int not null default 100,
    model_small         text not null,
    model_large         text not null,
    supports_json_schema boolean not null default true,
    price_in_per_mtok   numeric(10, 4),
    price_out_per_mtok  numeric(10, 4),
    daily_token_cap     int,
    api_key_ciphertext  bytea,
    api_key_last4       text,
    data_policy_url     text,
    created_at          timestamptz not null,
    updated_at          timestamptz not null
);
create index ai_provider_configs_user_idx on ai_provider_configs (user_id);

-- Profile aggregate stored as a validated JSON document (ADR-002); header columns for listing/search.
create table career_profiles (
    id          uuid primary key,
    user_id     uuid not null references users (id) on delete cascade,
    name        text not null,
    is_master   boolean not null default true,
    content     jsonb not null,
    revision    int not null default 1,
    version     int not null default 0,
    created_at  timestamptz not null,
    updated_at  timestamptz not null
);
create index career_profiles_user_idx on career_profiles (user_id);
create unique index career_profiles_one_master on career_profiles (user_id) where is_master;

create table profile_snapshots (
    id                uuid primary key,
    profile_id        uuid not null references career_profiles (id) on delete cascade,
    user_id           uuid not null references users (id) on delete cascade,
    profile_revision  int not null,
    content           jsonb not null,
    content_sha256    text not null,
    created_at        timestamptz not null,
    unique (profile_id, profile_revision)
);
create index profile_snapshots_user_idx on profile_snapshots (user_id);

create table document_uploads (
    id                   uuid primary key,
    user_id              uuid not null references users (id) on delete cascade,
    purpose              text not null check (purpose in ('resume_import', 'jd_import', 'resume_validate')),
    filename             text,
    mime_type            text not null,
    size_bytes           int not null,
    sha256               text not null,
    page_count           int,
    extracted_text       text,
    extraction_warnings  jsonb not null default '[]',
    draft                jsonb,
    draft_source         text check (draft_source in ('deterministic', 'ai')),
    raw_bytes            bytea,
    delete_raw_after     timestamptz,
    applied_at           timestamptz,
    created_at           timestamptz not null
);
create index document_uploads_user_idx on document_uploads (user_id, created_at desc);

create table resumes (
    id                 uuid primary key,
    user_id            uuid not null references users (id) on delete cascade,
    name               text not null,
    target_title       text,
    target_company     text,
    current_version_id uuid,
    created_at         timestamptz not null,
    updated_at         timestamptz not null
);
create index resumes_user_idx on resumes (user_id, updated_at desc);

create table resume_versions (
    id                  uuid primary key,
    resume_id           uuid not null references resumes (id) on delete cascade,
    user_id             uuid not null references users (id) on delete cascade,
    version_no          int not null,
    parent_version_id   uuid references resume_versions (id) on delete set null,
    origin              text not null check (origin in ('generated', 'imported', 'edited', 'optimized')),
    content             jsonb not null,
    template_id         text not null,
    style               jsonb not null,
    source_snapshot_id  uuid references profile_snapshots (id) on delete set null,
    target_title        text,
    target_level        text,
    prompt_id           text,
    prompt_version      text,
    ai_provider         text,
    ai_model            text,
    generated_at        timestamptz not null,
    unique (resume_id, version_no)
);
create index resume_versions_user_idx on resume_versions (user_id, resume_id);

create table ai_usage_logs (
    id              uuid primary key,
    user_id         uuid references users (id) on delete set null,
    task            text not null,
    prompt_id       text not null,
    prompt_version  text not null,
    provider        text not null,
    model           text not null,
    key_source      text not null check (key_source in ('platform', 'byok')),
    input_tokens    int,
    output_tokens   int,
    latency_ms      int,
    cache_hit       boolean not null,
    attempt         int not null,
    outcome         text not null,
    estimated_cost  numeric(12, 6),
    created_at      timestamptz not null
);
create index ai_usage_logs_user_idx on ai_usage_logs (user_id, created_at desc);

create table ai_result_cache (
    cache_key   text primary key,
    user_id     uuid references users (id) on delete cascade, -- set for results derived from personal data
    task        text not null,
    result      jsonb not null,
    meta        jsonb not null,
    created_at  timestamptz not null,
    expires_at  timestamptz not null,
    hit_count   int not null default 0
);
create index ai_result_cache_expiry_idx on ai_result_cache (expires_at);

create table background_jobs (
    id            uuid primary key,
    user_id       uuid references users (id) on delete cascade,
    type          text not null,
    dedupe_key    text,
    payload       jsonb not null,
    status        text not null check (status in ('queued', 'running', 'succeeded', 'failed', 'cancelled')),
    progress      smallint not null default 0,
    result        jsonb,
    error         jsonb,
    attempts      int not null default 0,
    max_attempts  int not null default 2,
    run_after     timestamptz not null,
    locked_at     timestamptz,
    created_at    timestamptz not null,
    finished_at   timestamptz
);
create unique index background_jobs_dedupe_idx on background_jobs (dedupe_key) where status in ('queued', 'running');
create index background_jobs_poll_idx on background_jobs (status, run_after);
create index background_jobs_user_idx on background_jobs (user_id, created_at desc);
