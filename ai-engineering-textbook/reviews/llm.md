# Review: llm group (Part 8)

Reviewer scope: p8-01 to p8-08. Research: 8 web searches (WebFetch blocked by network allow-list for datacamp.com, interviewbit.com, techinterview.org; question themes taken from search-result summaries of those pages plus Glassdoor, Analytics Vidhya, PracHub, Educative, Exponent, hirist.tech, elastic.co, OWASP and provider docs). All questions paraphrased.

Coverage counts Covered = 1, Partial = 0.5, Missing = 0; out-of-scope questions are excluded from the denominator after review (they are covered by the named chapter).


**Totals:** 264 questions checked; in-scope coverage 91% → 100%.


## p8-01-llm-foundations

Questions: 35 · in scope: 35 · coverage before 91% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is a large language model? | datacamp.com | Covered | none |
| L1 | What is a token and why do models work on tokens instead of words? | interviewbit.com | Covered | none |
| L1 | What is a context window? | coursera.org | Covered | none |
| L1 | What does temperature do? | datacamp.com | Covered | none |
| L1 | What is an embedding? | interviewbit.com | Covered | none |
| L1 | What is a transformer, at a high level? | datacamp.com | Covered | none |
| L1 | What is the difference between a base model and an instruction-tuned/chat model? | analyticsvidhya.com | Covered | none |
| L2 | How does self-attention work (queries, keys, values)? | datacamp.com | Covered | none |
| L2 | Why does the transformer need positional encoding; what is RoPE? | techinterview.org | Covered | none |
| L2 | What is multi-head attention and why have several heads? | datacamp.com | Partial | added §3.12 multi-head paragraph (full derivation → p7-03) |
| L2 | Explain BPE / subword tokenization and its trade-offs. | interviewbit.com | Covered | none |
| L2 | Greedy vs beam search vs sampling: when do you use each? | github.com/devinterview-io | Covered | none |
| L2 | Explain top-k, top-p (nucleus) and min-p sampling. | datacamp.com | Covered | none |
| L2 | What is perplexity and what does it tell you? | datacamp.com | Covered | none |
| L2 | Encoder-only vs decoder-only vs encoder-decoder models (BERT vs GPT vs T5). | datacamp.com | Partial | added §3.12 encoder/decoder subsection + Q&A |
| L2 | What are pretraining, SFT and RLHF? | analyticsvidhya.com | Covered | none |
| L2 | What is a KV cache and why does it speed up generation? | techinterview.org | Covered | none |
| L3 | Why is prefill compute-bound and decode memory-bandwidth-bound? | techinterview.org | Covered | none |
| L3 | How do you size KV-cache memory for a given model and concurrency? | techinterview.org | Covered | none |
| L3 | What are MQA and GQA and why do they matter for serving? | techinterview.org | Covered | none |
| L3 | Why is temperature 0 not fully deterministic? | github.com/devinterview-io | Covered | none |
| L3 | Why do LLMs struggle with spelling, counting and arithmetic? | analyticsvidhya.com | Covered | none |
| L3 | What is the quadratic cost of attention and how do FlashAttention / sliding window address it? | datacamp.com | Covered | none |
| L3 | What is 'lost in the middle' and how should you place information in long prompts? | glassdoor | Covered | none |
| L3 | What is continuous batching and why does it raise throughput? | techinterview.org | Covered | none |
| L3 | DPO vs RLHF (PPO): what changes and why it became popular. | prachub.com | Covered | none |
| L3 | What is a mixture-of-experts model and what are its serving trade-offs? | datacamp.com | Covered | none |
| L3 | Why do non-English languages cost more tokens? | github.com/devinterview-io | Covered | none |
| L4 | Explain scaling laws and Chinchilla; how should they influence model choice? | datacamp.com | Covered | none |
| L4 | How do reasoning models / test-time compute change cost and latency planning? | docs.anthropic.com | Covered | none |
| L4 | Design token-budget governance for a multi-team platform. | glassdoor | Covered | none |
| L4 | How do you estimate latency (TTFT, tokens/sec) for a feature before building it? | techinterview.org | Covered | none |
| L5 | Trace the history from n-grams/RNNs to transformers to reasoning models: what was the key insight at each step? | datacamp.com | Covered | none |
| L5 | Are LLMs 'just next-token predictors'? What does that framing get right and wrong? | analyticsvidhya.com | Missing | added Q&A |
| L5 | How do you evaluate a new architecture claim (e.g. state-space models, longer context) for your org? | opinion/staff write-ups | Missing | added Q&A |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-02-prompting-structured-tools

