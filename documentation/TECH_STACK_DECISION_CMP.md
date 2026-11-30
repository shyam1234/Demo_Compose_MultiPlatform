# Tech Stack Decision Brief — Compose Multiplatform (CMP)

**Document type:** Technology selection / leadership decision brief  
**Audience:** Engineering leadership, architecture board, product & delivery owners  
**Date:** November 2026 (market-revalidated)  
**Recommendation:** **Adopt Compose Multiplatform (CMP) + Kotlin Multiplatform (KMP) as the default multiplatform stack** for upcoming client apps that must ship on Android (phone / tablet / TV), iOS, Web, and Desktop — with documented native boundaries (notably Apple TV UI).  
**Evidence base:** (1) This repository’s OTT POC, (2) **external market surveys / App Store telemetry / enterprise case studies** cited in §4.  
**Related engineering docs:** [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md) · [PLATFORM_SUPPORT.md](PLATFORM_SUPPORT.md) · [ARCHITECTURE_DECISIONS.md](ARCHITECTURE_DECISIONS.md)

---

## 1. Executive summary (decision ask)

| Item | Statement |
|------|-----------|
| **Decision requested** | Approve **CMP / KMP** as the **standard multiplatform application stack** for new greenfield and strategic multi-surface products (OTT, media, B2B shells, white-label apps). |
| **Primary alternatives considered** | Flutter, React Native / Expo, fully native (Kotlin + Swift), hybrid WebView wrappers |
| **Verdict** | **GO for our portfolio** — not because CMP has the largest installed base today, but because **market trajectory + Google/JetBrains production signals + our Android/Kotlin/TV surface mix** align better than Flutter or RN. |
| **Market honesty** | Flutter and React Native remain the **volume incumbents**. KMP/CMP is the **fastest-rising challenger** (2024→2025 adoption more than doubled in JetBrains ecosystem data) and is already used in production by major brands for shared logic — with **CMP iOS Stable (May 2025)** unlocking shared UI. |
| **Confidence** | **High** for Android + iOS + Desktop + Android TV + Web (`wasmJs` Beta); **Conditional** for Apple TV UI (SwiftUI + shared KMP). |
| **POC code share (measured)** | **~80% shared** (`commonMain`) · **~20% native/platform** (Android / iOS / Desktop / Web adapters & shells) — see §5.2 |
| **In-house validation** | OTT demo ran on phone, tablet, Smart TV, iPhone, and Web against live Play-CMS — see **§6** |
| **What we are *not* claiming** | That CMP already “owns” the market, has more jobs than RN, or that JetBrains ships official Compose UI for tvOS. |

**One-line board message:**  
> *Market leaders by volume are still Flutter and React Native; our OTT demo validates KMP + CMP for an Android/Kotlin-led, multi-surface portfolio — ~80% shared code, native players where needed, and real devices + Play-CMS — not a slide-ware choice.*

---

## 2. Decision context

### 2.1 Business drivers

- **Multi-surface delivery** is table stakes: phone, tablet, Smart TV / STB, web, desktop.
- **White-label / config-driven** products need one change surface, not five forks.
- **TCO** beats framework fashion: fewer parallel feature teams, one design system.
- **OTT / media** needs first-class native playback (Media3, AVPlayer, future DRM) — industry practice across *all* cross-platform stacks is “share UI/logic, keep hard native native” (also stated by Shopify for RN).

### 2.2 What “good” looks like for us

| Criterion | Weight | Success definition |
|-----------|--------|--------------------|
| Platform coverage | High | Android phone/tablet/TV, iOS, Web, Desktop from one product codebase |
| Shared UI + shared logic | High | Screens, CMS mapping, offline store shared |
| Native quality where it counts | High | Players, focus/TV UX, store compliance |
| Architecture & modularity | High | Feature `api`/`impl`, testable domain |
| Team leverage | Medium | Android/Kotlin upskill path (not a new language) |
| Ecosystem risk | Medium | Google + JetBrains production path; named enterprise adopters |
| Hiring / community | Medium | Growing; mitigated by Kotlin/Android talent — not equal to RN FE pool |

---

## 3. Options considered

