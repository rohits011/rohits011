# Content review brief (coverage audit against real interview questions)

You are a reviewer for the interactive textbook in this folder (`/home/user/rohits011/ai-engineering-textbook/`). The reader is a backend engineer with 5 years of Java/Spring Boot experience who wants to reach senior, staff and principal level. Your job: prove the chapters assigned to you answer the questions real interviewers ask, at every level, and fix them where they don't.

## Step 1: Collect real questions (research)

Use WebSearch (ToolSearch "select:WebSearch") and, where it helps, the web-fetch agent. Gather questions actually asked for your topics from interview-prep and technical sites:
- GeeksforGeeks, InterviewBit, LeetCode Discuss and problem lists, Glassdoor
- System-design repos such as donnemartin/system-design-primer, company engineering blogs, Stack Overflow
- Official docs FAQs, and "staff/principal engineer interview" write-ups

Budget: at most 15 searches and 10 page fetches across your whole assignment. Prefer list-style pages that give many questions per fetch.

For each chapter build a question bank of **30–40 questions** spread across five levels:

| Level | Typical experience | Question style |
|---|---|---|
| L1 Beginner | 0–2 yrs | definitions, "what is X" |
| L2 Mid | 2–5 yrs | how it works, when to use it |
| L3 Senior | 5–10 yrs | internals, trade-offs, failure modes, debugging |
| L4 Staff | 10–15 yrs | cross-system design, migration, org-level trade-offs |
| L5 Principal / Distinguished | 15–40 yrs | strategy, first principles, history of the field, evaluating new paradigms, multi-year evolution |

Rules for the bank:
- Paraphrase every question in your own words. Never copy answers or long passages from any site.
- Record the source domain for each question (e.g. `geeksforgeeks.org`, `glassdoor`).

## Step 2: Check coverage

For each question, decide whether the chapter answers it:
- **Covered**: the chapter answers it fully.
- **Partial**: it is mentioned but not explained enough to answer it in an interview.
- **Missing**: it is not there.

Use `grep -n -i` on the chapter file, then read only the matching regions. Do not read whole chapters end to end, because they are very long.

The bar for "covered": a reader who studied only this chapter could give a strong interview answer at that level.

## Step 3: Fix the gaps (edit the chapters)

For every **Partial** or **Missing** question that is in scope for the chapter, improve the chapter. Some questions belong to another chapter's topic; for those, note the right chapter in the report and don't add them.

How to fix:
- **Where:** add or extend explanation in the right section. Concepts go in §3 fundamentals or §4 internals. Failure modes go in §12 mistakes. Production concerns go in §13.
- **Quality:** premium-textbook prose, original words. Use intuition first, then detail. Include code or a diagram where it genuinely helps.
- **Interview section:** for important L3–L5 questions, also add an entry to §15 with a complete, written-out model answer:
  `<details class="qa"><summary><span class="qa-kind">…</span> question</summary><div>answer</div></details>`
  `qa-kind` is one of Conceptual, Architecture, Coding, Scenario, Behavioral.
- **Format:** follow `AUTHORING.md` exactly: HTML-escape `<`, `>`, `&` in code and Mermaid, use the truth labels, and add no inline styles.
- **Accuracy:** never invent facts, statistics or URLs. Tag anything you cannot verify as `Illustrative`, `Opinion` or `Version-sensitive`.
- **Editing:** use the Edit tool with exact anchors (e.g. insert before a section's closing `</section>`, or after a specific heading). Never rewrite a whole file.
- **Validate:** after editing a chapter, run `python3 tools/build.py chapters/<file>.html` and fix any errors.

Do not touch `toc.js`, assets, `AUTHORING.md`, files outside your assignment, or git.

## Step 4: Report

Write `reviews/<your-group-name>.md` (create the `reviews/` folder if missing). For each chapter include:
- the question bank as a table: level, question (paraphrased), source domain, status before (Covered/Partial/Missing), action taken (none / added §x.y / added Q&A / out of scope → chapter id);
- a coverage percentage before and after;
- remaining known gaps, if any.

Final message back (5 lines max): chapters reviewed, number of questions checked, coverage before → after, and the number of edits made.