Questions: 33 · in scope: 33 · coverage before 82% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is prompt engineering? | coursera.org | Covered | none |
| L1 | What is a system prompt vs a user message? | analyticsvidhya.com | Covered | none |
| L1 | What is zero-shot vs few-shot prompting? | goodspace.ai | Partial | added §3.3 zero-shot vs few-shot paragraph |
| L1 | What is chain-of-thought prompting? | goodspace.ai | Covered | none |
| L1 | What is function calling / tool use? | hirist.tech | Covered | none |
| L2 | How do you get reliable JSON out of a model? | startup.jobs | Covered | none |
| L2 | What makes a good few-shot example set (diversity, format vs label)? | goodspace.ai | Partial | added §3.3 paragraph |
| L2 | What is prompt chaining / decomposition and when is it better than one prompt? | datacamp.com | Covered | none |
| L2 | How does streaming over SSE work and why use it? | docs.anthropic.com | Covered | none |
| L2 | How do you version and test prompts? | datacamp.com | Covered | none |
| L2 | What is prompt caching and how is it priced? | docs.anthropic.com | Covered | none |
| L2 | When do you use the batch API? | docs.anthropic.com | Covered | none |
| L2 | What are role / persona prompts and do they help? | analyticsvidhya.com | Missing | added §3.3 role-prompt paragraph |
| L2 | How do you handle rate limits (429) and overloaded errors? | docs.anthropic.com | Covered | none |
| L3 | How does constrained decoding enforce a schema and what does it not guarantee? | prachub.com | Covered | none |
| L3 | How do you design tool schemas the model uses correctly? | hirist.tech | Covered | none |
| L3 | How do parallel tool calls work and how do you return errors to the model? | masaischool.com | Covered | none |
| L3 | Prompt injection: how does it differ from jailbreaking, and what can the prompt itself do? | owasp.org | Partial | added Q&A |
| L3 | Self-consistency, tree-of-thoughts, ReAct: what are they and are they worth it with modern models? | analyticsvidhya.com | Missing | added §3.4 paragraph |
| L3 | Extended thinking vs asking for CoT in the output: differences and cost. | docs.anthropic.com | Covered | none |
| L3 | Why do some newer APIs reject temperature/top_p, and how do you control variability then? | docs.anthropic.com | Partial | added Q&A |
| L3 | How do you implement backoff with jitter and retry-after? | docs.anthropic.com | Covered | none |
| L3 | Why do ordering of fields in a schema matter (evidence before verdict)? | prachub.com | Covered | none |
| L3 | What causes prompts to break after a model upgrade and how do you manage it? | datacamp.com | Covered | none |
| L3 | How do you count and budget tokens accurately? | docs.anthropic.com | Covered | none |
| L4 | Choose between Spring AI, LangChain4j, raw SDK. | glassdoor | Covered | none |
| L4 | Design a resilient LLM client (timeouts, circuit breaker, bulkhead, fallback model). | glassdoor | Covered | none |
| L4 | How do you govern prompts as code across many teams (registry, review, eval gates)? | datacamp.com | Covered | none |
| L4 | Capacity planning with Little's law for LLM calls. | techinterview.org | Covered | none |
| L4 | How do you prevent a batch workload from starving interactive traffic? | glassdoor | Covered | none |
| L5 | Will prompt engineering disappear as models improve? What is durable? | datacamp.com | Missing | added Q&A |
| L5 | How did the interface evolve from completions to messages to tools to structured outputs, and what comes next? | opinion | Covered | none |
| L5 | Prompting vs programmatic optimisation (DSPy-style): when to invest? | github.com | Missing | added Q&A |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-03-models-finetuning-quantization

