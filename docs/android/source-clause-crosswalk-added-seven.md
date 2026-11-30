# Source-clause crosswalk — seven additional specifications

These six detailed mappings plus the existing About crosswalk cover the seven specifications added in `Архив.zip` beyond the original 14. Source line numbers are from the exact TXT files in the uploaded archive. This is a clause-level implementation review, not a visual-reference acceptance report. The archive contains text specifications only; no screen reference images were included in these TXT entries.

## 15. Notifications screen — visual specification

Source: `ТЗ_Экран_Уведомления_Внешний_вид.txt`, 133 lines.

| Source lines | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 3–6 | Screen is a notification list; this document defines visual structure, not delivery mechanics | `NotificationsScreen.kt`, `NotificationsViewModel.kt` | PASS | Delivery integration is audited separately |
| 10–20 | Dark YUBERA theme, near-black background, white/gray text, orange accents, dark outlined rounded cards | Central theme colors and notification card components | PARTIAL | Reference screenshot comparison |
| 22–29 | System status area, centered logo, back action, left-aligned white heading | `NotificationsScreen.kt` logo/header/back/title | PASS | Exact visual proportions |
| 31–41 | Adjacent “Прочитать все” and “Удалить прочитанные” outlined actions with check/trash icons | `NotificationsScreen.kt` action row; corrected extended-icon imports | PASS | Screenshot spacing/size comparison |
| 43–54 | Four filter capsules: All, Updates, News, System; selected orange outline and warm fill | `notificationFilters`, selected-filter styling, horizontal scrolling | PARTIAL | The current delivered notification data is episode-update based; News/System category behavior is not represented by the current data source. Visual reference proof absent |
| 56–65 | Vertical notification cards, dark surface, outline, rounded corners, compact content, expand/collapse arrow | `NotificationsScreen.kt` LazyColumn/card expansion | PASS | Visual comparison |
| 67–80 | Collapsed card: unread indicator, title poster or theme icon, title/summary/time, down arrow; square rounded title thumbnail | Episode notification rows and unread state | PARTIAL | Only currently available episode notification type is populated; generic themed icon variants are not source-backed by current data |
| 82–102 | Expanded card orange outline/glow, retained header elements, divider, full text, horizontal action buttons | Expanded episode notification UI | PARTIAL | Compare exact glow and action styling; visual reference unavailable |
| 104–117 | Five visual notification types (new episode/title, news, schedule, recommendation) | Existing delivered-episode data renders the episode type | PARTIAL | The other four types require corresponding source data/mechanics; this visual-only TZ cannot invent them |
| 118–130 | Responsive layout, no horizontal overflow, text wraps, evenly spaced vertical cards, reference-preserving proportions | Compose width constraints, text wrapping/ellipsis and vertical list | PARTIAL | Emulator viewport/layout and screenshot QA |
| 131–133 | No bottom navigation on notification screen | `AppNavHost.kt` treats notifications as detail route and hides bottom bar | PASS | Runtime screenshot |

## 16. Random anime

Source: `ТЗ_Случайное_аниме_YUBERA.txt`, 165 lines.

| Source sections | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–2 | Choose a random catalog anime from Home; open title or choose again; simple dark style and no decorative clutter | `RandomAnimeScreen.kt`, route from Home | PASS | Screenshot/reference comparison |
| 3 | Header icon/title/description and spacing | Casino icon, “Случайное аниме”, description text, back/logo | PASS | Visual comparison |
| 4–4.1 | Large title card, vertical poster, preserve aspect ratio and avoid arbitrary crop | Poster `ContentScale.Fit` in title card | PASS | Verify actual image bounds |
| 4.2–4.4 | Title metadata and action controls as defined by source | Screen displays selected anime metadata and title/open action, re-roll action | PASS | Exact reference spacing |
| 5 | New random selection on user action, no repeat of immediately previous selection, error/empty/loading states | `RandomAnimeViewModel`, `RandomAnimeSelectionPolicy`, `RandomAnimeSelectionPolicyTest` | PASS | Runtime and visual evidence |
| 6–end | Responsive phone layout and no unexpected UI additions | Scrollable Compose screen | PARTIAL | Screenshot viewport matrix |

## 17. Editorial collections list and detail

Source: `ТЗ_Подборки_YUBERA.txt`, 88 lines.

