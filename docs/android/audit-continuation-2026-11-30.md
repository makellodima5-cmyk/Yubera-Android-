# Android audit continuation — 2026-11-30

## CI batching policy

Implementation/audit changes are being accumulated before the next push so GitHub Actions runs once on the consolidated commit. The previous current-head CI #1100 passed on commit `e9636407638e96530a699c47e0a10b648c3f35ba`, with build/resources/lint/unit tests and navigation instrumentation on API 28 and API 36. It does not validate the current uncommitted audit batch.

## Additional source-level fixes identified

- **Catalog search sorting:** query results previously always used relevance then rating, ignoring the selected sort option. Search now preserves relevance tiers (exact/prefix/contains/fuzzy) and applies the selected catalog/rating/year/title order within each tier. Added unit coverage for relevance preservation and sort selection.
- **Friends pagination stale response:** a load-more request now snapshots the search/tab request generation as well as query and tab, so a response from an earlier request generation cannot append to a same-query list after a refresh/restart.
- **Profile refresh account-switch race:** the profile refresh is now cancellable/generation-guarded. It rechecks the account identity after account profile retrieval and after the community-profile API response before updating UI state or account-keyed cache, preventing a delayed prior-account response from replacing current-account data.
- **Cancellation propagation:** cancellation is explicitly rethrown instead of treated as ordinary failure in Random Anime selection, editorial collections refresh, profile collections initial refresh, public profile loading, profile-edit avatar compression/refresh, support/payment ViewModel operations, library-sync worker, episode-notification worker, and SettingsViewModel catalog/profile refresh/logout paths. This preserves structured coroutine cancellation and avoids displaying cancellation as a network error or continuing a canceled save.

## Verification boundary

- No manual test suite was run during this audit batch, per the batching plan.
- The next CI will validate compilation, unit tests, lint/resources, APK assembly, and API 28/API 36 navigation instrumentation for the consolidated branch head.
- Physical phone QA and screenshot comparison remain deferred until implementation audit is complete and the user is ready to test.
- Remaining known acceptance gaps include visual/reference and large-font/accessibility viewport evidence, external Kodik playback/resume contract, real Telegram authentication/session/account switching, live community/profile actions, notification OS permission/delivery behavior, and the bounded News full-text storage contract.

## Scope

Android repository only. PR #18 remains Draft/Open and unmerged. No website repository, D1, or `main` changes.

## Findings from source + live endpoint audit (2026-11-30)

### Android collection detail
- **Confirmed Android defect:** `ProfileCollectionDetailScreen` used `action=me` collection summaries and resolved `animeIds` rather than calling the existing `GET action=collection&id=...` detail endpoint. The detail endpoint returns the ordered `items` array separately; Android now loads that endpoint and resolves its item IDs against the local catalog in server position order. Pure policy tests cover ordering, missing catalog records and duplicate records.
- Collection list/create action names and request keys inspected in Android and backend match (`action=me`, `collection.create`, `collection.update`, `collection.delete`, `collection.item.add`, `collection.item.remove`). This does **not** establish the cause of the reported production HTTP 500.

### Friends search
- Android and website use `GET /api/yubera/community?action=friends&q=...&page=...`; backend caps query length at 60 and page size at 30.
- Backend filters candidates to `yume_profiles.visibility='public'`. The profile schema migration defaults visibility to `private`; registered users who have not changed this setting are intentionally excluded from search. This may explain some not-found cases, but does not prove the visibility of the specific account reported.
- Live unauthenticated GET returns `{"authenticated":false}`; account-specific visibility/results were not inspected.

### Anime screenshots
- Live public `GET /api/mobile/catalog?page=1&pageSize=5` returned catalog revision 143, but none of the five returned anime objects had a `screenshots` field.
- Website source stores frames separately in `CatalogState.screenshots[animeId]`; `attachMobileCatalogScreenshots` exists but `api.mobile.catalog.ts` currently does not call it before returning page items.
- Android DTO, Room payload and detail UI already support/render `screenshots`. Therefore the current production absence is a **website mobile API response defect**, not a missing Android image widget. No synthetic image/poster fallback was introduced.
- No D1 migrations executed or replayed; physical-device testing was not claimed.

