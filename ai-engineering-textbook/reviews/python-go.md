# Coverage review: python-go group

Reviewer scope: p4-01 to p4-04 (Python) and p5-01 to p5-04 (Go). Reviewed 2026-11-30.

## Method

- **Research:** 12 web searches across interview-prep sites (InterviewBit, DataCamp, secondtalent, golinuxcloud, codeforgeek, roadmap.sh, Glassdoor result pages, techinterview.org, coddy.tech, GitGuardian and Wolt Celery write-ups), the Go FAQ (go.dev/doc/faq), the Go GC guide and the Python FAQ (docs.python.org). Page fetches were blocked in this session: techinterview.org, interviewbit.com and dev.to did not resolve through the network policy. Questions were therefore taken from search-result summaries and from the official FAQs. A source domain marks where the question appears, not where any answer came from.
- All questions are paraphrased. Answers in the chapters are original.
- **Coverage %** = Covered / in-scope questions. Partial counts as not covered. Out-of-scope (O) rows are listed but excluded from the denominator.
- **Validation:** every new Python example was run with python3 3.13 and every new Go example with go 1.24 (`go vet`, `gofmt`, and `-race` where relevant). Each edited chapter passes `python3 tools/build.py chapters/<file>.html`. The search index was not rebuilt, because that writes `assets/`.

**Totals:** 256 questions (251 in scope). Coverage before 206/251 = 82%, after 250/251 = 99.6%. 19 edit blocks across 8 chapters: 11 new §3 subsections (all with runnable code or tables), 3 §12 mistake-list extensions (9 bullets), and 16 new §15 Q&As with model answers.


## p4-01-python-internals-concurrency (Python internals and concurrency)

Questions: 33 (32 in scope). Coverage before **23/32 = 72%**, after **31/32 = 97%**. Edit blocks: 3.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is the GIL and what does it protect? | docs.python.org (FAQ) | Covered | none |
| L1 | Threads vs processes vs asyncio in Python: what is each for? | golinuxcloud.com | Covered | none |
| L1 | What is a generator and how does it differ from a list comprehension? | coddy.tech | Missing | added §3.13 + Q&A |
| L1 | What is a decorator? Why use functools.wraps? | slideshare.net (senior cheat sheet) | Missing | added §3.13 + Q&A (Coding) |
| L1 | Why are default argument values shared between calls? | docs.python.org (FAQ) | Missing | added §3.13 + §12 bullet |
| L1 | What is the difference between `is` and `==`; why does `is` work for small ints? | toptal.com | Covered | none (§3.4) |
| L1 | How does Python manage memory? | docs.python.org (FAQ) | Covered | none |
| L2 | Explain late-binding closures (lambdas in a loop). | golinuxcloud.com | Missing | added §3.13 + §12 bullet |
| L2 | How do async/await, coroutines, tasks and futures relate? | secondtalent.com | Covered | none |
| L2 | When is asyncio a bad fit, and how do you call blocking code from it? | interviewkickstart.com | Covered | none (§7.3) |
| L2 | How does reference counting work, and what happens with cycles? | coddy.tech | Covered | none |
| L2 | What is a metaclass? When would you use one? | coddy.tech | Partial | added §3.13 + Q&A |
| L2 | How does method resolution order / super() work with multiple inheritance? | toptal.com | Missing | added §3.13 |
| L2 | What are descriptors and how does property work? | secondtalent.com | Missing | added §3.13 |
| L2 | What is __slots__ and when does it save memory? | webasha.com | Covered | none (§6.3, §13.2) |
| L3 | Why can threads still race even with the GIL? | codeharborhub.github.io | Covered | none (§7.7) |
| L3 | Why does CPython use refcounting rather than a tracing GC like the JVM? | docs.python.org (FAQ) | Covered | none |
| L3 | Why does RSS not shrink after objects are freed? | docs.python.org (FAQ) | Covered | none (§3.7) |
| L3 | How do generational GC thresholds work and why did Instagram call gc.freeze? | glassdoor (senior python) | Covered | none (§9.1) |
| L3 | When does the GIL get released (I/O, C extensions, switch interval)? | secondtalent.com | Covered | none (§4.6) |
| L3 | fork vs spawn vs forkserver: pitfalls when forking a threaded process? | golinuxcloud.com | Covered | none (§4.9) |
| L3 | How do you cancel tasks and enforce timeouts correctly in asyncio? | interviewkickstart.com | Covered | none (§7.4) |
| L3 | How do you detect and debug a blocked event loop? | secondtalent.com | Covered | none (§7.6) |
| L3 | How does a generator suspend and resume internally? | techinterview.org | Missing | added Q&A |
| L3 | What changed in free-threaded CPython (3.13+) and what breaks? | secondtalent.com | Covered | none (§4.7) |
| L4 | Design a Python service for 10k concurrent streaming LLM connections. | glassdoor (senior python) | Covered | none (Q&A) |
| L4 | Processes vs free-threaded build for a CPU-heavy service: how do you decide? | secondtalent.com | Covered | none (Q&A) |
| L4 | How do you size workers/concurrency with Little's law and Amdahl? | educative.io (Python system design) | Covered | none (§6) |
| L4 | How would you migrate a large sync codebase to asyncio incrementally? | glassdoor (senior python) | Partial | none; §7.3 + §11 cover bridging; noted as remaining gap |
| L5 | Why was removing the GIL hard and what does PEP 703 trade off? | docs.python.org (FAQ) | Covered | none |
| L5 | How do Faster CPython, Cinder and the JIT change Python's long-term performance story? | interviewkickstart.com | Covered | none (§9.2) |
| L5 | Compare goroutines, virtual threads and asyncio as concurrency paradigms. | secondtalent.com | Covered | none (Q&A) |
| L5 | Should a JVM organisation run Python for latency-critical services? | teamblind.com | Out of scope | out of scope → p5-04-go-production-comparison (§10–11) |

