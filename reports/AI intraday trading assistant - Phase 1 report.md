# AI-Powered Intraday Trading Assistant — Phase 1 Report

**Research, analysis and system design**
Date: 4 December 2026
Status: **Awaiting your approval. Nothing has been built, no accounts opened, no subscriptions bought, no orders placed.**

Companion files:
- Requirements (living document): `trading_assistant/REQUIREMENTS.md`
- Detailed research notes, with sources and verified/unverified tags: `research_notes/AI intraday trading assistant/`
  - `broker_and_regulation.md`: Angel One SmartAPI, SEBI/NSE/MCX rules, lot sizes, transaction costs, data licensing
  - `crypto_btcusd.md`: Exness legality, Indian crypto venues, tax, crypto MCPs
  - `mcp_ecosystem.md`: broker, TradingView, data, news, Python, backtesting and database MCP servers
  - `ai_models_hosting_costs.md`: AI model prices, subscriptions, hosting with a static IP, token budgets

> **How to read the evidence.** Some official sites (Angel One, SEBI, NSE, MCX, several vendors) could not be fetched directly from this research environment. Where that happened, facts come from search extracts of the official pages, from public source code, or from secondary sources. The research notes tag each claim **[V] verified**, **[PV] partly verified** or **[U] unverified**. Items that must be re-confirmed before Phase 2 are listed in §M.4.

---

## Executive summary

1. **Build a research and decision-support system first, not a trading bot.** You have no fixed strategy yet. No AI model can supply an edge. One has to be found in rules that are backtested after costs and then paper-traded. SEBI's August 2026 study found that **87.7% of individual F&O traders lost money in FY26**; about 92% of those losses came from options.
2. **AI belongs at the edges, not in the trading loop.** Indicators, signals, position sizing, risk limits and order validation are plain deterministic Python. The AI writes the pre-market brief, the end-of-day journal review and the weekly performance review, and helps with strategy research. It never decides size and never places an order.
3. **One AI provider is enough.** The Claude API, pay as you go, costs about **₹250–800/month** for this workload. No ChatGPT, Gemini or Claude subscription is needed; a subscription alone would cost more than the whole API bill.
4. **No MCP server belongs in the order path.** Angel One has no official MCP server. The community ones store your TOTP secret in plaintext and expose unguarded order tools. MCP is used only for read-only research and review.
5. **The 2026 regulations shape the design:**
   - Since 1 April 2026, Angel One accepts API orders only from a registered static IP.
   - Since 20 November 2026 (NSE) and 25 November 2026 (MCX), static-IP API access requires a signed "tech-savvy self-built algo" undertaking. Every API order counts as an algo order, approved or not.
   - Algo orders must be limit orders.
   - **Recommendation:** start with *semi-automatic, manual execution*. The system proposes and you place the order in the Angel One app. One-tap API execution comes later, and only if paper trading justifies it.
6. **Two items in your current scope must change:**
   - **Exness is on RBI's Alert List** of unauthorised forex platforms. Indian residents trading margined CFDs with it are exposed to FEMA/LRS action. The system will not integrate with Exness. The compliant BTCUSD alternative is **Delta Exchange India**: INR-funded, says it is FIU-registered, and has an official API and a testnet.
   - **NSE/BSE currency derivatives** require a genuine underlying forex exposure (RBI rule, restated by NSE in March 2026). Speculative intraday currency trading is out of scope.
7. **Recommended architecture:** *Balanced* (Option B), built in stages.
   - It starts on your own PC at near-zero cost.
   - It moves to a ₹550–760/month AWS Lightsail server in Mumbai once forward paper trading begins.
   - **Expected all-in running cost: about ₹800–1,500/month,** about 0.4–0.75% of your capital per month. The advanced multi-agent design (Option C) would cost ₹9,500–16,000/month, which your capital cannot justify.

---

## A. Understanding of your trading requirements

| Area | What you told me | What it means for the design |
|---|---|---|
| Market / exchange | NSE index options; MCX commodities / currency; BTCUSD | Three venues with different hours: NSE 09:15–15:30 (F&O closes 15:40 since Aug 2026 [V], re-confirm); MCX 09:00–23:55 in the current US-winter session [V]; crypto 24×7 |
| Instruments | Index options; MCX contracts; BTCUSD | **Currency derivatives dropped** (underlying-exposure rule). MCX should use mini/micro contracts. BTCUSD moves to a compliant venue |
| Style | Intraday | All positions flat by close: NSE by about 15:15; MCX by the trader's chosen cut-off; BTC by a chosen daily cut-off (24×7 market) |
| Strategy | None fixed yet | Phase 2 starts with a research and backtesting toolkit. No live trading until a strategy passes the validation gates (§K) |
| Timeframes | 30 min – 1 h, and above | Few decisions a day, so AI latency of seconds is irrelevant and AI costs stay low. The trade-off is that a 1 h intraday strategy produces few signals, so statistical validation takes months |
| Risk rules | Not yet defined | Proposed defaults in §O for your approval |
| Capital | Under ₹2 lakh | Option buying (defined risk) is realistic. Futures and option selling need about ₹1–1.5 lakh+ margin per Nifty lot [U] and carry undefined risk. Monthly tool cost must be tiny |
| Broker / API | Angel One (SmartAPI, free) | Good free data. Constraints: static IP for orders, daily TOTP login, no history for expired F&O contracts, SDK quality issues (§D) |
| Existing tools | TradingView free | Keep it for human charting only. Webhook alerts need a paid plan and are not needed: signals come from our own engine |
| Automation | Semi-automatic (approve each order) | Approval via Telegram buttons; staged path from manual execution to one-tap API execution (§G) |
| BTCUSD venue | Exness | **Not compliant for an Indian resident.** Replace with Delta Exchange India, or drop BTC |

