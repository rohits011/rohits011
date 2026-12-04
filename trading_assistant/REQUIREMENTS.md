# AI Intraday Trading Assistant — Project Requirements

Living document. Updated whenever a requirement is confirmed or changes.
Status: **Phase 1 (research and design). Nothing is built, no accounts opened, no orders placed.**

Last updated: 2026-12-04 (after Phase 1 research)

## 1. Confirmed by the trader

| # | Topic | Answer | Source |
|---|---|---|---|
| R1 | Markets / instruments | NSE index options; MCX commodities / currency derivatives; BTCUSD (currency derivatives proposed out of scope; see O3) | Trader, 2026-12-04 |
| R2 | Broker (NSE / MCX) | Angel One (SmartAPI) | Trader, 2026-12-04 |
| R3 | BTCUSD venue (current) | Exness (offshore CFD broker) — **legality under review, see §3** | Trader, 2026-12-04 |
| R4 | Automation target | Semi-automatic: the system scans and proposes with risk calculated; the trader approves every order | Trader, 2026-12-04 |
| R5 | Capital for intraday | Under ₹2 lakh | Trader, 2026-12-04 |
| R6 | Strategy maturity | No fixed strategy yet; the system must help research and test strategies | Trader, 2026-12-04 |
| R7 | Timeframes | 30 min – 1 hour, and above 1 hour (slower intraday, not scalping) | Trader, 2026-12-04 |
| R8 | Existing tools | TradingView (free plan) only; no paid AI subscription | Trader, 2026-12-04 |

## 2. Derived requirements (design consequences)

| # | Requirement | Derived from |
|---|---|---|
| D1 | Total running cost must stay very low; target ≤ ₹1,000–1,500/month all-in, so tools cost no more than about 0.5–0.75% of capital per month | R5 |
| D2 | No live execution until a strategy shows an edge after costs in a backtest **and** in forward paper trading | R6 |
| D3 | The first deliverable is a research, backtest and paper-trading system, not an execution bot | R6 |
| D4 | Latency of an LLM (seconds) is acceptable because decisions are made on 30 min+ bars; nothing needs tick-level reaction | R7 |
| D5 | Every order needs an explicit human approval step; the risk engine is deterministic and independent of any AI output | R4 |
| D6 | Must comply with the SEBI retail algo framework and Angel One's API rules (static IP and similar), as verified in Phase 1 | R2, R4 |
| D7 | Free TradingView means no webhook alerts (a paid feature); signals must come from our own Python engine | R8 |
| D8 | Small capital limits contract choice (NSE index option lot sizes, MCX mini/micro contracts); position sizing must reject trades the capital cannot carry | R1, R5 |

## 3. Open issues and risks

| # | Issue | Status |
|---|---|---|
| O1 | Exness is on RBI's Alert List of unauthorised forex platforms. LRS bars remitting margin to overseas counterparties. **The system will not integrate with Exness.** Compliant alternative: Delta Exchange India (INR-funded, says it is FIU-registered, official API and testnet) | Researched; awaiting trader's choice (report §O Q3) |
| O2 | Angel One accepts API orders only from a registered static IP (since 1 Apr 2026). NSE (20 Nov 2026) and MCX (25 Nov 2026) limit static-IP API access to "tech-savvy" self-built-algo clients who sign an undertaking. Every API order counts as an algo order; algo orders must be limit orders | Researched; design uses manual execution until Stage 4 |
| O3 | NSE/BSE currency derivatives require a genuine underlying forex exposure, so intraday speculation is excluded | Researched; awaiting confirmation (report §O Q4) |
| O4 | Angel One provides no history for expired F&O or MCX contracts, so option backtests are approximate until the system has archived its own data | Researched; mitigation in report §D |
| O5 | The GitHub repository is **public**; requirements and research are visible to anyone | Flagged to trader (report §O Q14) |

## 4. Still to confirm (asked once; answers recorded here)

| # | Question | Answer |
|---|---|---|
| Q1 | Risk rules: max loss per trade (₹ or % of capital), max loss per day, max open positions, max trades per day | — |
| Q2 | Where should it run? (always-on laptop or PC vs. a small cloud server) Can your PC stay on during market hours? | — |
| Q3 | Python comfort: can you run and maintain Python code yourself, or must it be point-and-click? | — |
| Q4 | Time available during market hours to approve proposals (continuous, or check-ins only) | — |
| Q5 | Notification channel preference (Telegram, email, WhatsApp) | — |
| Q6 | Option style preference: buying options only, or also selling or spreads (selling needs far more margin than ₹2 lakh usually covers) | — |
| Q7 | Which MCX products specifically (crude, natural gas, gold/silver minis, currency pairs) | — |
| Q8 | BTCUSD: keep it in scope if it has to move to an FIU-registered Indian venue, or drop it? | — |

## 5. Phase 1 outcome

- Report: `reports/AI intraday trading assistant - Phase 1 report.md`
- Recommended: Option B (Balanced), staged: research on the trader's PC, then paper trading on AWS Lightsail Mumbai, then manual execution, then optional API execution
- Expected running cost: ₹0–150/month in Stage 1; ₹800–1,500/month from Stage 2
- Waiting for: answers to report §O and the phrase "APPROVE PHASE 1 — START BUILDING"