Remaining gaps: How would you migrate a large sync codebase to asyncio incrementally?

## p4-02-typing-pydantic-fastapi (Typing, Pydantic and FastAPI)

Questions: 32 (32 in scope). Coverage before **27/32 = 84%**, after **32/32 = 100%**. Edit blocks: 2.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is FastAPI and why is it fast? | datacamp.com | Covered | none |
| L1 | Are Python type hints enforced at runtime? | interviewbit.com | Covered | none (Q&A) |
| L1 | What does Pydantic do in a FastAPI app? | datacamp.com | Covered | none |
| L1 | How does FastAPI decide whether a parameter is path, query or body? | interviewbit.com | Covered | none (§3.8, §7.3) |
| L1 | WSGI vs ASGI: what is the difference? | golinuxcloud.com | Partial | added §3.11 |
| L2 | How does dependency injection with Depends work? | datacamp.com | Covered | none (§3.9) |
| L2 | async def vs def endpoints: what happens to each? | datacamp.com | Covered | none (§3.10) |
| L2 | What are BackgroundTasks and when should you use Celery instead? | datacamp.com | Partial | added §3.11 + Q&A |
| L2 | Middleware vs dependency vs exception handler: where does cross-cutting code go? | datacamp.com | Partial | added §3.11 table |
| L2 | How do field and model validators (before/after) work in Pydantic v2? | pydantic.dev | Covered | none (§3.6) |
| L2 | How do you manage configuration with BaseSettings? | interviewbit.com | Covered | none (§7.2) |
| L2 | How do you test FastAPI endpoints and override dependencies? | interviewbit.com | Covered | none (§7.4) |
| L2 | dataclass vs Pydantic model vs TypedDict: when to use which? | secondtalent.com | Covered | none (§11) |
| L2 | Optional / X / None, Any vs object, cast: what do they mean? | techinterview.org | Missing | added §3.12 + Q&A |
| L3 | Protocol vs ABC: when to use which? | secondtalent.com | Covered | none (Q&A) |
| L3 | Explain variance in Python generics. | techinterview.org | Covered | none (§3.2) |
| L3 | How do you type a decorator that preserves the signature (ParamSpec)? | techinterview.org | Covered | none (§3.5) |
| L3 | @overload and TYPE_CHECKING: what problems do they solve? | techinterview.org | Missing | added §3.12 |
| L3 | Why is Pydantic v2 faster than v1? | datacamp.com | Covered | none (Q&A) |
| L3 | What happens when you define a Pydantic model (metaclass, schema build)? | coddy.tech | Covered | none (§4.1) |
| L3 | An async endpoint calling a sync SDK raises p99 for all endpoints: diagnose. | datacamp.com | Covered | none (Q&A) |
| L3 | How do you stream responses (SSE) for LLM tokens? | datacamp.com | Covered | none (§7.6) |
| L3 | How do you secure a FastAPI service (OAuth2/JWT, CORS)? | interviewbit.com | Covered | none (§13.1) |
| L3 | How many threads does the sync thread pool have and how do you size it? | datacamp.com | Covered | none (§6.1) |
| L4 | Where should authentication live in a FastAPI service? | datacamp.com | Covered | none (Q&A) |
| L4 | FastAPI DI vs Spring DI: what do you lose? | glassdoor (senior python) | Covered | none (Q&A) |
| L4 | How do you prevent breaking generated clients when models change? | datacamp.com | Covered | none (Q&A) |
| L4 | How do you validate structured LLM output? | golinuxcloud.com | Covered | none (§7.5) |
| L4 | How would you introduce strict typing into a 200k-line untyped codebase? | glassdoor (senior python) | Covered | none (Q&A) |
| L5 | How did Python move from duck typing to typed, validated APIs, and where is it going? | techinterview.org | Covered | none (§2) |
| L5 | FastAPI vs Django vs Litestar: platform choice for an organisation? | golinuxcloud.com | Covered | none (§11) |
| L5 | Gradual typing at scale: what did Dropbox learn? | toptal.com | Covered | none (§9.1) |