Questions: 33 · in scope: 31 · coverage before 90% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is fine-tuning? | analyticsvidhya.com | Covered | none |
| L1 | Open-weight vs closed models? | interviewbit.com | Covered | none |
| L1 | What is quantization? | interviewbit.com | Covered | none |
| L1 | What is a model card? | github.com | Covered | none |
| L1 | What is transfer learning in LLMs? | coursera.org | Covered | none |
| L2 | What is LoRA and how does it work? | educative.io | Covered | none |
| L2 | What is QLoRA? | prachub.com | Covered | none |
| L2 | PEFT methods: LoRA vs adapters vs prefix/prompt tuning. | interviewbit.com | Covered | none |
| L2 | When should you fine-tune vs use RAG vs prompt? | nishchalnishant.gitbook.io | Covered | none |
| L2 | What is distillation? | dev.to | Covered | none |
| L2 | Compare GPTQ, AWQ, GGUF. | prachub.com | Covered | none |
| L2 | What licence issues matter with open models? | interviewbit.com | Covered | none |
| L2 | How do you prepare a fine-tuning dataset? | analyticsvidhya.com | Covered | none |
| L2 | What are rank and alpha in LoRA? | brendanjameslynskey (NVIDIA prep) | Covered | none |
| L3 | What is catastrophic forgetting and how do you mitigate it? | prachub.com | Partial | added Q&A |
| L3 | Training memory full vs LoRA vs QLoRA. | brendanjameslynskey | Covered | none |
| L3 | How does NF4 / block-wise quantization work? | prachub.com | Covered | none |
| L3 | Why does quantization hurt some tasks (JSON, math) more? | techinterview.org | Covered | none |
| L3 | FP8/INT8 vs 4-bit: accuracy/speed trade-offs and KV cache quantization. | techinterview.org | Covered | none |
| L3 | How does vLLM PagedAttention improve serving? | techinterview.org | Covered | none |
| L3 | How do you evaluate a fine-tuned model vs the base? | analyticsvidhya.com | Covered | none |
| L3 | Overfitting in fine-tuning: signs and fixes (epochs, LR, eval loss). | analyticsvidhya.com | Partial | added Q&A |
| L3 | DPO for preference tuning: data and objective. | prachub.com | Covered | none |
| L3 | Multi-LoRA serving: many adapters on one base. | prachub.com | Covered | none |
| L3 | Speculative decoding as a serving speedup. | techinterview.org | Missing | out of scope → p8-05 (§4.9, §6.7) |
| L4 | Self-hosting vs API break-even. | glassdoor | Covered | none |
| L4 | Design multi-tenant customisation. | glassdoor | Covered | none |
| L4 | Model registry, governance and safe rollout of new model versions. | datacamp.com | Covered | none |
| L4 | How do you pick a model for a new feature (eval-led selection)? | glassdoor | Covered | none |
| L4 | Model routing across sizes for cost. | datacamp.com | Partial | out of scope → p8-05 (§5.4 routing/cascades) |
| L5 | Will fine-tuning matter as base models improve? Strategy for build vs buy. | opinion | Missing | added Q&A |
| L5 | Data-centric strategy: synthetic data and distillation from frontier models — risks (ToS, model collapse). | prachub.com | Missing | added §12 mistake + Q&A |
| L5 | How do you plan a multi-year model portfolio with deprecations and vendor lock-in? | opinion | Covered | none |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-04-rag-retrieval

