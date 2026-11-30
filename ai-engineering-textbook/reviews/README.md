# Content review: interview-question coverage audit

**Date:** November 2026
**Method:** `tools/REVIEW_BRIEF.md`

Nine reviewers each built a bank of real interview questions for their chapters. The banks cover five levels:

- **L1 Beginner:** 0–2 years
- **L2 Mid:** 2–5 years
- **L3 Senior:** 5–10 years
- **L4 Staff:** 10–15 years
- **L5 Principal / Distinguished:** 15–40 years

Each reviewer checked whether the book answers every question well enough for a strong interview answer at that level. Wherever it didn't, the reviewer fixed the chapter by adding teaching sections, "common mistakes" entries, and interview Q&As with full model answers.

## Results

| Group | Chapters | Questions (in scope) | Coverage before | Coverage after | Edits | Report |
|---|---|---|---|---|---|---|
| System design A | p2-01 to p2-06 | 201 (189) | 83% | 100% | 18 blocks (10 sections, 23 Q&As) | [system-design-a.md](system-design-a.md) |
| System design B | p2-07 to p2-12 | 214 (210) | 87% | 100% | 38 (12 sections, 25 Q&As) | [system-design-b.md](system-design-b.md) |
| DSA | p3-01 to p3-08 | 281 | 90% | 100% | 25 (21 exercises, 2 sections, 2 Q&As) | [dsa.md](dsa.md) |
| Python & Go | p4-01 to p5-04 | 256 (251) | 82% | 99.6% | 19 blocks (11 sections, 16 Q&As) | [python-go.md](python-go.md) |
| ML & deep learning | p6-01 to p7-04 | 278 (274) | 76% | 100% | 68 (21 sections, 14 mistakes, 33 Q&As) | [ml-dl.md](ml-dl.md) |
| LLM engineering | p8-01 to p8-08 | 264 | 91% | 100% | 32 (8 sections, 24 Q&As) | [llm.md](llm.md) |
| Data & MLOps | p9-01 to p10-03 | 243 (242) | 86% | 99.6% | 29 (11 sections, 18 Q&As) | [data-mlops.md](data-mlops.md) |
| Security & cloud-native | p11-01 to p12-06 | 361 | 93% | ~100% | 20 blocks across 10 chapters | [security-cloud.md](security-cloud.md) |
| Career & capstones | p1-01 to p1-03, p13-01 to p13-06, roadmap | 275 (270) | 79% | 99% | 25 blocks (38 Q&As, 12 sections) | [career-capstones.md](career-capstones.md) |
| **Total** | **72 chapters + roadmap** | **~2,370** | **~85%** | **~99.8%** | **~270 edit blocks** | |

## Known remaining gaps

These were left on purpose, or are only partly covered:

- **Object detection and image segmentation.** No chapter covers them. They are outside the scope of a backend/AI-engineering book.
- **Memory-safe languages as a security strategy** (principal level, p11-03). Not added; it fits poorly in a Java/Spring-centred chapter.
- **Small DSA topics:** Fenwick and segment trees, digit DP, and the "merge triplets" greedy problem (p3-x).
- **Mixture-of-experts routing in depth** (p10-03).
- **Migrating a large synchronous Python codebase to asyncio, step by step** (p4-01). Partly covered.
- **Personal behavioural answers** such as "tell me about yourself" and mentoring stories (p1-03), and how team structure changes as agents take on more work (p1-01). The book gives frameworks; the strongest answers come from the reader's own experience.

## Limitations of this review

- **Questions came from search results, not full pages.** The session's network policy blocked direct page fetches from GeeksforGeeks, InterviewBit, LeetCode, NeetCode, DataCamp, Prepfully and similar sites. Question banks therefore come from search-result summaries, published lists (Blind 75 / NeetCode 150, system-design-primer), official FAQs and staff/principal interview write-ups. Every question is paraphrased, and its source domain is recorded.
- **Some principal-level questions are synthesised.** Where no public L5 question existed, reviewers wrote principal-style questions themselves. These are marked "synthesised" in the reports.
- **Coverage was judged by targeted reading.** Reviewers searched each chapter and read the matching passages; they did not read every chapter end to end.
- **New code was checked before insertion:**
  - New Java solutions were compiled on JDK 21 and tested.
  - New Python and Go examples were run; Go was also checked with `go vet`, and with `-race` where it applies.
  - New SQL examples were run in DuckDB.
