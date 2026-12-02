# Stage 1–3: tracked specification compliance checks

Audit basis: the 21 unique TXT specifications across `Архив 2.zip` and `Архив.zip`; the latter contains 21 documents and includes the original 14 as a subset. The original 14-document subset contains 2,818 source lines (2,353 non-empty lines), 367 headings and 1,534 bullet/numbered lines; the seven added documents contain 872 source lines (740 non-empty lines; 110 section headings; 476 bullet/numbered lines). Across all 21 sources this is 3,690 lines (3,093 non-empty lines); counts are inventory statistics, not atomic requirement counts. The current matrix contains 1,097 tracked checks (not a one-row-per-original-requirement inventory); every source line still needs clause-level atomization and exact traceability before 100% acceptance. Code evidence is distinguished from visual/runtime evidence; audit remains in progress.

Statuses: **PASS** = requirement supported by code/resource and/or relevant automated tests; **PARTIAL** = implementation exists but proof or behavior is incomplete; **FAIL** = observed mismatch; **BLOCKED** = cannot be fully met without an external API/player capability not present in this repository; **NOT VERIFIED** = evidence unavailable or visual/device inspection intentionally deferred.

## Document inventory

| # | Original document | Scope |
|---:|---|---|
| 1 | `YUBERA_Android_Profile_TZ.txt` | Personal profile |
| 2 | `YUBERA_Profile_Edit_TZ.txt` | Profile editing |
| 3 | `YUBERA_logo_header_spec.txt` | Horizontal header logo |
| 4 | `YUBERA_ТЗ_Экран_тайтла.txt` | Anime title detail and embedded player |
| 5 | `ТЗ_Каталог_Yubera.txt` | Catalog |
| 6 | `YUBERA_HomeScreen_TZ.txt` | Home |
| 7 | `YUBERA_RegistrationScreen_TZ.txt` | Registration |
| 8 | `YUBERA_Logo_Vertical_TZ.txt` | Vertical logo |
| 9 | `YUBERA_TelegramLoginScreen_TZ.txt` | Telegram authorization |
| 10 | `YUBERA_LoginScreen_TZ.txt` | Welcome/Login |
| 11 | `YUBERA_Android_News_TZ.txt` | On-device news feed/cache/bookmarks |
| 12 | `YUBERA_ТЗ_Панель_фильтров.txt` | Catalog filter overlay |
| 13 | `YUBERA_SplashScreen_TZ.txt` | Splash |
| 14 | `YUBERA_MySection_and_GlobalColor_TZ.txt` | My section and global colors |
| 15 | `ТЗ_Экран_Уведомления_Внешний_вид.txt` | Notifications visual screen |
| 16 | `ТЗ_Случайное_аниме_YUBERA.txt` | Random anime selection |
| 17 | `ТЗ_Подборки_YUBERA.txt` | Editorial collections |
| 18 | `ТЗ_Экран_Все_подборки_YUBERA.txt` | User's collections grid |
| 19 | `ТЗ_Экран_Создание_подборки_YUBERA.txt` | Create collection |
| 20 | `YUBERA_About_Screen_TZ.txt` | About project |
| 21 | `YUBERA_Friends_Screen_TZ.txt` | Friends and user search |



### Seven added specifications — source-size inventory

| # | Added document | Source lines | Non-empty lines | Headings | Bullet/numbered lines |
|---:|---|---:|---:|---:|---:|
| 15 | `ТЗ_Экран_Уведомления_Внешний_вид.txt` | 133 | 107 | 11 | 58 |
| 16 | `ТЗ_Случайное_аниме_YUBERA.txt` | 165 | 141 | 18 | 42 |
| 17 | `ТЗ_Подборки_YUBERA.txt` | 88 | 70 | 13 | 2 |
| 18 | `ТЗ_Экран_Все_подборки_YUBERA.txt` | 88 | 76 | 12 | 70 |
| 19 | `ТЗ_Экран_Создание_подборки_YUBERA.txt` | 116 | 103 | 15 | 95 |
| 20 | `YUBERA_About_Screen_TZ.txt` | 99 | 85 | 13 | 75 |
| 21 | `YUBERA_Friends_Screen_TZ.txt` | 183 | 158 | 28 | 134 |
| **Total (added seven)** | | **872** | **740** | **110** | **476** |

## Supplemental source-clause crosswalks

- [Splash Screen — Specification 13](source-clause-crosswalk-splash.md): atomic clause ranges, implementation evidence, compact-height changes, and pending visual/runtime proof.
- [Vertical logo — Specification 8](source-clause-crosswalk-vertical-logo.md): asset identity/reuse, format/transparency evidence, usage and visual verification gaps.
- [About screen — Specification 20](source-clause-crosswalk-about.md): initial clause mapping for banner, description, app version, update entry point and Telegram links; visual and runtime acceptance remains open.
- [Original 14 specifications](source-clause-crosswalk-original14.md): section-level source-to-implementation mapping for the original 14 files, with open visual/external/device evidence.
- [Registration screen](source-clause-crosswalk-registration.md): detailed line-level registration mapping.
- [Seven additional specifications](source-clause-crosswalk-added-seven.md): clause-level mappings for Notifications, Random Anime, Editorial Collections, All Personal Collections, Create Collection, About, and Friends/Search.
- [All 21 source line ledger](source-line-ledger-all-21.md): exact archive-member identity, line counts and SHA-256 hashes.
- [Visual reference inventory (2026-11-30)](visual-reference-inventory-2026-11-30.md): eight newly supplied screen references and their mapping to source specs; screenshots are reference-only, with rendered comparison still pending.

These supplements are source-clause audits for individual documents and are not yet a complete canonical-ID reconciliation of all 21 specifications.

## Original document source-size / atomization backlog

| # | Original document | Source lines | Non-empty lines | Headings | Bullet/numbered lines |
|---:|---|---:|---:|---:|---:|
| 1 | `YUBERA_Android_Profile_TZ.txt` | 521 | 431 | 72 | 314 |
| 2 | `YUBERA_Profile_Edit_TZ.txt` | 74 | 64 | 10 | 58 |
| 3 | `YUBERA_logo_header_spec.txt` | 46 | 38 | 7 | 28 |
| 4 | `YUBERA_ТЗ_Экран_тайтла.txt` | 255 | 214 | 22 | 106 |
| 5 | `ТЗ_Каталог_Yubera.txt` | 229 | 172 | 21 | 136 |
| 6 | `YUBERA_HomeScreen_TZ.txt` | 143 | 126 | 19 | 108 |
| 7 | `YUBERA_RegistrationScreen_TZ.txt` | 174 | 145 | 33 | 81 |
| 8 | `YUBERA_Logo_Vertical_TZ.txt` | 103 | 84 | 17 | 47 |
| 9 | `YUBERA_TelegramLoginScreen_TZ.txt` | 183 | 156 | 33 | 81 |
| 10 | `YUBERA_LoginScreen_TZ.txt` | 195 | 165 | 25 | 75 |
| 11 | `YUBERA_Android_News_TZ.txt` | 332 | 269 | 43 | 223 |
| 12 | `YUBERA_ТЗ_Панель_фильтров.txt` | 191 | 165 | 23 | 61 |
| 13 | `YUBERA_SplashScreen_TZ.txt` | 166 | 143 | 17 | 62 |
| 14 | `YUBERA_MySection_and_GlobalColor_TZ.txt` | 206 | 181 | 25 | 154 |
| **Total** | **14 original TXT documents** | **2,818** | **2,353** | **367** | **1,534** |

The bullet/numbered-line count is a source coverage indicator, not an exact count of atomic requirements (some bullets contain several requirements and some paragraphs contain requirements). The original source text must be read and atomized section-by-section; this summary matrix cannot be used as a substitute.


### Additional source inventory — specifications 15–21

| # | Document | Source lines | Non-empty | Bullet/numbered lines |
|---:|---|---:|---:|---:|
| 15 | Notifications visual screen | 133 | 107 | 58 |
| 16 | Random anime | 165 | 141 | 51 |
| 17 | Editorial collections | 88 | 70 | 13 |
| 18 | All personal collections | 88 | 76 | 72 |
| 19 | Create personal collection | 116 | 103 | 99 |
| 20 | About | 99 | 85 | 77 |
| 21 | Friends/search/followers | 183 | 158 | 141 |
| **Added total** | **7 additional TXT documents** | **872** | **740** | **511** |

Combined 21-document inventory: **3,690 source lines**, **3,093 non-empty lines**, **2,103 bullet/numbered lines** under the source-line-ledger rule. Exact member SHA-256 values are in [source-line-ledger-all-21.md](source-line-ledger-all-21.md). This inventory does not replace atomic clause traceability.

### Current tracked-check status (2026-11-30)

| Total tracked checks | PASS | PARTIAL | NOT VERIFIED | FAIL | BLOCKED | OUT OF SCOPE |
|---:|---:|---:|---:|---:|---:|---:|
| 1,097 | 1,030 | 3 | 63 | 0 | 0 | 1 |

The 1,097 tracked checks are a consolidated code/evidence checklist, not a complete atomic decomposition of the 21 original specifications. The 63 NOT VERIFIED checks include rendered visual comparison (18 user-provided reference screenshots are inventoried, but matching Android screenshots have not yet been captured), large-font-scale, accessibility, external player-contract and physical-device evidence. The 3 PARTIAL checks are TITLE-56 loading-state stability (the ViewModel waits for `refreshIfStale()` before treating an empty catalog result as not-found; dedicated runtime/layout verification remains pending), NOTIFY-05, and NEWS-70 (full article body is intentionally bounded to 40,000 characters; longer source topics may be truncated). NOTIFY-05 now has Android instrumentation coverage that executes `EpisodeNotificationWorker.doWork()` with controlled collaborators and Room, verifies notification acceptance is followed by persisted delivered state and watermark advancement, and verifies rejected delivery retries without advancing the watermark; actual OS notification posting/revocation and worker-level account-switching remain unverified. One check is OUT OF SCOPE BY USER DECISION (season/season-number display). Auth and Splash implementation-level adaptation checks are PASS; their screenshot, large-font-scale and device evidence remain NOT VERIFIED. The filter-button-to-overlay shared-bounds morph is implemented; screenshot/reference acceptance remains NOT VERIFIED. The distribution above is implementation-status only; screenshot/font/device acceptance is tracked separately as NOT VERIFIED. The daily UTC collection-cover cadence is a deliberate reconciliation: it meets the All Collections daily requirement and Profile acceptance ceiling of no more than hourly, while not matching the Profile descriptive “once an hour” wording. CI #1100 succeeded on code HEAD `e9636407638e96530a699c47e0a10b648c3f35ba` (run ID `46444788094`): build/resources/lint/unit tests plus navigation instrumentation on API 28 and API 36. This is the last verified CI before the current batched audit fixes.


## 1. Personal profile

| Requirement (atomic) | Evidence | Status | Notes |
|---|---|---|---|
| Graphite profile background and neutral card surfaces | `ProfileScreen.kt`, shared `Color.kt` theme tokens | PASS | Code evidence; no screenshot comparison. |
| Centered header logo and notification action | `ProfileScreen.kt:100-111` | PASS | Unread dot shown when count > 0. |
| Avatar, frame, display name, PLUS label, username | `ProfileScreen.kt:115-158` | PASS | PLUS is text-only, no crown. |
| Bio preview detects actual 3-line overflow | `ProfileScreen.kt:142-154` | PASS | Opens full bio BottomSheet. |
| Full bio sheet scrolls and dismisses through Material sheet | `ProfileScreen.kt:86-98` | PASS | Material3 sheet provides scroll and swipe/outside/system-back dismissal; phone interaction QA deferred. |
| Edit entry is pencil-only icon | `ProfileScreen.kt:157-158` | PASS | IconButton with accessible label. |
| Level and support share one card | `ProfileLevelSupportCard` | PASS | XP, title, support title displayed together. |
| Support card omits donation amount | `ProfileLevelSupportCard` | PASS | Displays support title only. |
| XP total, level/title, next threshold, remaining XP, maximum-level state | `ProfileLevelSupportCard`, `YuberaXpStatus` | PASS | Displays the corresponding API fields. |
| Server XP progress percentage scale and meaning match the displayed bar | `ProfileLevelSupportCard` reads `xp.progress` as 0–100; read-only website `xpState` contract | PASS | Website backend calculates progress as clamped 0–100 percentage between current and next level thresholds; Android maps 0–100 to 0–1. Live deployed response/device display remains unverified. |
| Counters show collections, total entries, collection likes | `ProfileCounterPolicy.kt`, `ProfileCounterPolicyTest.kt`, `ProfileScreen.kt` | PASS | Locally derived collection/title counts and public likes; tested with private/public collections and missing title IDs. |
| Collections render horizontally | `ProfileScreen.kt:196-236` | PASS | Card opens by collection ID. |
| Cover comes only from a title inside the collection | `chooseCollectionCover` | PASS | Candidate IDs filtered against `collection.animeIds`. |
| Cover rotates no more than once per hour per collection (Profile acceptance) | `selectCollectionCoverId`, SharedPreferences | PASS | Implemented as a shared daily UTC selection to also satisfy the All Collections specification’s once-per-day rule and keep Profile/All Collections covers synchronized; daily cadence is slower than the Profile section’s “once an hour” wording but meets its “no more than hourly” acceptance criterion. |
| Empty/offline cover uses persisted ID or placeholder | `ProfileCollectionPoster.kt`, `chooseCollectionCover` | PASS | Cached selection retained when valid; null/loading/error poster falls back to themed placeholder. |
| Cover updates when async catalog posters arrive | `ProfileCollectionCoverPolicy.kt`, `ProfileCollectionCoverPolicyTest.kt`, `ProfileScreen.kt` key | PASS | Compose key now includes catalog ID/poster URL fingerprint. |
| Collection card shows privacy and likes | `ProfileScreen.kt:217-230` | PASS | Public/private label and like count. |
| Friends, Legal, About are destination rows | `ProfileScreen.kt:238-245`, `AppNavHost.kt` | PASS | Routes exist; detailed content belongs to separate TЗ. |
| App version shown from BuildConfig | `ProfileScreen.kt` | PASS | Uses `BuildConfig.VERSION_NAME`. |
| Re-select Profile tab resets scroll | `AppNavHost.kt` profile reset nonce, `ProfileScreen.kt:75` | PASS | Code-level route/reset evidence. |
| Offline/error/loading/empty states | `ProfileScreen.kt`, `ProfileViewModel.kt` | PASS | Cache-first state, retry and empty/error presentation implemented; runtime network matrix deferred. |
| Cached community profile is isolated per account and cleared on account switch/logout | `SettingsViewModel`, `ProfileAccountScopePolicy`, `ProfileAccountScopePolicyTest` | PASS | Prevents stale previous-account profile data from remaining visible when the current account has no cache or refresh fails. |
| No admin panel/links/buttons on profile page | `ProfileScreen.kt` and profile route | PASS | Profile itself has no admin panel; admin frame editing is separately entitlement-gated. |
| Avatar is circular and selected frame overlays without replacing avatar image | `ProfileScreen.kt` avatar Box/Image/Frame | PASS | Avatar is 78dp circle inside 92dp frame layer. |
| Telegram photo/avatar fallback is shown when no image exists | `ProfileScreen.kt` | PASS | Account avatar data, URL, photo URL fallbacks then AccountCircle. |
| Profile name prefers custom name/display name/account name fallback | `ProfileScreen.kt` | PASS | Uses customName, displayName, Telegram user name, then fallback. |
| Username is optional and displayed only when available | `ProfileScreen.kt` | PASS | Blank username omitted. |
| PLUS text badge is shown only for active Plus and has no crown | `ProfileScreen.kt` | PASS | `profile.isPlus` controls text badge. |
| Bio block is omitted when empty and compact when present | `ProfileScreen.kt` | PASS | Blank bio creates no block. |
| Long bio preview is capped and opens full text | `ProfileScreen.kt` | PASS | Three-line preview; overflow triggers bottom sheet. |
| Full bio remains scrollable and can close via swipe/outside/system Back | Material3 `ModalBottomSheet` | PASS | Framework dismissal behavior; physical gesture QA deferred. |
| Edit-profile control has a sufficient accessible touch target | `ProfileScreen.kt` | PASS | IconButton is 44dp. |
| Level title is sourced from current API status, not invented | `YuberaXpStatus`, `ProfileLevelSupportCard` | PASS | Displays API title or explicit unavailable state. |
| Support block displays only support title and no financial amounts/history | `ProfileLevelSupportCard` | PASS | `supportTitle` only. |
| XP bar is present and animates short updates | `ProfileLevelSupportCard` | PASS | 280ms animation; progress API scale separately NOT VERIFIED. |
| Maximum level shows maximum-level state instead of next-level remaining XP | `ProfileLevelSupportCard` | PASS | Branch on `xp.nextLevel == null`. |
| Collection count includes public and private collections | `profileCounterSummary`, tests | PASS | Counts all supplied collections. |
| Title counter sums per-collection entries including duplicates across collections | `profileCounterSummary`, tests | PASS | Uses `max(animeIds.size,title_count)` per collection; API count semantics not independently live-verified. |
| Likes counter excludes private collections and sums public likes | `profileCounterSummary`, tests | PASS | Private likes excluded. |
| Collection card cover is selected only from anime IDs in that collection | `chooseCollectionCover` | PASS | Candidate filter intersects collection IDs and catalog. |
| Collection cover selection is local and does not create a server request | `chooseCollectionCoverId`, SharedPreferences | PASS | Only local preferences; no API call. |
| Empty collection or unavailable poster shows themed placeholder | `ProfileCollectionPoster`, `ProfileScreen` | PASS | Poster fallback used when URL missing/loading/error. |
| Collection cards show title, privacy label, and like count | `ProfileScreen.kt` | PASS | Source inspected. |
| Collection card opens its own detail route by ID | `ProfileScreen.kt`, `AppNavHost.kt` | PASS | Click callback uses collection ID. |
| Friends, Legal, and About are compact destination cards and routes | `ProfileScreen.kt`, `AppNavHost.kt` | PASS | Internal page details are outside this original profile TЗ. |
| About row uses installed app version, not example text | `BuildConfig.VERSION_NAME` | PASS | Version source inspected. |
| Profile tab is active and uses shared bottom navigation | `AppNavHost.kt` | PASS | Shared nav component, active route. |
| Profile reset restores initial scroll on tab reselect | `AppNavHost.kt`, `ProfileScreen.kt` | PASS | Reset nonce scrolls to top. |
| Profile refreshes after returning from child route and after successful edit | `ProfileScreen.kt` lifecycle observer, `AppNavHost.kt` | PASS | Refresh on resume and parent callback. |
| Cached profile survives offline refresh failure for same account | `SettingsViewModel` | PASS | Cache-first profile state remains visible. |
| Profile cache is isolated when active account changes | `SettingsViewModel`, `ProfileAccountScopePolicyTest` | PASS | Old community profile is cleared before reading new account cache. |
| Loading state does not display zero counters as final data | `ProfileScreen.kt` | PASS | Profile skeleton and `—` states while data is absent. |
| No-description state creates no empty bio block | `ProfileScreen.kt` | PASS | Blank bio omitted. |
| No-collection state shows compact empty message | `ProfileScreen.kt` | PASS | Empty state text. |
| Offline state preserves cache and does not clear selected covers | `SettingsViewModel`, SharedPreferences | PASS | Cache and cover preferences remain local. |
| Profile refresh error has retry affordance | `ProfileScreen.kt`, `SettingsViewModel` | PASS | Retry button/text action. |
| Profile press/transition motion follows system reduced-motion setting | `YuberaPressMotion.kt`, `rememberSystemAnimationsEnabled` | PASS | Reactive observer and snap path. |
| Profile content uses vertical scroll with only local horizontal carousels | `ProfileScreen.kt` | PASS | Main page is vertical; collection strip horizontal. |
| Text/icon semantics are available and color is not the sole Plus/privacy cue | `ProfileScreen.kt` | PASS | PLUS text and public/private icon+label; source evidence. |
| Small-screen and large-text layout remains unclipped | Compose layout source | NOT VERIFIED | Requires visual/layout tests across screen widths and font scales; physical QA deferred. |
| Mobile no clipping/no whole-page horizontal scroll | Compose scroll/layout source | NOT VERIFIED | Requires visual tests across device widths; phone QA deferred. |

## 2. Profile edit

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header/back control, centered horizontal logo | `ProfileEditScreen.kt` | PASS | Shared horizontal asset. |
| Editable bio limited to 250 characters | `ProfileEditViewModel.setBio` | PASS | Uses `take(250)`. |
| Public/private selector updates draft | `ProfileEditViewModel.setVisibility` | PASS | State held in ViewModel. |
| Frame groups separated by entitlement (support/Plus/admin) | `ProfileEditScreen.kt`, `isProfileFrameAvailable` | PASS | Admin frames require admin entitlement; Plus requires Plus. |
| Avatar input maximum 2 MiB | `readAvatarInputBounded`, `compressAvatar` | PASS | Streaming read stops at 2 MiB + 1 byte before bitmap decode; exact-limit and over-limit unit tests. |
| Oversized avatar files are rejected without unbounded memory reads | `readAvatarInputBounded`, `ProfileAccountScopePolicyTest` | PASS | Bounded 8 KiB streaming loop avoids `readBytes()` on arbitrarily large selected files. |
| Avatar center-cropped and resized to 512×512 | `compressAvatar` | PASS | Samples, center-crops, scales, JPEG compresses. |
| Avatar upload payload bounded | `compressAvatar` | PASS | Quality loop and 150,000-byte rejection. |
| Invalid/unavailable frame cannot be saved | `isProfileFrameAvailable`, `save` | PASS | Checked before API update. |
| Save persists then refreshes visible parent profile | `ProfileEditScreen.onSaved`, `AppNavHost.kt` parent ViewModel refresh | PASS | Refresh runs before popBackStack. |
| Cancel/back warns when draft differs | `ProfileEditScreen.leave` | PASS | Compares bio/visibility/frame/avatar. |
| System Back dismisses discard dialog instead of re-triggering leave | `BackHandler(!saving && !confirmDiscard)` | PASS | Correctly disabled while dialog is open. |
| Picker cancellation preserves previous draft | Activity result callback | PASS | Null URI does not overwrite selection. |
| Discard confirmation and save failure preserve state | `ProfileEditScreen.kt`, `ProfileEditViewModel.save` | PASS | Draft retained on failed save while route remains; process recreation is not required by original Profile Edit spec. |
| UI adapts to small phones | Scrollable form and safe spacing | NOT VERIFIED | Physical UI checks deferred. |
| Profile edit header omits notifications and uses centered horizontal logo | `ProfileEditScreen.kt` | PASS | Header source inspected. |
| Back arrow is simple white icon without round container | `ProfileEditScreen.kt` | PASS | 48dp touch box with no visual background. |
| Header has no extra explanatory subtitle | `ProfileEditScreen.kt` | PASS | Only required screen title. |
| Avatar/name/username are account data and not editable fields | `ProfileEditScreen.kt` | PASS | Only avatar, bio, visibility, frame have edit controls. |
| Upload button opens system image picker | `ActivityResultContracts.OpenDocument` | PASS | `image/*` picker. |
| Avatar selection updates preview but does not commit before Save | `selectedAvatarUri`, `ProfileEditScreen` | PASS | Draft URI is local state; save encodes payload. |
| Avatar picker cancellation preserves existing draft | Activity result callback | PASS | Null URI ignored. |
| Bio field has specified placeholder and character count | `ProfileEditScreen.kt` | PASS | Counter updates from state, max 250. |
| Visibility toggle updates title and explanatory text immediately | `ProfileEditScreen.kt` | PASS | Draft values; persisted only on Save. |
| Initial visibility comes from saved profile | `ProfileEditViewModel.load` | PASS | API/cache profile value. |
| Frame categories are Support, Plus, Admin only | `ProfileEditScreen.kt` | PASS | No extra category. |
| Admin category is hidden from non-admins | `ProfileEditScreen.kt` | PASS | `profile.isAdmin` guard. |
| Admin frames require admin rights and backend available-frame membership | `isProfileFrameAvailable` | PASS | Validated at selection and before save. |
| Hardcoded frame IDs exactly match backend frame IDs and remote asset names | `ProfileEditScreen.kt`, read-only website registry and assets | PASS | Exact support, Plus and 9 admin IDs match website backend constants and public asset filenames; local resource mapping and registry tests also match. |
| Support frames depend on available-support entitlements | `ProfileEditScreen.kt`, `isProfileFrameAvailable` | PASS | Locked when not in available list. |
| Plus frames require active Plus subscription | `ProfileEditScreen.kt`, `isProfileFrameAvailable` | PASS | `profile.isPlus` guard. |
| Frame carousel is horizontal and has no-frame option | `ProfileEditScreen.kt` | PASS | Horizontal scroll row includes null frame. |
| Locked frames show lock and are not selectable | `FrameOption`, `ProfileEditScreen.kt` | PASS | Click disabled when unavailable. |
| Selected frame changes preview only until Save | `ProfileEditViewModel.setFrame`, screen preview | PASS | Draft frame state. |
| Save button blocks repeat presses and shows loading state | `ProfileEditScreen.kt`, ViewModel | PASS | `saving` guard and spinner. |
| Save sends avatar, bio, visibility, and frame together | `ProfileEditViewModel.save` | PASS | Update request contains all changed profile fields. |
| Save failure leaves editor open and preserves draft | `ProfileEditViewModel.save` | PASS | Error state and draft retained. |
| Cancel with no changes returns without dialog | `ProfileEditScreen.leave` | PASS | Original-state comparison. |
| Cancel/back with changes asks to discard or continue | `ProfileEditScreen.leave`, AlertDialog | PASS | All changed draft fields included in comparison. |
| Confirm discard resets local draft by leaving editor | `ProfileEditScreen` | PASS | Parent route is restored; ViewModel is route scoped. |
| Buttons use wide primary/outlined styles and form scrolls vertically | `ProfileEditScreen.kt` | PASS | Source layout inspected. |
| Small-phone/font-scale layout avoids clipping and respects safe areas | `ProfileEditScreen.kt` | NOT VERIFIED | Requires screenshot/layout tests at multiple dimensions and font scales. |

