# Coverage review: data-mlops group

Reviewer scope: Part 9 (data engineering) and Part 10 (MLOps) chapters. Questions were gathered with web search across interview-prep sites (page fetches to geeksforgeeks.org, interviewbit.com, datacamp.com and similar hosts were blocked by the session's network policy, so questions come from search-result summaries of those and other sites). Every question is paraphrased. Rows marked `synthesised (principal pattern)` are staff/principal-style questions composed from the recurring themes in staff-interview write-ups, not quoted from one page.

Status before: Covered / Partial / Missing, judged by grep plus reading the matching regions. Coverage = Covered ÷ in-scope questions (out-of-scope rows are excluded). New SQL was executed in DuckDB 2.0.1.

**Totals:** 243 questions checked (242 in scope). Coverage before 209/242 = 86.4%; after 241/242 = 99.6%. 29 content insertions across 7 chapters (11 section additions or extensions, 18 new interview Q&As with model answers), all validated with `tools/build.py`.

## p9-01-data-science-lifecycle

Questions: 35 (35 in scope). Coverage before: 31/35 = 88.6%. After: 35/35 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What are the phases of CRISP-DM / the data science lifecycle? | coursera.org | Covered | none |
| 2 | L1 | What is EDA and what do you look for first? | datacamp.com | Covered | none |
| 3 | L1 | Mean vs median: when is the median the better summary? | towardsdatascience.com | Covered | none |
| 4 | L1 | What is a p-value? | tryexponent.com | Covered | none |
| 5 | L1 | Type I vs Type II error? | tryexponent.com | Covered | none |
| 6 | L1 | Correlation vs causation? | datacamp.com | Covered | none |
| 7 | L1 | Roles: data engineer vs data scientist vs analytics engineer vs ML engineer? | glassdoor | Covered | none |
| 8 | L2 | How do you handle missing values; is mean imputation acceptable? | towardsdatascience.com | Covered | none |
| 9 | L2 | How do you detect and treat outliers? | datacamp.com | Covered | none |
| 10 | L2 | What is a confidence interval and how do you interpret it? | tryexponent.com | Covered | none |
| 11 | L2 | How do you choose the sample size of an A/B test? | tryexponent.com | Covered | none |
| 12 | L2 | Experimental vs observational data? | towardsdatascience.com | Covered | none |
| 13 | L2 | Which chart for which question (distribution, trend, comparison)? | datacamp.com | Covered | none |
| 14 | L2 | Central limit theorem and why it matters for testing? | towardsdatascience.com | Covered | none |
| 15 | L2 | pandas vs Polars vs DuckDB vs Spark: when each? | dev.to | Covered | none |
| 16 | L2 | Why are vectorized NumPy operations faster than Python loops? | dev.to | Covered | none |
| 17 | L3 | What is Simpson's paradox; give an example | towardsdatascience.com | Partial | added §3.8 (worked Simpson's paradox) + Q&A |
| 18 | L3 | What is the peeking problem in A/B tests and how to avoid it? | tryexponent.com | Covered | none |
| 19 | L3 | Sample ratio mismatch: what is it and how to detect it? | tryexponent.com | Covered | none |
| 20 | L3 | Multiple comparisons: Bonferroni vs Benjamini-Hochberg | towardsdatascience.com | Covered | none |
| 21 | L3 | What is CUPED and why does it reduce variance? | tryexponent.com | Covered | none |
| 22 | L3 | Novelty/primacy effects and network effects in experiments | tryexponent.com | Covered | none |
| 23 | L3 | Welch's t-test vs Student's t vs Mann-Whitney vs bootstrap | towardsdatascience.com | Covered | none |
| 24 | L3 | Selection bias / survivorship bias in data collection | datacamp.com | Covered | none |
| 25 | L3 | Why does pandas run out of memory and how to fix it? | dev.to | Covered | none |
| 26 | L3 | What is Arrow and why does zero-copy matter? | dev.to | Covered | none |
| 27 | L3 | Statistical vs practical significance; minimum detectable effect | tryexponent.com | Covered | none |
| 28 | L4 | How would you get a notebook analysis into production reliably? | glassdoor | Covered | none |
| 29 | L4 | How do you prevent the same metric being defined differently by teams? | techinterview.org | Covered | none |
| 30 | L4 | How do you organise DE/AE/DS/MLE hand-offs and ownership? | glassdoor | Covered | none |
| 31 | L4 | When A/B testing is impossible, how do you estimate impact (DiD, quasi-experiments)? | tryexponent.com | Partial | added §3.8 (DiD, synthetic control, RDD, IV) + Q&A |
| 32 | L4 | Reproducibility of an analysis months later | glassdoor | Covered | none |
| 33 | L5 | Frequentist fixed-horizon vs sequential vs Bayesian experimentation platform: which to standardise? | synthesised (principal pattern) | Partial | added Q&A (sequential vs Bayesian platform strategy) |
| 34 | L5 | How did the lifecycle evolve from KDD/CRISP-DM to product data science, and why? | synthesised (principal pattern) | Covered | none |
| 35 | L5 | How do you build an experimentation culture and platform across a company? | synthesised (principal pattern) | Partial | added Q&A (same platform-strategy answer) |