Open items you still need to answer (Python comfort, time available during market hours, risk limits and so on) are in §O and in `REQUIREMENTS.md` §4.

---

## B. The AI and MCP ecosystem: what exists today (December 2026)

**AI models (prices per million tokens, input/output; USD).** Prices in the table are from Anthropic's and OpenAI's official pricing pages; Gemini's are from search extracts.

| Class | Anthropic | OpenAI | Google | Notes |
|---|---|---|---|---|
| Small / fast | Claude Haiku 5.5: 0.10 / 0.50 | GPT-6 Luna: 0.10 / 0.50 | Gemini 3.5 Flash-Lite: 0.30 / 2.50 [U] | Summarising and formatting |
| Mid | Claude Sonnet 5.5: 2 / 10 | GPT-6.2 Sol: 2 / 10 | Gemini 3.8 Flash: 0.75 / 3.75, rising to 1.50 / 7.50 in 2027 [U] | Analysis, reviews, research help |
| Flagship | Claude Opus 5.5: 4 / 20 | GPT-6.2 Astra: 8 / 40 | Gemini 4 Argon: 4 / 20 [U] | Deep reasoning; rarely needed here |
| Open-weight | — | gpt-oss-120b via Groq/Together ≈ 0.15 / 0.60 [U] | — | Cheap but weaker at tool use. Groq's free tier caps at 8K tokens/min |
| Avoid | DeepSeek V4.1 | | | Data stored in China; the privacy policy lists training as a purpose |

Consumer plans (India):

| Plan | Price | Notes |
|---|---|---|
| Claude Pro | $20 (verified); ₹2,399/month in India [U] | Local MCP servers work only in Claude Desktop on your machine; scheduled tasks are time-based, not event-triggered |
| ChatGPT | Go ₹399; Plus ₹1,999 [U] | |
| Google AI Pro | ₹1,950 [U] | |

None of these plans is needed.

**MCP servers: what is actually usable for you.**

| Category | Best candidate | Verdict |
|---|---|---|
| Angel One broker | None official. Community servers (pyalgobot, ameernoufil, bhavesh0009 and others, 0–a few stars) | **Avoid.** TOTP secret stored in plaintext (2FA becomes one factor); order tools have no confirmation gate; most are tiny and new. API orders must come from the static IP anyway |
| Other Indian brokers | Zerodha Kite MCP (hosted: read-only except GTT); Upstox and FYERS (read-only); Dhan (can trade, with consent) | Useful only if you held those accounts. Not needed |
| Exchange data | **NSE official MCP** (mcp.nseindia.in, launched about Oct 2026 [V]): end-of-day bhavcopy plus cash market delayed 1–3 min; free; no login | **Use for research and pre-market context.** It has no F&O, no option chain and no MCX. Its terms bar commercial use and AI training |
| TradingView | No official MCP. Community ones scrape, drive a logged-in browser or need cookies or your password | **Avoid.** TradingView's terms prohibit automated data collection and escalate to bans |
| Financial data | Alpha Vantage, Twelve Data, EODHD (official MCPs) | Optional. NSE coverage is doubtful or paid (EODHD from about $20/month [U]). Not needed initially |
| News / calendar | No useful India news MCP. RBI press-release RSS and NSE announcements are free and official | A 20-line Python poller is enough. Trading Economics and Finnhub calendars cost too much |
| Python execution | Claude's server-side code execution (no internet access; 1,550 free container-hours/month); jupyter-mcp-server | Use for research analysis, sandboxed with no broker credentials |
| Backtesting | No credible MCP | Not needed: the AI writes and runs normal Python backtests |
| Database / journal | DuckDB/MotherDuck MCP (read-only, over a *copy* of the journal); Google MCP Toolbox for Databases | Use read-only for reviews. **Avoid** the archived reference SQLite/Postgres servers (SQL injection, unpatched) |
| Crypto | Delta Exchange official MCP (beta); CoinGecko official MCP | Delta's MCP places orders whenever the key can trade, has no confirmation or caps, and includes a no-argument "close all positions" tool. **Read-only key only**, or don't use it |

---

## C. Comparison of AI models

**Evaluation for this use case** (event-driven summaries and reviews; not real-time decisions):

| Criterion | Claude (API) | OpenAI (API) | Gemini (API) | Open-weight (hosted or local) |
|---|---|---|---|---|
| Reasoning quality for financial analysis | Excellent (Sonnet/Opus); good (Haiku) | Excellent (Sol/Astra); good (Luna) | Good to excellent | Adequate; weaker on long, multi-step analysis |
| API cost for this workload (below) | ₹35 (Haiku) / ₹550–800 (Sonnet) / ₹1,300–1,600 (Opus) | Similar at the same tier; Astra is 2× Opus | Flash-Lite ≈ ₹150; Flash ≈ ₹500 | ≈ ₹50–100 hosted; local needs a ₹60k–1.5 lakh GPU/RAM box |
| Tool calling | Excellent; strict schemas, structured outputs | Excellent | Good | Variable |
| MCP compatibility | Native (Claude Desktop, Claude Code, API MCP connector) | Supported; full MCP in ChatGPT is mainly on business plans [U] | Gemini CLI supports MCP | Via client frameworks |
| Context window | 1M tokens | Up to ~1M | 1M+ | 32K–128K typical |
| Latency | Seconds; fine for 30 min+ bars | Seconds | Seconds | Groq is very fast; local depends on hardware |
| Reliability | Production-grade; retries built into the SDK | Production-grade | Production-grade | Hosted: varies by provider |
| Data privacy | API data not used for training by default; ~30-day retention | Same by default | **Free tier: prompts used for training and may be human-reviewed** [V]; paid tier is not | Local is best; hosted depends on provider |
| Fit with existing tooling | This project is being built in Claude Code; same SDK and prompts end to end | Separate SDK | Separate SDK | Most setup effort |