## 3. Horizontal header logo

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header uses horizontal orange symbol + white YUBERA wordmark | `yubera_logo_transparent.webp`, `YuberaLogo.kt` | PASS | Asset is the project's horizontal variant. |
| Transparent WebP asset | Binary WebP inspection | PASS | VP8L alpha-is-used bit verified for asset SHA `d7d7b7dbe77f1cafee70b79389e1000107827f81`. |
| Centered and sized consistently in headers | Home/Profile/News/title screen components | PASS | Source/layout inspection. |
| Horizontal mark is left and wordmark is right with required orange/white colors | `YuberaLogo.kt`, horizontal asset | PASS | Component preserves horizontal asset ratio and source colors. |
| Horizontal logo is not recreated with text/icons and has no background container | `YuberaLogo.kt` | PASS | Single image resource. |
| Horizontal logo scales proportionally and does not stretch | `YuberaLogo.kt` | PASS | `ContentScale.Fit`. |
| Horizontal logo used consistently in Home/Catalog/My/Profile/News/Title headers | Header component references | PASS | Shared component. |
| Clipping and contrast at all supported sizes | Visual evidence absent | NOT VERIFIED | No screenshot-based viewport audit. |

## 4. Anime title detail and player

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header back action and YUBERA logo | `AnimeDetailScreen.kt` | PASS | Shared logo component. |
| Main poster/title/status/year/episode/genres and action controls | `TitleHero`, `AnimeDetailScreen` | PASS | Data-bound to catalog model. |
| Season/season-number display on anime detail | User scope decision (2026-11-29) | OUT OF SCOPE BY USER DECISION | Do not show a season label/badge and do not add a player season chooser. Preserve existing seasonNumber only in sync records. |
| Favorite and Watch Later actions | `AnimeDetailViewModel` and local library repo | PASS | Local library state. |
| Subscription for ongoing titles | `AnimeDetailScreen`, `AnimeDetailViewModel`, local library repository | PASS | Subscription is limited to ongoing title controls. |
| Subscription bound to selected voice/source ID | `AnimeSubscriptionEntity.voiceId`, Room migration 14→15, `AnimeDetailViewModel`, `EpisodeNotificationWorker` | PASS | The selected Kodik source ID is persisted locally; the worker uses only that source's episode list and never falls back to another voice. Tests cover exact voice selection and watermark reset on voice change. |
| Episode notifications use only actual episode numbers from selected Kodik voice (no fabricated gaps) | `EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes`, `EpisodeNotificationWorker`, `EpisodeNotificationPolicyTest` | PASS | Added gap-safe selection; missing/duplicate numbers are not synthesized, and baseline/source selection are tested. |
| Non-positive episode numbers are ignored by notification selection | `EpisodeNotificationPolicy.selectedVoiceReleasedEpisodes`; `EpisodeNotificationPolicyTest.releasedEpisodePolicyIgnoresNonPositiveNumbersAndDeduplicates` | PASS | Positive-number guard added; regression test covers negative/zero, duplicates, and sorted actual episodes. |

| Community and personal rating controls | `RatingSection`, `AnimeDetailViewModel` | PASS | API-backed rating state. |
| Description expands based on actual visual overflow | `onTextLayout.hasVisualOverflow` | PASS | Replaced fixed character-count heuristic. |
| Screenshots horizontal and open larger viewer | `FrameViewer` in `AnimeDetailScreen` | PASS | Up to 10 screenshots. |
| Anime/trailer modes based on availability | `AnimeDetailScreen` | PASS | Modes only shown when both sources exist. |
| Voice selection shown as dropdown | `OutlinedButton` + `DropdownMenu` | PASS | Corrected from horizontal chips. |
| Episodes selectable and display persisted progress | `EpisodeProgressPresentation`, tests, Kodik telemetry | PASS | Persisted playhead, source preference and completed marker drive episode presentation; emulator CI plus unit tests. |
| Playback progress sourced from actual player playhead | `KodikEmbedWebView`, `KodikPlaybackTelemetry.kt`, live player bundle verification | PASS | Verified live message keys for time/duration/seek/pause/end; WebView validates source/origin and persists local snapshots. Device playback QA deferred. |
| Completion persists accurately at playback threshold | `EpisodeCompletionPolicy`, `PlayerViewModel`, telemetry tests | PASS | Completion is explicit ended signal or 90% of known duration; sequential-advance inference removed. |
| Similar titles and comments/replies/likes | `relatedAnime`, `CommentsSection` | PASS | Client code supports these blocks. |
| Responsive visual details of title screen | Compose layout only | NOT VERIFIED | Needs render/screenshot comparison. |
| Main poster is large vertical and uses crop without distortion | `TitleHero` | PASS | Poster area is vertical and `ContentScale.Crop`. |
| Rating and age badges appear only when available and avoid poster center | `TitleHero` | PASS | Top-left rating, bottom-right nonblank age. |
| Localized title and optional original/romanized title are displayed | `TitleHero` | PASS | Original title hidden when unavailable. |
| Long title wraps rather than being arbitrarily truncated | `TitleHero` | PASS | Text layout supports multiple lines. |
| Favorite and Watch Later controls toggle persisted local state | `AnimeDetailViewModel`, library repository | PASS | Account-scoped Room flows. |
| Subscription control is restricted to eligible ongoing/upcoming title states | `AnimeDetailScreen`, `AnimeDetailViewModel` | PASS | Availability policy. |
| Rating block is separate and displays overall rating with star | `RatingSection` | PASS | Uses API/catalog rating. |
| User rating is 1–10 stars, saved value can be changed, and auth/loading states are shown | `RatingSection`, `AnimeDetailViewModel` | PASS | Star controls and saving/auth state. |
| Description block is omitted when empty and expands only on actual overflow | `AnimeDetailScreen` | PASS | `hasVisualOverflow` drives button. |
| Screenshot strip is horizontal, selected title-specific frames only, and up to source count | `AnimeDetailScreen` | PASS | Up to 10 from source. |
| Screenshot tap opens viewer with next/previous, close, and returns to prior scroll | `FrameViewer` | PASS | Dialog state does not reset parent scroll. |
| Video block appears only when episodes or trailer exist | `AnimeDetailScreen` | PASS | Block hidden if neither. |
| Watch Anime mode shown only when available episodes exist | `AnimeDetailScreen` | PASS | Source availability. |
| Trailer mode shown only when a real trailer is available | `AnimeDetailScreen` | PASS | YouTube ID from catalog. |
| Only one available video mode is shown without redundant mode switch | `AnimeDetailScreen` | PASS | Mode chips appear only when both modes exist. |
| Voice list contains only available Kodik sources for selected title | `AnimeDetailViewModel`, `KodikRepository` | PASS | Source list is title-bound. |
| Episode list is horizontal, selectable, and uses real episode numbers | `AnimeDetailScreen` | PASS | LazyRow with episode number keys. |
| Episode progress uses persisted playhead/completion and no time text in cards | `EpisodeProgressPresentation`, tests | PASS | Progress bar/check marker. |
| Replaying completed episode does not automatically erase completed status | `PlayerViewModel`, completion policy | PASS | Progress merge preserves completion marker. |
| Preferred source/voice and selected episode restore from local progress | `AnimeDetailScreen`, `PlayerViewModel` | PASS | Source/episode preference. |
| WebView player remains the existing player; no third-party replacement | `KodikEmbedWebView` | PASS | Existing embedded source. |
| Player completion uses actual ended event or known-duration threshold | `KodikPlaybackTelemetry`, `EpisodeCompletionPolicy` | PASS | Explicit end or 90% of known duration. |
| Exact external player resume parameter contract | `KodikResumeUrlPolicy` | NOT VERIFIED | Parameter is injected; official embed contract and physical playback confirmation are unavailable. |
| Related titles are horizontal, larger vertical cards, and include poster/rating/age/title | `RelatedAnimeCard` | PASS | Blank age badges are now omitted. |
| Related titles include genre and franchise/continuation relations, exclude current title, and hide if empty | `AnimeDetailViewModel`, tests | PASS | Local related selection. |
| No See All route/button for related titles | `AnimeDetailScreen` | PASS | No separate related route. |
| Comments block is final section and displays count when available | `CommentsSection` | PASS | Source order and count. |
| Comment input/send remains available when list is empty | `CommentsSection` | PASS | Field remains visible in empty and logged-out states; sending is disabled until Telegram session is available. |
| Comment rows display avatar, author, date, text, likes, and replies | `CommentsSection` | PASS | Threaded comments/replies. |
| Likes toggle for root and reply comments | `CommentsSection`, `AnimeDetailViewModel` | PASS | API-backed toggles. |
| Delete menu appears only for own comments/replies and confirms before deletion | `CommentHeader`, AlertDialog | PASS | Own-author check and confirmation. |
| Comments pagination/load-more and error/empty states | `CommentsSection`, `AnimeDetailViewModel` | PASS | Has-more, retry, loading, empty. |
| Title screen vertical/horizontal scroll and visual layout across viewport sizes | Compose source only | NOT VERIFIED | Screenshot/layout acceptance deferred. |

## 5. Catalog

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Catalog grid, poster and metadata | `CatalogScreen.kt`, catalog models | PASS | UI and resource references present. |
| 50-item pagination | `RemoteCatalogRepository.kt`, `CatalogPaginationPolicy` tests | PASS | Page size 50. |
| Ordering and filtering use deterministic policies | `CatalogSortOrder.kt`, pagination/filter tests | PASS | Code-level unit coverage. |
| Search and return-state restoration | `CatalogViewModel`, Nav back stack | PASS | Query/filter state held in ViewModel; return from detail retains Catalog destination state. Runtime phone QA deferred. |
| Filter panel overlays grid without shifting search/grid | `AnimatedVisibility` overlay | PASS | Layout remains over content. |
| Filter draft survives close/reopen | `CatalogViewModel.draftFilters` | PASS | Draft lives in VM. |
| Filter Reset clears both draft and applied values to defaults | `CatalogViewModel.resetDraft`, `CatalogViewModel.resetFilters`, `CatalogFilterSortTest` | PASS | Clears local filter state and displays the unfiltered catalog. No network search is triggered. |
| Filter Reset leaves overlay open | `CatalogScreen`, filter reset callback | PASS | Reset does not mutate the panel visibility state. |
| Filter Apply updates results, resets pagination to page 1 and closes panel | `CatalogViewModel.applyFilters`, `CatalogScreen` | PASS | Explicit apply path; screen resets page and scroll position. |
| Dropdowns close on outside click and selection | `DropdownMenu.onDismissRequest` | PASS | Standard menu behavior. |
| Filter open/close motion honours Reduce Motion | `rememberSystemAnimationsEnabled` | PASS | Enter/exit transitions disabled for reduced motion. |
| Press-scale feedback updates live for system Reduce Motion and snaps when motion is disabled | `YuberaPressMotion.kt`, `rememberSystemAnimationsEnabled` | PASS | Replaced one-time scale read with reactive observer for animator/transition/window scales. |
| Filter visual quality on multiple screen widths | No render evidence | NOT VERIFIED | Device QA deferred. |

| Catalog header has centered horizontal logo and notification button | `CatalogScreen.kt` | PASS | Shared header component and notification route. |
| Search field is in upper catalog area with filter button inside search block | `CatalogScreen.kt` | PASS | Search and filter toggle adjacent in same row. |
| Grid has exactly two columns on phone and symmetric side margins | `LazyVerticalGrid`, `GridCells.Fixed(2)` | PASS | Fixed two columns; grid padding and spacing. |
| Poster aspect ratio is vertical and image is not stretched | `PosterCard` | PASS | `.68` ratio and `ContentScale.Crop`. |
| Title is below poster, not overlaid on image | `PosterCard` | PASS | Separate Text after poster Box. |
| Metadata below title includes only available type/year/episode count | `catalogCardMetadata`, test | PASS | Added formatter and test for missing values. |
| Rating badge is top-left and uses title data only | `PosterCard` | PASS | Optional value; no fabricated score. |
| Age badge is top-right and hidden when blank or missing | `PosterCard` | PASS | Blank age strings are now omitted. |
| Poster and title card width matches grid cell | `contentPadding`, `homeAnimeTileWidthDp` | PASS | Width formula matches 12dp grid padding and 12dp inter-column spacing. |
| 50 titles per page and last page may contain fewer | `CatalogPaginationPolicy`, tests | PASS | 50-item policy tests. |
| Pagination displays current/available pages compactly without nonexistent pages | `PaginationNumbers`, `CatalogPaginationPolicy` | PASS | Page count drives number list and ellipses. |
| Previous/next and page-number selection work | `CatalogScreen` | PASS | Bounds checked and page scroll reset. |
| Search is limited to catalog titles and uses existing local search policy | `CatalogViewModel`, `CatalogSortOrder` | PASS | No remote search call; title variants include Russian/English/original. |
| Search supports keyboard-layout correction and deterministic priority | `searchVariants`, `searchPriority`, tests | PASS | Existing tests cover keyboard-layout correction and sort order. |
| Filter toggle is integrated in search row | `CatalogScreen` | PASS | Filter button part of search row. |
| Entire catalog card opens matching anime detail | `PosterCard`, `CatalogScreen` callback | PASS | Passes clicked `AnimeCatalogItem`. |
| Returning from title preserves catalog page and grid scroll | `rememberSaveable page`, `rememberLazyGridState`, Nav back stack | PASS | Code-level state retention. |
| Catalog tab reselect resets to page 1 and list top | `AppNavHost resetKey`, `CatalogScreen` | PASS | Reset callback clears query/sort/filter and scroll. |
| Loading, empty catalog, empty search, and refresh error are distinct | `CatalogScreen`, `CatalogViewModel` | PASS | Added loading indicator and separate empty/error messages. |
| Catalog posters are lazily loaded with placeholder and error fallback | `PosterCard`, Coil | PASS | Placeholder initial, poster image if available. |
| Adaptive width/font-scale visual clipping across supported devices | Source only | NOT VERIFIED | No screenshot/layout tests across viewport and font-scale matrix. |

## 6. Home

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Required section ordering and fixed bottom navigation | `HomeScreen.kt`, `AppNavHost.kt` | PASS | Sections/routes present. |
| Recommendation uses anime screenshot frame when available | `HomeComponents.kt` | PASS | Uses first screenshot original URL; banner/poster fallback. |
| Popular threshold and new release window | `HomeRecommendationPolicy.kt`, tests | PASS | Rating >8.5; release window 365 days. |
| Continue watching, ongoing, announcements, random and collections | `HomeViewModel`, `HomeContinueWatchingPolicyTest`, `HomeScreen` | PASS | Continue Watching includes only unfinished saved episodes/continuation points and excludes completed episodes regardless of title status; ongoing titles are surfaced in their separate category. Empty/error states and categories are implemented. |
| Refresh/cache/runtime behavior | `HomeViewModel.refresh`, `CatalogRepository` | PASS | Refresh is stale-cache aware; cached catalog remains visible with explicit offline error when refresh fails. |
| Reduce Motion | `rememberSystemAnimationsEnabled` | PASS | Home uses shared observer. |
| Visual adaptation and no clipping | Compose code only | NOT VERIFIED | No visual/device evidence. |
| Header logo is centered and notification bell is on right with unread indicator | `HomeScreen.kt` | PASS | Shared horizontal logo and unread red dot. |
| Recommendation carousel contains up to five titles and stable daily selection | `HomeRecommendationPolicy`, `HomeViewModel`, settings snapshot | PASS | Selects 5 from ranked pool, stored locally for 24 hours. |
| Recommendation center card is active/larger, side cards smaller/tilted | `HomeScreen.kt` | PASS | Center determined by viewport; scale/rotation/alpha/offset animate. |
| Recommendation carousel snaps to center and has position dots | `HomeScreen.kt` | PASS | Center snap fling and active orange dot. |
| Recommended card uses anime screenshot/still when available | `HomeComponents.kt` | PASS | First screenshot original URL, then banner/poster fallback. |
| Recommended card shows label, title, genres, and Play action | `RecommendedCard` | PASS | Source inspected. |
| Recommendations infer genre preferences only from completed episodes | `HomeRecommendationPolicy.kt` | PASS | Completion policy is used to derive watched genres. |
| Recommendations exclude fully completed titles but retain ongoing titles | `HomeRecommendationPolicy`, tests | PASS | Completed non-ongoing titles excluded; ongoing/upcoming not falsely completed. |
| New user receives general starter recommendations | `HomeRecommendationPolicy` | PASS | Empty genre history falls back to highest-rated available titles. |
| Recommendation rotation is local and no more frequent than 24 hours | `HomeViewModel`, `UserSettings` | PASS | Cached IDs and timestamp; no server request for rotation. |
| Continue Watching section has title and See All action | `HomeScreen.kt` | PASS | Opens category route. |
| Continue Watching cards are horizontal with poster and centered Play overlay | `HomeProgressCard` | PASS | Poster area and center play glyph. |
| Continue Watching cards show title, season/episode, voice, progress, and time when available | `HomeProgressCard` | PASS | Optional season/voice/time; progress bar. |
| Continue Watching contains only unfinished episodes/titles and excludes completed items | `isContinueWatchingEligible`, tests | PASS | Handles episode-completion threshold and fully completed title. |
| Continue Watching restores saved episode and preferred voice where available | `HomeScreen`, `PlayerViewModel` | PASS | Opens saved episode; player reads persisted preferred source. |
| Popular section has themed icon and See All | `HomeSectionHeader`, `HomeScreen` | PASS | Header icon and category route. |
| Popular section is limited to 20 and rating strictly greater than 8.5 | `HomeViewModel` | PASS | Filter `>8.5`, sorted rating/title, take 20. |
| Popular cards show rating/age badges and title on bottom gradient | `HomeAnimeTile` | PASS | Optional rating/age; title over gradient. |
| New releases section has themed icon, See All, and cards | `HomeScreen`, `HomeSectionHeader` | PASS | Category route. |
| New releases use 365-day date window | `HomeViewModel` | PASS | Date window anchored to current date. |
| Announcements section has themed icon and See All | `HomeScreen` | PASS | Category route. |
| Announcement cards are wider and show poster/banner, title, and announcement badge | `HomeAnnouncementTile` | PASS | 320dp horizontal card with `Анонс` pill. |
| Announcement cards show rating and age only when values exist | `HomeAnnouncementTile` | PASS | Added optional badges; no fabricated placeholders. |
| Ongoing section has themed icon and See All | `HomeScreen`, `HomeSectionHeader` | PASS | Category route. |
| Ongoing includes ongoing/airing status and next-episode metadata | `isHomeOngoing`, `HomeCategoryPolicyTest` | PASS | Added `airing/currently airing` status matching and metadata fallback. |
| Ongoing cards use standard poster, rating/age, and title format | `HomeAnimeTile` | PASS | Shared tile. |
| Random title selects only available Kodik titles and opens detail | `HomeScreen` | PASS | Filters `kodikAvailable == true`; no selection animation. |
| Random action displays cube/random accent and `Подобрать тайтл` label | `HomeScreen` | PASS | Casino/dice icon, title and subtitle. |
| Collections button opens collections route with correct label/subtitle | `HomeScreen` | PASS | `Подборки` / `Тематические коллекции`. |
| See All routes exist for Continue, Popular, New, Announcements, Ongoing | `HomeCategoryScreen`, `AppNavHost` | PASS | Category screens use appropriate lists and card type. |
| Home preserves vertical scroll state when returning | `LazyColumn` default remembered state, navigation | PASS | Source-level state; runtime route behavior covered by navigation tests. |
| Lazy lists defer image loading and keep card placeholders | `LazyColumn`, `LazyRow`, `AnimeImage` | PASS | Coil and lazy list source. |
| Empty/error states are handled without removing cached catalog | `HomeViewModel`, `HomeScreen` | PASS | Empty recommendation/continue states and refresh error message. |
| Home vertical layout and carousel/card clipping across phone sizes | Compose source only | NOT VERIFIED | No screenshot/layout test at multiple viewport sizes. |

## 7. Registration

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Uses same static login background asset | `RegistrationScreen` | PASS | Shared `yubera_login_background`. |
| Vertical logo and Registration heading | `AuthNavHost.kt` | PASS | Vertical transparent logo. |
| Telegram-blue single primary registration CTA | `TelegramActionButton("Зарегистрироваться")` | PASS | No additional form/provider. |
| Link “Или войти” routes to Telegram sign-in | Auth NavHost | PASS | Existing authorization URL with registration/sign-in route. |
| No email/password or extra auth inputs | Auth screen code | PASS | No additional inputs. |
| Existing Telegram flow used, no new endpoint | `AuthViewModel.createAuthorizationUrl("register")` | PASS | Reuses existing auth URL. |
| Low-height registration content remains accessible by scrolling | `RegistrationScreen.kt`, `BoxWithConstraints`, `verticalScroll` | PASS | Content can exceed compact viewport without being clipped. |
| Registration background is the shared static login asset with adaptive crop | `RegistrationScreen` | PASS | Same `yubera_login_background`; `ContentScale.Crop`; no animation attached to background. |
| Vertical logo uses existing brand asset with sign above wordmark | `RegistrationScreen` | PASS | Existing vertical logo resource; Fit scaling. |
| Registration heading has no explanatory subtitle | `RegistrationScreen` | PASS | Only heading text shown in the CTA column. |
| Primary CTA has exact label, Telegram-blue styling, white plane icon, and 58dp height | `TelegramActionButton` | PASS | Icon/label are centered as one Row; no “via Telegram” label. |
| Rapid registration taps are guarded while external auth is launching | `RegistrationScreen.launching` | PASS | CTA disabled while launching; state resets on lifecycle resume or launch failure. |
| “Или войти” link has a 48dp minimum touch height and routes to Telegram sign-in | `RegistrationLink`, `AuthNavHost` | PASS | Registration route points directly to SignIn; not Welcome. |
| Auth navigation Back/pop behavior returns to prior flow destination | `AuthNavHost` | PASS | Navigation stack uses popBackStack and launchSingleTop. |
| Registration visual reference match across compact phone sizes | Source only | NOT VERIFIED | Render/screenshot QA deferred per user instruction.

## 8. Vertical logo

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| File named `yubera_logo_vertical.webp` | drawable-nodpi resource | PASS | Exact asset name. |
| WebP format | RIFF/WEBP header inspected | PASS | Binary format confirmed. |
| Alpha channel is used | VP8L bitstream alpha-is-used bit | PASS | Asset SHA `73678d4373bf2c437c11708979bcd0b0ff2037ac`. |
| Correct logo only, no embedded background/extra design | Asset binary visual semantics | NOT VERIFIED | Alpha confirmed; visual content not independently rendered here. |
| Used on Splash/Welcome/Login/Registration | Resource references | PASS | Code uses vertical logo. |
| Scaling/position on supported sizes | Layout source only | NOT VERIFIED | Requires screenshots at multiple viewport sizes. |
| Vertical asset places orange symbol above white wordmark | Resource visual semantics | NOT VERIFIED | Binary alpha/format verified, but asset content not independently rendered. |
| Vertical asset contains no additional background or decorations | Resource binary visual semantics | NOT VERIFIED | Requires rendering/source reference comparison. |
| Vertical logo is used for Splash/Welcome/Login/Registration | Drawable references | PASS | All four screen references inspected. |
| Vertical logo scales proportionally with no stretching | Screen `Image` usage | PASS | Fit contentScale. |

## 9. Telegram login

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Same static background and vertical logo | `AuthSignInScreen` | PASS | Shared resources. |
| Heading and single Telegram login CTA | Auth screen | PASS | No password/social form. |
| White Telegram plane icon | `TelegramPlane` Canvas | PASS | White path. |
| Registration link routes to Registration screen | Auth NavHost | PASS | Correct target route. |
| Existing login authorization URL used | `createAuthorizationUrl("login")` | PASS | No new endpoint. |
| Back routes to Welcome | NavController popBackStack | PASS | Source verified. |
| Launch failure allows retry | `runCatching(...).onFailure { launching=false }` | PASS | Avoids stuck disabled CTA. |
| Returning from external Telegram OAuth re-enables the login/registration CTA after cancellation or failure | `AuthNavHost.kt` lifecycle observers | PASS | `ON_RESUME` resets the in-flight launch state in both screens. |
| Compact-height Telegram sign-in content remains accessible by scrolling | `AuthSignInScreen.kt`, `BoxWithConstraints`, `verticalScroll` | PASS | Content can exceed compact viewport without being clipped. |
| Visual spacing, contrast, and touch-target appearance across screen sizes | `AuthSignInScreen.kt` source | NOT VERIFIED | Code supports scrolling and semantics; screenshot comparison across viewports is deferred. |

## 10. Welcome/Login

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Exact static login background | `WelcomeScreen` | PASS | Uses shared asset. |
| Vertical YUBERA logo | `WelcomeScreen` | PASS | Uses verified vertical asset. |
| Exact slogan “Твой мир аниме в одном приложении” | `AuthNavHost.kt` | PASS | Uses main-section wording without period; acceptance summary had terminal punctuation. |
| Primary orange Login and secondary Register CTA | `WelcomeButton` | PASS | Equal width, 58dp. |
| Routes to Telegram login and registration | Auth NavHost | PASS | Correct route mapping. |
| No additional fields/providers | Auth screen code | PASS | Only two actions. |
| Static background / subtle button press only | `WelcomeScreen` and button state | PASS | Background itself does not animate. |
| Small-phone clipping/visual similarity | Source only | NOT VERIFIED | No screenshot QA. |
| Welcome screen has static background, vertical logo, and exact slogan | `WelcomeScreen` | PASS | Uses shared background/logo; slogan source inspected. |
| Welcome Login and Register actions are equal-width, primary/secondary, and full-width in content | `WelcomeButton` | PASS | 58dp buttons, primary orange and secondary outline. |
| Welcome screen has no additional fields or providers | `WelcomeScreen` | PASS | Only Login and Registration. |
| Welcome buttons use subtle press feedback, no background animation | `WelcomeScreen`, `YuberaPressMotion` | PASS | Background static; press scale follows Reduce Motion. |
| Sign-in screen has static background, vertical logo, and heading | `AuthSignInScreen` | PASS | Shared resources. |
| Telegram sign-in button is full-width, blue, and contains white plane icon | `TelegramActionButton`, `TelegramPlane` | PASS | Button style and icon source. |
| Registration link appears below CTA and routes to Register | `AuthSignInScreen`, `AuthNavHost` | PASS | Correct route. |
| Registration “Or sign in” returns to existing sign-in route without stacking duplicate routes | `AuthNavHost` | PASS | Pops to Sign-in when present; otherwise navigates from Welcome. |
| Back arrow returns to Welcome | `AuthNavHost` | PASS | Pop navigation. |
| Registration screen has static background, vertical logo, and heading | `RegistrationScreen` | PASS | Shared resources. |
| Registration CTA is full-width Telegram-blue and has white plane icon | `TelegramActionButton`, `TelegramPlane` | PASS | Shared CTA. |
| “Или войти” link below CTA routes to Telegram sign-in | `RegistrationScreen`, `AuthNavHost` | PASS | Correct route. |
| No email/password, extra social, or consent form is added in test flow | Auth screen code | PASS | User-directed test flow has no consent UI or extra inputs. |
| External OAuth CTA disables repeat launch while intent is in flight | `AuthSignInScreen`, `RegistrationScreen` | PASS | `launching` state disables button. |
| OAuth cancellation/return restores retry action | Lifecycle observer | PASS | `ON_RESUME` resets `launching`. |
| Browser/app launch failure restores retry action | `runCatching` | PASS | Failure resets state. |
| Welcome/Login/Registration compact-height content is scrollable | `BoxWithConstraints`, `verticalScroll` | PASS | Adaptive scroll added to all three screens. |
| Auth visual spacing and touch-target appearance across screen sizes | Source only | NOT VERIFIED | Screenshot/reference acceptance deferred. |

