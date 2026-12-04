# BTCUSD intraday: venues, regulation, tax, APIs, MCP servers, data (India resident)

**Phase 1, research only.** No code was written, no accounts opened, no orders placed.
**Research date:** 2026-12-04.
**Profile:** Indian resident retail trader, capital under ₹2 lakh. The system proposes each order and a human approves it. The trader also trades NSE index options and MCX through Angel One, and currently uses Exness for BTCUSD.

> Not legal or tax advice. Several points below are unsettled in Indian law (crypto-derivative taxation, offshore CFDs). Get a CA or FEMA lawyer's written opinion before trading real money.

---

## 0. How facts were verified (read this first)

| Tag | Meaning |
|---|---|
| **V-direct** | I inspected the primary artefact myself on 2026-12-04: PyPI JSON metadata, the npm registry, a cloned GitHub repo (README and source), or the ccxt 4.5.96 wheel. |
| **V-source** | Taken from a named primary, official or reputable-news URL through a web-search extraction. This session's network allowlist blocked direct page fetches (WebFetch failed on coindesk.com, cryptotimes.io and outlookmoney.com), so I did not open the page myself. Treat as verified with that caveat. |
| **U** | Unverified. Sources conflict, the only source is a promotional or affiliate site, it comes from my background knowledge, or it is an assumption. |

Limits of this pass:
- The web-search budget ran out before I could pin down **Pi42 fees**, **Bybit and Binance perp fee schedules for India**, **Delta India's maximum BTCUSD leverage** and **CoinDCX API rate limits**.
- GitHub **star counts** were not retrievable, because the GitHub API is not enabled in this session. The MCP table gives last-commit dates from shallow clones instead.

---

## 1. Legal and regulatory status (Indian resident, late 2026)

### 1.1 Overall position
- Crypto is **not banned**, is **not legal tender**, and has **no comprehensive statute**. The government regulates it indirectly through **PMLA/FIU-IND (AML)** and **income tax**.
- **FIU registration is an AML reporting registration, not an investor-protection licence.** There is no SEBI-style regulator for crypto derivatives. The Indian venues that offer BTC perpetuals operate without a dedicated derivatives regulator. *(V-source: Lok Sabha/FIU context via infinilex.io/insights/fiu-ind-registration-india; the government told Parliament it does not publish the list so that registration is not read as an endorsement.)*
- **Discussion paper and legislation:** the Department of Economic Affairs crypto discussion paper was still **unpublished** as of mid-2026.
  - It was reportedly delayed again in April 2026 after RBI resistance (cryptotimes.io/2026/04/01/indias-crypto-policy-delayed-again-as-rbi-blocks-discussion-paper/).
  - It was deferred again during the 2026 monsoon session (coindcx.com/blog/cryptocurrency/crypto-legal-status-in-india).
  - The RBI reportedly told Parliament in July 2026 that crypto should not be legalised.
  - I found no bill tabled by June 2026 (ijlr.iledu.in/wp-content/uploads/2026/06/V6I9106.pdf).
  - **Status in Nov/Dec 2026 is U.** I found no later item.
- **Tax-reporting perimeter:** a CBDT notification of 5 March 2026 reportedly treats crypto assets as financial assets under FATCA/CRS, retroactive to 1 January 2026. *(U, secondary source only.)*

### 1.2 FIU-IND registration and offshore exchanges
- Any VDA service provider serving Indian users must register with **FIU-IND** as a reporting entity under PMLA (March 2023 notification). *(V-source: PIB release 1 Oct 2025, pib.gov.in/PressReleasePage.aspx?PRID=2173758)*
- **Registered count:** 54 VDA service providers as of 9 March 2026 (47 India-based, 7 offshore), per Annexure I to Lok Sabha Unstarred Question 5805. *(V-source via infinilex.io/insights/fiu-ind-registered-vasp-list/.)* FIU-IND publishes **no public register**, so check any specific name with the venue's own FIU registration letter or number.
- **Enforcement rounds:**
  - **Dec 2023 / Jan 2024:** notices and URL blocks for 9 offshore exchanges: Binance, KuCoin, Huobi, Kraken, Gate.io, Bittrex, Bitstamp, MEXC Global, Bitfinex. *(V-source: theblock.co/amp/post/284003; cointelegraph OKX article)*
  - **1 Oct 2025:** PIB release on notices to **25 offshore VDA SPs**, with app and URL blocking. Named in coverage: BingX, LBank, CoinW, ProBit Global, BTCC, AscendEx, Zoomex, CEX.IO, Poloniex, Huione, Paxful, Changelly, BitMEX, CoinEx, BC.Game, YouHodler. *(V-source: pib.gov.in PRID=2173758; techcrunch.com/2025/10/02/india-cracks-down-on-25-crypto-exchanges-including-bingx-lbank-coinw-over-compliance-failures/)*
  - **9 Sep 2026:** notices and takedown requests for **15 more**: Weex, Blofin, Rezorex, Bitunix, DigiFinex, Toobit, XT.com, Latoken, WOO X, Pionex, ChangeNow, SimpleSwap, FixedFloat, WhiteBIT, Guardarian. *(V-source: outlookmoney.com/invest/fiu-ind-issues-notices-to-15-crypto-platforms-seeks-takedown-of-apps-urls; inc42.com/buzz/fiu-issues-notices-to-15-crypto-platforms-initiates-takedown/)*

| Offshore exchange | India status | Tag |
|---|---|---|
| **Binance** | FIU penalty of ₹18.82 crore (order of about 19 June 2024). Registered as a reporting entity and resumed in about Aug 2024. **Whether Indian residents can use futures is unclear**: sources conflict. | V-source for the penalty and registration (coingape.com/binance-to-re-enter-india-as-fiu-registered-exchange-after-2m-penalty/). Futures access is **U**. |
| **Bybit** | FIU fine of ₹9.27 crore (order dated 31 Jan 2025). Paused India services from 12 Jan 2025, registered, and restored services around 25–26 Feb 2025. | V-source (crypto.news/bybit-registers-with-indias-fiu-after-settling-1m-non-compliance-penalty/; cryptonews.com/news/bybit-resumes-full-trading-services-in-india-after-fiu-registration/) |
| **KuCoin** | Registered after a ₹34.5 lakh penalty (2024). | V-source (search summaries citing KuCoin and TechCrunch) |
| **Coinbase, Bitget** | Described as registered. | U |
| **OKX** | **Exited India.** Told users to withdraw by 30 Apr 2024. I found no evidence of a return. | V-source (cointelegraph.com/news/okx-terminates-services-india-tells-users-withdraw-funds) |

### 1.3 Tax (applies from FY 2026-27 under the Income-tax Act, 2025)
- **Rates unchanged by Budget 2026-27 (1 Feb 2026):**
  - **30% flat tax** on VDA transfer gains (old s.115BBH), plus surcharge and 4% cess.
  - **No deduction** except cost of acquisition.
  - **VDA losses cannot be set off** against any income, including other VDA gains, and **cannot be carried forward**.
  - *(V-source: coindesk.com/markets/2026/02/02/india-s-budget-2026-keeps-crypto-taxes-tds-unchanged-adds-usd545-penalty-for-lapses; finance.yahoo.com/news/indias-2026-budget-keeps-30-053212961.html)*
