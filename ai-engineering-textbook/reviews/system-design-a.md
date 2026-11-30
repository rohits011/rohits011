# Coverage review: system-design-a

Chapters: p2-01-system-design-foundations, p2-02-scaling-traffic, p2-03-caching-redis, p2-04-databases-indexing, p2-05-replication-sharding, p2-06-consistency-transactions.

## Method and research notes

- 10 web searches. All page fetches (interviewbit.com, secondtalent.com) failed because those hosts are not on the session's network allowlist, so no pages were fetched. The question banks come from the search-result listings and snippets of interview-prep sites, plus well-known recurring questions from the system-design-primer, staff-level write-ups and official docs FAQs. Every question is paraphrased.
- Coverage was checked with `grep -n -i` keyword probes per question, then reading only the matching regions.
- **Covered** = a reader of this chapter alone could give a strong answer at that level. Out-of-scope questions are excluded from the percentages and listed with the chapter that owns them.
- After the edits, all six chapters pass `python3 tools/build.py chapters/<file>.html`.

Source domains used: interviewbit.com, geeksforgeeks.org, github.com/donnemartin/system-design-primer, interviewing.io, roadmap.sh, guru99.com, naukri.com (code360), teamblind.com, designgurus.io, igotanoffer.com, spawn08.github.io (staff/L6 guide), dataannotation.tech, techinterview.org, tryexponent.com, prachub.com, hyring.com, oneuptime.com, mentorcruise.com, secondtalent.com (listing only), datacamp.com, martin.kleppmann.com, redis.antirez.com, cloud.google.com (Spanner docs), pdos.csail.mit.edu (6.824 Spanner FAQ), cockroachlabs.com.

## Summary

| Chapter | Questions | In scope | Coverage before | Coverage after | Edits |
|---|---|---|---|---|---|
| p2-01 | 34 | 31 | 22/31 = 71% | 31/31 = 100% | 3 (2 new §3 subsections, new §11.5, 4 Q&As) |
| p2-02 | 33 | 30 | 24/30 = 80% | 30/30 = 100% | 3 (§3.12, §3.13, §13.2 bullet, 4 Q&As) |
| p2-03 | 33 | 33 | 28/33 = 85% | 33/33 = 100% | 4 (§3.2 paragraph, §4.13, §11.6, 4 Q&As) |
| p2-04 | 34 | 32 | 27/32 = 84% | 32/32 = 100% | 2 (§3.12, §3.13, 4 Q&As) |
| p2-05 | 33 | 31 | 28/31 = 90% | 31/31 = 100% | 2 (§3.15, 3 Q&As) |
| p2-06 | 34 | 32 | 27/32 = 84% | 32/32 = 100% | 4 (§3.6 paragraph, §3.9 TCC paragraph, §3.14, 4 Q&As) |
| **Total** | **201** | **189** | **156/189 = 83%** | **189/189 = 100%** | **18 edit operations, 23 new Q&As** |

---