**Estimated monthly LLM cost, by model.** Workload assumed:

| Task | Input / output tokens | Frequency per month |
|---|---|---|
| Pre-market brief | 15K / 2K | 22 |
| Trade-proposal commentary | 5K / 0.8K | ~88 (4 a day) |
| End-of-day review | 20K / 3K | 22 |
| Weekly review | 60K / 5K | 4 |
| Ad-hoc research sessions | 30K / 4K | 10 |

INR at ₹92/USD; "all-in" adds 18% GST and a card forex fee (×1.21).

| Model | USD/month | ₹ all-in | Comment |
|---|---|---|---|
| Claude Haiku 5.5 only | ≈ $0.30 | ≈ ₹35 | Enough for briefs and commentary; thinner for strategy critique |
| **Claude Sonnet 5.5 only** | ≈ $5.90 (+ ~20% reasoning tokens) | **≈ ₹650–800** | Simplest; strong at reviews and research |
| Haiku 5.5 for brief and commentary, Sonnet 5.5 for reviews and research (batched) | ≈ $2.25–3.35 | ≈ ₹250–375 | Cheapest high-quality mix; one provider, two model IDs |
| Claude Opus 5.5 only | ≈ $11.80+ | ≈ ₹1,300–1,600 | Not needed at this volume |
| GPT-6.2 Sol only | ≈ $5.90 | ≈ ₹650–800 | Same price as Sonnet; no advantage for this project |

**Conclusion: one provider is sufficient.**
- A second AI subscription or provider adds cost and a second set of prompts and keys, with no capability this workload needs.
- Recommendation: start with **Claude Sonnet 5.5** for everything. Measure output quality on real briefs and reviews, then move the routine brief and commentary to **Haiku 5.5** if quality holds, which cuts the bill to roughly ₹250–375.
- Optionally use **Opus 5.5 for the weekly review only** (about +₹60/month).
- The final choice of model is yours (§O).

---

## D. Comparison of trading integrations (broker, data, MCP)

| Integration | Official? | Cost | Data freshness | Can place orders? | Security notes | Use? |
|---|---|---|---|---|---|---|
| **Angel One SmartAPI** (REST + WebSocket 2.0) | Official | ₹0 [V] | Real-time WebSocket (3 connections × 1,000 tokens [PV]); historical candles, max days per request: 30 (1 min) to 400 (1 h) to 2,000 (1 day) [PV] | Yes, from the registered static IP only [V] | Daily TOTP login; one API key per app; rate limits per client code | **Yes: primary NSE/MCX data, later orders** |
| `smartapi-python` SDK v1.5.5 | Official | Free | — | — | **Issues found in the source code:** TLS certificate checks off on WebSockets; hardcoded public IP; calls api.ipify.org on import; last commit May 2025 | **No.** Write a thin client, using OpenAlgo's Angel module as a reviewed reference |
| OpenAlgo (marketcalls/openalgo) | Open source (AGPL), active (commit 4 Dec 2026) | Free | Via the broker | Yes, with read-only mode, approval and audit logs | Large codebase means a larger attack surface | Reference implementation; alternative broker layer (§O) |
| Angel One community MCPs | Community | Free | Via the broker | Yes, ungated | Plaintext TOTP secret | **No** |
| NSE official MCP | Official | Free | End-of-day; cash delayed 1–3 min | No | Read-only; non-commercial terms | **Yes, research only** |
| NSE bhavcopy archives; `jugaad-data`, `nsepython` | Official files / community libraries | Free | End-of-day | No | Scraping; breaks often; NSE terms restrict automated access | Fallback only |
| **Delta Exchange India API** (`delta-rest-client`, REST/WebSocket) | Official | Free; fees 0.02% maker / 0.05% taker + GST | Real-time; candles up to 2,000 per request | Yes; trading keys must be IP-whitelisted | Read-only keys possible; India testnet available | **Yes, if BTC stays in scope** |
| Delta official MCP (beta) | Official | Free | Real-time | Yes, ungated, including "close all" | — | Read-only key only, or not at all |
| Binance public data dumps; CoinGecko | Official public data | Free | Historical / near-real-time | No | — | **Yes, BTC backtest data** |
| Exness (MT4/MT5 only, no public API) | — | — | — | — | RBI Alert List; FEMA/LRS exposure; Windows-only MetaTrader5 package | **No** |
| TradingView (free) | Official | Free | Real-time charts | No | — | Human charting only |
| Telegram Bot API | Official | Free | — | — | Restrict the bot to your chat ID; long polling means no inbound port | **Yes: alerts and approvals** |

**The biggest data gap:**
- Angel One does **not** provide history for **expired F&O or commodity contracts** [V], so option strategies cannot be backtested from Angel data.
- Mitigation:
  1. Backtest signals on the underlying index, which has plenty of history.
  2. Model option P&L with conservative assumptions (premium move ≈ delta × index move, with slippage and costs).
  3. **Archive option-chain snapshots and candles daily from the first day of Phase 2.**
  4. Treat forward paper trading on live option quotes as the real test.
