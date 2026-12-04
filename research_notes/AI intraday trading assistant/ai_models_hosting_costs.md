# AI models, automation and hosting costs: AI intraday trading assistant (Phase 1 research)

- **Prepared:** 2026-12-04 (research only; nothing bought, no accounts created)
- **Profile:** Indian retail intraday trader, capital under ₹2 lakh. Target running cost: well under ₹1,500/month.
- **FX rate used:** **₹92.05 per USD**. This is the RBI reference rate for 1 Dec 2026 as reported by CEIC (https://www.ceicdata.com/en/india/foreign-exchange-rate-reserve-bank-of-india/foreign-exchange-rate-rbi-reference-rate-us-dollars, seen 2026-12-04; the previous day was 92.57). FXStreet put spot near ₹93 just before the RBI's 4 Dec 2026 policy decision (https://www.fxstreet.com/news/rbi-set-to-raise-interest-rates-in-december-with-hike-size-in-focus-202612040030). I could not open the RBI page itself, so treat INR figures as ±1%.
- **Effective INR cost of USD-billed services:** Indian cards are typically charged 18% GST plus a 2–3% forex markup on USD-billed digital services (Business Today, 2026-07-14: https://www.businesstoday.in/technology/news/story/anthropic-introduces-india-pricing-for-claude-ai-plans-pricing-starts-at-542742-2026-07-14). These notes use an **effective multiplier of ×1.21** (1.18 × 1.025) where noted. Hosting prices are shown before GST and also "incl. 18% GST".

## How these figures were verified

- **VERIFIED:** The figure appears on the vendor's own domain. Either I fetched the page directly or it appeared in a search snippet from that domain dated 2026.
- **UNVERIFIED:** The figure comes only from third-party sites, the sources conflict, or the source predates 2026.
- **Tool limits during this research:** direct page fetching was blocked for every domain except claude.com and support.claude.com, including openai.com, ai.google.dev, aws.amazon.com and wise.com. Every other claim comes from web-search snippets. The search budget also ran out before I could check Contabo/Hetzner regions and Kite Connect's static-IP details. Those items are marked accordingly.

---

## 1. Consumer subscriptions (India)

### 1.1 Claude (Anthropic)

| Plan | Price | What matters for this project | Status |
|---|---|---|---|
| Free | ₹0 | Sonnet and Haiku only. Usage is limited per 5-hour window and per week. Connectors are included, with remote custom (MCP) connectors capped at **1** on Free. No Claude Code. No scheduled tasks. | VERIFIED (claude.com/pricing; support.claude.com/en/articles/11175166) |
| Pro | US page: $20/mo or $17/mo billed annually ($200/yr). India: **₹2,399/mo monthly, about ₹2,000/mo billed annually (₹24,000/yr), GST included** | 1x usage with 5-hour and weekly limits. Includes Claude Code, Opus, Projects, Research, and "hand off and schedule tasks". | USD price VERIFIED (claude.com/pricing, fetched 2026-12-04). INR prices come from news reports of 14 Jul 2026 (Business Today, Outlook Business, TechCrunch) and are UNVERIFIED on the official page, which served me USD. |
| Max | $100/mo (India ₹11,999/mo reported in Jul 2026 as "Max 5x") | 5x Pro usage. Includes $100/mo of Claude Platform API credits. | USD VERIFIED. INR UNVERIFIED. |
| Ultra | $200/mo (India ₹23,999/mo reported in Jul 2026 as "Max 20x") | 10x Pro weekly usage, no 5-hour limit for verified accounts, and $200/mo of API credits. | USD VERIFIED. INR UNVERIFIED; the tier has been renamed since July. |

**Claude Desktop and MCP**

- **Local MCP servers (VERIFIED, support.claude.com 10949351 updated 2026-10-23, and 11175166):**
  - Claude Desktop runs local MCP servers in two ways: desktop extensions (`.mcpb`, with Node.js, Python or binary servers, on macOS, Windows and Linux) and the `claude_desktop_config.json` file.
  - Local servers use your local network. They **do not work in claude.ai web or in cloud-run Cowork sessions**. A Cowork session running locally on your device can use them.
  - Remote custom connectors (remote MCP) connect from Anthropic's cloud, so the server must be publicly reachable on port 443.
- **Local MCP on the Free plan:** no official statement found. A third-party guide, last verified 2026-05-06, says Free excludes desktop extensions (UNVERIFIED).
- **Scheduled tasks (VERIFIED, support.claude.com 13854387, "updated today" on 2026-12-04):**
  - Available on paid plans only: Pro, Max, Ultra, Team and Enterprise.
  - Schedules can be hourly, daily, weekly, weekdays or manual. They are **not event-driven**.
  - Tasks run remotely by default. If a task uses a local folder ("Require this computer"), it runs only while the computer is awake and Claude Desktop is open.
  - Cloud-run tasks use connectors and plugins set up in Cowork. Local MCP servers do not work in cloud sessions (see above).
- **Usage limits (VERIFIED):** 5-hour and weekly windows apply on Free, Pro and Max. How fast you hit them depends on the model, chat length and file size.
- **Agent SDK and `claude -p` (VERIFIED, support.claude.com 15036540, updated 2026-10-30):**
  - Signed in with a Claude plan, usage **draws from your subscription limits**.
  - With a Console API key, it is pay-as-you-go. It can also use the monthly API credits included with Max, Ultra and Team.
- **Training on consumer chats (UNVERIFIED for 2026):** under the Aug-2025 consumer terms, Free, Pro and Max chats may be used for training unless you turn off "Help improve Claude". Opted-out chats are kept 30 days; opted-in chats are kept 5 years (https://www.anthropic.com/news/updates-to-our-consumer-terms).

### 1.2 ChatGPT (OpenAI)

| Plan | INR price | Notes | Status |
|---|---|---|---|
| Free | ₹0 | Limited | — |
| Go | ₹399/mo | India launch plan (Aug 2025). The free 12-month Go promo reportedly ended 21 Jan 2026. | UNVERIFIED (news, plus third-party trackers in Nov 2026) |
| Plus | ₹1,999/mo | Monthly billing only, payable by UPI or card | UNVERIFIED (third-party check dated 16 Nov 2026) |
| Pro | from ₹10,699/mo (Pro 100). Also ₹19,900 (Pro 200) and ₹52,900 (Pro 500) | | UNVERIFIED (App Store listing dated 26 Oct 2026, via third-party sites) |

**MCP in ChatGPT.** The OpenAI help centre describes developer mode with *full* (read and write) MCP connectors for Business, Enterprise and Edu. A third-party guide says Plus and Pro get *read-only* custom MCP connectors, and an undated OpenAI community post says all eligible users can now connect custom MCP servers. Go is not mentioned anywhere. Status: UNVERIFIED and conflicting (https://help.openai.com/en/articles/12584461-developer-mode-and-mcp-connectors).

### 1.3 Google Gemini

| Plan | INR price | Notes | Status |
|---|---|---|---|
| AI Plus | ₹399/mo (₹199/mo for the first 6 months for new subscribers) | Launched in India Dec 2025 | UNVERIFIED for Dec 2026 (blog.google/intl/en-in, Dec 2025) |
| AI Pro | ₹1,950/mo or ₹19,500/yr | 2 TB storage. Free for eligible Indian students. | UNVERIFIED for Dec 2026 (Dec-2025 sources) |
| AI Ultra | ₹24,500/mo | | UNVERIFIED |

- **Gemini CLI:** supports MCP. The free personal tier allows 1,000 requests/user/day; AI Pro allows 1,500/day and AI Ultra 2,000/day. AI Plus is "not supported" for the higher CLI limits. Status: VERIFIED-ish (geminicli.com/docs/resources/quota-and-pricing, Google blog).
- **MCP connectors in the Gemini app:** not found (UNVERIFIED).

**Takeaway.** No consumer plan is a good engine for an always-on, event-driven intraday bot:

- Claude scheduled tasks are hourly at best.
- Cloud tasks cannot reach local MCP servers.
- Subscription-authenticated automation counts against 5-hour and weekly caps.
- Claude Pro alone (₹2,000–2,399) is more than the whole target budget.

Subscriptions are fine for manual research, writing prompts and building the system, which the Free tiers mostly cover.

---

## 2. API pricing (USD per 1M tokens)

### 2.1 Anthropic (given; cached 2026-11-03; not re-researched)

| Model | In | Out | Cache read | Context | Notes |
|---|---|---|---|---|---|
| Claude Haiku 5.5 | 0.10 | 0.50 | ~0.01 | 1M | Rates apply to prompts up to 100K tokens; $0.50/$2.50 above 100K. Thinking is on by default (effort default `medium`). |
| Claude Sonnet 5.5 | 2.00 | 10.00 | 0.10 | 1M | Thinking cannot be `disabled`; use `between_tools` or `low` effort. |
| Claude Opus 5.5 | 4.00 | 20.00 | 0.20 | 1M | Thinking always on (effort default `medium`). Output therefore includes reasoning tokens. |

- **Discounts:** the Batch API is 50% off. Cache writes cost about 1.25× input with the default 5-minute TTL (standard Anthropic behaviour; assumption).
- **Tool use and MCP:** tool use is supported. The Messages API has an MCP connector for *remote* MCP servers (beta).
- **Data (VERIFIED via privacy.claude.com snippets):** API prompts and outputs are not used for training unless you opt in. They are deleted from the backend within 30 days by default. Policy-flagged content is kept longer (90 days to 2 years). Zero data retention is available by contract.

### 2.2 OpenAI (Dec 2026 lineup)

| Tier | Model | In | Out | Cached in | Context | Status |
|---|---|---|---|---|---|---|
| Flagship | GPT-6.2 Astra (launched 17 Nov 2026) | 8.00 | 40.00 | 0.40 | Long-context surcharge above 272K input tokens ($16/$60, reported) | Prices VERIFIED (developers.openai.com/api/docs/pricing snippet). Surcharge UNVERIFIED. |
| Mid | GPT-6.2 Sol | 2.00 | 10.00 | 0.10 | — | VERIFIED (same page) |
| Small ("nano/mini" class) | GPT-6 Luna (released 22 Sep 2026) | 0.10 | 0.50 | 0.01 (cache write 0.125) | 1.05M context, 922K max input, 128K max output | VERIFIED (developers.openai.com/api/docs/models/gpt-6-luna snippet) |
| Older small | GPT-5.4 mini / GPT-5.4 nano | 0.75/4.50 and 0.20/1.25 | | | | VERIFIED but superseded. GPT-5 mini and nano are marked deprecated. |

- **Discounts:** Batch is about 50% (Astra $4/$20, reported). "Background" requests are 30% off with a 2-hour window and 40% off with an 8-hour window (VERIFIED). Ultrafast mode costs 3× Standard until 28 Feb 2027 and 6× after that.
- **Tool calling:** supported. Remote MCP via the Responses API: UNVERIFIED for 2026.
- **Data (VERIFIED, developers.openai.com/api/docs/guides/your-data):** API data is not used for training unless you opt in. Abuse-monitoring logs are kept up to 30 days. Zero data retention needs OpenAI's approval.

### 2.3 Google Gemini API (prices are in flux)

| Tier | Model | In | Out | Free tier? | Status |
|---|---|---|---|---|---|
| Flagship | Gemini 4 Argon (`gemini-4-argon`; flagship since 13 Oct 2026) | 4.00 (2.00 until 30 Nov 2026) | 20.00 (10.00 until 30 Nov) | No | Model ID appears on the ai.google.dev pricing snapshot. Price UNVERIFIED (several third parties agree). |
| Flagship alt. | Gemini 4 Neon / Carbon | 3/15 and 4/20 | | No | UNVERIFIED |
| Mid | Gemini 4 Hydrogen | 1.50 | 7.50 | Yes (rate-limited) | UNVERIFIED |
| Mid / fast | Gemini 3.8 Flash | 0.75 until 31 Dec 2026, then **1.50** | 3.75, then **7.50** | Yes (about 20 requests/day reported) | The input-price schedule is VERIFIED (ai.google.dev pricing snippet). Output price and free-tier limit UNVERIFIED. |
| Cheap | Gemini 3.5 Flash-Lite (21 Jul 2026) | 0.30 | 2.50 | Yes (about 500 requests/day reported) | VERIFIED (ai.google.dev "what's new 3.6" page). Cache price of 0.03 UNVERIFIED. |
| Older cheap | Gemini 3.1 Flash-Lite | 0.25 | 1.50 | | VERIFIED (Gemini 3 developer guide) |

- **Free-tier data use (VERIFIED, ai.google.dev/gemini-api/terms):** on "Unpaid Services" (AI Studio and the unpaid API quota), Google **uses your prompts and responses to improve its products and ML**, and **human reviewers may read them**. Once a Cloud Billing account is linked, *all* use in that project, including free quota, falls under the paid data terms, and paid data is not used to improve products. **Do not send broker or P&L data to a free-tier key.**
- **Grounding with Google Search:** 5,000 free requests/month shared across Gemini 3.x models, then $14 per 1,000 (VERIFIED snippet).
- **Function calling:** supported. A context of about 1M tokens is UNVERIFIED for the Gemini 4 models.

### 2.4 DeepSeek

| Model | Peak in/out | Off-peak in/out | Cache hit | Status |
|---|---|---|---|---|
| DeepSeek V4.1 Flash | 0.30 / 1.20 | 0.15 / 0.60 | $0.006 (peak) | UNVERIFIED (benchlm, aimlapi; official docs not reachable) |
| DeepSeek V4 Pro | 1.32 / 3.96 | 0.66 / 1.98 | | UNVERIFIED |

- **Peak windows (reported since Aug 2026):** weekdays 01:00–04:00 and 06:00–10:00 UTC, which is **06:30–09:30 and 11:30–15:30 IST**. Indian pre-market and most market hours therefore fall at the **peak** price (UNVERIFIED).
- **Privacy (VERIFIED, DeepSeek privacy policy updated 10 Feb 2026):**
  - Personal data is collected, processed and **stored in the PRC**.
  - The policy lists model training as a purpose, with an opt-out.
  - No clear API-specific exclusion from training.
- **Not recommended** for brokerage or account data.

### 2.5 Hosted open-weight models

| Provider / model | In | Out | Notes | Status |
|---|---|---|---|---|
| Groq: gpt-oss-120b | 0.15 | 0.60 (cached in 0.075) | Very low latency (LPU hardware). Free tier allows 30 requests/min, 1K requests/day, **8K tokens/min** and 200K tokens/day. | Price UNVERIFIED. Free-tier sample limits VERIFIED (console.groq.com/docs/rate-limits snippet). |
| Groq: gpt-oss-20b | 0.075 | 0.30 | | UNVERIFIED |
| Groq: Qwen3.6/3.8 27B | 0.60–0.80 | 3.00–4.00 | | UNVERIFIED |
| Together: gpt-oss-120b | 0.15 | 0.60 | | VERIFIED (Together's own announcement); 2026 currency UNVERIFIED |
| OpenRouter: Qwen3.8 27B `:free` | 0 | 0 | Supports tools and tool_choice | Listing VERIFIED (openrouter.ai). Free variants are rate-limited and may log prompts (UNVERIFIED). |
| OpenRouter: Qwen3.8 Flash | 0.15 | 0.47 | 1M context; snapshots conflict | UNVERIFIED |

- **Groq free-tier catch:** the 8K tokens/min cap blocks single 20K–60K-token EOD or weekly prompts, so the free tier only suits the small 5K-token calls.
- **Groq data:** "does not train on your data" per a third-party summary (UNVERIFIED).
- **OpenRouter data (VERIFIED, openrouter.ai/docs privacy and ZDR pages):**
  - OpenRouter does not retain prompts unless you opt in to logging.
  - Each provider is labelled ZDR, Safety Retention, or may-retain/may-train.
  - Setting `zdr: true` routes requests only to zero-retention endpoints.

---

## 3. Running open-weight models locally (Ollama or llama.cpp)

| Model | Memory needed | Tool-calling suitability | Status |
|---|---|---|---|
| gpt-oss-20b | About 14–16 GB (Ollama download about 14 GB). Fits a 16 GB GPU or a 16 GB+ unified-memory Mac, but the full 128K context will not fit on 16 GB. | Called "the smallest model we trust for unattended tool calling" by one 2026 guide | UNVERIFIED (third-party guides; OpenAI model card says it runs in 16 GB) |
| Qwen 27B-class (Qwen3.6/3.8 27B) | About 17 GB at Q4, so a 24 GB GPU (e.g. used RTX 3090) or 32 GB Mac is needed. At 16 GB it needs IQ3 quantisation, which reportedly damages tool calling. | Good, if it fits | UNVERIFIED |
| gpt-oss-120b / larger MoE models | 64–80 GB+ | Best open-weight option | Not practical here |

**Honest assessment:**

1. **Hardware cost is disproportionate.** My rough estimate (UNVERIFIED): a 16–24 GB GPU or a 24–32 GB Mac mini costs ₹60k–1.5 lakh, which is 30–75% of trading capital. That buys more than 100 years of Haiku 5.5 or GPT-6 Luna at about ₹34/month for this workload.
2. **A cheap VPS cannot run these models.** A 1 GB VPS cannot run a 20B model. The local model would have to run at home, so you would need a home static IP, uninterrupted power and a machine left on.
3. **Quality is below frontier models.** Small open models make more malformed tool calls, handle long context (EOD or weekly logs) worse, are weaker at nuanced risk reasoning, and hallucinate more on numbers. For a trading assistant where an explanation error can cost money, this is the wrong place to economise.
4. **Use case:** only if privacy is paramount, or as an offline fallback. Otherwise use a hosted model.

---

## 4. Automation and orchestration

| Option | Cost | Fit for live intraday | Notes / status |
|---|---|---|---|
| **Plain Python + systemd (or cron) + APScheduler** | ₹0 | **Best.** Can hold broker websockets all session, react to events, and run on a 512 MB–1 GB VPS. | Recommended. Use a systemd service with `Restart=always`, plus APScheduler cron triggers at 08:45, 15:35 and Fri 17:00 IST. |
| n8n self-hosted Community edition | ₹0 (Sustainable Use License) | OK, but heavier. In practice wants 1–2 GB RAM, which may push you to the $12 VPS. | License: use for "your own internal business purposes or non-commercial/personal use" is allowed; reselling or hosting for others is not (VERIFIED, docs.n8n.io). |
| n8n Cloud | Starter about $24/mo monthly or $20/mo annual for 2,500 executions. Pro about $60 or $50 for 10,000. No free plan, only a 14-day trial. | Weak. Its egress IP is not your whitelisted static IP, so it cannot place broker orders. | UNVERIFIED (third-party trackers, Nov 2026; € pricing outside US/UK/BR) |
| Make | Free: 1,000 credits/mo, 2 scenarios, **15-minute minimum interval**. Core about $9–16/mo. | No, too slow and no static IP | UNVERIFIED |
| Zapier | Free: 100 tasks/mo, 2-step Zaps only. Paid about $20–30/mo. | No | UNVERIFIED |
| GitHub Actions | Free: 2,000 min/mo on private repos (unlimited on public repos with standard runners). A possible switch to a $12/mo credit (28 Oct 2026) is unconfirmed. | **No, for live trading.** Scheduled runs can be **delayed (30–90 min reported) or dropped** under load, often silently. Runner IPs are dynamic and can't be whitelisted. Jobs are capped at 6 hours, so they can't hold a full session's websocket. Fine for a weekly review job. | Minutes VERIFIED (docs.github.com). Delay/drop documented by GitHub (quoted secondarily); incidents on githubstatus.com. |
| Claude Agent SDK / Claude Code headless (`claude -p`) | API key: pay per token. Plan login: counts against Pro/Max limits. | Possible for the daily briefing and EOD review (tool-rich, MCP-capable), but heavyweight: it needs the Node/CLI runtime and a large built-in system prompt, which adds tokens (UNVERIFIED). Plan-login automation is capped by 5-hour and weekly windows. | Billing VERIFIED (support.claude.com 15036540, 2026-10-30). Prefer the plain Messages API with your own small tool loop. |

---

## 5. Hosting with a static public IP (needed for broker order APIs)

### Regulatory context

- **Static-IP rule (VERIFIED by brokers):** under the SEBI/NSE retail-algo framework (fully enforced from 1 Apr 2026), retail API users must place orders only from a **broker-whitelisted static IP** (Zerodha Z-Connect, Kotak Neo, Fyers support pages).
- **New NSE circular, 20 Nov 2026 (reported by Angel One, TeamLease and IndiaIPO; NSE PDF INVG69289 not read):**
  - Static-IP API access is limited to **"tech-savvy retail investors" who build their own algos**, with a mandatory undertaking.
  - Third-party strategies must go through exchange-empanelled providers.
  - Status: UNVERIFIED. Confirm eligibility with your broker before building.
- **Kite Connect specifics (number of IPs, whether cloud IPs are allowed):** not checked because the search budget was exhausted (UNVERIFIED).

### Options

| Option | Spec | USD/mo | ₹/mo (pre-GST) | ₹/mo incl. 18% GST | Static IP | Reliability / notes | Status |
|---|---|---|---|---|---|---|---|
| **AWS Lightsail Mumbai, $5** | 2 vCPU, 0.5 GB, 20 GB SSD; transfer about 0.5 TB in Mumbai (Asia-Pacific gets half) | 5.00 | 460 | **543** | Static IP free while attached | Good for a plain Python bot; too small for n8n. AWS SLA. | Bundles VERIFIED (aws.amazon.com/lightsail/pricing and Lightsail bundles docs). Mumbai transfer halving and static-IP-free UNVERIFIED (third-party). AWS shows a "3 months free" offer on the $5, $7 and $12 IPv4 bundles. |
| **AWS Lightsail Mumbai, $7** | 2 vCPU, 1 GB, 40 GB, 2 TB (about 1 TB in Mumbai) | 7.00 | 644 | **760** | Same | **Best balance**: room for Python, SQLite/Postgres-lite and logs | Same |
| AWS Lightsail Mumbai, $12 | 2 GB, 60 GB | 12.00 | 1,105 | 1,303 | Same | Needed if self-hosting n8n | Same |
| Lightsail IPv6-only, $3.50 | 0.5 GB | 3.50 | 322 | 380 | **No IPv4.** Broker whitelisting almost certainly expects IPv4. | Not usable | VERIFIED price |
| AWS EC2 t4g.micro (Mumbai) + public IPv4 + 8 GB gp3 | 2 vCPU (Arm), 1 GB | about 4.09 + 3.65 + 0.73 = **8.47** | 780 | 920 | Elastic IP, billed $0.005/hr = $3.65/mo | More flexible but dearer than Lightsail | IPv4 charge VERIFIED (AWS blog, Feb 2024). t4g prices UNVERIFIED (aggregators). |
| AWS EC2 t4g.small + IPv4 + 8 GB | 2 GB | about 8.18 + 3.65 + 0.73 = **12.56** | 1,156 | 1,364 | Same | | Same |
| **DigitalOcean Bangalore (BLR1), $4** | 1 vCPU, 512 MB, 10 GB | 4.00 | 368 | **434** | **Reserved IP free while assigned** | Cheapest reputable Indian-region option; tight on RAM | Reserved IP VERIFIED (digitalocean.com/pricing). BLR1 $4 plan UNVERIFIED (third-party check, 3 Nov 2026). |
| DigitalOcean BLR1, $6 | 1 GB, 25 GB | 6.00 | 552 | 652 | Same | Good alternative to Lightsail $7 | $6 tier UNVERIFIED |
| Oracle Cloud Always Free (Mumbai or Hyderabad home region) | Ampere A1 Arm, **reportedly cut in 2026 from 4 OCPU/24 GB to 2 OCPU/12 GB**; AMD micro VMs | 0 | 0 | 0 | Reserved public IP (free-tier count unclear) | **Risky for trading.** Idle reclamation applies if 95th-percentile CPU stays under 20% over 7 days (a mostly idle bot qualifies). A1 capacity is often unavailable. Instances were disabled after the 2026 limit change. RuPay cards reportedly rejected at signup. Upgrading to pay-as-you-go reportedly avoids reclamation. | Idle rule VERIFIED (docs.oracle.com Always Free). Cuts, capacity and Indian-region specifics UNVERIFIED. |
| Hetzner | No India region (nearest is Singapore) | ~4–6 | | | Primary IPv4 included | Adds about 50–70 ms. Fine for a non-HFT assistant, but a foreign IP may complicate broker whitelisting. | UNVERIFIED (search budget exhausted) |
| Contabo | A contabo.com "locations/india" page appeared in search, so an India location likely exists | ? | | | | Oversold-host reputation | UNVERIFIED |
| Indian VPS (E2E Networks, Utho, small Mumbai hosts) | E2E listings around ₹2,000–4,000+/mo. Utho Basic about ₹1,410/mo. WebHorizon Mumbai about $3/mo (1 GB). Vultr Mumbai/Bangalore/Delhi from $5/mo. | | | | Usually 1 IPv4 included | E2E and Utho are pricier. Tiny hosts carry reliability risk. | UNVERIFIED (aggregators) |
| Home broadband static IP add-on | ACT about ₹250 + GST (₹295). Airtel Xstream about ₹300–600 (older figure ₹299 + GST). JioFiber ₹200–500 on residential plans if approved, otherwise business plans. | — | 200–600 | | Yes | Cheapest *only if* a home PC is already on 08:30–15:45 every trading day. Power, ISP outages and CGNAT are risks, with no SLA. | UNVERIFIED (blogs and forums, 2026) |

**Cheapest reliable choice:** AWS Lightsail Mumbai at **$5 (₹543 incl. GST)** for a plain-Python bot, or **$7 (₹760)** for comfortable headroom. The free static IP is included, and AWS offers 3 months free on these bundles. DigitalOcean BLR1 at $4 or $6 (₹434 or ₹652) is equivalent. Avoid relying on Oracle Always Free for live order placement, though it is fine as a free dev/test box.

---

## 6. Notification channels

| Channel | Cost | Limits / notes | Status |
|---|---|---|---|
| **Telegram Bot API** | Free | About 1 message/s per chat (short bursts tolerated, then HTTP 429). About 30 messages/s bulk across chats (paid broadcasts up to 1,000/s at 0.1 Stars per extra message). 20 messages/min in groups. Inline keyboards allow one-tap Approve/Reject on trade proposals. | VERIFIED (core.telegram.org/bots/faq) |
| WhatsApp Business Platform (Cloud API) | Utility messages ₹0.115 each (pre-GST). Marketing ₹0.8631. Since 1 Oct 2026, service messages beyond 1,000 free/month cost ₹0.115. About 440 utility messages/month comes to about ₹51 + GST. | Needs Meta Business verification, approved templates, and often a BSP. | UNVERIFIED (news reports of the Meta rate card; one vendor says ₹0.145) |
| Email (Gmail SMTP or SES) | Free / near-free | Too slow and unreliable for intraday alerts; fine for EOD and weekly reports | UNVERIFIED (general knowledge) |

---

## 7. Token budget and monthly LLM cost (22 trading days)

### 7.1 Workload assumptions

| Job | Input tokens/call | Output tokens/call | Calls/month | Monthly input | Monthly output |
|---|---|---|---|---|---|
| (a) Pre-market briefing | 15,000 (range 10–20K) | 2,000 | 22 | 330,000 | 44,000 |
| (b) Trade-proposal explanation | 5,000 | 800 | 10/day × 22 = 220 (range 110–330) | 1,100,000 | 176,000 |
| (c) EOD journal review | 20,000 | 3,000 | 22 | 440,000 | 66,000 |
| (d) Weekly review | 60,000 | 5,000 | 4 | 240,000 | 20,000 |
| **Total (base)** | | | **268** | **2,110,000** | **306,000** |

- **Low case** (10K briefing, 5 proposals/day): 1.45M in, 0.218M out, 158 calls.
- **High case** (20K briefing, 15 proposals/day): 2.77M in, 0.394M out, 378 calls.
- All prompts stay under 100K tokens, so Haiku 5.5's base price applies.

### 7.2 Formulas

- **Base cost** = Σ (input × price_in + output × price_out) / 10⁶ × calls.
- **Worked example, Sonnet 5.5 ($2 in / $10 out):**
  - (a) 15,000 × 2/10⁶ = $0.030, plus 2,000 × 10/10⁶ = $0.020. That is **$0.050/call**, × 22 = **$1.10**.
  - (b) 5,000 × 2/10⁶ = $0.010, plus 800 × 10/10⁶ = $0.008. That is **$0.018/call**, × 220 = **$3.96**.
  - (c) 20,000 × 2/10⁶ = $0.040, plus 3,000 × 10/10⁶ = $0.030. That is **$0.070/call**, × 22 = **$1.54**.
  - (d) 60,000 × 2/10⁶ = $0.120, plus 5,000 × 10/10⁶ = $0.050. That is **$0.170/call**, × 4 = **$0.68**.
  - **Total: $7.28/month, which is ₹670.**
  - Other models scale from this. Haiku 5.5 and GPT-6 Luna cost 1/20 of Sonnet ($0.36). Opus 5.5 and Gemini 4 Argon cost 2× Sonnet ($14.56). GPT-6.2 Astra costs 4× Sonnet ($29.12).
- **Optimised cost** applies two levers:
  - *Caching:* assume 40% of all input tokens are cache reads, i.e. a stable system prompt, tool schemas and trading rules (about 2–4K tokens per call). Input cost = 0.6 × P_in + 0.4 × P_cache. Cache-write premiums are ignored.
  - *Batch:* the 50% Batch discount applies to (c) and (d) only, since they are not time-critical. The briefing and proposals must be real-time.
  - *Realism note:* proposals arrive about every 30–40 minutes, so a 5-minute cache often expires between calls. Real caching savings come mainly from *multi-turn tool loops within one task*, which re-send the same context.
- **Reasoning overhead** adds 1,000 output tokens per call (268 calls, so +268K output tokens/month), because Opus 5.5, Sonnet 5.5, Haiku 5.5 and the GPT-6/Gemini 4 models bill thinking as output.

### 7.3 Monthly cost by model (USD and INR at ₹92.05; multiply INR by ×1.21 for GST and forex)

| Model | Base $ | Base ₹ | Cache+batch $ | Cache+batch ₹ | Cache+batch+reasoning $ | Cache+batch+reasoning ₹ | Low–high base $ |
|---|---|---|---|---|---|---|---|
| **Claude Haiku 5.5** | 0.36 | 34 | 0.24 | 23 | 0.37 | 34 | 0.25–0.47 |
| **Claude Sonnet 5.5** | 7.28 | 670 | 4.82 | 444 | 7.37 | 679 | 5.08–9.48 |
| **Claude Opus 5.5** | 14.56 | 1,340 | 9.65 | 888 | 14.75 | 1,358 | 10.16–18.96 |
| OpenAI GPT-6 Luna (Haiku-class) | 0.36 | 34 | 0.24 | 23 | 0.37 | 34 | 0.25–0.47 |
| OpenAI GPT-6.2 Sol (Sonnet-class) | 7.28 | 670 | 4.82 | 444 | 7.37 | 679 | 5.08–9.48 |
| OpenAI GPT-6.2 Astra (Opus-class) | 29.12 | 2,680 | 19.30 | 1,776 | 29.50 | 2,715 | 20.32–37.92 |
| Gemini 3.5 Flash-Lite (cheap) | 1.40 | 129 | 1.00 | 92 | 1.63 | 150 | 0.98–1.82 |
| Gemini 3.8 Flash (intro, until 31 Dec 2026) | 2.73 | 251 | 1.84 | 169 | 2.79 | 257 | 1.90–3.56 |
| Gemini 3.8 Flash (from 1 Jan 2027; Sonnet-class alternative) | 5.46 | 503 | 3.67 | 338 | 5.58 | 514 | 3.81–7.11 |
| Gemini 4 Argon (Opus-class, from 1 Dec 2026) | 14.56 | 1,340 | 9.79 | 901 | 14.89 | 1,371 | 10.16–18.96 |
| DeepSeek V4.1 Flash (peak; not recommended) | 1.00 | 92 | 0.64 | 59 | 0.94 | 87 | 0.70–1.30 |
| gpt-oss-120b (Groq/Together) | 0.50 | 46 | 0.37 | 34 | 0.52 | 48 | 0.35–0.65 |

**Per-job cost for Claude models (base):**

| Job | Haiku 5.5 | Sonnet 5.5 | Opus 5.5 |
|---|---|---|---|
| (a) Pre-market briefing | $0.0025/call → $0.055/mo | $0.05/call → $1.10/mo | $0.10/call → $2.20/mo |
| (b) Trade proposals | $0.0009/call → $0.198/mo | $0.018/call → $3.96/mo | $0.036/call → $7.92/mo |
| (c) EOD review | $0.0035/call → $0.077/mo | $0.07/call → $1.54/mo | $0.14/call → $3.08/mo |
| (d) Weekly review | $0.0085/call → $0.034/mo | $0.17/call → $0.68/mo | $0.34/call → $1.36/mo |

**Tool-loop sensitivity.** If each proposal is a 3-turn tool loop (fetch quote, fetch news, size the position), proposal input triples from 1.1M to 3.3M tokens/month:

- Sonnet: about +$4.40 uncached, or about +$0.5–1 with caching. This is where caching really pays.
- Haiku: about +$0.22.

### 7.4 Mixed-model ("router") options (cache+batch, plus 1K reasoning tokens per call)

| Setup | $/mo | ₹/mo | ₹ incl. GST and forex (×1.21) |
|---|---|---|---|
| Haiku 5.5 for (b) proposals; Sonnet 5.5 for (a), (c) and (d) | 2.32 | 213 | **258** |
| Haiku 5.5 for (b); Opus 5.5 for (a), (c) and (d) | 4.37 | 402 | 487 |
| GPT-6 Luna for (b); GPT-6.2 Sol for (a), (c) and (d) | 2.32 | 213 | 258 |
| Sonnet 5.5 for everything | 7.37 | 679 | 821 |
| Haiku 5.5 for everything | 0.37 | 34 | 41 |

---

## 8. Indicative total monthly running cost

| Item | Lean | Recommended | Comfortable |
|---|---|---|---|
| Hosting (incl. GST) | DigitalOcean BLR1 $4: ₹434 | Lightsail Mumbai $7: ₹760 (or $5: ₹543) | Lightsail $12 for n8n: ₹1,303 |
| LLM (incl. GST and forex) | Haiku 5.5 only: ₹41 | Haiku + Sonnet router: ₹258 | Haiku + Opus router: ₹487 |
| Notifications | Telegram ₹0 | Telegram ₹0 | Telegram ₹0 |
| Orchestration | Python/systemd ₹0 | Python/systemd ₹0 | n8n self-hosted ₹0 |
| **Total** | **≈ ₹475** | **≈ ₹800–1,020** | **≈ ₹1,790** (over target) |

Not included: broker API subscription and market-data fees, which are out of scope for these notes and still need research.

---

## 9. Recommendations

1. **Use multiple models, routed by job:**
   - A cheap, fast model (Claude Haiku 5.5, or GPT-6 Luna as a second provider) for the frequent, latency-sensitive trade-proposal explanations.
   - A stronger model (Sonnet 5.5) for the once-a-day briefing and EOD review. Batch the EOD and weekly jobs.
   - Keep Opus 5.5 optional, for the weekly review only (about +₹60/month).
   - Use a second provider as a failover for outages, not for cost.
   - Before building the router, test Sonnet 5.5 at `low` effort on all jobs. One model means one cache and simpler code, and at about ₹680 it still fits the budget.
2. **API, not subscriptions:**
   - Claude Pro alone (₹2,000–2,399) costs 3–10× the projected API bill.
   - Subscription automation counts against 5-hour and weekly caps.
   - Scheduled tasks are hourly at best and can't react to market events.
   - Cloud-run tasks can't reach local MCP servers.
   - Consumer chats may be used for training unless you opt out.
   - Use Free chat tiers only for manual research and prompt drafting.
3. **Never use free-tier API keys with account data.** Gemini free-tier prompts are used for training and are human-reviewed. DeepSeek stores data in the PRC. OpenRouter `:free` models and some providers may log prompts. Enable billing or ZDR routing.
4. **Hosting:** AWS Lightsail Mumbai, $5 or $7 bundle with an attached static IP (₹543–760 incl. GST). Run plain Python with systemd and APScheduler, and send Telegram alerts with Approve/Reject buttons. Use Oracle Always Free only as a dev sandbox. Do not use GitHub Actions or n8n Cloud for live order flow.
5. **Regulatory gate before Phase 2:** check the 20 Nov 2026 NSE circular on static-IP eligibility ("tech-savvy retail investor" who self-codes, plus an undertaking) and your broker's IP-whitelisting rules (number of IPs, whether cloud IPs are allowed).

---

## 10. Verified vs unverified summary

**VERIFIED (vendor domain, 2026):**
- Claude: USD plan prices and features; local MCP behaviour; scheduled-task plans and behaviour; Agent SDK billing; API data retention.
- OpenAI: GPT-6.2 Astra and Sol prices, GPT-6 Luna price and context, background and Ultrafast tiers, API data policy.
- Gemini: free-tier data-use terms; 3.5 Flash-Lite and 3.1 Flash-Lite prices; 3.8 Flash input-price schedule; grounding allowance.
- Others: DeepSeek PRC storage and training purpose; Groq free-tier sample limits; Together's gpt-oss-120b price; OpenRouter privacy and ZDR controls.
- Hosting: Lightsail $5/$7/$12 IPv4 bundles and specs; AWS public IPv4 charge of $0.005/hr; DigitalOcean free reserved IP; Oracle idle-reclamation rule.
- Telegram limits; n8n Sustainable Use License scope; GitHub Actions 2,000 free minutes; broker statements of the static-IP rule.

**UNVERIFIED (third-party, conflicting, or stale):**
- Claude INR prices; ChatGPT INR prices and MCP plan eligibility; Google AI Plus/Pro/Ultra INR prices for Dec 2026.
- Gemini 4 Argon, Hydrogen and Neon prices; Gemini free-tier request-per-day limits; Gemini 3.8 Flash output price.
- DeepSeek V4.1 prices and peak windows; Groq and OpenRouter model prices.
- Local-model memory figures and hardware cost.
- n8n Cloud, Make and Zapier prices.
- EC2 t4g Mumbai rates; Lightsail Mumbai transfer halving; DigitalOcean BLR1 $4/$6 plans; Oracle A1 cut and Indian-region capacity; Hetzner and Contabo India; E2E and Utho prices; ISP static-IP add-on prices; WhatsApp India rates.
- The 20 Nov 2026 NSE circular wording; Kite Connect specifics; the GitHub Actions dollar-credit switch; the ×1.21 GST and forex multiplier.

---

## 11. Sources (all accessed 2026-12-04)

**FX**
- CEIC, RBI reference rate: https://www.ceicdata.com/en/india/foreign-exchange-rate-reserve-bank-of-india/foreign-exchange-rate-rbi-reference-rate-us-dollars
- FXStreet: https://www.fxstreet.com/news/rbi-set-to-raise-interest-rates-in-december-with-hike-size-in-focus-202612040030

**Claude**
- Pricing (fetched): https://claude.com/pricing and https://claude.com/pricing/max
- Scheduled tasks: https://support.claude.com/en/articles/13854387-schedule-recurring-tasks-in-cowork
- Local MCP: https://support.claude.com/en/articles/10949351-getting-started-with-local-mcp-servers-on-claude-desktop
- Custom connectors: https://support.claude.com/en/articles/11175166
- Agent SDK with a plan: https://support.claude.com/en/articles/15036540-use-the-claude-agent-sdk-with-your-claude-plan
- India pricing news: https://www.businesstoday.in/technology/news/story/anthropic-introduces-india-pricing-for-claude-ai-plans-pricing-starts-at-542742-2026-07-14 and https://www.outlookbusiness.com/deeptech/claude-pro-now-costs-2000-in-india-as-anthropic-localises-subscription-pricing
- Consumer terms: https://www.anthropic.com/news/updates-to-our-consumer-terms
- API retention: https://privacy.claude.com/en/articles/7996866-how-long-do-you-store-commercial-api-data and https://platform.claude.com/docs/en/build-with-claude/api-and-data-retention

**ChatGPT**
- Pricing trackers: https://costgoat.com/pricing/chatgpt and https://aisubscriptioncomparison.com/pricing/chatgpt-india/
- Go launch: https://techcrunch.com/2025/08/18/openai-launches-a-sub-5-chatgpt-plan-in-india
- MCP: https://help.openai.com/en/articles/12584461-developer-mode-and-mcp-connectors

**Google subscriptions**
- AI Plus: https://blog.google/intl/en-in/company-news/technology/do-more-with-ai-for-less-google-ai-plus-now-in-india/
- AI Pro for students: https://www.digit.in/news/general/google-now-offering-gemini-ai-pro-plan-worth-rs-19500-free-to-indian-students-benefits-how-to-apply-and-more.html
- Gemini CLI quotas: https://geminicli.com/docs/resources/quota-and-pricing

**OpenAI API**
- Pricing: https://developers.openai.com/api/docs/pricing
- GPT-6 Luna: https://developers.openai.com/api/docs/models/gpt-6-luna.md
- GPT-6.2 Astra launch coverage: https://betanews.com/article/gpt-6-2-astra-api-pricing/
- Data policy: https://developers.openai.com/api/docs/guides/your-data

**Gemini API**
- Pricing: https://ai.google.dev/gemini-api/docs/pricing
- What's new in Gemini 3.6: https://ai.google.dev/gemini-api/docs/generate-content/whats-new-gemini-3.6
- Gemini 3 developer guide: https://ai.google.dev/gemini-api/docs/gemini-3
- Terms: https://ai.google.dev/gemini-api/terms
- Third-party pricing: https://www.morphllm.com/gemini-api-pricing
- Free-tier forum thread: https://discuss.ai.google.dev/t/gemini-3-8-flash-free-tier-20-rpd-is-too-limited-for-practical-evaluation/180609

**DeepSeek**
- Pricing: https://benchlm.ai/deepseek/api-pricing and https://aimlapi.com/blog/deepseek-api-pricing
- Peak windows: https://www.getaiperks.com/en/ai/deepseek-api-pricing-2026
- Privacy policy: https://cdn.deepseek.com/policies/en-US/deepseek-privacy-policy.html

**Open-weight hosts**
- Groq rate limits: https://console.groq.com/docs/rate-limits
- Groq pricing (third-party): https://plugsky.com/articles/groq-pricing
- Together announcement: https://www.together.ai/blog/announcing-the-availability-of-openais-open-models-on-together-ai
- OpenRouter: https://openrouter.ai/qwen/qwen3.8-27b:free, https://openrouter.ai/docs/guides/features/privacy-and-logging and https://openrouter.ai/docs/guides/privacy/zero-data-retention

**Local models**
- https://dev.to/jovan_chan_9500711396d4e6/gpt-oss-20b-for-local-ai-in-2026-225-toks-on-rtx-4090-the-128k-context-trap-and-which-gpu-you-53ij
- https://www.microcenter.com/site/mc-news/article/can-your-pc-run-gpt-oss-ai.aspx
- https://www.developersdigest.tech/blog/how-much-vram-local-llm-2026

**Automation**
- n8n license: https://docs.n8n.io/n8n-community-license/sustainable-use-license and https://docs.n8n.io/n8n-community-license/community-license/license-faq
- n8n pricing (third-party): https://spiritt.ai/resources/guides/n8n-pricing
- Make vs Zapier: https://zapier.com/blog/make-com-pricing/
- GitHub Actions billing: https://docs.github.com/en/billing/concepts/product-billing/github-actions
- GitHub cron reliability: https://hackernoon.com/your-github-actions-cron-job-can-disappear-without-failing

**Hosting**
- Lightsail: https://aws.amazon.com/lightsail/pricing and https://docs.aws.amazon.com/lightsail/latest/userguide/amazon-lightsail-bundles.html
- Lightsail third-party guide: https://cloudburn.io/blog/amazon-lightsail-pricing
- AWS public IPv4 charge: https://aws.amazon.com/blogs/aws/new-aws-public-ipv4-address-charge-public-ip-insights
- EC2 t4g prices (aggregators): https://pcr.cloud-mercato.com/providers/aws/flavors/t4g.small/pricing and https://pcr.cloud-mercato.com/providers/aws/flavors/t4g.micro/pricing
- Oracle Always Free: https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm
- Oracle free-tier cut: https://infoq.com/news/2026/07/oracle-cloud-free-tier-limits/
- DigitalOcean: https://www.digitalocean.com/pricing and https://www.digitalocean.com/pricing/droplets
- India VPS comparison: https://valebyte.com/en/blog/cheap-vps-in-india-mumbai-2026-price-comparison/
- Contabo India: https://contabo.com/en-us/locations/india
- E2E listings: https://www.whtop.com/plans/e2enetworks.com/91725
- ISP static IP: https://sarathifiber.com/static-ip-in-india-jiofiber-airtel-2026/, https://techenclave.com/t/act-fibernet-provide-static-ip/419810 and https://www.marketcalls.in/market-regulations/how-to-get-a-static-ip-in-india-for-algo-trading-compliance.html

**Regulation**
- Zerodha: https://zerodha.com/z-connect/business-updates/explaining-the-latest-sebi-algo-trading-regulations
- NSE FAQ: https://nsearchives.nseindia.com/web/sites/default/files/inline-files/FAQ_Retail_Algo_03112025_NSE.pdf
- Angel One on the Nov 2026 circular: https://www.angelone.in/news/market-updates/nse-limits-static-ip-access-in-retail-algo-trading-sets-penalties-for-brokers
- NSE circular PDF (not read): https://nsearchives.nseindia.com/content/circulars/INVG69289.pdf

**Notifications**
- Telegram: https://core.telegram.org/bots/faq
- WhatsApp: https://developers.facebook.com/docs/whatsapp/pricing and https://www.ibtimes.co.in/whatsapp-business-messages-become-paid-october-1-india-prices-rules-what-changes-906727
