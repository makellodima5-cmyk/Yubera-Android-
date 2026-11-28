# Stage 1–3: atomic specification compliance matrix

Audit basis: the 14 original TXT specifications supplied in `Архив 2.zip`, read individually. This matrix records code-level evidence and distinguishes UI presence from runtime/backend evidence. It is a working audit, not a 100% acceptance claim.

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

## 1. Personal profile

| Requirement (atomic) | Evidence | Status | Notes |
|---|---|---|---|
| Graphite profile background and neutral card surfaces | `ProfileScreen.kt`, shared `Color.kt` theme tokens | PASS | Code evidence; no screenshot comparison. |
| Centered header logo and notification action | `ProfileScreen.kt:100-111` | PASS | Unread dot shown when count > 0. |
| Avatar, frame, display name, PLUS label, username | `ProfileScreen.kt:115-158` | PASS | PLUS is text-only, no crown. |
| Bio preview detects actual 3-line overflow | `ProfileScreen.kt:142-154` | PASS | Opens full bio BottomSheet. |
| Full bio sheet scrolls and dismisses through Material sheet | `ProfileScreen.kt:86-98` | PARTIAL | Swipe/outside/system-back delegated to Material3; runtime interaction not specifically asserted. |
| Edit entry is pencil-only icon | `ProfileScreen.kt:157-158` | PASS | IconButton with accessible label. |
| Level and support share one card | `ProfileLevelSupportCard` | PASS | XP, title, support title displayed together. |
| Support card omits donation amount | `ProfileLevelSupportCard` | PASS | Displays support title only. |
| XP total, next threshold, remaining XP, maximum level | `ProfileLevelSupportCard` | PASS | Uses API-provided XP values. |
| Counters show collections, total entries, collection likes | `ProfileScreen.kt:180-184` | PARTIAL | UI uses backend aggregate fields; aggregate correctness cannot be proven from Android client. |
| Collections render horizontally | `ProfileScreen.kt:196-236` | PASS | Card opens by collection ID. |
| Cover comes only from a title inside the collection | `chooseCollectionCover` | PASS | Candidate IDs filtered against `collection.animeIds`. |
| Cover rotates no more than once per hour per collection | `selectCollectionCoverId`, SharedPreferences | PASS | ID and timestamp are persisted per collection. |
| Empty/offline cover uses persisted ID or placeholder | `chooseCollectionCover` | PARTIAL | Cached ID used if still in collection; otherwise placeholder. Actual Coil offline image behavior not asserted. |
| Cover updates when async catalog posters arrive | `ProfileCollectionCoverPolicy.kt`, `ProfileCollectionCoverPolicyTest.kt`, `ProfileScreen.kt` key | PASS | Compose key now includes catalog ID/poster URL fingerprint. |
| Collection card shows privacy and likes | `ProfileScreen.kt:217-230` | PASS | Public/private label and like count. |
| Friends, Legal, About are destination rows | `ProfileScreen.kt:238-245`, `AppNavHost.kt` | PASS | Routes exist; detailed content belongs to separate TЗ. |
| App version shown from BuildConfig | `ProfileScreen.kt` | PASS | Uses `BuildConfig.VERSION_NAME`. |
| Re-select Profile tab resets scroll | `AppNavHost.kt` profile reset nonce, `ProfileScreen.kt:75` | PASS | Code-level route/reset evidence. |
| Offline/error/loading/empty states | `SettingsViewModel.kt`, `ProfileScreen.kt:162-204` | PARTIAL | Cache-first loading and retry visible; not every network failure case has a dedicated test. |
| No admin panel/links/buttons on profile page | `ProfileScreen.kt` and profile route | PASS | Profile itself has no admin panel; admin frame editing is separately entitlement-gated. |
| Mobile no clipping/no whole-page horizontal scroll | Compose scroll/layout source | NOT VERIFIED | Requires visual tests across device widths; phone QA deferred. |