- A paid historical options dataset is optional (§O). MCX futures have the same expired-contract gap.

---

## E. Three proposed system architectures

### Option A — Minimal-cost ("laptop assistant")

```
Your PC (during market hours)
 ├─ Python app: data collector → indicators → strategy rules → risk checks
 ├─ SQLite/Parquet journal and archive
 ├─ Telegram bot: proposals and alerts (you place orders manually in the Angel One app)
 └─ Claude API (Haiku 5.5): pre-market brief and end-of-day summary only
Research: free Claude/ChatGPT chat tiers + Python backtests run locally
```

- **Can do:** backtesting, signal alerts, journaling, simple AI summaries, paper trading while the PC is on.
- **Cannot do:** API order placement (no static IP), or reliable all-day data archiving if the PC sleeps. It is fragile for the MCX evening session and 24×7 BTC.

### Option B — Balanced (recommended)

```
Stage 1 (research):  your PC, ₹0 hosting
Stage 2+ (paper and later): AWS Lightsail Mumbai, 1 GB, with free static IPv4
 ├─ collector service (Angel WebSocket + Delta WebSocket) → Parquet archive (option chains every 15 min)
 ├─ bar builder → indicator engine → strategy engine (rules from approved research)
 ├─ risk engine (deterministic, independent, hard limits) ── reject → journal
 ├─ proposal service → Telegram (Approve / Reject, expires in N min)
 ├─ execution adapter: paper → manual-confirm → (later, optional) API LIMIT orders
 ├─ position monitor + broker-side stop orders + kill switch
 ├─ journal (SQLite) + audit log (append-only)
 ├─ AI analyst (Claude API): brief, proposal commentary, end-of-day and weekly review; read-only inputs
 └─ dashboard (Streamlit) over an SSH tunnel; no public ports
Interactive research: Claude Code / Claude Desktop + read-only MCPs (NSE MCP, DuckDB over a journal copy)
```

### Option C — Advanced multi-agent

```
Managed or hosted multi-agent system (Chief, Market, Strategy, Research, Risk, Execution, Performance agents)
 + n8n self-hosted (2 GB VPS) for orchestration
 + TradingView paid plan (webhooks) + paid market/news/options data
 + Opus-class models for several agents + a Claude Pro subscription for interactive work
 + Postgres + Grafana
```

**Comparison:**

| Criterion | A. Minimal | B. Balanced | C. Advanced |
|---|---|---|---|
| Initial development effort | ~2–3 weeks | ~6–8 weeks, staged | ~12+ weeks |
| Monthly running cost | **₹0–150** | **₹800–1,500** | **₹9,500–16,000** |
| Running cost as % of ₹2 lakh capital per month | ≤0.1% | 0.4–0.75% | 5–8% |
| AI token usage | Very low | Low; event-driven | High; agents talk to each other |
| Market-data cost | ₹0 | ₹0 (optional one-off options dataset) | ₹2,000–5,000+ [U] |
| Broker integration cost | ₹0 | ₹0 | ₹0 |
| Hosting | Your PC | Lightsail ₹550–760 | 2 GB VPS ₹1,300 + more |
| Maintenance | Low | Moderate | High |
| Reliability | Low (PC uptime, home internet) | Good (cloud server; broker-side stops) | Good, but many moving parts |
| Scalability | Low | Adequate for one trader | High (more than needed) |
| Security | Moderate (credentials on a personal PC) | Good (hardened server, no inbound ports, approval gate) | Hard (many credentials and agents; larger prompt-injection surface) |
| Complexity | Low | Moderate | High |
| Can place API orders | No | Later, optionally (static IP) | Yes |

**Verdict:** **B.** A cannot run unattended through the MCX session or archive data reliably. C costs 10–20× more, which would demand an extra ~60–100% annual return just to pay for itself, and adds agents that duplicate work deterministic code does better.

---

## F. Detailed cost comparison (monthly, INR, December 2026)

USD at ₹92; USD-billed services shown including 18% GST and a ~2–3% card forex fee.

### F.1 Fixed subscriptions

| Item | A | B | C | Notes |
|---|---|---|---|---|
| Hosting | ₹0 | ₹543 (Lightsail $5, 0.5 GB) – ₹760 ($7, 1 GB) | ₹1,303 (2 GB) | Lightsail static IPv4 is free while attached; AWS advertises 3 months free on these plans [PV]. Oracle Always Free reclaims idle machines, so use it for development only |
| Angel One SmartAPI | ₹0 | ₹0 | ₹0 | [V] |
| TradingView | ₹0 | ₹0 | ~₹1,000–1,200 (Essential, for webhooks) [U] | |
| AI subscription | ₹0 | ₹0 | ₹2,000–2,400 (Claude Pro) [U] | |
| Market / news data | ₹0 | ₹0 | ₹2,000–5,000+ [U] | |
| Notifications | ₹0 | ₹0 (Telegram) | ₹0–51 (WhatsApp Business) | |

### F.2 Variable API costs

| Item | A | B | C |
|---|---|---|---|
| LLM tokens | ₹35–100 (Haiku) | ₹250–800 (Haiku/Sonnet mix, or Sonnet only) | ₹3,000–6,000 (several agents, Opus) [estimate] |
| Claude code execution (research) | ₹0 | ₹0 (within free hours) | ₹0–200 |

### F.3 Totals

| | A | B | C |
|---|---|---|---|
| **Typical monthly total** | **₹0–150** | **₹800–1,500** | **₹9,500–16,000** |