Remaining known gaps: none identified at the bar used.

## p9-02-analytical-sql-storage

Questions: 35 (35 in scope). Coverage before: 27/35 = 77.1%. After: 35/35 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | OLTP vs OLAP? | analyticsvidhya.com | Covered | none |
| 2 | L1 | Window functions; ROW_NUMBER vs RANK vs DENSE_RANK | datalemur.com | Covered | none |
| 3 | L1 | Fact vs dimension table; what is grain | datacamp.com | Covered | none |
| 4 | L1 | Star vs snowflake schema | datacamp.com | Covered | none |
| 5 | L1 | Data lake vs warehouse vs lakehouse | glassdoor | Covered | none |
| 6 | L1 | WHERE vs HAVING; logical order of SQL evaluation | datalemur.com | Missing | added §3.16 (logical evaluation order) |
| 7 | L2 | Top-N per group in SQL | datalemur.com | Covered | none |
| 8 | L2 | Rolling 7-day average; ROWS vs RANGE frames | datalemur.com | Covered | none |
| 9 | L2 | Consecutive days / gaps-and-islands | datalemur.com | Missing | added §3.16 + Coding Q&A (longest streak) |
| 10 | L2 | Month-over-month growth with LAG | datalemur.com | Covered | none |
| 11 | L2 | Find duplicates and deduplicate keeping the latest row | datalemur.com | Covered | none |
| 12 | L2 | SCD types 1/2/3 | analyticsvidhya.com | Covered | none |
| 13 | L2 | Why columnar storage is faster for analytics | analyticsvidhya.com | Covered | none |
| 14 | L2 | Parquet vs ORC vs Avro vs CSV | dev.to | Partial | added §3.7 paragraph (row vs columnar formats) |
| 15 | L2 | Partitioning vs clustering/bucketing | glassdoor | Covered | none |
| 16 | L2 | Recursive CTE for a hierarchy | datalemur.com | Partial | added §3.16 (recursive CTE, DuckDB-tested) |
| 17 | L2 | Cohort retention query | datalemur.com | Missing | added §3.16 (cohort retention, DuckDB-tested) |
| 18 | L3 | How do predicate pushdown and Parquet min/max statistics work? | dev.to | Covered | none |
| 19 | L3 | Small files problem and compaction | glassdoor | Covered | none |
| 20 | L3 | Iceberg vs Delta vs Hudi | datacamp.com | Covered | none |
| 21 | L3 | How do table formats give ACID on object storage? | datacamp.com | Covered | none |
| 22 | L3 | Copy-on-write vs merge-on-read | datacamp.com | Covered | none |
| 23 | L3 | Approximate distinct counts / HyperLogLog | datalemur.com | Covered | none |
| 24 | L3 | Debugging a slow/expensive warehouse query (EXPLAIN, bytes scanned) | glassdoor | Covered | none |
| 25 | L3 | Late-arriving facts and dimensions | glassdoor | Covered | none |
| 26 | L3 | Snowflake/BigQuery: separation of storage and compute | datacamp.com | Covered | none |
| 27 | L3 | NULL pitfalls (NOT IN with NULLs, COUNT(col) vs COUNT(*)) | datalemur.com | Missing | added §3.16 (NULL traps) |
| 28 | L3 | Data vault vs Kimball vs one big table | analyticsvidhya.com | Covered | none |
| 29 | L4 | Design a lakehouse for multi-engine access; catalog choice | techinterview.org | Covered | none |
| 30 | L4 | Migrate an on-prem Hive warehouse to a cloud lakehouse | glassdoor | Missing | added Q&A (Hive to Iceberg migration) |
| 31 | L4 | Control warehouse cost across an organisation | glassdoor | Covered | none |
| 32 | L4 | Real-time user-facing analytics (Pinot/Druid/ClickHouse) | techinterview.org | Covered | none |
| 33 | L5 | Why did MPP, Hadoop, then lakehouses rise; what comes next? | synthesised (principal pattern) | Covered | none |
| 34 | L5 | Open table formats vs proprietary warehouse: strategic lock-in trade-offs | synthesised (principal pattern) | Partial | added Q&A (warehouse vs open formats strategy) |
| 35 | L5 | Normalisation vs denormalisation for analytics from first principles | analyticsvidhya.com | Covered | none |