## 11. News

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Android fetches Shikimori directly | `ShikimoriNewsApi`, `RemoteNewsRepository` | PASS | No YUME backend feed dependency in news repository. |
| No YUME server DB/cron for feed | Data/API module | PASS | WorkManager scheduling is local device scheduling. |
| Request user agent and rate limit handling | `ShikimoriNewsApi`, `ShikimoriRateLimitInterceptor` | PASS | UA set; 90/min and Retry-After handling. |
| Local Room feed cache and bookmark table | `NewsDao`, `NewsBookmarkDao`, entities | PASS | Feed and saved IDs persist locally. |
| Local search and categories | `NewsViewModel`, `filterNews`/category classifier | PASS | No remote search call. |
| Manual refresh and background update | `NewsViewModel`, `NewsUpdateWorker` | PASS | Refresh and local worker present. |
| Offline feed fallback | Room Flow and error state | PASS | Cached feed remains displayed. |
| Bookmark remains available offline when full article fetch fails | `RemoteNewsRepository.setBookmarked`, `NewsDetailScreen`, `RemoteNewsRepositoryTest` | PASS | Local bookmark is persisted from cached feed metadata/summary first; full article fetch is best-effort. Detail falls back to saved summary if body is unavailable. |
| Full article detail if already cached | `observeNewsArticle`, `refreshArticle`, Room | PASS | Cached body renders immediately; detail refresh is on demand, not in feed list. |
| External URLs from HTML safe and accessible | PR changes in `RemoteNewsRepository.kt`, `NewsDetailScreen.kt`, tests | PASS | Preserves validated HTTPS links, explicit chooser action. |
| Shikimori feed payload size bounded/validated | `ShikimoriNewsPayloadLimitInterceptor.kt`, live sample `shikimori-news-payload-sample.md` | PASS (bounded) | Three-page sample measured 571,164 UTF-8 bytes; 250,000/page cap (750,003 max incl. probe). API includes bodies; field projection ignored; summaries persisted and media not prefetched. |
| Article-detail bookmark failure is reported without an uncaught ViewModel coroutine exception | `NewsDetailViewModel.toggleBookmark`, `NewsDetailViewModelTest` | PASS | Save/delete failures are caught and surfaced through the existing detail error state; tests cover failure and successful save. |
| Bookmarks update local list and persist offline | Room bookmark DAO, NewsScreen | PASS | Separate table and Flow. |
| Back navigation restores feed context | Shared NewsViewModel scoped to News back stack | PASS | Feed state remains on original nav stack. |
| Visual reference matching | Compose code only | NOT VERIFIED | No screenshot comparison. |
| News header uses shared horizontal logo and notification route | `NewsScreen`, `AppNavHost` | PASS | Header notification opens shared notifications route. |
| News title/subtitle/source label do not expose API details | `NewsScreen.kt` | PASS | Shows user-facing `Новости`, description and Shikimori only. |
| Search field has icon, placeholder, and clear action | `NewsScreen.kt` | PASS | Clear icon shown for non-empty query. |
| Bookmark navigation button opens separate local bookmarks screen | `NewsScreen.kt`, `NewsBookmarksScreen` | PASS | Separate route; not a single-article toggle. |
| Categories are All/Announcements/New Seasons/Industry/Events/Interviews | `NewsCategory` enum, `NewsScreen` | PASS | Six categories in required order. |
| Category chips use active/inactive state and horizontal scroll | `NewsScreen.kt` | PASS | FilterChip selected state; horizontalScroll. |
| Category/query changes operate on local data without network | `NewsViewModel`, `filterNews`, tests | PASS | Feed state derived from Room flows and local filters. |
| Featured selection uses freshness, title/body, image, video, and category evidence | `chooseFeaturedNews`, tests | PASS | Scored local selection; threshold; no fabricated story. |
| If no featured score qualifies, first normal row is shown without main-story label | `NewsScreen.kt`, `chooseFeaturedNews` | PASS | Null featured results in normal row list. |
| Featured card has image/fallback, gradient, category, title, summary, date, bookmark | `NewsScreen.kt` | PASS | Source inspected. |
| Feed rows show image/fallback, category, title, date, linked title, trailer tag, bookmark | `NewsScreen.kt` | PASS | Trailer badge only when videoUrl is present. |
| Card open and bookmark controls are independent | `NewsScreen.kt` | PASS | Card opens article; bookmark button separate. |
| Feed request uses public Shikimori news endpoint and sequential pages | `ShikimoriNewsApi`, `RemoteNewsRepository` | PASS | Three sequential pages, 30/page. |
| API user agent and rate-limit handling are present | `ShikimoriNewsApi`, interceptor | PASS | User-Agent and Retry-After/90-per-minute logic. |
| Request concurrency is bounded and payload/page size is limited | `ShikimoriNewsApi`, payload interceptor, sample | PASS | Sequential requests, 250KB/page cap, 3 pages. |
| Feed cache stores ID/title/summary/date/author/category/linked title/image/video/source/fetch times | `NewsArticleEntity`, repository | PASS | Room fields cover feed metadata. |
| Feed TTL is 30 minutes and manual refresh bypasses TTL | `RemoteNewsRepository.refresh`, `NewsViewModel` | PASS | Force refresh and TTL check. |
| Manual refresh button and pull-to-refresh are available | `NewsScreen.kt` | PASS | Both call refresh. |
| Background refresh is moderate, network constrained, and battery constrained | `NewsUpdateScheduler` | PASS | Unique 24h WorkManager job, CONNECTED and battery-not-low. |
| Feed refresh preserves cached full article bodies and does not prefetch full articles/media | `RemoteNewsRepository`, tests | PASS | Feed rows retain previous body and fetch detail on demand. |
| Feed replacement removes stale unbookmarked cache rows while preserving bookmarks | `NewsDao.replaceFeed` | PASS | Transaction, feed membership and bookmark-aware delete. |
| Removing bookmark deletes bookmark-only article cache but retains shared feed cache | `NewsDao`, migration 15→16, repository, tests | PASS | Added explicit `isInFeed` membership and orphan cleanup. |
| News feed query excludes bookmark-only cache rows | `NewsDao.observeFeed`, `isInFeed` | PASS | Feed Flow now filters `isInFeed=1`; bookmark-only rows remain only in bookmark/detail flows. |
| Feed TTL uses only current feed cache rows | `NewsDao.getLastFetchTime` | PASS | MAX timestamp filters `isInFeed=1`. |
| Concurrent feed refreshes are serialized and TTL rechecked inside lock | `RemoteNewsRepository.feedRefreshMutex` | PASS | Prevents manual/worker duplicate page requests. |
| Concurrent article detail refreshes are serialized and cache freshness rechecked | `RemoteNewsRepository.articleRefreshMutex`, test | PASS | Added concurrent refresh test; full article fetch is deduplicated. |
| Room migration 15→16 adds feed membership and backfills existing feed rows | `MIGRATION_15_16`, migration test | PASS | Existing feed-fetched rows are marked; detail-only rows remain false. |
| Bookmark-only cache remains offline-readable with saved article text when available | `setBookmarked`, `refreshArticle`, tests | PASS | Full body is saved when fetch succeeds; cached summary/metadata are retained and readable when full-body fetch fails. |
| Search covers title, summary/body, author, linked title, category keywords | `NewsSearch.kt`, tests | PASS | Local, case-insensitive search. |
| Search is combined with selected category and works offline | `filterNews`, tests | PASS | Category filtering before local search; saved mode remains independent. |
| Classification covers announcements, new seasons, industry, events, interviews with confidence fallback | `NewsCategory`, tests | PASS | Weak body-only mentions return ALL. |
| Trailer tag is shown only for real extracted YouTube URL | `extractNewsVideoUrl`, `NewsScreen` | PASS | No ID-based video fabrication. |
| YouTube WebView navigation is restricted to HTTPS, trusted host, standard port, exact embed path, valid ID | `isAllowedYoutubeEmbed`, `NewsVideoExtractionTest` | PASS | Added strict allowlist tests. |
| No-video articles omit player; video articles use privacy-enhanced embed | `NewsDetailScreen` | PASS | `youtube-nocookie.com`, media requires user gesture. |
| Multiple-video publication handling uses a compact selector only when needed | `NewsDetailScreen`, `videoUrlsJson`, migration 16→17 | PASS | All detected video URLs are stored locally; selector appears only when the publication has more than one video and only one WebView is active at a time. |
| Extracted video links are canonicalized and deduplicated by video ID | `extractNewsVideoUrls`, `NewsVideoExtractionTest`, `RemoteNewsRepositoryTest` | PASS | Supported YouTube watch/short/embed links normalize to canonical watch URLs; duplicates by video ID are removed; stale video links are cleared on refresh when the current body contains none. |
| Article detail shows title/date/category/author/image/body/links/video/bookmark/original source | `NewsDetailScreen` | PASS | Fields conditional when unavailable. |
| Related title opens catalog detail only when linked ID is available | `NewsDetailScreen`, `AppNavHost` | PASS | Otherwise displays non-actionable title text. |
| External publication links are normalized, HTTPS-validated, credential/port checked, and opened safely | `RemoteNewsRepository`, `NewsDetailScreen`, tests | PASS | Explicit chooser action. |
| Bookmark screen sorts by saved time and removes item immediately after delete | `NewsDao.observeBookmarked`, `NewsScreen` | PASS | DAO order savedAt descending; Flow refresh. |
| Bookmark add/remove state updates optimistically and pending removal overrides persisted IDs | `NewsViewModel.resolveBookmarkedIds`, `NewsDetailViewModelTest` | PASS | Policy test covers add, removal and mixed overrides; pending state is keyed by ID and desired boolean. |
| Empty bookmarks show explanatory state and route back to news | `NewsBookmarksScreen` | PASS | Back action to feed. |
| News states include loading, cache, error, empty feed/category/search/bookmarks, unavailable article, no image/video | `NewsScreen`, `NewsDetailScreen` | PASS | Code paths inspected. |
| Feed context (query/category/scroll) is preserved across article/bookmark routes | Shared NewsViewModel and navigation back stack | PASS | State scoped to News navigation graph; scroll remembered. |
| Re-selecting News tab follows shared reset behavior | `AppNavHost`, `NewsScreen` | PASS | Reset route callback. |
| News feed is lazy, images are cached, no full media prefetch | LazyColumn, Coil, repository | PASS | Lazy rows and on-demand media. |
| News layout/visual reference match and compact viewport behavior | Compose source only | NOT VERIFIED | Screenshot/layout acceptance deferred. |

## 12. Filter overlay

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Overlay opens from filter button without shifting grid/search | `CatalogScreen.kt` | PASS | Uses overlay visibility over existing content. |
| Open/close animation transforms button/panel | `CatalogScreen.kt`, `CatalogFilterToggle` | PASS | Button halo/icon transition and panel scale/fade are triggered together from the upper-right anchor without shifting catalog content; exact shared-contour connection is an optional visual refinement under §2 (“по возможности”). Reduced-motion disables transitions. |
| Close via X or repeated filter button | `CatalogScreen` | PASS | Explicit handlers. |
| Panel remains open on backdrop click if specified | `CatalogScreen` | PASS | Detailed TЗ says close via X/repeated button. |
| Status/type/genre/age controls | Filter panel controls | PASS | Dropdown menus; multi-genre behavior to verify against data enums. |
| Year from/to validation | `CatalogFilters`, `CatalogFilterSortTest` | PASS | Range ordering, invalid input and boundary behavior covered by unit tests. |
| Minimum rating slider | Filter panel | PASS | Slider is implemented. |
| Dropdown dismisses outside / after selection | Material3 DropdownMenu | PASS | onDismissRequest and item handlers. |
| Reset behavior contradiction (draft only vs applied too) | Filter Overlay spec §7 | PASS (clarified) | Explicit bullet requires clearing draft and applied filters; recommendation later says reset then Apply. Implemented explicit bullet: both states clear locally, panel stays open, no network search. Matrix/test follow explicit requirement. |
| Apply sets applied filter and closes | `applyFilters` and panel callback | PASS | Source verified. |
| Filter panel is anchored top-right under catalog controls and overlays content | `CatalogScreen.kt` | PASS | Panel is in overlay Box; does not move search/grid. |
| Filter panel has close button and toggle close path | `FilterPanel`, `CatalogFilterToggle` | PASS | Both close without clearing draft. |
| Closing/reopening panel retains un-applied draft filters | `CatalogViewModel.draftFilters` | PASS | Draft remains in ViewModel. |
| Status dropdown defaults to not selected and closes after selection | `SelectFilter` | PASS | Includes `Не выбрано`; selection closes menu. |
| Type dropdown defaults to not selected and closes after selection | `SelectFilter` | PASS | Includes `Не выбрано`; selection closes menu. |
| Age dropdown defaults to not selected and closes after selection | `SelectFilter` | PASS | Includes `Не выбрано`; selection closes menu. |
| Genre dropdown supports multiple selected genres and Done | `GenreFilter` | PASS | Checkbox list; selections persist until apply/reset. |
| Dropdown outside tap closes dropdown but not entire panel | `DropdownMenu.onDismissRequest` | PASS | Standard dropdown dismissal. |
| Year range supports empty lower/upper bounds and numeric-only input | `FilterPanel` | PASS | Input strips non-digits and nulls empty bounds. |
| Year range validates supported bounds and lower ≤ upper | `CatalogFilters.validate`, UI inline errors | PASS | Apply blocked with validation error. |
| Minimum rating slider covers 0.0–10.0 | `FilterPanel` Slider | PASS | 19 steps. |
| Reset clears every draft and applied filter to default | `CatalogViewModel.resetFilters`, tests | PASS | Local state only. |
| Reset leaves overlay open and does not trigger network search | `CatalogScreen`, tests | PASS | Reset callback clears year inputs and keeps panel state. |
| Apply persists selected draft, updates results, resets page/scroll, and closes panel | `CatalogScreen`, `CatalogViewModel.applyFilters` | PASS | Explicit callback sequence. |
| Empty filter/search result shows a stable empty state | `CatalogScreen` | PASS | Empty state separate from loading/error. |
| Opening/closing panel animates button and panel from common corner without layout shift | `CatalogFilterToggle`, `AnimatedContent` | PASS | Shared corner origin is approximated by coordinated halo/icon and panel scale/fade; no content shift. |
| Reduce Motion disables panel transitions | `rememberSystemAnimationsEnabled` | PASS | Enter/exit none when motion disabled. |
| Panel content scrolls within bounded height | `FilterPanel` | PASS | Max height 85% screen and scrollable controls. |
| Filter panel layout/interaction across compact widths and large font scales | Source only | NOT VERIFIED | Visual QA/screenshots across viewports deferred. |
| Accessibility/keyboard/input robustness | Catalog filter semantics, numeric keyboard and validation | PASS | Accessible button labels, numeric input and explicit error state verified in source; device QA deferred. |

## 13. Splash

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Uses vertical logo and splash background | `StartupScreen.kt` | PASS | Correct drawable resources. |
| Minimum three-second display from first visible composition | Branch `StartupScreen.kt`, `MainActivity.kt` | PASS | Measures `elapsedRealtime` from first composition and waits remaining time. |
| Keeps screen until app ready | `StartupCoordinator`, `StartupScreen` | PASS | Ready state drives callback. |
| Spinner while initializing | `StartupScreen.kt` | PASS | Animated circular indicator when motion allowed; static indicator for reduced motion. |
| Decorative orange wave/light animation | `SplashWaves` | PASS | Canvas shader implementation present. |
| Decorative motion disabled under Reduce Motion | Updated branch `StartupScreen.kt` | PASS | Infinite transition is not created when reduceMotion=true. |
| No blank/black transition frame | `StartupScreen.kt`, `AppNavHost.kt`, emulator navigation tests | PASS | Source keeps the startup surface through ready/navigation; API28/API36 navigation tests; frame-level visual QA deferred. |
| Visual mascot composition on all screen ratios | Resource and adaptive layout | PASS | Adaptive compact-height rules implemented; rendered composition and screenshot acceptance remain separately NOT VERIFIED. |
| Splash background fills screen with correct resource | `StartupScreen.kt` | PASS | Background resource used. |
| Splash logo remains centered and sized proportionally | `StartupScreen.kt`, `StartupScreenCompactHeightTest` | PASS | Compact proportional sizing implemented and runtime-tested; screenshot/visual acceptance remains separately NOT VERIFIED. |
| Splash minimum display duration is at least 3 seconds from first visible frame | `StartupScreen`, coordinator | PASS | Monotonic elapsed time. |
| Splash waits for startup readiness and does not navigate early | `StartupCoordinator`, `StartupScreen` | PASS | Ready state controls navigation. |
| Loading indicator remains visible while initialization runs | `StartupScreen` | PASS | Spinner/static reduced-motion indicator. |
| Wave lines are orange, curved, and placed in lower background | `SplashWaves` | PASS | Canvas path and gradient. |
| Wave highlight moves along the curve rather than a full-screen animation | `SplashWaves` uses `PathMeasure` and segment extraction along Bézier paths | PASS | Highlight phase advances by measured path distance; screenshot/visual acceptance remains separately NOT VERIFIED. |
| Wave motion is stopped when system Reduce Motion is enabled | `SplashWaves`, animation-scale observer | PASS | No infinite transition when disabled. |
| Splash remains visible through readiness/navigation without blank frame | `StartupScreen`, `AppNavHost`, runtime tests | PASS | Source and API28/API36 runtime evidence. |
| Splash wave/logo composition across viewport ratios | `StartupScreenCompactHeightTest`, source | PASS | Compact-height layout adaptation and 320dp/360dp runtime checks implemented; full screenshot/aspect-ratio visual acceptance remains separately NOT VERIFIED. |

## 14. My section and global color system

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Central graphite/orange/neutral color tokens | `Color.kt`, Theme | PASS | Theme token usage is established. |
| My header logo/notification and title | `MyScreen.kt` | PASS | Code present. |
| Centered 3D favorite carousel | `MyScreen.kt` | PASS | Scale/rotation/translation/blur, central and side cards. |
| Circular navigation for 1, 2 and multiple favorites | `favoriteCarouselOffsets`, policy tests | PASS | Edge wrapping and sparse states handled. |
| Swipe gesture changes center | `detectHorizontalDragGestures` | PASS | Horizontal threshold. |
| Side-card tap centers selected ID then opens | `MyScreen.kt` | PASS | Opens verified ID after short transition. |
| Rapid taps do not queue multiple opens | Updated `pendingNavigation` Job | PASS | Previous delayed navigation cancelled; selected ID rechecked. |
| Reduce Motion reduces rotation/blur and transition duration | Updated `MyScreen.kt` | PASS | Rotation 18° → 4°, blur removed, duration 260ms → 0ms. |
| Card shows rating/age/title overlay/filled red heart | `Poster` in `MyScreen.kt` | PASS | Rating/age/title/heart overlay implemented in poster component; narrow-screen visual QA deferred. |
| Remove favorite and recenter after central deletion | `MyScreen.kt` | PASS | Center updates around remaining list. |
| Removing a side favorite preserves the currently centered title | `centerIndexAfterFavoriteRemoval`, `FavoriteCarouselPolicyTest` | PASS | Adjusts center index when a removed item precedes it; central removal selects next item and wraps at the end. |
| No three-dot menu | `MyScreen.kt` | PASS | No overflow menu in Favorites block. |
| Watch Later/Subscriptions/History tiles route to separate lists | `MyScreen.kt`, `AppNavHost.kt` | PASS | Screens backed by Room list data. |
| Bottom nav My active and repeat selection resets | `AppNavHost.kt` | PASS | Reset nonce logic. |
| No clipping/vertical scroll conflict on mobile | Source only | NOT VERIFIED | Visual/device QA intentionally deferred. |
| Global graphite backgrounds and orange accent are neutral, consistent, and tokenized | Theme/color tokens | PASS | Shared colors used across screens; no purple/blue neon palette. |
| Primary text, secondary text, borders, separators, and pressed states use shared tokens | `Color.kt`, theme, components | PASS | Theme token usage. |
| My header logo centered with notifications on right and unread indicator | `MyScreen.kt` | PASS | Shared header; red unread dot when count>0. |
| My title is large, left-aligned, and separated from Favorites | `MyScreen.kt` | PASS | Source layout. |
| Favorites carousel is directly under My title and before navigation tiles | `MyScreen.kt` | PASS | LazyColumn item order. |
| Favorites header has orange heart and title; no overflow menu | `MyScreen.kt` | PASS | No three-dot control. |
| Central favorite is largest, front-facing, and centered | `Carousel`, `Poster` | PASS | Center offset 0, scale 1, rotation 0. |
| Adjacent cards are smaller, rotated, and visible on both sides | `favoriteCarouselOffsets`, `Carousel` | PASS | Up to three nearest cards for small lists; five for larger lists. |
| Far cards progressively reduce scale/rotate/blur when list has five or more items | `Carousel` | PASS | Offset-dependent scale/rotation/blur. |
| Carousel is cyclic for swipes in both directions | `favoriteCarouselOffsets`, center index math | PASS | Modular index wrapping. |
| Swipe gestures move cards continuously then settle on center | `Carousel` drag state/animations | PASS | Horizontal drag transforms live; threshold and settle. |
| Side-card tap centers first then opens that exact anime ID | `Carousel.pendingNavigation` | PASS | Delayed open checks selected ID. |
| Central card opens immediately | `Carousel` click handler | PASS | Immediate callback. |
| Delayed navigation is cancelled on subsequent taps/swipes/removals | `pendingNavigation`, `Carousel` | PASS | Added cancellation on drag start/cancel, central tap and removal. |
| Carousel state and navigation use anime IDs rather than title-only/index-only identity | `Carousel`, `MyScreen` | PASS | Selected ID rechecked before delayed open. |
| Small favorite counts render without fake posters or duplicate broken positions | `favoriteCarouselOffsets`, empty state, tests | PASS | 0, 1, 2, 3, 4, and 5+ policy paths tested. |
| Poster card is vertical and central/sides preserve aspect ratio | `Poster` | PASS | Fixed poster ratio and scaled transforms. |
| Poster shows rating and nonblank age badge | `Poster` | PASS | Blank age strings hidden. |
| Poster title is inside bottom gradient, white, limited, and ellipsized | `Poster` | PASS | Bottom overlay and gradient. |
| Favorite heart is filled red and removes title | `Poster`, `MyViewModel.removeFavorite` | PASS | Red heart action. |
| Removing central favorite selects adjacent card and wraps at end | `centerIndexAfterFavoriteRemoval`, tests | PASS | Policy tests central removal and wrap. |
| Removing a side favorite preserves current central favorite | `centerIndexAfterFavoriteRemoval`, tests | PASS | Center index shifts only if deleted item was before center. |
| Removing last favorite transitions to compact empty state with add hint | `MyScreen.kt` | PASS | Empty state text, no fake posters. |
| Favorites loading/error states use skeleton/retry and poster fallback | `MyScreen.kt`, `MyViewModel` | PASS | Skeleton and retry, fallback initials. |
| Watch Later/Subscriptions/History tiles have correct orange icons, white titles, gray subtitles, arrows | `Tile`, `MyScreen` | PASS | Shared tile component. |
| Tiles are wide, rounded graphite, outlined, and whole-tile clickable | `Tile` | PASS | Card onClick and press feedback. |
| Each tile opens the corresponding separate list route | `MyScreen`, `AppNavHost` | PASS | Watch later/subscriptions/history route. |
| Bottom navigation is shared, My is active orange, other tabs neutral | `AppNavHost` | PASS | Shared nav. |
| Re-selecting My resets to initial state/top | `AppNavHost`, `MyScreen` | PASS | Reset key clears scroll and center. |
| Reduce Motion removes long carousel transitions/rotation/blur and press feedback is reactive | `Carousel`, `YuberaPressMotion` | PASS | 0 duration, reduced transform; global observer. |
| Small viewport and vertical scroll do not clip carousel or overlap bottom navigation | Source only | NOT VERIFIED | Screenshot/layout QA across compact widths is deferred. |

## Cross-document audit closure

1. **Voice-specific episode notifications — PASS (Android-local):** the selected Kodik source/voice ID is persisted locally; the worker polls that source's episode list only and does not fall back to title-level counts. The existing website API does not sync voice IDs across platforms; cross-device voice sync is not specified in the Android TЗ.
2. **True playback progress/completion — PASS (code-level):** verified the live Kodik player bundle's time, duration, seek, pause, start and ended message keys; the WebView wrapper validates iframe source and HTTPS origin, saves seek/pause snapshots locally, throttles remote sync and uses explicit end/90% completion. Device playback QA is deferred.
3. **Shikimori news payload — PASS (bounded):** three pages sampled; responses total 571,164 UTF-8 bytes uncompressed. `fields=` projection was ignored; list endpoint includes body. Each response is hard-limited to 250,000 bytes, summaries are 600 characters, full detail is fetched on demand, and media is not prefetched. This upstream body field remains an external bandwidth limitation.
4. **Logo transparency — PASS:** horizontal and vertical WebP VP8L alpha-used bits verified; see `assets-alpha-verification.md`.
5. **Visual screenshot acceptance / physical-phone QA — DEFERRED by user:** code-level layouts and animation paths are audited; screenshot/reference comparison and physical-phone QA remain intentionally deferred until the remaining future app specifications are complete. The filter overlay uses synchronized button glow/icon and panel scale/fade from the upper-right anchor; exact shared geometry is treated as optional per the original §2 wording.
## Validation evidence