| Option | Model | Typical win (market view) | Typical cost |
|--------|--------|---------------------------|--------------|
| **A. CMP + KMP (recommended)** | Shared Kotlin UI + domain; thin native shells | Best for **Kotlin/Android-led** orgs; flexible share depth (logic-only → full UI) | Smaller public community/job board than Flutter/RN; Web Beta; no official tvOS CMP UI |
| **B. Flutter** | Dart UI everywhere | **Largest release share** among cross-platform apps (Appfigures ~11% of 2024 releases); strong tooling & learner adoption | New language (Dart); separate from Android Kotlin career path |
| **C. React Native / Expo** | JS/TS UI + native modules | **Strongest enterprise FE/web talent portability**; Shopify/Zalando-scale proof | Bridge/native module cost for media/TV; TV/desktop less first-class |
| **D. Fully native** | Kotlin + Swift (+…) | Max fidelity | Highest long-term feature duplication cost |
| **E. WebView / PWA shell** | One web app in wrappers | Fastest demo | Weak TV/media/offline for premium OTT |

---

## 4. Market opinion validation (external)

> **How to read this section:** Popularity ≠ fitness. Market data shows **who leads by volume** vs **who is accelerating** and **who enterprises pick for which org shape**. Our GO is a **fit + trajectory** decision, revalidated against 2024–2026 public signals.

### 4.1 Consensus snapshot (2024–2026)

| Signal | What the market says | Implication for us |
|--------|----------------------|--------------------|
| **Installed / release volume** | Flutter leads app-release share (~**11%** of apps released in 2024); React Native ~**7%** (Appfigures, via Pragmatic Engineer). | Flutter/RN win “most apps shipped.” We are **not** choosing by release count. |
| **Developer survey (last clean SO head-to-head)** | Stack Overflow **2024**: Flutter **9.4%**, React Native **8.4%** of respondents. **2025 SO dropped** the comparable cross-platform category — do not invent 2025 SO rankings. | RN ≈ Flutter in professional awareness; neither “killed” the other. |
| **Older Statista cross-platform chart** | Flutter **46%** / RN **35%** among cross-platform respondents — data year **2023**, often mis-cited as current. | Treat as **historical**, not 2026 market share. |
| **KMP growth** | JetBrains Developer Ecosystem: KMP among cross-platform developers **7% (2024) → 18% (2025)** — more than doubled in one year. *State of Kotlin 2026* also cites App Store top-10k presence nearly tripling early-2024 → mid-2026 (~&lt;1% → ~**3%**), growing faster than Flutter/RN from a smaller base. | **Challenger with mainstreaming momentum** — leadership risk of “too early” is lower than in 2023. |
| **CMP maturity** | **Compose Multiplatform for iOS → Stable** with CMP **1.8.0 (May 2025)**; Web in **Beta**. JetBrains: ~**80%** of KMP Survey 2025 users use CMP; **&gt;96%** of CMP-on-iOS teams report no major performance concerns. | Shared UI is no longer “experimental” on iOS — aligns with our POC. |
| **Google position** | Google I/O **2024**: Android **officially supports KMP for sharing business logic**; Google Workspace / Docs use KMP at scale. Google docs now also note CMP for sharing UI. | Vendor-backed path on the Android side of our stack (reduces “bet on JetBrains alone” risk). |
| **Enterprise KMP adopters** | Production names include **McDonald’s, Duolingo, Booking.com, Cash App, Philips, Sony, Forbes, Google Docs**, plus agencies (Touchlab, IceRock, Mirego). Many share **logic first**; CMP UI sharing is the newer complete path. | Peer proof for enterprise governance; matches incremental adoption model. |
| **Enterprise RN adopters** | **Shopify** (5 years RN, full migration, &gt;99.9% crash-free, still stresses **native where needed**). **Zalando** (2025) migrating large native apps to RN for speed + web alignment. | RN remains the right default for **React/web-centric** enterprises — not a counter-argument when we are Kotlin/Android-centric. |
| **Jobs / hiring market** | Academic/market analyses still show **more RN job demand** than Flutter in many regions; KMP/CMP hiring is smaller but rides the large **Kotlin/Android** pool. | Hiring risk is real but **mitigated** if we hire Android Compose engineers and upskill to CMP. |
| **Independent engineering commentary** | Pragmatic Engineer: Flutter & RN are leaders; **KMP has clear growth potential**, especially with Android/Kotlin developers. Industry 2026 write-ups frame a **three-way decision**: Flutter/RN share UI by default; KMP shares logic by default and **optionally** UI via CMP. | Our choice of **logic + UI via CMP** is the deliberate “full share” KMP path — justified by greenfield + white-label + TV/web surfaces. |

