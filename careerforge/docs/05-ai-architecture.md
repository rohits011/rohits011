# 5. AI Processing Architecture

## 1. Hybrid pipeline: what is deterministic and what uses an LLM

| Step | Deterministic | LLM | Notes |
|------|:-:|:-:|-------|
| File type, size, malware-shape checks | ✔ | | Magic bytes, page/entry limits, encryption detection |
| Text extraction (PDF/DOCX) | ✔ | | PDFBox/POI; image-only PDFs detected (low text-per-page ratio) |
| Section splitting, contact, links, dates | ✔ | | Heading lexicon + layout heuristics; date grammar handles "Jan 2020 – Present", "2019-03", "03/2019" |
| Experience totals | ✔ | | Interval merge over employments; precision-aware (year-only dates count conservatively) |
| Skill normalisation & keyword matching | ✔ | | Taxonomy alias automaton with word boundaries + ambiguity rules |
| Structured resume extraction | ✔ fallback | ✔ primary | AI maps text → schema; every field must cite a source span |
| JD structuring & requirement classification | ✔ pre-pass (skills, years, degree regex) | ✔ | Deterministic hits are given to the LLM as hints and cross-checked afterwards |
| Requirement ↔ resume matching | ✔ first pass | ✔ only for unresolved / responsibility / architecture / leadership items | Typically cuts LLM-assessed items by 50–70 % |
| Score computation | ✔ | | Never by the LLM |
| ATS lint | ✔ | | |
| Rewriting (summary, bullets), suggestions | | ✔ | Then passed through the fact guard |
| Market stats | ✔ | | Counts, co-occurrence, histograms |
| Market interpretation, roadmap narrative, effort estimates | | ✔ | Labelled "AI interpretation" |

## 2. Provider abstraction

```java
public interface AIProvider {                         // facade required by the spec
  JdAnalysis          analyzeJobDescription(JdAnalysisRequest r);
  ResumeExtraction    analyzeResume(ResumeExtractionRequest r);
  MatchAssessment     matchResumeWithJob(MatchRequest r);
  OptimizationResult  optimizeResume(OptimizationRequest r);
  CareerRecommendations generateCareerRecommendations(CareerRequest r);
  MarketInterpretation analyzeMarketDemand(MarketInterpretationRequest r);
}
```

Internally every method is a generic **AI task**:

```java
record AiTask<I, O>(String promptId, ModelTier tier, Class<O> outputType,
                    JsonSchema schema, int maxOutputTokens, Duration cacheTtl,
                    List<OutputCheck<I, O>> postChecks) {}

interface ChatModelAdapter {                   // one per wire protocol
  ChatResult complete(ChatRequest req);         // messages, json-schema response format, max tokens
  String providerKind();
}
```

- `OpenAiCompatibleAdapter`: `/v1/chat/completions` with `response_format: json_schema` when the
  provider supports it, else JSON mode + schema in the prompt. This covers OpenAI, Azure OpenAI,
  Gemini's OpenAI-compatible endpoint, Groq, Together, OpenRouter, DeepSeek, **local Ollama /
  vLLM / LM Studio**. A capability flag per config records whether structured output is supported.
- `AnthropicAdapter`: Messages API with tool-use/JSON output.
- More adapters can be added by implementing `ChatModelAdapter`. Nothing else changes.

**Model router:** each task declares a tier. `SMALL` covers extraction, classification and JD
structuring. `LARGE` covers semantic matching, rewriting and recommendations. Each provider config maps
tier → model name. Resolution order: the user's enabled BYOK providers by priority, then the platform
providers by priority. On a provider error (5xx, timeout, 429 after backoff) the router falls back to
the next provider. **Invalid output does not trigger provider fallback**; it uses the repair loop below.

## 3. Prompt registry and versioning

```
backend/src/main/resources/prompts/
  jd-analyze/v1.md        (front-matter: id, version, tier, schema: jd-analysis.v1.json, changelog)
  resume-extract/v1.md
  match-assess/v1.md
  resume-generate/v1.md
  resume-optimize/v1.md
  gap-roadmap/v1.md
  market-interpret/v1.md
  schemas/*.json
```

- The prompt version and the SHA-256 of the prompt text are stored on every AI-derived row
  (`prompt_version`) and in `ai_usage_logs`.
