# 6. UI/UX Design & Wireframes

## 1. Design system

| Token group | Decision |
|-------------|----------|
| Typography | Inter (UI) at 14 px base, 1.5 line-height; scale 12/14/16/20/24/32; tabular numerals for scores; JetBrains Mono for diffs |
| Colour | Neutral zinc scale for surfaces and text. One accent (indigo-600 light / indigo-400 dark). Semantic colours: green = demonstrated, amber = partial, red = not demonstrated, slate = unverified. Status is never conveyed by colour alone: icon + label are always present |
| Themes | Light/dark/system via CSS custom properties on `:root[data-theme]`; Material 3 theme generated from the same tokens |
| Density | 8 px grid; compact tables (36 px rows); max content width 1280 px |
| Motion | 150 ms ease-out for hover/expand; `prefers-reduced-motion` disables all transitions |
| Elevation | Borders (1 px) rather than shadows; cards only where content is a discrete object |
| States | Skeletons for first load; inline progress for jobs (step list with ✓); empty states with one primary action |
| Accessibility | Focus rings 2 px accent; every chart has a "View as table" toggle; forms use visible labels + error summaries |

## 2. App shell

```
┌──────────────────────────────────────────────────────────────────────────────┐
│ ◆ CareerForge        ⌘K Search / jump to…                     ◐  ⓘ  (RS) ▾ │
├───────────────┬──────────────────────────────────────────────────────────────┤
│ ▣ Dashboard    │                                                              │
│ ☺ My Profile   │   <page header: title · breadcrumb · primary action>         │
│ ✎ Resume Studio│                                                              │
│ ✓ Validate     │   <page content>                                             │
│ ⌕ Job Analyzer │                                                              │
│ ↗ Market Intel │                                                              │
│ ◔ Skill Gaps   │                                                              │
│ ☰ Applications │                                                              │
│ ─────────────  │                                                              │
│ ⚙ Settings     │                                                              │
│  AI: GPT-x ●   │  ← active provider + today's token use                       │
└───────────────┴──────────────────────────────────────────────────────────────┘
Mobile (<768px): sidebar → bottom sheet nav; 3-pane screens → tabs.
```

## 3. Dashboard

```
 Good morning, Rohit                                      [ + New tailored resume ]
┌ Profile completeness ─────────┐┌ Next actions ───────────────────────────────┐
│ ████████████░░░  78 %         ││ • Confirm 6 imported achievements      →    │
│ Missing: metrics on 4 roles,  ││ • Validate "Acme – Sr Backend" v3      →    │
│ certifications                ││ • Market snapshot for "SRE, UK" is 9 d old → │
└───────────────────────────────┘└─────────────────────────────────────────────┘
┌ Recent validations ─────────────────────────────────────────────────────────┐
│ Resume                    Target                    Score  Mandatory  Date  │
│ Backend v3                Acme · Sr Backend Eng      78    9/11 ✓     2 d   │
│ ML track v1               Title: ML Engineer (IN)    64    —          5 d   │
└─────────────────────────────────────────────────────────────────────────────┘
┌ Skill gap summary ───────────┐┌ Applications ──────────┐┌ Recent activity ──┐
│ Essential missing: 2          ││ Applied 4 · Interview 1 ││ …                │
│ Kubernetes, Kafka             ││ Ready 2 · Interested 5  ││                  │
└──────────────────────────────┘└────────────────────────┘└──────────────────┘
```

## 4. Profile: import review (provenance)

```
 Import review · resume_2026.pdf                       [ Discard ]  [ Save to profile ]
┌ Extracted (editable) ───────────────────────┐┌ Source document ──────────────────┐
│ Employment                                   ││ …                                 │
│ ┌ Senior Software Engineer · Uzio ─────────┐ ││ ▌Senior Software Engineer, Uzio   │
│ │ Jan 2021 – Present   ✓ dates parsed       │ ││ ▌Jan 2021 – Present               │
│ │ • Built payroll tax engine in Java…   ⓘ  │ ││ ▌• Built payroll tax engine…      │ ← hover syncs highlight
│ │ • Reduced batch time 60%  ⚠ confirm metric│ ││                                   │
│ └──────────────────────────────────────────┘ ││                                   │
│ Skills  [Java] [Spring Boot] [Postgres] [+]   ││                                   │
│ ⚠ 3 items need confirmation                  ││                                   │
└──────────────────────────────────────────────┘└───────────────────────────────────┘
```