### 4.2 What market opinion does *not* say

- It does **not** say “CMP replaced Flutter.” Volume leadership is still Flutter/RN.  
- It does **not** say “always pick RN.” Shopify/Zalando chose RN for **talent portability with web** — a different org DNA than ours.  
- It does **not** say “KMP is only for shared logic forever.” CMP iOS Stable (2025) is the market’s green light for **shared UI** on mobile.  
- It does **not** eliminate **tvOS / Web Beta** caveats — those remain honest disclosure items (see §5.9).

### 4.3 Decision rule used by mature orgs (industry pattern)

| If the organization is… | Market-typical default |
|-------------------------|------------------------|
| **React / web-heavy**, needs mobile parity fast | React Native (Shopify, Zalando pattern) |
| **Greenfield UI-first**, wants pixel-consistent UI, large plugin ecosystem | Flutter |
| **Android/Kotlin-led**, wants native interop, optional UI share, incremental adoption | **KMP ± CMP** (Google + JetBrains + McD/Duolingo/Cash App pattern) |
| **Max platform fidelity / deep OS features only** | Fully native |

**Our org shape matches row 3** — therefore market opinion **supports** CMP/KMP as the rational default, even while rows 1–2 remain globally popular.

---

## 5. Comparative analysis (by category)

### 5.1 Strategic fit for our product surfaces

| Surface | CMP / KMP | Flutter | React Native | Fully native |
|---------|-----------|---------|--------------|--------------|
| Android phone / tablet | **Compose lineage** — first-class | Excellent | Excellent | Excellent |
| Android TV / Leanback | **Proven in this POC** | Possible; less “default” in Flutter portfolios | Possible; TV uncommon in RN flagship stories | Excellent |
| iPhone / iPad | **Stable CMP UI** (JetBrains May 2025 + our device POC) | Excellent | Excellent | Excellent |
| Web | **CMP `wasmJs` Beta** (our Pages deploy) | Flutter Web | Often separate React web | Separate |
| Desktop | **CMP Desktop JVM** | Flutter Desktop | Limited / non-core | Separate |
| Apple TV | **KMP logic + SwiftUI** (honest) | Community / limited | Rare | Native |

**Leadership takeaway:** Market volume leaders optimize for **mobile (± web talent)**. Our portfolio includes **Android TV + white-label + Kotlin continuity** — where CMP’s relative advantage is largest.

---

### 5.2 Code sharing model (UI + business logic)

| Dimension | CMP / KMP | Flutter | React Native |
|-----------|-----------|---------|--------------|
| UI language | Kotlin (Compose) | Dart | JS/TS |
| Domain / networking / DB | Same Kotlin modules | Dart (+ plugins) | JS + native modules |
| Android org alignment | **Same language as Android teams** | New language | New runtime + bridges |
| Share depth (market pattern) | **Flexible:** logic-only → full UI (Google emphasizes logic; JetBrains now ships stable shared UI) | UI-first share | UI-first share |

#### Measured share in this POC (LOC)

Line counts from the repo (`.kt` / `.swift` / web app sources; **excluding** Gradle build scripts and `build/` outputs). Snapshot date: **Nov 2026**.

| Category | What is included | Lines (approx.) | **% of product code** |
|----------|------------------|-----------------|------------------------|
| **Shared** | All `commonMain` (domain, data, database, design system, feature UI, `apps/shared`, etc.) | **~7,800** | **~80%** |
| **Native / platform** | `androidMain` + `platform/android`, iOS/`platform/ios` + Swift shell, `desktopMain`, `wasmJsMain` / `apps/webApp`, player bridges | **~2,000** | **~20%** |
| **Total (product)** | Shared + native/platform | **~9,800** | **100%** |

| Optional view | Shared | Native |
|---------------|--------|--------|
| Including `commonTest` as shared | **~83%** | **~17%** |

**Native/platform split (of the ~20%):** Web adapters ~9% of product LOC · Android ~5% · iOS ~4% · Desktop ~2% (tvOS shell not present yet in this POC).

**How to read this for leadership**