Questions: 34 · in scope: 33 · coverage before 94% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is RAG and why use it? | datacamp.com | Covered | none |
| L1 | What is a vector database? | datacamp.com | Covered | none |
| L1 | What is an embedding and cosine similarity? | datacamp.com | Covered | none |
| L1 | What is chunking? | glassdoor | Covered | none |
| L1 | What is semantic search vs keyword search? | analyticsvidhya.com | Covered | none |
| L2 | How do you choose chunk size and overlap? | datacamp.com | Covered | none |
| L2 | How do you chunk a PDF (tables, layout)? | glassdoor | Covered | none |
| L2 | What is hybrid search and RRF? | datacamp.com | Covered | none |
| L2 | What is a reranker / cross-encoder? | datacamp.com | Covered | none |
| L2 | How do you choose an embedding model (MTEB, dimension, domain)? | analyticsvidhya.com | Covered | none |
| L2 | What are HNSW and IVF? | datacamp.com | Covered | none |
| L2 | What are query rewriting, HyDE, multi-query? | datacamp.com | Covered | none |
| L2 | How do you evaluate retrieval (recall@k, MRR, nDCG)? | datacamp.com | Covered | none |
| L2 | Naive vs advanced vs modular vs agentic RAG. | analyticsvidhya.com | Partial | added Q&A |
| L3 | How do you debug irrelevant retrieval results? | datacamp.com | Covered | none |
| L3 | How do you handle questions the KB cannot answer? | theinterviewguys.com | Partial | added §12 mistake + Q&A |
| L3 | Faithfulness/groundedness: how do you measure it (RAGAS etc.)? | analyticsvidhya.com | Covered | none |
| L3 | Metadata filtering and pre- vs post-filter pitfalls with ANN. | datacamp.com | Covered | none |
| L3 | Document-level permissions in RAG. | glassdoor | Covered | none |
| L3 | How do you keep the index fresh (incremental updates, deletes)? | educative.io | Covered | none |
| L3 | Embedding model upgrades: why you must re-embed everything. | educative.io | Partial | added Q&A (blue/green re-embedding) |
| L3 | Contextual retrieval / parent-child / small-to-big. | docs.anthropic.com | Covered | none |
| L3 | Long context vs RAG. | datacamp.com | Covered | none |
| L3 | GraphRAG: when does it help? | analyticsvidhya.com | Covered | none |
| L3 | Multi-hop questions in RAG. | analyticsvidhya.com | Covered | none |
| L3 | Product quantization and memory footprint of vectors. | datacamp.com | Covered | none |
| L4 | pgvector vs dedicated vector DB. | glassdoor | Covered | none |
| L4 | Multi-tenant RAG for thousands of tenants. | glassdoor | Covered | none |
| L4 | Recall vs latency vs cost trade-offs. | educative.io | Covered | none |
| L4 | Caching in RAG (embedding cache, result cache). | educative.io | Covered | none |
| L4 | Data poisoning / indirect injection via documents. | owasp.org | Partial | out of scope → p11-05 |
| L5 | Will long context windows kill RAG? Strategic view. | datacamp.com | Partial | added Q&A |
| L5 | History: from inverted indexes/DrQA to RAG to agentic retrieval — what's durable? | opinion | Covered | none |
| L5 | Build vs buy a retrieval platform for the whole org. | opinion | Covered | none |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-05-llm-reliability-operations

