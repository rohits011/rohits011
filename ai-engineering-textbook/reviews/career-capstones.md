# Coverage review: career-capstones

Chapters: `p1-01-evolution-ai-native`, `p1-02-ai-assisted-development`, `p1-03-career-strategy`, `p13-01` … `p13-06` (capstones), plus `roadmap.html` (front matter, coverage report only).

**Method.** 11 web searches (behavioural/staff/principal interview lists, AI-adoption leadership questions, and system-design prompts for each capstone domain). Page fetches of prepfully.com and prachub.com were blocked by the session's network policy, so the questions from those domains come from search-result summaries. All questions are paraphrased. Coverage was checked with `grep -n -i` on each chapter and by reading only the matching regions.

**Status legend:** C = Covered, P = Partial, M = Missing, OOS = out of scope (with the chapter that owns it). Coverage % = covered ÷ in-scope questions.

## Summary

| Chapter | Questions | In scope | Before | After | Edits |
|---|---|---|---|---|---|
| p1-01 Evolution to AI-native | 32 | 32 | 25 (78%) | 31 (97%) | §2.8, §3.10, §13.7, 4 Q&A, 1 factual wording fix |
| p1-02 AI-assisted development | 31 | 30 | 22 (73%) | 30 (100%) | §11.1, §13.7, 5 Q&A |
| p1-03 Career strategy | 32 | 31 | 17 (55%) | 29 (94%) | §4.5, §4.6, 7 Q&A, 1 wording fix |
| p13-01 AI SaaS platform | 30 | 29 | 26 (90%) | 29 (100%) | §13.1 bullet, 3 Q&A |
| p13-02 Enterprise RAG | 30 | 29 | 24 (83%) | 29 (100%) | §11.5, 5 Q&A |
| p13-03 Real-time events | 30 | 30 | 26 (87%) | 30 (100%) | §13.6, 4 Q&A, 1 consistency fix |
| p13-04 AI analytics | 30 | 30 | 25 (83%) | 30 (100%) | §13.6, 3 Q&A |
| p13-05 Secure microservices | 30 | 29 | 24 (83%) | 29 (100%) | §13.6, 4 Q&A |
| p13-06 Developer productivity | 30 | 30 | 25 (83%) | 30 (100%) | §13.7, 3 Q&A |
| **Total** | **275** | **270** | **214 (79%)** | **267 (99%)** | 38 Q&As, 12 new subsections/blocks |
| roadmap.html | n/a | n/a | 72/72 chapters mapped | unchanged + new "Interview readiness by target level" section | 1 |

All edited files pass `python3 tools/build.py chapters/<file>.html`.

---

## p1-01-evolution-ai-native

| Lvl | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is a large language model / generative AI, briefly? | datacamp.com | C | none |
| L1 | What does "AI-native" software engineering mean? | leaddev.com | C | none |
| L1 | What is a hallucination? | zerotomastery.io | C | none |
| L1 | How does an LLM component differ from classic ML? | datacamp.com | C | none |
| L1 | What is a prompt and why would you version it? | prachub.com | C | none |
| L2 | How does AI change the development lifecycle? | leaddev.com | C | none |
| L2 | What is evaluation-driven development? | prachub.com | C | none |
| L2 | How do LLM costs scale per request? | prachub.com | C | none |
| L2 | How do you test a non-deterministic component? | prachub.com | C | none |
| L2 | What new failure modes do LLM features introduce? | dev.to | C | none |
| L2 | What does "AI is an amplifier" (DORA) mean? | dora.dev | C | none |
| L3 | Integrate an LLM so a provider outage never takes the service down | techinterview.org | C | none |
| L3 | How reliable is a chain of probabilistic steps? | prachub.com | C | none |
| L3 | How many eval examples do you need for confidence? | prachub.com | C | none |
| L3 | How do you compare two prompt variants fairly? | letsdatascience.com | C | none |
| L3 | Model upgrade: aggregate eval flat, complaints up. Why? | prachub.com | C | none |
| L3 | How do you read industry AI productivity statistics? | leaddev.com | C | none |
| L3 | How do you monitor an AI feature in production? | dev.to | C | none |
| L4 | Set a 2–3-year AI strategy for an engineering org | startup.jobs | P | added §3.10 + Q&A |
| L4 | How do you avoid lock-in to one model provider? | chitamoor.github.io | P | added §13.7 + Q&A |
| L4 | How does regulation (EU AI Act) affect engineering? | leaddev.com | M | added §13.7 |
| L4 | How would you introduce evaluation-driven development to a team? | techinterviewhandbook.org | C | none |
| L4 | When use a probabilistic component vs deterministic code? | letsdatascience.com | C | none |
| L4 | Who is accountable for AI-generated code? | leaddev.com | C | none |
| L4 | CEO quotes "75% at Google": respond | leaddev.com | C | none |
| L5 | CASE, 4GL, low-code promised to remove programmers: is AI different? | teamblind.com | M | added §2.8 + Q&A |
| L5 | How do you tell a durable paradigm from hype? | startup.jobs | M | added §3.10 + Q&A |
| L5 | Where does the bottleneck move when code is cheap? | hellointerview.com | C | none |
| L5 | Brooks's essential vs accidental complexity and AI | staffeng.com | C | none |
| L5 | Will cheaper code reduce demand for engineers (Jevons)? | teamblind.com | P | added §2.8 |
| L5 | How did each era change the unit of delivery? | startup.jobs | C | none |
| L5 | How will engineering org structure change over five years? | startup.jobs | P | partly via strategy Q&A; still partial |