Remaining gaps: none known.

## p4-03-data-access-background-jobs (Data access and background jobs)

Questions: 32 (31 in scope). Coverage before **24/31 = 77%**, after **31/31 = 100%**. Edit blocks: 3.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is SQLAlchemy and what are Core vs ORM? | csp.gitbook.io | Covered | none |
| L1 | What is a Session in SQLAlchemy? | interviewprep.org | Covered | none |
| L1 | What is Alembic and how do you upgrade and downgrade? | climbtheladder.com | Covered | none |
| L1 | What is Celery and what are brokers and workers? | interviewbit.com | Covered | none |
| L2 | What is the N+1 problem and how do selectinload/joinedload fix it? | csp.gitbook.io | Covered | none |
| L2 | Flush vs commit; what does expire_on_commit do? | csp.gitbook.io | Covered | none |
| L2 | How do you configure the connection pool (pool_size, max_overflow, pre_ping, recycle)? | climbtheladder.com | Covered | none |
| L2 | Is a Session thread-safe? What is scoped_session? | interviewprep.org | Missing | added §3.11 + Q&A |
| L2 | How do you run raw SQL safely (bound parameters)? | climbtheladder.com | Partial | added §12 bullet |
| L2 | What do Celery retries look like, with backoff? | gitguardian.com | Covered | none |
| L2 | What are Celery chains, groups and chords? | interviewbit.com | Partial | added §3.12 |
| L2 | How do you schedule periodic tasks (beat)? | interviewbit.com | Covered | none |
| L3 | Why does async SQLAlchemy forbid lazy loading? | csp.gitbook.io | Covered | none (Q&A) |
| L3 | acks_late, visibility timeout and duplicate execution: explain the interaction. | gitguardian.com | Covered | none (Q&A) |
| L3 | Why pair acks_late with reject_on_worker_lost and prefetch_multiplier=1? | wolt.com | Covered | none |
| L3 | How do you make tasks idempotent? | techinterview.org | Covered | none |
| L3 | How do you fix lost updates: optimistic vs pessimistic locking vs atomic update? | csp.gitbook.io | Partial | added §3.11 + Q&A |
| L3 | Can concurrent asyncio tasks share an AsyncSession? | interviewprep.org | Missing | added §3.11 + Q&A |
| L3 | Soft vs hard time limits and per-worker rate limits in Celery. | wolt.com | Partial | added §3.12 + §12 bullet |
| L3 | How do you write a zero-downtime migration (expand/contract)? | climbtheladder.com | Covered | none (§7.4) |
| L3 | Idle-in-transaction connections after moving to async: diagnose. | csp.gitbook.io | Covered | none (Q&A) |
| L3 | Prefork pool, max_tasks_per_child and memory leaks in workers. | wolt.com | Covered | none (§4.6) |
| L4 | Design reliable 'save then process asynchronously' (dual write / outbox). | techinterview.org | Covered | none (Q&A) |
| L4 | Separate queues vs priorities for mixed workloads (head-of-line blocking). | techinterview.org | Partial | added §3.12 + Q&A |
| L4 | Celery vs RQ vs Dramatiq vs Temporal vs Kafka: how do you choose? | techinterview.org | Covered | none (§11) |
| L4 | Integrate Python workers into a Spring/Kafka system. | glassdoor (senior python) | Covered | none (Q&A) |
| L4 | Connection budget across processes and PgBouncer. | climbtheladder.com | Covered | none (§6.1) |
| L4 | Retry storms: how do backoff and jitter prevent them? | gitguardian.com | Covered | none (§6.3) |
| L5 | When do you outgrow a task queue and need a durable workflow engine? | techinterview.org | Covered | none (§9.2) |
| L5 | Repository pattern vs using the ORM directly in a Python service. | golinuxcloud.com | Covered | none |
| L5 | Data access strategy for AI pipelines (cost control, re-indexing). | glassdoor (senior python) | Covered | none (§8.1, §13.4) |
| L5 | Isolation levels and MVCC theory. | climbtheladder.com | Out of scope | out of scope → p2-04 (databases); practical part added §3.11 |

