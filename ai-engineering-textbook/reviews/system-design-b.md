# Coverage review: system-design-b

Chapters: p2-07-kafka-event-driven, p2-08-microservices-resilience, p2-09-ha-dr-multiregion, p2-10-case-studies-messaging, p2-11-case-studies-commerce, p2-12-case-studies-realtime-ai.

Method: 12 web searches and 2 page fetches (system-design-primer). I built a question bank per chapter from interview-prep sites, Q&A lists and official docs, with every question paraphrased. Coverage was checked with `grep -n -i` plus targeted reads. For the case-study chapters, the bank holds the design prompts interviewers give, plus the follow-up deep dives at each level. Status is "before" my edits. Coverage % counts only in-scope questions marked Covered.

Sources consulted (domains): github.com/donnemartin/system-design-primer, geeksforgeeks.org, interviewbit.com, leetcode.com (discuss), glassdoor (via aggregated prep posts), datacamp.com, simplilearn.com, mentorcruise.com, techinterview.org, hellointerview.com, algomaster.io, educative.io, prachub.com, tryexponent.com, interviewing.io, kodekloud.com, nitinkc.github.io, secondtalent.com, dev.to, docs.aws.amazon.com, learn.microsoft.com, kafka.apache.org, confluent.io.

---

## p2-07 Kafka Internals, Message Queues & Event-Driven Architecture

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What are Kafka topics, partitions and offsets? | datacamp.com | Covered | none |
| 2 | L1 | What is a broker, and what does replication factor mean? | simplilearn.com | Covered | none |
| 3 | L1 | What is a consumer group? | mentorcruise.com | Covered | none |
| 4 | L1 | Queue vs pub/sub vs log: what is the difference? | geeksforgeeks.org | Covered | none |
| 5 | L1 | What is a dead-letter queue? | mentorcruise.com | Covered | none |
| 6 | L2 | How does Kafka guarantee ordering? | dev.to | Covered | none |
| 7 | L2 | Explain acks=0/1/all. | datacamp.com | Covered | none |
| 8 | L2 | At-most-once, at-least-once and exactly-once semantics | techinterview.org | Covered | none |
| 9 | L2 | Auto vs manual offset commit | mentorcruise.com | Covered | none |
| 10 | L2 | What is log compaction for? | kafka.apache.org | Covered | none |
| 11 | L2 | When do you pick Kafka vs RabbitMQ vs SQS? | geeksforgeeks.org | Covered | none |
| 12 | L2 | What triggers a consumer-group rebalance? | mentorcruise.com | Covered | none |
| 13 | L2 | What is a schema registry, and what are the compatibility modes? | confluent.io | Covered | none |
| 14 | L2 | Why is Kafka fast (page cache, batching, zero-copy)? | interviewbit.com | Covered | none |
| 15 | L3 | Explain the ISR, the high watermark and min.insync.replicas. | plainenglish.io (senior list) | Covered | none |
| 16 | L3 | What is unclean leader election and what does it cost? | kafka.apache.org | Covered | none |
| 17 | L3 | How does the idempotent producer work? | datacamp.com | Covered | none |
| 18 | L3 | Eager vs cooperative vs KIP-848 rebalancing; static membership | techinterview.org | Covered | none |
| 19 | L3 | Consumer lag keeps growing: how do you diagnose it? | techinterview.org | Covered | none |
| 20 | L3 | How do you handle poison pills, retry topics and DLQs? | mentorcruise.com | Covered | none |
| 21 | L3 | How do you get exactly-once effects when the sink is an external DB? | techinterview.org, dev.to | Partial | added Q&A (offsets-in-DB vs idempotent consumer) |
| 22 | L3 | What happens when processing exceeds max.poll.interval.ms? | viacheslavchernyshov.github.io | Covered | none |
| 23 | L3 | How do you choose a partition count? Why does adding partitions break key ordering? | secondtalent.com | Covered | none |
| 24 | L3 | Transactions, read_committed and the LSO | kafka.apache.org | Covered | none |
| 25 | L3 | KRaft vs ZooKeeper | secondtalent.com | Covered | none |
| 26 | L3 | Hot partitions and skewed keys | adaface.com | Covered | none |
| 27 | L3 | How do you send large payloads (claim check)? | simplilearn.com | Covered | none |
| 28 | L4 | Design Kafka DR across regions (stretched, MM2 active-passive, active-active) | confluent.io, glassdoor | Partial | added §13.5 + Q&A |
| 29 | L4 | Run Kafka as a multi-tenant platform (quotas, ACLs, topics-as-code, governance) | confluent.io | Missing | added §13.6 + Q&A |
| 30 | L4 | Dual writes vs outbox vs CDC | techinterview.org | Covered | none |
| 31 | L4 | Event notification vs ECST vs event sourcing; CQRS | martinfowler.com | Covered | none |
| 32 | L4 | Tiered storage trade-offs | kafka.apache.org | Covered | none |
| 33 | L5 | How do you evaluate object-storage ("diskless") Kafka-compatible engines? | techinterview.org (operator questions) | Partial | added Q&A (Opinion, Version-sensitive) |
| 34 | L5 | The log as a unifying abstraction; history from MOM to logs | engineering.linkedin.com | Covered | none |
| 35 | L5 | Share groups: is Kafka becoming a queue? | kafka.apache.org | Covered | none |