## p2-01 System Design Foundations

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What does system design involve, and why do non-functional requirements drive the architecture? | roadmap.sh | Covered | none |
| L1 | Functional versus non-functional requirements | interviewbit.com | Covered | none |
| L1 | What is scalability? | interviewbit.com | Partial | added §3.10 |
| L1 | Latency versus throughput | system-design-primer | Covered | none |
| L1 | What does "five nines" mean in downtime per year? | system-design-primer | Covered | none |
| L1 | Vertical versus horizontal scaling | interviewbit.com | Partial | added §3.10 (mechanics in p2-02) |
| L2 | How do you structure a 45-minute design interview? | interviewing.io | Covered | none |
| L2 | Estimate QPS and storage for a URL shortener | system-design-primer | Covered | none |
| L2 | Latency numbers every engineer should know | system-design-primer | Covered | none |
| L2 | Why use p99 rather than the average? | teamblind.com | Covered | none |
| L2 | SLI vs SLO vs SLA; what is an error budget? | spawn08.github.io | Covered | none |
| L2 | Availability of components in series and in parallel | system-design-primer | Covered | none |
| L2 | State Little's Law and apply it | designgurus.io | Covered | none |
| L2 | A performance problem versus a scalability problem | system-design-primer | Missing | added §3.10 |
| L2 | Availability versus durability | guru99.com | Covered | none |
| L2 | Active-passive versus active-active failover | system-design-primer | Partial | out of scope → p2-09 |
| L2 | Explain the CAP theorem | interviewbit.com | (n/a) | out of scope → p2-06 |
| L3 | Tail-latency amplification under fan-out; hedged requests | teamblind.com | Covered | none |
| L3 | Why latency explodes near high utilisation | designgurus.io | Covered | none |
| L3 | Multi-window burn-rate alerting | spawn08.github.io | Covered | none |
| L3 | Timeouts, retry storms and retry budgets | techinterview.org | Covered | none |
| L3 | Adding pods no longer raises throughput: find the bottleneck | teamblind.com | Partial | added Q&A |
| L3 | The fallacies of distributed computing | dataannotation.tech | Missing | added §3.11 + Q&A |
| L3 | Capacity headroom (N+1 across zones) | igotanoffer.com | Covered | none |
| L3 | Coordinated omission in load testing | teamblind.com | Covered | none |
| L4 | Your dependencies cap the SLO below the product target: what do you do? | spawn08.github.io | Covered | none |
| L4 | How much estimation is enough? | teamblind.com | Covered | none |
| L4 | Choosing an availability target with product | designgurus.io | Covered | none |
| L4 | Push back on over-engineering (Kafka and microservices for about 100 QPS) | spawn08.github.io | Missing | added §11.5 + Behavioral Q&A |
| L4 | Conway's law and service boundaries | igotanoffer.com | Missing | added §11.5 |
| L5 | Which decisions deserve deep analysis (reversible vs irreversible)? | designgurus.io | Missing | added §11.5 + Q&A |
| L5 | History from queueing theory to SRE error budgets | designgurus.io | Covered | none |
| L5 | The end-to-end argument and where guarantees belong | dataannotation.tech | Missing | added §11.5 + Q&A |
| L5 | Evolving a single-region design to multi-region | igotanoffer.com | (n/a) | out of scope → p2-09 |

Remaining gaps: none in scope.

## p2-02 Scaling and Traffic Management

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is a load balancer? | geeksforgeeks.org | Covered | none |
| L1 | Vertical versus horizontal scaling | interviewbit.com | Covered | none |
| L1 | Forward proxy versus reverse proxy | techinterview.org | Covered | none |
| L1 | Load balancer vs reverse proxy vs API gateway | levelup.gitconnected.com | Covered | none |
| L1 | What is rate limiting, and why is it needed? | interviewbit.com | Covered | none |
| L1 | What is a CDN? | naukri.com | (n/a) | out of scope → p2-03 §3.2 |
| L2 | Load-balancing algorithms and when to use each | tryexponent.com | Covered | none |
| L2 | L4 versus L7 load balancing | tryexponent.com | Covered | none |
| L2 | Sticky sessions versus stateless services | interviewbit.com | Covered | none |
| L2 | Health checks; liveness vs readiness | dev.to | Covered | none |
| L2 | Token bucket versus leaky bucket | interviewbit.com | Covered | none |
| L2 | Fixed window versus sliding window | designgurus.io | Covered | none |
| L2 | HTTP 429, Retry-After and rate-limit headers | designgurus.io | Covered | none |
| L2 | How autoscaling works and which metric to scale on | guru99.com | Partial | added §3.13 |
| L2 | DNS-based and geo load balancing | system-design-primer | Partial | out of scope → p2-09 |
| L2 | Connection draining and graceful shutdown | tryexponent.com | Covered | none |
| L2 | TLS termination at the load balancer | levelup.gitconnected.com | Covered | none |
| L3 | Is the load balancer a single point of failure? How do you make it HA? | geeksforgeeks.org | Missing | added §3.12 + Q&A |
| L3 | A distributed rate limiter backed by Redis | interviewbit.com | Covered | none |
| L3 | Power of two choices | tryexponent.com | Covered | none |
| L3 | Balancing gRPC/HTTP/2 long-lived connections | teamblind.com | Covered | none |
| L3 | Consistent hashing for affinity | designgurus.io | Covered | none |
| L3 | Thundering herd when a dependency recovers | techinterview.org | Covered | none |
| L3 | Autoscaling cannot keep up with a flash spike | teamblind.com | Missing | added Q&A |
| L3 | Layered DDoS defence | naukri.com | Missing | added §13.2 bullet |
| L3 | Why vertical scaling saturates (Amdahl, USL) | designgurus.io | Covered | none |
| L3 | Should the limiter fail open or fail closed? | designgurus.io | Covered | none |
| L4 | Global per-customer quota across three regions | interviewbit.com (slideshare) | Partial | added Q&A |
| L4 | Where each traffic concern lives: gateway, mesh or app | designgurus.io | Covered | none |
| L4 | Design an API rate limiter for a public developer platform | interviewbit.com (slideshare) | Covered | none |
| L5 | Should the company adopt a service mesh? | igotanoffer.com | Partial | added Q&A |
| L5 | Evolution from DNS round-robin to programmable proxies | system-design-primer | Covered | none |
| L5 | Global traffic management with anycast and GSLB | tryexponent.com | (n/a) | out of scope → p2-09 |