Remaining gap: org-design detail (team topology changes under agents) is only touched on; candidate for a future §8 addition.

## p1-02-ai-assisted-development

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | Assistant vs agent: what is the difference? | leaddev.com | C | none |
| L1 | What is context engineering / an AGENTS.md file? | leaddev.com | C | none |
| L1 | What are the DORA metrics? | dora.dev | C | none |
| L1 | What is a spec-first workflow? | prachub.com | C | none |
| L1 | What is MCP? | leaddev.com | C | none |
| L2 | How does a coding agent's loop work? | dev.to | C | none |
| L2 | How has AI changed your workflow in the last year? | hellointerview.com | P | covered by adoption Q&A story structure + §13.7 |
| L2 | Which tasks suit agents and which need care? | builtin.com | C | none |
| L2 | How do you use AI for test generation safely? | infoq.com | C | none |
| L2 | What does the productivity evidence say? | leaddev.com | C | none |
| L3 | How do you secure a terminal coding agent? | leaddev.com | C | none |
| L3 | Agent adds an unknown dependency: what do you check? | prachub.com | C | none |
| L3 | Deploy frequency up 40%, CFR doubled: what now? | dora.dev | C | none |
| L3 | When is AI-generated code ready to merge? | prachub.com | P | added Q&A |
| L3 | Review as a queue: why do review times explode? | leaddev.com | C | none |
| L3 | Perceived vs measured productivity | leaddev.com | C | none |
| L3 | Licensing and data-exposure concerns | leaddev.com | C | none |
| L3 | A senior teammate refuses AI tools | prachub.com | M | added Q&A |
| L4 | How do you evaluate AI coding tools for your team? | dataford.io | M | added §11.1 + Q&A |
| L4 | Lead adoption across teams without forcing one workflow | prachub.com | P | added §13.7 + Q&A |
| L4 | How do you measure whether AI improved output? | leaddev.com | C | none |
| L4 | Design the AI integration layer for ten teams | leaddev.com | C | none |
| L4 | How do you budget and control agent spend? | leaddev.com | M | added §11.1 (cost row), §13.7 |
| L4 | How do you protect juniors' learning? | resolve.ai | C | none |
| L4 | What goes into an AI usage policy? | dora.dev | P | added §13.7 |
| L4 | Pushed back on a popular tool (behavioural) | techinterviewhandbook.org | C | none |
| L5 | How will code review and delivery pipelines change? | leaddev.com | M | added Q&A |
| L5 | Amdahl's law limits on coding speed-ups | leaddev.com | C | none |
| L5 | Platform engineering and the paved road | dora.dev | C | none |
| L5 | Why does AI help less-experienced developers more? | infoq.com | C | none |
| L5 | Should candidates be allowed AI in interviews? | leaddev.com | OOS | hiring practice → p1-03 (not added) |

