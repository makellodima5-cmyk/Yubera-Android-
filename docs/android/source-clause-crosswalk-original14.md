# Source-clause crosswalk — original 14 specifications

Source basis: the exact 14 TXT documents in `Архив 2.zip`, verified byte-identical to their copies in `Архив.zip`. The tables below map the source sections to Android implementation and identify evidence limits. They are **section-level** crosswalks; the 1,097-row compliance matrix remains the consolidated checklist and is not a complete atomic decomposition of every sentence/acceptance criterion. Visual reference screenshots were not included in the TXT archives.

## 1. Personal Profile — `YUBERA_Android_Profile_TZ.txt` (521 lines)

| Source sections/lines | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1, 2, 11–45 | Profile purpose, graphite theme, safe areas, scrolling, common bottom nav; no admin features | `ProfileScreen.kt`, shared `YuberaTheme`, `AppNavHost`, profile route | PASS | Device/reference acceptance |
| 3, 49–75 | Shared header/logo, notification entry, “Профиль” title | Shared logo and notification route | PASS | Visual exactness |
| 4, 76–145 | Avatar, frame, name/Plus, username, description sheet, pencil edit | `ProfileScreen.kt`, `ProfileEditScreen.kt`, shared frame resource mapping | PARTIAL | Exact screenshot; Plus status/data parity and description sheet visual/device proof |
| 5, 147–189 | Level/support combined block, official names, XP progress, no financial details | Community profile data, XP/support state, progress UI | PARTIAL | Verify all edge states/max-level and exact official names against live source; visual proof |
| 6, 194–238 | Collections/titles/likes counters with correct aggregation | `ProfileCounterPolicy.kt`, `SettingsViewModel`, community API response | PASS | Live API integration and physical proof |
| 7, 240–299 | My Collections carousel, cover/title/privacy/likes, detail route | `ProfileScreen.kt`, `ProfileCollectionCoverPolicy.kt`, `ProfileCollectionPoster.kt`, personal collection detail route | PASS | Screenshot proportion comparison. Shared deterministic daily UTC selection is used across Profile, All Collections and Public Profile; this meets the Profile acceptance ceiling (no more often than hourly) while reconciling the All Collections daily requirement with the Profile descriptive hourly wording. |
| 8, 300–318 | Friends section compact block and route | Profile friends entry and `FriendsScreen.kt` | PASS | Visual proof |
| 9–10, 319–356 | Legal and About entry blocks/routes | Profile legal/about entries and `AboutScreen.kt` | PASS | Visual proof |
| 11, 357–378 | Common bottom navigation, profile selected, reselect reset | `AppNavHost.kt`, common bottom bar | PASS | Runtime/reselect and scroll-state proof |
| 12–13, 379–445 | Current data, refresh after edits/actions, loading/empty/offline/error states | `SettingsViewModel.kt`, cached profile data, screen state | PARTIAL | Full offline/error state matrix and server integration evidence |
| 14–16, 446–502 | Motion, accessibility, acceptance, no admin controls | Compose interaction motion and accessibility semantics; no admin UI in Android | PARTIAL | Screenshot, large-font, touch-target, physical-device and complete accessibility audit |

## 2. Profile Edit — `YUBERA_Profile_Edit_TZ.txt` (74 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–2 | Edit profile screen/header/back | `ProfileEditScreen.kt`, `ProfileEditViewModel.kt` | PASS | Reference screenshot |
| 3–4 | Avatar/photo selection, crop/preview/confirmation, description editing | Profile edit UI and avatar upload/crop flow | PASS | Physical gallery permission/device proof |
| 5–6 | Public/private visibility and frame selection/access rules | Profile visibility and frame selection, server-confirmed profile update | PASS | Live entitlement edge-case proof |
| 7–8 | Save/cancel and unsaved-change behavior | Save/update state and discard confirmation | PASS | Runtime instrumentation of all discard cases |
| 9–10 | Dark/orange theme, adaptation, out-of-scope restrictions | Shared Compose theme and responsive layout | PARTIAL | Reference and compact/large-font visual acceptance |

## 3. Horizontal header logo — `YUBERA_logo_header_spec.txt` (46 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–2 | Main horizontal logo and transparent WebP asset | Shared `YuberaLogo` component and repository logo asset | PASS | Current binary alpha re-verification |
| 3–5 | Placement in main-section headers, size/adaptation | Shared header component and screen reuse | PASS | Exact dimensions/spacing screenshots |
| 6–7 | Visual fidelity, no altered variants or out-of-scope work | Shared asset reuse | PARTIAL | Reference comparison and asset pixel verification |

