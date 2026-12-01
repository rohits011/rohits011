# 7. Infrastructure, Deployment & Cost

## 1. What I could and could not verify

I **cannot access your Oracle tenancy** from this environment. Its Oracle and OCI documentation hosts
are also not reachable from here. Nothing below assumes your actual quotas. The figures are what public
sources say as of 2026-12-01. **Plan A is confirmed only after you run
[`infra/oracle/inspect.sh`](../infra/oracle/inspect.sh) and paste the output.**

Public information found during research (needs confirmation for your account):

| Item | Publicly reported (2026) | Confidence |
|------|--------------------------|------------|
| Ampere A1 Always Free pool | **Reduced to 2 OCPU / 12 GB** tenancy-wide (from 4 / 24). Docs reportedly changed mid-June 2026; Oracle emailed users to comply by **18 Aug 2026**; over-limit instances were disabled or terminated | Medium: multiple news and community reports, Oracle docs not directly readable here |
| PAYG accounts | Conflicting reports on whether PAYG tenancies keep 4 / 24 | Low |
| AMD E2.1.Micro | Historically 2 instances, 1/8 OCPU, 1 GB RAM each | Medium |
| Idle reclamation | Always Free instances can be reclaimed if, over 7 days, CPU p95 < 20 %, network < 20 %, and (A1 only) memory < 20 % | Medium-high (Oracle doc quoted in search results) |
| Block storage | Historically 200 GB total Always Free (boot + block) | Medium |
| Firebase Spark | Hosting 10 GB storage, ~360 MB/day transfer; Auth available; Firestore 50k reads / 20k writes per day, 1 GiB | High (Firebase pricing pages) |
| Cloud Storage for Firebase | **Requires Blaze since Feb 2026**; not available on Spark | High (Firebase FAQ) |
| Cloud Functions | Require Blaze; **not used** | High |

## 2. Plan A: Firebase Hosting + Oracle VM (preferred)

```mermaid
flowchart TB
  subgraph Firebase[Firebase project · Spark plan]
    H[Hosting: Angular build<br/>CSP + HSTS headers in firebase.json]
    AU[Authentication: Google + Email/Password<br/>authorised domains locked]
    R[firestore.rules / storage.rules = deny all]
  end
  subgraph OCI[Oracle Cloud · 1 VM]
    direction TB
    FW[OCI Security List + host firewall:<br/>22 from your IP only, 80/443 public]
    subgraph DC[docker compose]
      N[nginx:alpine  ~15 MB RAM<br/>TLS via certbot, HTTP/2, gzip,<br/>limit_req, client_max_body_size 6m]
      A[careerforge-api  JVM<br/>-Xmx512m -XX:+UseSerialGC<br/>-XX:MaxMetaspaceSize=160m<br/>virtual threads]
      P[postgres:17-alpine<br/>shared_buffers 128MB<br/>max_connections 30]
      B[backup sidecar: nightly pg_dump → age → OCI Object Storage]
    end
    V[(Block volume: /var/lib/postgresql)]
  end
  H -. API calls .-> N --> A --> P --> V
```

**Memory budget (target):**

| Process | Budget |
|---------|--------|
| API (heap 512 MB + metaspace + threads + direct buffers) | ≤ 768 MB RSS |
| PostgreSQL | ≤ 350 MB |
| Nginx + certbot | ≤ 40 MB |
| OS + Docker | ~ 300 MB |
| **Total** | **≈ 1.5 GB** |

Resulting sizing recommendation:
- **A1 1 OCPU / 6 GB:** comfortable. It leaves half the reported 2 OCPU / 12 GB pool for other uses.
- **A1 2 OCPU / 12 GB:** comfortable. Phase 5 can raise the heap for parallel renders.
- **E2.1.Micro (1 GB):** not viable for API + Postgres together. Use Plan B's Neon database with the
  API on the Micro and a 2 GB swap file. Expect slow PDF renders.

**Idle reclamation:** a 1.5 GB footprint on a 6 GB A1 is about 25 % memory, which keeps it above the
memory threshold. Do **not** run artificial CPU-burning "keep-alive" scripts: they waste the pool and
may breach terms. If your account is PAYG, follow Oracle's current guidance. Set a $1 budget alert.

**Hostname/TLS:** the API needs a DNS name (`api.<your-domain>`) for Let's Encrypt. The Angular app
calls it cross-origin. CORS allows only the Firebase Hosting domains. Firebase Hosting rewrites cannot
proxy to non-Google backends, so a same-origin setup is not possible without Cloud Run.

**Deploy pipeline (GitHub Actions):**
1. PR: backend tests (Testcontainers), frontend unit tests, Playwright e2e against docker compose,
   matching regression suite, `ApplicationModules.verify()`, dependency vulnerability scan.
2. main: build a **multi-arch image** (`linux/arm64` for A1, `linux/amd64`) → push to GHCR (free
   for private images within limits) → SSH deploy step: `docker compose pull && up -d`
   → health check → automatic rollback to the previous tag on failure.
3. Frontend: `ng build` → `firebase deploy --only hosting` (service-account token in GitHub secrets).

**Secrets on the VM:** `/opt/careerforge/secrets/*` (root-owned, 0400), mounted as Docker secrets:
DB password, `CF_KEY_ENCRYPTION_KEY` (BYOK encryption master key), platform AI keys, Adzuna key.
They are never in the image or in git.