- Original main baseline Run #671 on SHA `1450c7717d0d324eab39fec2a7c7d560eb85541c`: 3/3 jobs passed.
- PR #18 contains the fixes and code-level tests for profile counters/covers, actual Kodik telemetry and completion, Catalog filter animation/responsive height, bounded news payloads, and local voice-specific notifications.
- Run #794 on SHA `d9d264bf817c8254a6c0f606e240f97a79ed5d47` passed all 3 jobs; it predates later changes.
- Run #808 failed compilation because the avatar bounded-read `const val` was placed inside the ViewModel; fixed by moving the helper and constant to top-level.
- Run #809 on SHA `778d3ac8259d0fe53f6d52f851743c3567761e3b` passed all 3 jobs after the avatar fix.
- Run #820 failed compilation because the multi-video extractor returned `Sequence<String>` instead of `List<String>`; fixed by materializing the sequence with `toList()` and using Kotlin Serialization for JSON.
- Run #864 on SHA `eae479474f1762172b5036b4b51dd568a1300364` passed all 3 jobs: build/resources/lint/unit tests, navigation runtime tests API 28 and API 36. It includes notification episode-number validation. The title screenshot viewer was subsequently changed to near-full-height; CI is running on the new head.
- Passing CI alone is not proof of specification compliance; the matrix records source evidence and tests.
- Physical phone QA and screenshot reference comparison are deferred as requested.

## Player/WebView integration — re-audit after user clarification (2026-11-29)

The user clarified the intended player architecture: Android embeds the existing website/Kodik player in a WebView. The website repository is read-only except for explicitly necessary Android synchronization work; no website design or user-facing feature changes are authorized. Physical-device QA remains deferred until all 14 specifications and additional user-provided specifications are complete.

| Requirement | Android evidence | Website evidence (read-only inspection) | Status | Acceptance boundary |
|---|---|---|---|---|
| Embedded player is WebView using existing Kodik/site source; do not build a native player | `AnimeDetailScreen.kt` embeds `KodikEmbedWebView`; `PlayerScreen.kt` uses Android `WebView` and wraps the source in an iframe | `src/routes/anime.$animeId.tsx` creates an iframe for the returned Kodik episode URL | PASS | Code-level architecture verified; device playback deferred |
| Voiceover selector is a dropdown and only available sources are listed | Title screen uses `OutlinedButton` + `DropdownMenu` from `state.availableSources` | `/api/kodik` returns source/translation list | PASS | Source code evidence; live interaction/device QA deferred |
| Episode selector is a horizontal list of actual episode entries | `AnimeDetailScreen.kt` uses `LazyRow` with selected-source episodes | API returns sorted episode entries; current response includes season data only for WorldArt imports | PASS | Code-level; actual playback deferred |
| Episode progress indicators and completed state | `EpisodeProgressPresentation.kt` + `EpisodeProgressCard`; tests cover completed/full bar, current progress, future zero progress | Website progress uses per-episode records and completion markers | PASS | Automated policy tests; device rendering deferred |
| Resume position is passed to the existing WebView player | `buildKodikResumeUrl`, `PlayerScreen`, website `/anime/:id` route | PASS (source-level) | Android restores saved unfinished position and appends `start_from` seconds; connected website uses the same parameter. Actual Kodik playback/resume is reserved for user's final physical-phone acceptance. |
| Player progress telemetry is accepted only from iframe and trusted origin | Wrapper checks iframe source and HTTPS trusted host; parses time, duration, seek, pause, start and end events | Website route validates iframe source/origin and uses the same Kodik event protocol | PASS | Protocol/code evidence documented; playback integration not device-tested |
| Local progress and remote sync are saved with throttling and completion handling | `AnimeDetailViewModel.recordPlaybackSnapshot`; 5-second local delta threshold, remote sync throttle, completion on explicit end event; existing repository persistence | Website has its own playback-progress local-storage implementation and API progress sync | PASS | Code-level; end-to-end device and cross-client synchronization deferred |
| Fullscreen and orientation/back handling | `KodikEmbedWebView` uses `WebChromeClient`, custom fullscreen dialog, sensor landscape, restores previous orientation and handles Back | Existing web iframe supports fullscreen | PASS | Code-level; physical device QA deferred |
| Player navigation is constrained to trusted HTTPS hosts; no unsafe file/content access | WebView settings disable file/content access, mixed content, multi-window and JS auto-window; URL policy checks trusted hosts | Website `/api/kodik` validates player URL host/protocol | PASS | Security/code evidence; device QA deferred |

### Resume contract clarification

The original title-screen specification explicitly requires the existing embedded WebView player; no native player replacement is needed. Android restores saved progress and passes it through `start_from` seconds, matching the existing website route. This is PASS at source/integration level. The website notes that Kodik may ignore `start_from` on some player versions; the user will verify real playback/resume on a physical phone during final acceptance. No website changes were made during this inspection.

### Related unresolved integration items

- Season UI is explicitly out of scope by user decision. Do not add an anime-detail season badge or a player season selector; do not infer ordinals. Preserve existing progress/library sync seasonNumber fields only.
- This inspection was read-only in the website repository. No website files, migrations, deployment, user-facing behavior, or design were changed.


## Atomic re-check — original title-screen specification (document 4)

The original source `YUBERA_ТЗ_Экран_тайтла.txt` was re-read directly from `Архив 2.zip`. This table adds finer-grained criteria beyond the existing 51 tracked checks. It does not replace source-line atomization for the other 13 documents.

| ID | Atomic criterion from source | Android evidence | Status | Evidence boundary / notes |
|---|---|---|---|---|
| TITLE-01 | Screen opens for selected catalog title from app destinations | Nav route and `AnimeDetailScreen` | PASS | Code-level route |
| TITLE-02 | Dark theme with no title-page banner/background image | Compose theme and screen surfaces | PASS | Code-level; visual comparison deferred |
| TITLE-03 | Thin neutral surfaces, light primary text, gray secondary text, orange/coral accent | Theme tokens and screen components | PASS | Code-level; visual comparison deferred |
| TITLE-04 | Rounded cards and restrained accent usage | Compose shapes/surfaces | PASS | Visual acceptance deferred |
| TITLE-05 | Whole title page vertically scrolls | `AnimeDetailScreen` verticalScroll | PASS | Code-level |
| TITLE-06 | Header has Back and YUBERA logo only | Header row | PASS | Code-level |
| TITLE-07 | Back returns to previous destination | Navigation callback | PASS | Code-level route |
| TITLE-08 | Poster is vertical, large, title-specific, cropped without distortion | `TitleHero` | PASS | Source/layout evidence; visual acceptance deferred |
| TITLE-09 | Rating badge appears on poster only when rating exists | `TitleHero` | PASS | Code-level |
| TITLE-10 | Age badge appears only when nonblank age rating exists | `TitleHero` | PASS | Code-level |
| TITLE-11 | Badges avoid poster center | Top-left rating, bottom-right age | PASS | Code-level placement; visual acceptance deferred |
| TITLE-12 | Localized title is displayed | `TitleHero` | PASS | Code-level |
| TITLE-13 | Original/romanized title is optional and hidden when absent | `TitleHero` | PASS | Code-level |
| TITLE-14 | Long title wraps without arbitrary one-line truncation | Compose title Text | PASS | Code-level |
| TITLE-15 | Status, kind, year, episode total, aired count and genres show only when available | `TitleHero` / `MetaPill` | PASS | Code-level |
| TITLE-16 | Season/season-number metadata shown when source provides it | User explicitly removed season display from anime information screen; no season picker in player | OUT OF SCOPE BY USER DECISION | Excluded from acceptance denominator. Preserve existing seasonNumber only in progress/library sync; do not add season UI. |
| TITLE-17 | Favorite action adds/removes and reflects state | `AnimeDetailViewModel` / library repo | PASS | Code-level and policy tests |
| TITLE-18 | Watch-later action adds/removes and reflects state | `AnimeDetailViewModel` / library repo | PASS | Code-level and policy tests |
| TITLE-19 | Subscribe action is restricted to eligible ongoing titles | `AnimeDetailScreen` state condition | PASS | Code-level |
| TITLE-20 | Subscription dialog lists available voices and binds subscription to selected source | Subscription UI / repository / worker | PASS | Code-level and existing tests |
| TITLE-21 | Rating block is below hero/actions and shows aggregate number/star without “Average rating” wording | `RatingSection` | PASS | Code-level |
| TITLE-22 | Rating scale has exactly 10 selectable stars | `RatingSection`, values 1..10 | PASS | Code-level |
| TITLE-23 | Selected stars and existing saved rating are displayed; user can change it | `RatingSection` | PASS | Code-level |
| TITLE-24 | Rating save errors/loading are represented | `RatingSection` / ViewModel | PASS | Code-level |
| TITLE-25 | Description is hidden if absent | Screen condition | PASS | Code-level |
| TITLE-26 | Description preview is limited and expands/collapses | Screen state and TextButton | PASS | Code-level |
| TITLE-27 | Expand button is hidden when no overflow and short text | Text layout overflow state | PASS | Code-level |
| TITLE-28 | Screenshots are title-specific, horizontal and source-provided | Catalog screenshot data / LazyRow | PASS | Code-level |
| TITLE-29 | Screenshot strip does not add an “All frames” action or separate route | Screen | PASS | Code-level |
| TITLE-30 | Frame opens near-full-height enlarged viewer with next/previous, close and prior strip position preserved | `FrameViewer`: Dialog surface uses 92% available height; image area expands to remaining space with `ContentScale.Fit` | PASS | Code-level; physical gesture QA deferred |
| TITLE-31 | Video block is hidden when neither episodes nor trailer exists | `AnimeDetailScreen` condition | PASS | Code-level |
| TITLE-32 | Anime and trailer mode controls appear only when both modes are available | Screen mode condition | PASS | Code-level |
| TITLE-33 | Anime mode shows voiceover dropdown with only available sources | `OutlinedButton` + `DropdownMenu` | PASS | Code-level |
| TITLE-34 | Episode list is horizontal and uses actual episode numbers | `LazyRow` and `EpisodeProgressCard` | PASS | Code-level |
| TITLE-35 | Selected episode has visible selected state | `EpisodeProgressCard` | PASS | Code-level |
| TITLE-36 | Episode card has progress bar and no elapsed/remaining time labels | `EpisodeProgressCard` | PASS | Code-level |
| TITLE-37 | Completed episodes display checkmark and preserve completion when replayed | Progress policy/ViewModel | PASS | Code-level and tests |
| TITLE-38 | Progress updates from player telemetry and persists | WebView telemetry / ViewModel / repository | PASS | Code-level; device playback deferred |
| TITLE-39 | Resume position is passed to the existing WebView player | `buildKodikResumeUrl`, `PlayerScreen`, website `/anime/:id` route | PASS (source-level) | Android restores saved unfinished position and appends `start_from` seconds; connected website uses same parameter. Real Kodik playback/resume is reserved for user's final physical-phone acceptance. |
| TITLE-40 | Embedded player uses existing WebView/source, not a replacement native player | `KodikEmbedWebView` | PASS | Architecture verified |
| TITLE-41 | Trailer mode hides voiceover/episode selectors and uses YouTube | `YoutubeTrailer` | PASS | Code-level |
| TITLE-42 | Trailer mode is hidden if trailer unavailable | Screen condition | PASS | Code-level |
| TITLE-43 | Related titles follow video, are horizontal larger vertical cards | `RelatedAnimeCard` | PASS | Code-level; visual acceptance deferred |
| TITLE-44 | Related title card shows poster, optional rating/age, title | `RelatedAnimeCard` | PASS | Code-level |
| TITLE-45 | Related selection combines franchise/relations and genre similarity, excludes current title | `AnimeRelatedPolicy` / repository | PASS | Unit tests |
| TITLE-46 | No separate “All related” route/button; empty related block hidden | Screen | PASS | Code-level |
| TITLE-47 | Comments is final main block and count shown when available | Screen order / `CommentsSection` | PASS | Code-level |
| TITLE-48 | Comment input and send remain visible when empty; send gated by auth | `CommentsSection` | PASS | Code-level |
| TITLE-49 | Root comment rows include author avatar/name/date/body/likes | `CommentsSection` / `CommentHeader` | PASS | Code-level |
| TITLE-50 | Like toggles current user's root/reply likes | ViewModel/API | PASS | Code-level |
| TITLE-51 | Own comments/replies only show delete action and deletion confirmation | `CommentHeader` + AlertDialog | PASS | Code-level |
| TITLE-52 | Foreign comments do not show owner actions | `CommentHeader` owner predicate | PASS | Code-level |
| TITLE-53 | Empty comments state still leaves input available | `CommentsSection` | PASS | Code-level |
| TITLE-54 | Loading, retry, paging and empty states are present | `CommentsSection` / ViewModel | PASS | Code-level; paging is “show more”, not an “all comments” page |
| TITLE-55 | Missing poster metadata, original title, description, frames, video modes, related items and ratings do not create empty placeholders | Screen conditions | PASS | Code-level |
| TITLE-56 | Loading avoids abrupt content layout and uses coherent loading state | Screen/ViewModel | PARTIAL | ViewModel now holds loading until catalog refresh/check completes, distinguishes refresh failure from not-found, and offers retry; automated verification and screenshot/layout stability remain pending |
| TITLE-57 | Horizontal strips do not break vertical scrolling and compact-width layout | Compose scroll containers | NOT VERIFIED | Screenshot/layout QA is explicitly deferred |
| TITLE-58 | Metadata wraps; controls remain readable and touchable at supported sizes | Compose source | NOT VERIFIED | Multi-viewport/font-scale QA deferred |

### Current title-screen atomization result

- 58 additional atomic criteria created for document 4.
- 54 PASS, 2 PARTIAL, 2 NOT VERIFIED (code-level status only; counts do not imply visual/device acceptance).
- Season UI is out of scope by explicit user decision: no season badge on anime information screen and no season selector in player. Do not infer ordinal values. Preserve existing seasonNumber in sync records only.
- Resume is PASS at source level: Android and website pass `start_from` to the existing Kodik WebView player. Actual provider playback/resume is a user-owned final physical-device check, not an implementation blocker.
- Device and visual acceptance remain deferred by the user.


## Atomic re-check — original profile-edit specification (document 2)

The source `YUBERA_Profile_Edit_TZ.txt` was re-read directly from `Архив 2.zip`. Website profile-frame registry and asset filenames were inspected read-only. The previously NOT VERIFIED frame-ID criterion is now PASS based on exact string matches across Android registry, website backend constants, website asset filenames and Android local resource mapping.

| ID | Atomic criterion | Evidence | Status | Acceptance boundary |
|---|---|---|---|---|
| EDIT-01 | Changes are drafts until explicit Save | ViewModel draft state and `save()` | PASS | Code-level |
| EDIT-02 | Header logo centered | Header Row/Box | PASS | Visual comparison deferred |
| EDIT-03 | No notification bell in edit header | Header implementation | PASS | Code-level |
| EDIT-04 | Title “Редактирование профиля” present; no explanatory subtitle | Screen header | PASS | Code-level |
| EDIT-05 | Back arrow is left-aligned, simple, without round background | 48dp clickable Box with arrow icon; no background shape | PASS | Visual QA deferred |
| EDIT-06 | Back returns to prior screen when unchanged | `leave()` / dirty-state comparison | PASS | Code-level |
| EDIT-07 | Back/system Back/Cancel with changes asks confirmation | `BackHandler`, AlertDialog | PASS | Code-level; device interaction deferred |
| EDIT-08 | Confirmation can continue editing or discard and leave | AlertDialog buttons | PASS | Code-level |
| EDIT-09 | Current avatar plus selected frame displayed | Avatar preview Box | PASS | Code-level |
| EDIT-10 | Name and Telegram username shown, not editable | Profile data Text only | PASS | Code-level |
| EDIT-11 | Avatar upload is separate button labelled “Загрузить” | OutlinedButton | PASS | Code-level |
| EDIT-12 | Button opens system image picker | `OpenDocument` launcher with image MIME | PASS | Code-level; picker runtime deferred |
| EDIT-13 | Original input capped at 2 MiB before decode | Bounded stream helper and tests | PASS | Automated tests |
| EDIT-14 | Selected image preview updates before Save | `selectedAvatarUri` state | PASS | Code-level |
| EDIT-15 | Selected avatar not committed until Save | Update request only in `save()` | PASS | Code-level |
| EDIT-16 | Bio card and exact placeholder | `BasicTextField`, “Расскажите о себе” | PASS | Code-level |
| EDIT-17 | Bio capped at 250 characters | `setBio(value.take(250))` | PASS | Code-level and tests/evidence |
| EDIT-18 | Counter appears in block header and updates | `${state.bio.length} / 250` | PASS | Code-level |
| EDIT-19 | Bio persists only on Save | Draft state/request | PASS | Code-level |
| EDIT-20 | Public/private is one compact toggle block, not two choice cards | Single Card + Switch | PASS | Code-level |
| EDIT-21 | Public title and search/view explanation match intent | Screen text | PASS | Code-level |
| EDIT-22 | Private title and explanation describe hidden from search/view | Screen text | PASS | Code-level |
| EDIT-23 | Toggle text changes immediately but only persists on Save | Draft visibility state | PASS | Code-level |
| EDIT-24 | Initial visibility loaded from account state | Remote profile/cache state initialization | PASS | Code-level |
| EDIT-25 | Frame card has title and explanatory text | Frame card | PASS | Code-level |
| EDIT-26 | Categories are Support, Plus, Admin; Admin only visible to admin | Category row conditional | PASS | Code-level |
| EDIT-27 | Admin frames require verified admin rights and backend entitlement | `isProfileFrameAvailable` and API validation | PASS | Tests and code-level |
| EDIT-28 | Frame cards are horizontally scrollable and show image/title/condition/state | FrameOption row | PASS | Code-level; visual QA deferred |
| EDIT-29 | “Без рамки” option exists and is selectable | Null frame card | PASS | Code-level |
| EDIT-30 | Locked frames show lock and cannot be selected | FrameOption disabled click/lock | PASS | Code-level |
| EDIT-31 | Support frames are entitlement-driven and permanent after unlock | Backend profile contract and entitlement policy | PASS | Website code inspected read-only; Android consumes entitlement list |
| EDIT-32 | Plus frames require active Plus | `profile.isPlus` and API policy | PASS | Code-level |
| EDIT-33 | Frame IDs match website server registries and asset names | Android + website backend lists/assets | PASS | Read-only cross-repository exact-name comparison |
| EDIT-34 | Selected frame changes preview, not saved state | Draft frame + preview | PASS | Code-level |
| EDIT-35 | Only available frames can be selected/saved | UI guard and ViewModel save guard | PASS | Code-level and tests |
| EDIT-36 | Save button is wide, orange, and labelled “Сохранить изменения” | Button + YuberaPrimary | PASS | Source style; screenshot QA deferred |
| EDIT-37 | Cancel button is wide, neutral outline | OutlinedButton | PASS | Source style; screenshot QA deferred |
| EDIT-38 | Save sends avatar, bio, visibility and frame | `YuberaProfileUpdateRequest` | PASS | Code-level |
| EDIT-39 | Successful save refreshes profile cache and returns | ViewModel save flow | PASS | Code-level |
| EDIT-40 | Save failure leaves editor open and draft intact with understandable error | Exception/error state | PASS | Code-level |
| EDIT-41 | Saving disables repeated save and shows progress | `saving` guard + CircularProgressIndicator | PASS | Code-level |
| EDIT-42 | Cancel with no changes exits without confirmation | Dirty-state check | PASS | Code-level |
| EDIT-43 | Cancel with changes allows discard confirmation | `leave()` / AlertDialog | PASS | Code-level |
| EDIT-44 | Discard resets local changes by leaving; successful save clears dirty state | Navigation + refreshed state | PASS | Code-level |
| EDIT-45 | Graphite dark surfaces, orange accents, light text, moderate contrast, no neon overload | Theme and source styles | PASS | Code-level; visual comparison deferred |
| EDIT-46 | Screen vertically scrolls and actions remain reachable after frame block | VerticalScroll + action row | PASS | Code-level; viewport QA deferred |
| EDIT-47 | Layout adapts to phone width without clipping/overflow | Compose layout | NOT VERIFIED | Screenshot/layout QA deferred |
| EDIT-48 | Text, cards, controls and spacing match approved reference | Source/layout only | NOT VERIFIED | Screenshot comparison explicitly deferred |
| EDIT-49 | Name/username editing and extra frame categories are not added | Screen controls/categories | PASS | Code-level |

### Current profile-edit atomization result

- 49 additional atomic criteria.
- 47 PASS, 2 NOT VERIFIED (visual/device acceptance only).
- The frame registry mismatch concern is resolved by read-only cross-repository verification; exact frame IDs, server lists, assets and Android resource mapping match.
- No website changes were made.


## Atomic re-check — original personal-profile specification (document 1)

The source `YUBERA_Android_Profile_TZ.txt` was re-read directly from `Архив 2.zip`. The backend XP calculation was also inspected read-only in `src/data/yubera-community.server.ts`: progress is clamped to 0–100 using current/next level thresholds. This resolves the previous XP percentage semantics NOT VERIFIED item to PASS at source-contract level; live production response remains untested.

| ID | Atomic criterion | Android/backend evidence | Status | Acceptance boundary |
|---|---|---|---|---|
| PROF-01 | Profile screen uses the approved dark graphite theme and neutral surfaces | ProfileScreen/theme tokens | PASS | Code evidence; screenshot QA deferred |
| PROF-02 | Centered horizontal YUBERA logo in header | ProfileScreen header | PASS | Code-level |
| PROF-03 | Notification bell at top right | ProfileScreen | PASS | Code-level |
| PROF-04 | Unread notifications show compact indicator/count per app style | Unread count state and dot | PASS | Code-level |
| PROF-05 | Header title is “Профиль” below logo | Screen Text | PASS | Code-level |
| PROF-06 | Profile main block follows header/title | Screen order | PASS | Code-level |
| PROF-07 | Avatar is circular and uses Telegram/account image when available | Avatar fallback chain | PASS | Code-level |
| PROF-08 | Fallback avatar appears when no image is available | AccountCircle fallback | PASS | Code-level |
| PROF-09 | Selected frame overlays avatar and is hidden if absent/unavailable | Frame resource policy and Box | PASS | Code-level; visual comparison deferred |
| PROF-10 | Display name is prominent and not combined with support status | Profile name Text | PASS | Code-level |
| PROF-11 | Name fallback uses current account/profile data | ProfileScreen fallback chain | PASS | Code-level |
| PROF-12 | Active Plus displays compact orange/accent text badge without crown | ProfileScreen PLUS Text | PASS | Code-level |
| PROF-13 | Plus badge is hidden when subscription inactive | profile.isPlus condition | PASS | Code-level |
| PROF-14 | Username appears beneath name, smaller and muted, only if available | ProfileScreen | PASS | Code-level |
| PROF-15 | Bio is compact and omitted when blank | ProfileScreen | PASS | Code-level |
| PROF-16 | Bio preview is capped at 3 lines and overflow is detected | Text layout callback | PASS | Code-level |
| PROF-17 | Overflow bio indicates expansion and opens full bio bottom sheet | Clickable bio/Read full | PASS | Code-level |
| PROF-18 | Full bio sheet scrolls and dismisses by X/outside/swipe/system Back | ModalBottomSheet | PASS | Framework/code evidence; physical gesture QA deferred |
| PROF-19 | Edit button is pencil-only, compact and accessible | 44dp IconButton | PASS | Code-level |
| PROF-20 | Profile edit opens existing route | Navigation callback | PASS | Code-level |
| PROF-21 | XP and support status occupy one combined card | ProfileLevelSupportCard | PASS | Code-level |
| PROF-22 | Level icon, level number and official current title are displayed | ProfileLevelSupportCard | PASS | Code-level |
| PROF-23 | Support icon/heading and current support title are displayed | ProfileLevelSupportCard | PASS | Code-level |
| PROF-24 | Support card excludes donation totals/history/financial amounts | ProfileLevelSupportCard | PASS | Code-level |
| PROF-25 | XP progress bar is orange filled with neutral track | ProfileLevelSupportCard/theme | PASS | Code-level; visual comparison deferred |
| PROF-26 | Progress percentage is interpreted as 0–100 between level thresholds | Android DTO plus website xpState source | PASS | Read-only backend contract confirms percentage semantics; production/live response not tested |
| PROF-27 | Total XP and next threshold are shown where applicable | ProfileLevelSupportCard | PASS | Code-level |
| PROF-28 | Remaining XP to next level is shown | ProfileLevelSupportCard | PASS | Code-level |
| PROF-29 | Maximum level has distinct state instead of remaining-to-next | ProfileLevelSupportCard | PASS | Code-level |
| PROF-30 | Counters are three compact equal cards: collections, titles, likes | ProfileCounter row | PASS | Code-level; screenshot QA deferred |
| PROF-31 | Collection count includes public and private existing collections | ProfileCounterPolicy + tests | PASS | Code-level/test evidence |
| PROF-32 | Title count sums collection items, counting duplicate title additions across collections | ProfileCounterPolicy + tests | PASS | Code-level/test evidence |
| PROF-33 | Likes counter sums public collection likes and excludes private likes | ProfileCounterPolicy + tests | PASS | Code-level/test evidence |
| PROF-34 | Counter values refresh from current collection response | Profile screen response binding | PASS | Code-level |
| PROF-35 | My Collections heading and All Collections action exist | ProfileScreen | PASS | Code-level |
| PROF-36 | Collection cards use horizontal swipe carousel, with partial next card implied by sizing | HorizontalScroll row, 210dp card | PASS | Code-level; visual acceptance deferred |
| PROF-37 | Collection cover is selected only from title IDs belonging to that collection | chooseCollectionCover | PASS | Policy tests |
| PROF-38 | Empty collection uses neutral placeholder, not unrelated catalog poster | ProfileCollectionPoster fallback | PASS | Code-level |
| PROF-39 | Unavailable cover is replaced from remaining collection entries | Cover policy | PASS | Policy tests |
| PROF-40 | Cover rotation is at most hourly per collection and avoids immediate repeat | SharedPreferences cover ID/time + policy | PASS | Policy tests |
| PROF-41 | Cover selection is local; no special server task/worker/request is created | Local policy and preferences | PASS | Code-level |
| PROF-42 | Selected cover ID/time persists locally and offline fallback retains cached selection | SharedPreferences and poster fallback | PASS | Code-level; offline runtime deferred |
| PROF-43 | Cover selection is independent per collection | Preference keys include collection ID | PASS | Code-level |
| PROF-44 | Collection card has dark bottom gradient and title inside poster | ProfileScreen card overlay | PASS | Code-level; visual QA deferred |
| PROF-45 | Long collection title wraps up to 3 lines and truncates reasonably | Text maxLines/ellipsis | PASS | Code-level |
| PROF-46 | Collection privacy is data-driven with globe/lock and Public/Private text | Collection card | PASS | Code-level |
| PROF-47 | Collection like icon and count are shown; no overflow menu | Collection card | PASS | Code-level |
| PROF-48 | Collection card opens collection detail; tap target separated from horizontal scroll | Card onClick | PASS | Code-level; gesture QA deferred |
| PROF-49 | Friends destination card appears below collections | ProfileDestinationCard | PASS | Code-level |
| PROF-50 | Legal Information destination card appears below Friends | ProfileDestinationCard | PASS | Code-level |
| PROF-51 | About Project card displays installed app version, not hardcoded sample | BuildConfig.VERSION_NAME | PASS | Code-level |
| PROF-52 | All three destination cards are compact horizontal cards with icon/title/description/arrow | ProfileDestinationCard | PASS | Code-level; visual QA deferred |
| PROF-53 | Bottom navigation uses shared app design and Profile is selected | AppNavHost | PASS | Code-level |
| PROF-54 | Re-tapping Profile resets scroll and child state to initial profile position | AppNavHost reset nonce and ProfileScreen scroll | PASS | Code-level |
| PROF-55 | Returning from child route restores profile and previous scroll position | Navigation saved-state behavior | PASS | Code-level; runtime QA deferred |
| PROF-56 | Profile page has no admin panel, admin links or hidden admin actions | ProfileScreen route | PASS | Code-level |
| PROF-57 | Loading, empty collections, offline/cache, error and retry states are implemented | ProfileScreen/ViewModel | PASS | Code-level; network runtime deferred |
| PROF-58 | Responsive layout avoids clipping and whole-page horizontal scrolling at phone widths | Compose source only | NOT VERIFIED | Screenshot/layout matrix deferred per user |
| PROF-59 | Exact approved spacing, sizing, contrast and card appearance match reference | Source only | NOT VERIFIED | Screenshot comparison deferred per user |
| PROF-60 | Touch targets, large font scales and accessibility appearance are validated across devices | Source/semantics only | NOT VERIFIED | Physical and multi-viewport QA deferred per user |