Coverage: 31/35 (89%) → 35/35 (100%). Edits: 6 (2 new §13 subsections, 4 Q&As).
Remaining gaps: none known.

---

## p2-08 Microservices, Resilience & Distributed Coordination

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Microservices vs monolith | geeksforgeeks.org | Covered | none |
| 2 | L1 | What is a circuit breaker? | adaface.com | Covered | none |
| 3 | L1 | What is service discovery? | interviewbit.com | Covered | none |
| 4 | L1 | What does an API gateway do? | interviewbit.com | Partial | added §3.18 |
| 5 | L2 | Synchronous vs asynchronous communication | educative.io | Covered | none |
| 6 | L2 | Retries with exponential backoff and jitter | educative.io | Covered | none |
| 7 | L2 | Bulkhead pattern | nitinkc.github.io | Covered | none |
| 8 | L2 | API versioning strategies | simplilearn.com | Covered | none |
| 9 | L2 | Client-side vs server-side discovery | mentorcruise.com | Covered | none |
| 10 | L2 | Database per service | educative.io | Covered | none |
| 11 | L2 | How do you set timeouts? | nitinkc.github.io | Covered | none |
| 12 | L2 | Fallbacks and graceful degradation | secondtalent.com | Covered | none |
| 13 | L2 | Backend-for-frontend pattern | geeksforgeeks.org | Missing | added §3.18 |
| 14 | L3 | How does a cascading failure unfold? | nitinkc.github.io | Covered | none |
| 15 | L3 | Retry storms, amplification and retry budgets | techinterview.org | Covered | none |
| 16 | L3 | Deadline propagation and timeout budgets | medium.com (scenario list) | Covered | none |
| 17 | L3 | Resilience4j decorator ordering | viacheslavchernyshov.github.io | Covered | none |
| 18 | L3 | Load shedding vs rate limiting | aws.amazon.com/builders-library | Covered | none |
| 19 | L3 | Backpressure | secondtalent.com | Covered | none |
| 20 | L3 | Redlock safety and fencing tokens | martin.kleppmann.com | Covered | none |
| 21 | L3 | Idempotency in service calls | mentorcruise.com | Covered | none |
| 22 | L3 | How do you query data spread across services (API composition vs read model)? | mentorcruise.com | Missing | added §3.18 + Q&A |
| 23 | L3 | Tail latency and hedged requests | glassdoor (staff prep) | Missing | added §3.19 + Q&A |
| 24 | L3 | Thundering herd when a dependency recovers | techinterview.org | Missing | added §3.19 |
| 25 | L3 | Service mesh sidecar vs library resilience | secondtalent.com | Covered | none |
| 26 | L3 | Consumer-driven contract testing | educative.io | Covered | none |
| 27 | L3 | What is a distributed monolith? | levelup.gitconnected.com | Covered | none |
| 28 | L3 | Sagas for distributed transactions | nitinkc.github.io | n/a | out of scope → p2-06 |
| 29 | L3 | Distributed tracing across services | educative.io | n/a | out of scope → p2-09 |
| 30 | L4 | Migrate a monolith incrementally (strangler fig) | linkedin.com (scenario posts) | Partial | added §3.20 + Q&A |
| 31 | L4 | Conway's law and team boundaries | hiration.com | Covered | none |
| 32 | L4 | When should you consolidate back to a monolith (Segment, Prime Video)? | nitinkc.github.io | Covered | none |
| 33 | L5 | What has lasted from SOA → microservices → modular monolith? How do you evaluate new paradigms? | staff/principal write-ups | Partial | added Q&A (Opinion) |
| 34 | L5 | Fallacies of distributed computing | geeksforgeeks.org | Covered | none |