Remaining known gaps: none identified at the bar used.

## p9-03-pipelines-spark-streaming

Questions: 34 (33 in scope). Coverage before: 28/33 = 84.8%. After: 33/33 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | ETL vs ELT | glassdoor | Covered | none |
| 2 | L1 | Batch vs stream processing | datadriven.io | Covered | none |
| 3 | L1 | RDD vs DataFrame vs Dataset | datacamp.com | Partial | added §3.4 paragraph (RDD vs DataFrame) |
| 4 | L1 | Transformations vs actions; lazy evaluation | datacamp.com | Covered | none |
| 5 | L1 | What is CDC | dev.to | Covered | none |
| 6 | L2 | Narrow vs wide transformations, stages, shuffle | datacamp.com | Covered | none |
| 7 | L2 | repartition vs coalesce | datacamp.com | Missing | added §3.7 paragraph |
| 8 | L2 | Broadcast join and its threshold | datacamp.com | Covered | none |
| 9 | L2 | cache vs persist and storage levels | datacamp.com | Covered | none |
| 10 | L2 | Driver vs executor; cluster managers | interviewbit.com (search snippet) | Covered | none |
| 11 | L2 | Event time vs processing time; tumbling/sliding/session windows | datadriven.io | Covered | none |
| 12 | L2 | What is a watermark | datadriven.io | Covered | none |
| 13 | L2 | Kafka consumer groups and partitions in pipelines | dev.to | Covered | none |
| 14 | L2 | Lambda vs Kappa architecture | datadriven.io | Covered | none |
| 15 | L3 | How do you handle data skew (salting, AQE)? | glassdoor | Covered | none |
| 16 | L3 | Memory spill and executor OOM debugging | glassdoor | Partial | added §12 bullet + Scenario Q&A |
| 17 | L3 | Catalyst optimizer and Tungsten | datacamp.com | Covered | none |
| 18 | L3 | Adaptive Query Execution | datacamp.com | Covered | none |
| 19 | L3 | Sort-merge vs shuffle-hash vs broadcast join | datacamp.com | Covered | none |
| 20 | L3 | End-to-end exactly-once: what is actually guaranteed | datadriven.io | Covered | none |
| 21 | L3 | Late data handling: drop, side output, reprocess | datadriven.io | Covered | none |
| 22 | L3 | Idempotent writes and dedup on at-least-once CDC | datadriven.io | Covered | none |
| 23 | L3 | Transactional outbox pattern | techinterview.org | Covered | none |
| 24 | L3 | Checkpointing in Structured Streaming / Flink | datadriven.io | Covered | none |
| 25 | L3 | Spark Structured Streaming vs Flink vs Kafka Streams | datadriven.io | Partial | added §3.14 comparison table + Q&A |
| 26 | L3 | Partition sizing; why too many small tasks hurt | dev.to | Covered | none |
| 27 | L3 | Backpressure in streaming | datadriven.io | Partial | added §3.14 paragraph (backpressure) |
| 28 | L3 | Schema evolution and schema registry | datadriven.io | Covered | none |
| 29 | L4 | Design CDC from OLTP into a lakehouse with SCD2 and late data | glassdoor | Partial | out of scope → p9-02-analytical-sql-storage (SCD2-from-CDC exercise there) |
| 30 | L4 | Backfill/reprocessing strategy for a streaming pipeline | prachub.com | Covered | none |
| 31 | L4 | Cost optimisation of a large Spark estate | glassdoor | Covered | none |
| 32 | L4 | Choose watermark delay: latency vs completeness | datadriven.io | Covered | none |
| 33 | L5 | Dataflow model / log as unifying abstraction: does streaming subsume batch? | synthesised (principal pattern) | Covered | none |
| 34 | L5 | Evaluate disaggregated state and streaming-lakehouse convergence | synthesised (principal pattern) | Covered | none |