### F.4 Optional and one-off expenses

- A historical Nifty options dataset for backtesting (vendor quote needed; price unverified). This is the one purchase worth considering, and only after Stage 1.
- Home broadband static-IP add-on, ₹250–600/month [U]: an alternative to the cloud server, but less reliable.
- A Chartered Accountant's written opinion on crypto-futures taxation, if BTC stays in scope (one-off).

### F.5 Hidden costs: these dominate the tool bill

| Hidden cost | Size |
|---|---|
| **Trading costs per Nifty option round trip** (1 lot, ₹100→₹110 premium) | ≈ **₹64** (₹20 brokerage per order, STT 0.15% on the sell side, exchange 0.03553%, GST, stamp duty). That is ≈ ₹0.98 per unit to break even [V/PV] |
| At 3 round trips a day | ≈ ₹4,200/month, **≈ 2.1% of capital per month** before any slippage |
| BankNifty / Sensex lot | ≈ ₹70 / ₹57 per round trip |
| MCX Crude Oil Mini / Natural Gas Mini | ≈ ₹57–60 per round trip; Gold Petal is barely tradable (≈ ₹49 of costs against a ₹50 move) [PV/U] |
| BTCUSD on Delta | ≈ 0.118% of notional per round trip (taker + GST), ≈ ₹8 per 0.001 BTC contract, plus funding payments |
| Crypto tax (worst case) | 30% flat tax on gains with **no set-off of losses**; treatment of futures is unresolved. Get a CA's written opinion |
| Your time | Daily TOTP login, approvals, weekly review |

**Break-even arithmetic:** with ₹1,000/month of tools plus 1–3 option round trips a day, a strategy must earn about **1.2–2.6% of capital per month (≈15–31% a year) just to break even**. This is why trade frequency must be low and the edge proven before going live.

---

## G. Recommended architecture and justification

**Recommended: Option B (Balanced), delivered in four stages with explicit gates:**

| Stage | Where it runs | What it does | Gate to the next stage |
|---|---|---|---|
| **1. Research** | Your PC | Data download and daily archiving, indicator library, backtesting with full costs, AI-assisted strategy research | A written strategy specification that passes the backtest criteria (§K) |
| **2. Forward paper trading** | Lightsail Mumbai | Live signals, risk engine, Telegram proposals, simulated fills on live quotes, journal, end-of-day and weekly AI reviews | ≥ 60 paper trades or ≥ 3 months; results consistent with the backtest; zero risk-engine breaches |
| **3. Semi-auto, manual execution** | Lightsail | You approve on Telegram, place the **limit** order in the Angel One app, and the system reconciles fills (read-only) and monitors exits | ≥ 1 month of clean operation at minimum size |
| **4. Semi-auto, one-tap API execution** (optional) | Lightsail (registered static IP) | On Approve, the executor sends LIMIT + stop-limit orders with an idempotency key | Your explicit written authorisation, the "tech-savvy" undertaking signed with Angel One, and every §N safety test passed |

**Why this design:**
- **Cost:** about ₹0 in Stage 1 and about ₹800–1,500/month after that; 10–20× cheaper than Option C.
- **Matches your situation:** no strategy yet, so the system is built around research and validation; slow timeframes, so event-driven AI is cheap.
- **Regulation:** Stages 1–3 send no API orders, so no static IP, algo tag or undertaking is needed until you choose Stage 4.
- **Safety:**
  - The risk engine is deterministic and independent; the AI cannot size or send orders.
  - Broker-side stop orders protect positions even if the server fails.
  - No MCP server or news text can reach an order tool.
- **Simplicity:** one Python application, one database, one AI provider and one notification channel. The "agents" in your brief (market analyst, risk manager and so on) become **modules and prompts, not separate AI agents**.

---

## H. Complete technical stack

| Layer | Choice | Why / notes |
|---|---|---|
| Language / runtime | Python 3.12, `uv` for environments | Standard for quant work |
| Data handling | pandas / polars, numpy | |
| Storage | **Parquet** files (candles, option-chain snapshots) queried with **DuckDB**; **SQLite** for journal, orders and audit log | Zero cost, no server, easy backups |
| Indicators | Own small, unit-tested module (EMA, RSI, ATR, VWAP, Supertrend, Bollinger, etc.), checked against reference values | Avoids heavy or unmaintained dependencies; few indicators needed |
| Backtesting | **vectorbt** (open source) for parameter sweeps + a small custom event-driven simulator for options and intraday rules with full costs and slippage | No backtesting MCP needed. backtrader is unmaintained (last push Aug 2024) |
| Broker (NSE / MCX) | Thin custom SmartAPI client (REST + WebSocket 2.0) with TLS verification on, retries with backoff, re-connects and order-book reconciliation after timeouts | Fixes the official SDK's issues. OpenAlgo's Angel module as reference |
| Crypto (if kept) | Delta Exchange India REST/WebSocket (`delta-rest-client` or raw), India endpoints and testnet | ccxt's `delta` connector points at the global servers, not India |
| Scheduling | APScheduler inside a systemd service | n8n not needed |
| Notifications and approvals | Telegram Bot API (`python-telegram-bot`), long polling, restricted to your chat ID | Free; no inbound port |
| AI | Anthropic Python SDK, Claude API (Sonnet 5.5, optionally Haiku 5.5); structured outputs; prompt caching; Batch API for end-of-day and weekly reviews | Event-driven only |
| MCP (research only) | NSE official MCP; DuckDB MCP in read-only mode over a journal copy; optionally a small in-house read-only MCP exposing backtest results | No broker or order MCP |
| Dashboard | Streamlit, reached through an SSH tunnel (or Tailscale, free) | Never exposed publicly |
| Hosting | AWS Lightsail Mumbai (Ubuntu LTS), static IPv4 | Needed from Stage 2; static IP needed only in Stage 4 |
| Secrets | `.env` outside the repo with `chmod 600`, or systemd credentials; never in git; TOTP entered daily (recommended) | See §J |
| Version control | Git, in a **private** repository | Your current repository is **public** (§J) |
| Testing | pytest; recorded market-data replays; fault-injection tests (API down, duplicate approval, stale data) | §N |