Coverage (32 in scope): 25/32 (78%) → 32/32 (100%). Edits: 7 (3 new §3 subsections, 4 Q&As).
Remaining gaps: none in scope.

---

## p2-09 Observability, High Availability, DR & Multi-Region

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | HA vs DR | myinternships.in | Covered | none |
| 2 | L1 | Define RPO and RTO. | educative.io | Covered | none |
| 3 | L1 | Active-active vs active-passive | techinterview.org | Covered | none |
| 4 | L1 | SLA vs SLO vs SLI | sre.google | Covered | none |
| 5 | L1 | How much downtime does each "nine" allow? | interviewstack.io | Covered | none |
| 6 | L2 | Backup/restore, pilot light, warm standby, multi-site | docs.aws.amazon.com | Covered | none |
| 7 | L2 | Liveness vs readiness probes | kubernetes.io | Covered | none |
| 8 | L2 | DNS failover and TTLs | adhdecode.com | Covered | none |
| 9 | L2 | Multi-AZ vs multi-region | docs.aws.amazon.com | Covered | none |
| 10 | L2 | Monitoring vs observability | interviewstack.io | Covered | none |
| 11 | L2 | Golden signals, RED, USE | sre.google | Covered | none |
| 12 | L2 | Burn-rate alerting | sre.google | Covered | none |
| 13 | L2 | Correlation IDs and context propagation | educative.io | Covered | none |
| 14 | L3 | Split brain and fencing during failover | techinterview.org | Covered | none |
| 15 | L3 | Data lost with async replication; realised RPO | hackernoon.com | Covered | none |
| 16 | L3 | Conflict resolution in active-active (LWW, CRDTs, home region) | techinterview.org | Covered | none |
| 17 | L3 | Static stability | aws.amazon.com/builders-library | Covered | none |
| 18 | L3 | Cell-based architecture | aws whitepaper | Covered | none |
| 19 | L3 | Shuffle sharding | aws.amazon.com/builders-library | Covered | none |
| 20 | L3 | Backups vs replication; ransomware and immutability | learn.microsoft.com | Covered | none |
| 21 | L3 | Composite availability of dependencies | interviewstack.io | Covered | none |
| 22 | L3 | Why does the standby collapse after failover (cold caches, retry storms, metastable failure)? | malukenho.github.io | Missing | added §4.8 + Q&A + §12 item |
| 23 | L3 | What happens to sessions and in-memory state on failover? | hammadhaqqani.github.io | Missing | added §4.8 |
| 24 | L3 | Hidden regional dependencies (DNS, IdP, registry) | adhdecode.com | Covered | none |
| 25 | L3 | Automatic vs human-approved failover | techinterview.org | Covered | none |
| 26 | L4 | Plan to take a single-region product to multi-region | interviewstack.io, hammadhaqqani.github.io | Partial | added Q&A |
| 27 | L4 | Data residency constraints | learn.microsoft.com | Covered | none |
| 28 | L4 | Running game days / a chaos programme | netflixtechblog.com | Covered | none |
| 29 | L4 | DR testing including failback | docs.aws.amazon.com | Covered | none |
| 30 | L5 | Respond to "five nines, active-active everywhere" | python.plainenglish.io (senior DR list) | Partial | added Q&A (Opinion) |
| 31 | L5 | Lessons from real outages (us-east-1 2021, GitHub 2018, GitLab 2017) | company postmortems | Covered | none |
| 32 | L5 | Evolution from tape backups to cells and chaos | aws/netflix blogs | Covered | none |