Questions: 33 · in scope: 32 · coverage before 97% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is a hallucination? | interviewbit.com | Covered | none |
| L1 | What are guardrails? | prachub.com | Covered | none |
| L1 | What is LLM-as-a-judge? | datacamp.com | Covered | none |
| L1 | What metrics do you monitor for an LLM app? | luzbetak.github.io | Covered | none |
| L2 | Types of hallucination (intrinsic/extrinsic, factuality vs faithfulness). | analyticsvidhya.com | Covered | none |
| L2 | How do you reduce hallucinations? | glassdoor | Covered | none |
| L2 | Input vs output guardrails. | prachub.com | Covered | none |
| L2 | PII detection and redaction. | prachub.com | Covered | none |
| L2 | Offline vs online evaluation. | daily.dev | Covered | none |
| L2 | What should be in an LLM trace? | gopenai.com | Covered | none |
| L2 | What is semantic caching? | datacamp.com | Covered | none |
| L2 | Reference-based metrics (BLEU/ROUGE/BERTScore) and their limits. | datacamp.com | Covered | none |
| L2 | Model routing and cascades. | datacamp.com | Covered | none |
| L3 | LLM-as-judge biases and mitigations. | datacamp.com | Covered | none |
| L3 | How many eval cases do you need? | prachub.com | Covered | none |
| L3 | Regression evaluation in CI. | daily.dev | Covered | none |
| L3 | Calibrating a judge vs humans (kappa). | prachub.com | Covered | none |
| L3 | pass@k vs pass^k. | techinterview.org | Covered | none |
| L3 | Speculative decoding. | techinterview.org | Covered | none |
| L3 | OpenTelemetry GenAI conventions. | gopenai.com | Covered | none |
| L3 | Jailbreak detection and content safety classifiers (Llama Guard). | prachub.com | Covered | none |
| L3 | Detecting drift in production (input drift, quality drift). | prepfully.com | Partial | added §13.5 drift bullet + Q&A |
| L3 | Handling provider outages: fallback models and multi-provider. | glassdoor | Partial | added Q&A |
| L3 | Detecting hallucination at runtime (citation check, self-consistency, NLI). | techinterview.org | Covered | none |
| L4 | Design a guardrail layer for a banking assistant. | glassdoor | Covered | none |
| L4 | Set up evaluation for a new feature from scratch. | daily.dev | Covered | none |
| L4 | Cut LLM bill in half. | glassdoor | Covered | none |
| L4 | A/B testing LLM features: metrics and pitfalls. | daily.dev | Covered | none |
| L4 | Risk tiering: depth of evaluation proportional to harm. | prachub.com | Covered | none |
| L4 | Human review workflows and feedback loops. | daily.dev | Covered | none |
| L5 | Accountability: legal cases (Air Canada) and what they imply for product strategy. | opinion | Covered | none |
| L5 | Can hallucination be eliminated? First-principles answer. | analyticsvidhya.com | Covered | none |
| L5 | Regulation (EU AI Act) and its impact on LLM operations. | opinion | Missing | out of scope → p10-01 (AI Act) |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-06-agents-mcp-security

Questions: 33 · in scope: 33 · coverage before 91% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is an AI agent? | masaischool.com | Covered | none |
| L1 | What is MCP? | hirist.tech | Covered | none |
| L1 | What is prompt injection? | owasp.org | Covered | none |
| L1 | What is tool calling? | hirist.tech | Covered | none |
| L2 | Explain ReAct. | masaischool.com | Covered | none |
| L2 | Agent memory: short vs long term. | glassdoor | Covered | none |
| L2 | Workflow vs agent. | docs.anthropic.com | Covered | none |
| L2 | MCP primitives: tools, resources, prompts, sampling. | hirist.tech | Covered | none |
| L2 | MCP vs function calling. | hirist.tech | Partial | added Q&A |
| L2 | MCP transports stdio vs Streamable HTTP. | hirist.tech | Covered | none |
| L2 | Planning strategies (plan-and-execute). | masaischool.com | Covered | none |
| L2 | Multi-agent patterns (orchestrator-worker, handoffs). | masaischool.com | Covered | none |
| L2 | Agent frameworks (LangGraph, Agent SDK, Spring AI). | secondtalent.com | Covered | none |
| L3 | Write a bounded agent loop. | masaischool.com | Covered | none |
| L3 | Direct vs indirect prompt injection. | owasp.org | Missing | added §3.16 paragraph |
| L3 | Tool poisoning and rug pulls in MCP. | elastic.co | Covered | none |
| L3 | Lethal trifecta. | simonwillison.net | Covered | none |
| L3 | MCP authorization (OAuth 2.1, resource indicators, token passthrough). | hirist.tech | Covered | none |
| L3 | Confused deputy problem. | hirist.tech | Covered | none |
| L3 | Loop detection, budgets. | dev.to | Covered | none |
| L3 | Context growth and compaction. | dev.to | Covered | none |
| L3 | How do you evaluate agents (trajectory vs outcome)? | dev.to | Covered | none |
| L3 | Human-in-the-loop approvals. | secondtalent.com | Covered | none |
| L3 | Sandboxing code-executing agents. | elastic.co | Covered | none |
| L3 | OWASP LLM Top 10 categories (excessive agency etc.). | owasp.org | Covered | none |
| L4 | Design an MCP server for an order system. | hirist.tech | Covered | none |
| L4 | Durable long-running agents. | glassdoor | Covered | none |
| L4 | Single vs multi-agent evaluation. | dev.to | Covered | none |
| L4 | Enterprise MCP governance (registry, allowlists, gateway). | elastic.co | Partial | added Q&A |
| L4 | Observability for agents. | dev.to | Covered | none |
| L5 | Agent autonomy strategy: how much to grant over time. | opinion | Covered | none |
| L5 | History: from expert systems to MCP — is MCP the 'USB-C/LSP' and will it last? | opinion | Covered | none |
| L5 | Why prompt injection is unsolved and what architecture (CaMeL, dual-LLM) addresses it. | opinion | Missing | added Q&A |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-07-projects-knowledge-support-search