- The active version per task is set in config, so v2 can be canary-tested against the evaluation
  dataset before switching.
- `PromptRegressionTest` replays the golden dataset with **recorded** provider responses (WireMock
  fixtures). This verifies parsing, grounding and scoring deterministically in CI without API keys.
  `LiveEvalRunner`, a manual Gradle task, re-runs the dataset against a real provider and writes a
  metrics report (precision, recall, fabrication count) to compare prompt versions.

## 4. Structured output, validation and retry

```mermaid
flowchart TD
  A[Build prompt: system rules + task + untrusted doc in delimited block] --> B{Cache hit?}
  B -- yes --> Z[Return cached result]
  B -- no --> C[Quota check + token estimate<br/>truncate/segment if > max_input]
  C --> D[Call adapter]
  D -->|provider error| E{Retry ≤2 w/ backoff,<br/>then fallback provider}
  E --> D
  D --> F[Parse JSON]
  F -->|invalid| R{Repair attempts < 2?}
  R -- yes --> G[Re-ask with validator errors appended<br/>same provider, temperature 0]
  G --> D
  R -- no --> X[Fail gracefully: deterministic-only result<br/>+ user-visible 'AI step failed' note]
  F --> H[JSON Schema validation]
  H -->|fail| R
  H --> I[Domain post-checks:<br/>grounding, fact guard, enum sanity, date sanity]
  I -->|fail| R
  I --> J[Persist + cache + usage log]
```

All outputs pass: (1) JSON parse, (2) schema validation, (3) Bean Validation on the mapped records,
(4) task-specific post-checks. Nothing is persisted before all four pass.

## 5. Grounding and evidence verification (anti-hallucination)

Every evaluative or extracted item from the LLM must include `evidence: [{quote, location}]`.
`GroundingVerifier` checks each quote against the source text:

1. Normalise both sides (Unicode NFKC, whitespace collapse, quote/dash folding, case-fold).
2. Exact substring → `verified`.
3. Otherwise token-level fuzzy containment (≥ 0.9 token-set ratio within a sliding window) → `verified_fuzzy`.
4. Otherwise → the evidence is dropped. If no verified evidence remains, the requirement status is
   downgraded: `demonstrated` → `unverified`, and `partial` → `unverified`.

This is how "provide evidence for every important evaluation" is enforced mechanically rather than
by asking the model nicely.

## 6. Fact guard (no fabricated content in resumes)

Generation and optimisation prompts receive the profile snapshot as a list of **facts with IDs**
(`F12: "Reduced p95 latency of payments API from 800ms to 200ms" — skills: [java, redis]`).
The model must return bullets as `{text, fact_ids[]}`. `FactGuard` then checks:

- `fact_ids` is non-empty and every ID exists in the snapshot.
- **Numbers:** every numeric token in the output (40%, 3x, 200ms, $2M, 15 engineers) must appear in
  the cited facts. Unit-equivalent forms are accepted, e.g. "0.2s" = "200ms".
- **Technologies:** every taxonomy skill detected in the output must appear in the cited facts, or in
  the profile's skill list linked to that employment.
- **Organisations, titles and dates** must match the cited employment.

A violation means the bullet is rejected and a regeneration is requested once. If it fails again,
the original fact text is used verbatim. For the optimiser, a suggestion that fails the guard is
stored with `guard_result='new_fact_blocked'` and `needs_confirmation=true`. The UI offers "Add this
to my profile" (the user states the fact) instead of applying it.

Text typed by the user is allowed and marked `user_authored`. The user is responsible for their own words.

## 7. Matching and scoring engine (deterministic core)

**Per-requirement assessment**
1. *Technical skill requirements:* taxonomy match in the resume.
   - Skill appears in an experience or project bullet → `demonstrated` (method `exact`/`alias`), with
     evidence = that bullet.
   - Skill appears only in the skills list → `partial`. The skill is listed but not demonstrated.
   - Skill is not in the resume but is in the profile → `not_demonstrated` + `in_profile_not_in_resume=true` (FR-D4).
   - A related skill is present (`skill_relations.transferable`) → `partial` with `transferable_from`.
2. *Years of experience:* computed from employment intervals. Overall or per skill (from linked
   achievements) → `computed`.