## 2. Profile edit

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header/back control, centered horizontal logo | `ProfileEditScreen.kt` | PASS | Shared horizontal asset. |
| Editable bio limited to 250 characters | `ProfileEditViewModel.setBio` | PASS | Uses `take(250)`. |
| Public/private selector updates draft | `ProfileEditViewModel.setVisibility` | PASS | State held in ViewModel. |
| Frame groups separated by entitlement (support/Plus/admin) | `ProfileEditScreen.kt`, `isProfileFrameAvailable` | PASS | Admin frames require admin entitlement; Plus requires Plus. |
| Avatar input maximum 2 MiB | `compressAvatar` | PASS | Raw byte limit checked before decode. |
| Avatar center-cropped and resized to 512×512 | `compressAvatar` | PASS | Samples, center-crops, scales, JPEG compresses. |
| Avatar upload payload bounded | `compressAvatar` | PASS | Quality loop and 150,000-byte rejection. |
| Invalid/unavailable frame cannot be saved | `isProfileFrameAvailable`, `save` | PASS | Checked before API update. |
| Save persists then refreshes visible parent profile | `ProfileEditScreen.onSaved`, `AppNavHost.kt` parent ViewModel refresh | PASS | Refresh runs before popBackStack. |
| Cancel/back warns when draft differs | `ProfileEditScreen.leave` | PASS | Compares bio/visibility/frame/avatar. |
| System Back dismisses discard dialog instead of re-triggering leave | `BackHandler(!saving && !confirmDiscard)` | PASS | Correctly disabled while dialog is open. |
| Picker cancellation preserves previous draft | Activity result callback | PASS | Null URI does not overwrite selection. |
| Discard confirmation and save failure preserve state | `ProfileEditViewModel.save` | PARTIAL | State remains in VM while route is alive; not verified across process recreation. |
| UI adapts to small phones | Scrollable form and safe spacing | NOT VERIFIED | Physical UI checks deferred. |

## 3. Horizontal header logo

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header uses horizontal orange symbol + white YUBERA wordmark | `yubera_logo_transparent.webp`, `YuberaLogo.kt` | PASS | Asset is the project's horizontal variant. |
| Transparent WebP asset | Binary WebP inspection | PASS | VP8L alpha-is-used bit verified for asset SHA `d7d7b7dbe77f1cafee70b79389e1000107827f81`. |
| Centered and sized consistently in headers | Home/Profile/News/title screen components | PASS | Source/layout inspection. |
| Clipping and contrast at all supported sizes | Visual evidence absent | NOT VERIFIED | No screenshot-based viewport audit. |

## 4. Anime title detail and player

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Header back action and YUBERA logo | `AnimeDetailScreen.kt` | PASS | Shared logo component. |
| Main poster/title/status/year/episode/genres and action controls | `TitleHero`, `AnimeDetailScreen` | PASS | Data-bound to catalog model. |
| Favorite and Watch Later actions | `AnimeDetailViewModel` and local library repo | PASS | Local library state. |
| Subscription for ongoing titles | `AnimeDetailScreen`, `AnimeDetailViewModel`, local library repository | PASS | Subscription is limited to ongoing title controls. |
| Subscription bound to selected voice/source ID | `AnimeSubscriptionEntity.voiceId`, Room migration 14→15, `AnimeDetailViewModel`, `EpisodeNotificationWorker` | PASS | The selected Kodik source ID is persisted locally; the worker uses only that source's episode list and never falls back to another voice. Tests cover exact voice selection and watermark reset on voice change. |
| Community and personal rating controls | `RatingSection`, `AnimeDetailViewModel` | PASS | API-backed rating state. |
| Description expands based on actual visual overflow | `onTextLayout.hasVisualOverflow` | PASS | Replaced fixed character-count heuristic. |
| Screenshots horizontal and open larger viewer | `FrameViewer` in `AnimeDetailScreen` | PASS | Up to 10 screenshots. |
| Anime/trailer modes based on availability | `AnimeDetailScreen` | PASS | Modes only shown when both sources exist. |
| Voice selection shown as dropdown | `OutlinedButton` + `DropdownMenu` | PASS | Corrected from horizontal chips. |
| Episodes selectable and display persisted progress | `EpisodeProgressPresentation`, tests | PARTIAL | Presentation supports progress and completed flag. |
| Playback progress sourced from actual player playhead | `KodikEmbedWebView`, `PlayerViewModel` | BLOCKED | External iframe exposes no JS bridge/currentTime/duration to host. Current app records opened episode and inferred sequential completion, not true playback position. |
| Completion persists accurately at playback threshold | `EpisodeCompletionPolicy`, `PlayerViewModel` | BLOCKED | Actual duration/position are unavailable from current player integration. |
| Similar titles and comments/replies/likes | `relatedAnime`, `CommentsSection` | PASS | Client code supports these blocks. |
| Responsive visual details of title screen | Compose layout only | NOT VERIFIED | Needs render/screenshot comparison. |