Remaining gaps: none known.

## p4-04-production-python (Production Python)

Questions: 32 (31 in scope). Coverage before **26/31 = 84%**, after **31/31 = 100%**. Edit blocks: 2.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | How does pytest differ from unittest? | startup.jobs | Partial | added Q&A |
| L1 | What are pytest fixtures and scopes? | startup.jobs | Covered | none |
| L1 | What is a virtual environment and why use one? | golinuxcloud.com | Covered | none |
| L1 | What is pyproject.toml? | golinuxcloud.com | Covered | none |
| L2 | How do you parametrize tests and use markers? | startup.jobs | Covered | none |
| L2 | Where should you patch with unittest.mock (lookup vs definition)? | toptal.com | Covered | none (§3.5) |
| L2 | What is property-based testing (Hypothesis)? | secondtalent.com | Covered | none |
| L2 | How do you profile Python: cProfile vs sampling profilers? | workable.com | Covered | none (Q&A) |
| L2 | Wheels vs sdists; why do manylinux wheels matter? | secondtalent.com | Covered | none |
| L2 | What is a lockfile and how does uv differ from pip/Poetry? | secondtalent.com | Covered | none |
| L2 | How do you configure logging properly in an application vs a library? | golinuxcloud.com | Partial | added §3.13 |
| L2 | Gunicorn vs Uvicorn: what does each do? | golinuxcloud.com | Covered | none (§3.11, §4.6) |
| L3 | How many Uvicorn workers per pod? | glassdoor (senior python) | Covered | none (Q&A) |
| L3 | Integration tests with Testcontainers and per-test rollback. | secondtalent.com | Covered | none (§7.2) |
| L3 | How do you find and fix a memory leak in a long-running Python process? | webasha.com | Partial | added §3.13 + Q&A |
| L3 | Leak vs fragmentation: why RSS stays high while the heap is flat. | glassdoor (senior python) | Missing | added §3.13 |
| L3 | How do you write a reliable benchmark and compare results? | workable.com | Covered | none (§6.3) |
| L3 | Performance levers: algorithms, vectorisation, caching, native code. | workable.com | Covered | none (§3.10) |
| L3 | When would you write an extension in Rust (PyO3) or use mypyc/Cython? | secondtalent.com | Covered | none (§7.7) |
| L3 | Graceful shutdown: signals in Uvicorn/Gunicorn. | golinuxcloud.com | Covered | none (§4.6) |
| L3 | Minimal multi-stage Docker image for a Python service. | golinuxcloud.com | Covered | none (Q&A) |
| L3 | p99 doubled after a transitive dependency upgrade: find it. | glassdoor (senior python) | Covered | none (Q&A) |
| L3 | Structured logs with request/trace IDs in asyncio code. | golinuxcloud.com | Missing | added §3.13 |
| L4 | Integrate a Python ML service with Spring Boot: REST, gRPC or Kafka? | glassdoor (senior python) | Covered | none (Q&A) |
| L4 | Why not embed Python in the JVM (Jython/GraalPy/JEP)? | toptal.com | Covered | none (§7.13) |
| L4 | Supply-chain security: hashes, SBOMs, pip-audit, pickle risks. | secondtalent.com | Covered | none (§13.1, §13.4) |
| L4 | OpenTelemetry context propagation in Python. | golinuxcloud.com | Covered | none (§4.7) |
| L4 | gRPC deadlines between Java clients and a Python server. | glassdoor (senior python) | Covered | none (Q&A) |
| L5 | How would you run an internal Python platform team for a JVM company? | golinuxcloud.com | Covered | none (§8.2) |
| L5 | History of Python packaging and why uv/ruff changed it. | secondtalent.com | Covered | none (§2, §9.1) |
| L5 | Helping a Java-centric team adopt Python safely. | glassdoor (senior python) | Covered | none (Q&A) |
| L5 | CI/CD design for Python services. | golinuxcloud.com | Out of scope | out of scope → p12-03-cicd-gitops-terraform |

