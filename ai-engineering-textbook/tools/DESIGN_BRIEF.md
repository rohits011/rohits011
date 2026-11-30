# Per-chapter visual design pass (Layer B)

Act as a world-class editorial designer, information architect and data-visualisation specialist. The book-wide design system is already in place: typography, palette, chapter openers, staged section headings, callout cards, tables, the Mermaid theme, and print styles.

Your job is the per-chapter layer. Make every chapter in your assignment visually excellent and easy to understand **without changing its meaning or removing content**.

## Read first

- `AUTHORING.md`: components, escaping, and truth labels.
- `assets/css/book.css`, the section titled "EDITORIAL DESIGN SYSTEM v2". This is the design system you work within.
- One finished example: open `chapters/p2-07-kafka-event-driven.html` and look at how its figures are built.

## What to do in each chapter

### 1. Audit every diagram (Mermaid)

Fix logic, clarity and layout. Upgrade each diagram to the strongest form for what it explains:

- **Multi-actor processes** (request flows, sagas, OAuth, incident response) → sequence diagrams with clear participant names, or **swimlane** flowcharts. A swimlane is a `flowchart LR` with one `subgraph` per actor, laid out as lanes.
- **Systems** → architecture flowcharts with `subgraph` boundaries for tiers, trust zones and regions.
- **Choices** → decision trees using diamond nodes (`{Question?}`) with labelled yes/no edges.
- **Lifecycles** → `stateDiagram-v2`.
- **History** → `timeline`.
- **Data models** → `erDiagram`.

Colour-code the stages in flowcharts with `classDef` and the book palette. Use these classes consistently across all chapters:

```
classDef client fill:#e8eef8,stroke:#2b5ba8,color:#0f1c2e
classDef service fill:#e3f1f2,stroke:#0e7c86,color:#0f1c2e
classDef data fill:#fbf0dc,stroke:#a9690e,color:#0f1c2e
classDef infra fill:#eeebf7,stroke:#5b4a9e,color:#0f1c2e
classDef risk fill:#f8e6e3,stroke:#b03a32,color:#0f1c2e
classDef decision fill:#ffffff,stroke:#0f1c2e,color:#0f1c2e
```

Rules for every diagram:
- Arrows must connect the correct stages. Label any edge whose meaning isn't obvious.
- No orphan nodes and no crossing spaghetti. Split an overloaded diagram into two.
- Keep labels short: at most about 6 words per node. Put detail in the caption and the explanation paragraph.
- Use `flowchart LR` for pipelines and `flowchart TB` for hierarchies.
- Every diagram stays inside `<figure class="diagram">`, with a `<figcaption>` that starts "Figure N.M — …" and an explanatory paragraph after it.

### 2. Add missing visuals, where text alone is hard to follow

- **Timeline:** for history sections (§2) that list dates or eras.
- **Comparison graphic or table:** for "X vs Y" explanations that are currently only prose.
- **Decision tree:** for "when to use which" guidance (§11 trade-offs).
- **Architecture diagram:** for any system described only in words.
- **Step-by-step visual:** for multi-step algorithms or flows.

Every visual must earn its place. Never add decorative images.

### 3. Charts from real data only

When a table or a paragraph contains real numeric data that is better seen as a chart, add a chart next to it, using **only those exact values**. Keep the table too, unless the chart fully replaces it.

- Use Mermaid `xychart-beta` for bar and line charts, and `pie` for parts of a whole.
- Label the axes, include the units, and keep the original numbers.
- **Never invent, round misleadingly, or extrapolate data.** If the numbers are labelled Illustrative in the source, carry that label into the caption.

### 4. Break up walls of text

If a run of 4 or more consecutive plain paragraphs has no visual, table, list or callout, restructure it in one of these ways:

- Pull the key point into a `<div class="callout insight">`.
- Turn an enumeration into a list or a comparison table.
- Add a diagram.

Keep every sentence's meaning. Moving and reformatting text is fine; deleting substance is not.

### 5. Tables

- Make sure every table is inside `<div class="table-wrap">`.
- Put the key comparison column first.
- Use `<strong>` on the cell that holds the recommended choice or the key value. It renders highlighted.

### 6. Quality control (mandatory)

- Check every chart value against the source text or table.
- Re-read every flowchart for logical correctness and correct arrow directions.
- Mermaid syntax rules:
  - no `;` or `#` inside sequence-diagram messages or notes;
  - no participant or node IDs that are Mermaid keywords (`end`, `opt`, `loop`, `alt`, `Off`, `graph`, `style`, `class`);
  - quote any label that contains punctuation: `A["Label (detail)"]`;
  - HTML-escape `<`, `>` and `&`.
- Run `python3 tools/build.py chapters/<file>.html` and fix every error.
- Render-check your chapters (the server may already be running):
  ```
  cd /home/user/rohits011/ai-engineering-textbook && (curl -s -o /dev/null localhost:8765 || (nohup python3 -m http.server 8765 >/dev/null 2>&1 &))
  node /tmp/claude-0/-home-user-rohits011/154aedb6-2577-5bc8-beb2-b5c96324087a/scratchpad/check_all.js <chapter-id-prefix> ...
  ```
  This reports Mermaid render failures. Fix every one until it says "0 with problems".

## Rules

- **Content preservation is mandatory.** Do not remove information, change meaning, invent facts or simplify technical detail. Keep citations and truth labels.
- **Edit only the chapter files in your assignment.** Use the Edit tool with exact anchors. Do not touch `assets/`, `toc.js`, `AUTHORING.md`, other chapters, or git.
- **Budget:** no web research is needed. Work from the chapter text.
- **Final message (5 lines max):** for each chapter, the number of diagrams upgraded, new visuals added, charts added and walls of text restructured, plus the render-check result.
