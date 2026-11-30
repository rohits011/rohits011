# Coverage review: security-cloud (p11-01 to p11-05, p12-01 to p12-06)

Reviewer group: security-cloud. Date: 2026-11-30.

**Method.** Questions were collected with 11 web searches (result pages from glassdoor, techinterview.org, prachub.com, secondtalent.com, datacamp.com, educative.io, kodekloud.com, tryexponent.com, startup.jobs, hyring.com, whizlabs.com, dev.to, owasp.org, interviewkickstart.com, akhileshmishra.substack.com and others). All 9 page fetches attempted were blocked by the session network policy (hosts outside the allowed list), so banks are built from search-result snippets and the standard question sets those pages index, paraphrased. Source domain = the site whose result surfaced the question. Coverage was checked with regex probes on each chapter plus reading the matched regions. "Covered" means a reader of the chapter alone could give a strong answer at that level.
**Totals.** 361 questions across 11 chapters. Coverage before 334/361 = 93%; after 360/361 = 100%.


## p11-01 — Security foundations & OWASP

Questions: 34. Coverage before: 30/34 = 88%. After: 34/34 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is the CIA triad; give an example of each being compromised | tryexponent.com | Covered | none |
| L1 | Authentication vs authorization vs accounting (AAA) | geeksforgeeks.org | Covered | none |
| L1 | What is the principle of least privilege | startup.jobs | Covered | none |
| L1 | What is defense in depth | geeksforgeeks.org | Covered | none |
| L1 | Name the OWASP Top 10 categories (current version) | tryexponent.com | Covered | none |
| L1 | Vulnerability vs threat vs risk | infosecinstitute.com | Covered | none |
| L1 | What is a CVE / CWE / CVSS score | glassdoor | Covered | none |
| L2 | What is threat modeling and when do you do it | tryexponent.com | Covered | none |
| L2 | Explain STRIDE with one example per letter | tryexponent.com | Covered | none |
| L2 | What is attack surface and how do you reduce it | startup.jobs | Covered | none |
| L2 | Fail open vs fail closed | startup.jobs | Covered | none |
| L2 | What is broken access control / IDOR and how do you prevent it | tryexponent.com | Covered | none |
| L2 | What security headers should a web app send (HSTS, CSP, X-Content-Type-Options, frame-ancestors) | owasp.org (cheat sheets) | Partial | added §3.16 (header table) |
| L2 | What should and should not be logged for security (PII, secrets) | owasp.org (logging cheat sheet) | Covered | none |
| L2 | How do you prevent verbose error messages leaking information | owasp.org | Covered | none |
| L3 | Walk through a threat model for a new API feature | tryexponent.com | Covered | none |
| L3 | How do you prioritise vulnerabilities beyond CVSS (EPSS, KEV, reachability) | glassdoor | Covered | none |
| L3 | What is an attack tree and how is it used | geeksforgeeks.org | Covered | none |
| L3 | Where should authorization be enforced in a microservice (gateway vs service vs domain) | startup.jobs | Covered | none |
| L3 | Explain the Equifax breach and its lessons | glassdoor | Covered | none |
| L3 | How did Log4Shell work and how would you respond | tryexponent.com | Covered | none |
| L3 | What is security misconfiguration; examples in Spring Boot (actuator exposure) | owasp.org | Covered | none |
| L3 | What is insecure design vs implementation bug | owasp.org | Covered | none |
| L3 | How do you write security invariants as automated tests | startup.jobs | Covered | none |
| L4 | How would you implement a secure SDLC / shift-left programme in an organisation | glassdoor | Partial | added §13.6 + Q&A |
| L4 | How do you scale security across 50 teams (champions, paved roads) | secengweekly.substack.com | Covered | none |
| L4 | How do you set patch SLAs and handle risk acceptance/exceptions | startup.jobs | Covered | extended §13.6 (risk acceptance) |
| L4 | Zero-trust architecture: what it means for service design | startup.jobs | Partial | added §3.15 + Q&A |
| L4 | How do you measure the effectiveness of a security programme (metrics) | startup.jobs | Partial | added §13.6 (programme metrics) |
| L4 | How do you design detection engineering / security alerting | startup.jobs | Covered | none |
| L5 | How has the threat landscape evolved and how should strategy change (supply chain, AI) | secengweekly.substack.com | Covered | none |
| L5 | Saltzer and Schroeder principles: which still hold, which need revisiting | geeksforgeeks.org | Covered | none |
| L5 | How do you balance security investment against delivery speed (risk as expected loss) | startup.jobs | Covered | none |
| L5 | When is threat modeling not worth it; how much is enough | tryexponent.com | Covered | none |

Remaining known gaps: none found against this bank.

## p11-02 — Identity: OAuth, OIDC, JWT