- **~80% / ~20%** is the right headline for *this* demo: shared Compose UI + Kotlin domain dominate; native is concentrated in **players, drivers, and thin app shells**.
- Industry pattern (Cash App / Google KMP guidance): many enterprises start closer to **“shared logic, native UI”** (~50–70% shared). Our greenfield CMP UI path is **higher share by design**.
- **Production outlook:** adding DRM, push, Keystore/Keychain, and a **SwiftUI tvOS** UI will grow the native slice — expect roughly **~65–75% shared / ~25–35% native** if Apple TV UI is in scope, while **business rules and most screens stay shared**.
- Percentages are **LOC proxies**, not effort or risk. A small native % can still hold DRM/certification critical path (see §9).

**Commercial point:** Extra languages (Dart / JS bridge) = second career path and CI story. Market case studies (Cash App, Philips) repeatedly praise **“shared business, native UI when needed”** — CMP lets us go further on greenfield without abandoning that escape hatch.

---

### 5.3 UI technology & design-system leverage

| Topic | CMP advantage | Market caveat |
|-------|---------------|---------------|
| Design system | One Compose system across phone/tablet/TV adaptations/web/desktop | Flutter’s Impeller/Skia consistency is still praised for pixel parity |
| Android look & feel | Rides **Jetpack Compose** (Google’s Android UI direction) | CMP iOS is stable but younger than Flutter/RN iOS ecosystems |
| Declarative UI | Same mental model as Android Compose | Web/`wasmJs` still **Beta** — match early-adopter posture |

---

### 5.4 Native interop for media & platform APIs (OTT-critical)

Industry consensus (including Shopify’s RN retrospective): **100% cross-platform UI is an anti-goal** for hardware-heavy / background / cutting-edge features.

| Approach | Native path | OTT risk |
|----------|-------------|----------|
| **CMP** | `expect`/`actual`, `AndroidView`, `UIKitView`, `PlayerEngine` | **Low** for our architecture (POC implemented) |
| **Flutter** | Channels / FFI / plugins | Medium — plugins mature; DRM/TV often custom |
| **React Native** | Native modules / New Architecture | Medium — works at Shopify scale with native expertise on staff |

---

### 5.5 Architecture, modularity, enterprise delivery

This POC mirrors patterns enterprises already use with KMP (incremental modules, shared domain):

- Feature **`api` / `impl`**
- Shared domain / data / SQLDelight / DI
- Config-driven white-label + strict CMS `devicetype` scoping

Market parallel: Duolingo/McDonald’s expanded KMP after a successful slice — same governance story we can tell leadership.

---

### 5.6 Performance, binary size, runtime

POC metrics remain in [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md). Market note: JetBrains reports **&gt;96%** of CMP-on-iOS teams without major performance concerns; Shopify shows RN can also be fast. **Do not win the board meeting on FPS claims alone** — win on **fit, TCO, and vendor trajectory**.

---

### 5.7 Talent, hiring, and organizational risk (market-calibrated)

| Factor | CMP / KMP | Flutter | React Native |
|--------|-----------|---------|--------------|
| Public community / plugins | Growing; smaller than Flutter/RN | Largest mobile XP community signal | Largest FE overlap + strong jobs |
| Survey momentum | **Fastest growth** 2024→2025 (JB) | Stable incumbent | Stable incumbent + enterprise logos |
| Upskill path | Android Compose → CMP (**small step**) | Learn Dart | Learn RN + native modules |
| Vendor trajectory | JetBrains CMP + **Google KMP support** | Google Flutter | Meta RN + community |

**Objection handling (use with leadership):**  
“Flutter has more Stack Overflow answers / RN has more jobs.”  
→ True as **volume** metrics. Irrelevant if we staff from **Kotlin/Android** and need **TV + shared Kotlin domain**. Market itself segments by org DNA (§4.3).

---

### 5.8 TCO (3-year, multi-surface)

| Cost driver | Fully native | Flutter / RN | **CMP / KMP** |
|-------------|--------------|--------------|---------------|
| Feature implementation | ~N UI + N logic | ~1 UI + plugins | **~1 UI + 1 Kotlin logic** |
| Design system | N | 1 | **1 (Compose)** |
| Media / DRM / TV | Native teams | Plugin + spikes | **Adapters behind one API** |
| Hiring | Android + iOS parallel | Dart or JS specialists | **Kotlin/Android-centric** |

---

### 5.9 Risk register (market-aligned)