## 5. Catalog

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Catalog grid, poster and metadata | `CatalogScreen.kt`, catalog models | PASS | UI and resource references present. |
| 50-item pagination | `RemoteCatalogRepository.kt`, `CatalogPaginationPolicy` tests | PASS | Page size 50. |
| Ordering and filtering use deterministic policies | `CatalogSortOrder.kt`, pagination/filter tests | PASS | Code-level unit coverage. |
| Search and return-state restoration | `CatalogViewModel`, nav state | PARTIAL | Needs specific runtime assertion for every reset/return path. |
| Filter panel overlays grid without shifting search/grid | `AnimatedVisibility` overlay | PASS | Layout remains over content. |
| Filter draft survives close/reopen | `CatalogViewModel.draftFilters` | PASS | Draft lives in VM. |
| Filter Reset clears both draft and applied values to defaults | `CatalogViewModel.resetDraft`, `CatalogViewModel.resetFilters`, `CatalogFilterSortTest` | PASS | Clears local filter state and displays the unfiltered catalog. No network search is triggered. |
| Filter Reset leaves overlay open | `CatalogScreen`, filter reset callback | PASS | Reset does not mutate the panel visibility state. |
| Filter Apply updates results, resets pagination to page 1 and closes panel | `CatalogViewModel.applyFilters`, `CatalogScreen` | PASS | Explicit apply path; screen resets page and scroll position. |
| Dropdowns close on outside click and selection | `DropdownMenu.onDismissRequest` | PASS | Standard menu behavior. |
| Filter open/close motion honours Reduce Motion | `rememberSystemAnimationsEnabled` | PASS | Enter/exit transitions disabled for reduced motion. |
| Filter visual quality on multiple screen widths | No render evidence | NOT VERIFIED | Device QA deferred. |

## 6. Home

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Required section ordering and fixed bottom navigation | `HomeScreen.kt`, `AppNavHost.kt` | PASS | Sections/routes present. |
| Recommendation uses anime screenshot frame when available | `HomeComponents.kt` | PASS | Uses first screenshot original URL; banner/poster fallback. |
| Popular threshold and new release window | `HomeRecommendationPolicy.kt`, tests | PASS | Rating >8.5; release window 365 days. |
| Continue watching, ongoing, announcements, random and collections | `HomeViewModel`, `HomeScreen` | PARTIAL | Main features present; every empty/offline state not independently tested. |
| Refresh/cache/runtime behavior | Home repository/cache and tests | PARTIAL | Need complete network/offline integration proof. |
| Reduce Motion | `rememberSystemAnimationsEnabled` | PASS | Home uses shared observer. |
| Visual adaptation and no clipping | Compose code only | NOT VERIFIED | No visual/device evidence. |