| Source sections | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1.1–1.3 | Editorial/team collections, five named themes, explanatory subtitle and vertical list | `EditorialCollectionsScreens.kt`, `EditorialCollections.themes` contains the five required names and descriptions | PARTIAL | The current titles are genre-derived from catalog metadata, not a server-maintained editorial selection. Team curation/approval is not available in the Android/API contract |
| 1.4 | Card includes three layered posters, title, description, orange layers icon, title count with Russian plural, forward affordance | `PosterFan`, list cards, `Layers`, `RussianTitleCount`, ChevronRight | PASS | Reference screenshot and exact card proportions |
| 1.5 | Three random posters chosen once and pinned, no rotation | ViewModel stores selected anime IDs per theme in SharedPreferences and reuses valid IDs; no periodic rotation | PASS | Runtime persistence/reinstall/clear-data behavior proof |
| 1.6 | Card/arrow opens detail; back returns | `collections` and `editorial-collection/{id}` navigation routes | PASS | Runtime navigation tests |
| 1.7 | Vertical list scroll, consistent card dimensions | LazyColumn and consistent cards | PASS | Viewport screenshot QA |
| 2.1–2.3 | Detail header and same pinned poster triplet, title, description, icon, total count | `EditorialCollectionDetailScreen` resolves same theme and saved poster IDs | PASS | Runtime and visual comparison |
| 2.4–2.8 | Dark visual system and detail list | Detail screen uses YUBERA theme and catalog title list | PARTIAL | Source-reference visual comparison; editorial genre mapping requires owner review |

**Explicit inference:** because no editorial API/data was present in the Android repository or read-only website community API contract, five theme memberships are currently inferred from genre keyword matches. This is not represented as a confirmed editorial selection.

## 18. All personal collections

Source: `ТЗ_Экран_Все_подборки_YUBERA.txt`, 88 lines.

| Source lines | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 4–15 | Personal collections screen, logo/header, create button, 3-column grid, profile bottom navigation, no pagination | `ProfileCollectionsScreen`, `AppNavHost.kt`; grid uses `GridCells.Fixed(3)`; profile route selection fixed | PARTIAL | Reference proportions, viewport proof |
| 17–29 | Cover, title overlay, menu, privacy, likes; card tap opens except menu; subtle lower darkening improves text contrast | 3-column cards now render poster full-card, bottom gradient/text overlay, public/private icon, like icon/count and top-right menu; card click opens detail | PASS | Screenshot/reference comparison and exact proportions remain unverified |
| 31–53 | Card opens detail; menu edit/delete; edit receives ID/current data; delete confirmation, cancel, success refresh, failure message, only selected collection deleted | `ProfileCollectionsScreen`, `CollectionFormScreen`, verified read-only website API actions `collection.update` and `collection.delete`; delete dialog and refresh | PASS | End-to-end server actions and UI instrumentation |
| 55–58 | Create button navigates to separate form and refresh after successful create | `profile-collection-create` route; `CollectionFormScreen` and refresh | PASS | Runtime flow |
| 61–65 | Loading, empty, error/retry, no pagination | Loading spinner, empty CTA, action errors; no pagination | PARTIAL | Initial profile-fetch retry is now wired (Retry button in the null/loading community-response state); automated/runtime failure-state proof pending |
| 67–71 | Vertical grid scroll, safe area, proportional cards, adequate menu touch target | LazyVerticalGrid, padding, 36dp menu button | PARTIAL | Touch-target/accessibility and physical viewport QA |
| 73–78 | Do not implement collection-content/create beyond specified constraints; no pagination/extra menu actions | Detail route already exists from separate collection detail spec; menu only Edit/Delete; no pagination | PASS | — |
| 80–88 | Acceptance of layout and interaction | Structural implementation | PARTIAL | Visual/reference and instrumentation acceptance |

## 19. Create personal collection

Source: `ТЗ_Экран_Создание_подборки_YUBERA.txt`, 116 lines.

| Source sections | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–2 | Create user collection; dark YUBERA form, logo/back/title; title, visibility, create, cancel/discard warning | `CollectionFormScreen`; create route; unsaved-data AlertDialog | PASS | Visual reference comparison |
| 3 | Title label/placeholder; required; trim; server/model limit | `CollectionFormPolicy` (50-char server contract), unit tests for whitespace/limit | PASS | Runtime validation proof |
| 4 | Visibility Public/Private; no unrequested fields | RadioButton choice; only title and visibility inputs | PASS | Visual comparison |
| 5–7 | Create action and successful return/update | Verified existing website read-only API action `collection.create`; Android sends title, empty description and visibility; refresh after success | PASS | Server integration test and failure/retry proof |
| 8–end | Compact phone layout, validation/error feedback, discard behavior | Scrollable form, validation, action error, discard confirmation | PARTIAL | Compact viewport and large-font screenshots, action failure instrumentation |

## 20. About screen

Source: `YUBERA_About_Screen_TZ.txt`, 99 lines. Detailed mapping already exists in [source-clause-crosswalk-about.md](source-clause-crosswalk-about.md). The screen has banner, description, version, update flow and Telegram links; visual/reference and runtime proof remain open.

## 21. Friends / search / subscriptions

Source: `YUBERA_Friends_Screen_TZ.txt`, 183 lines.