| Risk | Severity | Market / mitigation |
|------|----------|---------------------|
| Flutter/RN still lead **volume** | Medium (perception) | Position CMP as **fit + growth**, cite KMP 7%→18% and CMP iOS Stable — not “we are #1 globally.” |
| RN preferred by web-centric enterprises | Medium (wrong default risk) | Exception process if a product team is React-first (Shopify/Zalando pattern). |
| Google emphasizes **logic share** more than UI share | Low–Medium | We adopt CMP for greenfield UI share **after** CMP iOS Stable; keep native UI escape hatch. |
| No official **tvOS** CMP UI | Medium | SwiftUI + shared KMP (same honesty JetBrains docs imply by omission). |
| Web `wasmJs` **Beta** | Medium | Controlled rollout; browser matrix; CDN. |
| Smaller CMP job market | Medium | Hire Android Compose; train CMP; use JetBrains/Google docs + this playbook. |

---

## 6. OTT demo experience — validating the stack decision

This section is the **in-house proof**, not market theory. It answers: *After building and running a real multi-surface OTT shell on CMP/KMP, does the recommendation still hold?*

**Short answer: Yes — with the same boundaries we already documented (native players, no CMP tvOS UI, Web Beta discipline).**

### 6.1 What we actually built and ran

| Surface | Demo experience | Validates |
|---------|-----------------|-----------|
| **Samsung phone** (`SM-A076B`) | Shared CMP home, search, details, watchlist; blank system splash → config **video splash**; brand WebP logo; CMS `androidmobile` | Phone CMP UI + white-label config without a Dart/JS stack |
| **Samsung tablet** (`SM_P613`) | Same app shell; adaptive layout; CMS `androidtablet` | One APK, form-factor catalog — not a second codebase |
| **Smart TV** (`192.168.1.24`) | `androidTvApp` + Leanback; top menu / focus; CMS `androidtv` / `atv_ott`; `armeabi-v7a` install | Android TV is first-class in CMP — a weak spot for many RN portfolios |
| **iPhone 13** | Xcode-hosted CMP (`ComposeUIViewController`); AVPlayer via `UIKitView`; SQLDelight on device; CMS `iosmobile` | Shared UI + native player boundary works on Apple hardware |
| **Web (`wasmJs`)** | GitHub Pages deploy; relative Compose resources; **muted** splash autoplay; `localStorage` offline mirror; CMS `web` | One shared UI tree can reach browser (Beta) without a separate React app |
| **Desktop JVM** | Shared screens compile; image/player stubs remain | Core share works; polish is incremental, not architectural |

Live backend: **Play-CMS** (`login` / `menu` / `layouts` / `rails`) with shared Ktor + `401` refresh across Android, iOS, and Web.

### 6.2 What worked (supports choosing CMP)

| Experience from the demo | Why it validates CMP/KMP |
|--------------------------|---------------------------|
| **One Compose UI** drove phone, tablet, TV mode, iOS, and Web | “Write features once” is real for OTT chrome (shelves, menus, splash, logo) — not only shared ViewModels |
| **~80% shared / ~20% native LOC** (§5.2) | Code-share claim is measured, not aspirational |
| **Config-driven splash + logo** (`teplay` video MP4, responsive WebP) | White-label without forking apps per customer or per platform |
| **Strict CMS `devicetype`** (`androidmobile` / `androidtablet` / `androidtv` / `iosmobile` / `web`, same-family aliases only) | Shared networking layer still enforces platform-correct catalogs — no phone↔TV bleed |
| **Network-first + SQLDelight / `localStorage` offline fallback** | Same domain/data modules on every target; offline verified with real rails/assets on device |
| **`PlayerEngine` + Media3 / AVPlayer / `hls.js`** | Premium media stays native behind one contract — matches industry “native where it matters” |
| **Thematic rail `FillWidth`**, discovery-dock, focus tokens | TV/10-foot UX achievable inside shared Compose with thin TV adaptations — not a separate Flutter/RN TV rewrite |
| **Feature `api`/`impl` + ADRs** | Enterprise modularity we can staff and extract — stack choice includes architecture, not only UI kit |
| **Unit tests on shared JVM** | Domain/data confidence without running every device for every change |

### 6.3 What hurt (does *not* overturn CMP — it confirms the risk register)