## p1-03-career-strategy

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | Tell me about yourself | greatfrontend.com | P | none (§8.3 helps; still partial) |
| L1 | Why move from backend into AI engineering? | glassdoor | C | none |
| L1 | What is STAR and how do you use it? | techinterviewhandbook.org | M | added §4.6 |
| L1 | What is a T-shaped profile? | yardstick.team | C | none |
| L1 | Which new AI roles exist and are they durable? | leaddev.com | C | none |
| L2 | Time you learned a technology quickly | glassdoor | C | none |
| L2 | Portfolio project and hardest decision | igotanoffer.com | C | none |
| L2 | How do hiring loops evaluate you? | techinterviewhandbook.org | C | none |
| L2 | How do you keep your skills current? | glassdoor | C | none |
| L2 | How do you present impact on a CV? | greatfrontend.com | C | none |
| L2 | How did you choose a key technology? | chitamoor.github.io | C | none |
| L3 | Disagreement with your manager | greatfrontend.com | M | added Q&A |
| L3 | A significant failure and what you learned | techinterviewhandbook.org | P | added Q&A |
| L3 | Leading through ambiguity | dataannotation.tech | M | added Q&A |
| L3 | Prioritising competing deadlines | glassdoor | M | added Q&A |
| L3 | Mentoring or growing someone | yardstick.team | P | §4.5 table only; still partial |
| L3 | A time your opinion changed | glassdoor | P | added (disagreement Q&A) |
| L3 | How do you know AI-generated code is correct? | leaddev.com | C | none |
| L4 | Senior vs staff: what is the difference? | teamblind.com | M | added §4.5 + Q&A |
| L4 | Influencing teams without authority | prepfully.com | M | added Q&A |
| L4 | Walk me through a system you designed end to end | igotanoffer.com | P | added §4.6 |
| L4 | Staff archetypes and which you fit | staffeng.com | P | added §4.5 |
| L4 | Lead says "stop hiring juniors" | teamblind.com | C | none |
| L4 | Evaluating a "prompt engineer" offer | leaddev.com | C | none |
| L4 | How does promotion evaluate you? | techinterviewhandbook.org | C | none |
| L5 | IC track vs management | startup.jobs | M | added Q&A |
| L5 | What does role history say about displacement? | teamblind.com | C | none |
| L5 | Skills that grow in value as AI writes code | leaddev.com | C | none |
| L5 | Multi-year positioning strategy | startup.jobs | C | none |
| L5 | Reading job-market statistics | startup.jobs | C | none |
| L5 | What does a principal do differently from staff? | startup.jobs | M | added §4.5 |
| L5 | Setting technical direction for an org | startup.jobs | OOS | → p1-01 (strategy Q&A added there) |

Remaining gaps: "Tell me about yourself" and mentoring stories have no model answer (minor).

## p13-01-ai-saas-platform

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is multi-tenancy? | techinterview.org | C | none |
| L1 | What is a token-bucket rate limiter? | designgurus.io | C | none |
| L1 | What is row-level security? | techinterview.org | C | none |
| L1 | Silo, pool, bridge: definitions | wa.aws.amazon.com | C | none |
| L1 | What is usage metering? | techinterview.org | C | none |
| L2 | Token bucket vs fixed vs sliding window | designgurus.io | C | none |
| L2 | How is tenant context propagated? | techinterview.org | C | none |
| L2 | How is a tenant provisioned? | techinterview.org | C | none |
| L2 | API keys vs SSO for tenants | techinterview.org | C | none |
| L2 | How do plan changes propagate? | techinterview.org | C | none |
| L3 | Prevent cross-tenant leaks in a pooled DB | techinterview.org | C | none |
| L3 | Concurrency-safe token bucket in Redis | designgurus.io | C | none |
| L3 | Reserve credits before vs charge after | techinterview.org | C | none |
| L3 | Redis is down: fail open or closed? | designgurus.io | C | none |
| L3 | Cancelled streams and billing | techinterview.org | C | none |
| L3 | Provider bill 4% above billed usage | techinterview.org | C | none |
| L3 | Exactly-once metering / dedupe | techinterview.org | C | none |
| L3 | Provider failover | learn.microsoft.com | C | none |
| L4 | One tenant causes 429s for all (noisy neighbour) | learn.microsoft.com | C | none |
| L4 | Schema migrations across pooled, bridge, silo fleet | techinterview.org | M | added §13.1 bullet + Q&A |
| L4 | Move a tenant pool→bridge with minimal downtime | wa.aws.amazon.com | C | none |
| L4 | Data residency and multi-region | techinterview.org | C | none |
| L4 | 50× tenants and more regions (cells) | wa.aws.amazon.com | P | added Q&A |
| L4 | Tenant deletion / crypto-shredding | techinterview.org | C | none |
| L4 | Gateway build vs buy | chitamoor.github.io | C | none |
| L5 | Pricing a feature with 100× cost variance | techinterview.org | C | none |
| L5 | What would you build differently / buy instead? | igotanoffer.com | M | added Q&A |
| L5 | Unit economics and plan margins | techinterview.org | C | none |
| L5 | Balancing customer needs vs platform safety | glassdoor | C | none |
| L5 | Prompt injection via tenant content | prachub.com | OOS | → p11-05-ai-llm-security |