Remaining known gaps: none in scope. The CDC-to-SCD2 design question belongs to p9-02-analytical-sql-storage, whose §14 exercise and §7.7 MERGE example answer it; p9-03 supplies the CDC and late-data halves.

## p9-04-quality-governance-orchestration

Questions: 34 (34 in scope). Coverage before: 29/34 = 85.3%. After: 34/34 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is an Airflow DAG; operators and tasks | glassdoor | Covered | none |
| 2 | L1 | Data quality dimensions | tealhq.com | Covered | none |
| 3 | L1 | What is data lineage | datadrivendaily.com | Covered | none |
| 4 | L1 | What is a data catalog | testgorilla.com | Covered | none |
| 5 | L1 | What is dbt; models, tests, sources | dev.to | Covered | none |
| 6 | L1 | What is a feature store | techinterview.org | Covered | none |
| 7 | L2 | Catchup vs backfill | prachub.com | Covered | none |
| 8 | L2 | XCom: purpose and limits | dev.to | Covered | none |
| 9 | L2 | Sensors: poke vs reschedule vs deferrable | dev.to | Partial | added §3.14 bullet (sensor modes) |
| 10 | L2 | Executors: Local, Celery, Kubernetes | datadriven.io | Partial | added §3.14 bullet (executors compared) |
| 11 | L2 | Idempotent tasks and why they matter | prachub.com | Covered | none |
| 12 | L2 | dbt incremental models and is_incremental | dev.to | Covered | none |
| 13 | L2 | dbt snapshots (SCD2) | dev.to | Covered | none |
| 14 | L2 | Data contracts | pipeline2insights.substack.com | Covered | none |
| 15 | L2 | Great Expectations / Soda / dbt tests | dev.to | Covered | none |
| 16 | L2 | Online vs offline feature store | techinterview.org | Covered | none |
| 17 | L3 | Point-in-time correctness and leakage | techinterview.org | Covered | none |
| 18 | L3 | Why DAG files must be cheap to parse (top-level code) | datadriven.io | Covered | none |
| 19 | L3 | Write-audit-publish | datadriven.io | Covered | none |
| 20 | L3 | Tests vs data observability (freshness, volume anomalies) | datadriven.io | Covered | none |
| 21 | L3 | Task retries, SLAs, failure callbacks | prachub.com | Covered | none |
| 22 | L3 | PII classification, masking, row-level security | datadriven.io | Covered | none |
| 23 | L3 | Anonymisation vs pseudonymisation | gauravkumaryadav.github.io | Partial | added §3.9 bullet |
| 24 | L3 | GDPR erasure in a lake: deletes, time travel, crypto-shredding | datadriven.io | Covered | none |
| 25 | L3 | Airflow vs Dagster vs Prefect | datacamp.com | Covered | none |
| 26 | L3 | dbt incremental: late data, merge strategy, full refresh | dev.to | Covered | none |
| 27 | L3 | Backfill concurrency: pools, max_active_runs | prachub.com | Partial | added Scenario Q&A (safe two-year backfill) |
| 28 | L4 | Governance design (RBAC/ABAC, tags) for a multi-team lakehouse | gauravkumaryadav.github.io | Covered | none |
| 29 | L4 | Impact analysis of a schema change across consumers | datadriven.io | Covered | none |
| 30 | L4 | Build vs adopt a feature store | techinterview.org | Covered | none |
| 31 | L4 | Data mesh / domain ownership of data products | startup.jobs | Missing | added §11.5 (central platform vs data mesh) + Q&A |
| 32 | L4 | Freshness/quality SLOs and alerting tiers | datadriven.io | Covered | none |
| 33 | L5 | Evolution from cron to asset-based orchestration; where it goes next | synthesised (principal pattern) | Covered | none |
| 34 | L5 | Making data quality an organisational contract rather than heroics | synthesised (principal pattern) | Covered | none |