| Friction we hit in the demo | Lesson for leadership |
|----------------------------|------------------------|
| **Web splash 404 / autoplay** on GitHub project Pages | Web is usable but **Beta-operational**: relative resource mapping + muted autoplay required. Budget browser QA — don’t treat Wasm like Android. |
| **iOS signing, Xcode, `-lsqlite3`, device busy** | Same as any iOS product; CMP does not remove Apple toolchain cost. Plan Apple Silicon CI. |
| **TV ABI (`armeabi-v7a`) / multi-device adb** | Android fragmentation is real; CMP shares UI/logic but **install matrices remain**. |
| **Desktop Coil/player stubs** | Partial surfaces need explicit backlog — don’t claim 100% parity until wired. |
| **Skiko / Coil version alignment warning on iOS** | Dependency hygiene matters in KMP; manageable, not a framework blocker. |
| **No CMP tvOS UI** | Demo architecture already routes Apple TV to **SwiftUI + shared KMP** — validates honesty over oversell. |
| **DRM / PiP / release jank not done** | POC = feasibility. Production media depth is §9 schedule, not a reason to switch to Flutter/RN (those need the same native work). |

### 6.4 Would Flutter or React Native have been faster *for this demo*?

| Question | Demo-based answer |
|----------|-------------------|
| Faster shared OTT shelves + CMS mapping for an Android/Kotlin team? | **Unlikely.** We reused Jetpack Compose skills and Kotlin end-to-end; Flutter would add Dart, RN would add bridge + native modules for Media3/AVPlayer/SQL patterns we already share. |
| Easier Android TV focus + Leanback-shaped UX? | **CMP was the better fit in practice** — same Compose tree with `isTv`, focus rings, TV app shell. |
| Easier public Web hiring / ecosystem? | **RN/React would win community volume**; we still shipped Web on CMP and learned the Beta costs explicitly. |
| Avoid native players? | **No stack avoids them** for credible OTT. Demo proved the CMP interop path (`AndroidView` / `UIKitView` / `hls.js`). |

### 6.5 Validation verdict (from demo → decision)

| Decision claim | Demo outcome | Status |
|----------------|--------------|--------|
| CMP is viable as **default multiplatform UI** for our surfaces | Phone, tablet, Android TV, iPhone, Web running shared UI | **Validated** |
| KMP shared **domain/data/DB** is production-shaped | Live CMS + offline mirror + tests | **Validated** |
| Keep **native** for players / hard platform APIs | Media3, AVPlayer, web video bridge working | **Validated** |
| Document **tvOS outside CMP UI** | Architecture + platform matrix already enforce SwiftUI | **Validated** |
| Treat **Web** as early-adopter | Pages deploy succeeded after path/autoplay fixes | **Validated (with gates)** |
| Expect **~80/20** share in greenfield CMP OTT | Measured LOC in this repo | **Validated** |
| Overall **GO for upcoming projects** | Feasibility doc + multi-device runs + white-label/config work | **Confirmed** |

**Board line:** *We did not only research CMP — we shipped an OTT demo across the surfaces we sell. The stack decision survives contact with CMS, players, TV, iOS, and Web.*

Full metrics: [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md) · device notes: [TESTING_GUIDE.md](TESTING_GUIDE.md) · boundaries: [PLATFORM_SUPPORT.md](PLATFORM_SUPPORT.md).

---

## 7. Why CMP wins for *our* upcoming projects

Steering-committee bullets (market + **demo-validated**):

1. **Org-DNA match** — Market defaults Kotlin/Android orgs to KMP/CMP; FE orgs to RN; UI-greenfield-at-scale often to Flutter. We match KMP/CMP.  
2. **Vendor backing** — Google supports KMP for shared logic (I/O 2024); JetBrains made CMP iOS **Stable** (2025).  
3. **Trajectory** — KMP adoption more than doubled in one survey year; App Store top-app presence rising faster from a small base.  
4. **Enterprise peers** — McDonald’s, Duolingo, Booking.com, Cash App, Philips, Sony, Google Docs validate production KMP.  
5. **One language** — Avoid Dart/JS second stack tax on Android-heavy delivery.  
6. **OTT native boundary** — Demo used Media3 / AVPlayer / `hls.js` behind one `PlayerEngine`.  
7. **POC proof** — §6 multi-device + Play-CMS + ~80% shared code.  
8. **Honest matrix** — Web Beta and tvOS SwiftUI confirmed by friction we actually hit — not theoretical.

---

## 8. Decision matrix (scored for *our* portfolio)

Scores: **5** = excellent fit for **our** constraints, **1** = poor.  
*Not* a global popularity contest — community/hiring rows still award Flutter/RN their market strength.