Questions: 31 · in scope: 31 · coverage before 89% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L2 | Design a document Q&A system with citations. | glassdoor | Covered | none |
| L2 | How do you ingest heterogeneous documents (PDF, HTML, Confluence)? | glassdoor | Covered | none |
| L2 | How do you implement conversational memory for a RAG assistant? | glassdoor | Covered | none |
| L2 | Query rewriting for follow-up questions. | datacamp.com | Covered | none |
| L2 | Streaming answers to the UI. | datacamp.com | Covered | none |
| L2 | How do you ensure answers are relevant before returning them? | glassdoor | Covered | none |
| L3 | ACL-aware retrieval that never leaks documents. | glassdoor | Covered | none |
| L3 | Autonomy boundary for a support bot (refund limits). | tryexponent.com | Covered | none |
| L3 | When to escalate to a human agent. | tryexponent.com | Covered | none |
| L3 | Evaluate a RAG system before users. | datacamp.com | Covered | none |
| L3 | Ranking metrics for search (nDCG, MRR, CTR). | datacamp.com | Covered | none |
| L3 | Latency budget for AI search. | educative.io | Covered | none |
| L3 | Why the answer panel is asynchronous. | educative.io | Covered | none |
| L3 | Handling deletes and right-to-be-forgotten in the index. | educative.io | Covered | none |
| L3 | Testing with Testcontainers and LLM evals. | glassdoor | Covered | none |
| L3 | Prompt injection via tickets/emails in support. | owasp.org | Covered | none |
| L3 | Dedup and near-duplicate documents. | educative.io | Missing | added §12 mistake |
| L3 | Capacity/cost estimation for ingestion and queries. | tryexponent.com | Covered | none |
| L3 | CSAT drop despite resolution rate. | glassdoor | Covered | none |
| L3 | Multi-language support. | glassdoor | Covered | none |
| L4 | Shared retrieval core for multiple products. | educative.io | Covered | none |
| L4 | Deployment: blue/green for index and model changes. | educative.io | Covered | none |
| L4 | Observability for RAG products. | gopenai.com | Covered | none |
| L4 | Data residency and tenant isolation. | glassdoor | Covered | none |
| L4 | Klarna-style support automation: what metrics matter and what went wrong. | opinion | Covered | none |
| L4 | Build vs buy (Glean, vendor search) decision. | opinion | Missing | added Q&A |
| L4 | Present a project in an interview (STAR, metrics). | glassdoor | Covered | none |
| L4 | Design a healthcare/regulated chatbot: intent detection before LLM. | glassdoor | Covered | none |
| L5 | How do you sequence a multi-year roadmap from search to assistant to agent? | opinion | Missing | added Q&A |
| L5 | Measuring business value / ROI of an AI assistant. | opinion | Partial | added Q&A |
| L5 | History: enterprise search appliances to grounded assistants — lessons. | opinion | Covered | none |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## p8-08-projects-agents-java-integration