Remaining known gaps: none identified at the bar used.

## p10-01-ml-lifecycle-mlflow

Questions: 33 (33 in scope). Coverage before: 31/33 = 93.9%. After: 33/33 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is MLOps; how does it differ from DevOps | datacamp.com | Covered | none |
| 2 | L1 | What is experiment tracking | techinterview.org | Covered | none |
| 3 | L1 | What is a model registry | goodspace.ai | Covered | none |
| 4 | L1 | MLflow components | mlflow.org | Covered | none |
| 5 | L1 | What should be versioned in ML | techinterview.org | Covered | none |
| 6 | L2 | Stages vs aliases in the MLflow registry | dev.to | Covered | none |
| 7 | L2 | How does DVC version data | hyring.com | Covered | none |
| 8 | L2 | CI vs CD vs CT for ML | hyring.com | Covered | none |
| 9 | L2 | Model formats: pickle, ONNX, TorchScript, pyfunc | mentorcruise.com | Covered | none |
| 10 | L2 | Autologging | dev.to | Covered | none |
| 11 | L2 | Feature/training/inference pipelines | techinterview.org | Covered | none |
| 12 | L2 | How to test ML systems (data, model, code) | mentorcruise.com | Covered | none |
| 13 | L2 | Model signature / input example | dev.to | Covered | none |
| 14 | L3 | Reproducibility enemies: nondeterminism, seeds, environment | hyring.com | Covered | none |
| 15 | L3 | Hidden technical debt in ML (entanglement, CACE) | mentorcruise.com | Covered | none |
| 16 | L3 | Promotion gates: when does a challenger beat the champion | nishchalnishant.gitbook.io | Covered | none |
| 17 | L3 | Paired comparison (McNemar), non-inferiority | synthesised | Covered | none |
| 18 | L3 | Where should preprocessing live | techinterview.org | Covered | none |
| 19 | L3 | Preventing training-serving skew in the lifecycle | techinterview.org | Covered | none |
| 20 | L3 | Rolling back a bad model quickly | hyring.com | Covered | none |
| 21 | L3 | Tracking server topology: backend store vs artifact store | dev.to | Covered | none |
| 22 | L3 | Data/target leakage: what it is and how to prevent it | mentorcruise.com | Partial | added §12 bullet (target leakage) + Scenario Q&A |
| 23 | L3 | Model cards, documentation and lineage for audit | nishchalnishant.gitbook.io | Covered | none |
| 24 | L3 | Tracking hyperparameter searches | dev.to | Covered | none |
| 25 | L4 | Build vs buy an ML platform (MLflow vs SageMaker vs Vertex) | hyring.com | Covered | none |
| 26 | L4 | MLOps maturity levels and moving a team up | datacamp.com | Covered | none |
| 27 | L4 | CI/CD/CT for many teams; a paved road | techinterview.org | Covered | none |
| 28 | L4 | Governance in regulated industries | nishchalnishant.gitbook.io | Covered | none |
| 29 | L4 | Cost of an ML platform | synthesised | Covered | none |
| 30 | L4 | GenAI apps in the same lifecycle: tracing and evaluation | techinterview.org | Covered | none |
| 31 | L5 | History: CRISP-DM to Michelangelo/TFX to MLflow; what next | synthesised (principal pattern) | Covered | none |
| 32 | L5 | How much MLOps to standardise; when is it over-investment | synthesised (principal pattern) | Partial | added Architecture Q&A (what to standardise) |
| 33 | L5 | LLMOps vs MLOps: does the lifecycle change | synthesised (principal pattern) | Covered | none |