| Criterion | Weight | CMP | Flutter | React Native | Fully native |
|-----------|--------|-----|---------|--------------|--------------|
| Platform coverage (incl. Android TV + Web) | 5 | **5** | 4 | 3 | 5 |
| Shared UI + logic depth | 5 | **5** | 4 | 3 | 1 |
| Native media / TV quality path | 5 | **5** | 3 | 3 | 5 |
| Architecture / modularity | 4 | **5** | 4 | 3 | 4 |
| Org / Kotlin-Android leverage | 4 | **5** | 2 | 2 | 4 |
| Ecosystem & community (market volume) | 3 | 3 | **5** | **5** | 4 |
| Hiring speed (general market) | 3 | 3 | 4 | **5** | 3 |
| **Vendor / market trajectory (2024–2026)** | 3 | **5** | 4 | 4 | 3 |
| **Weighted total (max 160)** | | **148** | **124** | **115** | **126** |

**Interpretation:** Flutter/RN still win **community and hiring breadth**. CMP wins **portfolio fit + Kotlin leverage + current vendor trajectory**. That is the correct board framing.

---

## 9. Delivery estimate (complex code, bug fixing, performance)

Planning ranges for moving **this POC → production-grade multi-surface OTT**. Assumptions: **2–3 engineers** already familiar with the repo; work includes Android phone/tablet/TV, iOS, and Web; estimates are **calendar weeks**, not pure ideal person-weeks.

### 9.1 By workstream

| Workstream | Scope (from known POC gaps) | Estimate |
|------------|-----------------------------|----------|
| **Complex feature / code completion** | DRM (Widevine/FairPlay), PiP, auth/secure storage, push/deeplinks, Desktop Coil/player polish, release CI (Apple Silicon), white-label hardening; optional **tvOS SwiftUI** shell on shared KMP | **10–16 weeks** |
| **Bug fixing / stabilization** | Device-matrix bugs (phone/tab/TV/iOS/web), D-pad/focus TV QA, CMS edge cases, offline/migration issues, store compliance | **4–6 weeks** (overlaps late feature work; typically **~30–40%** of calendar time) |
| **Performance** | Release R8/size, cold start, scroll jank (60/120 Hz), memory, iOS Instruments, Wasm load budget, image/cache tuning | **3–5 weeks** dedicated (+ continuous profiling afterward) |

### 9.2 Phased calendar

| Phase | Duration | Outcome |
|-------|----------|---------|
| **P0 — Hardening** | **3–4 weeks** | Release builds, crash/ANR triage, basic perf baselines, TV focus QA |
| **P1 — Product-complete (no DRM)** | **6–8 weeks** | Auth/session, offline polish, Desktop/Web gates, CI, major bug burndown |
| **P2 — Premium media** | **4–6 weeks** | DRM + PiP + player edge cases on Android / iOS / TV |
| **P3 — Apple TV (if required)** | **6–10 weeks** | SwiftUI tvOS UI on shared KMP (largest add-on) |

| Target scope | Rough end-to-end |
|--------------|------------------|
| Android + iOS + Android TV + Web (**no** Apple TV) | **~3–4 months** |
| Above **plus** Apple TV + DRM | **~5–6 months** |

### 9.3 How to brief leadership

- The POC proved **architecture and multi-surface feasibility**; remaining effort is **depth** (media, QA matrix, performance) — not a stack rewrite.
- Bug fixing and performance are **not a final week**; budget them **from P0 in parallel** with feature work.
- Largest schedule risks: **DRM certification**, **tvOS**, and **device fragmentation** — not CMP language/UI fundamentals.
- Same order of magnitude would apply on Flutter/RN for DRM/TV/native depth; CMP does not uniquely inflate this timeline for our stack choice.

Detailed measured gaps: [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md) · [PLATFORM_SUPPORT.md](PLATFORM_SUPPORT.md).

---

## 10. Recommendation & approval ask

### 10.1 Recommended policy

1. **Default stack:** Kotlin Multiplatform + Compose Multiplatform.  
2. **tvOS:** SwiftUI UI + shared KMP modules.  
3. **Native rule:** Media, DRM, push, secure storage behind platform adapters.  
4. **Exceptions:** Architecture board must approve Flutter/RN greenfield — expected mainly when a product org is **React/web-first** (market-typical RN path).  
5. **Reference architecture:** This POC + linked docs.  
6. **Delivery plan:** Fund P0–P2 (and P3 if Apple TV is in scope) per §9.  
7. **Treat §6 demo experience as decision evidence** — not only market surveys.