## 7. Registration

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Uses same static login background asset | `RegistrationScreen` | PASS | Shared `yubera_login_background`. |
| Vertical logo and Registration heading | `AuthNavHost.kt` | PASS | Vertical transparent logo. |
| Telegram-blue single primary registration CTA | `TelegramActionButton("Зарегистрироваться")` | PASS | No additional form/provider. |
| Link “Или войти” routes to Telegram sign-in | Auth NavHost | PASS | Existing authorization URL with registration/sign-in route. |
| No email/password or extra auth inputs | Auth screen code | PASS | No additional inputs. |
| Existing Telegram flow used, no new endpoint | `AuthViewModel.createAuthorizationUrl("register")` | PASS | Reuses existing auth URL. |
| Low-height responsive layout | Safe drawing + weighted spacers | PARTIAL | Code adaptation exists; visual rendering not verified. |

## 8. Vertical logo

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| File named `yubera_logo_vertical.webp` | drawable-nodpi resource | PASS | Exact asset name. |
| WebP format | RIFF/WEBP header inspected | PASS | Binary format confirmed. |
| Alpha channel is used | VP8L bitstream alpha-is-used bit | PASS | Asset SHA `73678d4373bf2c437c11708979bcd0b0ff2037ac`. |
| Correct logo only, no embedded background/extra design | Asset binary visual semantics | NOT VERIFIED | Alpha confirmed; visual content not independently rendered here. |
| Used on Splash/Welcome/Login/Registration | Resource references | PASS | Code uses vertical logo. |
| Scaling/position on supported sizes | Layout source only | NOT VERIFIED | Requires screenshots at multiple viewport sizes. |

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
| Visual responsiveness and accessibility | Source only | PARTIAL | Semantics and safe drawing used; not rendered on device. |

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
| Article content fully offline for any bookmarked feed item | `RemoteNewsRepository.setBookmarked`, `refreshArticle`, `NewsViewModel`, `RemoteNewsRepositoryTest` | PASS | Adding a bookmark now fetches and persists the bounded full article first. On fetch failure no offline bookmark is created; UI reports the error. |
| Full article detail if already cached | `observeNewsArticle`, `refreshArticle` | PARTIAL | Cached Room row renders immediately; network refresh attempted in init. |
| External URLs from HTML safe and accessible | PR changes in `RemoteNewsRepository.kt`, `NewsDetailScreen.kt`, tests | PASS | Preserves validated HTTPS links, explicit chooser action. |
| Shikimori feed payload size bounded/validated | Official API docs and repository | NOT VERIFIED | `body` is returned in list payload; live payload size samples not measured. Docs: https://shikimori.io/api/doc/1.0/topics |
| Bookmarks update local list and persist offline | Room bookmark DAO, NewsScreen | PASS | Separate table and Flow. |
| Back navigation restores feed context | Shared NewsViewModel scoped to News back stack | PASS | Feed state remains on original nav stack. |
| Visual reference matching | Compose code only | NOT VERIFIED | No screenshot comparison. |

## 12. Filter overlay

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Overlay opens from filter button without shifting grid/search | `CatalogScreen.kt` | PASS | Uses overlay visibility over existing content. |
| Open/close animation transforms button/panel | `AnimatedVisibility` | PARTIAL | Panel motion present; button halo/morph reference not quantitatively verified. |
| Close via X or repeated filter button | `CatalogScreen` | PASS | Explicit handlers. |
| Panel remains open on backdrop click if specified | `CatalogScreen` | PASS | Detailed TЗ says close via X/repeated button. |
| Status/type/genre/age controls | Filter panel controls | PASS | Dropdown menus; multi-genre behavior to verify against data enums. |
| Year from/to validation | `CatalogFilters` and UI | PARTIAL | Fields exist; boundary interactions need more tests. |
| Minimum rating slider | Filter panel | PASS | Slider is implemented. |
| Dropdown dismisses outside / after selection | Material3 DropdownMenu | PASS | onDismissRequest and item handlers. |
| Reset draft stays in panel, does not auto apply | `resetDraft` | PASS | Automated unit scenario added. |
| Apply sets applied filter and closes | `applyFilters` and panel callback | PASS | Source verified. |
| Accessibility/keyboard/input robustness | Compose defaults and tests | PARTIAL | Not fully audited on device. |