Remaining known gaps: none identified at the bar used.

## p10-02-serving-monitoring-drift

Questions: 35 (35 in scope). Coverage before: 31/35 = 88.6%. After: 35/35 = 100.0%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Batch vs online vs streaming inference | educative.io | Covered | none |
| 2 | L1 | What is model drift; data drift vs concept drift | datacamp.com | Covered | none |
| 3 | L1 | What is training-serving skew | techinterview.org | Covered | none |
| 4 | L1 | What is A/B testing a model | educative.io | Covered | none |
| 5 | L2 | Canary vs blue-green vs shadow | techinterview.org | Covered | none |
| 6 | L2 | PSI and the KS test | techinterview.org | Covered | none |
| 7 | L2 | REST vs gRPC for inference | spawn08.github.io | Covered | none |
| 8 | L2 | Monitoring a model whose labels arrive weeks later | techinterview.org | Covered | none |
| 9 | L2 | What to monitor: system, data, model, business | hyring.com | Covered | none |
| 10 | L2 | Model servers: KServe, Triton, BentoML, Ray Serve | educative.io | Covered | none |
| 11 | L2 | Dynamic batching | educative.io | Covered | none |
| 12 | L2 | Retraining: scheduled vs triggered | techinterview.org | Covered | none |
| 13 | L3 | Drift detected: should you retrain? the process | techinterview.org | Covered | none |
| 14 | L3 | KL vs JS vs Wasserstein; choosing a drift metric | techinterview.org | Covered | none |
| 15 | L3 | Covariate vs label vs concept drift and their fixes | datacamp.com | Covered | none |
| 16 | L3 | Feedback loops | techinterview.org | Covered | none |
| 17 | L3 | Multi-armed bandits vs A/B tests | educative.io | Covered | none |
| 18 | L3 | p99 latency budget; feature lookup cost | skillselion.com | Covered | none |
| 19 | L3 | In-process vs model-server deployment | techinterview.org | Covered | none |
| 20 | L3 | Canary analysis and automatic rollback criteria | techinterview.org | Covered | none |
| 21 | L3 | How long must a canary or A/B test run | educative.io | Covered | none |
| 22 | L3 | Prediction logging design | techinterview.org | Covered | none |
| 23 | L3 | Alert fatigue in drift monitoring across many features | techinterview.org | Partial | added Architecture Q&A (noisy alerts, 120 models) |
| 24 | L3 | Interleaving for ranking | educative.io | Covered | none |
| 25 | L3 | Autoscaling, cold start, GPU vs CPU | skillselion.com | Covered | none |
| 26 | L3 | Caching predictions | skillselion.com | Missing | added §13.5 paragraph (prediction caching) |
| 27 | L3 | Fallbacks when the model server is down | techinterview.org | Covered | none |
| 28 | L4 | Monitoring platform for hundreds of models | techinterview.org | Covered | none |
| 29 | L4 | Fraud scoring under a tight latency budget | educative.io | Covered | none |
| 30 | L4 | Security of model endpoints (extraction, adversarial, PII in logs) | synthesised | Covered | none |
| 31 | L4 | Hybrid batch precompute plus online ranking | educative.io | Covered | none |
| 32 | L4 | Ownership: who gets paged for model quality | synthesised | Partial | added §13.5 paragraph (ownership and paging) + Q&A |
| 33 | L5 | Lessons from Zillow Offers and pandemic drift for automation strategy | synthesised (principal pattern) | Covered | none |
| 34 | L5 | History of drift research and serving standards (PMML to OIP) | synthesised (principal pattern) | Covered | none |
| 35 | L5 | When not to automate with ML; monitoring ROI | synthesised (principal pattern) | Partial | added Scenario Q&A (automated pricing, Zillow lessons) |

Remaining known gaps: none identified at the bar used.

## p10-03-ai-infrastructure-gpus