## 4. Anime title screen — `YUBERA_ТЗ_Экран_тайтла.txt` (255 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Title-screen purpose, theme, header/back/logo | `AnimeDetailScreen.kt`, `AnimeDetailViewModel.kt` | PASS | Reference screenshot |
| 4–6 | Main poster, metadata, rating, description expand/collapse | Title detail state and UI | PASS | Visual/edge-state acceptance |
| 7 | Screenshots horizontal gallery and enlarged view | Screenshot gallery/lightbox UI | PASS | Physical gallery behavior proof |
| 8 | Playback/trailer mode, availability and source handling | `PlayerScreen.kt`, `PlayerViewModel.kt`, Kodik repository/policies | PARTIAL | External Kodik playback contract, live availability and device playback QA |
| 9 | Related titles | Related-title policy and detail screen section | PASS | Visual reference |
| 10 | Comments, input, list, likes/delete ownership | Detail screen and API/ViewModel comments state | PARTIAL | Live comment endpoint/authorization and interaction evidence |
| 11–14 | Block order, missing-data states, responsive layout, exclusions | Compose screen state and scroll layout | PARTIAL | Screenshot matrix, large-font, playback/comment integration evidence |

## 5. Catalog — `ТЗ_Каталог_Yubera.txt` (229 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Catalog purpose/theme/header/notifications | `CatalogScreen.kt`, `CatalogViewModel.kt` | PASS | Visual comparison |
| 4–7 | Grid, poster proportions, rating/age/labels | Catalog cards and shared card components | PASS | Reference proportions |
| 8 | Title + type/year/episode metadata order | Catalog card metadata | PASS | Screenshot proof |
| 9–10 | Sorting/order/pagination, search and title navigation | `CatalogPaginationPolicy.kt`, `CatalogViewModel.kt`, route | PASS | Runtime/pagination API proof |
| 11 | Return state/search/scroll preservation | Catalog state restoration and navigation state | PARTIAL | Full back/reselect state test |
| 12–15 | Common bottom navigation, states, home card reuse | Shared navigation and reusable cards | PASS | Visual proof |
| 16 | Implementation restrictions | Android implementation stays in app | PASS | — |

## 6. Home — `YUBERA_HomeScreen_TZ.txt` (143 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Theme, background, header and notification action | `HomeScreen.kt`, `HomeComponents.kt` | PASS | Reference screenshot |
| 4–9 | Recommended, continue, popular, new, announcements, ongoing sections | Home data/viewmodel and reusable shelves/cards | PASS | Live catalog parity and visual proof |
| 10 | Random anime and collections actions | Random Anime route; Editorial Collections route added | PASS | Editorial selection source/owner review |
| 11–13 | Common bottom nav, UX states/performance | Common navigation, loading/error states | PASS | Device/performance QA |
| 14–17 | Responsive layout, section order, exclusions/acceptance | Compose sections and scroll layout | PARTIAL | Screenshot/large-font/physical-device acceptance |

## 7. Registration — `YUBERA_RegistrationScreen_TZ.txt` (174 lines)

Detailed mapping: [source-clause-crosswalk-registration.md](source-clause-crosswalk-registration.md) (to be committed with this crosswalk).

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–4 | Shared background, logo, title and Telegram CTA | `AuthNavHost.kt`, registration route, shared background/logo | PASS | Reference screenshot |
| 5 | Registration/login navigation and reuse existing auth flow | Existing auth URL and Telegram sign-in flow; no new endpoint | PASS | Real Telegram OAuth/device proof |
| 6–9 | Motion, adaptive layout, states, acceptance | Compose motion/compact-height behavior and instrumentation coverage | PARTIAL | Physical OAuth, reference, accessibility and compact/large-font proof |

## 8. Vertical logo — `YUBERA_Logo_Vertical_TZ.txt` (103 lines)

Detailed mapping: [source-clause-crosswalk-vertical-logo.md](source-clause-crosswalk-vertical-logo.md).

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–7 | Vertical WebP, alpha, artwork, composition, proportions and reuse | Shared `yubera_logo_vertical.webp` resource used by Splash/Welcome/Login/Registration | PASS | Current binary/visual artwork verification |
| 8–9 | Acceptance and standard usage | Shared asset and ContentScale.Fit | PARTIAL | Pixel/reference verification of transparency, composition and padding |

## 9. Telegram Login — `YUBERA_TelegramLoginScreen_TZ.txt` (183 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–4 | Screen purpose, same background, style, logo/title/button/link | `AuthNavHost.kt`, Telegram auth route | PASS | Reference screenshot |
| 5 | Welcome → sign-in → existing Telegram auth → registration/back | Existing auth navigation and authorization URL | PASS | Live Telegram OAuth |
| 6–8 | Button motion, adaptive/accessibility states | Shared press motion, compact-height adaptation | PARTIAL | Physical viewport/accessibility proof |
| 9–10 | Acceptance and implementation limits | No email/password or extra provider added | PASS | — |