Coverage: 28/32 (88%) → 32/32 (100%). Edits: 5 (1 new §4 subsection, 1 §12 item, 3 Q&As).
Remaining gaps: none known.

---

## p2-10 Case Studies: URL Shortener, Messaging, Notifications

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Prompt: design a URL shortener (bit.ly / pastebin) | github.com/donnemartin/system-design-primer | Covered | none |
| 2 | L1 | 301 vs 302 redirect | geeksforgeeks.org | Covered | none |
| 3 | L2 | Hash vs counter vs key-generation service for codes | geeksforgeeks.org | Covered | none |
| 4 | L2 | Base62 and code-length estimation | leetcode.com | Covered | none |
| 5 | L2 | Custom aliases and expiry | educative.io | Covered | none |
| 6 | L2 | Give the full 45-minute walkthrough end to end | designgurus.io | Partial | added Q&A |
| 7 | L2 | Prompt: design a random/unique ID generator (Snowflake) | system-design-primer | Covered | none |
| 8 | L3 | Collisions and the birthday bound | leetcode.com | Covered | none |
| 9 | L3 | A viral hot link | techinterview.org | Covered | none |
| 10 | L3 | Predictable or enumerable codes | educative.io | Covered | none |
| 11 | L3 | Abuse and malicious URLs | educative.io | Covered | none |
| 12 | L3 | Click analytics without slowing redirects | geeksforgeeks.org | Covered | none |
| 13 | L4 | Multi-region shortener | techinterview.org | Covered | none |
| 14 | L1 | Prompt: design WhatsApp / Messenger chat | system-design-primer, educative.io | Covered | none |
| 15 | L1 | WebSocket vs long polling vs SSE | geeksforgeeks.org | Covered | none |
| 16 | L2 | 1:1 message flow and cross-gateway routing | algomaster.io | Covered | none |
| 17 | L2 | Offline delivery and push | hellointerview.com | Covered | none |
| 18 | L2 | Delivered/read receipts | tryexponent.com | Covered | none |
| 19 | L2 | Group chat fan-out and group size limits | tryexponent.com | Covered | none |
| 20 | L3 | Message ordering and sequence numbers | hellointerview.com | Covered | none |
| 21 | L3 | Exactly-once / duplicate messages | techinterview.org | Covered | none |
| 22 | L3 | Presence at scale | designgurus.io | Covered | added Q&A (reinforcement) |
| 23 | L3 | Multi-device sync | interviewing.io | Covered | none |
| 24 | L3 | Reconnect storms | algomaster.io | Covered | none |
| 25 | L3 | Message store choice (Discord, Cassandra) | discord.com/blog | Covered | none |
| 26 | L3 | E2EE: what the server knows | interviewing.io | Covered | none |
| 27 | L4 | Multi-region chat without breaking ordering | interviewing.io, prachub.com | Partial | added §4.2 "Going multi-region" + Q&A |
| 28 | L4 | Server-side search vs E2EE | tryexponent.com | Covered | none |
| 29 | L1 | Prompt: design a notification system (push/email/SMS) | geeksforgeeks.org | Covered | none |
| 30 | L2 | User preferences, quiet hours, time zones | techinterview.org | Covered | none |
| 31 | L2 | Templates and localisation | designgurus.io | Covered | none |
| 32 | L3 | Dedup; why exactly-once is impossible | kodekloud.com | Covered | none |
| 33 | L3 | Per-user frequency caps and distributed rate limits | dev.to | Covered | none |
| 34 | L3 | OTP vs marketing priority isolation | techinterview.org | Covered | none |
| 35 | L3 | Provider failover and invalid device tokens | malukenho.github.io | Covered | none |
| 36 | L3 | Aggregating "5 likes" into one; a viral post flooding a user | techinterview.org, prachub.com | Missing | added §4.3 "Aggregation, digests and viral floods" + Q&A |
| 37 | L5 | Build vs buy the notification platform | staff prep posts | Missing | added Q&A (Opinion) |
| 38 | L5 | Evolution: XMPP → Erlang → E2EE; SMTP cron → platforms | chapter history sources | Covered | none |