Questions: 37 (37 in scope). Coverage before: 32/37 = 86.5%. After: 36/37 = 97.3%.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Why GPUs rather than CPUs for ML | adaface.com | Covered | none |
| 2 | L1 | HBM and the GPU memory hierarchy | fusheng-ji.github.io | Covered | none |
| 3 | L1 | FP32 vs FP16 vs BF16 vs FP8 | fusheng-ji.github.io | Covered | none |
| 4 | L1 | How Kubernetes schedules GPUs (device plugin) | docs.nvidia.com | Covered | none |
| 5 | L1 | What is the KV cache | prachub.com | Covered | none |
| 6 | L2 | MIG vs time-slicing vs MPS | docs.nvidia.com | Covered | none |
| 7 | L2 | Prefill vs decode | prachub.com | Covered | none |
| 8 | L2 | Continuous batching | techinterview.org | Covered | none |
| 9 | L2 | PagedAttention | techinterview.org | Covered | none |
| 10 | L2 | Quantisation for inference (INT8/INT4, AWQ/GPTQ) | techinterview.org | Covered | none |
| 11 | L2 | Data vs tensor vs pipeline parallelism | adaface.com | Covered | none |
| 12 | L2 | NCCL and all-reduce | fusheng-ji.github.io | Covered | none |
| 13 | L2 | Why the GPU utilisation metric misleads | docs.nvidia.com | Covered | none |
| 14 | L2 | Taints/tolerations and node pools for GPUs | docs.nvidia.com | Covered | none |
| 15 | L3 | Size the KV cache: how many concurrent users fit on a 24 GB GPU | eitanturok.github.io (search snippet) | Covered | none |
| 16 | L3 | Why decode is memory-bandwidth-bound | techinterview.org | Covered | none |
| 17 | L3 | Speculative decoding | techinterview.org | Covered | none |
| 18 | L3 | Prefix caching | techinterview.org | Covered | none |
| 19 | L3 | Prefill/decode disaggregation | prachub.com | Partial | added §3.15 paragraph (disaggregation) |
| 20 | L3 | KV-cache offloading to CPU/SSD (LMCache) | linkedin (search snippet) | Missing | added §3.15 paragraph (KV offloading) + Scenario Q&A |
| 21 | L3 | FSDP/ZeRO and training memory | techinterview.org | Covered | none |
| 22 | L3 | Activation (gradient) checkpointing | techinterview.org | Covered | none |
| 23 | L3 | NCCL hangs; GPU failure mid-training | techinterview.org | Covered | none |
| 24 | L3 | Gang scheduling with Kueue/Volcano | docs.nvidia.com | Covered | none |
| 25 | L3 | Dynamic Resource Allocation | docs.nvidia.com | Covered | none |
| 26 | L3 | LLM serving out of memory / KV pressure: diagnosis | techinterview.org | Partial | added Scenario Q&A (KV pressure, preemption) |
| 27 | L3 | vLLM vs TensorRT-LLM vs SGLang vs TGI | techinterview.org | Covered | none |
| 28 | L3 | Multi-LoRA serving | techinterview.org | Covered | none |
| 29 | L3 | Latency metrics: TTFT and inter-token latency | techinterview.org | Covered | none |
| 30 | L4 | Self-host vs API break-even | adaface.com | Covered | none |
| 31 | L4 | Spot instances with checkpoint/resume for training | adaface.com | Covered | none |
| 32 | L4 | Internal LLM platform for many teams (quotas, fair share) | techinterview.org | Covered | none |
| 33 | L4 | Mixture-of-experts routing and expert parallelism | techinterview.org | Partial | none (left as a known gap, see below) |
| 34 | L4 | Autoscaling LLM servers on queue depth | techinterview.org | Covered | none |
| 35 | L5 | Training compute (6ND) and multi-year GPU planning | synthesised (principal pattern) | Covered | none |
| 36 | L5 | History: CUDA to Kubernetes GPUs to LLM engines; what changes next | synthesised (principal pattern) | Covered | none |
| 37 | L5 | Capacity strategy: reserved vs on-demand vs rent vs API | synthesised (principal pattern) | Partial | added Architecture Q&A (multi-year capacity strategy) |

Remaining known gaps: mixture-of-experts routing (load balancing, capacity factor, all-to-all cost) gets one bullet plus a table row in §3.20/§11.2; enough to name expert parallelism, not enough for a deep L4 MoE-serving answer. Candidate for a future §3.20 extension.