### 10.2 Approval checklist

- [ ] Approve CMP/KMP as **standard multiplatform stack**  
- [ ] Acknowledge market reality: Flutter/RN lead volume; we choose **fit + trajectory**  
- [ ] Accept **demo validation** in §6 (multi-device OTT shell + Play-CMS)  
- [ ] Accept **tvOS SwiftUI** + **Web Beta** gates  
- [ ] Fund Apple Silicon CI + Xcode signing  
- [ ] Mandate design system + feature modules per dependency rules  
- [ ] Require platform support matrix in every charter  
- [ ] Approve delivery envelope in §9 (**~3–4 months** core; **~5–6 months** with Apple TV + DRM)  
- [ ] Schedule release hardening (R8/size, jank, DRM)

### 10.3 Suggested decision record

> **Decision:** Compose Multiplatform + Kotlin Multiplatform is approved as the primary multiplatform client technology, revalidated against 2024–2026 market data **and** our OTT demo experience (§6: phone, tablet, Smart TV, iPhone, Web, ~80% shared code, native players, Play-CMS). Delivery follows the §9 envelope unless scope is cut.  
> **Date:** ________  
> **Approved by:** ________ (Engineering) / ________ (Product)  
> **Exceptions:** Architecture board for non-CMP greenfield (e.g., React-first teams).

---

## 11. Appendix A — POC evidence map

| Claim | Where verified |
|-------|----------------|
| Shared UI on Android phone / tablet / TV | Physical Samsung devices + Smart TV |
| Shared UI on iPhone | Physical iPhone 13 + Xcode |
| Web shell | `apps/webApp` / GitHub Pages |
| Live CMS + auth refresh | `:core:data` + Play-CMS |
| Offline SQLite | SQLDelight on device containers |
| **~80% shared / ~20% native LOC** | Repo line count of `commonMain` vs platform/shell sources (§5.2) |
| **Stack decision validated by demo** | §6 experience (what worked / what hurt / Flutter-RN counterfactual) |
| Feasibility metrics | [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md) |

---

## 12. Appendix B — Market sources (for diligence)

| Source | What we used |
|--------|----------------|
| [JetBrains — State of Kotlin 2026](https://kotlinlang.org/assets/state-of-kotlin-2026.pdf) | KMP 7%→18%; App Store top-10k growth; production posture |
| [JetBrains — CMP 1.8.0 / iOS Stable (May 2025)](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/) | Shared UI production-ready; performance survey note |
| [Google Android Blog — KMP support (I/O 2024)](https://android-developers.googleblog.com/2024/05/android-support-for-kotlin-multiplatform-to-share-business-logic-across-mobile-web-server-desktop.html) | Official Android support for shared business logic; Workspace/Docs |
| [Android Developers — Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform) | KMP stable; CMP called out for UI sharing |
| [Kotlin — production case studies](https://kotlinlang.org/docs/multiplatform/use-cases-examples.html) | McDonald’s, Duolingo, Cash App, Philips, Sony, Booking.com, etc. |
| [Pragmatic Engineer — Cross-platform mobile](https://newsletter.pragmaticengineer.com/p/cross-platform-mobile-development) | Flutter/RN leadership; Appfigures release share; KMP growth potential |
| [Shopify Engineering — Five years of RN (2025)](https://shopify.engineering/five-years-of-react-native-at-shopify) | RN enterprise success **and** “native where needed” |
| [Zalando Engineering — RN migration (2025)](https://engineering.zalando.com/posts/2025/10/accelerating-mobile-app-development-at-zalando-with-rendering-engine-and-react-native.html) | RN chosen for progressive adoption + web alignment |
| [Stack Overflow Developer Survey 2024](https://survey.stackoverflow.co/2024/) | Last clean Flutter vs RN usage comparison (9.4% vs 8.4%) |
| [Stack Overflow 2025 Technology](https://survey.stackoverflow.co/2025/technology) | Cross-platform category not comparably listed — avoid false 2025 SO rankings |

---

*This brief is for technology selection and governance. Implementation detail remains in the linked engineering docs. Market figures are cited with year and source; prefer primary links above when presenting to leadership.*