## 5. Resume Studio (three panes)

```
 Resume Studio › Acme – Sr Backend Engineer · v2 (draft)   [Validate] [Export ▾ PDF/DOCX]
┌ Setup ───────────┐┌ Editor ─────────────────────────────┐┌ Preview (exact render) ─┐
│ Profile: Master ▾ ││ SUMMARY                     ↻ regen  ││ ┌─────────────────────┐ │
│ Track: Backend ▾  ││ Backend engineer with 7 yrs…         ││ │ ROHIT S.            │ │
│ Target: JD ▾      ││                                      ││ │ Senior Backend Eng. │ │
│  Acme Sr Backend  ││ EXPERIENCE                           ││ │ ─────────────────── │ │
│ Level: Senior ▾   ││ Uzio · Sr SWE · 2021–now             ││ │ …                   │ │
│ Length: 1 page ▾  ││ • Designed tax engine… ⛓F12,F13      ││ │                     │ │
│ Template:         ││ • …                         ⛓F14     ││ └─────────────────────┘ │
│ (•) Classic ATS   ││ [+ add bullet from profile facts]    ││ Page 1 of 1  ✓ fits     │
│ ( ) Modern minimal││                                      ││                         │
│ Style ▸ font/space││ SKILLS (ordered by JD relevance)     ││ ATS: ✓ single column    │
│ Sections ⇅ drag   ││ …                                    ││      ✓ standard headings│
│ [ Generate ]      ││                                      ││                         │
└──────────────────┘└──────────────────────────────────────┘└─────────────────────────┘
 ⛓ = linked profile facts (hover shows source text). Unlinked user text shows ✎ "your words".
```

## 6. Validation report

```
 Validation · Backend v2 vs Acme Sr Backend Engineer · engine 1.0 · prompt jd-analyze@v1
┌──────────────┐ Hard requirements                                   ⓘ separate from score
│    78 /100   │ ✓ 5+ years backend experience  (computed: 7y 2m)
│  ◔ relevance │ ✕ Bachelor's in CS or related   (not found in resume or profile)
│  heuristic   │ ? Eligible to work in UK        (needs your input) [Answer]
└──────────────┘
 Mandatory 9/11 · Preferred 4/7 · Experience 100% · ATS issues 2
 ┌ Category breakdown (bar + table toggle) ─────────────────────────────────────┐
 │ Technical 30%  ████████░░ 82   Experience 20% ██████████ 100  …              │
 └──────────────────────────────────────────────────────────────────────────────┘
 Requirements  [All][Missing][Weak][Strong][Transferable]           Filter ⌕
 ┌────────────────────────────┬────────┬──────────────┬──────────────────────────┐
 │ Requirement                │ Class  │ Status       │ Evidence                 │
 ├────────────────────────────┼────────┼──────────────┼──────────────────────────┤
 │ Kafka / event streaming    │ Mand·5 │ ✕ Not demon. │ In your profile (Uzio,   │
 │                            │        │  in profile ↗│ F21) but not this resume │
 │ Kubernetes                 │ Mand·4 │ ◐ Partial    │ "Skills: Kubernetes" only│
 │ Lead design reviews        │ Pref·3 │ ✓ Demonstr.  │ "Led design reviews for…"│
 └────────────────────────────┴────────┴──────────────┴──────────────────────────┘
 [ Get improvement suggestions ]
 ⓘ This score measures how well this resume's evidence matches the stated requirements.
   It does not predict ATS ranking, interviews, or hiring outcomes.
```

## 7. Optimizer review

