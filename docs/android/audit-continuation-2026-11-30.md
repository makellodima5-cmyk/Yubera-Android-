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