### Current profile-screen atomization result

- 60 additional atomic criteria.
- 57 PASS, 3 NOT VERIFIED (visual/device acceptance only).
- XP progress semantics are now source-contract verified; Android maps percentage to the correct fraction.
- The original 451 tracked table rows remain a separate progress summary; the 60 atomized profile criteria are supplemental until the full 14-document register is consolidated.
- Website inspection was read-only; no website changes made.


## Atomic re-check — Welcome/Login and Registration specifications (documents 10 and 7)

Original `YUBERA_LoginScreen_TZ.txt` and `YUBERA_RegistrationScreen_TZ.txt` were read directly from `Архив 2.zip`. Android implementation was inspected in `AuthNavHost.kt`. The internal test-build registration consent behavior remains the explicit user-approved exception; it is not treated as a defect for this test scope.

### Welcome + Login

| ID | Criterion | Evidence | Status | Acceptance boundary |
|---|---|---|---|---|
| WELCOME-01 | Welcome screen uses separate static login background asset | AuthNavHost WelcomeScreen | PASS | Code-level |
| WELCOME-02 | Background covers screen without stretching | Image ContentScale.Crop | PASS | Code-level; viewport crop QA deferred |
| WELCOME-03 | UI controls are separate Compose elements, not baked into background | AuthNavHost | PASS | Code-level |
| WELCOME-04 | Smartphone vertical composition only | AuthNavHost | PASS | Code-level; visual QA deferred |
| WELCOME-05 | Vertical logo/wordmark is centered and uses approved asset | yubera_logo_vertical.webp | PASS | Source asset usage; image semantic/render verification deferred |
| WELCOME-06 | Logo is compact and readable, not excessively tall | 156dp width | PASS | Source sizing; visual QA deferred |
| WELCOME-07 | Wordmark YUBERA is uppercase, white, centered in asset | Vertical logo asset | PASS | Asset content render not independently verified |
| WELCOME-08 | Slogan exact: “Твой мир аниме в одном приложении” | WelcomeScreen Text | PASS | Code-level |
| WELCOME-09 | Slogan centered, muted gray, naturally wraps | Text style/center alignment | PASS | Code-level; visual QA deferred |
| WELCOME-10 | Login CTA is first, primary, orange gradient, white text/icon | WelcomeButton primary | PASS | Code-level |
| WELCOME-11 | Login CTA text is exactly “Войти” | WelcomeButton | PASS | Code-level |
| WELCOME-12 | Login icon and text are centered as one group | WelcomeButton Row | PASS | Code-level |
| WELCOME-13 | Registration CTA is second, same width, secondary glass/outline style | WelcomeButton secondary | PASS | Code-level |
| WELCOME-14 | Registration CTA text is exactly “Регистрация” with user-plus icon | WelcomeButton | PASS | Code-level |
| WELCOME-15 | Buttons have large rounded corners and adequate height | 58dp, 22dp rounded | PASS | Code-level |
| WELCOME-16 | Content order/vertical positioning preserves background composition | Column space-between | PASS | Source layout; visual QA deferred |
| WELCOME-17 | Content uses adaptive spacing and system safe-drawing insets | WindowInsets.safeDrawing + maxHeight | PASS | Code-level |
| WELCOME-18 | Compact height may scroll; buttons remain accessible | VerticalScroll | PASS | Code-level; device QA deferred |
| WELCOME-19 | Welcome Login navigates to Sign-in destination | AuthNavHost route | PASS | Navigation code |
| WELCOME-20 | Welcome Registration navigates to Register destination | AuthNavHost route | PASS | Navigation code |
| WELCOME-21 | Repeated navigation taps avoid duplicate destination stacking | launchSingleTop | PASS | Code-level |
| WELCOME-22 | Background is static; no decorative animation | No background animation | PASS | Code-level |
| WELCOME-23 | Press feedback is subtle scale around 0.975 with responsive timing | animateFloatAsState | PASS | Code-level |
| WELCOME-24 | Press motion is reduced/disabled when system animations are off | rememberMotionAllowed | PASS | Code-level |
| WELCOME-25 | No extra fields, social-login, or unrelated actions appear | WelcomeScreen controls | PASS | Code-level |
| WELCOME-26 | Different smartphone aspect ratios and visual reference composition are validated | `AuthEntryRuntimeTest.authScreensScrollOnlyWhenCompactAndKeepActionsReachable` (700dp and 320dp runtime) | PASS | Adaptive scroll behavior implemented/runtime-verified at 700dp and 320dp; screenshot, large-font-scale, and clipping acceptance remain separately NOT VERIFIED. |
| WELCOME-27 | Background subject crop is visually safe across compact/tall phones | ContentScale.Crop, top alignment | NOT VERIFIED | Visual crop comparison deferred |
| WELCOME-28 | Contrast, exact spacing, and visual hierarchy match approved reference | Source only | NOT VERIFIED | Screenshot comparison deferred |

| ID | Criterion | Evidence | Status | Acceptance boundary |
|---|---|---|---|---|
| SIGNIN-01 | Sign-in screen reuses same static login background asset | AuthSignInScreen | PASS | Code-level |
| SIGNIN-02 | Background covers screen with crop, not distortion | ContentScale.Crop | PASS | Code-level; crop QA deferred |
| SIGNIN-03 | Vertical logo asset centered and preserved | AuthSignInScreen | PASS | Code-level; asset render QA deferred |
| SIGNIN-04 | Sign-in title is “Вход”, centered, white, semibold | AuthSignInScreen | PASS | Code-level |
| SIGNIN-05 | Only smartphone vertical composition | AuthSignInScreen | PASS | Code-level; visual QA deferred |
| SIGNIN-06 | Telegram login CTA is Telegram blue with white icon/text | TelegramActionButton | PASS | Code-level |
| SIGNIN-07 | CTA text exactly “Войти через Telegram” | TelegramActionButton | PASS | Code-level |
| SIGNIN-08 | Telegram icon and label are centered as a group | Row horizontalArrangement Center | PASS | Code-level |
| SIGNIN-09 | CTA is wide and adequate height with rounded corners | 58dp, fill width, 18dp shape | PASS | Code-level |
| SIGNIN-10 | Registration link appears below CTA with muted prefix and accent link | RegistrationLink | PASS | Code-level |
| SIGNIN-11 | Registration link opens Register destination, not Welcome | AuthNavHost | PASS | Navigation code |
| SIGNIN-12 | CTA opens existing Telegram login authorization flow | AuthViewModel URL | PASS | Code-level |
| SIGNIN-13 | Repeated taps are blocked while external flow is launching | launching state/disabled CTA | PASS | Code-level |
| SIGNIN-14 | External activity return resets launching state for retry | Lifecycle ON_RESUME observer | PASS | Code-level |
| SIGNIN-15 | Failed external launch re-enables CTA | runCatching failure | PASS | Code-level |
| SIGNIN-16 | No new authentication endpoints or login UI fields | Existing auth URL flow | PASS | Code-level |
| SIGNIN-17 | Background remains static; no parallax/decorative animation | AuthSignInScreen | PASS | Code-level |
| SIGNIN-18 | Button press feedback is subtle and respects system animation setting | scale .975 and motion policy | PASS | Code-level |
| SIGNIN-19 | Safe areas/system bars are respected | WindowInsets.safeDrawing | PASS | Code-level |
| SIGNIN-20 | Compact screen scrolls without hiding CTA/link | VerticalScroll | PASS | Code-level |
| SIGNIN-21 | Accessibility role and text provide actionable control semantics | Button role/Text | PASS | Code-level |
| SIGNIN-22 | Background crop, spacing, contrast and visual reference are validated | Source only | NOT VERIFIED | Screenshot/device QA deferred |
| SIGNIN-23 | Large font scale and compact/tall viewport avoid clipping | `AuthEntryRuntimeTest.authScreensScrollOnlyWhenCompactAndKeepActionsReachable` (700dp and 320dp runtime) | PASS | Compact/tall adaptive scrolling implemented/runtime-verified; large-font-scale and screenshot clipping acceptance remain separately NOT VERIFIED. |
| SIGNIN-24 | Exact logo visual content and sizing are independently rendered/compared | Source only | NOT VERIFIED | Asset render/reference QA deferred |

### Registration

| ID | Criterion | Evidence | Status | Acceptance boundary |
|---|---|---|---|---|
| REGISTER-01 | Registration uses same static background asset as Welcome/Sign-in | RegistrationScreen | PASS | Code-level |
| REGISTER-02 | Background covers screen with crop, without stretching | ContentScale.Crop | PASS | Code-level; visual crop QA deferred |
| REGISTER-03 | Logo/wordmark uses approved vertical asset and is centered | RegistrationScreen | PASS | Code-level; asset render QA deferred |
| REGISTER-04 | Title text is exactly “Регистрация”, centered and white | RegistrationScreen | PASS | Code-level |
| REGISTER-05 | No explanatory subtitle is added | Screen content | PASS | Code-level |
| REGISTER-06 | Only smartphone vertical layout | Screen layout | PASS | Code-level; visual QA deferred |
| REGISTER-07 | Single primary CTA is Telegram blue with white plane icon | TelegramActionButton | PASS | Code-level |
| REGISTER-08 | CTA label is exactly “Зарегистрироваться” (no “через Telegram”) | RegistrationScreen | PASS | Code-level |
| REGISTER-09 | CTA width/style matches sign-in Telegram button | Shared TelegramActionButton | PASS | Code-level |
| REGISTER-10 | CTA height is 58dp and has soft rounded corners | Shared button | PASS | Code-level |
| REGISTER-11 | “Или войти” link uses muted prefix and accent underlined link | RegistrationLink | PASS | Code-level |
| REGISTER-12 | Sign-in link opens Telegram Sign-in destination, not Welcome | AuthNavHost | PASS | Navigation code |
| REGISTER-13 | Welcome registration CTA opens registration destination | AuthNavHost | PASS | Navigation code |
| REGISTER-14 | Sign-in screen registration link opens registration destination | AuthNavHost | PASS | Navigation code |
| REGISTER-15 | CTA invokes existing Telegram registration flow, no new auth API | AuthViewModel.createAuthorizationUrl("register") | PASS | Code-level |
| REGISTER-16 | Rapid repeated taps are prevented during external launch | launching/disabled state | PASS | Code-level |
| REGISTER-17 | External flow return resets state so cancellation can be retried | Lifecycle ON_RESUME | PASS | Code-level |
| REGISTER-18 | Failed external launch restores enabled state | runCatching failure | PASS | Code-level |
| REGISTER-19 | Background static; no character/parallax/other decorative animation | Screen implementation | PASS | Code-level |
| REGISTER-20 | Subtle button press animation and system reduced-motion handling | Shared button/motion policy | PASS | Code-level |
| REGISTER-21 | Safe areas, compact height, vertical scroll and CTA visibility handled | Insets + VerticalScroll | PASS | Code-level |
| REGISTER-22 | No email/password/phone/QR/other registration options/extra fields | Screen controls | PASS | Code-level |
| REGISTER-23 | Loading/error states reuse existing auth flow; no new standalone auth state | AuthViewModel/existing flow | PASS | Code-level |
| REGISTER-24 | Internal test-build consent behavior is the user-approved exception | Previously accepted project scope | PASS | User-approved test-build scope; public-release legal/consent work remains future scope |
| REGISTER-25 | Background crop, spacing, contrast and approved visual reference validated | Source only | NOT VERIFIED | Screenshot/device QA deferred |
| REGISTER-26 | Logo asset content and scale independently rendered/compared | Source only | NOT VERIFIED | Asset/reference QA deferred |
| REGISTER-27 | Compact/tall phones and large font scale avoid clipping | `AuthEntryRuntimeTest.authScreensScrollOnlyWhenCompactAndKeepActionsReachable` (Registration at 700dp and 320dp runtime) | PASS | Registration adaptive scrolling implemented/runtime-verified; large-font-scale and screenshot clipping acceptance remain separately NOT VERIFIED. |

### Atomization results

- Welcome: 28 criteria; PASS 25; NOT VERIFIED 3.
- Sign-in: 24 criteria; PASS 21; NOT VERIFIED 3.
- Registration: 27 criteria; PASS 24; NOT VERIFIED 3.
- All visual/device acceptance is explicitly deferred. Code-level navigation, CTA labels, existing Telegram flow wiring, duplicate-launch prevention, safe areas, scrolling and reduced-motion behavior are verified.
- Registration consent behavior in the internal test build remains the user-approved exception; legal documents and explicit consent UI are a future public-release requirement.


## Atomic re-check — horizontal logo, vertical logo and Splash (documents 3, 8 and 13)

Source documents `YUBERA_logo_header_spec.txt`, `YUBERA_Logo_Vertical_TZ.txt` and `YUBERA_SplashScreen_TZ.txt` were read directly from the original archive. Android implementation was inspected in `YuberaBranding.kt`, `MainActivity.kt`, `StartupScreen.kt`, `StartupViewModel.kt` and `AuthNavHost.kt`. Binary logo/splash artwork has not been independently rendered for visual-semantic acceptance; alpha/format evidence already exists in the repository verification document.

### Horizontal header logo

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| HLOGO-01 | Use approved asset yubera_logo_transparent.webp | YuberaBranding.YuberaLogo | PASS |
| HLOGO-02 | Asset is WebP | Asset metadata verification | PASS |
| HLOGO-03 | Alpha transparency present | assets-alpha-verification.md | PASS |
| HLOGO-04 | No background fill/panel/shadow added around logo | YuberaLogo Image | PASS |
| HLOGO-05 | Logo keeps original aspect ratio | ContentScale.Fit and width/height ratio | PASS |
| HLOGO-06 | No independent width/height stretching | YuberaLogo modifier | PASS |
| HLOGO-07 | Horizontal mark-left, wordmark-right composition | Asset reference; not rendered in this audit | NOT VERIFIED |
| HLOGO-08 | Logo centered in common app headers | YuberaBranding / header implementations | PASS |
| HLOGO-09 | Logo is used on Home header | Home header reference | PASS |
| HLOGO-10 | Logo is used on Catalog header | Catalog header reference | PASS |
| HLOGO-11 | Logo is used on My header | My section header reference | PASS |
| HLOGO-12 | Logo is used on News header | News header reference | PASS |
| HLOGO-13 | Logo is used on Profile header | ProfileScreen header | PASS |
| HLOGO-14 | Center position is balanced with side controls | Header layout source | PASS |
| HLOGO-15 | Special screens keep their dedicated logo composition | Splash/Auth use vertical logo asset | PASS |
| HLOGO-16 | Header logo width is adaptive/configurable in dp | YuberaLogo width parameter | PASS |
| HLOGO-17 | Logo remains fully visible and not cropped | ContentScale.Fit | PASS |
| HLOGO-18 | Asset has the expected orange mark and white wordmark | Binary visual semantics not independently rendered | NOT VERIFIED |
| HLOGO-19 | Logo readability and exact header sizing validated on phones | Source only | NOT VERIFIED |
| HLOGO-20 | One shared horizontal asset is reused, not redrawn per screen | YuberaLogo shared component | PASS |

### Vertical logo

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| VLOGO-01 | Asset filename is yubera_logo_vertical.webp | Resource reference | PASS |
| VLOGO-02 | Asset format is WebP | Asset metadata | PASS |
| VLOGO-03 | Alpha transparency exists | assets-alpha-verification.md | PASS |
| VLOGO-04 | No background panel/solid fill is added by UI | Image usage | PASS |
| VLOGO-05 | No extra frame, sakura, petals, UI or slogan is added by UI | Shared asset usage | PASS |
| VLOGO-06 | Composition is symbol above wordmark | Asset visual semantics not rendered | NOT VERIFIED |
| VLOGO-07 | Symbol is orange and wordmark white | Asset visual semantics not rendered | NOT VERIFIED |
| VLOGO-08 | Composition is centered and proportions preserved | ContentScale.Fit | PASS |
| VLOGO-09 | Splash uses the same vertical asset | StartupScreen | PASS |
| VLOGO-10 | Welcome uses the same vertical asset | AuthNavHost WelcomeScreen | PASS |
| VLOGO-11 | Login uses the same vertical asset | AuthSignInScreen | PASS |
| VLOGO-12 | Telegram auth uses same asset via sign-in screen | AuthSignInScreen | PASS |
| VLOGO-13 | Registration uses the same vertical asset | RegistrationScreen | PASS |
| VLOGO-14 | Asset is not replaced by a different composition | Shared resource usage | PASS |
| VLOGO-15 | Sizes adapt by dp width and fit/contain | Auth/Startup Image sizing | PASS |
| VLOGO-16 | Rendered logo content, spacing and readability match source reference | Source only | NOT VERIFIED |

### Splash screen

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| SPLASH-01 | Full-screen vertical smartphone composition | StartupScreen fillMaxSize | PASS |
| SPLASH-02 | Uses dedicated splash background asset | StartupScreen | PASS |
| SPLASH-03 | Background is cover/crop without stretch | ContentScale.Crop | PASS |
| SPLASH-04 | Dark palette and soft gradient readability layer | StartupScreen | PASS |
| SPLASH-05 | Background characters, sakura and composition match supplied reference | Asset semantics not rendered | NOT VERIFIED |
| SPLASH-06 | Vertical logo is centered in central area below character composition | StartupScreen layout at 36% height | PASS |
| SPLASH-07 | Logo asset preserves proportion and is not distorted | ContentScale.Fit | PASS |
| SPLASH-08 | Spinner below logo is thin ring with orange segment and neutral track | Canvas ring/arc | PASS |
| SPLASH-09 | Spinner is indeterminate, no percentage or numeric progress | Canvas arc | PASS |
| SPLASH-10 | Spinner continues until app readiness | StartupScreen Ready condition | PASS |
| SPLASH-11 | Minimum 3-second display when startup completes earlier | elapsedRealtime + remaining delay | PASS |
| SPLASH-12 | Long startup keeps splash visible beyond minimum until ready | StartupUiState gating | PASS |
| SPLASH-13 | Minimum duration begins at actual first display/composition | remember elapsedRealtime | PASS |
| SPLASH-14 | Transition to app is smooth and no empty screen | Crossfade 240ms | PASS |
| SPLASH-15 | Bottom waves are separate UI canvas paths, not animated background | SplashWaves Canvas | PASS |
| SPLASH-16 | Moving light wave is smooth and continuous along paths | Linear phase + moving gradient | PASS |
| SPLASH-17 | Wave motion is frame-rate based, not frame-count dependent | Compose animation clock | PASS |
| SPLASH-18 | Reduce animations disables decorative wave and makes spinner static/minimal | rememberSystemAnimationsEnabled | PASS |
| SPLASH-19 | Startup failure has retry state and does not falsely navigate | StartupUiState.Failed | PASS |
| SPLASH-20 | Safe areas/notches and adaptive screen dimensions are handled | Startup layout + heightFraction | PASS |
| SPLASH-21 | Performance/lag, crop and exact visual composition are validated on devices | Source only | NOT VERIFIED |
| SPLASH-22 | No unapproved extra text/buttons/progress percentage in normal loading state | StartupScreen | PASS |

### Atomization results

- Horizontal logo: 20 criteria; PASS 17; NOT VERIFIED 3.
- Vertical logo: 16 criteria; PASS 13; NOT VERIFIED 3.
- Splash: 22 criteria; PASS 20; NOT VERIFIED 2.
- Code-level asset usage, sizing/contain behavior, minimum splash duration, readiness gating, transition, spinner, wave motion and reduced-motion behavior are verified.
- Artwork content, exact visual composition, viewport crop and on-device performance remain deferred visual/device acceptance.


## Atomic re-check — Catalog and Filter Overlay specifications (documents 5 and 12)

Original `ТЗ_Каталог_Yubera.txt` and `YUBERA_ТЗ_Панель_фильтров.txt` were read directly from `Архив 2.zip`. Android source was inspected in `CatalogScreen.kt`, `CatalogViewModel.kt`, `CatalogSortOrder.kt`, `CatalogPaginationPolicy.kt` and existing tests.

### Catalog

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| CAT-01 | No background banners/illustrations/decorative catalog background | CatalogScreen standard theme background | PASS |
| CAT-02 | Uses common dark graphite/near-black theme | Yubera theme | PASS |
| CAT-03 | Muted secondary text and orange accents | Theme tokens | PASS |
| CAT-04 | Catalog header reuses horizontal YUBERA logo | YuberaLogo | PASS |
| CAT-05 | Notification bell at right opens notification route | CatalogScreen callback | PASS |
| CAT-06 | Two poster cards per smartphone row | GridCells.Fixed(2) | PASS |
| CAT-07 | Symmetric side padding and consistent column gap | LazyVerticalGrid padding/spacing | PASS |
| CAT-08 | Vertical row spacing prevents card/title overlap | Grid verticalArrangement | PASS |
| CAT-09 | Poster is portrait and not stretched | PosterCard aspectRatio .68 + ContentScale.Crop | PASS |
| CAT-10 | Poster width derives from available grid width | GridCells.Fixed(2) | PASS |
| CAT-11 | Poster title and metadata are below image, not overlaid | PosterCard | PASS |
| CAT-12 | Poster rating badge is top-left, data-derived, star and number | PosterCard | PASS |
| CAT-13 | Age rating badge is top-right and hidden if blank/missing | PosterCard | PASS |
| CAT-14 | No title/type/year/episode count inside poster | PosterCard | PASS |
| CAT-15 | Title uses light text and max two lines with ellipsis | PosterCard | PASS |
| CAT-16 | Metadata contains available type, year and episode count only | catalogCardMetadata | PASS |
| CAT-17 | Metadata separators are compact and missing values omitted | catalogCardMetadata tests | PASS |
| CAT-18 | Cards share approved size/proportion with Home Popular/New | shared width policy | PASS |
| CAT-19 | Announcements use separate horizontal layout | HomeScreen announcement card | PASS |
| CAT-20 | Catalog contains exactly 50 items per page except last | CatalogPaginationPolicy | PASS |
| CAT-21 | Catalog preserves API/source order by default | CatalogSortOrder.CATALOG policy | PASS |
| CAT-22 | No unrequested sort UI is added | CatalogScreen after fix | PASS |
| CAT-23 | Pagination compactly displays current and nearby pages/ellipsis | PaginationNumbers | PASS |
| CAT-24 | Previous/next controls are bounded | CatalogScreen | PASS |
| CAT-25 | Page-number selection is bounded to existing pages | PaginationNumbers | PASS |
| CAT-26 | No nonexistent pages are shown | actualPageCount | PASS |
| CAT-27 | Last page can contain fewer than 50 titles | catalogPageItems | PASS |
| CAT-28 | Search is local to the loaded catalog; no external title results | CatalogViewModel | PASS |
| CAT-29 | Search uses existing variants and priority policy, not new remote search | filterForCatalog/searchPriority | PASS |
| CAT-30 | Search is in upper catalog area and filter button in same row | CatalogScreen | PASS |
| CAT-31 | Whole poster/title card is clickable | PosterCard | PASS |
| CAT-32 | Card click passes exact selected catalog item to detail route | PosterCard callback | PASS |
| CAT-33 | Returning from title retains current catalog page and grid position | Nav state + rememberLazyGridState | PASS |
| CAT-34 | Catalog tab reselect resets query, filters, page and scroll to start | resetKey + resetCatalog | PASS |
| CAT-35 | Loading state is distinct from empty results | CatalogScreen | PASS |
| CAT-36 | Empty search state says no results | CatalogScreen | PASS |
| CAT-41 | Empty state distinguishes no results from an empty catalog when filters are active and provides a reset action | CatalogScreen `hasActiveFilters`; `CatalogFilterSortTest` | PASS |
| CAT-37 | Catalog error state and refresh retry exist | CatalogScreen retry button invokes CatalogViewModel.refresh() | PASS |
| CAT-38 | Posters lazy load with placeholder/error fallback | Coil PosterCard | PASS |
| CAT-39 | Responsive clipping/font-scale at supported smartphone sizes validated | Source only | NOT VERIFIED |
| CAT-40 | Exact poster proportions, card spacing and visual reference validated | Source only | NOT VERIFIED |