## p13-02-enterprise-rag-platform

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is RAG? | datacamp.com | C | none |
| L1 | Embeddings and vector search | datacamp.com | C | none |
| L1 | What is chunking? | zerotomastery.io | C | none |
| L1 | What is hybrid search? | zerotomastery.io | C | none |
| L1 | What is reranking? | datacamp.com | C | none |
| L2 | How does incremental indexing work? | educative.io | C | none |
| L2 | Citations and abstention | educative.io | C | none |
| L2 | Reciprocal rank fusion | datacamp.com | C | none |
| L2 | pgvector vs dedicated vector DB | prachub.com | C | none |
| L2 | How do you evaluate RAG? | datacamp.com | C | none |
| L3 | Why not retrieve top-50 then filter by ACL? | dev.to | C | none |
| L3 | Restricted doc still appeared in an answer | dev.to | C | none |
| L3 | nDCG dropped for one tenant | prachub.com | C | none |
| L3 | Prompt injection through documents | prachub.com | C | none |
| L3 | Debugging a wrong answer in production | spawn08.github.io | P | added Q&A |
| L3 | Follow-up questions / query rewriting | educative.io | P | added Q&A |
| L3 | Latency budget for search | prachub.com | C | none |
| L3 | Embedding-model migration without mixed vectors | educative.io | C | none |
| L4 | Permission-aware RAG over many sources | prachub.com | C | none |
| L4 | Multi-tenant storage | prachub.com | C | none |
| L4 | 10× corpus, 5× queries: what breaks? | spawn08.github.io | P | added Q&A |
| L4 | Build vs buy | educative.io | C | none |
| L4 | PII, retention, governance | dev.to | C | none |
| L4 | Cost controls | prachub.com | C | none |
| L4 | Freshness vs cost | prachub.com | C | none |
| L5 | Long context vs RAG | thecuriousmak.substack.com | M | added §11.5 + Q&A |
| L5 | Evolution toward agentic / graph RAG | medium.com (AI architect Qs) | P | added Q&A |
| L5 | Index vs federation | educative.io | C | none |
| L5 | Saying no to a stakeholder (behavioural) | glassdoor | C | none |
| L5 | Fine-tuning vs RAG | datacamp.com | OOS | → p8-03 / p8-04 |

## p13-03-realtime-event-processing

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | Event time vs processing time | datavidhya.com | C | none |
| L1 | What is a watermark? | dev.to | C | none |
| L1 | Partitions and consumer groups | techinterview.org | C | none |
| L1 | What is a checkpoint? | datavidhya.com | C | none |
| L1 | What does exactly-once mean? | techinterview.org | C | none |
| L2 | Flink vs Kafka Streams | dev.to | C | none |
| L2 | Allowed lateness and side outputs | datavidhya.com | C | none |
| L2 | Topic design and keys | techinterview.org | C | none |
| L2 | Bounded-state sliding count | techinterview.org | C | none |
| L2 | Sync vs async scoring | datavidhya.com | C | none |
| L3 | Design real-time card fraud detection | techinterview.org | C | none |
| L3 | Lag zero but sink receives no rows | datavidhya.com | C | none |
| L3 | A rule blocked thousands of good cards | techinterview.org | C | none |
| L3 | Schema and state evolution | datavidhya.com | C | none |
| L3 | Backpressure and hot keys | datavidhya.com | C | none |
| L3 | Replay and backfill | datavidhya.com | C | none |
| L3 | Choosing thresholds / false-positive cost | techinterview.org | C | none |
| L3 | Label delay, training-serving skew, drift | techinterview.org | P | added Q&A |
| L4 | Region failure / DR | hashnode.com | M | added §13.6 + Q&A |
| L4 | 10× seasonal peak | prepfully.com | P | added Q&A |
| L4 | Lambda vs Kappa | datavidhya.com | C | none |
| L4 | Shadow / champion-challenger rollout | techinterview.org | C | none |
| L4 | Cost of the platform | datavidhya.com | C | none |
| L4 | Exactly-once across heterogeneous sinks | techinterview.org | C | none |
| L4 | Online feature store design | techinterview.org | C | none |
| L5 | Detecting fraud rings (graph) | techinterview.org | M | added Q&A |
| L5 | History: Lambda → unified streaming | datavidhya.com | C | none |
| L5 | Dataflow model / ABS first principles | confluent.io | C | none |
| L5 | Data-pipeline incident story (behavioural) | glassdoor | C | none |
| L5 | Card data handling (tokenised IDs) | prepfully.com | C | none |