Remaining gaps: none known.

## p5-01-go-runtime-concurrency (Go runtime and concurrency)

Questions: 32 (32 in scope). Coverage before **29/32 = 91%**, after **32/32 = 100%**. Edit blocks: 2.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is a goroutine and how does it differ from a thread? | go.dev/doc/faq | Covered | none |
| L1 | Buffered vs unbuffered channels. | interviewbit.com | Covered | none |
| L1 | What does select do? | interviewbit.com | Covered | none |
| L1 | What is a WaitGroup? | naukri.com (code360) | Covered | none |
| L1 | Concurrency vs parallelism. | roadmap.sh | Covered | none |
| L2 | What happens when you send on or close a closed channel, or use a nil channel? | adaface.com | Covered | none (§3.9–3.10) |
| L2 | Who should close a channel? | codeforgeek.com | Covered | none |
| L2 | What is context.Context used for? | techinterview.org | Covered | none |
| L2 | When to use a mutex instead of a channel? | codeforgeek.com | Covered | none (Q&A) |
| L2 | Why are map operations not atomic? What does a concurrent map write do? | go.dev/doc/faq | Partial | added §3.16 + Q&A |
| L2 | sync.Map vs mutex-guarded map. | secondtalent.com | Partial | added §3.16 |
| L2 | sync.Once, RWMutex, Cond, Pool: what is each for? | secondtalent.com | Covered | none |
| L2 | Why is there no goroutine ID? | go.dev/doc/faq | Partial | added §3.16 |
| L3 | Explain the G/M/P scheduler. Why does P exist? | dsysd-dev (medium/dev.to) | Covered | none (Q&A) |
| L3 | How does work stealing work? | besthub.dev | Covered | none (§4.2) |
| L3 | What happens on a blocking syscall (handoff, sysmon)? | codeforgeek.com | Covered | none (§4.3) |
| L3 | Cooperative vs asynchronous preemption. | dsysd-dev (medium/dev.to) | Covered | none (§4.4) |
| L3 | How do goroutine stacks grow? | besthub.dev | Covered | none (§4.6) |
| L3 | What is a channel internally (hchan) and what does a send do? | besthub.dev | Covered | none (Q&A) |
| L3 | Go memory model and happens-before vs the JMM. | dsysd-dev (medium/dev.to) | Covered | none (Q&A) |
| L3 | Data race vs race condition; how does the race detector work? | codeforgeek.com | Covered | none |
| L3 | How do you find and prevent goroutine leaks? | codeforgeek.com | Covered | none (§7.12) |
| L3 | Mutex normal vs starvation mode. | secondtalent.com | Covered | none (§4.10) |
| L3 | What happens if a goroutine panics? | adaface.com | Covered | none |
| L3 | GOMAXPROCS in containers and CPU throttling. | secondtalent.com | Covered | none (Q&A) |
| L4 | Design deadline propagation across HTTP and gRPC hops. | oneuptime.com | Covered | none (Q&A) |
| L4 | Worker pools, errgroup, semaphores and rate limiting: choose the primitive. | secondtalent.com | Covered | none (§11) |
| L4 | Investigate memory growth with goroutines rising to 400k. | codeforgeek.com | Covered | none (Q&A) |
| L4 | Goroutines vs Java virtual threads. | teamblind.com | Covered | none (Q&A) |
| L5 | Why did Go build concurrency on CSP, and what did it get right or wrong? | go.dev/doc/faq | Covered | none (§2) |
| L5 | Lessons from real-world Go concurrency bugs (ASPLOS 2019, Uber). | codeforgeek.com | Covered | none (§9) |
| L5 | Rewrite in Go vs fix the Java service's concurrency. | teamblind.com | Covered | none (Q&A) |