---

## I. Trading workflow diagram

```mermaid
flowchart TD
    subgraph DATA[Data layer — deterministic]
        WS[Angel One WebSocket / Delta WebSocket] --> COL[Collector + archiver<br/>Parquet: candles, option chains]
        HIST[Historical candles API] --> COL
        NEWS[RBI / NSE feeds, calendar] --> CTX[Context store]
    end

    COL --> BARS[Bar builder 30m / 1h]
    BARS --> IND[Indicator engine]
    IND --> STRAT[Strategy engine<br/>approved rules only]
    STRAT -- signal event --> RISK{Risk engine<br/>deterministic, independent}
    RISK -- reject + reason --> JRN[(Journal + audit log)]
    RISK -- pass: size, stop, target --> PROP[Proposal builder<br/>template + optional AI commentary]
    CTX --> AI[AI analyst — Claude API<br/>read-only inputs, no order tools]
    AI --> PROP
    PROP --> TG[Telegram: Approve / Reject<br/>expires after N minutes]
    TG -- reject / timeout --> JRN
    TG -- approve --> MODE{Execution mode}
    MODE -- Stage 2 --> PAPER[Paper broker<br/>live quotes + slippage + costs]
    MODE -- Stage 3 --> MAN[You place LIMIT order in Angel One app<br/>system reconciles read-only]
    MODE -- Stage 4, optional --> EXE[Executor on static IP<br/>LIMIT + SL-limit, idempotency key]
    PAPER --> MON[Position monitor]
    MAN --> MON
    EXE --> MON
    MON -- exit / stop / time cut-off --> JRN
    KILL[Kill switch: /kill, daily loss lock,<br/>Angel One app] -.-> MON
    KILL -.-> MODE
    JRN --> EOD[End-of-day review — AI]
    JRN --> WK[Weekly performance review — AI]
    WK --> RES[Strategy research loop<br/>backtests, parameter review]
    RES -. new rule version after approval .-> STRAT
```

**A trading day (NSE example):**

| Time | Step |
|---|---|
| 08:45 | You send the 6-digit TOTP to the bot; the system logs in, checks the session, loads instruments and margins |
| 09:00 | Pre-market brief (AI): global cues, events (e.g. RBI policy), yesterday's journal, today's risk budget |
| 09:15–15:15 | The engine evaluates each closed 30 m / 1 h bar. Only a valid signal that passes risk checks produces a Telegram proposal; you approve or reject. Monitoring and stop/target alerts run continuously |
| 15:15 | Hard square-off rule for open intraday positions |
| 15:45 | Archive the day's data; end-of-day AI review of trades, rejected signals and rule adherence |
| Evening | The MCX session follows the same loop with its own cut-off; the session is logged out before the next trading day (exchange rule) |

---

## J. Security and risk assessment

### J.1 Regulatory requirements (India, as of December 2026)

| Rule | Effect on this system | Status |
|---|---|---|
| SEBI retail algo framework (circular 4 Feb 2025) and exchange implementation | Every API order is an algo order with a standard algo tag, approved or not. No registration needed below 10 orders/second per exchange per client; Angel One enforces 10/s | [V/PV] |
| Static IP (Angel One, since 1 Apr 2026) | Place, modify and cancel orders and GTT orders only from the registered primary static IP. Quotes, history and WebSocket don't need it | [V] |
| NSE 20 Nov 2026 / MCX 25 Nov 2026 | Static-IP API access only for "tech-savvy" clients running self-built algos on their own systems. **You sign an undertaking accepting losses from your own algo logic and giving up the exchange grievance route for those losses** | [V] NSE; [PV] MCX |
| Limit orders only for algo orders; no IOC/market orders in commodities | Executor uses LIMIT and stop-limit only | [V] |
| Session hygiene | API sessions must be logged out before the next trading day; one TOTP login each morning | [V] |
| Currency derivatives need an underlying exposure | Intraday currency speculation is excluded | [V] |
| Exness on RBI Alert List; LRS bars remitting margin offshore | No integration; you are advised to stop using it | [V-source]; re-check the RBI page |
| Crypto | FIU registration is anti-money-laundering only; 30% tax, 1% TDS on VDA transfers, no loss set-off; futures treatment unresolved | [V-source] |
| SEBI 8 May 2026 circular | Price data shared or used for education must lag 30 days, so **don't publish live signals or prices** (e.g. a public Telegram channel) | [V] |
| Data licensing | Personal use and local storage of broker data appear acceptable [PV]. Scraping TradingView or NSE pages breaches their terms, so the system won't do it | |