Questions: 32 · in scope: 31 · coverage before 94% → after 100%

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L2 | How do you call an LLM from Spring Boot (Spring AI ChatClient)? | glassdoor | Covered | none |
| L2 | How do you expose a service method as a tool in Spring AI? | docs.spring.io | Covered | none |
| L2 | gRPC vs REST between Java and Python AI service. | glassdoor | Covered | none |
| L2 | How do you stream LLM responses from Spring (Flux/SSE)? | glassdoor | Covered | none |
| L2 | How do you test a Spring Boot + LLM app (mocks, evals)? | glassdoor | Covered | none |
| L2 | How does a coding assistant index a repository? | github.blog | Covered | none |
| L3 | Context assembly for code completion. | github.blog | Covered | none |
| L3 | Edit-test loop and sandboxing for coding agents. | swebench.com | Covered | none |
| L3 | Idempotency of agent side effects after a crash. | glassdoor | Covered | none |
| L3 | Budgets and quadratic token cost. | dev.to | Covered | none |
| L3 | Approval API design for human-in-the-loop. | secondtalent.com | Covered | none |
| L3 | Dynamic batching in a Python model server. | techinterview.org | Covered | none |
| L3 | Deadlines and fallbacks in the Java client. | glassdoor | Covered | none |
| L3 | GPU utilisation high but latency bad. | glassdoor | Covered | none |
| L3 | Virtual threads vs WebFlux for LLM calls. | glassdoor | Covered | none |
| L3 | Structured output to Java records (entity mapping). | docs.spring.io | Partial | out of scope → p8-02 (§7.6 entity mapping) |
| L3 | Spring AI advisors (memory, RAG, logging). | docs.spring.io | Covered | none |
| L3 | Secure MCP in enterprise. | elastic.co | Covered | none |
| L3 | PR passed tests but broke prod. | swebench.com | Covered | none |
| L3 | Observability (Micrometer, tracing) for Spring AI. | docs.spring.io | Covered | none |
| L3 | Async via Kafka for long-running AI jobs. | glassdoor | Covered | none |
| L3 | Model configuration and switching providers in Spring AI. | docs.spring.io | Covered | none |
| L4 | Workflow vs agent decision. | docs.anthropic.com | Covered | none |
| L4 | Durable run state for agents. | glassdoor | Covered | none |
| L4 | Contract between Java and Python (protobuf versioning). | glassdoor | Covered | none |
| L4 | Autoscaling GPU services (queue depth metrics, KEDA). | techinterview.org | Covered | none |
| L4 | Evaluating a coding assistant (SWE-bench, acceptance rate). | swebench.com | Partial | added Q&A |
| L4 | Code review bot at scale (Uber uReview). | uber.com | Covered | none |
| L4 | Convince a sceptical team. | glassdoor | Covered | none |
| L5 | Java's place in the AI stack: should a Java shop build AI services in Java or Python? | opinion | Partial | added Q&A |
| L5 | Platform strategy: central AI gateway vs each team integrating directly. | opinion | Covered | none |
| L5 | How will coding agents change the engineering org over 3-5 years? | opinion | Missing | added Q&A |

Remaining known gaps: none in scope; out-of-scope items are listed with their owning chapter.

## Edits summary

- 24 new §15 Q&As with full model answers (p8-01: 3, p8-02: 3, p8-03: 3, p8-04: 4, p8-05: 2, p8-06: 3, p8-07: 3, p8-08: 3).
- 8 body edits: p8-01 §3.12 (encoder/decoder families, multi-head); p8-02 §3.3 (zero-shot vs few-shot, role prompts) and §3.4 (self-consistency, tree-of-thoughts); p8-03 §12 (synthetic data / model collapse); p8-04 §12 (no abstention path); p8-05 §13.5 (drift monitoring); p8-06 §3.16 (direct vs indirect injection); p8-07 §12 (near-duplicate indexing).
- All 8 chapters pass `python3 tools/build.py`.
- Caveat: "Covered" status was judged by keyword grep plus reading the matching regions, not full reads of every chapter.