Remaining gaps: none known.

## p5-02-go-memory-interfaces-errors (Go memory, interfaces and errors)

Questions: 32 (32 in scope). Coverage before **24/32 = 75%**, after **32/32 = 100%**. Edit blocks: 3.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Stack vs heap in Go; how do you know where a variable lives? | go.dev/doc/faq | Covered | none |
| L1 | Arrays vs slices; what is a slice header? | interviewbit.com | Covered | none |
| L1 | new vs make. | interviewbit.com | Missing | added §3.16 |
| L1 | What is an interface and how is it satisfied implicitly? | analyticsinsight.net | Covered | none |
| L1 | How does Go handle errors without exceptions? | go.dev/doc/faq | Covered | none |
| L1 | What does defer do and in what order do defers run? | adaface.com | Partial | added §3.16 + Q&A |
| L2 | Value vs pointer receivers; why do T and *T have different method sets? | go.dev/doc/faq | Partial | added §3.15 |
| L2 | Does Go have inheritance? Explain embedding. | go.dev/doc/faq | Missing | added §3.15 + Q&A + §12 bullet |
| L2 | Why is my nil error value not equal to nil? | go.dev/doc/faq | Covered | none (§3.11, Q&A) |
| L2 | errors.Is/As, wrapping with %w, sentinel vs typed errors. | techinterview.org | Covered | none |
| L2 | panic and recover: when are they appropriate? | go.dev/wiki/PanicAndRecover | Covered | none (Q&A) |
| L2 | How does append grow a slice; what is aliasing? | freecodecamp.org | Covered | none (§4.7) |
| L2 | Can I convert []T to []interface{}? | go.dev/doc/faq | Missing | added §3.16 + Q&A |
| L2 | Empty interface / any: trade-offs. | analyticsinsight.net | Covered | none |
| L2 | Writing to a nil map; zero values of maps, slices, channels. | roadmap.sh | Partial | added §3.16 + §12 bullet |
| L3 | How does escape analysis decide; how do you read -gcflags=-m? | freecodecamp.org | Covered | none |
| L3 | Describe Go's GC and compare it with G1/ZGC. | go.dev/doc/gc-guide | Covered | none (Q&A) |
| L3 | GOGC vs GOMEMLIMIT and Kubernetes. | go.dev/doc/gc-guide | Covered | none (Q&A) |
| L3 | Interface internals: eface, iface, itab; dispatch cost. | besthub.dev | Covered | none (§4.9) |
| L3 | How are generics implemented (GC shape stenciling)? | dsysd-dev (medium/dev.to) | Covered | none (Q&A) |
| L3 | Re-slicing a large slice retains the backing array: why? | freecodecamp.org | Covered | none (§7.2) |
| L3 | Map internals (Swiss tables), iteration order, non-addressable values. | besthub.dev | Covered | none (§4.8) |
| L3 | Struct field ordering and padding. | besthub.dev | Covered | none (§6.4) |
| L3 | defer in a loop and deferred closures modifying named results. | adaface.com | Missing | added §3.16 + Q&A |
| L3 | GC spikes in a large in-memory cache (Discord). | codeforgeek.com | Covered | none (§9.1) |
| L3 | RSS grows but the heap profile is flat. | codeforgeek.com | Covered | none (Q&A) |
| L4 | Error-handling strategy for a service exposing HTTP and gRPC. | techinterview.org | Covered | none (Q&A) |
| L4 | Interface, generic or concrete type: how do you decide? | dsysd-dev (medium/dev.to) | Covered | none (§11.2) |
| L4 | Memory ballast vs GOMEMLIMIT (Twitch, Uber GC tuning). | go.dev/doc/gc-guide | Covered | none (§9.2–9.3) |
| L5 | Errors as values vs exceptions: a first-principles defence and critique. | go.dev/doc/faq | Covered | none (Q&A) |
| L5 | Why Go waited 12 years for generics and what it chose. | go.dev/doc/faq | Covered | none (§2) |
| L5 | Why no covariant types or type hierarchies in Go? | go.dev/doc/faq | Partial | added §3.15–3.16 |