Remaining gaps: none in scope.

## p2-03 Caching and Redis

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is caching, and why use it? | interviewbit.com | Covered | none |
| L1 | Hit ratio, and what makes data cacheable | mentorcruise.com | Covered | none |
| L1 | What is Redis? How does it differ from Memcached? | hyring.com | Covered | none |
| L1 | Redis data types | hyring.com | Covered | none |
| L1 | TTLs and eviction policies | oneuptime.com | Covered | none |
| L1 | What is a CDN for? | naukri.com | Covered | none |
| L2 | Cache-aside vs read-through vs write-through vs write-behind | interviewing.io | Covered | none |
| L2 | Which Redis structure for leaderboards, unique counts, geo, queues? | oneuptime.com | Partial | added §4.13 |
| L2 | RDB versus AOF persistence | hyring.com | Covered | none |
| L2 | The maxmemory policies | dragonflydb.io | Covered | none |
| L2 | Spring @Cacheable and two-level caching | medium.com/javarevisited | Covered | none |
| L2 | Push CDN versus pull CDN | system-design-primer | Missing | added §3.2 paragraph |
| L2 | Pub/Sub versus Streams | oneuptime.com | Covered | none |
| L2 | Sentinel versus Cluster | dragonflydb.io | Covered | none |
| L2 | Pipelining and MULTI/EXEC | hyring.com | Covered | none |
| L3 | Why is single-threaded Redis fast? | hyring.com | Covered | none |
| L3 | Cache stampede mitigations | designgurus.io | Covered | none |
| L3 | Cache penetration, breakdown and avalanche | medium.com/javarevisited | Covered | none |
| L3 | Handling hot keys | designgurus.io | Covered | none |
| L3 | Keeping the cache consistent with the DB (races, double delete, CDC) | besthub.dev | Covered | added Q&A (model answer) |
| L3 | MOVED vs ASK; why 16384 slots | dragonflydb.io | Covered | none |
| L3 | How Redis approximates LRU/LFU | hyring.com | Covered | none |
| L3 | Redis distributed lock; is Redlock safe; fencing tokens | martin.kleppmann.com | Partial | added Q&A (full treatment in p2-08) |
| L3 | Diagnosing Redis latency spikes (fork, big keys, KEYS) | dragonflydb.io | Partial | added Q&A |
| L3 | Data loss on failover with async replication | oneuptime.com | Covered | none |
| L3 | Split brain in Redis Cluster | dragonflydb.io | Covered | none |
| L4 | Design a cache for product pages with a staleness bound | interviewing.io | Covered | none |
| L4 | Can Redis be the system of record? | besthub.dev | Partial | added §11.6 + Q&A |
| L4 | CDC-driven invalidation (memcache leases, CacheFront) | designgurus.io | Covered | none |
| L4 | Redis versus Valkey after the licence change | oneuptime.com | Covered | none |
| L5 | How caching architecture evolved (memcache to integrated caches) | designgurus.io | Covered | none |
| L5 | When you should not cache | teamblind.com | Covered | none |
| L5 | Lua scripting versus Redis Functions | hyring.com | Covered | none |

Remaining gaps: none in scope. The deep treatment of distributed locks stays in p2-08.