### J.2 Threats and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Stolen API key + PIN + TOTP secret | Full account takeover | Don't store the TOTP secret: enter the 6-digit code daily via Telegram. Secrets live in a `chmod 600` file outside the repo, never in git or logs. SSH keys only, firewall, unattended security updates, no inbound ports except SSH |
| **Public GitHub repository** | Strategy, capital details, and potentially config leaked | **Move this project to a private repository** (your decision). Add a pre-commit secret scan |
| AI hallucination or a wrong recommendation | Bad trade | The AI cannot create signals, set size or place orders; the deterministic risk engine decides; you approve every order |
| Prompt injection via news, filings or web text | Manipulated output | The AI analyst has no tools that can change state; news text is treated as data; no MCP mixes news and order tools |
| Bug produces duplicate or oversized orders | Large loss | Idempotency key per proposal; one order per approval; no automatic re-send after a timeout (reconcile with the order book first); quantity and premium hard caps; instrument allow-list |
| Server, internet or broker API outage while in a position | Unprotected position | Broker-side stop-limit placed immediately after entry (Stage 4) or by you (Stage 3); heartbeat alerts; you can always close in the Angel One app |
| Stale or missing data | False signals | Data-freshness check before every signal; no signal without fresh bars |
| Angel API errors (AB1004, WebSocket drops, rate limits) | Missed or failed actions | Backoff and retry, reconnect logic, request pacing under the documented limits, alerts to you |
| Runaway losses | Capital damage | Daily loss lock, consecutive-loss stop, weekly drawdown pause; `/kill` command; Angel One's own kill switch |
| Overfitting in research | Strategy fails live | Out-of-sample and walk-forward tests, few parameters, realistic costs, forward paper trading before live |
| Venue risk (crypto) | Loss of funds | Delta India; keep only working margin on the exchange; read-only keys for monitoring |

### J.3 Independent risk controls (proposed defaults, for your approval in §O)

These live in code outside any AI component and are unit-tested.

| Control | Proposed default |
|---|---|
| Max risk per trade | 1% of capital (≈ ₹2,000) |
| Max daily loss | 2% (≈ ₹4,000); no new trades after hitting it |
| Max trades per day | 3 (all markets) |
| Max open positions | 1 per market |
| Consecutive losses | Stop for the day after 2 consecutive losses |
| Weekly drawdown | 5% weekly drawdown pauses trading until the weekly review |
| Order rules | Option **buying** only; LIMIT orders only; liquidity filter (max bid-ask spread) |
| Time windows | No entries in the first 15 minutes or after 14:45 (NSE) |
| Event days | Configurable event-day blocks (e.g. RBI MPC announcement) |

---

## K. Development roadmap (Phase 2, after approval)

| Weeks | Steps (from your Phase 2 list) | Output |
|---|---|---|
| 1 | 1–3: environment, Claude API setup, research MCPs (NSE MCP, DuckDB read-only) | Repo skeleton, secrets handling, `.env` template, CI tests |
| 1–2 | 4: market data | SmartAPI thin client (read-only), historical downloader, **daily option-chain archiver**, Delta testnet data (if BTC kept) |
| 2–3 | 5: technical analysis | Tested indicator library, bar builder |
| 3–5 | 6 + 13: strategy engine + backtesting | Rule DSL/config, cost and slippage model, vectorbt sweeps, walk-forward reports; **AI-assisted research of 3–5 candidate strategies** |
| 4–5 | 7: risk engine | Deterministic limits, sizing, unit tests for every rule |
| 5–6 | 8, 11: proposals + journal | Telegram proposal and approval flow, SQLite journal, audit log |
| 6 | 9: broker read-only | Positions, orders, trade-book reconciliation |
| 6–7 | 10, 12: paper trading + analytics/dashboard | Paper broker on live quotes; Streamlit dashboard; end-of-day and weekly AI reviews |
| 7 → +3 months | 14–15: forward paper trading and evaluation | Stage-2 gate review |
| Later | 16: controlled live execution | Stage 3 (manual), then optionally Stage 4 (API), only with your written authorisation |

**Strategy validation criteria (proposed):**
- Positive expectancy after **all** costs and slippage, both in-sample and out-of-sample.
- Walk-forward stable.
- Profit factor > 1.3.
- Max drawdown < 15% of capital.
- ≥ 100 backtest trades across at least two market regimes (trending, range-bound, high-VIX).
- Forward paper results consistent with the backtest.

---

## L. Estimated development and monthly operating costs

| Item | Estimate |
|---|---|
| Development (Phase 2) | Built in Claude Code in this project; **no extra purchase required**. Your time: about 2–4 h/week for reviews and decisions, plus daily approvals once live |
| One-off (optional) | Historical options dataset (quote needed); CA opinion if BTC is kept |
| Stage 1 monthly | **₹0–150** (own PC + Claude API for briefs and research) |
| Stage 2–3 monthly | **₹800–1,500** (Lightsail ₹543–760 + Claude API ₹250–800); possibly lower for the first 3 months if the Lightsail free offer applies |
| Stage 4 monthly | Same as Stages 2–3; static IP included with Lightsail |
| Trading costs (not tool costs) | ≈ ₹57–70 per index option lot per round trip; ≈ ₹1,400–4,200/month at 1–3 trades a day |

---

## M. Potential problems and limitations

### M.1 Edge and markets

1. **There may be no tradable edge.** With no strategy yet, the honest outcome of research can be "don't trade this", and the system should make that visible rather than hide it. It is not a failure of the system.
2. **Options backtesting is approximate** until we have archived option data. Angel One provides no history for expired contracts.
3. **Intraday on 1 h bars gives few signals** (about 5–6 decision points per NSE session). Reaching statistical confidence takes months of paper trading. Using 1 h for direction and 15 m for entries can help (§O).
4. **Costs are large relative to capital:** about ₹64 per Nifty lot round trip; tax on crypto may be 30% with no loss set-off.
5. **MCX expired-contract history** is also missing; MCX backtests will be limited at first.