## 10. Welcome/Login — `YUBERA_LoginScreen_TZ.txt` (195 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–4 | Background, centered logo/wordmark, slogan, Login/Register CTAs | `AuthNavHost.kt` welcome route | PASS | Reference screenshot |
| 5 | Responsive phone layout | Compact-height adaptive layout | PARTIAL | 320/360/large-font and physical-device visual proof |
| 6–8 | Button-only motion, navigation and accessibility | Shared press interaction and routes | PASS | Accessibility/touch-target proof |
| 9–10 | Acceptance and no extra auth controls | Existing two-button auth entry, no extra provider | PASS | — |

## 11. News — `YUBERA_Android_News_TZ.txt` (332 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Android-local Shikimori fetch, graphite/orange screen, header/search/bookmarks/categories | `NewsScreen.kt`, `NewsViewModel.kt`, `NewsSearch.kt` | PASS | Reference screenshot |
| 4–5 | Main story and feed cards, local classification | Local feed presentation and classification | PASS | External feed content parity |
| 6 | Android-only API fetch/update, no website news API | `RemoteNewsRepository.kt`, local Retrofit client | PASS | Live Shikimori contract |
| 7–9 | Local cache/bookmarks/search/category and bounded retention | Room news DAO/entities, local search/bookmark state; feed replacement marks outside-feed rows and deletes unbookmarked rows, while bookmarked records remain | PASS | Offline and cache-expiration device proof |
| 10–12 | Trailer links, detail page, bookmarks page | News detail route and bookmark list | PASS | External video/content security/device proof |
| 13–17 | Loading/error/offline/navigation/performance/restrictions | WorkManager refresh, cached state, screen states | PARTIAL | Background refresh under OS restrictions, long-content and physical-device proof |

## 12. Catalog Filter Overlay — `YUBERA_ТЗ_Панель_фильтров.txt` (191 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Filter button, overlay controls and shared-bounds/morph opening | `CatalogScreen.kt`, filter overlay transition | PASS | Screenshot/reference acceptance |
| 4–5 | Close behavior and state positioning | Overlay close and filter state | PASS | Back/gesture runtime edge cases |
| 6 | Status/type/genres/age/year/min-rating controls | Filter fields and catalog filter state | PASS | Full data parity test |
| 7–8 | Reset and Apply | Reset/apply controls | PASS | Instrumented state test |
| 9–11 | Dropdown behavior, accessibility/robustness, exclusions | Compose controls and shared theme | PARTIAL | Touch target, large-font, visual and runtime proof |

## 13. Splash — `YUBERA_SplashScreen_TZ.txt` (166 lines)

Detailed mapping: [source-clause-crosswalk-splash.md](source-clause-crosswalk-splash.md).

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–4 | Composition, logo, mascot, spinner and minimum display/readiness gate | `StartupScreen.kt`, `StartupViewModel.kt` | PASS | Reference/visual proof |
| 5–8 | Lower-line animation, performance, adaptive viewport and acceptance | Splash animation and compact-height instrumentation tests | PARTIAL | Path-distance animation is not established; visual proof and physical QA |

## 14. My Section + Global Color — `YUBERA_MySection_and_GlobalColor_TZ.txt` (206 lines)

| Source sections | Requirement scope | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–3 | Global graphite/orange theme and My screen header | Shared `YuberaTheme`, `MyScreen.kt` | PASS | Reference screenshot |
| 4 | Favorites as central cyclic 3D carousel, cards, metadata, heart/remove | `MyScreen.kt`, `MyAnimeCard.kt`, `MyViewModel.kt`, favorites state | PARTIAL | Gesture/visual proof; exact path-distance motion and perspective acceptance |
| 5 | Watch later, subscriptions, history tiles and navigation | My screen tiles and section routes | PASS | Runtime navigation/empty-state proof |
| 6 | Common bottom navigation, My selected/reselect behavior | Shared navigation | PASS | Physical-device state restoration |
| 7–11 | Adaptive layout, states, performance, exclusions and acceptance | Compose scroll/empty/error states and shared colors | PARTIAL | Screenshot, large-font, accessibility and physical-device QA |

## Source/evidence limits

- Visual reference screenshots are not present in the 21 TXT source files.
- Live external services (Telegram OAuth, Kodik, Shikimori, community endpoints) are not fully validated by CI.
- Android emulator CI cannot replace final QA on the user's physical phone.
- These crosswalks summarize section-to-implementation mapping. They do not turn remaining PARTIAL/NOT VERIFIED rows into PASS.


**NEWS-70 boundary correction (2026-11-30):** the detail article body is normalized and stored with a deliberate 40,000-character cap (`RemoteNewsRepository.MAX_BODY`). Therefore the claim that every source topic is guaranteed complete is **PARTIAL**, not NOT VERIFIED: the cap is source-visible, but topics longer than 40k may be truncated. The cap remains intentional to bound local storage and payload processing.