## p2-04 Databases and Indexing

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is an index, and how does it speed up queries? | geeksforgeeks.org | Covered | none |
| L1 | Clustered versus non-clustered index | interviewbit.com | Covered | none |
| L1 | Explain ACID | interviewbit.com | Covered | none |
| L1 | SQL versus NoSQL | interviewing.io | Covered | none |
| L1 | Normalisation and the normal forms | geeksforgeeks.org | Partial | added §3.12 |
| L1 | Primary key versus unique constraint | datacamp.com | Covered | none |
| L2 | Isolation levels and the anomalies each prevents | prachub.com | Covered | none |
| L2 | Composite indexes and the leftmost-prefix rule | hyring.com | Covered | none |
| L2 | Covering indexes and INCLUDE | hyring.com | Covered | none |
| L2 | Why isn't the planner using my index? | prachub.com | Covered | none |
| L2 | The N+1 problem and its fixes | medium.com/javarevisited | Covered | none |
| L2 | Offset versus keyset pagination | techinterview.org | Covered | none |
| L2 | Sizing a connection pool | hyring.com | Covered | none |
| L2 | Optimistic versus pessimistic locking | prachub.com | Partial | added §3.13 + Q&A |
| L2 | Reading EXPLAIN ANALYZE | prachub.com | Covered | none |
| L2 | Index types: B-tree, hash, GIN, BRIN, partial | golinuxcloud.com | Covered | none |
| L3 | PostgreSQL MVCC, VACUUM and bloat | prachub.com | Covered | none |
| L3 | B+tree versus LSM-tree | designgurus.io | Covered | none |
| L3 | Write skew, and how SSI prevents it | prachub.com | Covered | none |
| L3 | Deadlocks: cause, detection and prevention | prachub.com | Missing | added §3.13 + Q&A |
| L3 | UUID versus sequential primary keys | hyring.com | Covered | none |
| L3 | Online index creation and schema changes | mentorcruise.com | Covered | none |
| L3 | InnoDB next-key locks and phantoms | hyring.com | Covered | none |
| L3 | A query plan regresses for some customers only | prachub.com | Covered | none |
| L3 | WAL and checkpoints | golinuxcloud.com | Covered | none |
| L3 | Bloom filters in LSM reads | designgurus.io | Covered | none |
| L4 | Choosing a datastore (Cassandra vs PostgreSQL) | interviewing.io | Covered | none |
| L4 | Zero-downtime migration between database engines | teamblind.com | Missing | added Q&A |
| L4 | Denormalisation and derived read models | techinterview.org | Covered | none |
| L4 | Adding semantic search to a PostgreSQL product | designgurus.io | Covered | none |
| L5 | "Just use PostgreSQL for everything": a principal-level position | teamblind.com | Missing | added Q&A |
| L5 | From Codd to NoSQL to NewSQL | datacamp.com | Covered | none |
| L3 | Scaling reads with replicas | interviewbit.com | (n/a) | out of scope → p2-05 |
| L4 | Transactions across two databases | techinterview.org | (n/a) | out of scope → p2-06 |

Remaining gaps: none in scope.

## p2-05 Replication and Sharding

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Replication versus partitioning | interviewbit.com | Covered | none |
| L1 | What is a read replica? | interviewbit.com | Covered | none |
| L1 | What is sharding? | interviewbit.com | Covered | none |
| L1 | Leader-follower replication | prachub.com | Covered | none |
| L2 | Synchronous vs asynchronous vs semi-synchronous replication | prachub.com | Covered | none |
| L2 | Replication-lag anomalies (read-your-writes, monotonic reads) | prachub.com | Covered | none |
| L2 | Range vs hash vs directory sharding | pradyumnachippigiri.substack.com | Covered | none |
| L2 | Choosing a shard key | spawn08.github.io | Covered | none |
| L2 | Consistent hashing and virtual nodes | interviewing.io | Covered | none |
| L2 | Why hash mod N is a poor choice | designgurus.io | Covered | none |
| L2 | N/W/R quorums | prachub.com | Covered | none |
| L2 | The steps of a failover | prachub.com | Covered | none |
| L3 | Split brain and fencing | datainterview.com | Covered | none |
| L3 | Multi-leader conflict resolution | prachub.com | Covered | none |
| L3 | Hinted handoff, read repair, anti-entropy | datainterview.com | Covered | none |
| L3 | Hot partitions and the celebrity problem | spawn08.github.io | Covered | none |
| L3 | Local versus global secondary indexes | designgurus.io | Covered | none |
| L3 | Cross-shard joins and transactions | techinterview.org | Covered | none |
| L3 | Resharding online | techinterview.org | Covered | none |
| L3 | Globally unique IDs across shards | techinterview.org | Covered | none |
| L3 | Read replicas added but the primary is still overloaded | teamblind.com | Partial | added Q&A |
| L3 | Automatic failover with Patroni | prachub.com | Covered | none |
| L3 | Chain replication, ISR and witness replicas | datainterview.com | Missing | added §3.15 + Q&A |
| L4 | When to shard: the scaling ladder | techinterview.org | Covered | none |
| L4 | Multi-tenant pooled vs siloed | designgurus.io | Covered | none |
| L4 | Geo-partitioning and data residency | spawn08.github.io | Covered | none |
| L4 | Vitess and Citus approaches | techinterview.org | Covered | none |
| L4 | Shard it ourselves, Citus, or distributed SQL? | designgurus.io | Partial | added Q&A |
| L5 | From log shipping to NewSQL | designgurus.io | Covered | none |
| L5 | Automatic versus operator-driven rebalancing | datainterview.com | Covered | none |
| L5 | Replication log as a data-integration backbone | designgurus.io | Covered | none |
| L4 | Active-active multi-region DR | system-design-primer | (n/a) | out of scope → p2-09 |
| L3 | Raft internals | datainterview.com | (n/a) | out of scope → p2-06 |