## p13-04-ai-analytics-platform

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is text-to-SQL? | dataford.io | C | none |
| L1 | What is a semantic layer? | letsdatascience.com | C | none |
| L1 | What is a lakehouse? | letsdatascience.com | C | none |
| L1 | What are structured outputs? | dev.to | C | none |
| L1 | What is execution accuracy? | arxiv.org (survey) | C | none |
| L2 | Why not let the model write SQL directly? | letsdatascience.com | C | none |
| L2 | Compiling a metric query | letsdatascience.com | C | none |
| L2 | Golden-set evaluation | dev.to | C | none |
| L2 | Handling ambiguous questions | blogs.oracle.com | C | none |
| L2 | Snapshot-keyed caching | dev.to | C | none |
| L3 | Layers that stop a generated DELETE | dev.to | C | none |
| L3 | Row-level security for regional managers | dev.to | C | none |
| L3 | SQL table allow-list edge cases | dev.to | C | none |
| L3 | Prompt injection asking for all emails | dev.to | C | none |
| L3 | Assistant number differs from finance | letsdatascience.com | C | none |
| L3 | LLM bill doubled | dev.to | C | none |
| L3 | Dry runs and scan limits | dev.to | C | none |
| L3 | Latency targets and streaming | medium.com (Pinterest) | C | none |
| L4 | Scale catalog to thousands of metrics | medium.com (Pinterest) | M | added §13.6 + Q&A |
| L4 | Agent vs pipeline | letsdatascience.com | C | none |
| L4 | Where the semantic layer lives | letsdatascience.com | C | none |
| L4 | Metric ownership and governance at scale | letsdatascience.com | P | added §13.6 |
| L4 | Rollout so executives trust numbers | dev.to | P | added Q&A |
| L4 | Paired tests between versions | dev.to | C | none |
| L4 | Dashboard warming capacity | dev.to | C | none |
| L5 | Will NL analytics replace BI? | letsdatascience.com | M | added Q&A |
| L5 | History: OLAP cubes → lakehouse | arxiv.org | C | none |
| L5 | What Spider/BIRD benchmarks measure | arxiv.org | C | none |
| L5 | Saying no for safety (behavioural) | glassdoor | C | none |
| L5 | Schema linking over many raw tables | medium.com (Pinterest) | P | added §13.6 |

## p13-05-secure-microservices

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is zero trust? | nitinkc.github.io | C | none |
| L1 | What is mTLS? | nhimg.org | C | none |
| L1 | OAuth access tokens / JWT basics | nitinkc.github.io | C | none |
| L1 | PDP vs PEP | designgurus.io | C | none |
| L1 | What is an SBOM? | goteleport.com | C | none |
| L2 | Why token exchange instead of forwarding? | nitinkc.github.io | C | none |
| L2 | mTLS vs tokens: why both? | nhimg.org | C | none |
| L2 | OPA vs @PreAuthorize | devx.com | C | none |
| L2 | Dynamic secrets | goteleport.com | C | none |
| L2 | Image signing and admission | goteleport.com | C | none |
| L3 | Resource-server delegated-token check | nitinkc.github.io | C | none |
| L3 | Critical Java CVE: next four hours | glassdoor | C | none |
| L3 | Vault down | designgurus.io | C | none |
| L3 | Fail open vs fail closed | designgurus.io | C | none |
| L3 | Token lifetime and exposure | nitinkc.github.io | C | none |
| L3 | Tamper-evident audit logging | dataford.io | C | none |
| L3 | Sidecar vs ambient mesh latency | thenewstack.io | C | none |
| L3 | Break-glass access | konghq.com | C | none |
| L4 | Introduce zero trust into a brownfield estate | infoworld.com | P | added Q&A |
| L4 | Identity across clusters and clouds | designgurus.io | M | added §13.6 + Q&A |
| L4 | Mapping controls to compliance (PCI DSS) | wso2.com | M | added §13.6 |
| L4 | Building and maintaining the threat model | konghq.com | C | none |
| L4 | Security control that slowed teams (behavioural) | glassdoor | C | none |
| L4 | Detection rules for day one | levelblue.com | C | none |
| L4 | Ensuring only your code runs | goteleport.com | C | none |
| L5 | AI agents / non-human identities as callers | nhimg.org | M | added §13.6 + Q&A |
| L5 | Crypto agility / post-quantum | designgurus.io | M | added §13.6 + Q&A |
| L5 | BeyondCorp and the history of zero trust | cncf.io | C | none |
| L5 | How much zero trust is enough? | konghq.com | C | none |
| L5 | Edge DDoS / rate limiting | konghq.com | OOS | → p2-02-scaling-traffic |