- **1% TDS** on consideration for a VDA transfer. Old s.194S maps to **s.393(1), Table Sl. No. 8(vi)** of the Income-tax Act, 2025, from 1 Apr 2026. *(V-source: blog.tdsman.com/2026/05/tds-on-virtual-digital-assets-section-3931-194s/; taxguru TDS mapping.)* Whether there is a threshold is **U**: sources conflict.
- **New reporting penalties (from 1 Apr 2026):** these fall on **reporting entities (exchanges)**, not traders: ₹200/day for late crypto-transaction statements and ₹50,000 for inaccurate information. The reporting duty is old s.285BAA / new s.509 (CARF-style). *(V-source: coindesk Budget article above. Section numbering is cited inconsistently: U.)*
- **GST:** **18% GST on exchange fees** (trading, futures, deposit and withdrawal fees), not on the trade value. *(V-source: koinx.com/in/tax-guides/gst-on-crypto-india; taxguru.)* A reported proposal to cut this to 1% is **U / not enacted**, as far as I found.
- **Crypto futures and perpetuals: VDA (30%) or business income? Unsettled.**
  - **Business/speculative camp:** a futures contract is not itself a VDA. On that view, INR-settled perps (Delta India, CoinDCX INR-margined, Pi42 INR, WazirX INR) give **speculative or non-speculative business income at slab rates**, with loss set-off within business rules and no TDS.
  - **Conservative camp:** all crypto-linked income falls under 30% VDA tax. USDT-settled contracts are **more likely** to be VDA-taxed, because USDT itself is a VDA that changes hands.
  - **No CBDT clarification exists.** *(V-source: koinx.com/in/crypto-tax-stories/crypto-futures-traders-in-india-are-filing-taxes-under-two-different-systems; caindelhiindia.com/blog/crypto-futures-taxation/; bdo.in Budget-2024 note on crypto F&O.)*
  - **Delta India's position:** no 1% TDS on its futures and options, and its F&O "does not qualify as VDA trading" (deltaexchangeindia.freshdesk.com articles 80001132760 and 80001132761). **This is a platform claim, not a ruling.**
  - CoinDCX blog material also lists futures as "no TDS", while competitor CoinSwitch content argues TDS applies. *(V-source for the claims; the legal conclusion is U.)*
  - **Practical stance:** record every fill, fee, GST and funding payment. Ask a CA, in writing, which head of income to use before the first ITR. Budget for the worst case (30%, no set-off) when judging whether a strategy is viable.

### 1.4 LRS and offshore exchanges
- **LRS limit:** USD 250,000 per financial year. From FY 2026-27, **TCS is 20% above ₹10 lakh** for "other purposes" (investment). *(V-source: ksmg.co/insights/fema/liberalised-remittance-scheme; the TCS threshold detail is secondary: U-ish.)*
- **The RBI LRS Master Direction (updated 6 Sep 2024) prohibits remittances "for margins or margin calls to overseas exchanges / overseas counterparty".** The RBI forex FAQ answers "No" to remitting margin under LRS for online forex trading. *(V-source: rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=10192; rbi.org.in/Scripts/FAQView.aspx?Id=146.)* Funding an **offshore derivatives** account by bank remittance therefore faces a direct LRS bar, whatever the underlying asset.
- Authorised-dealer banks reportedly **decline crypto-tagged LRS remittances**. *(U, single blog.)*
- Holding crypto on a foreign exchange is a **foreign asset**: **Schedule FA** disclosure in the ITR is mandatory, and the FEMA classification is a grey area. *(V-source: taxguru/plisio summaries: U-ish.)*
- **Conclusion:** for this profile, **offshore crypto derivatives (Binance or Bybit futures) add FEMA/LRS risk, TDS self-deposit complexity and the more likely 30% VDA treatment**, with no benefit at small capital. Prefer an FIU-registered Indian venue that takes INR by bank transfer.

---

## 2. Exness (the trader's current BTCUSD venue): legal position and technical facts

> This section states the legal position only. It deliberately gives no workaround for any restriction. The recommendation is to move BTC exposure to a compliant venue (section 3).

### 2.1 RBI Alert List
- **Exness is on the RBI "Alert List" of entities not authorised to deal in forex or operate forex electronic trading platforms (ETPs).** It has been listed since the **first Alert List of 7 Sep 2022** (34 entities, including Alpari, Binomo, eToro, Exness, FBS, OctaFX, Olymp Trade). *(V-source: business-standard.com/amp/article/finance/rbi-releases-alert-list-of-34-entities-barred-from-forex-trades-122090701239_1.html; zeenews coverage; RBI page rbi.org.in/scripts/bs_viewcontent.aspx?Id=4235.)*
- **Latest version found:** the Alert List **updated 19 Nov 2025** (RBI Press Release 2025-2026/1530). It added 7 names (Starnet FX, CapPlace, Mirrox, Fusion Markets, Trive, NXG Markets, NordFX) for **95 entities in total**, with **Exness at serial no. 6**.
  - Sources: website.rbi.org.in/web/rbi/-/press-releases/rbi-updates-the-alert-list-of-unauthorised-forex-trading-platforms-2; taxguru.in/rbi/rbi-updates-alert-list-unauthorised-forex-trading-platforms.html; gulfnews.
  - Exness's presence on the Nov-2025 version comes from third-party reproductions (onforex.co/en/exness/india/, brokersalerts.com). I could not open the RBI PDF directly.
  - An undated Adda247 item mentions a later update adding 8 names. **U.**
  - **Action:** re-check website.rbi.org.in/web/rbi/alert-list before relying on any version.
- The RBI says the list is **not exhaustive**. An unlisted platform should not be assumed to be authorised.

### 2.2 FEMA/LRS legality for an Indian resident
- **RBI press release of 3 Feb 2022** (rbi.org.in/commonman/Upload/English/PressRelease/PDFs/PR166003022022.pdf; V-source):
  - Residents may undertake forex transactions only for permitted purposes, with authorised persons, or on **RBI-authorised ETPs or recognised Indian exchanges**.
  - The RBI cautions the public **not to undertake forex transactions on unauthorised ETPs or to remit or deposit money for them**.
  - Residents who do so "**shall render themselves liable for penal action under FEMA**".
- **RBI advisory of 21 Feb 2011** and the **LRS Master Direction**: remittance in any form for **overseas online forex/margin trading is not permitted**. Margin remittances to overseas counterparties are expressly excluded from LRS. *(V-source.)*
- **The lawful route for residents** is exchange-traded currency derivatives on recognised Indian exchanges (NSE/BSE/MSE) through a SEBI-registered broker, which Angel One provides, or RBI-authorised ETPs. I know of no Indian route for **BTC CFDs** with an offshore broker.
- **Is a BTCUSD CFD on Exness a VDA or a forex/CFD derivative?** *(U, genuinely uncertain.)*
  - An Exness BTCUSD CFD is a **cash-settled OTC contract-for-difference with an offshore counterparty**. No BTC is delivered, so it arguably is **not a "transfer of a VDA"**. On that view the 30% VDA tax and TDS may not apply, and gains could be business or other-sources income, though that point is also untested.
  - It still is a **margined OTC derivative with an overseas counterparty, funded from India**. The LRS margin bar and the RBI's unauthorised-ETP caution attach to the **platform and the funding**, whatever the label of the instrument.
  - I found **no ruling or circular specifically on offshore crypto CFDs**. Any profit is still taxable in India, and the offshore account belongs in Schedule FA. Treat as U and take professional advice.