```
 Suggestions (7)   Accepted 3 · Rejected 1 · Pending 3           [ Apply accepted → v3 ]
 ┌ Experience › Uzio › bullet 2 ───────────────────────── addresses: Kafka (Mand·5) ┐
 │ Original   Built event pipeline for payroll notifications.                       │
 │ Suggested  Built a Kafka-based event pipeline for payroll notifications          │
 │            processing ~1M events/day.                     ⛓ F21 ✓ grounded       │
 │ Why        Requirement "Kafka" is demonstrated in your profile but not here.     │
 │                                                       [ Reject ]  [ Accept ✓ ]   │
 └─────────────────────────────────────────────────────────────────────────────────┘
 ┌ Summary ──────────────────────────────────── addresses: Kubernetes (Mand·4) ─────┐
 │ ⚠ Needs your confirmation: mentions running services on Kubernetes, which is not │
 │   in your profile. [ Add to profile… ]  [ Reject ]                               │
 └─────────────────────────────────────────────────────────────────────────────────┘
```

## 8. Job Analyzer: structured JD editor

```
 Job Analyzer   [ Paste text | Upload | URL ]
 Title [Senior Backend Engineer]  Company [Acme]  Location [London, hybrid]  Level [Senior ▾]
 Years [5]–[  ]  Salary [£85k–£100k · stated]  Type [Full-time ▾]
 Requirements                                                     [+ Add requirement]
 ┌──────────────────────────────┬───────────┬────────┬──────┬──────┬───────────────┐
 │ Requirement                  │ Category  │ Class  │ Wt   │ Hard │ Source quote  │
 │ Java 17+, Spring Boot        │ technical │ Mand ▾ │ ●●●●○│  ☐   │ "Strong Java…"│
 │ 5+ years backend             │ experience│ Mand ▾ │ ●●●●●│  ☑   │ "5+ years…"   │
 └──────────────────────────────┴───────────┴────────┴──────┴──────┴───────────────┘
                                                 [ Save & validate a resume → ]
```

## 9. Market Intelligence

```
 Market Intelligence   Title [Backend Engineer] Level [Senior] Region [UK ▾] Range [90 d]
 ┌ OBSERVED DATA ─ 214 postings · 3 sources · collected 2026-11-02 → 2026-11-30 ────┐
 │ Top 10 skills (% of postings)        │ Experience required (histogram)          │
 │ Java ██████████ 71%                  │ ▁▃▇█▅▂                                  │
 │ AWS  ███████ 52%   …                 │                                          │
 │ Common combinations: Java+Spring 58%, Kafka+Java 31% …                          │
 │ Salary: 41 postings with stated ranges · median £88k (stated only)              │
 │ Trend: ⓘ Not enough history (needs 2 snapshots ≥ 28 days apart)                 │
 │ Sources: Greenhouse (120) · Lever (61) · Adzuna (33)  [view postings list]      │
 └─────────────────────────────────────────────────────────────────────────────────┘
 ┌ AI INTERPRETATION (generated, may be wrong) ─────────────────────────────────────┐
 │ Emphasis on event-driven systems…                                                │
 └─────────────────────────────────────────────────────────────────────────────────┘
 ⚠ Limited data banner shown when N < 30.
```

## 10. Skill Gap roadmap

```
 Target: Senior ML Engineer (from JD "Acme ML")      Possessed 12 · Weak 4 · Missing 5
 Essential   ▸ PyTorch (missing)       ~40 h  Project idea: …   Origin: job requirement
             ▸ MLOps / model serving   ~30 h                     Origin: job requirement
 High        ▸ Kubernetes (weak evid.) add evidence: describe X in Uzio role
 Optional    ▸ LLM fine-tuning         Origin: market trend (not in this JD)
 Sequence:  1 → 2 → 3  (timeline bar)    Effort estimates are AI-generated approximations.
```

## 11. Applications

Table view (default) with a status filter; kanban toggle with the seven statuses. A row opens a side
panel with the linked JD, resume version, validation score, timeline of status events, and notes.
"Compare versions" opens a split diff (word-level) with a score delta header.

## 12. Settings › AI providers

```
 AI Providers                                                  [+ Add provider]
 ┌ Platform default · OpenAI-compatible · enabled ●  small: … large: …  (managed) ┐
 ┌ My key · Anthropic · priority 1 · key ••••3f9a · [Test] [Edit] [Disable]       ┐
 ┌ Local · Ollama http://… · disabled ○                                           ┐
 Data flow: Your resume text is sent to the provider above when you run AI steps.
 Usage today: 23,410 / 200,000 tokens · est. $… (from prices you entered) · cache hits 41%
```