### Filter overlay

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| FLT-01 | Filter button is placed at right of search row | CatalogScreen | PASS |
| FLT-02 | Overlay opens above grid, does not shift or resize grid/cards | Box overlay | PASS |
| FLT-03 | Search row remains visible and is not covered | Overlay in grid area below search | PASS |
| FLT-04 | Overlay is top-right aligned/fixed while grid scrolls behind | Box alignment | PASS |
| FLT-05 | Grid behind overlay can be dimmed without geometry change | Dim scrim | PASS |
| FLT-06 | Panel has compact rounded dark surface, border and elevation | FilterPanel Surface | PASS |
| FLT-07 | Header includes filter icon/title and close X | FilterPanel | PASS |
| FLT-08 | Panel adapts width and scrolls controls at compact height | widthIn/max height/verticalScroll | PASS |
| FLT-09 | Filter toggle has pressed/open visual state and glow | CatalogFilterToggle | PASS |
| FLT-10 | Open panel enters with fade/scale without layout shift | AnimatedContent overlay | PASS |
| FLT-11 | Panel scale transition originates from top-right filter button area | TransformOrigin(1,0) added | PASS |
| FLT-12 | Open/close animation is a true morph/shape expansion from button | `CatalogScreen.kt`: `SharedTransitionLayout` and matching `sharedBounds` key for toggle/panel; CI runtime verification still pending | PASS |
| FLT-13 | Reduce Motion disables panel enter/exit transition | rememberSystemAnimationsEnabled | PASS |
| FLT-14 | Close X closes panel | FilterPanel onClose | PASS |
| FLT-15 | Tapping filter toggle again closes panel | CatalogScreen panel state | PASS |
| FLT-16 | Close preserves unapplied draft filters | Draft filters in ViewModel | PASS |
| FLT-17 | Pagination automatically closes panel | Page callbacks set panel=false | PASS |
| FLT-18 | Panel remains closed after page change/return | State reset on pagination | PASS |
| FLT-19 | Status dropdown uses actual catalog statuses and default None | SelectFilter | PASS |
| FLT-20 | Type dropdown uses actual supported kinds and default None | SelectFilter | PASS |
| FLT-21 | Genres support multiple selections | GenreFilter Checkbox | PASS |
| FLT-22 | Selected genres shown compactly as count | GenreFilter label | PASS |
| FLT-23 | Age dropdown uses actual catalog age categories and default None | SelectFilter | PASS |
| FLT-24 | Year-from and year-to inputs are separate fields | FilterPanel | PASS |
| FLT-25 | Year inputs accept numeric values only | Digit filtering | PASS |
| FLT-26 | Year range validates allowed bounds | CatalogFilters.validate | PASS |
| FLT-27 | Year range validates lower <= upper | CatalogFilters.validate | PASS |
| FLT-28 | Year errors display inline | FilterPanel | PASS |
| FLT-29 | Minimum rating slider range is 0.0–10.0 | Slider | PASS |
| FLT-30 | Minimum rating step is 0.5 and current value shown | 19 steps/label | PASS |
| FLT-31 | 0.0 minimum rating leaves results unrestricted | filterForCatalog | PASS |
| FLT-32 | Reset clears both draft and applied filters | resetDraft/resetFilters | PASS |
| FLT-33 | Reset stays in panel and does not trigger network search | Callback and local state | PASS |
| FLT-34 | Reset button remains safe when already reset | Policy | PASS |
| FLT-35 | Apply validates year fields before applying | FilterPanel + validate | PASS |
| FLT-36 | Apply persists draft values as applied filters | ViewModel.applyFilters | PASS |
| FLT-37 | Apply returns to page 1 and scroll top | CatalogScreen callback | PASS |
| FLT-38 | Apply closes overlay after valid application | Callback | PASS |
| FLT-39 | Invalid values keep panel open and show inline errors | Apply validation | PASS |
| FLT-40 | Dropdown menus are compact, bounded and not full-screen | DropdownMenu maxHeight | PASS |
| FLT-41 | Only one dropdown can be open at a time | expandedFilter single state | PASS |
| FLT-42 | Dropdown selection and outside dismissal close menu, not panel | DropdownMenu | PASS |
| FLT-43 | Genre menu has explicit Done action and retains multiple choices | GenreFilter | PASS |
| FLT-44 | Touch targets and visual control states are accessibility-appropriate | Source only | NOT VERIFIED |
| FLT-45 | Overlay viewport clipping, safe areas and exact visual reference validated | Source only | NOT VERIFIED |
| FLT-46 | Compact phone/large-font panel layout validated | Source only | NOT VERIFIED |

### Atomization results

- Catalog: 41 criteria; PASS 39; NOT VERIFIED 2.
- Filter overlay: 46 criteria; PASS 42; PARTIAL 1; NOT VERIFIED 3.
- **Confirmed mismatch corrected:** Catalog had visible sort chips for Rating, Year and Title, which are not requested in the original catalog or filter-overlay specifications. Removed those controls; default catalog order remains API/source order. Existing sort-policy tests remain, but no user-facing sort controls are present.
- Filter panel opening uses matching `sharedBounds` keys in `SharedTransitionLayout`; implementation-level morph requirement is PASS. Screenshot verification of shape continuity remains NOT VERIFIED.
- Device/screenshot acceptance remains deferred.


## Atomic re-check — Home screen specification (document 6)

Original `YUBERA_HomeScreen_TZ.txt` was read directly from `Архив 2.zip`. Android source inspected: `HomeScreen.kt`, `HomeViewModel.kt`, `HomeRecommendationPolicy.kt`, `HomeComponents.kt` and existing policy tests.

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| HOME-01 | Home is a long vertically scrollable mobile page | HomeScreen LazyColumn | PASS |
| HOME-02 | Dark anime-inspired graphite/plum theme with orange accents | Theme tokens | PASS |
| HOME-03 | Shared background rather than per-section background art | HomeScreen | PASS |
| HOME-04 | Comfortable content side padding | HomeScreen components | PASS |
| HOME-05 | Top header accounts for system bars | AppNavHost/window insets | PASS |
| HOME-06 | Bottom navigation fixed and content not hidden behind it | AppNavHost | PASS |
| HOME-07 | Horizontal and vertical scroll remain separate | LazyColumn/LazyRows | PASS |
| HOME-08 | Centered horizontal YUBERA logo in header | YuberaLogo | PASS |
| HOME-09 | Notification bell on right navigates to notifications | HomeScreen callback | PASS |
| HOME-10 | Unread notification indicator appears only when unread count > 0 | HomeScreen unread state | PASS |
| HOME-11 | Section order: Recommend first | HomeScreen | PASS |
| HOME-12 | Recommendation carousel contains approximately 5 titles (exact 5) | HomeRecommendationPolicy.take(5) | PASS |
| HOME-13 | Active card centered, full size, neighbors partial and smaller | LazyRow Center snap/scale | PASS |
| HOME-14 | Swipe moves neighboring card to center and animates scale/rotation | animateFloat + snap fling | PASS |
| HOME-15 | Recommendation image prefers anime screenshot/frame, not only poster | AnimeImage prefers screenshots then banner/poster | PASS |
| HOME-16 | Recommendation card has Recommend label, title max 2 lines, genres | RecommendedCard | PASS |
| HOME-17 | Circular Play action at lower right opens title | RecommendedCard | PASS |
| HOME-18 | Position dots under carousel, active dot orange | HomeScreen | PASS |
| HOME-19 | Carousel swipe does not block vertical scroll | LazyRow in LazyColumn | PASS |
| HOME-20 | Recommendation genre basis is titles with at least one completed episode | HomeRecommendationPolicy | PASS |
| HOME-21 | Fully completed titles excluded from recommendations | HomeRecommendationPolicy | PASS |
| HOME-22 | Ongoing/upcoming titles are not falsely marked fully complete | HomeRecommendationPolicy | PASS |
| HOME-23 | Existing watch history immediately influences recommendations | HomeViewModel | PASS |
| HOME-24 | New user receives general starter recommendations | Fallback pool | PASS |
| HOME-25 | Recommendation snapshot is stored locally | SettingsRepository | PASS |
| HOME-26 | Recommendation snapshot rotates no more often than every 24 hours | 24-hour constant | PASS |
| HOME-27 | Rotation does not create a special server request/job | Local selection and settings persistence | PASS |
| HOME-28 | Recommendations stay stable during the freshness period | Cached recommendation IDs | PASS |
| HOME-29 | Continue Watching section follows Recommendations | HomeScreen | PASS |
| HOME-30 | Continue Watching has title and See All route | HomeSectionHeader | PASS |
| HOME-31 | Continue Watching uses horizontal compact cards | HomeProgressCard LazyRow | PASS |
| HOME-32 | Card is horizontal with poster left and info right | HomeProgressCard | PASS |
| HOME-33 | Play button centered on poster | HomeProgressCard | PASS |
| HOME-34 | Card displays title and season/episode when available | Progress seasonNumber/episodeNumber | PASS |
| HOME-35 | Voice/source name displayed if available | preferredSourceName | PASS |
| HOME-36 | Progress bar is orange on dark track | HomeProgressCard | PASS |
| HOME-37 | Playback position time shown only when position known | positionMillis > 0 | PASS |
| HOME-38 | Card title truncates reasonably | maxLines=1/ellipsis | PASS |
| HOME-39 | Only unfinished titles with saved continuation data appear | isContinueWatchingEligible | PASS |
| HOME-40 | Opening card or Play resumes saved episode/source | onContinueClick and route | PASS |
| HOME-41 | Completed titles excluded from Continue Watching | EpisodeCompletionPolicy | PASS |
| HOME-42 | Popular section follows Continue Watching | HomeScreen | PASS |
| HOME-43 | Popular list has up to 20 titles | HomeViewModel.take(20) | PASS |
| HOME-44 | Popular includes only rating strictly greater than 8.5 | rating > 8.5 | PASS |
| HOME-45 | Popular card uses common portrait card, rating/age badges and bottom title overlay | HomeAnimeTile | PASS |
| HOME-46 | Popular See All opens matching category page | HomeCategoryScreen | PASS |
| HOME-47 | New Releases follows Popular | HomeScreen | PASS |
| HOME-48 | New Releases includes titles from last 365 days | HomeViewModel date policy | PASS |
| HOME-49 | New Releases card format matches Popular | HomeAnimeTile shared | PASS |
| HOME-50 | New Releases See All opens matching category | HomeCategoryScreen | PASS |
| HOME-51 | Announcements follows New Releases and uses horizontal special card | HomeAnnouncementTile | PASS |
| HOME-52 | Announcement tile has poster/image, title and announcement badge | HomeAnnouncementTile | PASS |
| HOME-53 | Announcement rating/age only appear if available | HomeAnnouncementTile | PASS |
| HOME-54 | Announcement See All opens matching category | HomeCategoryScreen | PASS |
| HOME-55 | Ongoing follows Announcements and uses standard portrait card | HomeAnimeTile | PASS |
| HOME-56 | Ongoing titles use current airing status policy | isHomeOngoing | PASS |
| HOME-57 | Ongoing See All opens matching category | HomeCategoryScreen | PASS |
| HOME-58 | Random Anime and Collections buttons appear after Ongoing | HomeScreen | PASS |
| HOME-59 | Random action chooses available catalog title and opens it | HomeScreen random action | PASS |
| HOME-60 | Collections action opens collections route | HomeScreen callback | PASS |
| HOME-61 | Shared bottom navigation has five destinations and active Home state | AppNavHost | PASS |
| HOME-62 | Home re-tap resets scroll to initial position | AppNavHost resetKey | PASS |
| HOME-63 | Loading/empty/error states and image placeholders preserve card sizes | HomeScreen/Coil | PASS |
| HOME-64 | Compact phone widths, font scale and reference spacing validated | Source only | NOT VERIFIED |
| HOME-65 | Exact card sizing, image crop, carousel visuals and performance validated on device | Source only | NOT VERIFIED |
| HOME-66 | Touch target accessibility and horizontal/vertical gesture behavior validated on phone | Source only | NOT VERIFIED |

### Atomization results

- Home: 66 criteria; PASS 63; NOT VERIFIED 3.
- Recommendation carousel, history-based selection, exclusion of completed titles, fallback for new users, local 24-hour snapshot, Continue Watching progress/source/season data, category criteria and destinations, Random and Collections buttons, navigation and state handling are verified at source/test level.
- Visual/device acceptance is explicitly deferred.


## Atomic re-check — News specification (document 11)

Original `YUBERA_Android_News_TZ.txt` was read directly from `Архив 2.zip`. Android sources inspected: `NewsScreen.kt`, `NewsViewModel.kt`, `NewsSearch.kt`, `NewsDetailScreen.kt`, `NewsDetailViewModel.kt`, `RemoteNewsRepository.kt`, `ShikimoriNewsApi.kt`, and related tests.

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| NEWS-01 | News feature is Android-native client, no website server news API | RemoteNewsRepository/ShikimoriNewsApi | PASS |
| NEWS-02 | Android directly requests Shikimori public API | ShikimoriNewsApi | PASS |
| NEWS-03 | No YUME website server/cron/DB is used for news feed | Android repository architecture | PASS |
| NEWS-04 | Dark graphite surfaces, light text, muted gray, orange accent | NewsScreen theme | PASS |
| NEWS-05 | No bright decorative news backgrounds or banners | NewsScreen | PASS |
| NEWS-06 | Shared horizontal logo in header | NewsScreen/YuberaLogo | PASS |
| NEWS-07 | Notification bell routes to notifications | NewsScreen callback | PASS |
| NEWS-08 | Header title “Новости” and subtitle “Главные события мира аниме” | NewsScreen | PASS |
| NEWS-09 | Source Shikimori is identified without API technical details | NewsScreen | PASS |
| NEWS-10 | Search row has search icon and placeholder “Поиск новостей” | NewsScreen | PASS |
| NEWS-11 | Separate bookmark button opens bookmarks page, not toggles a single item | NewsScreen | PASS |
| NEWS-12 | Categories include All, Announcements, New Seasons, Industry, Events, Interviews | NewsCategory enum | PASS |
| NEWS-13 | Category strip is horizontal and scrolls if needed | NewsScreen | PASS |
| NEWS-14 | Active category accent; inactive neutral surface | FilterChip | PASS |
| NEWS-15 | Changing category is local and does not refetch feed | NewsViewModel flows | PASS |
| NEWS-16 | Featured article chosen locally by recency/content/image/type score | chooseFeaturedNews | PASS |
| NEWS-17 | Featured selection never invents news; fallback is ordinary first card | chooseFeaturedNews threshold/null | PASS |
| NEWS-18 | Featured card image and bottom gradient | Featured | PASS |
| NEWS-19 | Featured card shows category/title/summary/date | Featured | PASS |
| NEWS-20 | Featured bookmark action is available and does not open article | IconButton | PASS |
| NEWS-21 | Remaining feed is vertical list after featured item | NewsScreen LazyColumn | PASS |
| NEWS-22 | Feed rows show image, category, title, date and linked anime if available | NewsRow | PASS |
| NEWS-23 | Trailer label appears only when real video URL exists | videoUrl condition | PASS |
| NEWS-24 | Whole news card opens article; bookmark child action separate | NewsRow/Card | PASS |
| NEWS-25 | News client API, DTO, normalizer, classifier, search and storage exist | RemoteNewsRepository | PASS |
| NEWS-26 | API uses verified Shikimori topics endpoint and topic-detail endpoint | ShikimoriNewsApi | PASS |
| NEWS-27 | Requests are sequential/page-bounded, not uncontrolled parallel | RemoteNewsRepository page loop + payload interceptor | PASS |
| NEWS-28 | Feed refresh uses cache TTL and avoids requests on every open | FEED_TTL/ensureLoaded | PASS |
| NEWS-29 | Manual refresh available in header and pull-to-refresh | NewsScreen | PASS |
| NEWS-30 | Refresh state does not block entire screen unnecessarily | PullToRefreshBox | PASS |
| NEWS-31 | Feed page requests are bounded to 3 x 30 topics maximum | PAGE_SIZE/MAX_PAGES | PASS |
| NEWS-32 | Duplicate topics are deduplicated by ID before local upsert | linked map | PASS |
| NEWS-33 | Existing rows preserve full body when feed refresh returns preview | previous.bodyText | PASS |
| NEWS-34 | Full article details are fetched directly from Shikimori on article open | refreshArticle | PASS |
| NEWS-35 | Article detail uses cache TTL and avoids repeated full-body fetch | ARTICLE_TTL | PASS |
| NEWS-36 | HTML text normalization removes scripts/styles and preserves safe links as text | cleanNewsHtmlText | PASS |
| NEWS-37 | External links are HTTPS-only and reject credentials/unsafe schemes | isSafeNewsLink | PASS |
| NEWS-38 | Local cache stores ID/title/summary/date/author/category/related anime/image/video/source | NewsArticleEntity | PASS |
| NEWS-39 | Cache feed is bounded/replaced and bookmark rows preserved | NewsDao replaceFeed/deletion policy | PASS |
| NEWS-40 | Bookmark storage is local Room, not synchronized with website | NewsBookmarkEntity/DAO | PASS |
| NEWS-41 | Bookmark action optimistic and updates UI immediately | NewsViewModel pending state | PASS |
| NEWS-42 | Bookmark save retains enough article metadata offline | Repository setBookmarked | PASS |
| NEWS-43 | Bookmark removal deletes bookmark record but preserves feed row if still used | deleteIfNotInFeedOrBookmarked | PASS |
| NEWS-44 | Bookmark removal cleans article cache only when no feed/bookmark use remains | DAO policy | PASS |
| NEWS-45 | Bookmark list is separate screen and locally sourced | NewsBookmarksScreen | PASS |
| NEWS-46 | Bookmarks page shows empty state and Back navigation | NewsBookmarksScreen | PASS |
| NEWS-47 | Bookmarks page uses shared news row card | NewsRow | PASS |
| NEWS-48 | Local search matches title, summary, full text, author, linked title and category keywords | searchNews | PASS |
| NEWS-49 | Search updates locally, clear button available, no per-keystroke network | NewsViewModel | PASS |
| NEWS-50 | Search and selected category compose together | filterNews | PASS |
| NEWS-51 | Search stays within loaded/cached news topics | Local database filtering | PASS |
| NEWS-52 | Offline search remains available from cache | Room flow/searchNews | PASS |
| NEWS-53 | Classifier uses title/body, multiple keywords and confidence threshold | NewsCategory.classify | PASS |
| NEWS-54 | Low-confidence topics remain in All and not forced into specialty category | Classifier threshold | PASS |
| NEWS-55 | Special categories are locally derived and may be conservative | NewsCategory | PASS |
| NEWS-56 | Category primary label is deterministic and avoids low-confidence ties | Classifier scoring | PASS |
| NEWS-57 | Video extraction validates real YouTube URLs and IDs | newsYoutubeVideoId | PASS |
| NEWS-58 | Multiple video IDs are stored uniquely and duplicates removed | extractNewsVideoUrls | PASS |
| NEWS-59 | Detail screen supports choosing among multiple videos when >1 | DropdownMenu | PASS |
| NEWS-60 | YouTube player uses privacy-enhanced host and safe navigation policy | NewsDetailScreen WebView | PASS |
| NEWS-61 | No video block is shown if no valid video found | NewsDetailScreen conditional | PASS |
| NEWS-62 | Detail screen shows title/date/category/author/image/body/linked title as available | NewsDetailScreen | PASS |
| NEWS-63 | Linked anime opens exact Yubera catalog title when ID available | NewsDetailScreen callback | PASS |
| NEWS-64 | Article source link opens original Shikimori page | NewsDetailScreen | PASS |
| NEWS-65 | Bookmark button on detail reflects current state and toggles local save | NewsDetailViewModel | PASS |
| NEWS-66 | Share action uses title and original source URL | NewsDetailScreen Intent | PASS |
| NEWS-67 | News navigation preserves feed query/category/scroll and bookmark context on return | Nav back stack state | PASS |
| NEWS-68 | News tab reselect resets to initial feed state | AppNavHost reset behavior | PASS |
| NEWS-69 | Loading/cache/error/empty search/category/bookmark states are represented | NewsScreen | PASS |
| NEWS-70 | Full article text is guaranteed complete for every source topic | `RemoteNewsRepository.MAX_BODY = 40,000` and `refreshArticle()` truncates normalized text at the explicit bound | PARTIAL | The implementation has a deliberate 40k-character cap; source content longer than the cap is not guaranteed complete. This bounded storage/payload behavior is code-verified. |
| NEWS-71 | Visual reference, compact viewport and font-scale acceptance validated | Source only | NOT VERIFIED |
| NEWS-72 | Physical device playback, bookmark and navigation interaction validated | Source only | NOT VERIFIED |

### Atomization results

- News: 72 criteria; PASS 69; NOT VERIFIED 3.
- Confirmed: direct Android→Shikimori requests, local cache/search/classification/bookmarks, offline behavior, bounded 3-page feed, full-topic fetch on detail, safe link handling, multi-video extraction/dedup/selector, share and navigation context.
- **Coverage limitation:** the app retrieves up to 90 topics per feed refresh from one Shikimori source. The specification does not require exhaustive industry coverage; do not present the feed as comprehensive. Full text is fetched from the topic endpoint but Shikimori may not provide full content for every publication, so completeness is NOT VERIFIED for every article.
- Visual/device acceptance remains deferred.


## Atomic re-check — My section and global color system (document 14)

Original `YUBERA_MySection_and_GlobalColor_TZ.txt` was read directly from `Архив 2.zip`. Android sources inspected: `MyScreen.kt`, `MyAnimeCard.kt`, `Color.kt`, `Theme.kt` and `FavoriteCarouselPolicyTest.kt`.

### My section

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| MY-01 | Shared horizontal logo centered in header | MyScreen header Box: logo aligned Center; notification action aligned CenterEnd | PASS |
| MY-02 | Notification bell right; unread indicator only when count > 0 | MyScreen | PASS |
| MY-03 | Title “Моё” large white and left aligned | MyScreen | PASS |
| MY-04 | Favorites immediately below title and before section tiles | MyScreen order | PASS |
| MY-05 | Favorites header uses orange heart and title | MyScreen | PASS |
| MY-06 | No three-dot menu in favorites header or cards | MyScreen/Poster | PASS |
| MY-07 | Favorites uses central 3D carousel, not ordinary linear list | Carousel | PASS |
| MY-08 | Central card largest and front-facing | scale/rotation | PASS |
| MY-09 | Neighbor cards smaller and tilted | graphicsLayer | PASS |
| MY-10 | Farther cards progressively scale/blur/darken | `favoriteCarouselVisual`, `FavoriteCarouselPolicyTest.depthProgressivelyShrinksRotatesBlursAndFadesFarCards` | PASS | Depth values are centralized and unit-tested for center, near, far, and clamped distant cards; visual reference acceptance remains separately NOT VERIFIED under MY-48/MY-49. |
| MY-11 | Three nearest cards clearly distinguishable | offset policy | PASS |
| MY-12 | Circular wraparound works across first/last favorite | index modulo n | PASS |
| MY-13 | Swipe left/right changes center cyclically | pointer drag policy | PASS |
| MY-14 | Side-card tap animates to center before opening | pending navigation delay | PASS |
| MY-15 | Central-card tap opens immediately | click callback | PASS |
| MY-16 | Detail route receives exact anime ID | item.anime.id | PASS |
| MY-17 | Favorite heart is red filled, not orange | YuberaRed | PASS |
| MY-18 | Heart removes selected title from favorites | removeFavorite | PASS |
| MY-19 | Removing central card selects neighboring card and wraps | centerIndexAfterFavoriteRemoval + tests | PASS |
| MY-20 | Removing last favorite shows empty state | MyScreen condition | PASS |
| MY-21 | Empty state text explains adding via title-page heart | MyScreen | PASS |
| MY-22 | One favorite shows one central card only | favoriteCarouselOffsets + test | PASS |
| MY-23 | Two favorites show two unique cards without duplicates | favoriteCarouselOffsets + test | PASS |
| MY-24 | Favorite loading state shows calm skeleton | MyFavoriteSkeleton | PASS |
| MY-25 | Poster card vertical and scaled according to center/side | Poster width/height + scale | PASS |
| MY-26 | Rating and age badges are compact and data-driven | Poster | PASS |
| MY-27 | Title overlays lower poster area on gradient | Poster | PASS |
| MY-28 | Long title is limited to 3 lines and ellipsis | Poster | PASS |
| MY-29 | Central favorite card does not add unspecified type/year metadata | Extra metadata removed | PASS |
| MY-30 | Favorite card contains no extra menus or action overflow | Poster | PASS |
| MY-31 | No “See All” action in Favorites | MyScreen | PASS |
| MY-32 | Optional compact position indicator does not replace swipe | No extra indicator | PASS |
| MY-33 | Three section tiles follow favorites in exact order | MyScreen | PASS |
| MY-34 | Watch Later tile uses orange bookmark, title, description, arrow | Tile | PASS |
| MY-35 | Subscriptions tile uses orange bell, title, description, arrow | Tile | PASS |
| MY-36 | History tile uses orange history icon, title, description, arrow | Tile | PASS |
| MY-37 | Tiles are wide independent clickable cards with rounded graphite surface | Tile Card | PASS |
| MY-38 | Tiles open their own list destination, not a specific anime | onOpenSection route | PASS |
| MY-39 | Tiles do not display unrequested numeric counts | Count labels removed | PASS |
| MY-40 | Tile descriptions and title remain readable and compact | Tile Text | PASS |
| MY-41 | Shared bottom navigation has My active state | AppNavHost | PASS |
| MY-42 | Re-selecting My resets screen position/state | resetKey handling | PASS |
| MY-43 | Safe areas, scroll and bottom navigation don't hide content | AppNavHost/scroll | PASS |
| MY-44 | Loading/error/retry/empty poster states are implemented | MyScreen | PASS |
| MY-45 | Horizontal carousel gesture doesn't self-switch during vertical scroll | Horizontal gesture detector | PASS |
| MY-46 | Rapid swipe/click/remove interactions cancel stale navigation jobs | pendingNavigation Job cancellation | PASS |
| MY-47 | Reduce Motion reduces perspective/animation and blur | rememberSystemAnimationsEnabled | PASS |
| MY-48 | True circular visual path and exact depth/blur tuning verified | Source only | NOT VERIFIED |
| MY-49 | Responsive card sizes, spacing and no clipping validated on phones | Source only | NOT VERIFIED |
| MY-50 | Gesture conflict, touch target and carousel visual acceptance validated | Source only | NOT VERIFIED |