## 13. Splash

| Requirement | Evidence | Status | Notes |
|---|---|---|---|
| Uses vertical logo and splash background | `StartupScreen.kt` | PASS | Correct drawable resources. |
| Minimum three-second display from first visible composition | Branch `StartupScreen.kt`, `MainActivity.kt` | PASS | Measures `elapsedRealtime` from first composition and waits remaining time. |
| Keeps screen until app ready | `StartupCoordinator`, `StartupScreen` | PASS | Ready state drives callback. |
| Spinner while initializing | `StartupScreen.kt` | PASS | Animated circular indicator when motion allowed; static indicator for reduced motion. |
| Decorative orange wave/light animation | `SplashWaves` | PASS | Canvas shader implementation present. |
| Decorative motion disabled under Reduce Motion | Updated branch `StartupScreen.kt` | PASS | Infinite transition is not created when reduceMotion=true. |
| No blank/black transition frame | Emulator navigation tests | PARTIAL | API28/API36 navigation tests pass; frame-by-frame visual proof absent. |
| Visual mascot composition on all screen ratios | Resource and adaptive layout | NOT VERIFIED | No rendered screenshot QA. |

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
| Card shows rating/age/title overlay/filled red heart | `Poster` in MyScreen | PARTIAL | Component source present; badge visual/overlap on narrow layouts not screenshot-verified. |
| Remove favorite and recenter after central deletion | `MyScreen.kt` | PASS | Center updates around remaining list. |
| No three-dot menu | `MyScreen.kt` | PASS | No overflow menu in Favorites block. |
| Watch Later/Subscriptions/History tiles route to separate lists | `MyScreen.kt`, `AppNavHost.kt` | PASS | Screens backed by Room list data. |
| Bottom nav My active and repeat selection resets | `AppNavHost.kt` | PASS | Reset nonce logic. |
| No clipping/vertical scroll conflict on mobile | Source only | NOT VERIFIED | Visual/device QA intentionally deferred. |

## Cross-document blockers and remaining work

1. **True playback progress and completion — BLOCKED:** external Kodik iframe is hosted cross-origin inside a WebView without a documented player telemetry interface in the current integration. The app currently records episode open and sequential-advance inference, not actual playhead/duration. This is not treated as proven 90% viewing progress.
2. **Shikimori list payload size — NOT VERIFIED:** API list includes body and no field selection parameter was identified in the supported REST endpoint. Need live sample measurement before claiming transfer/memory bounds.
4. **Shikimori list payload size — NOT VERIFIED:** API list includes body. Need actual sample sizes to judge memory/bandwidth impact.
5. **Profile counters backend aggregation — PARTIAL:** Android trusts profile API fields; aggregate formulas need backend evidence/contract tests.
6. **Visual screenshot acceptance / low-end screen clipping — NOT VERIFIED:** no reference screenshot render comparison. Physical Android phone QA is deliberately deferred to final app-completion stage per user request.

## Validation evidence

- Original main baseline Run #671 on SHA `1450c7717d0d324eab39fec2a7c7d560eb85541c`: 3/3 jobs passed.
- PR #18 branch `codex/stage-1-3-full-spec-audit` adds profile/splash/news/catalog fixes, voice-specific subscriptions (local persistence plus Kodik source-specific polling), and offline bookmark prefetch with unit tests.
- CI after the latest code changes is not yet confirmed green; the latest run must complete on the exact branch HEAD before acceptance.
- Passing CI does not prove full specification compliance.
- Passing CI does not prove full specification compliance.
- Physical phone QA is deferred and is not a current code-audit blocker.