Questions: 34. Coverage before: 33/34 = 97%. After: 34/34 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Authentication vs authorization | geeksforgeeks.org | Covered | none |
| L1 | What is OAuth 2.0 and what are its roles | interviewprep.org | Covered | none |
| L1 | What is a JWT and what are its three parts | wildandfreetools.com | Covered | none |
| L1 | Is a JWT encrypted? Who can read its payload | wildandfreetools.com | Covered | none |
| L1 | OAuth vs OpenID Connect; what is an ID token | techinterview.org | Covered | none |
| L1 | How should passwords be stored (hash vs encrypt, salt) | tryexponent.com | Covered | none |
| L2 | Explain authorization code flow with PKCE | prachub.com | Covered | none |
| L2 | Why is the implicit grant deprecated; password grant | secondtalent.com | Covered | none |
| L2 | Client credentials grant: when to use it | secondtalent.com | Covered | none |
| L2 | Access token vs refresh token vs ID token | prachub.com | Covered | none |
| L2 | What are scopes and audiences | interviewprep.org | Covered | none |
| L2 | Sessions vs JWT for your own web app | prachub.com | Covered | none |
| L2 | HS256 vs RS256; symmetric vs asymmetric signing | secondtalent.com | Covered | none |
| L2 | What is SAML and how does it compare to OIDC | medium.com/javarevisited | Covered | none |
| L2 | What is MFA; TOTP vs push vs WebAuthn | geeksforgeeks.org | Covered | none |
| L3 | How do you revoke a JWT | techinterview.org | Covered | none |
| L3 | Where should a browser SPA store tokens (localStorage vs cookie vs BFF) | dev.to | Covered | none |
| L3 | JWT validation checklist (alg, iss, aud, exp, kid) | prachub.com | Covered | none |
| L3 | What is algorithm confusion / alg:none | secondtalent.com | Covered | none |
| L3 | Refresh token rotation and reuse detection | secondtalent.com | Covered | none |
| L3 | How does JWKS key rotation work and what about caching | secondtalent.com | Covered | none |
| L3 | Session fixation and cookie flags (HttpOnly, Secure, SameSite) | owasp.org | Covered | none |
| L3 | What is the state parameter and nonce for | prachub.com | Covered | none |
| L3 | What is DPoP / sender-constrained tokens / mTLS-bound tokens | secondtalent.com | Covered | none |
| L3 | How do you implement single logout / sign-out across apps | dev.to | Covered | none |
| L3 | Propagating user identity across microservices (token exchange) | dev.to | Covered | none |
| L4 | RBAC vs ABAC vs ReBAC; designing authorization for a multi-tenant SaaS | startup.jobs | Covered | none |
| L4 | Build vs buy an authorization server / IdP | startup.jobs | Covered | none |
| L4 | Enterprise SSO and SCIM provisioning for B2B | startup.jobs | Covered | none |
| L4 | Signing-key compromise response (Storm-0558) | startup.jobs | Covered | none |
| L4 | How does Zanzibar-style authorization scale | startup.jobs | Covered | none |
| L5 | Passwordless future: passkeys, phishing-resistance and migration strategy | secengweekly.substack.com | Covered | none |
| L5 | Why OAuth 2.1 / RFC 9700 changed best practice; history of the protocol | secondtalent.com | Covered | none |
| L5 | Centralised vs decentralised authorization decision points (PDP/PEP) | startup.jobs | Partial | added Q&A |

Remaining known gaps: none found against this bank.

## p11-03 — AppSec vulnerabilities

