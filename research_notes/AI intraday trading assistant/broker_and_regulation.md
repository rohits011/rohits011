# Broker API and Indian regulation: research notes (Phase 1)

Prepared 2026-12-04 for an Indian retail trader on Angel One: intraday NSE index options plus MCX (and currency), capital under ₹2 lakh, semi-automated (the system proposes, a human approves every order).
Research only. No code was written against the broker, and no account or API was signed up for or used.

## How to read these notes

Status tags used throughout:

- **[V] VERIFIED**: confirmed from a primary source (exchange or SEBI circular, official SDK source code, a broker's own notice), or from a reliable secondary summary of a named primary document. The source is given.
- **[PV] PARTLY VERIFIED**: the sources conflict, or only forum or secondary evidence exists. Treat it as indicative.
- **[U] UNVERIFIED / ASSUMPTION**: from background knowledge or an estimate. Check it before relying on it.

### Research limitations

- **Network blocks:** in this research session, WebFetch and curl could not reach `angelone.in`, `smartapi.angelone.in`, `sebi.gov.in`, `nseindia.com`, `nsearchives.nseindia.com`, `mcxindia.com`, `bseindia.com` or `mcp.kite.trade`, because those hosts are outside the session's allowed network. I could not open primary pages or PDFs directly.
- **How the facts were obtained instead:**
  - Web-search result extracts. Search returns snippets of the pages; dates are given where shown.
  - Direct reading of public GitHub source code: the official SDK, the MCP servers, Zerodha's Kite MCP and OpenAlgo, all cloned read-only.
  - A public GitHub circular tracker (`rhnvrm/stock-market-circulars`). It holds machine-generated summaries of the original NSE, BSE, MCX and SEBI PDFs, and each summary links its source PDF. Facts from it are marked [V] but labelled "via tracker summary". Before acting on an exact number, open the linked PDF.
- **Search budget:** the web-search budget for this research turn ran out near the end. These items could not be checked further: current MCX margins and prices, the SEBI turnover fee and stamp-duty rates, Angel One's market-data and API terms of use, and whether NSE's 15:40 F&O close still stands after a reported SEBI change.

---

## 1. Angel One SmartAPI

### 1.1 Cost and access

| Item | Finding | Status / source |
|---|---|---|
| Price | Free. Angel One says SmartAPI is offered "at zero cost (without any subscription charges) to all customers". Historical data is also free. | [V] Angel One knowledge-centre text quoted in search results; Chittorgarh API review (https://www.chittorgarh.com/broker/angel-broking/api-for-algo-trading-review/14/, 2026 page); SmartAPI release note "Free historical data access for Indices, NSE, NFO, BSE, BFO, MCX and CDS" (https://smartapi.angelone.in/topic/4012/...) |
| App types | You create an app on smartapi.angelone.in and get an API key and secret. The types are Trading API, Publisher API, Market Feed API and Historical Data API. | [V] Chittorgarh how-to (https://chittorgarh.com/faq_pg/how-do-i-get-my-angel-broking-api-key/3254) |
| Eligibility | You need an Angel One trading account. Since 2026, order APIs also need a registered static IP (see §3). | [V] |

### 1.2 Authentication flow and session

- **Login request:** `POST https://apiconnect.angelone.in/rest/auth/angelbroking/user/v1/loginByPassword` with body `{clientcode, password: <PIN/MPIN>, totp}`. [V] Official SDK `SmartApi/smartConnect.py`. OpenAlgo `broker/angel/api/auth_api.py` (commit 2026-12-04) does the same.
- **Request headers:** `X-PrivateKey` (API key), `X-ClientLocalIP`, `X-ClientPublicIP`, `X-MACAddress`, `X-UserType: USER`, `X-SourceID: WEB`, and `Authorization: Bearer <jwt>`. [V] SDK source.
- **TOTP:** 6-digit codes come from the base32 secret shown when you enable TOTP on the Angel One account (pyotp works). If you store that secret, login can be fully automated, but it also defeats the purpose of 2FA (see the security notes in §2). [V] SDK README; community MCP READMEs.
- **Tokens returned:** `jwtToken`, `refreshToken` and `feedToken`. The feed token is used by the WebSocket. [V] SDK README.
- **Session validity:** SmartAPI staff say the JWT lasts **24 to 28 hours from login**, and that "clients are expected to login once everyday". Using the refresh token (`generateTokens`) is unreliable: staff say a token with new expiry needs a fresh login. [PV] SmartAPI forum (https://smartapi.angelone.in/smartapi/forum/post/17327, /post/14083, /topic/4170). These are undated forum replies.
- **Regulatory overlay:** NSE implementation standards (NSE/INVG/67858, 5 May 2025) say "All API sessions shall be compulsorily logged out every day before the start of the next trading day". [V] Search extract of https://nsearchives.nseindia.com/content/circulars/INVG67858.pdf. OpenAlgo's docs note that a broker session stays valid until roughly 03:00 IST the next day. [PV]
- **Design implication:** do one fresh TOTP login every trading morning (for example around 08:30 IST). MCX trades until 23:55 IST in winter (§4.7), so a single morning login has to last until midnight. Treat any authentication error (HTTP 403 or AB10xx codes) as "log in again".

### 1.3 REST endpoints (from the official SDK route table)

The base URL is `https://apiconnect.angelone.in`. [V] Source: https://github.com/angel-one/smartapi-python/blob/main/SmartApi/smartConnect.py

- **Auth:** loginByPassword, logout, generateTokens, getProfile
- **Orders:** placeOrder, modifyOrder, cancelOrder, getOrderBook, getTradeBook, individual order details (`order/v1/details/{uniqueorderid}`), getLtpData, convertPosition
- **Portfolio and RMS:** getPosition, getHolding, getAllHolding, `user/v1/getRMS` (funds and margins), margin calculator `margin/v1/batch`, brokerage estimator `brokerage/v1/estimateCharges`
- **GTT:** createRule, modifyRule, cancelRule, ruleDetails, ruleList (under `/gtt-service/...`)
- **Market data:** `market/v1/quote` (modes LTP, OHLC and FULL; up to 50 symbols per request according to OpenAlgo's code comment), searchScrip, optionGreek, gainersLosers, putCallRatio, OIBuildup
- **Historical:** `historical/v1/getCandleData`, `historical/v1/getOIData`
- **EDIS:** verifyDis, generateTPIN, getTranStatus. These are for delivery sells and not relevant here.
- **Instrument master:** a daily JSON "OpenAPIScripMaster" file containing tokens, symbols, lot sizes and expiries. Per the forum it is refreshed daily. [PV]

### 1.4 Historical data limits

| Interval | Max days per request (current doc table, as implemented by OpenAlgo) | Older documented values |
|---|---|---|
| ONE_MINUTE | 30 | 30 |
| THREE_MINUTE | 60 | 90 |
| FIVE_MINUTE | 100 | 90 |
| TEN_MINUTE | 100 | 90 |
| FIFTEEN_MINUTE | 200 | 180 |
| THIRTY_MINUTE | 200 | 180 |
| ONE_HOUR | 400 | 365 |
| ONE_DAY | 2000 | 2000 |

- **Day windows** [PV]. The left column comes from OpenAlgo's `broker/angel/api/data.py`, labelled "as per Angel API documentation" (actively maintained, commit 2026-12-04). It matches a SmartAPI staff forum statement: "100 days data for 5 Min interval and 30 Days data for 1 Min interval" (https://smartapi.angelone.in/smartapi/forum/post/17309). The right column is an older docs table quoted on the forum.
- **Records per call** [PV]. Users have reported caps of about 500 candles per request, which staff acknowledged in an older thread (https://smartapi.angelone.in/smartapi/forum/post/11697). The 2024–25 release note mentions up to 8,000 candles, but a user reports 1-minute calls capped at about 2,000 records. Fetch in small chunks and check the candle count.
- **Segments covered** [V]: NSE and BSE indices, NSE and BSE stocks, NFO, BFO, MCX and CDS (per the release note).
- **Expired F&O and commodity contracts are not available** [V/PV]. Several staff replies say "Historical Data for Expired F&O Contracts is not provided", and the same applies to expired commodity options (https://smartapi.angelone.in/topic/4133/get-fno-data-for-expired-instrument/2, /post/18908). These replies are undated. **Consequence:** you cannot backtest index options from Angel data beyond the contracts currently listed. Either start recording your own option-chain and candle data now, or buy data (for example Fyers' Expired F&O API or vendor data, not researched here).
- **OI history:** `getOIData` exists [V].

### 1.5 WebSocket 2.0 market feed

- **URL:** `wss://smartapisocket.angelone.in/smart-stream`. Authenticated with the JWT, API key, client code and feed token. Heartbeat: text `ping` every 10 s in the SDK. [V] SDK `smartWebSocketV2.py`.
- **Modes:** 1 = LTP, 2 = Quote, 3 = SnapQuote (adds 5-level best bid/ask, upper and lower circuit, 52-week high/low), 4 = Depth (20-level). Depth mode is accepted **only for exchangeType 1 (NSE cash)**, with **at most 50 tokens**, so there is no 20-depth for NFO options or MCX. [V] SDK source.
- **Exchange type codes:** 1 nse_cm, 2 nse_fo, 3 bse_cm, 4 bse_fo, 5 mcx_fo, 7 ncx_fo, 13 cde_fo (currency). [V] SDK source.
- **Limits** [PV] (SmartAPI staff forum replies, https://smartapi.angelone.in/smartapi/forum/post/15750 and /post/17621):
  - At most **3 WebSocket connections per client code**. A fourth gets HTTP 429 "Connection Limit Exceeded".
  - At most **1,000 tokens per connection**.
  - Some users hit E1002 "Subscription Limit Exceeded" well below 1,000 tokens.
- **Order-update WebSocket:** `wss://tns.angelone.in/smart-order-update`, with a 10 s heartbeat. It pushes order status changes, so you do not need to poll the order book (limited to about 1 request per second). [V] SDK `smartWebSocketOrderUpdate.py`.

### 1.6 Documented rate limits (per client code, not per script)

| Endpoint | Per second | Per minute | Per hour | Status / source |
|---|---|---|---|---|
| loginByPassword | 1 | – | – | [PV] moderator table on forum "Changes in API Rate Limit" (https://smartapi.angelone.in/smartapi/forum/post/16438) |
| placeOrder / modify / cancel / GTT create-modify-cancel | **10 OPS, enforced since the SEBI compliance changes** (older table: placeOrder 20/s, 500/min, 1000/hr) | 500 | 1000 | [PV] SmartAPI notice "Important Updates to SmartAPI in Compliance with SEBI Guidelines" (https://smartapi.angelone.in/smartapi/forum/post/18242) says 10 OPS on order APIs. The 500/min and 1000/hr figures are from the older table. |
| getCandleData / getOIData | 3 (strict rolling 1-second window; OpenAlgo paces at 2/s) | 180 (staff said 180 was intended; some posts say 500) | 5,000 | [PV] forum, plus OpenAlgo code comment |
| market quote | 10 (50 symbols per request) | – | – | [PV] OpenAlgo code comment citing the docs |
| getLtpData | 10 | – | – | [PV] Chittorgarh |
| getOrderBook / getTradeBook | about 1 | – | – | [PV] Chittorgarh; forum |

A rate-limit rejection comes back as HTTP 403 with "Access denied because of exceeding access rate", or 429. Some users get AB1021 "Too many requests" even at low call rates (https://smartapi.angelone.in/smartapi/forum/post/19218). [PV]

### 1.7 Official Python SDK: smartapi-python

- **PyPI:** latest version **1.5.5, uploaded 2025-02-07** (`pip install smartapi-python`). [V] https://pypi.org/pypi/smartapi-python/json, checked 2026-12-04.
- **GitHub:** https://github.com/angel-one/smartapi-python (the PyPI homepage still points at the old `angelbroking-github` organisation). Last commit on `main`: **2025-05-27** ("Merge pull request #60 PlaceOrderFix"). Before that: 2025-02-07 ping_payload fix and 2025-01-23 place-order fix. `version.py` in the repo still says 1.5.3, which does not match PyPI. [V] Shallow clone, 2026-12-04. I could not get the star count because the GitHub API was blocked.
- **Code-quality and security issues seen in the source** [V] (read directly):
  1. All WebSocket clients call `run_forever(sslopt={"cert_reqs": ssl.CERT_NONE})`, which **disables TLS certificate verification** on the market-data and order-update sockets.
  2. The `SmartConnect` class body calls `https://api.ipify.org` **at import time** (a third-party call). In a `finally` block it then **overwrites the public IP with a hardcoded `106.193.147.98` and the local IP with `127.0.0.1`**. The constructor's `clientPublicIP` and `clientLocalIP` arguments are ignored. As a result, the X-ClientPublicIP header never reflects your real (whitelisted) IP. The server probably enforces the static IP from the TCP source address, but this is unconfirmed.
  3. Every instantiation creates `logs/<date>/app.log` in the current directory.
  4. `version.py` contains a commented-out PyPI upload token string. This is a hygiene red flag even if the token was revoked.
- **Recommendation for Phase 2:** use a thin REST client of your own, or a vetted, maintained implementation (for example OpenAlgo's `broker/angel`), rather than the official SDK unchanged.

### 1.8 Known reliability issues reported by users

All [PV]; these are forum anecdotes.

- **AB1004 "Something Went Wrong, Please Try After Sometime".** Recurring in 2025–26, mostly on getCandleData, sometimes on login. It is often caused by wrong date formats; at other times it was fixed server-side without explanation. Threads: https://smartapi.angelone.in/smartapi/forum/post/18794, /post/17720, /post/17265.
- **WebSocket drops.** Mid-session disconnects ("suddenly lost connection 14:50") and handshake 404 and 429 errors are reported. Staff advise implementing your own reconnect logic. https://smartapi.angelone.in/smartapi/forum/post/17267, /post/17672
- **TOTP AB1050 "Invalid totp".** Usually caused by clock skew or using the wrong secret.
- **Market orders rejected.** Rejections because of a non-zero price field, exchange range or circuit checks, or exchange-side errors (https://smartapi.angelone.in/topic/4218/unable-to-place-market-order). An MCX-wide order-rejection incident on 2026-01-28 affected all brokers (Zerodha bulletin https://zerodha.com/marketintel/bulletin/440714/orders-rejected-in-mcx-segment-2).
- **Architecture takeaways:**
  - Make every call idempotent.
  - Reconcile against the order book after timeouts.
  - Use exponential backoff.
  - Run a WebSocket watchdog.
  - Never assume a timed-out order failed.

### 1.9 MCX and currency via API

- **MCX** [V]: supported for market data (exchangeType 5 `mcx_fo`) and historical data. MCX orders use exchange `MCX` in the order APIs; the SDK route table is exchange-agnostic and OpenAlgo maps MCX for Angel. Exchange-level conditions for algo orders on MCX (static IP, no market or IOC orders for algos) are in §3.
- **Currency** [V]: supported via exchangeType 13 `cde_fo` (NSE CDS) and BCD, with free historical data. **However, see §4.8.** RBI rules mean INR currency derivatives may only be traded against a genuine underlying forex exposure, so speculative intraday currency trading is effectively not open to this trader.

---

## 2. MCP servers for Angel One, plus references

No official Angel One MCP server was found [V]: searches of GitHub, mcp.so, glama.ai, lobehub and mcpservers.org found only community projects. Each community repo below was cloned on 2026-12-04 to check its last commit and tool list. Star counts could not be read because the GitHub API was blocked; aggregator pages show about 0 to a few stars.

| Repo | Language | Last commit | Tools exposed | Places orders? | Safety features | Notes |
|---|---|---|---|---|---|---|
| https://github.com/pyalgobot/angelone-mcp | Python | 2026-08-29 (initial import 2026-08-28) | 32: login/logout, profile, place/modify/cancel order, order book, trade book, order details, positions, holdings, all holdings, RMS, convert position, GTT create/modify/cancel/details/list, LTP, quote, search scrip, candles, OI data, option Greeks, gainers/losers, PCR, OI build-up, NSE/BSE intraday, margin, estimate charges | **Yes** | Client-side rate pacing, auto re-login, session persisted to disk. README warns that "This places real orders on a real trading account". No dry-run found. | Stores the TOTP secret in env. Listed on mcpservers.org. |
| https://github.com/ameernoufil/angel-one-mcp (npm `angel-one-mcp` 1.0.10, 2026-05-22) | TypeScript | 2026-05-22 | About 30: auth, orders, GTT, portfolio, funds, market data, Greeks, PCR, margin and brokerage estimates | **Yes** | **Soft and hard order-quantity and order-value limits** (soft limit overridable with `force:true`; hard limits need an env change and restart). LTP-based value check for MARKET orders. | Needs `ANGEL_PASSWORD` (MPIN) and `ANGEL_TOTP_SECRET` in env. |
| https://github.com/bhavesh0009/angel-one-mcp-server | Python | 2025-07-26 | About 20, including place/modify/cancel order and create GTT | **Yes** | `DRY_RUN_MODE` and `MAX_ORDER_QUANTITY` | Inactive since mid-2025. |
| https://github.com/tamil3yashni-ship-it/angel-one-mcp-server | Node.js (single 222-line `server.js`) | 2026-06-13 | login, get_ltp, get_holdings, get_positions, place_order (`dryRun` flag) | **Yes** | dryRun | A starter template served over HTTP. Its README itself says it needs rate limiting, IP whitelisting and an order-confirmation workflow before production use. |
| https://github.com/marketcalls/openalgo (broker-agnostic, supports Angel One) | Python | **2026-12-04** (very active) | 51 MCP tools: orders, smart orders, option chain, quotes, history, positions and more | **Yes, but configurable** | Per-tool `readOnlyHint` and `destructiveHint`. `OPENALGO_MCP_READ_ONLY=1` and toolset narrowing are enforced at startup. Remote MCP over OAuth with separate `write:orders` scope, admin approval of clients, TOTP re-auth for the write scope, write rate limits, JSONL audit log, and an "Analyzer" sandbox mode. | Self-hosted, so it runs on your own static-IP box, which fits the SEBI "logic at client end" model. Its docs note that SEBI static-IP whitelisting has been in force since 1 April 2026. |

All entries above [V], from the cloned source and READMEs.

### Security concerns, common to all of them

1. **Credentials in env files.** They require the API key, client code, MPIN **and the TOTP seed** in an env file. Anyone who has that file can log in and trade, so 2FA becomes single-factor. Mitigations:
   - Use an OS keyring or secrets manager.
   - Keep the order-placing component on the static-IP host.
   - Never give the LLM process direct access to the credentials.
2. **LLM tool access is effectively remote code execution against your trading account.** Prompt injection through tool output (news, symbols, broker text) could trigger an order. OpenAlgo's "trust envelope" and read-only mode help.
3. **Recommended pattern for this project:** the LLM gets **read-only** tools and a `propose_order` tool that only writes a pending proposal. A separate, deterministic, non-LLM service sends the approved order after the human clicks Approve. That service runs pre-trade risk checks (maximum lots, maximum loss, allowed instruments, LIMIT orders only).
4. **Community code risk.** These are unaudited repos with few stars and one maintainer. Any of them could exfiltrate credentials. Pin a commit and review the code before use.

### Reference point: Zerodha Kite MCP

All [V]: https://github.com/zerodha/kite-mcp-server (last commit 2026-07-10, "authorize interstitial for legacy mcp login"), and the Z-Connect launch post (May 2025) https://zerodha.com/z-connect/?p=414246.

- **Hosted endpoint** `https://mcp.kite.trade/mcp`: OAuth login, no API key needed. In the README's words, it "excludes potentially destructive trading operations for security". The launch post says "all operations are read-only – order placement is not available except for GTT orders".
- **Self-hosted** with your own Kite Connect key: the full tool set, including `place_order`, `modify_order`, `cancel_order` and GTT tools. The `EXCLUDED_TOOLS` env var can make it read-only.
- **Open question:** a Kite forum thread asks for broker-enforced read-only access (https://kite.trade/forum/discussion/16391/...). I found no official answer.

---

## 3. SEBI retail algo framework: status as of December 2026

### 3.1 Timeline

| Date | Event | Status / source |
|---|---|---|
| 4 Feb 2025 | SEBI circular SEBI/HO/MIRSD/MIRSD-PoD/P/CIR/2025/0000013, "Safer participation of retail investors in Algorithmic trading". Originally effective 1 Aug 2025. | [V] https://www.sebi.gov.in/legal/circulars/feb-2025/safer-participation-of-retail-investors-in-algorithmic-trading_91614.html |
| 5 May 2025 | NSE implementation standards, NSE/INVG/67858 | [V] https://nsearchives.nseindia.com/content/circulars/INVG67858.pdf (via search extract) |
| Jul 2025 | Deadline extended to 1 Oct 2025 | [V] SEBI and NSE circulars (tracker: NSE 2025-07-30) |
| 30 Sep 2025 | SEBI glide path: brokers that are ready go live from 1 Oct 2025. Milestones: 31 Oct 2025 (apply to register retail algo product), 30 Nov 2025 (registration complete), 3 Jan 2026 (mock session). Brokers that miss them are barred from onboarding new API-algo retail clients from **5 Jan 2026**. **Full mandatory implementation from 1 Apr 2026.** | [V] https://www.sebi.gov.in/legal/circulars/sep-2025/extension-of-timeline-...-_96979.html; NSE reminder INVG71469 (25 Nov 2025), via tracker summary |
| 3 Nov 2025 | NSE FAQ on retail algo | [V] https://nsearchives.nseindia.com/web/sites/default/files/inline-files/FAQ_Retail_Algo_03112025_NSE.pdf (via search extracts) |
| 1 Apr 2026 | Angel One: API orders accepted only from the registered primary static IP | [V] Angel One, "What's Changing in Angel One's SmartAPI Access from April 1, 2026" (Mar 2026) https://www.angelone.in/news/market-updates/what-s-changing-in-angel-one-s-smartapi-access-from-april-1-2026 |
| 15 Oct 2026 | MCX advisory MCX/CTCL/581/2026, reiterating the rules: no open APIs, client-specific API key, static IP whitelisting with 2FA, unique algo ID tagging, broker servers in India, 5-year audit trail | [V] via tracker summary of the MCX PDF, and TeamLease RegTech |
| **20 Nov 2026** | **NSE circular: static IP access must NOT be given to retail clients who do not qualify as "tech-savvy retail investors"** (individuals who write their own algos with programming knowledge), effective immediately. Brokers must obtain an undertaking from eligible clients: the client accepts responsibility for losses from their own algo's logic and waives recourse to the exchange's investor-grievance mechanism for such losses. Monetary penalties apply to brokers, and empanelled algo providers can lose empanelment. | [V] Angel One news (23 Nov 2026) https://www.angelone.in/news/market-updates/nse-limits-static-ip-access-in-retail-algo-trading-sets-penalties-for-brokers; BusinessWorld https://www.businessworld.in/article/nse-tightens-retail-algo-trading-rules-warns-brokers-of-penalties-for-static-ip-violations-634832; MediaNama (Nov 2026). The circular number ("58/2026" per TeamLease) and the "₹5,000 per client" penalty figure are [U]. |
| 25 Nov 2026 | MCX/COMP/663/2026: the same prohibition on giving static IP access to ineligible retail clients, effective immediately | [PV] TeamLease RegTech summary, via search |

### 3.2 What applies to a retail user who uses Angel One's API for their own account

| Requirement | Detail | Status |
|---|---|---|
| No open APIs | Access only through a unique, client-specific API key plus a broker-whitelisted static IP | [V] SEBI circular (via secondary sources); MCX advisory |
| Static IP | Required **for order placement** by a "tech-savvy" client whose algo logic runs on their own machine. Angel One applies it only to place, modify and cancel orders and GTT create, modify and cancel; quotes, history and the WebSocket do not need it. | [V] Angel One FAQ; NSE FAQ; [PV] SmartAPI forum posts 18243 and 18838 |
| Static IP mechanics at Angel One | Register a **Primary Static IP** in the SmartAPI dashboard (Add App, then Primary Static IP). Each primary IP can be tied to **only one app**. The mapped IP can be changed **at most once per calendar week**. | [PV] Angel One news, forum posts, search extracts |
| OPS threshold | **10 orders per second per exchange per client.** Below it, no strategy registration is needed. Above it, the algo must be registered with each exchange and gets a unique algo ID. Angel One enforces a **10 OPS** cap on order APIs, cancellations included. | [V] Angel One knowledge centre "SEBI Algo Trading Rules"; Upstox and Fyers notices; SmartAPI notice |
| Are human-approved API orders "algo"? | **Yes, for tagging purposes.** The NSE FAQ says "all orders received via API from clients are considered Algo orders and require appropriate tagging, including standardised tagging for cases where the OPS is within the threshold of 10 OPS" (a generic exchange-provided algo ID). A click-to-approve flow that sends orders through SmartAPI is therefore an API (algo) order. It needs the static IP, but it stays far below 10 OPS, so no strategy registration is needed. No regulator text was found that exempts "human-confirmed" API orders. | [V] NSE FAQ (via search extract); the absence of an exemption is [PV] |
| 2FA / OAuth | The SEBI circular requires OAuth-based authentication and 2FA for API access. SmartAPI's personal Trading API uses client code, PIN and TOTP; I could not verify whether Angel One has moved personal apps to OAuth. | [PV] |
| Daily logout | API sessions must be logged out before the next trading day | [V] NSE/INVG/67858 |
| Market and IOC orders | NSE FAQ (citing NSE/MSD/67753, 29 Apr 2025): **algo orders of market type are not permitted.** The IOC-plus-market prohibition is stated for the commodity segment. Brokers (Angel One, Motilal Oswal, Kotak Neo) describe market and IOC orders as prohibited for API/algo orders from 1 Apr 2026, with rejection at exchange level. NSE and BSE penalise algo market orders (BSE notice 20251010-20; exemption only inside the closing auction session, BSE 31 Jul 2026). | [V] NSE FAQ and broker notices via search; [V] BSE notice via tracker |
| **Design implication** | Send only LIMIT orders (for example marketable limits at LTP ± a buffer) and SL-LIMIT stops. Do not use MARKET, SL-M or IOC orders from the API. | – |
| Kill switch and audit | Brokers must provide a kill switch per algo ID (BSE RTRMS kill-switch UI, 27 Apr 2026) and keep 5-year audit trails | [V] tracker summaries |
| Mock trading | Angel One: clients whose own logic runs at their end are exempt from mandatory monthly mock trading. Other entities must take part. | [V] Angel One FAQ (search extract) |
| Order-to-trade ratio (OTR) | From 6 Apr 2026, option orders within ±40% of LTP or ±₹20 (whichever is higher) are exempt from OTR penalties. Avoid spraying far-away limit orders. | [V] SEBI 4 Feb 2026 and NSE 2 Apr 2026 circulars, via tracker |

### 3.3 Broker obligations (Angel One's side)

- Get exchange approval for each algo and tag every API order with an algo ID (generic below 10 OPS) [V].
- Treat empanelled algo providers as agents, and handle complaints [V].
- Keep order-routing servers in India and audit trails for 5 years [V].
- Run RMS checks on API orders [V].
- Enforce the static-IP whitelist and 10 OPS [V].
- From 20 Nov 2026: give static IP only to eligible "tech-savvy" clients who have signed the undertaking [V].

### 3.4 Practical status for this trader (late 2026)

1. To place orders through SmartAPI, the trader must **self-declare as a tech-savvy retail investor**: they write or control the algo code, and the logic runs at their end. They must sign Angel One's undertaking (accepting their own algo losses and no exchange grievance recourse) and register a static IP. The exact form and process now used by Angel One is [U]. It probably appears in the SmartAPI dashboard after 20 Nov 2026; confirm with Angel One.
2. The order-sending component must run from that **fixed public IP**. Options are a static IP from an ISP, or a small cloud VM with a reserved IP, preferably in an Indian region; whether a non-Indian client IP is allowed is [U]. Home broadband with a dynamic IP will not work. Because the IP can be changed only once a week, a failover IP is constrained. It is [U] whether Angel One allows a secondary IP.
3. Read-only data (quotes, candles, WebSocket) can run anywhere. The analysis/LLM part can therefore live elsewhere. Only the "order executor" must sit on the static-IP host.
4. Using a third-party (empanelled) algo platform instead: the platform runs on broker infrastructure and you need no static IP of your own, but you are limited to that vendor's registered strategies. This does not suit a custom AI assistant.

---

## 4. Other Indian rules relevant to an intraday index-options and MCX trader with under ₹2 lakh

### 4.1 Index derivative lot sizes (current)

| Index (exchange) | Lot size | Weekly expiry? | Expiry day | Status / source |
|---|---|---|---|---|
| Nifty 50 (NSE) | **65** (from 75; first monthly expiry with new lot 27 Jan 2026) | **Yes** (NSE's only weekly) | Tuesday (weekly and monthly; NSE moved to Tuesday in Sep 2025) | [V] NSE circular FAOP70616 (3 Oct 2025), via tracker; Business Standard on the Tuesday shift |
| Nifty Bank (NSE) | **30** (from 35) | **No** (weeklies discontinued Nov 2024) | Monthly, last Tuesday | [V] same circular; NSE discontinuation Oct 2024 |
| Nifty Financial Services (NSE) | **60** (from 65) | No | Monthly | [V] |
| Nifty Midcap Select (NSE) | **120** (from 140) | No | Monthly | [V] |
| Nifty Next 50 (NSE) | 25 (unchanged) | No | Monthly | [V] |
| Sensex (BSE) | **20** for Nov and Dec 2026 expiries; **25 from January 2027 expiries** | **Yes** (BSE's only weekly) | Thursday | [V] BSE notice 20260930-58 (30 Sep 2026), via tracker; Fyers notice https://fyers.in/notice-board/revision-in-market-lot-sizes-for-stock-and-index-derivative-contracts-on-nse-and-bse |
| Bankex, Sensex 50 (BSE) | – | No | – | [V] |

- No NSE index lot change was found in the Sep 2026 review [PV]. Always read the lot size from the daily instrument master; never hardcode it.
- Minimum contract value at introduction is ₹15–20 lakh (SEBI, Oct 2024). Lot sizes are reviewed twice a year. [V] SEBI/NSE (secondary).
- **Notional exposure:** one Nifty lot is about 65 × index level. With Nifty near 25,000 that is about ₹16 lakh [U: the level is an assumption]. With under ₹2 lakh of capital, futures and option *selling* (about ₹1–1.5 lakh+ margin per lot, [U]) are barely feasible. Option *buying* (premium only) is the realistic route, since the full premium is collected upfront.
- **Weekly expiries:** SEBI rules from 20 Nov 2024 allow one weekly benchmark per exchange [V]. In Feb 2026 the SEBI Chairman said the existing weekly expiry structure would continue [PV] (5paisa report, https://www.5paisa.com/news/big-relief-for-fo-traders-sebi-not-considering-new-curbs-says-chief-tuhin-kanta-pandey). No 2026 decision to remove weeklies was found [PV].

### 4.2 SEBI F&O measures from the 1 Oct 2024 circular, plus later changes

| Measure | Effective | Status |
|---|---|---|
| Upfront collection of option premium from buyers (no intraday leverage on premium) | 1 Feb 2025 | [V] Business Standard; Zerodha Z-Connect |
| Removal of calendar-spread margin benefit on expiry day (index derivatives); extended to single-stock derivatives by SEBI on 5 Feb 2026 | 1 Feb 2025 / 2026 | [V] (tracker summary for 2026) |
| Additional 2% ELM on short options on expiry day | 20 Nov 2024 | [V] |
| Intraday monitoring of position limits (at least 4 random snapshots a day, one between 14:45 and 15:30); intraday limits of ₹5,000 cr net and ₹10,000 cr gross futures-equivalent per entity (SEBI 1 Sep 2025). Not binding for a small trader. | 1 Apr 2025 / Sep 2025 | [V] NSE SURV69971 via tracker |
| One weekly expiry index per exchange; minimum contract size ₹15 lakh | 20 Nov 2024 | [V] |
| NSE F&O pre-open session (eligible contracts) | live 8 Dec 2025 | [V] tracker |
| NSE equity derivatives normal market close moved to **15:40** (closing auction session in the cash market 15:15–15:35) | 3 Aug 2026 | [V] NSE FAOP74467 (29 May 2026) via tracker. A later SEBI rework of the closing auction is reported (Outlook Business), so check current hours [PV]. Angel One's intraday auto-square-off time is [U]. |

### 4.3 Latest SEBI study on individual F&O traders

[V] SEBI press release and DEPA studies, Aug 2026: https://www.sebi.gov.in/media-and-notifications/press-releases/aug-2026/sebi-studies-indicate-key-trends-in-retail-participation-trading-behaviour-and-profitability-in-the-equity-derivatives_103838.html (via tracker summary). Business Today, 14 Nov 2026.

- **FY26:** **87.7% of individual equity-derivative traders made net losses.** Aggregate net loss was **about ₹91,685 crore** (FY25: about ₹1.12 lakh crore revised; the original FY25 study reported 91%). Average loss was about ₹1.17 lakh per trader [PV].
- About **92% of individuals' losses came from options**.
- Individuals paid **about ₹25,000 crore in transaction costs** in FY26.
- About **59% of index-option turnover was in same-day-expiry (0DTE) contracts**, and 97% within one week of expiry.
- About 78% of traders had equity portfolios under ₹1 lakh, and small-portfolio traders accounted for about 70% of losses.
- 99% of proprietary traders' and FPIs' profits were made by algo entities.
- Active individual traders fell about 20%, from 98.1 lakh to 78.6 lakh.

### 4.4 Transaction costs: NSE index options at Angel One

| Component | Rate (Dec 2026) | Status / source |
|---|---|---|
| Brokerage | **₹20 per executed order** (flat, F&O). SmartAPI orders carry the same brokerage; no API fee. | [PV] Angel One brokerage page https://www.angelone.in/angel-one-brokerage-charges (search extract shows ₹20 per executed order for commodity F&O; F&O options at ₹20 flat per order is long-standing). The Nov 2025 pricing update changed equity delivery and intraday only (lower of ₹20 or 0.1%, minimum ₹5). |
| STT, options sell | **0.15% of premium** (was 0.10%), from 1 Apr 2026 | [V] NSE circular FATAX73524 (31 Mar 2026), Finance Act 2026, via tracker; Business Standard 1 Feb 2026 |
| STT, options exercised | **0.15% of intrinsic settlement value** (was 0.125%). Avoid letting ITM options expire. | [V] same |
| STT, futures sell | 0.05% (was 0.02%) | [V] same |
| NSE exchange transaction charge, options | **₹3,552 per crore of premium plus ₹1 IPFT = ₹3,553 per crore (0.03553%)**, from 1 Mar 2026 (was 0.03503% plus ₹50/cr IPFT) | [V] NSE/FA/73061 (27 Feb 2026) via tracker |
| BSE (Sensex) options exchange charge | ₹3,250 per crore of premium (0.0325%) | [PV] Business Standard, Sep 2024; not rechecked for 2026 |
| SEBI turnover fee | ₹10 per crore (0.0001%) | [U] standard rate, not rechecked |
| Stamp duty | 0.003% on the buy side (options premium) | [U] standard since Jul 2020, not rechecked |
| GST | 18% on brokerage, exchange charges and SEBI fee | [U] standard |

**Worked example** [V arithmetic on the rates above]: one Nifty lot (65), buy at ₹100 and sell at ₹110.

- Charges: brokerage ₹40, STT ₹10.73, exchange ₹4.85, SEBI ₹0.01, stamp ₹0.20, GST ₹8.08.
- **Total ≈ ₹63.9 per round trip per lot**, about **₹0.98 of premium per unit to break even**.
- Gross P&L ₹650, net ≈ ₹586.
- On a ₹10 loss, the net loss is ≈ ₹711.

Other examples:

- 1 BankNifty lot (30), ₹300 to ₹320: ≈ ₹69.7 total, about ₹2.32 per unit.
- 1 Sensex lot (20), ₹200 to ₹210: ≈ ₹56.8 total, about ₹2.84 per unit.
- **Flat brokerage dominates at one-lot size.** With multiple partial exits (more orders), costs rise ₹23.6 per extra order (₹20 plus GST).

### 4.5 Transaction costs: MCX at Angel One

| Component | Rate | Status |
|---|---|---|
| Brokerage | ₹20 per executed order (free up to ₹500 in the first 30 days) | [V] Angel One brokerage page (search extract) |
| MCX transaction charges | Futures **0.00210%**, options **0.0418%** of premium (Angel One schedule) | [V] Angel One page (search extract); MCX rates were not checked directly |
| CTT (Commodity Transaction Tax) | Non-agri futures 0.01% on sell; options 0.05% on sell (premium). I could not check whether the 2026 Finance Act changed CTT. | [PV] Chittorgarh 2026 page |
| Stamp duty | Futures 0.002% buy; options 0.003% buy | [U] |
| SEBI fee | ₹10 per crore | [U] |
| GST | 18% | [U] |

**Worked examples** [arithmetic, with prices as ASSUMPTIONS]:

- Crude Oil Mini, 10 bbl, ₹6,000 to ₹6,020: ≈ **₹57.5** total (₹5.75 per bbl), against a ₹200 gross gain.
- Natural Gas Mini, 250 mmBtu, ₹300 to ₹302: ≈ ₹60.2 total (₹0.24 per mmBtu).
- Gold Petal, 1 g, ₹13,000 to ₹13,050: ≈ **₹49.4 costs against a ₹50 gain**. Gold Petal is barely tradable intraday with ₹20-per-order brokerage.

### 4.6 MCX small contracts (for under ₹2 lakh capital)

| Contract | Unit | Notes | Status |
|---|---|---|---|
| Gold Petal (GOLDPETAL) | 1 g | Smallest gold contract; listed in the MCX Dec 2026 launch calendar | Existence [V] (MCX circular 30 Nov 2026 via tracker); unit [U] |
| Gold Guinea | 8 g | Listed Dec 2026 | Existence [V], unit [U] |
| Gold Ten (GOLDTEN) | 10 g, tick ₹1 | New contract; April 2027 contract launched 2 Nov 2026. **Initial margin minimum 6% or SPAN, whichever higher, plus 1% ELM** | [V] MCX circular 30 Oct 2026 via tracker |
| Gold Mini (GOLDM) | 100 g | | [U] |
| Silver Micro (SILVERMIC) | 1 kg | Listed Dec 2026 | Existence [V], unit [U] |
| Silver 100 | 100 g (by name) | Listed Dec 2026 | Existence [V], unit [U] |
| Silver Mini (SILVERM) | 5 kg | | [U] |
| Crude Oil Mini (CRUDEOILM) | 10 barrels | | [U] |
| Natural Gas Mini (NATGASMINI) | 250 mmBtu | Futures (and options per circular wording) re-launched 28 Oct 2026 | Existence [V] (MCX circular 23 Oct 2026); unit and options availability [U] |

- **Approximate margin:** contract value × (SPAN% + ELM%). Indicative [U] ranges:
  - Bullion: about 7–12% of contract value (Gold Petal at an assumed ₹13,000 per g gives about ₹1–1.5k per lot; Silver Micro at an assumed ₹1.5 lakh per kg gives about ₹15–20k).
  - Crude Oil Mini: about 25–40% (≈ ₹15–25k per lot at an assumed ₹6,000 per bbl).
  - Natural Gas Mini: about 30–50% (≈ ₹25–35k per lot at an assumed ₹300).
  - Verify on Angel One's margin calculator or the SmartAPI `margin/v1/batch` endpoint before sizing anything. **None of these prices or margins were verified for Dec 2026.**
- **MCX trading hours** [V] (MCX circular 29 Sep 2026, via tracker): from **2 Nov 2026 to 12 Mar 2027** (US winter), non-agri commodities trade **09:00–23:55**. US-summer hours are typically 09:00–23:30 [U].
- Since NSE also has a commodity segment (NSE circular "Trading hours for commodity derivatives segment", 9 Feb 2026), MCX-style contracts also trade on NSE [PV].
- SEBI extended the suspension of 7 agri commodity derivatives to 31 Mar 2027 [V] (tracker). It does not affect bullion or energy.

### 4.7 Intraday session constraints that matter for architecture

- NSE F&O: pre-open 09:00–09:08, continuous trading from 09:15; normal close 15:40 since 3 Aug 2026 [V, PV on later changes].
- BSE derivatives: continuous trading 09:15–15:40 from 3 Aug 2026 [V] (BSE notice, via tracker).
- MCX: 09:00–23:55 in winter [V].
- **One daily login must cover about 15 hours.** Schedule the login before 09:00, and add re-login on authentication failure.

### 4.8 Currency derivatives: a scope warning

- [V] NSE circular CD73307 (Circular 10/2026, 16 Mar 2026), via tracker, reiterating RBI's 5 Jan 2024 directions and 4 Apr 2024 press release. Participants in **INR-involving exchange-traded currency derivatives must have a valid underlying contracted forex exposure**, not hedged elsewhere. The USD 100 million limit is only the threshold *without documentary evidence*; the exposure must still exist.
- **A retail trader speculating intraday in USDINR, EURINR and similar pairs, with no forex exposure, is outside these rules.**
- Cross-currency pairs (EURUSD and similar) on Indian exchanges: rules not checked [U].
- **Recommendation:** drop currency from the Phase 2 scope unless the trader has genuine forex exposure.

---

## 5. Market data licensing and free data sources

### 5.1 Using broker-API data for personal automated analysis

- Using your own broker's real-time feed for your own trading decisions is the purpose of the API and is permitted [PV, inferred from the product's stated purpose]. I could not read Angel One's SmartAPI terms of use because the host was blocked [U]. Brokers' API terms usually forbid redistribution or resale of exchange data.
- **SEBI price-data rules** [V] (SEBI circular 8 May 2026, "Norms for sharing and usage of price data for educational purposes", https://www.sebi.gov.in/legal/circulars/may-2026/norms-for-sharing-and-usage-of-price-data-for-educational-purposes_101293.html, via tracker):
  - Sharing price data for education or awareness now requires a **30-day lag** (earlier a 1-day lag under the 24 May 2024 circular).
  - Using price data "for sole educational purposes" also needs a 30-day lag (earlier 3 months, under the 29 Jan 2025 circular on association with unregistered entities).
  - Data recipients sign agreements with anti-misuse and audit-trail clauses.
- **Implications:**
  - Storing data locally for your **own** analysis and backtesting is fine [PV].
  - Do **not** publish live or recent prices, signals or charts built from them (for example a public dashboard, Telegram channel or YouTube) without the 30-day lag and without being SEBI-registered. Giving recommendations to others also brings in SEBI Research Analyst or Investment Adviser rules [U, not researched].
  - Keep the tool single-user.

### 5.2 Free or cheap alternative data sources

| Source | What you get | Reliability and terms of use |
|---|---|---|
| **Angel One SmartAPI** (primary) | Real-time WebSocket; history for live contracts (NSE, NFO, BSE, BFO, MCX, CDS) | Free [V]. No expired F&O [V]. Rate limits apply. |
| NSE website and archives (bhavcopies, F&O EOD bhavcopy, option chain JSON) | End-of-day files, including all F&O contracts. This is the best free way to build an **EOD** options history yourself. | Official data, but nseindia.com blocks bots and its terms of use restrict automated access [PV]. Archive downloads are commonly used. |
| `jugaad-data` (https://github.com/jugaad-py/jugaad-data) | Python wrapper for NSE historical and live pages, bhavcopies | Actively maintained: v0.37.4 on PyPI 2026-11-21, last commit 2026-11-22 [V]. Scrapes NSE, so it breaks when NSE changes its site, and NSE's terms of use apply. |
| `nsepython` (https://github.com/aeron7/nsepython) | NSE option chain, quotes, history | v2.101, 2026-10-07 [V]. Scraper, with the same caveats. |
| Other brokers' free APIs (Upstox, Fyers, Dhan, Shoonya, Flattrade) | Alternative real-time and history. Fyers has a documented **expired F&O data** API, covering MCX too (Greeks not for MCX). | [PV] Fyers docs (https://fyers.in/api-docs/v3/api/market-data/expired-fo-data/). Pricing not checked [U]. Fyers users reported an MCX 1-minute data gap for Apr–Jun 2026, later fixed [PV]. |
| Zerodha Kite Connect | Paid for data (₹500/month Connect plan; free "Personal" plan without market data) | [U], not rechecked in 2026 |
| Yahoo Finance (`yfinance`) | Index and stock EOD and some intraday; **no NSE options and no MCX** | Unofficial, delayed, and Yahoo's terms prohibit commercial use [U] |
| MCX website (bhavcopy) | Commodity EOD | Official; terms of use not checked [U] |

---

## 6. Constraints on the architecture (summary)

1. **Split the system** into:
   - (a) analysis and LLM, which can run anywhere and needs only read-only data;
   - (b) a small, deterministic **order executor** on a **static public IPv4** registered in SmartAPI. One primary IP per app; changes at most weekly.
2. **Compliance posture:**
   - Self-declare as a "tech-savvy" retail investor and sign the NSE/MCX-mandated undertaking (since 20 and 25 Nov 2026).
   - Human-approved orders are still API (algo) orders, tagged with a generic algo ID.
   - Stay far below **10 orders per second per exchange**. Angel One hard-caps order APIs at 10 OPS.
3. **Order types:** LIMIT and SL-LIMIT only. Algo market and IOC orders are prohibited or penalised.
4. **Session:** one TOTP login per day before 09:00. JWT lasts about 24–28 hours, so it covers the MCX session to 23:55. Sessions must be logged out before the next trading day. Re-login on 403.
5. **Data:**
   - Use WebSocket 2.0 for live data: at most 3 connections × 1,000 tokens; SnapQuote gives 5-level depth; 20-depth is NSE cash only.
   - REST quote at 10/s (50 symbols per request); candles at about 2–3/s, 180/min, 5,000/hr, with per-request day windows.
   - **No expired options history.** Start archiving option chains daily from day one, or buy data.
6. **SDK:** avoid the official SDK as-is (TLS verification disabled on WebSockets, hardcoded IP header, import-time network call; last updated May 2025). Prefer a small custom client or a reviewed OpenAlgo-style module.
7. **MCP:** there is no official Angel One MCP. If you use MCP, expose **read-only tools** to the LLM and route orders through a separate approval-gated executor. OpenAlgo's read-only mode and write-scope design is the most mature reference.
8. **Scope:** drop INR currency derivatives (RBI exposure rule). Index options in one-lot sizes cost about ₹57–70 per round trip at Angel One, so strategies need an edge comfortably above about ₹1 per unit (Nifty) to ₹3 per unit (Sensex).

---

## 7. Source list

Dates are publication or commit dates where known. All web items were seen through search-result extracts unless marked "read".

**Angel One / SmartAPI**

- Angel One, "What's Changing in Angel One's SmartAPI Access from April 1, 2026" (Mar 2026): https://www.angelone.in/news/market-updates/what-s-changing-in-angel-one-s-smartapi-access-from-april-1-2026
- Angel One, "NSE Limits Static IP Access in Retail Algo Trading, Sets Penalties for Brokers" (23 Nov 2026): https://www.angelone.in/news/market-updates/nse-limits-static-ip-access-in-retail-algo-trading-sets-penalties-for-brokers
- Angel One knowledge centre, "SEBI Algo Trading Rules": https://www.angelone.in/knowledge-center/online-share-trading/sebi-algo-trading-rules
- SmartAPI forum, "Important Updates to SmartAPI in Compliance with SEBI Guidelines" (2025–26): https://smartapi.angelone.in/smartapi/forum/post/18242 , /post/18243 , /post/18838 , /post/18847
- SmartAPI forum, "Changes in API Rate Limit": https://smartapi.angelone.in/smartapi/forum/post/16438 ; https://smartapi.angelbroking.com/topic/4387/changes-in-api-rate-limit
- SmartAPI forum, WebSocket limits: https://smartapi.angelone.in/smartapi/forum/post/15750 , /post/17621 , /post/17672
- SmartAPI forum, historical limits: https://smartapi.angelone.in/smartapi/forum/post/17309 , /post/11697 , /post/13783
- SmartAPI forum, session validity: https://smartapi.angelone.in/smartapi/forum/post/17327 , /post/14083
- SmartAPI release note, free historical data incl. MCX and CDS: https://smartapi.angelone.in/topic/4012/release-note-free-historical-data-access-for-indices-nse-nfo-bse-bfo-mcx-and-cds-with-smartapi/20
- SmartAPI forum, expired F&O: https://smartapi.angelone.in/topic/4133/get-fno-data-for-expired-instrument/2 , /post/18908
- SmartAPI forum, AB1004 and WebSocket issues: https://smartapi.angelone.in/smartapi/forum/post/18794 , /post/17267 , /post/19218
- Angel One brokerage page: https://www.angelone.in/angel-one-brokerage-charges ; pricing update Nov 2025: https://www.angelone.in/news/product-updates/pricing-update-nov-2025-b2c
- Chittorgarh Angel One API review (2026): https://www.chittorgarh.com/broker/angel-broking/api-for-algo-trading-review/14/
- Official SDK, read: https://github.com/angel-one/smartapi-python (last commit 2025-05-27); PyPI https://pypi.org/project/smartapi-python/ (1.5.5, 2025-02-07)

**MCP**

- https://github.com/pyalgobot/angelone-mcp (2026-08-29, read)
- https://github.com/ameernoufil/angel-one-mcp (2026-05-22, read); npm `angel-one-mcp` 1.0.10
- https://github.com/bhavesh0009/angel-one-mcp-server (2025-07-26, read)
- https://github.com/tamil3yashni-ship-it/angel-one-mcp-server (2026-06-13, read)
- https://github.com/marketcalls/openalgo (2026-12-04, read)
- https://github.com/zerodha/kite-mcp-server (2026-07-10, read); Zerodha Z-Connect Kite MCP launch (May 2025): https://zerodha.com/z-connect/?p=414246 ; Kite forum: https://kite.trade/forum/discussion/16391/

**SEBI and exchanges**

- SEBI circular 4 Feb 2025: https://www.sebi.gov.in/legal/circulars/feb-2025/safer-participation-of-retail-investors-in-algorithmic-trading_91614.html
- SEBI extension circular 30 Sep 2025: https://www.sebi.gov.in/legal/circulars/sep-2025/extension-of-timeline-for-implementation-of-sebi-circular-dated-february-04-2025-on-safer-participation-of-retail-investors-in-algorithmic-trading-_96979.html
- NSE/INVG/67858 (5 May 2025): https://nsearchives.nseindia.com/content/circulars/INVG67858.pdf
- NSE FAQ Retail Algo (3 Nov 2025): https://nsearchives.nseindia.com/web/sites/default/files/inline-files/FAQ_Retail_Algo_03112025_NSE.pdf
- NSE glide-path reminder INVG71469 (25 Nov 2025): https://nsearchives.nseindia.com/content/circulars/INVG71469.zip
- MCX advisory MCX/CTCL/581/2026 (15 Oct 2026): https://www.mcxindia.com/docs/default-source/circulars/english/2026/october/mcxctcl5812026-advisory-on-implementation-of-retail-algo-facility---copy.pdf
- TeamLease RegTech on MCX and NSE algo circulars: https://teamleaseregtech.com/updates/article/60402/ ; https://teamleaseregtech.com/updates/article/61642/ ; https://teamleaseregtech.com/updates/article/61507/
- BusinessWorld (Nov 2026): https://www.businessworld.in/article/nse-tightens-retail-algo-trading-rules-warns-brokers-of-penalties-for-static-ip-violations-634832
- MediaNama (Nov 2026): https://www.medianama.com/2026/11/223-nse-bse-algorithmic-trading-tech-savvy-traders-static-ip-address/
- IndiaIPO: https://www.indiaipo.in/news/detail/nse-tightens-retail-algo-trading-compliance-restricts-static-ip-access-to-self-coding-investors
- BSE kill-switch notice 20260427-20; BSE algo market order guideline 20260731-39 (bseindia.com, via tracker)
- SEBI OTR revision (4 Feb 2026) and NSE OTR (2 Apr 2026), via tracker
- NSE lot sizes FAOP70616 (3 Oct 2025): https://nsearchives.nseindia.com/content/circulars/FAOP70616.pdf
- BSE lot sizes notice 20260930-58 (30 Sep 2026): https://www.bseindia.com/downloads/UploadDocs/Notices/20260930-58/20260930-58.pdf ; Fyers notice: https://fyers.in/notice-board/revision-in-market-lot-sizes-for-stock-and-index-derivative-contracts-on-nse-and-bse
- NSE CAS / F&O close 15:40, FAOP74467 (29 May 2026): https://nsearchives.nseindia.com/content/circulars/FAOP74467.zip
- NSE intraday position limits SURV69971 (2 Sep 2025): https://nsearchives.nseindia.com/content/circulars/SURV69971.zip
- NSE transaction charges FA73061 (27 Feb 2026): https://nsearchives.nseindia.com/content/circulars/FA73061.pdf
- NSE STT circular FATAX73524 (31 Mar 2026): https://nsearchives.nseindia.com/content/circulars/FATAX73524.pdf ; Business Standard (1 Feb 2026): https://www.business-standard.com/markets/news/markets-fm-hikes-stt-on-fo-trades-surprise-move-126020100888_1.html
- NSE currency ETCD clarification CD73307 (16 Mar 2026): https://nsearchives.nseindia.com/content/circulars/CD73307.zip
- MCX trading hours (29 Sep 2026), Gold Ten (30 Oct 2026), NG Mini (23 Oct 2026), Dec 2026 launch calendar (30 Nov 2026): mcxindia.com circulars, via tracker
- SEBI Oct 2024 F&O measures: https://www.business-standard.com/amp/markets/news/sebi-announces-six-key-changes-to-curb-speculation-in-derivatives-trading-124100101316_1.html ; https://zerodha.com/z-connect/business-updates/sebis-new-rules-for-index-derivatives-heres-whats-changing
- Weekly expiry: https://www.business-standard.com/markets/capital-market-news/nse-retains-nifty-discontinues-other-three-weekly-options-contracts-124101100337_1.html ; https://www.business-standard.com/markets/news/nse-bids-adieu-to-thursday-expiry-as-dates-swap-come-into-effect-explained-125082800635_1.html ; https://www.5paisa.com/news/big-relief-for-fo-traders-sebi-not-considering-new-curbs-says-chief-tuhin-kanta-pandey
- SEBI F&O study (Aug 2026): https://www.sebi.gov.in/media-and-notifications/press-releases/aug-2026/sebi-studies-indicate-key-trends-in-retail-participation-trading-behaviour-and-profitability-in-the-equity-derivatives_103838.html ; Business Today (14 Nov 2026): https://www.businesstoday.in/personal-finance/story/87-7-of-fo-traders-lost-money-in-fy26-despite-sebi-curbs-why-retail-investors-keep-losing-567419-2026-11-14 ; FY25 study (Jul 2025): https://www.business-standard.com/markets/news/net-losses-of-traders-in-fo-widens-in-fy25-sebi-study-125070701221_1.html
- SEBI price data norms (8 May 2026): https://www.sebi.gov.in/legal/circulars/may-2026/norms-for-sharing-and-usage-of-price-data-for-educational-purposes_101293.html
- Circular tracker used for summaries (read): https://github.com/rhnvrm/stock-market-circulars (HEAD 2026-12-04)

**Data sources**

- https://github.com/jugaad-py/jugaad-data (2026-11-22); https://github.com/aeron7/nsepython (2026-10-08); Fyers expired F&O API: https://fyers.in/api-docs/v3/api/market-data/expired-fo-data/

---

## 8. Verified vs unverified summary

**Verified (primary source or solid secondary summary of a named primary document)**

- SmartAPI is free. The REST route list, WebSocket URLs, modes and exchange codes, and the 20-depth limit (NSE cash only, 50 tokens) come from the SDK source.
- SDK facts: PyPI 1.5.5 (Feb 2025), last repo commit 27 May 2025. TLS verification is disabled on WebSockets, the IP header is hardcoded, and there is an import-time call to ipify.
- No expired F&O history on SmartAPI. Free history covers MCX and CDS.
- SEBI framework timeline: 4 Feb 2025, then 1 Oct 2025 glide path, then full enforcement 1 Apr 2026.
- Angel One: static IP required for orders from 1 Apr 2026.
- 10 OPS per exchange per client threshold; all API orders are tagged as algo orders.
- NSE's 20 Nov 2026 restriction of static IP to tech-savvy self-coders, with an undertaking. MCX advisory of 15 Oct 2026.
- Lot sizes: Nifty 65, BankNifty 30, FinNifty 60, MidSelect 120, NN50 25, Sensex 20 rising to 25 from Jan 2027. Weekly expiries only on Nifty (Tuesday) and Sensex (Thursday).
- SEBI Oct 2024 measures and dates.
- STT 0.15% on option sales from 1 Apr 2026. NSE options exchange charge ₹3,553 per crore from 1 Mar 2026.
- SEBI FY26 study: 87.7% lose, ₹91,685 cr aggregate loss, about 92% of losses from options.
- MCX winter hours to 23:55. Gold Ten specification.
- RBI/NSE underlying-exposure requirement for INR currency derivatives.
- SEBI 30-day lag for sharing price data for education.
- Zerodha hosted Kite MCP excludes order tools (GTT exception per launch post).
- Community Angel One MCP repos, their last commits and tool lists.

**Partly verified (forum or conflicting sources)**

- Session validity of 24–28 hours, with refresh unreliable.
- Historical day windows (30/60/100/100/200/200/400/2000), and the per-call record caps (500, 2,000 or 8,000).
- Rate limits: candles 3/s, 180/min, 5,000/hr; quote 10/s; order book about 1/s; login 1/s.
- WebSocket limits of 3 connections and 1,000 tokens per connection.
- One primary IP per app, IP change at most weekly.
- MCX static-IP circular MCX/COMP/663/2026.
- Market and IOC order prohibition scope for F&O (clear for commodity; broker summaries broader).
- Angel One brokerage of ₹20 per order for F&O options.
- BSE options charge of 0.0325%.
- NSE F&O close at 15:40 (a later SEBI rework is reported).
- Weekly expiries to continue (Feb 2026 statement).

**Unverified or assumption**

- The NSE Nov 2026 circular number and the ₹5,000-per-client penalty amount.
- Whether Angel One personal apps now use OAuth; whether a secondary static IP is allowed; whether a client IP outside India is allowed; the exact undertaking process.
- Angel One API and market-data terms of use, and the redistribution clause.
- SEBI fee ₹10 per crore, stamp duty 0.003% / 0.002%, GST 18% (standard, not rechecked).
- CTT rates for 2026.
- All MCX contract units other than Gold Ten, all MCX margins, and all commodity and index price levels used in the examples.
- Angel One's intraday auto-square-off times.
- Kite Connect pricing.
- Cross-currency derivative rules.