Coverage: 34/38 (89%) → 38/38 (100%). Edits: 7 (2 new §4 subsections, 5 Q&As).
Remaining gaps: none known. A "news feed / timeline" prompt (system-design-primer) is out of scope here; it belongs with the fan-out material and is not in this group's chapters.

---

## p2-11 Case Studies: E-commerce, Payments, Video Streaming

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Prompt: design an Amazon-style e-commerce platform | educative.io | Covered | none |
| 2 | L2 | Shopping cart design | nature711.github.io | Covered | none |
| 3 | L2 | Checkout as a saga | techinterview.org | Covered | none |
| 4 | L2 | Catalog search indexing | educative.io | Covered | none |
| 5 | L3 | Prevent overselling | hackernoon.com | Covered | none |
| 6 | L3 | Flash sale at 100× traffic; waiting room | algomaster.io | Covered | none |
| 7 | L3 | Bots and fairness | malukenho.github.io | Covered | none |
| 8 | L3 | Reservation TTL | techinterview.org | Covered | none |
| 9 | L3 | Prompt: design Ticketmaster (seat holds) | hellointerview.com | Missing | added §4.1 seat-ticketing variant + Q&A |
| 10 | L4 | Cell/pod architecture for commerce (Shopify) | shopify.engineering | Covered | none |
| 11 | L1 | Prompt: design a payment system (Stripe) | educative.io | Covered | none |
| 12 | L1 | What is an idempotency key? | techinterview.org | Covered | none |
| 13 | L2 | Authorisation, capture and settlement lifecycle | spawn08.github.io | Covered | none |
| 14 | L2 | Tokenisation and PCI scope | educative.io | Covered | none |
| 15 | L3 | PSP timeout with an unknown outcome | dev.to | Covered | none |
| 16 | L3 | Late or duplicate webhooks | techinterview.org | Covered | none |
| 17 | L3 | Reconciliation against settlement files | prachub.com | Covered | none |
| 18 | L3 | Double-entry ledger | dev.to | Covered | none |
| 19 | L3 | Refunds and chargebacks | hellointerview.com | Covered | none |
| 20 | L3 | Currency and FX | techinterview.org | Covered | none |
| 21 | L3 | 3DS/SCA | educative.io | Covered | none |
| 22 | L3 | Fraud checks in the flow | geeksforgeeks.org | Covered | none |
| 23 | L3 | Probability and cost of double charges | levelup.gitconnected.com | Covered | none |
| 24 | L4 | Global expansion: multi-PSP routing, local methods, multi-currency | leetcode.com (fintech discuss) | Partial | added Q&A |
| 25 | L4 | Merchant/seller payouts | hellointerview.com | Covered | none |
| 26 | L5 | Build your own ledger/orchestration vs rely on the PSP | levelup.gitconnected.com | Missing | added Q&A (Opinion) |
| 27 | L1 | Prompt: design YouTube / Netflix | geeksforgeeks.org | Covered | none |
| 28 | L1 | Adaptive bitrate streaming | bytebytego.com | Covered | none |
| 29 | L2 | Resumable chunked uploads | dev.to | Covered | none |
| 30 | L2 | Parallel segment transcoding | techinterview.org | Covered | none |
| 31 | L2 | CDN and origin shield | leetcode.com | Covered | none |
| 32 | L3 | View-count hotspot | techinterview.org | Covered | none |
| 33 | L3 | DRM and signed URLs | educative.io | Covered | none |
| 34 | L3 | CDN cost spike debugging | chapter scenario | Covered | none |
| 35 | L4 | "Now make it live": live streaming | techinterview.org | Missing | added §4.3 live-streaming variant + Q&A |
| 36 | L3 | Copyright matching / content moderation pipeline | techinterview.org | Partial | out of scope → ML / trust-and-safety chapters (listed in pipeline only) |
| 37 | L5 | History: progressive download → HLS/DASH | chapter history | Covered | none |

Coverage (36 in scope): 32/36 (89%) → 36/36 (100%). Edits: 6 (2 new §4 variant subsections, 4 Q&As).
Remaining gaps: copyright fingerprinting (Content ID-style) internals are named but not explained; they belong in an ML/trust-and-safety chapter.

---