## 3. Hardening checklist (Plan A)

- Ubuntu 24.04 minimal (arm64), unattended-upgrades, SSH key-only, fail2ban, no root login.
- Oracle images ship iptables rules that block 80/443 by default. Open them explicitly, in both the
  security list and the host firewall.
- Postgres is not published on the host network (compose-internal network only).
- Nginx: TLS 1.2+, HSTS, `server_tokens off`, request-ID header, JSON access log without query strings.
- Containers run as non-root with read-only root filesystems where possible and `mem_limit` set per
  service, so a leak cannot take down the VM.
- Backups: nightly encrypted with `age`, retained for 7 days, with a restore drill documented and
  tested in Phase 5.

## 4. Firebase configuration

- Auth providers: Google, Email/Password (email verification required before AI features).
- Authorised domains: hosting domains + `localhost` (dev only).
- Hosting headers: CSP (`connect-src` limited to the API domain plus Firebase Auth endpoints), HSTS,
  `X-Content-Type-Options`, `Referrer-Policy`, `Permissions-Policy`.
- `firestore.rules` and `storage.rules`: `allow read, write: if false;`. They are deployed explicitly,
  so that enabling those products later cannot expose data by default.
- No Cloud Functions, so the project stays on Spark.

## 5. Plan B: fallback deployment

Use Plan B if inspection shows A1 capacity is unavailable (or Micro only), or if the tenancy is at
risk of reclamation.

| Component | Plan B choice | Cost and caveats |
|-----------|---------------|------------------|
| Frontend + Auth | Firebase Hosting + Auth (unchanged) | $0 on Spark |
| API | **Google Cloud Run** (same container image), min instances 0, 1 vCPU / 1 GiB, concurrency 20 | Monthly free tier (reported 180k–240k vCPU-s, 360k–450k GiB-s, 2M requests). **Needs a billing account**; set a budget alert and a max-instances cap of 2. Cold start for Spring Boot is ~3–6 s; mitigated by AppCDS / AOT cache (Phase 5) |
| Background jobs | Same Postgres job table; worker runs inside request-serving instances with CPU always allocated **off** → long jobs need a Cloud Run Job or an on-request worker | Design keeps jobs idempotent and resumable for this reason |
| Database | **Neon Postgres free** (reported 1 GB per project, 100 CU-hours/month, scale-to-zero) | Market raw text retention cut to 14 days to fit 1 GB |
| Backups | Neon point-in-time restore window + weekly `pg_dump` to a private location | |

**Plan C (no billing account at all):** API on the E2.1.Micro (1 GB, 2 GB swap) with Neon, and
market collection disabled or run less often. It works for single-user or personal use only.

All plans use the **same image and configuration keys**. Only environment variables differ.

## 6. Cost analysis

### Infrastructure

| Item | Plan A | Plan B | Notes |
|------|--------|--------|-------|
| Frontend hosting | $0 | $0 | Spark limits are ample for this app's bundle size |
| Auth | $0 | $0 | Spark Auth; phone/SMS auth not used |
| Compute | $0 (within Always Free) | $0 within the Cloud Run free tier at low traffic | Plan B needs billing enabled |
| Database | $0 (on VM) | $0 (Neon free) | |
| Backups | $0 (OCI Object Storage Always Free, verify quota) | $0 | |
| Container registry | $0 (GHCR) | $0 / Artifact Registry free 0.5 GB | |
| Domain | ~$10–15 / year (optional but recommended) | same | Free DNS via Cloudflare or the registrar |
| **Total fixed** | **≈ $0 – $15 / year** | **≈ $0 – $15 / year** | |

### AI (variable, the only real cost)

I am not quoting provider prices: they change often and differ by model. Cost is computed at runtime
from per-model prices you enter on the AI configuration page:

```
cost_per_flow = Σ_ops (input_tok × price_in + output_tok × price_out) / 1e6
monthly       = flows_per_user_per_month × users × (1 − cache_hit_rate) × cost_per_flow
```

The full tailoring flow (J2) is estimated at **~20–30k input and ~8–12k output tokens** uncached
([05 §9](05-ai-architecture.md#9-cost-controls)). Ways to keep it low:
- small models for extraction and classification;
- the JD analysis cache (the same JD is analysed once across retries);
- deterministic matching first (fewer LLM-assessed items);
- BYOK, so heavy users pay for their own usage;
- a local Ollama endpoint for development and evaluation.

The local model runs on your own hardware, **never on the Oracle VM**.

### Market data

| Source | Cost | Constraint |
|--------|------|-----------|
| Greenhouse / Lever / Ashby / Workable / SmartRecruiters public board APIs | $0 | Per-company boards only, so we maintain a curated employer list per region. Respect rate limits and robots. Attribute and link to the original posting |
| Adzuna API | Free key (evaluation tier, reported ~250 calls/day) | Terms must be reviewed before production use and display. Use the `salary_is_predicted` flag to exclude predicted salaries. India (`in`) reportedly supported |
| User-provided JDs | $0 | Used for that user's own analysis only. Never pooled across users without explicit opt-in |
| LinkedIn, Indeed, Naukri, Glassdoor | — | **Not collected.** Their terms prohibit automated scraping |