- **Enforcement against users and remitters:**
  - The **ED's OctaFX case** is the main precedent:
    - Sep 2022: ₹21.14 crore frozen under FEMA. The ED described collection from users "mostly through UPI and local bank transfers" into dummy entities.
    - 2023: attachments of ₹34.75 crore and ₹118 crore or more.
    - Jul 2025: ₹131.45 crore of Spanish assets attached.
    - 17 Oct 2025: provisional attachment of **crypto worth ₹2,385 crore**. Alleged mastermind Pavel Prozorov arrested in Spain. About 50% of user funds were allegedly diverted to mule payout accounts.
    - SEBI separately settled with OctaFX India for ₹32 lakh (Jul 2025).
    - *(V-source: enforcementdirectorate.gov.in/sites/default/files/latestnews/Press%20Release-%20PAO%20OctaFX%20-17.10.2025%204.pdf; enforcementdirectorate.gov.in …OctaFX-17.06.2025.pdf; aninews.in 2022 freeze; moneylife.in; business-standard.com OctaFX SEBI settlement.)*
  - I found **no documented prosecution of an individual retail user or remitter**. Public ED action targets platforms, Indian agents, payment aggregators and mule accounts. The RBI nonetheless states that users are liable to FEMA penal action. Exness-specific enforcement: **none verified** (claims on aurextrader.pk are U).
- **Exness's own India stance:** Exness **stopped onboarding new Indian clients from about 11 Jul 2025** without an official explanation. Existing clients could still trade and were reportedly moved from its Seychelles entity to a **Vanuatu** entity. Some users reported the bank deposit option being disabled. *(V-source: financemagnates.com/forex/exness-shuts-indian-registrations-keeps-trading-open-for-current-users/; tradeinformer.com newsletter.)* Status in Dec 2026: **U.**

### 2.3 Technical: API and automation
- **No verified public REST/WebSocket trading API for Indian retail clients.** Automation on Exness runs through **MetaTrader 4/5** (Expert Advisors, MQL), plus the Exness Terminal (web) and app. One review claims an "Exness API" exists only in Vietnam and Thailand. *(U: brokerlistings.com/reviews/exness/does-exness-allow-bot-trading.)*
- **MetaTrader5 Python package** *(V-direct, PyPI)*:
  - `MetaTrader5` **5.0.6231**, uploaded 2026-09-27, by MetaQuotes Ltd.
  - **Only `win_amd64` wheels**, for CPython 3.6 to 3.14. **It is Windows-only.**
  - It is an IPC connector to a locally installed and logged-in MT5 terminal: `initialize()` launches or attaches to the terminal. It is not a network API.
  - Linux needs Wine workarounds such as `mt5linux` 1.1.1 (community, Aug 2026).
  - MQL5 forum threads in 2026 report `initialize()` IPC timeouts (-10005), including on Exness demo accounts. *(V-source: mql5.com/en/forum/517401, 520777.)*
  - **Architecture impact:** a Windows host with a GUI terminal running all the time, fragile IPC, no server-side idempotency keys, and the broker's ToS.
- **ToS:** the Exness client agreement has sections on "Prohibited Actions on the Trading Platform" and on Expert Advisors (fsaseychelles.sc complaint file copy of the Exness B.V. client agreement). Third-party reviews say Exness may cancel profits from latency or arbitrage bots. *(U: I could not read the clause text.)*

### 2.4 Payment-channel risk
- In unauthorised-forex cases, deposits are typically collected through **UPI or IMPS into Indian third-party or "dummy" accounts** and routed through mule accounts or unauthorised payment aggregators (ED OctaFX findings, V-source). The consequences:
  1. The trader's own bank account can be **frozen** or **pulled into investigations** if it transacts with flagged accounts.
  2. There is **no Indian grievance redressal** and no investor protection.
  3. Funds in transit can be lost.
  4. The trader is still exposed to FEMA penalties.
- **Compliant alternatives for BTC exposure:** FIU-registered Indian venues with INR bank-transfer funding and INR-settled or INR-margined BTC perpetuals (Delta Exchange India, CoinDCX, Mudrex, Pi42, CoinSwitch PRO, WazirX: section 3). The caveat in 1.1 still applies: FIU registration is AML-only.

---

## 3. Candidate venues for Indian residents (BTC perps or spot with an API)

Rough sizing assumes **BTC ≈ US$80k** (U, illustrative; late-Oct 2026 reports put BTC near $76k–82k).

### 3.1 Delta Exchange India (operator: Excelium Technologies Pvt Ltd)
- **FIU-IND:** registered, per the company and DeFiLlama. Reg. no. **VA00041101** per Coinedition. *(V-source for the claim; the number is U.)*
- **Funding and currency:** **INR-only deposits and withdrawals** (UPI, IMPS, NEFT, RTGS). **No crypto deposits or withdrawals.** Contracts are quoted and settled in USD, with balances held at a **fixed USD-INR rate of 85**. *(V-source: guides.delta.exchange/delta-exchange-india-user-guide/account-setup/usd-inr-rate; defillama.com/exchange/delta-india/information; algoclear.in.)*
- **Product:** **BTCUSD perpetual**, "quoted, settled & margined in USD". **1 contract = 0.001 BTC**: about $80 notional, or ₹6,800 at the fixed rate. *(V-source: docs.delta.exchange; perpscale.com. V-direct: the official MCP code uses contract_value 0.001 in BTC examples.)* Options on BTC and ETH are also offered.
- **Leverage:** **U.** Sources say 100x or 200x for BTCUSD, with notional-tiered limits. For this capital use 2–5x at most.
- **Fees:** perps **maker 0.02% / taker 0.05% + 18% GST**, so the effective taker fee is about 0.059% per side. *(V-source: defillama; Delta blog. An older help article shows a 0.06% taker.)*
- **API:**
  - REST base `https://api.india.delta.exchange`; India testnet `https://cdn-ind.testnet.deltaex.org` (site testnet.delta.exchange / demo.delta.exchange). *(V-direct: delta-rest-client README; delta-exchange-mcp config.py.)*
  - Docs: https://docs.delta.exchange. Signing is **HMAC-SHA256 with `api-key`, `timestamp` and `signature` headers**. *(V-direct: official MCP client.py.)*
  - **Trading keys require an IP whitelist.** *(V-direct: official MCP README.)*
  - WebSocket public host `wss://public-socket.india.delta.exchange`. *(U, per tardis.dev docs.)*
  - Rate limits: HTTP 429 carries an `X-RATE-LIMIT-RESET` header *(V-direct: MCP client.py)*. The numeric quota (e.g. "500 ops/s per product") is **U**.
  - Candles: `GET /v2/history/candles?symbol=&resolution=&start=&end=`, **≤2,000 candles per request**. *(V-source: Delta India help-centre article 80001194935/80001174969.)*