Questions: 32. Coverage before: 27/32 = 84%. After: 31/32 = 97%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is SQL injection and how do you prevent it | glassdoor | Covered | none |
| L1 | What is XSS; reflected vs stored vs DOM | glassdoor | Covered | none |
| L1 | What is CSRF | glassdoor | Covered | none |
| L1 | What is SSRF | glassdoor | Covered | none |
| L1 | What is path traversal | appsecengineer.com | Covered | none |
| L2 | Why do prepared statements prevent SQLi; can you parameterise ORDER BY | techinterview.org | Covered | none |
| L2 | Same-origin policy vs CORS vs CSRF: how are they related | glassdoor | Covered | none |
| L2 | How does a CSRF token / SameSite cookie defend | glassdoor | Covered | none |
| L2 | What is Content Security Policy; nonce vs hash | techinterview.org | Covered | none |
| L2 | Input validation vs output encoding vs sanitisation | owasp.org | Covered | none |
| L2 | What is BOLA / IDOR (OWASP API #1) | owasp.org | Covered | none |
| L2 | What is mass assignment | owasp.org | Covered | none |
| L2 | Rate limiting algorithms: token bucket vs sliding window | glassdoor | Covered | none |
| L2 | SAST vs DAST vs IAST vs SCA | glassdoor | Covered | none |
| L3 | How does SSRF reach cloud metadata and how does IMDSv2 help | techinterview.org | Covered | none |
| L3 | SSRF defence: allowlists, DNS rebinding, redirects | techinterview.org | Covered | none |
| L3 | Why does Java deserialization lead to RCE; gadget chains | glassdoor | Covered | none |
| L3 | What is XXE and how do you disable it in Java parsers | glassdoor.ie | Partial | added §3.15 + Q&A |
| L3 | How do you fire XSS without a script tag; what does CSP stop | techinterview.org | Covered | none |
| L3 | Trusted Types and DOM XSS sinks | owasp.org | Covered | none |
| L3 | Open redirect: risk and fix | owasp.org | Missing | added §3.16 |
| L3 | Race conditions / TOCTOU in business logic (double spend) | glassdoor | Missing | added §3.18 + Q&A |
| L3 | NoSQL / JPQL / LDAP / command injection variants | owasp.org | Covered | none |
| L3 | Clickjacking and frame-ancestors | owasp.org | Partial | added §3.17 |
| L3 | How do you distribute rate limits across instances | glassdoor | Covered | none |
| L4 | How do you run a secure code review; checklist | glassdoor | Covered | none |
| L4 | How do you integrate SAST/DAST without blocking teams (false positives) | startup.jobs | Covered | none |
| L4 | Bug bounty vs pen test: when to use which | startup.jobs | Covered | none |
| L4 | Reviewing AI-generated code for vulnerabilities | startup.jobs | Covered | none |
| L5 | Secure-by-construction: eliminating classes of bugs vs finding them | secengweekly.substack.com | Covered | none |
| L5 | Why injection has persisted for 25 years: code/data confusion from first principles | tryexponent.com | Covered | none |
| L5 | Memory-safe languages and framework defaults as strategy | secengweekly.substack.com | Missing | not added: low relevance for a JVM-centred chapter (remaining gap) |

Remaining known gaps: Memory-safe languages and framework defaults as strategy

## p11-04 — Crypto, cloud & supply chain

Questions: 32. Coverage before: 31/32 = 97%. After: 32/32 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Hashing vs encryption vs encoding | codesignal.com | Covered | none |
| L1 | Symmetric vs asymmetric encryption | tryexponent.com | Covered | none |
| L1 | What is a digital signature / MAC | tryexponent.com | Covered | none |
| L1 | What is TLS and why HTTPS | geeksforgeeks.org | Covered | none |
| L1 | What is a secret manager; why not env vars/git | glassdoor | Covered | none |
| L2 | Walk through the TLS 1.3 handshake | tryexponent.com | Covered | none |
| L2 | How is a certificate chain validated | tryexponent.com | Covered | none |
| L2 | What is mTLS and when do you use it | glassdoor | Covered | none |
| L2 | What is envelope encryption / KMS | glassdoor | Covered | none |
| L2 | What is AEAD / AES-GCM; why not ECB/CBC | hyring.com | Covered | none |
| L2 | What is an SBOM | owasp.org | Covered | none |
| L2 | Container image hardening (distroless, non-root) | kodekloud.com | Covered | none |
| L2 | Kubernetes RBAC, pod security standards, network policies | kubernetes.io | Covered | none |
| L3 | Perfect forward secrecy: what and why | hyring.com | Covered | none |
| L3 | Certificate pinning: pros/cons | tryexponent.com | Missing | added paragraph in §3.9 + Q&A |
| L3 | How do you rotate keys and secrets without downtime | tryexponent.com | Covered | none |
| L3 | GCM nonce reuse: why catastrophic | hyring.com | Covered | none |
| L3 | How does workload identity (IRSA) remove static keys | glassdoor | Covered | none |
| L3 | IAM policy evaluation: explicit deny, SCPs, boundaries | glassdoor | Covered | none |
| L3 | SLSA and Sigstore/cosign: what they guarantee | owasp.org | Covered | none |
| L3 | Dependency confusion / typosquatting | glassdoor | Covered | none |
| L3 | How would you detect a compromised CI runner / build | startup.jobs | Covered | none |
| L3 | What is a CSPM and shared responsibility model | glassdoor | Covered | none |
| L3 | Kubernetes secrets are only base64: how to protect them | kubernetes.io | Covered | none |
| L4 | Mesh mTLS vs application TLS | startup.jobs | Covered | none |
| L4 | Where should encryption happen (disk, DB, field-level, client) | startup.jobs | Covered | none |
| L4 | Admission control to enforce signed images org-wide | kubernetes.io | Covered | none |
| L4 | Responding to Log4Shell/xz-type supply-chain incident across a fleet | startup.jobs | Covered | none |
| L4 | Mapping controls to compliance (SOC 2, PCI) | startup.jobs | Covered | none |
| L5 | Post-quantum migration strategy; harvest-now-decrypt-later; crypto agility | hyring.com | Covered | none |
| L5 | Evolution of PKI and certificate lifetimes; automation (ACME) | tryexponent.com | Covered | none |
| L5 | Trust in open source: how should an org think about maintainer risk | secengweekly.substack.com | Covered | none |

Remaining known gaps: none found against this bank.

## p11-05 — AI/LLM security

Questions: 32. Coverage before: 32/32 = 100%. After: 32/32 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is prompt injection | owasp.org | Covered | none |
| L1 | Direct vs indirect prompt injection | illinois.edu | Covered | none |
| L1 | What is jailbreaking vs prompt injection | techinterview.org | Covered | none |
| L1 | Name the OWASP LLM Top 10 (2025) risks | owasp.org | Covered | none |
| L2 | Why is prompt injection unsolved; can a filter fix it | techinterview.org | Covered | none |
| L2 | What is excessive agency and how to limit it | owasp.org | Covered | none |
| L2 | Insecure output handling: LLM output into HTML/SQL/shell | illinois.edu | Covered | none |
| L2 | System prompt leakage: should secrets be in the system prompt | owasp.org | Covered | none |
| L2 | Sensitive data leakage via RAG; permission-aware retrieval | owasp.org | Covered | none |
| L2 | Data and model poisoning | owasp.org | Covered | none |
| L2 | Denial of wallet / unbounded consumption | owasp.org | Covered | none |
| L3 | Explain the dual-LLM pattern and CaMeL | techinterview.org | Covered | none |
| L3 | How do tools authorize against the end user not the model | owasp.org | Covered | none |
| L3 | Exfiltration via markdown images/links and how to block | techinterview.org | Covered | none |
| L3 | Spotlighting / delimiting untrusted content: how much does it help | techinterview.org | Covered | none |
| L3 | Sandboxing code execution by agents | owasp.org | Covered | none |
| L3 | MCP security: token passthrough, tool poisoning, confused deputy | owasp.org | Covered | none |
| L3 | Loading models safely (pickle, safetensors) | owasp.org | Covered | none |
| L3 | Human-in-the-loop approval: when does it help, approval fatigue | techinterview.org | Covered | none |
| L3 | Why detection rates do not compose (adaptive attackers) | techinterview.org | Covered | none |
| L3 | Canary tokens to detect prompt leakage | owasp.org | Covered | none |
| L3 | Lethal trifecta: private data + untrusted content + exfil channel | techinterview.org | Covered | none |
| L4 | Design an LLM gateway as a security control point | startup.jobs | Covered | none |
| L4 | Threat model an agentic feature that reads email and sends messages | illinois.edu | Covered | none |
| L4 | Red-teaming programme and regression tests for LLM apps | owasp.org | Covered | none |
| L4 | Tool registry with risk tiers; governance of agent permissions | startup.jobs | Covered | none |
| L4 | Incident response for an LLM data leak | startup.jobs | Covered | none |
| L4 | Securing coding assistants / CI agents | startup.jobs | Covered | none |
| L5 | Is prompt injection fundamentally like SQL injection? Where the analogy breaks | techinterview.org | Covered | none |
| L5 | Liability and misinformation (Air Canada) | owasp.org | Covered | none |
| L5 | How should security architecture evolve as agents gain autonomy | secengweekly.substack.com | Covered | none |
| L5 | Instruction hierarchy: what model training can and cannot guarantee | techinterview.org | Covered | none |

Remaining known gaps: none found against this bank.

## p12-01 — Linux & networking

Questions: 32. Coverage before: 29/32 = 91%. After: 32/32 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Process vs thread | geeksforgeeks.org | Covered | none |
| L1 | What happens when you type a URL in the browser | geeksforgeeks.org | Covered | none |
| L1 | TCP vs UDP | geeksforgeeks.org | Covered | none |
| L1 | OSI model layers vs TCP/IP | geeksforgeeks.org | Covered | none |
| L1 | What is DNS and how does resolution work | geeksforgeeks.org | Covered | none |
| L1 | What is CIDR; how many hosts in a /24 | geeksforgeeks.org | Covered | none |
| L1 | What is a file descriptor; ulimit | geeksforgeeks.org | Covered | none |
| L2 | TCP three-way handshake and four-way close | geeksforgeeks.org | Covered | none |
| L2 | What is TIME_WAIT and why many sockets in it | glassdoor | Covered | none |
| L2 | SIGTERM vs SIGKILL; what is PID 1 problem in containers | kodekloud.com | Covered | none |
| L2 | Zombie vs orphan process | geeksforgeeks.org | Covered | none |
| L2 | HTTP/1.1 vs HTTP/2 vs HTTP/3 | geeksforgeeks.org | Covered | none |
| L2 | L4 vs L7 load balancing | glassdoor | Covered | none |
| L2 | NAT and conntrack | glassdoor | Covered | none |
| L2 | How do you check what is listening on a port / debug connectivity (ss, curl, dig, tcpdump) | glassdoor | Covered | none |
| L2 | What does load average mean | glassdoor | Covered | none |
| L2 | Hard link vs soft link; inodes | geeksforgeeks.org | Missing | added §3.18 + Q&A |
| L2 | File permissions, chmod, setuid | geeksforgeeks.org | Missing | added §3.18 |
| L3 | RSS vs virtual memory; how OOM killer chooses | glassdoor | Covered | none |
| L3 | Page cache and why free memory looks low | glassdoor | Covered | none |
| L3 | Namespaces and cgroups: how containers are built | kodekloud.com | Covered | none |
| L3 | SYN backlog vs accept queue; SYN flood / syncookies | glassdoor | Covered | none |
| L3 | epoll vs thread-per-connection | glassdoor | Covered | none |
| L3 | Ephemeral port exhaustion and connection pooling | glassdoor | Covered | none |
| L3 | Debug high CPU/iowait on a box (top, vmstat, iostat, strace, perf) | glassdoor | Covered | none |
| L3 | DNS caching pitfalls in the JVM (networkaddress.cache.ttl), ndots in Kubernetes | glassdoor | Covered | none |
| L3 | Graceful shutdown: draining connections on deploy | glassdoor | Covered | none |
| L3 | Nagle/latency, TCP keepalive, MTU issues | glassdoor | Partial | added §3.19 + Q&A |
| L4 | Design a debugging methodology for intermittent latency across a fleet (USE) | sre.google | Covered | none |
| L4 | Tuning kernel params at scale (sysctl) vs defaults | glassdoor | Covered | none |
| L5 | eBPF and the evolution of kernel observability/networking | kubernetes.io | Covered | none |
| L5 | Why the layered network model leaks; end-to-end principle | geeksforgeeks.org | Covered | none |

Remaining known gaps: none found against this bank.

## p12-02 — Docker, Kubernetes, Helm

Questions: 34. Coverage before: 28/34 = 82%. After: 34/34 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Container vs VM | kodekloud.com | Covered | none |
| L1 | Image vs container; what is a layer | kodekloud.com | Covered | none |
| L1 | CMD vs ENTRYPOINT | kodekloud.com | Covered | none |
| L1 | What is a Pod; why not just containers | roadmap.sh | Covered | none |
| L1 | Deployment vs StatefulSet vs DaemonSet | educative.io | Covered | none |
| L1 | Kubernetes control-plane components | roadmap.sh | Covered | none |
| L2 | Service types: ClusterIP, NodePort, LoadBalancer, headless | roadmap.sh | Covered | none |
| L2 | Ingress vs Gateway API | roadmap.sh | Covered | none |
| L2 | Liveness vs readiness vs startup probes | roadmap.sh | Covered | none |
| L2 | Requests vs limits; QoS classes | roadmap.sh | Covered | none |
| L2 | ConfigMap vs Secret | roadmap.sh | Covered | none |
| L2 | Multi-stage builds and reducing image size | kodekloud.com | Covered | none |
| L2 | HPA vs VPA vs cluster autoscaler / KEDA | roadmap.sh | Covered | none |
| L2 | What is Helm; chart vs release; Helm vs Kustomize | roadmap.sh | Covered | none |
| L2 | Persistent volumes, PVC, StorageClass | roadmap.sh | Partial | added §3.20 |
| L2 | Docker networking modes (bridge/host) | kodekloud.com | Missing | added Q&A |
| L3 | Debug CrashLoopBackOff | datacamp.com | Covered | none |
| L3 | Debug OOMKilled; JVM heap vs container limit | datacamp.com | Covered | none |
| L3 | Debug ImagePullBackOff / Pending pods | datacamp.com | Partial | added §13.6 triage table |
| L3 | What happens from kubectl apply to running container | educative.io | Covered | none |
| L3 | How does a packet reach a Pod (kube-proxy, iptables/IPVS/eBPF) | roadmap.sh | Covered | none |
| L3 | StatefulSet pod on NotReady node vs Deployment pod | akhileshmishra.substack.com | Missing | added §4.6 + Q&A |
| L3 | Rolling update parameters maxSurge/maxUnavailable; PDB | roadmap.sh | Covered | none |
| L3 | CPU throttling with limits (CFS quota) | glassdoor | Covered | none |
| L3 | Taints, tolerations, node affinity, topology spread | roadmap.sh | Covered | none |
| L3 | RBAC in Kubernetes; service accounts | roadmap.sh | Covered | none |
| L3 | Operators and CRDs: when to write one | educative.io | Covered | none |
| L3 | Liveness probe that checks the DB: why harmful | glassdoor | Covered | none |
| L4 | Multi-tenancy: namespace vs cluster per team | interviewkickstart.com | Covered | none |
| L4 | Upgrading a cluster with zero downtime | interviewkickstart.com | Partial | added Q&A |
| L4 | Run databases on Kubernetes or not | educative.io | Covered | none |
| L4 | etcd backup and disaster recovery | interviewkickstart.com | Missing | added DR paragraph in §13.5 |
| L5 | Reconciliation loop as a design paradigm; history Borg to Kubernetes | educative.io | Covered | none |
| L5 | When is Kubernetes the wrong choice (vs serverless/PaaS) | interviewkickstart.com | Covered | none |

Remaining known gaps: none found against this bank.

## p12-03 — CI/CD, GitOps, Terraform

Questions: 32. Coverage before: 31/32 = 97%. After: 32/32 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | CI vs continuous delivery vs continuous deployment | datacamp.com | Covered | none |
| L1 | What is infrastructure as code; declarative vs imperative | datacamp.com | Covered | none |
| L1 | What is Terraform state and why it exists | datacamp.com | Covered | none |
| L1 | What is GitOps | grokdatum.github.io | Covered | none |
| L2 | Blue-green vs canary vs rolling | emiliodom.github.io | Covered | none |
| L2 | Push vs pull deployment; Argo CD vs Flux | grokdatum.github.io | Covered | none |
| L2 | Remote state and state locking | datacamp.com | Covered | none |
| L2 | Terraform modules: design and versioning | secondtalent.com | Covered | none |
| L2 | count vs for_each | secondtalent.com | Covered | none |
| L2 | terraform plan vs apply vs refresh; what is drift | datacamp.com | Covered | none |
| L2 | Feature flags vs deployment | upgrad.com | Covered | none |
| L2 | How to handle secrets in pipelines (OIDC federation, no long-lived keys) | skcloudops.github.io | Covered | none |
| L2 | Workspaces vs separate state per environment | secondtalent.com | Covered | none |
| L3 | Refactoring: moved, import and removed blocks | secondtalent.com | Covered | none |
| L3 | State file is corrupted / lock stuck: what do you do (force-unlock) | datacamp.com | Partial | added §13.6 + Q&A |
| L3 | Sensitive values in state | datacamp.com | Covered | none |
| L3 | Rollback in GitOps vs push CI | grokdatum.github.io | Covered | none |
| L3 | How Argo Rollouts canary analysis decides to promote/abort | emiliodom.github.io | Covered | none |
| L3 | Secrets in GitOps repos (Sealed Secrets / External Secrets) | skcloudops.github.io | Covered | none |
| L3 | Database migrations with zero-downtime deploys (expand/contract) | upgrad.com | Covered | none |
| L3 | Flaky tests and speeding up pipelines (caching, parallelism) | upgrad.com | Covered | none |
| L3 | Build once, promote the same artifact | upgrad.com | Covered | none |
| L3 | Terraform provider/version pinning and lock file | secondtalent.com | Covered | none |
| L3 | Policy as code for IaC (OPA/Sentinel/Checkov) | secondtalent.com | Covered | none |
| L4 | Monorepo vs polyrepo pipelines; repo structure for GitOps environments | grokdatum.github.io | Covered | none |
| L4 | Splitting Terraform state / blast radius at scale | secondtalent.com | Covered | none |
| L4 | DORA metrics | datacamp.com | Covered | none |
| L4 | Supply-chain security in CI (pinned actions, SLSA) | skcloudops.github.io | Covered | none |
| L4 | Platform engineering / paved road CI templates | secondtalent.com | Covered | none |
| L5 | Evolution from scripts to IaC to GitOps; what next | datacamp.com | Covered | none |
| L5 | Terraform licence change and OpenTofu: evaluating tool strategy | secondtalent.com | Covered | none |
| L5 | Deploy frequency vs stability: first-principles argument | datacamp.com | Covered | none |

Remaining known gaps: none found against this bank.

## p12-04 — AWS, cloud networking, serverless

Questions: 33. Coverage before: 29/33 = 88%. After: 33/33 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Region vs AZ vs edge location | lemon.io | Covered | none |
| L1 | What is a VPC; public vs private subnet | whizlabs.com | Covered | none |
| L1 | EC2 vs ECS vs EKS vs Lambda | lemon.io | Covered | none |
| L1 | S3 vs EBS vs EFS | lemon.io | Covered | none |
| L1 | SQS vs SNS vs EventBridge | lemon.io | Covered | none |
| L2 | Security group vs NACL (stateful vs stateless) | whizlabs.com | Covered | none |
| L2 | Internet gateway vs NAT gateway; where NAT lives | dev.to | Covered | none |
| L2 | VPC endpoints (gateway vs interface) and PrivateLink | whizlabs.com | Covered | none |
| L2 | VPC peering vs Transit Gateway | whizlabs.com | Covered | none |
| L2 | ALB vs NLB | lemon.io | Covered | none |
| L2 | IAM users vs roles vs policies; assume role | lemon.io | Covered | none |
| L2 | Lambda cold starts and mitigation (provisioned concurrency, SnapStart) | dev.to | Covered | none |
| L2 | RDS vs Aurora vs DynamoDB | lemon.io | Covered | none |
| L2 | Route 53 routing policies | whizlabs.com | Covered | none |
| L2 | SQS standard vs FIFO; visibility timeout; DLQ | lemon.io | Covered | none |
| L3 | Lambda in private subnet cannot reach external API: debug | dev.to | Covered | none |
| L3 | Lambda in VPC cold start myth (Hyperplane ENI) | dev.to | Covered | none |
| L3 | NAT gateway cost and how to reduce it | dev.to | Covered | none |
| L3 | How do Pods get AWS credentials (IRSA / Pod Identity) | secondtalent.com | Covered | none |
| L3 | RDS Multi-AZ failover internals vs read replicas | lemon.io | Covered | none |
| L3 | Lambda concurrency limits and throttling; reserved concurrency | secondtalent.com | Covered | none |
| L3 | Lambda + RDS connection exhaustion (RDS Proxy) | secondtalent.com | Covered | none |
| L3 | Idempotency for at-least-once event delivery | secondtalent.com | Covered | none |
| L3 | S3 consistency, presigned URLs, bucket policies / block public access | lemon.io | Covered | none |
| L3 | Subnet IP exhaustion with EKS/Lambda | dev.to | Covered | none |
| L4 | Multi-account strategy (Organizations, SCPs, landing zone) | secondtalent.com | Covered | none |
| L4 | Multi-region active-active vs active-passive DR (RPO/RTO) | secondtalent.com | Missing | added §13.6 + Q&A |
| L4 | Cost optimisation: Savings Plans, Spot, rightsizing | lemon.io | Covered | none |
| L4 | Step Functions vs choreography with EventBridge | secondtalent.com | Partial | added Q&A |
| L4 | When not to use serverless | interviewpal.com | Covered | none |
| L5 | Cloud lock-in vs portability strategy | interviewpal.com | Partial | added Q&A |
| L5 | Well-Architected pillars as a review framework | lemon.io | Partial | referenced in new §13.6 |
| L5 | Cell-based architecture / static stability | secondtalent.com | Covered | none |

Remaining known gaps: none found against this bank.

## p12-05 — Observability & OpenTelemetry

Questions: 34. Coverage before: 33/34 = 97%. After: 34/34 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Monitoring vs observability | secondtalent.com | Covered | none |
| L1 | Three pillars: metrics, logs, traces | secondtalent.com | Covered | none |
| L1 | Prometheus metric types: counter, gauge, histogram, summary | hyring.com | Covered | none |
| L1 | What is a span / trace | secondtalent.com | Covered | none |
| L1 | What is OpenTelemetry | secondtalent.com | Covered | none |
| L2 | Golden signals vs RED vs USE | secondtalent.com | Covered | none |
| L2 | Pull vs push metrics | hyring.com | Covered | none |
| L2 | What is cardinality and why does it matter | adhdecode.com | Covered | none |
| L2 | rate() vs irate() vs increase() | hyring.com | Covered | none |
| L2 | Histogram vs summary; histogram_quantile | hyring.com | Covered | none |
| L2 | Structured logging; correlating logs with trace IDs | secondtalent.com | Covered | none |
| L2 | Auto vs manual instrumentation | secondtalent.com | Covered | none |
| L2 | Context propagation (W3C traceparent) | secondtalent.com | Covered | none |
| L2 | Head vs tail sampling | secondtalent.com | Covered | none |
| L3 | Cardinality explosion: detect and recover | adhdecode.com | Covered | none |
| L3 | Prometheus TSDB internals (WAL, head, blocks) | hyring.com | Covered | none |
| L3 | Alertmanager grouping, inhibition, silencing | hyring.com | Covered | none |
| L3 | Scaling Prometheus: federation, Thanos, Mimir | hyring.com | Covered | none |
| L3 | OTel Collector pipeline: receivers, processors, exporters; agent vs gateway | secondtalent.com | Covered | none |
| L3 | Exemplars linking metrics to traces | secondtalent.com | Covered | none |
| L3 | Alert on symptoms not causes; alert fatigue | secondtalent.com | Covered | none |
| L3 | Recording rules: why and when | hyring.com | Covered | none |
| L3 | Context loss across async/thread pools/messaging | secondtalent.com | Covered | none |
| L3 | Continuous profiling | secondtalent.com | Covered | none |
| L3 | Percentile averaging mistake | secondtalent.com | Covered | none |
| L4 | Observability cost governance | secondtalent.com | Covered | none |
| L4 | Telemetry pipeline reliability (what if Collector down) | secondtalent.com | Covered | none |
| L4 | Rolling out OTel across 200 services; semantic conventions | secondtalent.com | Covered | none |
| L4 | PII in telemetry | secondtalent.com | Covered | none |
| L4 | Vendor-neutral vs vendor agent strategy | secondtalent.com | Covered | none |
| L5 | Wide events / observability 2.0 vs three pillars | secondtalent.com | Covered | none |
| L5 | History: from Nagios to Dapper to OTel | secondtalent.com | Covered | none |
| L5 | eBPF-based zero-code observability: evaluate | secondtalent.com | Covered | none |
| L3 | An alert never fired because the metric disappeared: why, and how to guard (absent, dead man switch) | hyring.com | Partial | added Q&A |

Remaining known gaps: none found against this bank.

## p12-06 — SRE & incident response

Questions: 32. Coverage before: 31/32 = 97%. After: 32/32 = 100%.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is SRE; SRE vs DevOps | techinterview.org | Covered | none |
| L1 | SLI vs SLO vs SLA | techinterview.org | Covered | none |
| L1 | What is an error budget; 99.9% minutes per month | techinterview.org | Covered | none |
| L1 | What is toil | sre.google | Covered | none |
| L1 | What is a blameless postmortem | splunk.com | Covered | none |
| L2 | How to choose good SLIs | techinterview.org | Covered | none |
| L2 | Error budget policy: what happens when exhausted | techinterview.org | Covered | none |
| L2 | Incident roles: incident commander, comms, ops | techinterview.org | Covered | none |
| L2 | Severity levels | techinterview.org | Covered | none |
| L2 | MTTR / MTTD / MTBF | techinterview.org | Covered | none |
| L2 | Runbooks | techinterview.org | Covered | none |
| L2 | Timeouts, retries with backoff and jitter | techinterview.org | Covered | none |
| L2 | Circuit breakers and bulkheads | techinterview.org | Covered | none |
| L3 | Burn-rate alerting (multi-window) | techinterview.org | Covered | none |
| L3 | Retry storms and metastable failures | techinterview.org | Covered | none |
| L3 | Load shedding and graceful degradation | techinterview.org | Covered | none |
| L3 | Lead a SEV1 from detection to postmortem | techinterview.org | Covered | none |
| L3 | Chaos engineering: how to run safely | techinterview.org | Covered | none |
| L3 | Canary analysis | techinterview.org | Covered | none |
| L3 | Capacity planning: N+2, headroom | techinterview.org | Covered | none |
| L3 | Debugging an unknown outage: mitigate first | techinterview.org | Covered | none |
| L3 | On-call health and alert fatigue | techinterview.org | Covered | none |
| L3 | Communicating with stakeholders during incidents | techinterview.org | Covered | none |
| L4 | Disaster recovery, RPO/RTO, backup testing | techinterview.org | Covered | none |
| L4 | Change management: most incidents are changes; freezes | techinterview.org | Covered | none |
| L4 | Introducing SRE into an org; engagement model | techinterview.org | Covered | none |
| L4 | Dependencies SLOs: composing availability | techinterview.org | Covered | none |
| L4 | Postmortem action items follow-through | techinterview.org | Covered | none |
| L5 | Is 100% reliability the right target; reliability as a product decision | sre.google | Covered | none |
| L5 | Safety-II / resilience engineering vs root cause | techinterview.org | Covered | none |
| L5 | History of SRE (Google 2003, Ops tradition) | sre.google | Covered | none |
| L5 | AI in incident response (AIOps) evaluation | techinterview.org | Missing | added Q&A |

Remaining known gaps: none found against this bank.
## Cross-chapter notes

- Kubernetes Pod Security Standards, NetworkPolicy and RBAC hardening are covered in p11-04 §3.15/§7.7 rather than p12-02. Readers preparing for platform interviews should read both.
- Same-origin policy and CORS are explained in p11-03 §3.10. p11-01 §3.16 now adds a one-line caution that CORS is not access control.
- SLO burn-rate alerting appears in both p12-05 (alert rules) and p12-06 (§4.2). No duplication was added.
- Network-level SSRF controls (IMDSv2, egress) are split between p11-03 §4.6 and p12-04. Both are consistent.

## Edits made (20 Edit operations, all validated with `python3 tools/build.py`)

- p11-01: §3.15 Zero trust; §3.16 Browser security headers (table); §13.6 Secure SDLC at organisation scale (phase table, tiering, metrics, risk acceptance); 2 Q&As (SSDLC build-out, zero trust).
- p11-02: Q&A on centralised vs local authorization (PEP/PDP, OPA/Cedar, Zanzibar, failure modes).
- p11-03: §3.15 XXE (with hardened Java parser config); §3.16 Open redirects; §3.17 Clickjacking; §3.18 Race conditions/TOCTOU (with code); 2 Q&As (coupon race, XXE).
- p11-04: certificate-pinning paragraph in §3.9; Q&A on pinning for a mobile banking app.
- p12-01: §3.18 Files, inodes, links and permissions; §3.19 MTU, keepalives and Nagle; 2 Q&As (MTU black hole, deleted-but-open files).
- p12-02: §3.20 PV/PVC/StorageClass; §4.6 NotReady node: Deployment vs StatefulSet; etcd/Velero DR paragraph in §13.5; §13.6 Pod triage table; 3 Q&As (StatefulSet on dead node, zero-downtime cluster upgrade, Docker network modes).
- p12-03: §13.6 Terraform state operations (locks, corruption, moved/import/removed); Q&A on stuck state lock.
- p12-04: §13.6 Multi-Region DR (RPO/RTO, four strategies); 3 Q&As (multi-region design, orchestration vs choreography, lock-in).
- p12-05: Q&A on alerts that silently stop firing when a metric disappears (`absent`, Watchdog, rule tests).
- p12-06: Q&A on evaluating AI/LLM agents in incident response.

Uncertain facts are tagged `Version-sensitive` (Kubernetes node-failure timings, Terraform S3 lockfile, NAT idle timeout, XML parser defaults), `Illustrative` (DR RPO/RTO ranges) or `Opinion`.