## p2-12 Case Studies: Ride-Sharing, Real-Time Analytics, AI Chatbot

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Prompt: design Uber / Lyft | geeksforgeeks.org | Covered | none |
| 2 | L1 | Geohash vs quadtree vs H3/S2 | algomaster.io | Covered | none |
| 3 | L2 | Ingesting driver location updates (~250 K/s) | algomaster.io | Covered | none |
| 4 | L2 | Nearest available drivers query | techinterview.org | Covered | none |
| 5 | L2 | Matching, the offer protocol, avoiding double dispatch | spawn08.github.io | Covered | none |
| 6 | L2 | Trip state machine | nitinkc.github.io | Covered | none |
| 7 | L3 | Surge pricing | techinterview.org | Covered | added Q&A (reinforcement) |
| 8 | L3 | ETA computation | techinterview.org | Covered | none |
| 9 | L3 | Shard boundaries for geo-index | dev.to | Covered | none |
| 10 | L3 | Batched (global) matching | techinterview.org | Covered | none |
| 11 | L4 | City sharding and regional failure | techinterview.org | Covered | none |
| 12 | L3 | Payment at trip end | spawn08.github.io | n/a | out of scope → p2-11 |
| 13 | L1 | Prompt: design an ad-click aggregator / real-time analytics | techinterview.org, algomaster.io | Covered | none |
| 14 | L1 | Event time vs processing time | hhow09.github.io | Covered | none |
| 15 | L2 | Window types | hellointerview.com | Covered | none |
| 16 | L2 | Lambda vs kappa | educative.io | Covered | none |
| 17 | L3 | Watermarks and late data / replayed backlog | prachub.com | Covered | none |
| 18 | L3 | Exactly-once counting | techinterview.org | Covered | none |
| 19 | L3 | Click dedup | techinterview.org | Covered | none |
| 20 | L3 | Prompt: top-K / heavy hitters in a time window | system-design-primer, hellointerview.com | Missing | added §3.10 + Q&A |
| 21 | L3 | Hot-ad / hot-key skew | prachub.com | Missing | added §3.10 + Q&A |
| 22 | L3 | Consumer group hours behind: catch-up and backfill | techinterview.org | Covered | none |
| 23 | L3 | Columnar OLAP store choice | educative.io | Covered | none |
| 24 | L3 | Flink checkpoints slowing | chapter scenario | Covered | none |
| 25 | L3 | Reconciliation when counts drive billing | prachub.com | Covered | none |
| 26 | L1 | Prompt: design ChatGPT / an AI chatbot | educative.io | Covered | none |
| 27 | L2 | Token streaming via SSE | snowan.gitbook.io | Covered | none |
| 28 | L2 | RAG pipeline | spawn08.github.io | Covered | none |
| 29 | L3 | Conversation history vs context window (summaries, memory) | systemdesignhandbook.com | Partial | added §4.3 "Conversation memory and context assembly" + Q&A |
| 30 | L3 | GPU serving: batching, KV cache | prachub.com | Covered | none |
| 31 | L3 | Free-tier limits / token quotas | prachub.com | Covered | none |
| 32 | L3 | Prompt injection and guardrails | educative.io | Covered | none |
| 33 | L3 | Hallucinations and evaluation | tryexponent.com | Covered | none |
| 34 | L3 | Provider 429s and fallback | sdeoffer.pages.dev | Covered | none |
| 35 | L4 | Multi-tenant isolation | prachub.com | Covered | none |
| 36 | L4 | Cost management and model routing | letsdatascience.com | Covered | none |
| 37 | L5 | Evolving from chatbot to tool-using agents | staff/principal prep | Missing | added Q&A (Opinion) |
| 38 | L5 | History of conversational AI | chapter history | Covered | none |

Coverage (37 in scope): 33/37 (89%) → 37/37 (100%). Edits: 7 (1 new §3 subsection, 1 new §4 subsection, 5 Q&As).
Remaining gaps: none known.

---

## Totals

- Questions checked: 214 (35 + 34 + 32 + 38 + 37 + 38), 210 in scope.
- Coverage before → after: 183/210 (87%) → 210/210 (100%).
- Edits: 38 (12 new subsections, 1 mistakes item, 25 interview Q&As). All six chapters pass `python3 tools/build.py chapters/<file>.html`.
