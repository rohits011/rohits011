# ADR-002: Career profile stored as one validated JSON document

- Status: accepted (Phase 1)
- Supersedes: the normalised profile tables sketched in [03-data-model.md](../03-data-model.md) (`employments`,
  `achievements`, `profile_skills`, `educations`, `certifications`, `projects`, `career_tracks`, `skills`,
  `skill_relations`)

## Context

The data model drafted one table per profile section, plus a `skills` and `skill_relations` taxonomy in the
database. Building Phase 1 showed how the profile is actually used:

- It is **always read and written whole**. The editor loads the whole profile and saves it in one go. Import
  produces a whole draft, and merging a draft into the master profile is a whole-document operation. Résumé
  generation reads the whole profile.
- Concurrent edits from two tabs must not silently overwrite each other. That takes one optimistic-lock token per
  profile, not one per row.
- Every generated résumé must be traceable to the **exact** profile content it came from, even after the profile
  changes.
- Grounding and the fact guard work on stable fact ids: an achievement's id is what a résumé bullet links back to.
  Those ids have to survive re-ordering and edits.
- Nothing in Phases 1–3 queries *across* profile sections in SQL. Skill matching runs in memory against the
  taxonomy.

With one table per section, every save becomes a diff-and-upsert across up to eight tables, and snapshots need a copy
of each table. All of that buys queries nobody runs.

## Decision

- `career_profiles` holds header columns for listing (`name`, `is_master`, timestamps) and a `content jsonb`
  column. `content` is the `ProfileModel.Content` record: contact, headline, summary, links, employments with
  achievements, skills, education, certifications, projects and tracks.
- The document is validated on every write by Bean Validation on the records. Every list and string has a size cap
  (for example at most 60 employments, 40 achievements each and 300 skills). It is then normalised: ids are
  assigned, whitespace and dates are cleaned, and verification defaults are set. Validation and normalisation are
  application code, not database constraints.
- Every employment, achievement, education, certification and project carries a **UUID inside the document**. The
  normaliser keeps existing ids and assigns new ones. Résumé bullets reference these ids.
- `version` is the optimistic-lock token, exposed as an `ETag` and required as `If-Match` on `PUT`; a mismatch returns
  `409 version-conflict`. `revision` counts content revisions. Today every save increments both.
- `profile_snapshots` freezes `(profile_id, revision)` together with the content and its SHA-256. Snapshots are taken
  idempotently, one per revision, when a résumé is generated. `resume_versions.source_snapshot_id` points at the
  snapshot.
- Only one master profile is allowed per user (a partial unique index). Data-model support for more profiles exists,
  but the UI uses only the master profile.
- The skill taxonomy is a versioned resource file (`taxonomy/skills-v1.txt`: id, display name, category, matching
  rule, aliases and words that block a match), loaded into memory at start. It is not a database table.
  Skills that are not in the taxonomy are kept as free text with `skillId = null`.
- Résumé versions follow the same pattern: `resume_versions.content jsonb` holds the `ResumeDocument`, and every
  save creates a new immutable version.

## Consequences

- One `UPDATE … WHERE version = :expected` per save. Concurrency, snapshots and export (`GET /me/export`) are simple.
- Cross-profile SQL analytics, such as "all users with skill X", would need JSONB queries or a derived table. If a
  later phase needs them (for example the gap analyser over many profiles), add a **derived** projection table
  maintained on save instead of making the document relational.
- Migrations of the document's shape are application code. Readers tolerate missing fields (records with defaults,
  `fail-on-unknown-properties: false`). A breaking shape change needs a versioned upgrader.
- The taxonomy holds **293 skills**, not the ~800 the plan estimated. Growing it is a data change to the resource
  file plus the matcher's precision tests; it does not need a migration.
- `docs/03-data-model.md` still describes the original normalised design for the sections that were replaced. Read
  it together with this ADR.