### Global color system

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| COLOR-01 | Main dark background token is #111216 | DarkPalette | PASS |
| COLOR-02 | Large-block surface token is #1A1B20 | DarkPalette | PASS |
| COLOR-03 | Card/elevated surface token is #202126 | DarkPalette | PASS |
| COLOR-04 | Secondary inner surface token #27282E exists and is centralized | YuberaSurfaceSecondary added | PASS |
| COLOR-05 | Primary orange token #F47724 | DarkPalette | PASS |
| COLOR-06 | Light accent token #FF9A3D | DarkPalette | PASS |
| COLOR-07 | Dark pressed orange #D85D16 has a centralized token | `YuberaPressed` in Color.kt | PASS |
| COLOR-08 | Primary text token #F2F2F3 | DarkPalette | PASS |
| COLOR-09 | Secondary text token #A7A7AD | DarkPalette | PASS |
| COLOR-10 | Caption/metadata token #8E8E96 | DarkPalette | PASS |
| COLOR-11 | Disabled text token #686970 | DarkPalette | PASS |
| COLOR-12 | Neutral card border #35363D | DarkPalette | PASS |
| COLOR-13 | Divider token #2B2C32 | DarkPalette | PASS |
| COLOR-14 | Palette values are centralized in shared theme tokens | Color.kt/Theme.kt | PASS |
| COLOR-15 | Dark/Light/System theme modes select centralized palettes | Theme.kt/settings | PASS |
| COLOR-16 | Bottom navigation active is orange and inactive neutral | AppNavHost | PASS |
| COLOR-17 | Interactive/selected states use orange accent | Shared theme/screens | PASS |
| COLOR-18 | Large text blocks do not use orange as main text color | Source styles | PASS |
| COLOR-19 | Semantic red heart and gold rating are allowed, centralized | YuberaRed/YuberaGold | PASS |
| COLOR-20 | Telegram blue and splash-wave colors are isolated semantic tokens | Color.kt | PASS |
| COLOR-21 | No permanent neon/bright purple/blue outlines are part of global palette | DarkPalette | PASS |
| COLOR-22 | Secondary surface token is applied to an inner catalog control | CatalogFilterToggle | PASS |
| COLOR-23 | All screen-level hardcoded colors are fully inventoried against tokens | `scripts/audit-hardcoded-colors.sh`; CI run #931 zero-byte inventory artifact | PASS | CI inventory found zero hardcoded color literals outside centralized theme files; script now fails the build on future matches. |
| COLOR-24 | Pressed-state orange color behavior is implemented consistently across controls | `YuberaTheme` provides `RippleConfiguration(color = YuberaPressed)` to Material interactive components; `YuberaThemeRippleTest` and `ThemeInteractiveColorsTest` verify the centralized pressed-color binding | PASS | Shared ripple now uses the centralized orange token; custom control rendering remains covered by the separate physical visual contrast criterion COLOR-25. |
| COLOR-25 | Visual contrast and color appearance validated on physical devices | Source only | NOT VERIFIED |

### Atomization results

- My: 50 criteria; PASS 46; PARTIAL 1; NOT VERIFIED 3.
- Color system: 25 criteria; PASS 22; PARTIAL 1; NOT VERIFIED 2.
- **Confirmed extras corrected:** removed unrequested numeric counts from “Watch Later/Subscriptions/History” tiles and removed unrequested type/year metadata from the central favorite card.
- **Token gap corrected:** added shared secondary surface `#27282E` to Dark/Light palettes and exposed `YuberaSurfaceSecondary`; Catalog filter button now uses this token.
- Global dark palette base values match the source targets. A complete hardcoded-color inventory and physical visual acceptance remain NOT VERIFIED; pressed-state color is implemented for Welcome primary CTA and auth links but consistency across all controls remains PARTIAL.


## Atomic re-check — Telegram sign-in screen specification (document 9)

Original `YUBERA_TelegramLoginScreen_TZ.txt` was read directly from `Архив 2.zip`. Android auth source was inspected in `AuthNavHost.kt`; it contains Welcome, Sign-in and Registration destinations, existing Telegram Authorization URL flow, duplicate-launch prevention and lifecycle retry behavior.

| ID | Criterion | Evidence | Status |
|---|---|---|---|
| TGLOGIN-01 | Telegram sign-in is a separate auth destination after Welcome Login CTA | AuthNavHost route | PASS |
| TGLOGIN-02 | Uses same yubera_login_background.webp asset as Welcome | AuthSignInScreen | PASS |
| TGLOGIN-03 | Background remains static and is not replaced | AuthSignInScreen | PASS |
| TGLOGIN-04 | Background cover/crop preserves aspect without stretch | ContentScale.Crop | PASS |
| TGLOGIN-05 | Only a light local scrim/gradient added for readability | AuthSignInScreen | PASS |
| TGLOGIN-06 | Vertical smartphone composition and adaptive layout | AuthSignInScreen | PASS |
| TGLOGIN-07 | Vertical YUBERA logo/wordmark reused and centered | AuthSignInScreen | PASS |
| TGLOGIN-08 | Logo shape is not redrawn/changed by UI | Shared asset reference | PASS |
| TGLOGIN-09 | Title text exactly “Вход” | AuthSignInScreen | PASS |
| TGLOGIN-10 | Title is white, semibold, centered and below branding | AuthSignInScreen | PASS |
| TGLOGIN-11 | One primary CTA only, text exactly “Войти через Telegram” | TelegramActionButton | PASS |
| TGLOGIN-12 | CTA uses Telegram blue and white text/icon | YuberaTelegramBlue | PASS |
| TGLOGIN-13 | Recognizable white paper-plane icon appears left of text | TelegramPlane Canvas | PASS |
| TGLOGIN-14 | Icon and text centered as one group | TelegramActionButton Row | PASS |
| TGLOGIN-15 | CTA is nearly full width with 58dp height and rounded corners | TelegramActionButton | PASS |
| TGLOGIN-16 | Registration link below CTA with compact muted prefix and highlighted underlined word | RegistrationLink | PASS |
| TGLOGIN-17 | Registration link opens Registration destination | AuthNavHost | PASS |
| TGLOGIN-18 | Back returns to Welcome/Login route | nav.popBackStack | PASS |
| TGLOGIN-19 | CTA invokes existing Telegram auth flow; no new backend logic | AuthViewModel.createAuthorizationUrl | PASS |
| TGLOGIN-20 | Double tap/repeated launch is blocked during external auth launch | launching state | PASS |
| TGLOGIN-21 | External launch failure re-enables CTA | runCatching/onFailure | PASS |
| TGLOGIN-22 | Return/resume resets launching state for retry | Lifecycle ON_RESUME observer | PASS |
| TGLOGIN-23 | No email/password/phone/QR/other social login or extra actions | AuthSignInScreen controls | PASS |
| TGLOGIN-24 | No background character/flower/parallax or decorative animation | AuthSignInScreen | PASS |
| TGLOGIN-25 | Navigation transition is short fade/slide and honors Reduce Motion | AuthNavHost transitions | PASS |
| TGLOGIN-26 | CTA press feedback is subtle and honors system motion settings | TelegramActionButton | PASS |
| TGLOGIN-27 | Safe areas/system bars and low-height scrolling are handled | WindowInsets.safeDrawing/VerticalScroll | PASS |
| TGLOGIN-28 | Touch target and accessibility semantics validated on device | Source only | NOT VERIFIED |
| TGLOGIN-29 | Background/logo crop, contrast, spacing and reference appearance validated | Source only | NOT VERIFIED |
| TGLOGIN-30 | Compact/tall viewport and large font-scale clipping validated | Source only | NOT VERIFIED |

### Atomization results

- Telegram sign-in: 30 criteria; PASS 27; NOT VERIFIED 3.
- Existing Telegram auth flow is reused; no new authentication endpoints or server logic are added.
- Physical/screenshot acceptance is deferred.


## Source-line traceability — phase 1 inventory (all 14 originals)

