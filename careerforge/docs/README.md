# CareerForge AI — Architecture & Implementation Plan

Status: **Phase 1 (Foundation) implemented and verified locally; not yet deployed to real infrastructure.**
Plan approved 2026-12-01; Phase 1 report 2026-12-05.

The numbered documents below are the pre-implementation design (master prompt, section 14). Where Phase 1 differs
from them, the ADRs and the "as built" notes take precedence.

## Phase 1 documents

| Document | File |
|----------|------|
| Phase 1 verification report: what works, how it was tested, known gaps | [phase-1-report.md](phase-1-report.md) |
| Local development setup and configuration reference | [setup.md](setup.md) |
| Deployment: Oracle VM (Plan A), Cloud Run (Plan B), Firebase Hosting | [deploy.md](deploy.md) |
| ADR-001: platform versions and library compatibility | [adr/001-platform-compatibility.md](adr/001-platform-compatibility.md) |
| ADR-002: career profile stored as one validated JSON document | [adr/002-profile-aggregate-jsonb.md](adr/002-profile-aggregate-jsonb.md) |
| API as built in Phase 1 | [04-api-spec.md § Phase 1 as built](04-api-spec.md#phase-1-as-built) |

## Design documents

| # | Deliverable | File |
|---|-------------|------|
| 1 | Product Requirement Document | [01-prd.md](01-prd.md) |
| 2 | Functional requirements | [01-prd.md §5](01-prd.md#5-functional-requirements) |
| 3 | Non-functional requirements | [01-prd.md §6](01-prd.md#6-non-functional-requirements) |
| 4 | User journeys | [01-prd.md §4](01-prd.md#4-user-journeys) |
| 5 | System architecture diagram | [02-architecture.md](02-architecture.md) |
| 6 | Database schema | [03-data-model.md](03-data-model.md) |
| 7 | API specification | [04-api-spec.md](04-api-spec.md) |
| 8 | AI processing architecture | [05-ai-architecture.md](05-ai-architecture.md) |
| 9 | UI/UX wireframes | [06-ui-ux-wireframes.md](06-ui-ux-wireframes.md) |
| 10 | Deployment architecture | [07-infrastructure-deployment-cost.md](07-infrastructure-deployment-cost.md) |
| 11 | Infrastructure cost analysis | [07-infrastructure-deployment-cost.md §6](07-infrastructure-deployment-cost.md#6-cost-analysis) |
| 12 | Phased implementation plan, risks, QA | [08-implementation-plan.md](08-implementation-plan.md) |
| — | Oracle server inspection script (read-only) | [../infra/oracle/inspect.sh](../infra/oracle/inspect.sh) |

## Approved decisions

These depart from, or narrow, the master prompt. Each one is explained in the linked doc.

1. **Spring Boot 4.1 (not 3.x).** Open-source support for Spring Boot 3.5, the last 3.x line,
   ended on 2026-06-30. Starting a new product on an unsupported line is a security liability.
   Spring Boot 4.1 still runs on Java 21. ([02-architecture.md §3](02-architecture.md#3-technology-choices))
2. **Java 21 LTS now, Java 25 LTS as a runtime upgrade in Phase 5.** The build and CI toolchain
   available here is JDK 21. Java 25's compact object headers would cut heap use on a small VM.
3. **PostgreSQL is the only primary datastore. Firestore is not used for application data.**
   The domain is relational (versions, requirements, evidence, snapshots). Firestore's Spark quota
   is 50k reads/day, and splitting data across two stores doubles the security surface.
   Firebase is still used for **Auth** and **Hosting**. Firestore and Storage rules ship as deny-all.
4. **No Cloud Storage for Firebase.** Since February 2026, Spark projects cannot use it.
   Raw uploads are parsed in memory and deleted by default, so only extracted text is kept.
   Retention is configurable.
5. **Market Intelligence uses permitted sources only:** public ATS job-board APIs
   (Greenhouse, Lever, Ashby, and similar) for a curated list of employers, plus Adzuna's registered API
   and the user's own JDs. LinkedIn, Indeed, Naukri and Glassdoor will **not** be collected.
   Coverage for India will be thinner than for the US, UK and EU, and the UI will say so.
6. **No Spring AI. A thin in-house provider adapter instead.** This gives exact control over BYOK
   per-user keys, token accounting, JSON-schema validation and retries, with fewer dependencies.
7. **Single instance, no Redis and no message broker.** Caching uses Caffeine plus a durable
   AI-result cache in Postgres. Background jobs use a Postgres job table
   (`FOR UPDATE SKIP LOCKED`). Rate limiting uses Bucket4j in memory.

## Information still needed before deployment

| Needed | Why | How |
|--------|-----|-----|
| Output of `infra/oracle/inspect.sh` on your VM and the OCI limits commands in it | Decide Plan A (Oracle) or Plan B (fallback). The A1 allowance reportedly dropped to 2 OCPU / 12 GB in 2026, and I could not verify that for your tenancy | Run it on the server and paste the report |
| Whether your Oracle account is Always Free only or Pay-As-You-Go | Idle-reclamation and A1 limits differ by account type | OCI console → Billing |
| A domain or subdomain for the API | HTTPS on Oracle needs a hostname for Let's Encrypt | Any registrar, or a subdomain you own |
| Which AI provider(s) you will use first | Sets the default adapter and model routing | e.g. OpenAI-compatible, Anthropic, local Ollama |
| Intended audience: personal/invite-only or public sign-up | Public sign-up needs a privacy policy and terms, and has GDPR and India DPDP Act implications | — |