### Profile edit
- Android POST request (`profile.update`, `bio`, `visibility`, `avatarFrame`, `avatarDataUrl`) matches backend handler validation and update fields. Backend returns `{ok:true}`; Android subsequently GETs `action=me`.
- Android now updates the form/cache from the refreshed server profile when the GET succeeds. If the POST itself succeeded but the follow-up GET failed, the accepted form data is retained locally; the successful write remains tied to the POST acknowledgement.
- Collection detail `added_at` is returned by SQLite as a timestamp string; the Android DTO now models it as `String?`.

### HTTP 500 and website profile
- Website `action=me` performs many parallel database reads, then loads collection summaries. A schema/runtime exception would fail the whole response. Source confirms these SQL paths rely on YUBERA community tables and later profile/statistics tables.
- D1 inspection was unavailable through the connected read-only inspector (HTTP 405); no production rows, secrets, or logs were accessed. Root cause of the reported HTTP 500 remains **unconfirmed** pending an authenticated response or Cloudflare error log/production schema comparison.
- Website profile page calls the same `action=me` endpoint; its source includes loading/error handling, but authenticated production profile rendering could not be reproduced without a session. No website source was modified.


## Device QA follow-up — 2026-11-30
- Friends screen JSON failure is caused by SQLite integer boolean `is_following`; collection/create JSON failure is caused by integer boolean `liked`. Android parser now accepts numeric and boolean representations.
- Default theme changed to DARK for new installs and absent DataStore value; an explicit user choice of LIGHT remains respected.
- Profile edit: avatar upload uses the scoped Android document picker. Backend accepts JPEG/PNG up to 150KB and 4MP / 2048px. Current compressor sends 512x512 JPEG, so cause of HTTP 400 remains unconfirmed.
- Avatar frame drawing now fits the avatar preview bounds; About banner switched from crop to fit. Friends/catalog search UI now rounded and includes a search icon.
- No D1 migrations executed or replayed; no website source modified in this Android batch.


## Device QA follow-up — batch 2 (2026-11-30)
- Confirmed Shikimori API media discrepancy: current API response includes `html_footer` containing uploaded news image previews and embedded YouTube markup. Android DTO now includes `html_body`/`html_footer`; repository extracts media URLs from body + footer for both feed refresh and full-article refresh. New JVM test covers image and trailer extraction. Text preview continues to use the safe normalized `body` only.
- News search now uses rounded shape. Home recommendations hero is wide and places the badge top-left; welcome logo/tagline/actions are vertically grouped.
- Popular/new/announcements/ongoing category pages now show two columns, 50 titles per local page, using shared catalog poster styling. Announcement uses an `Анонс` badge instead of rating.
- Catalog minimum rating custom slider now matches website range behavior with 0.5 steps, rounded track and thumb.
- Anime detail action row contains Favorite/Later/Subscribe on three columns when width allows; related card badges moved to poster corners; comment input rounded. Existing WebView player kept in place. Random-anime poster enlarged to 164x250dp with FIT.
- Default theme changed to DARK for new installations and no stored value; explicit stored LIGHT remains untouched.
- Profile HTTP 400: error body is now read only for a safe whitelisted `error` identifier and shown in UI. Exact server rejection not yet reproduced. Avatar is compressed to 512x512 JPEG under backend limits; selected document picker uses scoped URI permission.
- Catalog screenshots remain blocked by existing website mobile endpoint: website stores screenshot maps separately, but its mobile handler does not attach them. No website API/UI changes, no D1 migration.
- Visual pixel comparison and physical-device acceptance remain open. No emulator-based CI result is presented as physical-device verification.