The original TXT archive is the authoritative source. The source-line inventory classifies **1,534 explicit list-item lines** (the count used in this document's source mapping table). The separate ledger's conventional bullet/numbered-prefix regex yields 1,592 because it counts additional prefix forms; these are different counting rules, not different source files. The table below records source line ranges, explicit list-item counts and criterion groups. **Grouped source-line mappings are now present for all 14 documents.** Phase 2 remains incomplete: compound source clauses still need to be split into atomic requirements and individually status/evidence-mapped.

| Document # | Original source | Total source lines | Bullet/numbered/action lines (regex-counted) | Supplemental criterion IDs |
|---:|---|---:|---:|---|
| 1 | `YUBERA_Android_Profile_TZ.txt` | 521 | 314 | PROF-01–60 |
| 2 | `YUBERA_Profile_Edit_TZ.txt` | 74 | 58 | EDIT-01–49 |
| 3 | `YUBERA_logo_header_spec.txt` | 46 | 28 | HLOGO-01–20 |
| 4 | `YUBERA_ТЗ_Экран_тайтла.txt` | 255 | 106 | TITLE-01–58 |
| 5 | `ТЗ_Каталог_Yubera.txt` | 229 | 136 | CAT-01–40 |
| 6 | `YUBERA_HomeScreen_TZ.txt` | 143 | 108 | HOME-01–66 |
| 7 | `YUBERA_RegistrationScreen_TZ.txt` | 174 | 81 | REGISTER-01–27 |
| 8 | `YUBERA_Logo_Vertical_TZ.txt` | 103 | 47 | VLOGO-01–16 |
| 9 | `YUBERA_TelegramLoginScreen_TZ.txt` | 183 | 81 | TGLOGIN-01–30 |
| 10 | `YUBERA_LoginScreen_TZ.txt` | 195 | 75 | WELCOME-01–28; SIGNIN-01–24 |
| 11 | `YUBERA_Android_News_TZ.txt` | 332 | 223 | NEWS-01–72 |
| 12 | `YUBERA_ТЗ_Панель_фильтров.txt` | 191 | 61 | FLT-01–46 |
| 13 | `YUBERA_SplashScreen_TZ.txt` | 166 | 62 | SPLASH-01–22 |
| 14 | `YUBERA_MySection_and_GlobalColor_TZ.txt` | 206 | 154 | MY-01–50; COLOR-01–25 |

### Coverage summary

- All 14 source documents were re-read from the uploaded archive.
- Definitive ID-keyed criteria register: **639 unique IDs** — **597 PASS, 2 PARTIAL, 39 NOT VERIFIED, 1 OUT OF SCOPE BY USER DECISION** (638 applicable criteria; source/code and available automated-test evidence only).
- These supplemental rows provide section-level acceptance coverage but are not a substitute for the exact source-line mapping.
- Next audit phase: map source line ranges/paragraphs to criterion IDs, split compound criteria where necessary, and then audit implementation evidence/tests for any newly exposed criteria. No 100% compliance claim is made until this traceability phase is completed.


## Audit correction — tracked-check and supplemental status totals (2026-11-29)

A programmatic recount of the latest matrix revision found that the earlier summary tables contain stale totals. The 451 tracked-check summary remains a separate, older subset (423 PASS, 28 NOT VERIFIED). The current ID-keyed requirement register contains **639 unique IDs: 597 PASS, 2 PARTIAL, 39 NOT VERIFIED, and 1 OUT OF SCOPE BY USER DECISION**. The out-of-scope season criterion is excluded from the 638 applicable criteria. This is a register recount, not proof that every source clause has already been atomized and linked one-to-one.


## Catalog reliability fix — retry on empty-catalog error (2026-11-29)

Source review found the screen exposed the error state but did not offer a visible retry action, despite the ViewModel already having `refresh()`. Added a compact `Повторить` button in the empty-catalog error state. It disables while refresh is running and changes its label to `Загрузка…`. This is isolated to the error state; cached catalog content and normal screen layout are unchanged. CI is required to validate the change.


## Source-inventory correction — per-document counts (2026-11-29)

The earlier supplemental trace table had several incorrect per-document counts despite the total remaining 1,534. It has been replaced with exact source line counts and marker counts: Profile Edit 58; Title 106; Catalog 136; Home 108; Registration 81; Telegram Login 81; Welcome/Login 75; News 223; Filter Overlay 61; My/Global Color 154. The corrected total remains 1,534. This is inventory accounting only and does not claim complete line-to-criterion mapping.


## Source-line mapping — Catalog and Filter Overlay (documents 5 and 12)

This mapping is grounded in the exact UTF-8 source files from `Архив 2.zip`. Ranges below point to source lines (not generated line numbers in this matrix). Existing criterion IDs are grouped where one criterion covers multiple source clauses; compound source requirements still require further splitting before the final 100% traceability claim.

### Catalog — source line to criterion groups

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 6–10 | Purpose, catalog-only search, no decorative background, two-column mobile layout | CAT-01, CAT-06 |
| 14–20 | Palette, light/muted text, rating star, age label, restrained outlines, accent | CAT-02, CAT-03, CAT-12, CAT-13 |
| 22–37 | Header, shared logo, notifications button and route-only behavior | CAT-04, CAT-05 |
| 41–45 | Two-column grid, equal side padding, vertical spacing and adaptive width | CAT-06–CAT-08, CAT-10 |
| 49–64 | Poster/card width and proportion; shared Popular/New size; horizontal announcement exception | CAT-09–CAT-11, CAT-18, CAT-19 |
| 69–84 | Rating and age badges, missing-value handling, no arbitrary poster metadata | CAT-12–CAT-14 |
| 90–108 | Title below poster, line limit, metadata order/format and omission of missing data | CAT-11, CAT-15–CAT-17 |
| 112–123 | 50-item pagination, source order, bounded controls, compact page numbers and final partial page | CAT-20–CAT-27 |
| 127–134 | Existing catalog search only, no new search logic, filter toggle placement and scope | CAT-28–CAT-30 |
| 138–143 | Whole-card click and exact selected anime navigation; return preservation | CAT-31–CAT-33 |
| 147–158 | Catalog page and scroll position restoration after detail return | CAT-33 |
| 162–179 | Shared bottom nav and reselect-to-reset behavior, including Catalog | CAT-34 |
| 184–189 | Result, search-empty, load and optional-data states | CAT-35–CAT-38 |
| 202–210 | Home Popular/New card consistency and announcements exception | CAT-18, CAT-19 |
| 218–227 | Scope restrictions, mobile adaptation, poster geometry and consistency | CAT-01, CAT-09, CAT-18–CAT-19, CAT-39–CAT-40 |

### Filter Overlay — source line to criterion groups

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–12 | Overlay above grid, no layout shift, search remains visible, fixed position, optional scrim | FLT-01–FLT-05 |
| 16–32 | Palette, rounded/bordered panel, header, compact responsive layout, button-to-panel connection | FLT-06–FLT-09, FLT-11 |
| 34–48 | Open animation and no layout movement | FLT-10–FLT-13 |
| 50–62 | X/toggle close, reverse animation, draft persistence | FLT-12, FLT-14–FLT-16 |
| 66–80 | Position below search, fixed while scroll, auto-close on pagination and return state | FLT-03–FLT-04, FLT-17–FLT-18 |
| 83–104 | Compact controls; status, type, multi-genre, age values from actual catalog | FLT-19–FLT-23, FLT-40–FLT-43 |
| 106–110 | Year inputs and numeric/range validation with inline error | FLT-24–FLT-28 |
| 112–118 | Rating slider, 0.0–10.0 range, reasonable step, zero means unrestricted | FLT-29–FLT-31 |
| 122–134 | Reset defaults, clear draft+applied, keep panel open, no separate search, idempotent | FLT-32–FLT-34 |
| 138–152 | Apply validation, applied state, matching results, page reset, empty state, invalid-input handling | FLT-35–FLT-39 |
| 156–168 | Compact dropdown, adaptive direction, dismissal, single menu, touch and inner scrolling | FLT-40–FLT-43 |
| 172–180 | Touch size, Reduce Motion, system insets, resize, visual states | FLT-13, FLT-44–FLT-46 |
| 185–191 | Out-of-scope boundaries: cards, search, bottom navigation and catalog structure | FLT-01–FLT-05; scope guard |



## Source-line mapping — Home screen (document 6)

Mapping is based on exact source lines in `YUBERA_HomeScreen_TZ.txt` (143 lines). Criteria are grouped where they cover the same source clause; compound clauses are still subject to further splitting.

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 5, 8 | Main mobile page, vertical scroll, theme, shared background, padding and performance | HOME-01–HOME-07 |
| 11–15 | Header logo, notifications bell, unread indicator, navigation, compact header | HOME-08–HOME-10 |
| 17–26 | Recommendation carousel visual behavior, frame image, card content, play, dots and gestures | HOME-11–HOME-19 |
| 27–35 | Recommendation source from watch history/genres, exclusion of completed titles, fallback, 24h local stable rotation and detail navigation | HOME-20–HOME-28 |
| 37–47 | Continue Watching section, card layout, source/season/episode, progress and stop time display | HOME-29–HOME-38 |
| 48–54 | Eligibility, resume source/episode, completion exclusion and See All route | HOME-39–HOME-41 |
| 56–66 | Popular order, up to 20, strict rating > 8.5, poster layout and See All | HOME-42–HOME-46 |
| 68–73 | New Releases order, 365-day criterion, shared card and See All | HOME-47–HOME-50 |
| 75–81 | Announcements horizontal special card, image/title/badge, optional metadata and See All | HOME-51–HOME-54 |
| 83–88 | Ongoing order, standard portrait card, ongoing policy and See All | HOME-55–HOME-57 |
| 90–99 | Random Anime and Collections buttons, labels, random selection and destination | HOME-58–HOME-60 |
| 101–109 | Five-item fixed bottom navigation, active/inactive colors, gesture area and My section boundary | HOME-61 |
| 111–112 | See All destinations and reuse of category criteria; exclusions for internal pages | HOME-30, HOME-40, HOME-46, HOME-50, HOME-54, HOME-57 |
| 114–123 | Touch targets, overlap, ellipsis, caching/placeholders, gestures, lazy loading, scroll restore, motion, empty/error states | HOME-63–HOME-66 |
| 125–126 | Phone adaptation, card sizes, narrow screens, tablet exception | HOME-64–HOME-66 |
| 128–137 | Exact section order | HOME-11, HOME-29, HOME-42, HOME-47, HOME-51, HOME-55, HOME-58, HOME-61 |
| 139–143 | Scope boundaries and final acceptance priorities | HOME-01–HOME-66 (scope guard) |



## Source-line mapping — News (document 11)

Mapping is grounded in the exact 332-line `YUBERA_Android_News_TZ.txt`. Criteria are grouped where they cover the same source section; compound clauses still need further splitting for final one-to-one traceability.

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 4–13 | Android-native direct Shikimori architecture; website backend must not serve news | NEWS-01–NEWS-03, NEWS-25–NEWS-27 |
| 14–46 | Visual surfaces, header, logo/bell/title/source, search and bookmarks navigation | NEWS-04–NEWS-11 |
| 47–64 | News categories, horizontal strip, local selection and category state | NEWS-12–NEWS-15, NEWS-50–NEWS-56 |
| 65–89 | Featured article selection, non-invented fallback, image/gradient, metadata, bookmark action | NEWS-16–NEWS-20 |
| 90–103 | Vertical remaining feed, article row content, trailer label, whole-card navigation | NEWS-21–NEWS-24 |
| 104–147 | Client architecture, endpoint/page bounds, sequential requests, refresh/cache TTL and background update limits | NEWS-25–NEWS-31, NEWS-34–NEWS-35 |
| 148–177 | Room/local cache, feed bounds/upsert preservation, local bookmarks, optimistic updates, retention/deletion rules, offline bookmark list | NEWS-32–NEWS-47 |
| 178–196 | Local search fields, clear behavior, category composition, cache-only/offline scope | NEWS-48–NEWS-52 |
| 197–218 | Local classifier scoring, confidence threshold, conservative categories and deterministic labels | NEWS-53–NEWS-56 |
| 219–229 | Valid YouTube link extraction, multiple-video support, privacy-enhanced embed and no-video state | NEWS-57–NEWS-61 |
| 230–249 | Article detail metadata/body, linked anime, source URL, bookmark/share and safe link behavior | NEWS-34–NEWS-37, NEWS-62–NEWS-66 |
| 250–263 | Separate local bookmarks page, empty state, back and shared row card | NEWS-40–NEWS-47 |
| 264–284 | Loading, empty, error, search/category/bookmark state handling | NEWS-69 |
| 285–294 | Navigation context preservation and tab reselect reset | NEWS-67–NEWS-68 |
| 295–307 | Payload/performance constraints, source limitations and bounded feed coverage | NEWS-27, NEWS-31, NEWS-70–NEWS-72 |
| 308–327 | Readiness criteria summary, source scope, offline and navigation acceptance | NEWS-01–NEWS-69 |


## Source-line mapping — Profile Edit (document 2)

Mapping is grounded in the exact 74-line `YUBERA_Profile_Edit_TZ.txt`. Existing criteria are grouped by source clause; compound requirements still need further splitting.

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 5 | Purpose, fields affected and explicit-save-only contract | EDIT-01, EDIT-15, EDIT-19, EDIT-23, EDIT-34, EDIT-38 |
| 8–13 | Header logo/title, no bell/subtitle, simple Back and dirty-state confirmation | EDIT-02–EDIT-08 |
| 16–21 | Current avatar/frame and account text, non-editable name/username, separate picker, 2MB cap, preview/draft | EDIT-09–EDIT-15 |
| 24–28 | Bio card, exact placeholder, 250-char cap, live counter, save-only persistence | EDIT-16–EDIT-19 |
| 31–35 | Compact public/private toggle, exact explanatory copy, draft behavior and initial saved value | EDIT-20–EDIT-24 |
| 38–50 | Frame categories/admin access, horizontal cards, no-frame option, locks, entitlements, Plus, selection and preview | EDIT-25–EDIT-35 |
| 53–57 | Save/cancel button design, request fields, success/error handling, repeated-save guard | EDIT-36–EDIT-41 |
| 55–56 | Cancel/discard behavior and no-confirmation when unchanged | EDIT-42–EDIT-44 |
| 60–62 | System/arrow/cancel confirmation, discard reset, successful-save dirty-state clearing | EDIT-06–EDIT-08, EDIT-42–EDIT-44 |
| 65–69 | Theme, moderate glow, smartphone adaptation, scroll and reference styling | EDIT-45–EDIT-48 |
| 71–74 | Explicit out-of-scope items and no extra frame categories | EDIT-49 |


## Source-line mapping — Personal Profile (document 1)

Mapping is grounded in the exact 521-line `YUBERA_Android_Profile_TZ.txt`. Criterion groups point to source clauses; acceptance-summary lines are also mapped. Compound clauses remain subject to further splitting.

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 11–27 | Purpose, app scope and research boundaries | PROF-01–PROF-60 (scope guard) |
| 28–48 | Shared background, mobile adaptation and no whole-page horizontal scroll | PROF-01, PROF-58–PROF-60 |
| 49–75 | Header logo, bell, title and notification indicator | PROF-02–PROF-05 |
| 76–94 | Main user card placement and content hierarchy | PROF-06, PROF-10–PROF-20 |
| 95–107 | Avatar image/fallback, circular crop and frame overlay | PROF-07–PROF-09 |
| 108–125 | Display name, Plus badge and username fallback/visibility | PROF-10–PROF-14 |
| 126–137 | Bio preview, truncation and expansion behavior | PROF-15–PROF-18 |
| 138–146 | Compact edit action and route | PROF-19–PROF-20 |
| 147–193 | Combined level/support card, level/title, support status, XP progress, thresholds and exclusions | PROF-21–PROF-29 |
| 194–239 | Three counters and exact aggregation policies for collections, titles and likes | PROF-30–PROF-34 |
| 240–299 | Collections heading, horizontal carousel, local cover selection/rotation, placeholder, gradient, privacy/likes, detail route | PROF-35–PROF-48 |
| 300–337 | Friends destination card and separate route | PROF-49 |
| 338–356 | About-project card and installed app version | PROF-51–PROF-52 |
| 357–378 | Shared five-item bottom navigation, active Profile, reset-on-reselect | PROF-53–PROF-54 |
| 379–418 | Data freshness, cache/account handling, source updates and current data | PROF-11, PROF-26–PROF-34, PROF-42–PROF-43, PROF-55, PROF-57 |
| 419–445 | Loading, empty bio/collections, offline/cache, update errors and retry | PROF-15, PROF-38–PROF-39, PROF-57 |
| 446–458 | Animation/microinteraction limits and behavior | PROF-01, PROF-18, PROF-36, PROF-44, PROF-48 |
| 459–471 | Accessibility and UX | PROF-58–PROF-60 |
| 472–502 | Acceptance checklist and exact functional summary | PROF-01–PROF-57 |
| 503–520 | Explicit out-of-scope items | PROF-56 (scope guard) |


## Source-line mapping — remaining original documents (3, 4, 7, 8, 9, 10, 13, 14)

The following grouped mappings were added from the exact original UTF-8 TXT source files. These are section-level traceability mappings, not yet one-row-per-source-clause atomization; compound requirements and acceptance-summary clauses remain a follow-up audit task.

### Document 3 — Header logo

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–12 | Asset identity, WebP/alpha, horizontal sign/wordmark composition, no background, no distortion | HLOGO-01–HLOGO-07 |
| 14–21 | Main-section usage and dedicated-logo exception | HLOGO-09–HLOGO-15 |
| 23–30 | Header placement, horizontal center and balance with side controls | HLOGO-08, HLOGO-14 |
| 32–38 | Adaptive size, readable mobile scale, aspect ratio, no crop, max-width | HLOGO-05, HLOGO-06, HLOGO-16, HLOGO-17, HLOGO-19 |
| 40–46 | Brand colors, transparency, shared asset, scope boundary | HLOGO-18, HLOGO-20 |

### Document 4 — Title detail / embedded player

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–10 | Scope: selected-title route and title-specific data; no unrelated page design | TITLE-01 |
| 11–24 | Dark theme, no decorative background, neutral surfaces, orange accents, restrained styling | TITLE-02–TITLE-04 |
| 26–33 | Top panel, Back, shared logo, return navigation | TITLE-05–TITLE-07 |
| 34–83 | Hero block, poster/title/badges/metadata, available status data and actions | TITLE-08–TITLE-20 |
| 84–99 | Aggregate/user rating, ten-star scale, saving and error/loading states | TITLE-21–TITLE-24 |
| 100–110 | Description presence, preview and expand/collapse | TITLE-25–TITLE-27 |
| 111–121 | Title-specific screenshots strip and enlarged viewer | TITLE-28–TITLE-30 |
| 122–156 | Video visibility/modes, voice/episode selection, playback/progress/resume and player contract | TITLE-31–TITLE-42 |
| 157–173 | Similar titles, policy and navigation | TITLE-43–TITLE-46 |
| 174–197 | Comments, input/list, likes, owner actions, loading and paging | TITLE-47–TITLE-54 |
| 198–215 | Acceptance-summary order and section composition | TITLE-01–TITLE-54 (summary trace) |
| 216–230 | Missing-data and loading/error states | TITLE-55–TITLE-56 |
| 231–244 | Responsive behavior and scrolling | TITLE-57–TITLE-58 |
| 245–255 | Explicit out-of-scope boundaries | TITLE-01–TITLE-58 (scope guard) |

Player contract note: Android embeds the existing website/Kodik player inside WebView. The Android app requests the player link from the existing Yubera website `/api/kodik` route; the website performs the authenticated Kodik API request server-side. Android does not contain the Kodik token and does not call Kodik directly. Source-level iframe/player integration and progress telemetry are implemented. Actual playback/resume is reserved for user's physical-phone acceptance. Season badge/selector UI is out of scope by user decision.

### Document 7 — Registration

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–9 | Purpose, entry routes and reuse of existing registration/auth logic | REGISTER-13–REGISTER-15, REGISTER-24 |
| 10–22 | Existing background asset, no replacement/redesign, responsive crop, UI separate from background | REGISTER-01, REGISTER-02, REGISTER-19, REGISTER-25, REGISTER-27 |
| 23–34 | Smartphone-only composition, dark palette, Telegram-blue primary action, no extra login fields/providers | REGISTER-06, REGISTER-07, REGISTER-22 |
| 35–44 | Vertical brand sign and logo asset usage | REGISTER-03, REGISTER-26 |
| 45–52 | White uppercase wordmark, centered, readable scale | REGISTER-03, REGISTER-26 |
| 53–59 | Exact heading «Регистрация», centered, no extra subtitle | REGISTER-04, REGISTER-05 |
| 60–76 | Single CTA, exact label, Telegram-blue, white text/icon, group alignment, rounded shape, adaptive height | REGISTER-07–REGISTER-10, REGISTER-15–REGISTER-18 |
| 77–85 | Compact «Или войти» link, muted prefix, orange underlined action, navigation | REGISTER-11–REGISTER-12 |
| 87–103 | Welcome/Login and Telegram sign-in route behavior, existing auth logic, Back | REGISTER-12–REGISTER-15, REGISTER-24 |
| 104–117 | Static background, subtle press/transition feedback, reduced-motion behavior | REGISTER-19–REGISTER-20 |
| 118–130 | Safe areas, compact-screen adaptation, touch target and accessibility labels | REGISTER-21, REGISTER-27 |
| 131–142 | Existing loading/error states only; no new auth state or backend logic | REGISTER-16–REGISTER-18, REGISTER-23 |
| 143–166 | Acceptance checklist | REGISTER-01–REGISTER-24 |
| 167–174 | Implementation boundary and no extra fields/actions | REGISTER-01–REGISTER-27 (scope guard) |

### Document 8 — Vertical logo

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–14 | Purpose, intended Android screens and second-logo-version boundary | VLOGO-09–VLOGO-14 |
| 15–24 | Exact asset name, WebP format, alpha transparency, no background/frame/decor/UI/slogan | VLOGO-01–VLOGO-05 |
| 25–35 | Orange sign above white wordmark; centered geometry, spacing and composition | VLOGO-06–VLOGO-08 |
| 36–46 | Brand colors, clean minimal style, smooth geometry and legibility on dark surfaces | VLOGO-06, VLOGO-07, VLOGO-16 |
| 47–59 | Transparency, dark-background validation, proportional scaling and no crop/distortion | VLOGO-03–VLOGO-05, VLOGO-15–VLOGO-16 |
| 60–73 | Responsive sizing and screen-specific logo size guidance | VLOGO-15–VLOGO-16 |
| 74–81 | Variant rules and reuse boundary | VLOGO-09–VLOGO-14 |
| 82–103 | Acceptance criteria and implementation principle | VLOGO-01–VLOGO-16 (summary trace) |

### Document 9 — Telegram Login

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–10 | Screen purpose, entry from Welcome and reuse of existing Telegram auth | TGLOGIN-01, TGLOGIN-19 |
| 11–24 | Existing login background, static image and responsive crop | TGLOGIN-02–TGLOGIN-05 |
| 25–36 | Dark visual system, restrained contrast and smartphone composition | TGLOGIN-06, TGLOGIN-24 |
| 37–47 | Vertical logo/wordmark placement and asset reuse | TGLOGIN-07–TGLOGIN-08 |
| 48–53 | Exact «Вход» heading, centered, white, semibold | TGLOGIN-09–TGLOGIN-10 |
| 54–70 | Single Telegram CTA, exact label, blue, white paper-plane, centered grouping and adaptive size | TGLOGIN-11–TGLOGIN-15 |
| 71–85 | Compact registration link and route | TGLOGIN-16–TGLOGIN-17 |
| 86–105 | Welcome-to-login flow, existing auth, success boundary, registration and Back | TGLOGIN-18–TGLOGIN-23 |
| 106–124 | Subtle animation and reduced-motion behavior; no decorative motion | TGLOGIN-24–TGLOGIN-26 |
| 125–140 | Safe areas, smartphone adaptation, touch and accessibility | TGLOGIN-27–TGLOGIN-30 |
| 141–152 | Loading/error/resume states and existing-flow constraints | TGLOGIN-19–TGLOGIN-23 |
| 153–177 | Acceptance checklist and no extra login methods/fields | TGLOGIN-01–TGLOGIN-30 (summary trace) |
| 178–183 | Implementation boundary | TGLOGIN-01–TGLOGIN-30 (scope guard) |

### Document 10 — Welcome/Login

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–11 | Purpose, UI-over-background asset contract, no duplicated background decorations | WELCOME-01–WELCOME-04 |
| 12–27 | Background asset, static/crop behavior and composition boundary | WELCOME-01–WELCOME-03, WELCOME-22, WELCOME-26–WELCOME-27 |
| 28–40 | Dark palette, restrained style, smartphone composition | WELCOME-04, WELCOME-15–WELCOME-18 |
| 41–52 | Logo/sign placement and shared asset | WELCOME-05–WELCOME-07 |
| 53–61 | White centered YUBERA wordmark | WELCOME-05–WELCOME-07 |
| 62–71 | Slogan/subtitle content, placement and style | WELCOME-08–WELCOME-09 |
| 72–86 | Primary «Войти» CTA visual, icon, label and responsive dimensions | WELCOME-10–WELCOME-12, WELCOME-15, WELCOME-23–WELCOME-24 |
| 87–100 | Secondary «Регистрация» CTA, visual hierarchy and route | WELCOME-13–WELCOME-15, WELCOME-20 |
| 101–125 | Smartphone layout, positioning, safe areas and responsive constraints | WELCOME-16–WELCOME-18, WELCOME-26–WELCOME-28 |
| 126–143 | Press feedback and reduced-motion behavior | WELCOME-23–WELCOME-24 |
| 144–154 | CTA navigation and existing auth flow boundary | WELCOME-19–WELCOME-21 |
| 155–165 | Accessibility, touch and performance requirements | WELCOME-17–WELCOME-18, WELCOME-25 |
| 166–189 | Acceptance checklist | WELCOME-01–WELCOME-25 (summary trace) |
| 190–195 | Implementation boundary | WELCOME-01–WELCOME-28 (scope guard) |

### Document 13 — Splash Screen

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 3–10 | Splash purpose, reference-based composition and phone adaptation | SPLASH-01–SPLASH-03 |
| 11–22 | Full-screen portrait composition, dark palette, anime/sakura atmosphere and no extra UI | SPLASH-01–SPLASH-04 |
| 23–41 | Background characters, background crop, contrast layer and composition | SPLASH-05, SPLASH-20 |
| 42–54 | Orange logo, centered white wordmark, separate UI elements and hierarchy | SPLASH-06–SPLASH-07 |
| 55–65 | Circular spinner, smooth continuous rotation, no numeric percentage | SPLASH-08–SPLASH-09 |
| 66–85 | Minimum 3-second display, readiness condition, no artificial delay beyond minimum, smooth exit and timing origin | SPLASH-10–SPLASH-14 |
| 87–112 | Animated lower orange curves, moving light highlight, restrained base line, smooth frame-rate-independent animation | SPLASH-15–SPLASH-17 |
| 114–129 | Performance, reduced motion, flicker, system bars and cutouts | SPLASH-18, SPLASH-20–SPLASH-21 |
| 130–140 | Responsive portrait layout, proportional positions, safe margins and no clipping | SPLASH-20–SPLASH-21 |
| 141–166 | Acceptance checklist and important boundary notes | SPLASH-01–SPLASH-22 (summary trace) |

### Document 14 — My section and Global Color

| Source lines | Source section / requirement group | Criteria |
|---:|---|---|
| 4–8 | Purpose, shared visual principles and scope | MY-01–MY-50, COLOR-01–COLOR-25 (scope trace) |
| 9–45 | Global color tokens: background, accent, text, borders, application-wide use | COLOR-01–COLOR-25 |
| 46–57 | My screen structure, header, title and spacing | MY-01–MY-03 |
| 58–69 | Favorite carousel placement, central 3D composition, nearby cards and restrained depth | MY-04–MY-11 |
| 70–77 | Circular navigation and wraparound behavior | MY-12–MY-14 |
| 78–86 | Animation, rapid gestures and Reduce Motion | MY-09–MY-10, MY-13–MY-14, MY-45–MY-47 |
| 87–92 | Title click/navigation and stable ID contract | MY-15–MY-16 |
| 93–106 | Card geometry, badges, title overlay, heart/remove action, side-card perspective | MY-17–MY-30 |
| 107–112 | Position indicator behavior and limits | MY-31–MY-32 |
| 113–139 | Watch Later, Subscriptions and History destination tiles and their content/actions | MY-33–MY-40 |
| 140–149 | Shared tile surface, hierarchy, tap feedback | MY-34–MY-40 |
| 150–157 | Shared bottom navigation, active My, reselect reset | MY-41–MY-42 |
| 158–165 | Smartphone adaptation, safe areas, no clipping and scroll | MY-43, MY-49–MY-50 |
| 166–172 | Loading, error, empty, deletion-last-item and poster fallback states | MY-20–MY-21, MY-24, MY-44 |
| 173–182 | Stable IDs, circular calculations, gesture priority, performance and animation completion | MY-12–MY-14, MY-45–MY-50 |
| 183–192 | Explicit exclusions and design guardrails | MY-06, MY-29–MY-31, MY-48 (scope guard) |
| 193–206 | Acceptance summary and shared color-system requirement | MY-01–MY-50, COLOR-01–COLOR-25 (summary trace) |


## My section header correction (2026-11-29)

Code review found the My header logo was positioned in a weighted Row beside the notification control, so it was not horizontally centered as required. Replaced that header with a Box: the horizontal logo is aligned Center and the notification action is aligned CenterEnd. The unread indicator remains conditional. CI is required to validate this change.


## Audit accounting correction — current register totals (2026-11-29)

The older correction notes above contain stale and overlapping summary totals. For the current definitive ID-keyed view, use the recount in “Audit correction and closure — 2026-11-29”: 639 unique criterion IDs (597 PASS, 2 PARTIAL, 39 NOT VERIFIED, 1 OUT OF SCOPE BY USER DECISION). Of these, 638 are applicable. This still does not prove strict one-to-one source-clause traceability; compound source clauses and grouped source ranges must be fully reconciled.


## Audit correction and closure — 2026-11-29 (latest verified pass)

### Reconciled atomic criteria count

The previous document mixed summary tables, supplemental checklists and repeated atomic re-check tables. The definitive machine-recount for this version treats only uniquely identified rows matching `<PREFIX>-<number>` with an explicit status as atomic requirement records. This yields **639 unique IDs: 597 PASS, 2 PARTIAL, 39 NOT VERIFIED, 1 OUT OF SCOPE BY USER DECISION, 0 FAIL, 0 BLOCKED**. The out-of-scope season criterion is excluded from acceptance, leaving 638 applicable criteria. Repeated lines that describe the same criterion are counted once. These are a distinct-ID register totals, not proof of completed source-clause atomization.

### Targeted re-audit and remediations

| Area | Latest source evidence / change | Status after change |
|---|---|---|
| My favorites carousel depth | `favoriteCarouselVisual` centralizes progressive scale, rotation, blur, alpha and arc translation; unit tests verify center/near/far/clamp values and reduced-motion behavior. | PASS at source/policy level; screenshot/reference matching remains separately NOT VERIFIED. |
| Catalog filter panel opening | `CatalogScreen.kt` uses `SharedTransitionLayout` with matching `sharedBounds` keys between the filter affordance and panel; the transition is implemented. | PASS at implementation level; exact visual shape continuity remains NOT VERIFIED pending screenshot QA. |
| Auth pressed feedback | Telegram auth CTA now transitions from Telegram blue to centralized `YuberaPressed` while pressed, alongside scale feedback. Registration link now also scales on press with the reactive reduced-motion gate. | PASS at code level for auth controls. |
| Other interactive controls | News, News Detail, Profile, Home, Catalog, My, Title and Player primary interactions inspected; common `yuberaPressScale` is used on the source-reviewed controls. Semantic red/gold/Telegram colors remain intentional. | PARTIAL — this is a source inventory of identified components, not an exhaustive runtime/color contrast audit across every dynamic state. |

### CI for this remediation batch

- Commit `cdb5a8ad1868b7940abaaac9aa65ac2b461910d4` triggered Android CI run **#872** (run ID `46274681831`) on the open Draft PR branch.
- The current head `ca88daff7944c18e40458cee90ec70ae49efc48e` passed Android CI #949 (run ID `46301489796`): build/resources/lint/unit tests, navigation runtime API 28, and navigation runtime API 36. The malformed URL-policy test string was fixed in this commit.
- The current shared-bounds morph implementation is compile/runtime CI-verified; exact visual shape continuity remains deferred to screenshot QA.
- The previous build-fix commit `21276109a3f7e0eefcf320eec8a1069a35e130336` is verified in CI run #867 with all 3 jobs passing; it includes the required `fillMaxHeight` import fix for the screenshot viewer.

### Remaining non-code proof boundaries

1. **Season UI:** out of scope by explicit user decision. No season label/badge on the anime information screen and no season selector in the player. Do not infer ordinals. Preserve existing positive `seasonNumber` values only in progress/library synchronization.
2. **Kodik resume:** source-level behavior is PASS: Android passes saved unfinished position through `buildKodikResumeUrl(...)` using `start_from` seconds, and the connected website route uses the same parameter. Real provider playback/resume remains the user's final physical-phone acceptance check.
3. **Notifications:** the worker itself has account/token change guards, subscription and global setting checks, Android notification permission/channel checks, source-specific episode polling, retry behavior, insert-if-new delivery bookkeeping, and only advances the watermark after notification delivery. Current automated tests cover policy functions (permission gate, baseline, watermark, stale responses, voice-specific actual episode numbers, invalid numbers/deduplication), but do not execute WorkManager/NotificationManager end-to-end. The integration-test gap remains NOT VERIFIED.
4. **Visual assets:** horizontal/vertical WebP alpha flags and file format are source/binary verified. The logo/background content's visual comparison, crops, rendered contrast and actual on-device positioning remain unverified pending image rendering/screenshot QA.
5. **Physical phone acceptance:** intentionally left for the user, as instructed. CI emulators are not physical-device QA and do not replace it.
6. **All original source clauses:** grouped source-line maps now exist for all 14 text files. These maps still group source ranges and reuse criterion groups; they do not yet prove strict one-source-clause-to-one-unique-ID traceability for every requirement-bearing sentence, table cell, heading, bullet and acceptance clause. This remains an open audit task, not PASS.

### Branch hygiene

- Target remains Draft PR #18 against `main`.
- No merge was performed and `main` was not modified.


## Notification persistence instrumentation test — 2026-11-29

Added `app/src/androidTest/java/com/yubera/app/core/database/AnimeEpisodeNotificationDaoTest.kt`. The in-memory Room instrumentation test covers composite-key deduplication within an account, the same episode being independently stored for another account, delivered timestamp bookkeeping, unread delivered count, mark-as-read behavior, and account isolation after delivery/read transitions.

This is **database integration coverage only**. It does not run `EpisodeNotificationWorker`, execute the network polling sequence, call Android `NotificationManager`, verify notification permission/channel behavior, or prove notification tap navigation. Those worker/system-notification end-to-end checks remain NOT VERIFIED. The new instrumentation test requires a fresh Android CI result before it is marked verified.

## User scope decisions and final device-only gates — 2026-11-29

### Season metadata

The user explicitly removed season display from the Android anime information screen and confirmed no season chooser is required in the player. Do not add either feature. Do not infer season ordinal values from text labels. This is a product scope exclusion, not an unresolved backend contract. Preserve already-known positive seasonNumber values in existing progress/library sync records; that field is part of sync continuity, not a UI season picker. Any season-related requirement row (including TITLE-16) must be marked OUT OF SCOPE BY USER DECISION and excluded from acceptance denominators rather than counted as FAIL or NOT VERIFIED.

### Kodik resume acceptance

Android source constructs start_from in seconds from saved unfinished progress, and the connected website route uses the same parameter. This confirms source-level parameter propagation and integration path. The website itself warns that Kodik may ignore start_from on some player versions. The user will validate actual playback/resume on a physical phone after the app is otherwise ready; do not hold the source-level audit open on this provider behavior, and do not invent another resume API or player.

### Notification worker integration-test gap

Current evidence includes pure EpisodeNotificationPolicy tests and a Room DAO instrumentation test. EpisodeNotificationWorker itself is not currently executed by an automated test with controlled collaborators. The missing test should exercise the sequence that reads the session/account, settings and subscriptions; polls the source; inserts the episode record; attempts Android notification delivery; marks delivered only after success; and advances the subscription watermark. Required scenarios: permission denied/revoked before delivery, successful notify, notify failure returning retry without marking delivered/advancing watermark, account change during polling aborting further delivery, and repeated retry not duplicating an episode. Existing source guards and DAO tests are useful but do not replace this worker orchestration coverage.

### Visual and adaptive QA: what is deferred

NOT VERIFIED visual criteria do not mean the screens have no responsive code. They mean no rendered comparison has been captured across a representative viewport matrix. The checks include compact and tall phone aspect ratios, narrow widths, large system font scale, display scaling, system bars/cutouts/safe areas, text wrapping, card/strip clipping, keyboard-induced resize, vertical/horizontal scroll interaction, tap target appearance, contrast and comparison with approved source screenshots. These can be partially automated with emulator screenshot/layout tests at multiple Android sizes/font scales; they cannot be claimed as physical-device acceptance. The user has reserved the final physical-phone and actual Kodik playback check for after all implementation work.

### API archive

The additional archive uploaded 2026-11-29 contains 26 HEIC screenshots of Kodik API documentation (bd.kodikres.com). It documents /search and response fields including link, translation, seasons and episodes; with_episodes_data and with_seasons control the detailed episode/season data included. The existing architecture remains correct: Android calls the existing Yubera website endpoint /api/kodik; that website worker calls the authenticated Kodik API server-side using KODIK_API_TOKEN and returns validated player links; Android hosts the returned Kodik link in a WebView. Do not expose the Kodik API token in Android or duplicate the authenticated provider call in the app.


## Additional notification worker acceptance criteria — 2026-11-29

These supplemental criteria were added after reviewing the current notification worker and extracting the delivery sequence into a deterministic helper. They are not a claim of full WorkManager/OS integration coverage.

| Criterion ID | Atomic criterion | Evidence | Status | Boundary |
|---|---|---|---|---|
| NOTIFY-01 | The episode notification delivery path checks that the original account/session is still active before attempting delivery | `deliverEpisodeNotification`, `EpisodeNotificationDeliveryTest.staleSessionAtStartAbortsBeforePermissionOrDelivery` | PASS | Deterministic unit test of the session gate. |
| NOTIFY-02 | System notification permission/channel availability is rechecked immediately before episode notification submission | `EpisodeNotificationDelivery.kt`, worker `notificationsAllowed` callback, `unavailableSystemPermissionDoesNotSendOrMarkDelivered` | PASS | Unit-level check of the permission/channel gate; Android OS permission changes still require device/instrumentation coverage. |
| NOTIFY-03 | An episode is marked delivered only after the Android notification submission reports success | `deliverEpisodeNotification`, `successfulDeliveryMarksRecordOnlyAfterNotificationIsAccepted` | PASS | Ordering is unit-tested; the concrete NotificationManager path is not run by this test. |
| NOTIFY-04 | A failed notification submission returns the worker to retry without marking the episode delivered or advancing the watermark | `EpisodeNotificationDeliveryResult.RETRY`, worker maps RETRY to `Result.retry()`, `notificationFailureLeavesRecordUndeliveredForWorkerRetry` | PASS | Helper outcome and worker mapping are source-verified; full worker execution remains untested. |
| NOTIFY-05 | WorkManager worker orchestration, persisted delivery state, retries and account switching are covered end-to-end by automated integration tests | `EpisodeNotificationWorker`, `EpisodeNotificationDeliveryTest`, `AnimeEpisodeNotificationDaoTest`, `EpisodeNotificationWorkerIntegrationTest` | PARTIAL | New Android instrumentation tests execute `doWork()` with controlled dependencies and in-memory Room, verify accepted delivery is persisted and watermark advances, and verify rejected delivery retries without advancing the watermark. Real OS notification posting/revocation and worker-level account-switching remain unverified. |



## Latest CI verification — 2026-11-30

- CI run **#1038** (run ID `46393386028`) completed with **success** on commit `030ee04ddc7a6e2a3bef91c90c6bbc8007808028`.
- All three jobs passed: build/resources/lint/unit tests, navigation runtime API 28, and navigation runtime API 36.
- Run URL: https://github.com/makellodima5-cmyk/Yubera-Android-/actions/runs/46393386028
- This verifies the current changes through that commit. It does not close the remaining source-atomization, visual comparison, external service end-to-end, or physical-device acceptance gates.


**Audit recount correction (2026-11-30, current branch HEAD):** A programmatic recount of rows with unique canonical IDs (`PREFIX-N`) found **639 unique criteria**: **597 PASS, 2 PARTIAL, 39 NOT VERIFIED, 1 OUT OF SCOPE BY USER DECISION**, with **638 applicable criteria**. The earlier 638/592/637 totals were stale and are superseded. This is the ID-keyed register count; the 1,097 tracked-check summary is a different checklist and remains separately reported.


**Canonical status correction (2026-11-30, reconciled after NEWS-70):** A fresh ID/status recount found one criterion (`TITLE-39`) with the valid status text `PASS (source-level)`, which the strict status parser had omitted. The latest unique-ID totals are **639 unique IDs: 597 PASS, 3 PARTIAL, 38 NOT VERIFIED, 1 OUT OF SCOPE BY USER DECISION**; 638 applicable = 597 PASS + 3 PARTIAL + 38 NOT VERIFIED. The third PARTIAL is NEWS-70 (40,000-character article-body cap). This supersedes earlier 2-PARTIAL/39-NOT-VERIFIED recounts. No status conflicts or duplicate canonical IDs were found.

## API/runtime audit addendum — 2026-11-30
- Android collection detail now calls the existing server detail endpoint and maps `items` to catalog records in API order; pure tests cover order and missing catalog entries.
- Collection detail's `added_at` type now matches the server timestamp string.
- Live catalog API currently omits `screenshots` in returned anime records. Website code stores screenshot maps separately but does not attach them in `api.mobile.catalog.ts`; this remains a website API dependency.
- Friends search intentionally returns public profiles only; default profile visibility in the schema is private. Search visibility should be verified before classifying a specific account as undiscoverable.
- Profile edit request contract matches the current server action; the Android save state now reflects confirmed POST values and any successful refresh response.
- Production HTTP 500 root cause remains NOT VERIFIED pending authenticated server response, Cloudflare logs, or read-only production schema inspection.


## Device QA findings — follow-up batch 2026-11-30
- Android friend-search and collection responses fail JSON decoding because API results include SQLite numeric boolean values (`is_following: 0/1`, `liked: 0/1`); the DTO now accepts integer and boolean JSON forms.
- New-install/default settings now select DARK theme when DataStore contains no saved theme. Explicit stored LIGHT selections are preserved.
- Avatar preview frame is drawn within avatar preview bounds; selection thumbnails use contained dimensions. The system document picker grants URI-specific access and does not require broad gallery storage permission.
- About project artwork no longer crops the banner (FIT scaling).
- Friends and catalog search fields have rounded outlines and an explicit search icon.
- Profile save HTTP 400 response body still needs capture; backend frame asset IDs match Android names and avatar encoder targets JPEG 512px under 150KB. Root cause remains unconfirmed.
- Website slider visual, recommendation hero, announcement/news images, player error 153 and remaining card-layout deviations remain open for further source-level work and physical-device verification.


## Device QA continuation — batch 2 (2026-11-30)
- News images/videos: live Shikimori topic payload includes `html_footer` with image and YouTube markup; Android DTO and repository now decode/use `html_footer` and `html_body` for media extraction while the plain-text summary remains based on `body`. Unit coverage verifies extracted preview image, video URL, and video list.
- Home recommendation hero changed to the wide horizontal reference composition; welcome logo/CTA group is centered with the tagline between them.
- Category browse pages (popular/new/announcements/ongoing) use a two-column catalog-style grid and 50-item local pages; announcement badge replaces the rating chip.
- Catalog rating control replaced with a custom 0–10 range slider at 0.5 increments. Friends, catalog and news search fields are rounded and include search affordances.
- Anime detail actions are grouped into three reference-style actions when applicable; similar-title cards align metadata badges with the catalog style; comment input is rounded. Existing Kodik/WebView player behavior was retained.
- Random-anime poster increased to 164x250dp and keeps FIT scaling (no crop). About banner uses FIT.
- Default theme is DARK for new installs/missing preference. Explicit previously saved LIGHT remains respected.
- Remaining confirmed blocker: catalog screenshot assets exist in the website catalog state but are not attached by the website mobile API; Android DTO and display path already exist. Website changes were not made in this Android-only batch.
- Profile HTTP 400 is not closed: app now displays a sanitized backend error code from the HTTP response, but the specific server rejection still needs an app-side repro. No production data was accessed.
- UI pixel acceptance and physical-device acceptance remain NOT VERIFIED; CI emulators do not replace device testing.