| Source lines | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 1–18 | Friends area from profile, search and following/follower lists | `FriendsScreen`, `AppNavHost` profile route | PASS | Visual reference |
| 19–37 | Search by name/username, debounce, empty/error states, exclude self, public-only | Search input, 280ms debounce, paged API search; read-only website API query filters public profiles and excludes current user | PASS | API instrumentation |
| 38–48 | Two tabs with counts/default Following; tab switching updates list and clears search coherently | TabRow; default Following; following and follower counts shown on their respective tabs; switching clears query | PASS | Visual reference |
| 50–68 | Card avatar, frame, display name, username, Plus/level when available; hide missing values | Avatar and shared avatar-frame mapping now rendered; name/username/bio | PARTIAL | API payload does not expose a dedicated Plus flag or XP/level in people-list responses; these are not fabricated |
| 69–78 | Follow/unfollow state, success-only update, busy guard, error state | Follow action via shared API; button disabled while busy; request errors surfaced; following state is derived for Following list because API omits that field there | PASS | Runtime server-action test |
| 80–84 | Card tap opens public profile, follow button doesn't navigate; private data not leaked | Whole card click; button remains separate; website API returns public profiles only | PASS | Runtime navigation/privacy proof |
| 86–100 | Following and follower lists, empty state, correct one-way state/counts | Tab-based lists and empty states; API filters by direction; following and follower counts are fetched separately and shown in both tab labels | PASS | Source-level count and direction logic verified; live server/runtime proof remains pending |
| 102–119 | General search across users, @ and non-@ username, relevant results, exclude self, debounce/cancel stale results, empty search returns selected list | Persistent search field under header; 280ms debounce; API search strips leading @; public-only/self-excluded; blank query returns current tab; first-page responses are now guarded by captured tab/search/request generation to discard stale results | PARTIAL | Automated stale-response test and visual/runtime proof remain pending |
| 121–128 | Navigation, back, list scroll, profile bottom nav selected | Profile route, back, LazyColumn; profile bottom navigation selection fixed for profile subroutes | PARTIAL | Position/state restore and runtime tests |
| 130–145 | Loading/data/empty/error/busy/avatar/Plus/frame/private states | Loading, error, empty, busy, missing avatar, frame; no Plus/level fields in API list model | PARTIAL | Missing data is intentionally omitted; additional states depend on API |
| 147–159 | Dark UI, compact card, text truncation, adequate touch areas and responsive phone layout | Compose cards, ellipsis, theme colors, 52dp avatar, action button | PARTIAL | Accessibility/touch-target and screenshot QA |
| 161–168 | Shared site user/follow system; no Android-only users; server-confirmed actions and privacy | Android uses existing `api/yubera/community` endpoints. Read-only inspection of website API confirmed shared follow/search actions and public visibility checks. Website repository was not modified | PASS | End-to-end API integration proof |
| 170–181 | Acceptance criteria | Structural implementation | PARTIAL | Runtime, visual/reference, pagination, counters and state-restoration proof |

## Scope boundaries

- No website source, UI, functionality or design was changed. Website community API source was inspected read-only to confirm existing action names/fields.
- No Cloudflare D1 migrations or schema changes were made.
- The uploaded source archive contains 21 unique TXT specifications (14 exact duplicates from `Архив 2.zip` plus 7 additional documents), not 27. If a separate 27-document source set exists, it was not present in the two uploaded archives.
- A PASS here means source/code contract evidence, not final physical-device or visual acceptance.


## Shared personal-collection cover cadence reconciliation (specifications 1 and 18)

The Profile specification asks for a locally selected cover that rotates hourly (and its acceptance criteria constrain it to **no more often than hourly**). The All Personal Collections specification requires a **daily** stable selection shared across the profile preview and full grid, including the same title across users for public collections. To avoid the same collection displaying different covers on two Android screens or different devices during the day, the implementation now uses a deterministic **UTC-day** selection keyed by collection ID and membership. It changes daily, is stable throughout that UTC day, and satisfies the Profile acceptance frequency ceiling; it does not satisfy the stricter descriptive “once an hour” sentence. This is a documented reconciliation of conflicting cadence requirements, not an unqualified claim that both literal cadences are identical.


The daily public-cover selection is now derived from sorted collection membership IDs and collection ID alone—not from which poster URLs happen to be available in a device’s local catalog. This avoids devices selecting different titles merely because their catalog/poster cache is incomplete; a missing local poster renders the neutral fallback without changing the daily selected ID. Runtime cross-device proof remains pending.


**Poster-selection stability remediation:** the editorial-collections resolver now preserves every still-valid stored poster ID and fills only missing slots when the catalog grows or becomes more complete. It no longer replaces all previously pinned posters merely because the candidate count changed. This is code-level behavior; persistence/runtime proof remains for final tests.


**Public-profile cover synchronization:** the public profile now uses the same persisted daily UTC cover-selection helper as the owner profile and All Collections grid, ensuring a collection ID/membership selects the same daily title across Android screens. Screenshot/runtime proof remains pending.


**Friends first-page race guard (2026-11-30):** `fetchFirstPage` now snapshots selected tab, normalized search and request generation before API work. It only applies results/errors or clears loading for the still-current request. This prevents a delayed search/tab response from replacing the newer list or prematurely clearing its loading state. Instrumentation proof remains pending.