Remaining gaps: none known.

## p5-03-go-services-grpc (Go services and gRPC)

Questions: 31 (30 in scope). Coverage before **27/30 = 90%**, after **30/30 = 100%**. Edit blocks: 2.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is http.Handler and how does ServeMux route? | guvi.in | Covered | none |
| L1 | What is gRPC and what are protocol buffers? | secondtalent.com (gRPC guide) | Covered | none |
| L1 | What are the four kinds of gRPC calls? | secondtalent.com (gRPC guide) | Covered | none |
| L1 | net/http vs Gin vs Echo vs chi. | guvi.in | Covered | none (§3.3) |
| L2 | How do you write middleware in Go? | guvi.in | Covered | none (Q&A) |
| L2 | How do you implement graceful shutdown of an HTTP/gRPC server? | victoriametrics.com | Covered | none |
| L2 | How do you handle a timeout in an outbound API call? | guvi.in | Partial | added §3.16 |
| L2 | What timeouts does http.Server need, and why? | oneuptime.com | Covered | none (§4.2) |
| L2 | How do you evolve a protobuf schema safely? | secondtalent.com (gRPC guide) | Covered | none (§3.8) |
| L2 | What are gRPC interceptors? | secondtalent.com (gRPC guide) | Covered | none |
| L2 | database/sql: pool settings and context-aware queries. | wecreateproblems.com | Covered | none (§3.11) |
| L2 | How do you configure http.Client / Transport for high throughput? | codeforgeek.com | Missing | added §3.16 + Q&A |
| L3 | How does a Go HTTP server handle concurrency vs Tomcat? | dsysd-dev (medium/dev.to) | Covered | none (Q&A) |
| L3 | gRPC deadlines, cancellation and retryable status codes. | oneuptime.com | Covered | none (Q&A) |
| L3 | gRPC load balancing in Kubernetes (L4 vs L7, MaxConnectionAge). | grokdatum.github.io | Covered | none (Q&A) |
| L3 | gRPC flow control and streaming backpressure. | secondtalent.com (gRPC guide) | Covered | none (§4.5) |
| L3 | Response body not closed / connection reuse leaks. | codeforgeek.com | Partial | added §3.16 + Q&A |
| L3 | pgx vs sqlc vs GORM. | wecreateproblems.com | Covered | none (§3.12) |
| L3 | Transactions without @Transactional. | dsysd-dev (medium/dev.to) | Covered | none (§3.13) |
| L3 | Bounded worker pool, backpressure and load shedding. | codeforgeek.com | Covered | none |
| L3 | Status-recording middleware bug. | guvi.in | Covered | none (Q&A) |
| L3 | Request-scoped values and context.Value misuse. | techinterview.org | Covered | none (§3.5) |
| L3 | gRPC health checks and Kubernetes probes. | grpc.io | Covered | none (§9.5) |
| L4 | Expose one operation over REST and gRPC (gateway, Connect). | secondtalent.com (gRPC guide) | Covered | none (Q&A) |
| L4 | REST vs gRPC for internal service-to-service calls. | secondtalent.com (gRPC guide) | Covered | none (§11.1) |
| L4 | Structure a Go microservice (layout, composition root, DI). | dsysd-dev (medium/dev.to) | Covered | none (§3.15) |
| L4 | Interop: Spring Boot gRPC client to Go server. | glassdoor (golang developer) | Covered | none (§7.12) |
| L4 | p99 fine but many 503s during DB slowdown: correct? | codeforgeek.com | Covered | none (Q&A) |
| L5 | Introduce Go into a Spring Boot organisation. | teamblind.com | Covered | none (Q&A) |
| L5 | Lessons from Dropbox's and etcd's gRPC adoption. | grpc.io | Covered | none (§9) |
| L5 | Rate limiting and circuit breaking strategy. | secondtalent.com | Out of scope | out of scope → p2-08 (resilience); token bucket covered §6.4 |

