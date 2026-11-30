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
| **What we are *not* claiming** | That CMP already “owns” the market, has more jobs than RN, or that JetBrains ships official Compose UI for tvOS. |

**One-line board message:**  
> *Market leaders by volume are still Flutter and React Native; the strategic bet for an Android/Kotlin-led, multi-surface (incl. TV) portfolio is KMP + CMP — now production-stable for shared UI on iOS, endorsed by Google for shared logic, and proven in our own multi-device POC.*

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

## 6. Why CMP wins for *our* upcoming projects

Steering-committee bullets (each tied to market + POC):

1. **Org-DNA match** — Market defaults Kotlin/Android orgs to KMP/CMP; FE orgs to RN; UI-greenfield-at-scale often to Flutter. We match KMP/CMP.  
2. **Vendor backing** — Google supports KMP for shared logic (I/O 2024); JetBrains made CMP iOS **Stable** (2025).  
3. **Trajectory** — KMP adoption more than doubled in one survey year; App Store top-app presence rising faster from a small base.  
4. **Enterprise peers** — McDonald’s, Duolingo, Booking.com, Cash App, Philips, Sony, Google Docs validate production KMP.  
5. **One language** — Avoid Dart/JS second stack tax on Android-heavy delivery.  
6. **OTT native boundary** — Aligns with industry “native where it matters” (players, DRM, TV focus).  
7. **POC proof** — Phone, tablet, Smart TV, iPhone, Web, Desktop against live Play-CMS.  
8. **Honest matrix** — We disclose tvOS/Web Beta instead of overselling — stronger governance posture.

---

## 7. Decision matrix (scored for *our* portfolio)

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

## 8. Recommendation & approval ask

### 8.1 Recommended policy

1. **Default stack:** Kotlin Multiplatform + Compose Multiplatform.  
2. **tvOS:** SwiftUI UI + shared KMP modules.  
3. **Native rule:** Media, DRM, push, secure storage behind platform adapters.  
4. **Exceptions:** Architecture board must approve Flutter/RN greenfield — expected mainly when a product org is **React/web-first** (market-typical RN path).  
5. **Reference architecture:** This POC + linked docs.

### 8.2 Approval checklist

- [ ] Approve CMP/KMP as **standard multiplatform stack**  
- [ ] Acknowledge market reality: Flutter/RN lead volume; we choose **fit + trajectory**  
- [ ] Accept **tvOS SwiftUI** + **Web Beta** gates  
- [ ] Fund Apple Silicon CI + Xcode signing  
- [ ] Mandate design system + feature modules per dependency rules  
- [ ] Require platform support matrix in every charter  
- [ ] Schedule release hardening (R8/size, jank, DRM)

### 8.3 Suggested decision record

> **Decision:** Compose Multiplatform + Kotlin Multiplatform is approved as the primary multiplatform client technology, revalidated against 2024–2026 market data (KMP adoption growth, CMP iOS Stable, Google KMP support, enterprise case studies) and our multi-device POC.  
> **Date:** ________  
> **Approved by:** ________ (Engineering) / ________ (Product)  
> **Exceptions:** Architecture board for non-CMP greenfield (e.g., React-first teams).

---

## 9. Appendix A — POC evidence map

| Claim | Where verified |
|-------|----------------|
| Shared UI on Android phone / tablet / TV | Physical Samsung devices + Smart TV |
| Shared UI on iPhone | Physical iPhone 13 + Xcode |
| Web shell | `apps/webApp` / GitHub Pages |
| Live CMS + auth refresh | `:core:data` + Play-CMS |
| Offline SQLite | SQLDelight on device containers |
| Feasibility metrics | [FEASIBILITY_CHECK.md](FEASIBILITY_CHECK.md) |

---

## 10. Appendix B — Market sources (for diligence)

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