### M.2 Regulation, broker and AI

6. **Regulation changes frequently.** 2026 alone brought static IP, algo tags, eligibility undertakings and trading-hour changes. Stage 4 must be re-checked against the rules in force at the time.
7. **Angel One API quality:** SDK issues, intermittent errors and a daily TOTP login. The design absorbs these, but they remain friction.
8. **AI limits:** LLMs can be confidently wrong; that is why they are kept out of signal, sizing and order decisions.

### M.3 Research gaps

9. **Research gaps:** some facts are partly verified or unverified because of fetch restrictions (§M.4).

### M.4 To re-confirm before Phase 2 relies on it

- Angel One's per-endpoint rate limits and historical-data limits.
- Angel One's static-IP change policy (reportedly once a week).
- Current NSE F&O closing time.
- MCX margins and contract specifications.
- SEBI fee and stamp-duty rates.
- Delta Exchange India's FIU registration number and maximum leverage.
- Lightsail Mumbai transfer allowance and free-offer terms.
- Claude Pro India price (only relevant if you want a subscription).

---

## N. Implementation checklist (Phase 2 gates)

**Before writing code**
- [ ] Phase 1 approved, with answers to §O
- [ ] Project moved to a private repository (or confirmed acceptable as public, with no personal data)
- [ ] Secret-scanning pre-commit hook in place

**Stage 1: Research**
- [ ] Read-only Angel One data connection working (no order endpoints compiled in)
- [ ] Daily archiver running; data-quality checks
- [ ] Indicator library with unit tests
- [ ] Cost and slippage model reproduces the worked examples in §F.5
- [ ] Candidate strategy specs written in plain language, then in code; backtests with walk-forward
- [ ] Strategy passes the §K criteria, or the research report says it doesn't

**Stage 2: Paper trading**
- [ ] Lightsail server hardened (SSH keys, firewall, updates, no public ports)
- [ ] Risk engine: every limit has a passing test (limit hit, boundary, reset)
- [ ] Telegram approval: expiry, duplicate-tap protection, chat-ID restriction
- [ ] Failure tests: API down, WebSocket drop, stale data, server restart mid-position
- [ ] Kill switch tested
- [ ] ≥ 60 paper trades or 3 months; review against the backtest

**Stage 3: Manual live execution**
- [ ] Your explicit go-ahead
- [ ] Minimum size
- [ ] Trade-book reconciliation verified daily

**Stage 4: API execution (optional)**
- [ ] Your explicit written authorisation
- [ ] Static IP registered with Angel One
- [ ] Tech-savvy undertaking signed
- [ ] Rules re-checked
- [ ] LIMIT and stop-limit only
- [ ] Idempotency, no-resend and order-cap tests pass
- [ ] Emergency shutdown drill done

---

## O. Questions requiring your approval

Please reply with your choices (for example "1 yes, 2a, 3 Delta…"), or with the phrase **APPROVE PHASE 1 — START BUILDING** plus any changes.

**Scope and design**

1. **Architecture:** approve **Option B (Balanced), staged** as described in §G?
2. **Execution path:** start with *manual execution* (system proposes, you place the LIMIT order in the Angel One app) and consider API one-tap execution (Stage 4) only after paper trading succeeds? (Recommended.)
3. **BTCUSD:** (a) move to **Delta Exchange India**, beginning on its testnet, or (b) drop BTC for now? Either way the system will not connect to Exness, and I recommend you stop using it.
4. **Currency derivatives:** confirm they are dropped (underlying-exposure rule).
5. **First research focus:** (a) Nifty options, buying only (recommended), with BTC as a second track if kept; (b) also MCX from the start; (c) other?
6. **Option style:** buying only, or also defined-risk spreads? Selling naked options is not recommended at this capital.
7. **Timeframes:** use 1 h for trend/bias and 15–30 m for entry timing? Or strictly 30 m / 1 h?

**Risk and money**

8. **Risk defaults** in §J.3: accept, or give your own numbers.
9. **AI model:** Claude API with Sonnet 5.5 as the default (≈ ₹650–800/month), switching routine briefs to Haiku 5.5 if quality holds (≈ ₹250–375/month); Opus 5.5 only for the weekly review if you want it. No paid AI subscriptions. Approve?
10. **Hosting:** your own PC for Stage 1, then AWS Lightsail Mumbai (1 GB, ≈ ₹760/month) from Stage 2? Can your PC stay on during market hours for Stage 1?
11. **Options history:** archive-forward only (free, slower), or should I get quotes for a historical options dataset?

**Operations and security**

12. **Login security:** enter the TOTP code daily via Telegram (recommended), or store the TOTP secret on the server for automatic login (convenient, riskier)?
13. **Notifications:** Telegram for alerts and approvals?
14. **Repository:** this GitHub repository is **public**, so the requirements and research notes pushed today are visible to anyone. Move the project to a new private repository (I can create one in your account if you ask), or make this one private yourself?
15. **About you:**
    - How comfortable are you running Python?
    - How much time can you spend watching proposals during market hours (continuously, or a few check-ins)?
    - Which MCX products interest you (crude mini, natural gas mini, gold/silver minis)?

---

*Disclaimer: this report is a technical design and research summary, not investment, legal or tax advice. Backtested or paper-traded results do not guarantee future performance. Confirm regulatory and tax positions with Angel One, the exchanges and a qualified Chartered Accountant before trading live.*