Remaining gaps: none known.

## p5-04-go-production-comparison (Go in production and the language comparison)

Questions: 32 (31 in scope). Coverage before **26/31 = 84%**, after **31/31 = 100%**. Edit blocks: 2.

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | How do you write and run tests in Go (table-driven)? | educative.io | Covered | none |
| L1 | What is go.mod / go.sum? | interviewbit.com | Partial | added §3.17 |
| L1 | How do you write a benchmark? | educative.io | Covered | none (Q&A) |
| L2 | How does Go dependency resolution work (MVS) vs Maven? | roadmap.sh | Missing | added §3.17 + Q&A |
| L2 | What is the race detector and when do you run it? | codeforgeek.com | Covered | none |
| L2 | What is fuzzing in Go? | roadmap.sh | Covered | none |
| L2 | How do you test HTTP handlers and gRPC services without ports? | educative.io | Covered | none (Q&A) |
| L2 | Why is a Go binary large and how do you shrink it? | go.dev/doc/faq | Missing | added §3.17 |
| L2 | go vet, staticcheck, golangci-lint, govulncheck: what does each catch? | codeforgeek.com | Partial | added §3.17 |
| L2 | How do you build a static binary and a minimal image? | secondtalent.com | Covered | none (§3.13) |
| L3 | CPU profile vs heap profile vs execution trace. | codeforgeek.com | Covered | none (Q&A) |
| L3 | How do you use pprof on a live service? | codeforgeek.com | Covered | none (§3.2) |
| L3 | Block and mutex profiles. | codeforgeek.com | Covered | none (§4.3) |
| L3 | How do you compare benchmark results (benchstat)? | codeforgeek.com | Covered | none (§3.6) |
| L3 | GOGC and GOMEMLIMIT for a 2 GiB pod. | go.dev/doc/gc-guide | Covered | none (Q&A) |
| L3 | Container-aware GOMAXPROCS and throttling. | secondtalent.com | Covered | none (Q&A) |
| L3 | Graceful shutdown on Kubernetes (preStop, readiness, SIGTERM). | victoriametrics.com | Covered | none (Q&A) |
| L3 | What is PGO and how do you prove it helped? | dsysd-dev (medium/dev.to) | Covered | none (Q&A) |
| L3 | Integration tests with testcontainers-go. | educative.io | Covered | none |
| L3 | Memory grows until OOM: investigation. | codeforgeek.com | Covered | none (Q&A) |
| L4 | Rewrite Spring Boot services in Go to cut cloud cost? | teamblind.com | Covered | none (Q&A) |
| L4 | Java vs Go vs Python: throughput, latency, memory, startup. | increment.com | Covered | none (§10) |
| L4 | When is Go NOT the right choice? | teamblind.com | Covered | none (§11.2) |
| L4 | Migration trade-offs and the strangler pattern. | teamblind.com | Covered | none (§11.4) |
| L4 | Private modules, proxies and supply-chain controls in a company. | roadmap.sh | Missing | added §3.17 |
| L4 | Observability setup: OpenTelemetry, Prometheus, slog. | oneuptime.com | Covered | none (§3.16) |
| L5 | Uber's fleet-wide PGO and GC tuning: what generalises? | go.dev/doc/gc-guide | Covered | none (§9.1) |
| L5 | Discord moving from Go to Rust: what does it teach? | codeforgeek.com | Covered | none (§9.3) |
| L5 | Language strategy for an organisation across Java, Go and Python. | increment.com | Covered | none (§11) |
| L5 | AI/ML ecosystem implications for language choice. | increment.com | Covered | none (§10.7) |
| L5 | Performance claims and how to avoid being wrong. | glassdoor (golang developer) | Covered | none (Q&A) |
| L5 | CI/CD pipeline design for Go services. | roadmap.sh | Out of scope | out of scope → p12-03-cicd-gitops-terraform; CI steps snippet added §3.17 |

Remaining gaps: none known.