- **Official Python SDK:** `delta-rest-client` **1.0.14** (PyPI, 2026-04-23; repo github.com/delta-exchange/python-rest-client, last commit 2026-04-23). *(V-direct.)* It is REST only, as far as the README shows.
- **ccxt:** the `delta` class exists, but **its URLs point to the global hosts** (`api.delta.exchange`, `testnet-api.delta.exchange`). It has **no India hostname** and **no ccxt.pro WebSocket class**. *(V-direct: ccxt 4.5.96 wheel.)* Using ccxt for India would need a URL override (U whether every endpoint works).
- **Official MCP:** yes (section 4).
- **Security history:** no major hack found in this pass. *(U: not exhaustively searched.)*
- **Tax:** Delta says no TDS and not VDA on F&O (see 1.3; that is the platform's view).

### 3.2 CoinDCX (largest Indian exchange; spot, INR- and USDT-margined futures)
- **FIU:** registered. *(V-source: multiple lists. FIU publishes no register.)*
- **Futures:** BTC/USDT perp, up to **100x**, **minimum order ₹100** (coindcx.com/crypto-futures/). INR-margined futures fees are **maker 0.02% / taker 0.05%**, plus 18% GST (support.coindcx.com fee article). *(V-source.)*
- **API:** docs at https://docs.coindcx.com. **No fee for API use** per the API terms *(V-source)*. Spot and futures endpoints, and a `min_quantity` field per instrument.
  - API keys are reportedly **not permission-scoped**, so there is no read-only key. *(U: stated in the community MCP README Ananthzeke/coindcx-mcp-stable.)*
  - Rate limits: **U**.
- **No official Python SDK.** Community `coindcx` 0.1.1 is on PyPI (Dec 2025). **ccxt does not support CoinDCX.** *(V-direct: absent from ccxt 4.5.96.)*
- **Testnet:** none found. *(U.)*
- **Security and reliability:**
  - **Jul 2025 hack of about $44M** from an internal liquidity account. Treasury absorbed it and user funds were unaffected. *(V-source: techcrunch.com/2025/07/21/indian-crypto-exchange-coindcx-confirms-44-million-stolen-during-hack.)*
  - **Oct 2026: 15.99M USDT lost** from retired deposit wallets compromised in 2025. CoinDCX first denied it, then confirmed. *(V-source: theblock.co/news/business/2026-10-25-coindcx-confirms-16-million-loss-…-431617.)*
  - **30 Oct 2026: futures switched to reduce-only** because a "global liquidity provider" (Binance) had a security incident. Restored the same day except 4 tokens. *(V-source: coindesk.com/markets/2026/10/30/coindcx-halts-new-crypto-futures-bets-as-binance-incident-disrupts-liquidity; coingabbar.com.)*
  - **Architecture lesson:** CoinDCX USDT perps depend on Binance liquidity, a hidden third-party risk.

### 3.3 Mudrex (futures: USDT- or INR-margined via `trade_currency`)
- **FIU:** registered, per multiple lists. *(V-source lists; U on the official register.)*
- **Product:** BTCUSDT perp. **Min contract 0.001 BTC**, max 1,500, **min notional 5 USDT**. Margin in INR with `trade_currency:"INR"`. Contract specs are USDT-denominated even for INR traders. *(V-source: docs.trade.mudrex.com/docs/get-asset-listing.)*
- **Leverage:** up to 100x (marketing) or 50x (reviews). **U.**
- **Fees:** about 0.05% at the base tier (reviews). **U.** Funding every 8h.
- **API:** REST `https://trade.mudrex.com/fapi/v1` (and `/fapi/v2/futures/order`).
  - **Auth is a single `X-Authentication` header carrying the API secret** (no per-request HMAC). That is weaker: a leaked log line equals a leaked key.
  - Rate limits: **10 req/s, 500/min, 30,000/hr**; wallet endpoints 2 req/s; market data 300 req/min per IP; `Retry-After` on 429. *(V-direct: mudrex-sdk README. V-source: docs.trade.mudrex.com/docs/authentication-rate-limits.)*
- **Official Python SDK:** `mudrex-sdk` **0.2.0** (PyPI 2026-10-30; github.com/mudrex/mudrex-python-sdk, last commit 2026-10-26). *(V-direct.)* It never re-sends a place request after a possible send, and supports `client_order_id` for idempotency.
- **ccxt:** `mudrex` class, **swap only, USDT symbols, ccxt.pro WebSocket supported, not "certified"**. *(V-direct.)*
- **Testnet:** none mentioned in the SDK README. *(U.)*
- **Official hosted MCP:** yes (section 4).

### 3.4 CoinSwitch PRO
- **FIU:** registered. *(V-source lists.)*
- **Futures:** perps, but sources conflict on **INR margin vs USDT-only**, and on leverage (50x vs 100x). CoinSwitch's own May-2026 review gives BTC/ETH fees of **0.024% maker / 0.065% taker**. *(U-ish: self-published.)*
- **API:** docs at https://api-trading.coinswitch.co. Futures v2 base `coinswitch.co/trade/api/v2/futures` (USDT-margined perps). A separate HFT/DMA host is `dma.coinswitch.co`. Python, Java and Go "recipes" exist. Auth reportedly uses **Ed25519 signing** (U). *(V-source for the docs structure.)*
- **No PyPI SDK and no ccxt support.** *(V-direct.)*

### 3.5 Pi42 (INR-margined crypto perps; founders ex-WazirX/ZebPay)
- **Product:** **BTCINR** perps with INR quote and INR margin, plus crypto-USDT pairs margined in INR. Leverage "up to 150x" per the Pi42 guide (a 2024 review says 20x). *(V-source: docs.pi42.com; pi42.com/futures-guide/bitcoin.)*
- **API:** docs at https://docs.pi42.com, with IP-whitelisted keys. **No PyPI SDK and no ccxt support.** *(V-direct.)*
- **Fees, minimum order, rate limits, testnet:** **U** (search budget exhausted).
- **FIU:** appears on some lists. **U.**

### 3.6 WazirX
- **Hack:** **Jul 2024, about $230–235M**, attributed to Lazarus.
- **Restructuring:** Singapore High Court approved the scheme on **13 Oct 2025** (95.7% creditor approval). **Trading restarted on 24 Oct 2025**, with about 85% of funds returned. Recovery Tokens were issued on 8–9 Jan 2026. *(V-source: en.wikipedia.org/wiki/2024_WazirX_hack; kucoin.com news.)*
- **Futures:** **INR-settled perps launched 13 May 2026**. Fees reported at **0.02% maker / 0.04% taker**. Leverage reportedly ≤10x on BTC/ETH at launch. *(V-source: businesstoday.in …531229-2026-05-13; leverage is U.)*
- **Futures API:** **none found** (U).
- **Counterparty-risk history makes it a poor primary venue.**

### 3.7 Giottus
- **Futures:** **USDT-margined perps since Aug 2025**, later extended to US-equity, metal and energy perps (2026). *(V-source: onmanorama.com 2025/08/25; businessnewsthisweek.)*
- **API, fees and FIU:** **U.** It is not supported by ccxt.

### 3.8 Bybit (offshore, FIU-registered)
- **Status:** FIU-registered after a ₹9.27 crore fine; services restored Feb 2025 (see 1.2).
- **Product:** USDT perps, about 0.001 BTC minimum (U).
- **Official SDK:** `pybit` **5.18.0** (PyPI 2026-11-24; repo last commit 2026-11-24). *(V-direct.)* ccxt `bybit` is "certified" with ccxt.pro, and testnet is at `api-testnet.bybit.com` *(V-direct: ccxt)*.
- **Fees:** **U.**
- **Tax:** whether Bybit deducts **1% TDS** is **U** (sources conflict). USDT-settled, so 30% VDA treatment is more likely.
- **Security:** **Feb 2025 hack of about $1.5B** (Lazarus). *(U: background knowledge, not re-verified this session.)*
- **Funding route for an Indian resident:** crypto transfer or P2P, which brings TDS and P2P bank-freeze risk. Not recommended here.

### 3.9 Binance (offshore, FIU-registered)
- **Status:** FIU-registered after a ₹18.82 crore penalty. **Futures access for Indian residents is unclear (U).**
- **Security incident, 29–30 Oct 2026:** **about $6.3B**, attributed to North Korea's TraderTraitor. Withdrawals were phased back from 1 Nov and **fully restored on 26 Nov 2026**. There was a further 30-minute withdrawal outage on 1 Dec 2026. Binance absorbed the losses. *(V-source: techcrunch.com/2026/11/01/binance-resumes-withdrawals-following-6-3-billion-breach/; en.cryptonomist.ch/2026/11/27/binance-withdrawals-reopening/.)*
- **SDKs:**
  - Official modular SDKs: `binance-sdk-derivatives-trading-usds-futures` **18.4.1** (2026-11-24) and `binance-sdk-spot` 14.0.0.
  - `binance-connector` and `binance-futures-connector` are now marked **deprecated** on PyPI.
  - The community `python-binance` **1.0.37** (2026-06-08) is still maintained.
  - *(V-direct.)*
- **Useful mainly as a free data source** (section 5), not as an execution venue for this profile.

### 3.10 Venue comparison table

| Venue | FIU-IND | BTC product | Settlement / margin | Min size (BTC) | Base fees (maker/taker, before 18% GST) | API (REST/WS) | Official Python SDK | ccxt | Testnet | Official MCP | Security / reliability notes |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **Delta Exchange India** | Yes (company claim; no. VA00041101 is U) | BTCUSD perp (+ options) | USD-quoted; INR balances at fixed ₹85/$; INR-only funding | **0.001** (≈₹6.8k notional) | 0.02% / 0.05% (V-source) | REST + WS; HMAC; IP whitelist for trading keys | `delta-rest-client` 1.0.14 | Global host only; no WS | **Yes** (India testnet) | **Yes**, beta 0.7.2 | No major hack found (U) |
| **CoinDCX** | Yes | BTC/USDT perp (INR- or USDT-margined) | INR or USDT | ₹100 min order | 0.02% / 0.05% (INR futures) | REST + WS | None (community only) | **No** | None found | No (community only) | $44M hack (Jul 2025); 15.99M USDT loss (Oct 2026); reduce-only on 30 Oct 2026 (Binance liquidity dependency) |
| **Mudrex** | Yes (lists) | BTCUSDT perp | USDT, or INR via `trade_currency` | 0.001 (≥5 USDT) | ≈0.05% taker (U) | REST (+WS via ccxt.pro); **secret in header** | `mudrex-sdk` 0.2.0 | **Yes** (swap) | Not found | **Yes** (hosted) | None found (U) |
| **CoinSwitch PRO** | Yes | BTC perp | USDT (INR margin conflicting) | U | 0.024% / 0.065% (self-reported) | REST (Futures v2) + HFT host | Recipes only | No | U | No | None found (U) |
| **Pi42** | U | BTCINR perp | INR | U | U | REST (+WS U) | No | No | U | No | None found (U) |
| **WazirX** | Yes (lists) | BTC/INR perp (May 2026) | INR | U | 0.02% / 0.04% | Futures API not found | No | No | U | No | $230M hack (Jul 2024); restructured; restarted Oct 2025 |
| **Giottus** | U | BTC perp | USDT | U | U | U | No | No | U | No | None found (U) |
| **Bybit** | Yes (Feb 2025) | BTCUSDT perp | USDT (crypto/P2P funding) | ~0.001 (U) | U | REST + WS (v5) | `pybit` 5.18.0 | **Yes** (certified, WS) | **Yes** | Community only | ~$1.5B hack Feb 2025 (U) |
| **Binance** | Yes (2024) | BTCUSDT perp (India access U) | USDT | ~0.001 (U) | U | REST + WS | Official modular SDKs | **Yes** (certified, WS) | **Yes** | Official "Agent OS" MCP (U) | ~$6.3B incident Oct 2026; withdrawals fully restored 26 Nov 2026 |
| **Exness** (current) | **No** (not a VDA SP). **On the RBI Alert List** | BTCUSD **CFD** | USD, offshore | Broker-defined | Spread/commission | **MT4/MT5 only** (no verified public API) | `MetaTrader5` (Windows-only) | No | Demo | No | Onboarding for India halted Jul 2025; FEMA/LRS exposure |

---

## 4. MCP servers for crypto

| Server | Maintainer | Repo / docs | Last activity (V-direct unless noted) | Tools | Places orders? | Auth | Risks |
|---|---|---|---|---|---|---|---|
| **delta-exchange-mcp** | **Official** (Delta Exchange; author's email at delta.exchange). MIT, **Beta** | github.com/delta-exchange/delta-exchange-mcp · PyPI `delta-exchange-mcp` · mcp.delta.exchange/docs | PyPI **0.7.2** (2026-10-29; first release 2026-05-14). Repo commit 2026-10-27 | Market: get_ticker, get_orderbook, get_candles, get_options_chain, get_funding_history, get_oi_history, get_mark_price_history, get_indices, get_recent_trades, get_product, get_settlement_prices. Account: get_positions, get_open_orders, get_fills, get_wallet_balances, get_trading_stats. Trading: place_order, place_bracket_order, place_batch_orders, edit_order, cancel_order, cancel_all_orders, set_product_leverage, **close_all_positions** | **Yes**, if the key has Trading permission. The key is the **only gate**: no confirmation, no size cap, no dry-run, sizes in contracts | API key and secret in `~/.delta-exchange-mcp/config.env` (0600); local stdio only. Trading keys need an IP whitelist | Use a **Read Data key only**. `close_all_positions` takes no arguments. Sends `X-Delta-MCP-*` telemetry headers (client name, OS, tool) that cannot be turned off. Mutations are not auto-retried (good) |
| **Mudrex MCP** | **Official** (hosted) | mudrex.com/blog/mudrex-mcp-server/ · glama.ai/mcp/connectors/io.github.mudrex/mcp-server | Glama marked it "Unhealthy" at its last check (V-source) | Account, positions, risk, **trade execution** | **Yes** | Mudrex API credentials, sent to a **hosted** server | The secret goes to a third-party-hosted endpoint, and the Mudrex API secret is a bearer secret. Avoid giving it to the LLM path |
| **CoinGecko MCP** | **Official** | npm `@coingecko/coingecko-mcp` · github.com/coingecko/coingecko-typescript (packages/mcp-server) | npm **9.1.0** (modified 2026-11-16); repo commit 2026-12-04 | "Code Mode": 2 tools (docs search + a code tool running TypeScript-SDK code in a local Deno sandbox); can run as remote HTTP | No (market data) | `COINGECKO_DEMO_API_KEY` / `PRO` key | The code-execution tool runs locally (sandboxed to the API host). Demo-plan quota |
| **CoinMarketCap MCP** | **Official** (hosted) | https://mcp.coinmarketcap.com/mcp · coinmarketcap.com/api/documentation/ai-agent-hub/mcp | V-source (docs) | 12 tools: quotes, news, sentiment, narratives, technicals, on-chain (some work-in-progress) | No | `X-CMC-MCP-API-KEY` header, or x402 pay-per-call (0.01 USDC per call) | Hosted. Not needed for BTC intraday |
| shinzo-labs/coinmarketcap-mcp | Community | github.com/shinzo-labs/coinmarketcap-mcp | Commit 2025-11-25 | Wraps the CMC API | No | CMC key | Stale-ish |
| **mcp-server-ccxt** (doggybee) | Community | github.com/doggybee/mcp-server-ccxt | Commit **2025-06-03** (stale) | Public market tools plus place-market/limit-order, cancel, **place-futures-*-order** | **Yes** | Exchange keys in config | Broad order tools with no approval gate. Stale |
| **ccxt-mcp** (lazy-dinosaur) | Community | github.com/lazy-dinosaur/ccxt-mcp · npm `@lazydino/ccxt-mcp` | npm 0.4.1 (2025-04-07); repo commit 2026-04-23 | Markets, OHLCV, create/cancel orders, balances, performance analytics | **Yes** | Keys in the Claude config or a separate file | Same as above. ccxt's `delta` points at the global host, so it is useless for Delta India without overrides |
| **Binance "Agent OS" MCP** | Official (per third-party guides) | agent.binance.com/mcp/agentic | Launched about 20 Aug 2026 (U) | Trading through a dedicated "Agentic" sub-account; no withdrawals | Yes (U) | Browser OAuth (U) | Offshore venue; Oct-2026 incident. **U** overall |
| ethancod1ng/binance-mcp-server | Community | github.com/ethancod1ng/binance-mcp-server · npm `binance-mcp-server` | npm 2.0.0 (2026-11-12); commit 2026-11-13 | 10 Spot tools incl. place_order/cancel; **no futures** | Yes | Key/secret env, `BINANCE_TESTNET` | Mainnet orders only log a warning |
| trustxai/binance-mcp | Community | github.com/trustxai/binance-mcp | Commit 2026-09-28 | 83 Spot/Wallet tools; kill-switch-gated trading; no withdrawals | Yes (gated) | API key | Spot only |
| **CoinDCX MCP** | **No official server.** Community: Ananthzeke/coindcx-mcp-stable | github.com/Ananthzeke/coindcx-mcp-stable | Commit 2026-10-05 | 41 tools; **read-only by default**; "bounded spot" mode caps INR limit orders at ≤₹500 with one-time preview tokens | Optional | `COINDCX_API_KEY`/`SECRET` | CoinDCX keys reportedly have no scopes, so the server mode is the only guard |
| bksinha4497/coindcx-mcp | Community | github.com/bksinha4497/coindcx-mcp | Commit 2025-08-07 | Market data, create/cancel orders | Yes | Keys | Unmaintained? |

**MCP design takeaways for this project:**
1. Use MCPs **only for read-only market and account context** given to the LLM: the official Delta MCP with a **Read Data key**, plus optionally the CoinGecko MCP.
2. **Order placement must go through our own approval service**, not an MCP tool. That service enforces human approval per order, notional and position caps, a daily-loss kill switch, `client_order_id` idempotency, and no automatic re-send of mutations.
3. Never put a trading-permission key in any MCP config the LLM can call.

---

## 5. Free and cheap BTCUSD market data

- **Exchange public WebSockets (free, real-time):** Delta India public socket (host U: `wss://public-socket.india.delta.exchange` per tardis.dev) for the instrument actually traded, and the Binance and Bybit public streams for reference prices. `cryptofeed` 3.0.5 (PyPI 2026-11-18) normalises many exchanges' WebSocket feeds. *(V-direct)*
- **Delta history candles:** `GET /v2/history/candles` on api.india.delta.exchange, **≤2,000 candles per request**. Paginate by start/end for 1m history. *(V-source.)* This is the best source for backtesting the *traded* contract (mark/last price, funding and index specifics).
- **Binance public data dumps:** https://data.binance.vision (github.com/binance/binance-public-data; repo commit 2026-10-16). *(V-direct from the README.)*
  - Spot and USD-M/COIN-M futures; klines at every interval from `1s` to `1mo`, plus aggTrades and trades.
  - **Daily files appear the next day; monthly files on the first Monday**. CHECKSUM files are provided. Dataset terms are in TERMS_AND_CONDITIONS.md.
  - USD-M klines come from `/fapi/v1/klines`. Path pattern (U, standard): `data/futures/um/monthly/klines/BTCUSDT/1m/BTCUSDT-1m-YYYY-MM.zip`.
  - **Basis caveat:** Binance BTCUSDT is not the same as Delta BTCUSD (different index, funding and liquidity). Validate strategies on Delta candles before going live.
- **CoinGecko Demo (free) API:** **100 calls/min, 10,000 credits/month** per the current pricing page and docs. An older doc page says about 30/min. *(V-source: coingecko.com/en/api/pricing; docs.coingecko.com/docs/errors-and-rate-limits.)* It is aggregated data, fine for context and **not suitable for intraday signals or execution**.
- **CoinMarketCap:** official MCP/API with a key; free tier limits U.
- **Tardis.dev (paid):** tick-level historical data, **including a `delta-india` dataset** (docs.tardis.dev/historical-data-details/delta-india). Python clients `tardis-dev` 5.1.3 and `tardis-client` 1.4.2. *(V-direct PyPI; pricing U.)* Optional for later phases.
- **ccxt `fetch_ohlcv`:** works for Binance, Bybit and Mudrex. For Delta India it needs a URL override (U).

---

## 6. Python libraries and maintenance status (V-direct, PyPI and git on 2026-12-04)

| Library | Version / date | Maintainer | Notes |
|---|---|---|---|
| **ccxt** | **4.5.96**, released 2026-12-04 (very active) | ccxt (open source) | Includes `delta` (global hosts only; no ccxt.pro WS), **`mudrex`** (swap; WS via pro), `zebpay`, `bitbns`, `binance`/`binanceusdm`, `bybit`. **No CoinDCX, CoinSwitch, Pi42, WazirX or Giottus.** |
| **delta-rest-client** | 1.0.14, 2026-04-23 | Delta Exchange (official) | REST wrapper; India prod and testnet base URLs documented |
| **delta-exchange-mcp** | 0.7.2, 2026-10-29 | Delta Exchange (official) | Useful as reference code for signing, 429 handling and no-retry-on-mutation |
| **mudrex-sdk** | 0.2.0, 2026-10-30 | Mudrex (official) | Futures only; INR or USDT; no built-in throttling |
| **python-binance** | 1.0.37, 2026-06-08 | Community (sammchardy) | Maintained |
| **binance-sdk-derivatives-trading-usds-futures** | 18.4.1, 2026-11-24 | Binance (official) | Replaces the deprecated `binance-futures-connector` (4.2.0, marked deprecated) |
| **pybit** | 5.18.0, 2026-11-24 | Bybit (official) | HTTP and WebSocket |
| **coindcx** (PyPI) | 0.1.1, 2025-12-02 | Community (svamja) | Unofficial |
| **cryptofeed** | 3.0.5, 2026-11-18 | Community | WebSocket normaliser |
| **MetaTrader5** | 5.0.6231, 2026-09-27 | MetaQuotes | **Windows-only wheels**; needs a running terminal |

---

## 7. Architecture-relevant facts (summary)

1. **24×7 market.** Unlike NSE and MCX, BTC trades around the clock. The approval workflow and risk limits need an "off-hours" policy (no proposals, or flatten-by time).
2. **Human approval belongs in our code.** The official Delta MCP has no confirmation, no size caps and a no-argument close-all. Use it read-only; route orders through a separate approval and order service with caps and idempotent `client_order_id`.
3. **IP whitelisting** on Delta trading keys means orders must come from a fixed-IP host (VPS or static IP).
4. **Contracts, not coins.** On Delta, 1 contract = 0.001 BTC; Mudrex quantity is in BTC (min 0.001). Normalise in one place.
5. **Rate limits:** handle 429 with `X-RATE-LIMIT-RESET` (Delta) or `Retry-After` (Mudrex). Never auto-retry an order POST after a timeout: query by `client_order_id` instead.
6. **ccxt is not a drop-in for Delta India** (global hosts, no WS). Use `delta-rest-client` or raw REST/WS. ccxt works for Mudrex, Binance and Bybit (data).
7. **Testnet:** Delta India has a testnet (cdn-ind.testnet.deltaex.org / demo.delta.exchange), and so do Binance and Bybit. I found none for CoinDCX or Mudrex. Plan to paper-trade on the Delta testnet.
8. **Third-party liquidity dependency:** CoinDCX futures liquidity depends on Binance (the 30 Oct 2026 reduce-only episode). Monitor venue status and design for "reduce-only" and halt states.
9. **Exness/MT5** would force a Windows host with GUI terminal IPC, plus the legal exposure above. **Not recommended.**

## 8. Costs (illustrative, BTC ≈ $80k: U)

- **Delta India, 1 contract (0.001 BTC ≈ $80 ≈ ₹6,800 at ₹85/$):**
  - Taker per side: 0.05% × 1.18 (GST) ≈ **0.059%**, about **₹4**. Round trip taker/taker ≈ **0.118%**, about **₹8 per contract**.
  - Maker per side ≈ 0.0236%.
  - At 5x leverage, a taker round trip costs about **0.59% of the margin used**. A strategy needs an average edge well above about 0.12% of notional per trade, before funding and slippage.
- **Funding:** perps charge or pay funding periodically (Mudrex every 8h; Delta's interval is U). This matters only if positions span funding timestamps.
- **APIs and data:** exchange APIs are free (CoinDCX states it explicitly; others assumed). Public WebSockets, Delta candles, data.binance.vision and the CoinGecko Demo tier are free. Tardis.dev is paid (U).
- **Tax drag:** a worst case of 30% on gains with **no loss set-off**, if derivatives are treated as VDA, is a major input to expected value. The business-income view (slab rates) is better but contested.
- **Capital sizing (< ₹2 lakh):** Delta's 0.001 BTC granularity allows positions from about ₹6.8k notional, which suits small capital. Margin per contract at 5x is about ₹1.4k.

## 9. Recommendation

1. **Primary: Delta Exchange India.** FIU-registered, INR-only bank funding (no LRS), INR-settled economics, 0.001 BTC contracts, an official Python client, an **India testnet**, a history-candles API, and an official (beta) MCP for read-only context. Delta states there is no TDS on F&O (the tax head is still uncertain).
2. **Secondary/backup: Mudrex Futures** (INR margin option, official SDK, ccxt support with WebSocket, official MCP). Its weak auth model (bearer secret) and lack of a testnet are drawbacks.
3. **Data only:** Binance public dumps and WebSockets; CoinGecko for context.
4. **Avoid for execution:**
   - Offshore exchanges (Binance, Bybit): LRS/FEMA and TDS complexity, likely 30% VDA tax, and the Binance Oct-2026 incident.
   - CoinDCX futures as primary: two treasury losses, Binance liquidity dependency, no ccxt and no scoped keys (U).
   - WazirX and Giottus: no futures API found.
   - **Exness:** RBI Alert List, LRS margin bar, Windows-only MT5 automation.

---

## 10. Verified vs unverified summary

**Verified (V-direct):**
- PyPI and npm versions and dates for all libraries and MCPs in sections 4 and 6.
- ccxt 4.5.96 exchange coverage: delta with global hosts and no WS; mudrex swap with WS; no coindcx.
- Official Delta MCP behaviour: key-only gate, no caps or confirmation, telemetry headers, IP whitelist on trading keys, tool list.
- Delta India REST and testnet base URLs. Mudrex SDK rate limits and auth header.
- Binance public-data intervals and publishing cadence.
- MetaTrader5 wheels are Windows-only.
- Last-commit dates of the cloned repos.

**Verified (V-source, URL cited, page not opened directly):**
- Budget 2026: 30% tax and 1% TDS unchanged; new penalties for reporting entities. TDS moved to s.393(1) Sl. 8(vi).
- 18% GST on fees.
- FIU notice rounds (Dec 2023, 1 Oct 2025, 9 Sep 2026). Binance, Bybit and KuCoin registrations and penalties. OKX exit.
- LRS margin-remittance prohibition (RBI Master Direction and FAQ). RBI 3 Feb 2022 caution.
- Exness on the RBI Alert List since 7 Sep 2022. Alert List updated 19 Nov 2025 (95 entities).
- ED OctaFX actions (2022–Oct 2025). Exness India onboarding halt (Jul 2025).
- CoinDCX hacks (Jul 2025, Oct 2026) and futures reduce-only on 30 Oct 2026. Binance's ~$6.3B incident and withdrawal restoration (26 Nov 2026).
- WazirX restructuring, restart and INR futures. Giottus perps.
- Delta fixed ₹85/$ rate and INR-only funding; Delta fees 0.02%/0.05%; candles ≤2,000 per request.
- CoinDCX futures 100x, ₹100 minimum and fees. Mudrex BTCUSDT specs.
- CoinGecko Demo 100/min and 10k/month. CoinMarketCap official MCP endpoint.

**Unverified / assumption (U):**
- Discussion-paper status after mid-2026.
- Taxation head for crypto perpetuals (VDA vs business), and whether TDS applies to them.
- Delta FIU registration number; Delta India max leverage; Delta WebSocket host and numeric rate limits.
- Pi42 fees and FIU status. CoinSwitch margin currency and leverage. Mudrex leverage and fees.
- Binance futures access for Indians. Bybit TDS handling and fees. Bybit Feb-2025 hack (background knowledge).
- Binance Agent OS MCP details.
- CoinDCX key scoping and rate limits.
- Exness API outside MT5; Exness ToS clause text; Exness India status in Dec 2026.
- Classification of Exness BTC CFDs (VDA vs derivative).
- Any Alert List update after Nov 2025.
- BTC price used for sizing.

## Sources (key URLs)
- PIB, FIU notices to 25 offshore VDA SPs (1 Oct 2025): https://pib.gov.in/PressReleasePage.aspx?PRID=2173758
- FIU 15 more notices (Sep 2026): https://www.outlookmoney.com/invest/fiu-ind-issues-notices-to-15-crypto-platforms-seeks-takedown-of-apps-urls ; https://inc42.com/buzz/fiu-issues-notices-to-15-crypto-platforms-initiates-takedown/
- FIU registered count and no public register: https://infinilex.io/insights/fiu-ind-registered-vasp-list/
- Budget 2026 crypto tax: https://www.coindesk.com/markets/2026/02/02/india-s-budget-2026-keeps-crypto-taxes-tds-unchanged-adds-usd545-penalty-for-lapses
- TDS s.393(1): https://blog.tdsman.com/2026/05/tds-on-virtual-digital-assets-section-3931-194s/
- Crypto F&O tax debate: https://www.koinx.com/in/crypto-tax-stories/crypto-futures-traders-in-india-are-filing-taxes-under-two-different-systems
- Delta TDS/VDA FAQs: https://deltaexchangeindia.freshdesk.com/support/solutions/articles/80001132760 ; …/80001132761
- GST on crypto fees: https://www.koinx.com/in/tax-guides/gst-on-crypto-india
- Discussion paper delay: https://www.cryptotimes.io/2026/04/01/indias-crypto-policy-delayed-again-as-rbi-blocks-discussion-paper/
- RBI LRS Master Direction: https://www.rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=10192 ; RBI forex FAQ: https://rbi.org.in/Scripts/FAQView.aspx?Id=146
- RBI caution, 3 Feb 2022: https://www.rbi.org.in/commonman/Upload/English/PressRelease/PDFs/PR166003022022.pdf
- RBI Alert List page: https://website.rbi.org.in/web/rbi/alert-list ; 19 Nov 2025 update: https://website.rbi.org.in/web/rbi/-/press-releases/rbi-updates-the-alert-list-of-unauthorised-forex-trading-platforms-2 ; https://taxguru.in/rbi/rbi-updates-alert-list-unauthorised-forex-trading-platforms.html
- First Alert List (Sep 2022): https://www.business-standard.com/amp/article/finance/rbi-releases-alert-list-of-34-entities-barred-from-forex-trades-122090701239_1.html
- ED OctaFX: https://enforcementdirectorate.gov.in/sites/default/files/latestnews/Press%20Release-%20PAO%20OctaFX%20-17.10.2025%204.pdf ; https://www.aninews.in/news/business/ed-freezes-bank-accounts-of-octafx-in-illegal-forex-trading-case20220929200941/
- Exness halts India onboarding: https://www.financemagnates.com/forex/exness-shuts-indian-registrations-keeps-trading-open-for-current-users/
- MetaTrader5 Python docs: https://www.mql5.com/en/docs/integration/python_metatrader5 ; PyPI: https://pypi.org/project/MetaTrader5/
- Binance FIU: https://coingape.com/binance-to-re-enter-india-as-fiu-registered-exchange-after-2m-penalty/
- Bybit FIU: https://crypto.news/bybit-registers-with-indias-fiu-after-settling-1m-non-compliance-penalty/
- OKX exit: https://cointelegraph.com/news/okx-terminates-services-india-tells-users-withdraw-funds
- Binance Oct-2026 incident: https://techcrunch.com/2026/11/01/binance-resumes-withdrawals-following-6-3-billion-breach/ ; https://en.cryptonomist.ch/2026/11/27/binance-withdrawals-reopening/
- CoinDCX: https://techcrunch.com/2025/07/21/indian-crypto-exchange-coindcx-confirms-44-million-stolen-during-hack ; https://theblock.co/news/business/2026-10-25-coindcx-confirms-16-million-loss-from-retired-wallets-days-after-ceo-called-breach-reports-a-false-alarm-431617 ; https://www.coindesk.com/markets/2026/10/30/coindcx-halts-new-crypto-futures-bets-as-binance-incident-disrupts-liquidity ; https://coindcx.com/crypto-futures/ ; https://docs.coindcx.com/
- WazirX: https://en.wikipedia.org/wiki/2024_WazirX_hack ; https://www.businesstoday.in/technology/story/wazirx-launches-crypto-futures-trading-as-exchange-pushes-recovery-after-230-million-hack-531229-2026-05-13
- Delta: https://docs.delta.exchange/ ; https://guides.delta.exchange/delta-exchange-india-user-guide/account-setup/usd-inr-rate ; https://defillama.com/exchange/delta-india/information ; https://github.com/delta-exchange/python-rest-client ; https://github.com/delta-exchange/delta-exchange-mcp ; https://mcp.delta.exchange/docs/authentication
- Mudrex: https://docs.trade.mudrex.com/docs/authentication-rate-limits ; https://docs.trade.mudrex.com/docs/get-asset-listing ; https://github.com/mudrex/mudrex-python-sdk ; https://mudrex.com/blog/mudrex-mcp-server/
- CoinSwitch API: https://api-trading.coinswitch.co/get-started/api-surfaces
- Pi42: https://docs.pi42.com/ ; https://pi42.com/futures-guide/bitcoin
- Giottus: https://www.onmanorama.com/news/business/2025/08/25/giottus-perpetual-futures-launch.html
- CoinGecko: https://www.coingecko.com/en/api/pricing ; https://github.com/coingecko/coingecko-typescript
- CoinMarketCap MCP: https://coinmarketcap.com/api/documentation/ai-agent-hub/mcp
- CCXT MCPs: https://github.com/doggybee/mcp-server-ccxt ; https://github.com/lazy-dinosaur/ccxt-mcp
- Binance MCPs: https://github.com/ethancod1ng/binance-mcp-server ; https://github.com/trustxai/binance-mcp ; https://github.com/nostoryworld/binance-agent-mcp-guide
- CoinDCX community MCP: https://github.com/Ananthzeke/coindcx-mcp-stable
- Binance public data: https://github.com/binance/binance-public-data ; https://data.binance.vision/
- Tardis Delta India: https://docs.tardis.dev/historical-data-details/delta-india