Remaining gaps: none in scope.

## p2-06 Consistency and Distributed Transactions

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is the CAP theorem? | interviewbit.com | Covered | none |
| L1 | ACID "consistency" versus CAP "consistency" | techinterview.org | Covered | none |
| L1 | Eventual consistency and BASE | interviewbit.com | Covered | none |
| L1 | What is idempotency? | techinterview.org | Covered | none |
| L2 | Strong, eventual and causal consistency models | datainterview.com | Covered | none |
| L2 | How two-phase commit works | techinterview.org | Covered | none |
| L2 | Choreographed versus orchestrated sagas | techinterview.org | Covered | none |
| L2 | The transactional outbox | techinterview.org | Covered | none |
| L2 | PACELC | datainterview.com | Covered | none |
| L2 | Quorum reads and writes | datainterview.com | Covered | none |
| L2 | Idempotency keys in APIs | dev.to | Covered | none |
| L3 | Linearizability versus serializability | pdos.csail.mit.edu | Covered | none |
| L3 | 2PC blocking on coordinator failure; 3PC | techinterview.org | Covered | none |
| L3 | Why microservices avoid XA | techinterview.org | Covered | none |
| L3 | Saga isolation anomalies and countermeasures | techinterview.org | Covered | none |
| L3 | Does Kafka give exactly-once? | techinterview.org | Covered | none |
| L3 | Raft leader election and log replication | datainterview.com | Covered | none |
| L3 | Raft versus Paxos | datainterview.com | Partial | added §3.6 paragraph + Q&A |
| L3 | Vector clocks and CRDTs | datainterview.com | Covered | none |
| L3 | Polling outbox relay versus CDC | techinterview.org | Covered | none |
| L3 | Why not order events by timestamps? Lamport clocks and HLC | cockroachlabs.com | Partial | added §3.14 |
| L3 | The Try-Confirm/Cancel pattern | nitinkc.github.io | Missing | added §3.9 paragraph + Q&A |
| L3 | Code an idempotent consumer | techinterview.org | Covered | none |
| L3 | The FLP impossibility result | datainterview.com | Covered | none |
| L4 | How Spanner and TrueTime achieve external consistency | cloud.google.com, pdos.csail.mit.edu | Partial | added §3.14 + Q&A |
| L4 | Choosing a consistency mechanism per feature | designgurus.io | Covered | none |
| L4 | A multi-region counter that stays writable during partitions | datainterview.com | Covered | none |
| L4 | The outbox stopped and the disk is filling | techinterview.org | Covered | none |
| L4 | Charge exactly once despite client retries | techinterview.org | Covered | none |
| L5 | Does distributed SQL make sagas obsolete? | designgurus.io | Missing | added Q&A |
| L5 | History: 2PC, sagas, Raft, CRDTs | designgurus.io | Covered | none |
| L5 | Evaluating vendor consistency claims (Jepsen) | datainterview.com | Covered | none |
| L3 | Distributed locks and fencing tokens | martin.kleppmann.com | (n/a) | out of scope → p2-08 |
| L4 | Event sourcing and CQRS | techinterview.org | (n/a) | out of scope → p2-07 |

Remaining gaps: none in scope.

## Cross-chapter notes for other reviewers

- **p2-09:** the active-passive vs active-active, GeoDNS/anycast and multi-region DR questions from system-design-primer belong there.
- **p2-08:** keep the deep distributed-lock and fencing treatment there. p2-03 now has a Q&A that points to it.
- **p2-07:** no chapter in this group covers event sourcing and CQRS.