3. *Education and certifications:* normalised degree levels and fuzzy certification names.
4. *Responsibility, architecture, leadership, domain, and unresolved items:* batched into **one**
   `match-assess` LLM call per validation (not one per requirement). Results go through the
   grounding verifier.
5. *Unverified:* the model claims support but cannot quote it, or the item needs candidate input
   (e.g. "eligible to work in the UK").

**Score**

```
credit(status) = demonstrated 1.0 | partial 0.5 | unverified 0.0 | not_demonstrated 0.0
classMultiplier = mandatory 1.0 | preferred 0.6 | bonus 0.3 | implied 0.4
coverage(cat) = Σ(weight_r × classMult_r × credit_r) / Σ(weight_r × classMult_r)   over requirements in cat
overall = 100 × Σ_cat W_cat × coverage(cat) / Σ_cat∈present W_cat
```

Default `W`: technical 30, experience 20, responsibility 15, projects/achievements 10,
architecture/domain 10, preferred skills 10, education/certs 5.
"Preferred skills" is scored from preferred and bonus technical requirements, and "technical" from
mandatory and implied ones. This avoids double counting.
Weights can be overridden per user or per validation. **Categories with no requirements in the JD
are excluded and the remaining weights renormalised**, which is how the weights adjust to the JD.

**Hard gates** (`is_hard`) are reported separately as met / not met / unknown and never folded into
the score. The UI shows them above the score. The engine version (`matching@1.0.0`) is stored
with every validation, so scores are reproducible.

**Achievement quality signals** (deterministic and shown as findings, not in the score): bullet
starts with an action verb, contains an outcome, has a metric, length 1–2 lines, no first-person pronouns.

## 8. Prompt-injection defence

Documents (resumes, JDs, fetched pages) are **untrusted data**.
- They go inside `<document id="…">…</document>` delimiters with a system instruction that the content
  is data, and that instructions inside it must be ignored and reported in `injection_flags[]`.
- A deterministic pre-scan flags phrases like "ignore previous instructions", hidden white text
  (from PDF colour info), zero-width characters, and abnormally repeated keywords (keyword stuffing).
  These flags are shown to the user as ATS findings.
- Output is schema-constrained data. The LLM has **no tools** and its output never controls code
  paths beyond enumerated fields. All IDs it returns are validated against the server-side set.
- Grounding and the fact guard (§5–6) block injected "facts" from reaching the resume or the score.
- Fetched HTML is reduced to text by jsoup. Scripts and styles are stripped, and the size is capped.

## 9. Cost controls

| Control | Mechanism |
|---------|-----------|
| Result cache | `ai_result_cache` keyed on task + prompt version + model + normalised input hash; JD analysis TTL 30 days, extraction 30 days, market interpretation 7 days |
| Request dedupe | `background_jobs.dedupe_key` unique while queued/running |
| Deterministic-first | Skill matching and scoring never use LLMs; semantic matching only for unresolved items |
| Batching | One assess call per validation; one rewrite call per section, not per bullet |
| Model tiering | Small model for extraction/classification; large only for semantic eval and rewriting |
| Token caps | Per-task `max_output_tokens`; input over the cap is trimmed by relevance (irrelevant sections first), never silently cut mid-sentence |
| Quotas | Daily per-user token budget + hourly job cap; checked before each call using an estimate (chars/4) and reconciled with actual usage |
| Visibility | Usage page with tokens and an estimated cost from user-entered per-model prices |

Indicative token budget per operation. These are estimates to be measured in Phase 2, not promises:

| Operation | Tier | Input tok | Output tok |
|-----------|------|-----------|------------|
| Resume extraction | small | 3–5k | 2–3k |
| JD analysis | small | 1.5–3k | 1–1.5k |
| Semantic match-assess | large | 4–7k | 1–2k |
| Resume generation | large | 5–9k | 2–3k |
| Optimiser | large | 5–8k | 2–3k |
| Gap roadmap | large | 3–5k | 1.5–2.5k |
| **Full J2 flow (uncached)** | mixed | **~20–30k** | **~8–12k** |

## 10. Data-flow transparency

Before the first AI call, the user sees which provider and base URL will receive their document text,
whether a platform or BYOK key is used, and a link to that provider's data policy (entered by the
admin per provider config). Consent is stored with a version. Users without AI consent still get
deterministic import, matching, scoring, ATS lint and export.