## p13-06-developer-productivity-platform

| Lvl | Question | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is platform engineering / an IDP? | techtarget.com | C | none |
| L1 | What is a golden path? | platformengineering.org | C | none |
| L1 | What is a software catalog? | techtarget.com | C | none |
| L1 | What are the DORA metrics? | dora.dev | C | none |
| L1 | What is MCP? | startup.jobs | C | none |
| L2 | SPACE and DevEx frameworks | chitamoor.github.io | C | none |
| L2 | Anatomy of an AI code review | startup.jobs | C | none |
| L2 | Golden path from form to first deploy | platformengineering.org | C | none |
| L2 | Chunking a large diff | startup.jobs | C | none |
| L2 | Computing lead time correctly | oneuptime.com | C | none |
| L3 | Avoiding false positives in AI review | startup.jobs | C | none |
| L3 | Bot got noisier after model upgrade | startup.jobs | C | none |
| L3 | Securing the MCP server | startup.jobs | C | none |
| L3 | AI postmortem with a wrong root cause | startup.jobs | C | none |
| L3 | Bot cost tripled | startup.jobs | C | none |
| L3 | Confidence in precision / calibration | startup.jobs | C | none |
| L3 | Review wait time (Little's law) | chitamoor.github.io | C | none |
| L3 | Template upgrades for existing services | platformengineering.org | P | added §13.7 |
| L4 | Measuring productivity without perverse incentives | chitamoor.github.io | C | none |
| L4 | Golden path optional vs mandated | platformengineering.org | C | none |
| L4 | Migrating hundreds of brownfield services | startup.jobs | M | added §13.7 + Q&A |
| L4 | Justifying/funding the platform team | startup.jobs | M | added §13.7 + Q&A |
| L4 | Convincing sceptical senior engineers | startup.jobs | C | none |
| L4 | Role of a platform team (Team Topologies) | techtarget.com | C | none |
| L4 | Backstage build vs buy | techtarget.com | C | none |
| L5 | When not to use an LLM | startup.jobs | C | none |
| L5 | How the platform changes as agents write code | dora.dev | P | added Q&A |
| L5 | Platform as a product | platformengineering.org | C | none |
| L5 | Platform vs renamed ops ticket queue | platformengineering.org | C | none |
| L5 | Supporting a polyglot estate | startup.jobs | M | added §13.7 |

## roadmap.html (front matter: coverage report)

- **Chapter coverage:** all 72 chapter ids in `toc.js` are linked from a month block; no links to non-existent chapters. Per-month chapter counts in "The year at a glance" match the month blocks (month 1's "7" includes the roadmap page itself).
- **Cross-references checked:** "After the twelve months" part references (Part 2, 8, 9–10, 11, 13) match `toc.js`; resources named (DDIA, Google SRE books, Kwon et al. PagedAttention at SOSP 2023) are correct.
- **Gap found and fixed:** the plan had no guidance on how preparation differs by target level (senior / staff / principal) or on building a behavioural story bank. Added a new `interview-readiness` section before "After the twelve months", linking to the new p1-03 §4.5–4.6.
- No factual errors found that required correction.

## Notes

- Running `python3 tools/build.py` once without arguments (to confirm the full book still validates) regenerated `assets/js/search-index.js`. The content is generated from the chapters and is correct, but it is an asset file outside this assignment's edit scope; regenerate or revert it as the coordinator prefers.
- New facts introduced and their basis: EU AI Act entry into force 1 Aug 2024 (EUR-Lex link, phased dates tagged Version-sensitive); RFC 8693 `act` claim (RFC link); NIST FIPS 203/204/205 published Aug 2024; Larson's four staff archetypes (staffeng.com link); "Lost in the Middle" (arXiv 2307.03172); OMG MDA 2001; Jevons 1865; AWS cell-based architecture guidance (docs link). Opinions and predictions are tagged Opinion.
