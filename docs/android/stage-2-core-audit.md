# YUBERA Android — Stage 2 Core Screens Audit

**Branch:** `codex/stage-2-core`  
**Base:** Stage 1 commit `7fa0f69ed88794a85a183f396c61196ca161c0c7`  
**Scope:** Home, Catalog and filter panel, anime title details, My, News and local news storage. Website/backend infrastructure is out of scope.

## Source of truth

Stage 2 work follows the screen specifications in the user-provided `Архив 2.zip` (14 specification documents). In particular:
- `YUBERA_HomeScreen_TZ.txt`
- `ТЗ_Каталог_Yubera.txt`
- `YUBERA_ТЗ_Панель_фильтров.txt`
- `YUBERA_ТЗ_Экран_тайтла.txt`
- `YUBERA_MySection_and_GlobalColor_TZ.txt`
- `YUBERA_Android_News_TZ.txt`

## Existing implementation discovered at Stage 2 start

- Home: sections for recommendations, continue watching, popular, new releases, announcements, ongoing, plus local recommendation snapshot policy and unread notification count.
- Catalog: two-column catalog screen, query/filter/sort state, draft/applied filters, refresh and pagination-related UI.
- Anime detail: detail UI, rating, description, frames, trailer/player integration, related titles and comments/social actions.
- My: favorites carousel, watch-later, subscriptions and watch history.
- News: category/query/bookmark state, featured card, list, bookmarks screen, ViewModel and repository contract.

These features already exist on the Stage 1 branch. Stage 2 must not blindly rewrite them. The next work is a source-level requirement audit, focused fixes, regression tests, and CI/device acceptance evidence.

## Stage 2 acceptance checklist

### Home
- Shared header/background and fixed bottom navigation; correct insets and scroll behavior.
- Recommendations are stable for 24 hours, based on history where available, exclude fully completed titles, and have a non-personalized fallback for new users.
- Continue-watching only shows eligible unfinished titles and preserves episode/voice preference where available.
- Popular titles use rating strictly greater than 8.5; new releases are within the last 365 days; announcements and ongoing sections use available source metadata without fabricated values.
- Horizontal sections, see-all navigation, random title and collections action; empty/loading/error/offline states.

### Catalog and filters
- Exactly two mobile columns; no decorative banners.
- Search and catalog state survive title navigation/return.
- Pagination/refresh behavior and ordering are deterministic.
- Filter panel: status, type, genres, age rating, year range, minimum rating; draft state, reset, apply/cancel and accessibility.
- Empty, loading, offline and error states; no fabricated ratings or metadata.

### Anime title
- Header/back navigation, hero metadata, rating and user-rating interaction, expandable description, frames/viewer, video modes, related titles, comments/replies/likes/own-comment deletion.
- Loading/partial/missing metadata and unavailable video handling.
- Correct route identity, safe player/WebView messaging, no UI thread or lifecycle leaks.

### My
- Circular/3D favorite carousel behavior including 0/1/2 items, reduce-motion behavior and correct title selection.
- Watch later, subscriptions and viewing history; empty/loading/offline states.
- Local/account-bound storage semantics remain correct.

### News
- Android fetches directly from Shikimori; Website backend is not used.
- Local normalization, cache, category classification, search, bookmarks and article detail.
- Manual refresh and background update constraints; cache available offline.
- No fabricated articles, dates, categories or trailer labels.
- Safe rendering of article content and external links; local bookmark/cache deletion semantics.

## Guardrails

- Android-only changes; do not touch Website UI/API, Workers, D1, Cloudflare or production configuration.
- Keep Stage 1 PR #10 open and Draft. Stage 2 is a separate branch and PR.
- Preserve established design system and behavior. Make focused changes only when a spec gap or defect is demonstrated.
- Automated CI does not replace physical-device QA, Telegram auth, notification, WebView/player or offline tests.


## Initial concrete findings and fixes

1. **Catalog filter overlay closure**: the prior implementation closed when tapping the dimmed outside area, while the filter-panel specification describes closing through the X or the filter button. The dim layer no longer dismisses the panel and consumes outside taps, so draft state is retained and underlying cards are not activated.
2. **Catalog reset semantics**: the prior Reset action immediately cleared applied filters as well as draft state. It now resets the draft only; the user can apply the reset explicitly. This preserves the currently applied catalog results until Apply, matching the specification's recommended behavior.
3. **Regression coverage added**: combined filter criteria, keyboard-layout search, multi-genre matching, deterministic sorting, and year validation tests were added in `CatalogFilterSortTest.kt`.

CI limitation: repository file commits made through the connected GitHub API did not trigger new Actions runs. The existing run is on the initial Stage 2 audit commit and does not include the later regression-test/fix commits. The current head therefore still requires CI execution from a normal push/Actions-capable workflow trigger.

4. **Home poster sizing**: the horizontal Home poster cards were fixed at 150 dp, smaller than the two-column Catalog cards. Their width is now calculated to match the Catalog grid at typical phone widths, with a minimum usable width for narrow screens. A sizing regression test covers common widths.

5. **Catalog overlay interaction**: outside taps are now consumed by the dim layer without closing the panel or activating a card underneath; closing remains explicit.
6. **My carousel regression tests**: existing Stage 1 policy tests already cover empty, one, two, three/four, and five-plus favorite collections; a duplicate Stage 2 test file was removed.


## Baseline CI

Run `46173435498` completed successfully on the initial audit-only Stage 2 commit: build/resources/lint/JVM tests, plus navigation instrumentation on API 28 and API 36. This run predates the current Stage 2 code/test changes, so it is baseline evidence only—not verification of the latest head.

7. **Anime comments ownership actions**: the previous UI exposed a direct delete icon for own comments. The title specification calls for an overflow menu visible only on own comments, with the single action “Удалить комментарий”. The UI now uses that menu and preserves the existing delete-confirmation flow.

8. **Continue-watching voice preference (fixed)**: added account-scoped preferred voice ID/name, Room migration 12→13, restoration in the standalone player and anime-detail embedded player, persistence when episode/voice changes, and Home-card voice display. Voice preference remains local and is not included in Telegram library sync. Regression tests cover standalone-player source selection and episode preservation when switching voices. This is not CI-verified.

9. **News background refresh (confirmed missing at start)**: `YuberaApplication` scheduled catalog, library, episode-notification and update-check jobs, but no News job. Added a WorkManager worker and a 24-hour periodic scheduler constrained to connected network and battery-not-low; it calls the local NewsRepository with `force=false` so repository cache freshness policy remains in control. This is not yet CI-verified.

10. **News feed cache size (fixed in latest audit)**: feed refresh previously persisted each article's full normalized body (up to 40,000 characters) even though the News specification says not to fetch/store full article text for every feed item unnecessarily. Feed rows now retain only summary and media/category metadata, while an already-cached full body is preserved; the full body is fetched and cached on article open. Added a regression test verifying feed refresh leaves `bodyText` empty for a newly discovered article. Latest commit is not CI-verified.

11. **Continue-watching preferred voice (implemented, migration added)**: added local account-scoped fields `preferredSourceId` and `preferredSourceName` to anime progress, Room migration 12→13, restoration logic that prefers the saved source when it contains the saved episode, safe fallback to another source containing the episode or the first available source, and persistence when source/episode is selected. Home Continue Watching cards display the saved voice. The preference is intentionally local and is not included in Telegram library sync payload. Added unit tests for source restoration fallback cases, preserving the current episode when switching voices, and restoring voice in the anime-detail player. This is not CI-verified yet.

12. **News cache freshness separation (implemented)**: feed cache refresh and full article fetch now have separate timestamps. This prevents refreshing the feed from resetting a previously fetched full article's 24-hour cache age. Room migration 13→14 adds the feed timestamp; DAO feed TTL now uses that timestamp. Added tests for feed body omission and independent article/feed cache age. This is not CI-verified yet.

13. **Catalog reset semantics corrected against source TZ**: the earlier draft-only reset behavior did not match the filter-overlay specification, which explicitly requires clearing both draft and applied filters while leaving the panel open. Reset now clears both, returns to page 1/top, and does not close the overlay. Page navigation closes the panel explicitly.

14. **Voice-specific subscription notification gap (not fixed)**: the anime-detail subscription dialog allows choosing a voice, but the current subscription entity and notification worker track releases by Shikimori title/episode count only. The selected voice is not stored or used by notifications. Implementing voice-specific notifications would require an Android-side data/model and release-detection design; it is not safe to claim the selection works. No backend changes were made.

15. **Player voice switching behavior (implemented)**: switching source in the standalone player now keeps the currently selected episode if that episode exists in the new source, otherwise falls back to the new source's first episode. Anime-detail player restores the saved source/episode, persists voice changes, and has focused selection-policy tests. Still CI-unverified.

16. **Episode completion tracking (fixed)**: sequential advancement previously failed to move the completion watermark beyond the first sequentially completed episode and could preserve a stale completion timestamp. The policy now advances the highest completed episode and timestamp, and merge preserves the highest completion marker when the user returns to an earlier episode. Added regression tests for sequential advancement and non-regression. Not CI-verified.

17. **Anime subscription UI state (fixed)**: the detail screen previously treated an unsubscribed tombstone row as an active subscription. UI state now checks `isSubscribed`, with focused regression tests.

18. **My section loading/offline states (implemented)**: MyViewModel now performs a stale-safe catalog refresh when opened, exposes loading/error state, and provides retry. My screen displays a loading indicator instead of prematurely claiming empty collections and shows an offline/error retry when catalog refresh fails. Not CI-verified.

19. **Subscription dialog actions (fixed)**: the dialog previously mislabeled its dismiss action as cancellation of subscription even for a new user and created an unnecessary unsubscribe tombstone on cancel. It now shows “Отмена” for a not-yet-subscribed user and only performs unsubscribe when an active subscription exists.

20. **News feed payload size (remaining verification gap)**: the feed endpoint DTO includes a `body` field, and the repository now avoids storing full bodies for feed rows. However, it has not been verified whether Shikimori's list endpoint can omit `body` from the response; if it always includes full text, network transfer still exceeds the TZ's ideal. Current implementation does not fetch full detail per feed item, but this endpoint-level payload behavior remains to be checked against official API documentation/response.

21. **Local voice preference survives cloud progress merge (fixed)**: Telegram library sync intentionally excludes preferred voice, but a winning remote progress row previously replaced the local source fields with null. Progress merge now preserves the local preferred source ID/name when the remote row omits them. Added regression test. Not CI-verified.

22. **Anime comments avatars (implemented)**: root comments and replies now render author avatars when an HTTPS avatar URL is available, with a neutral placeholder otherwise. This closes a visual requirement from the title-screen TZ. Not CI-verified.

23. **Home poster title placement (implemented)**: popular/new/ongoing horizontal poster cards now overlay the title at the bottom of the poster with a gradient, matching the Home screen TZ. Catalog cards retain their separate title-below-poster layout. Width and poster ratio remain shared with the mobile Catalog grid.

24. **News summary cache compactness (implemented)**: cached feed summaries are capped at 600 characters instead of 2,400, with a regression test. Full body remains limited to 40,000 characters and is fetched only on article open. Not CI-verified.

25. **News search category keywords (implemented)**: local search now matches localized/common keywords for the assigned News category (announcements, new seasons, industry, events, interviews), not only raw enum names. Added tests. Not CI-verified.

26. **Subscription voice limitation made explicit in UI**: the dialog now states that the selected voice is not saved and does not affect title-level notifications, preventing the temporary choice from being mistaken for an implemented voice-specific subscription.

27. **Home poster border (implemented)**: added a subtle orange-tinted outline to the Home vertical poster cards, as specified for Popular/New/Ongoing.

28. **My favorites loading skeleton (implemented)**: the section now displays three neutral poster-shaped placeholders while catalog data loads, instead of an app-wide spinner that hides the rest of the screen. After load it transitions to real favorites or the proper empty state.

29. **Home/Catalog card-title specification conflict documented**: Catalog TZ §15 describes Home Popular/New titles below posters, while Home TZ §§6–9 explicitly place Popular/New/Ongoing titles over the poster's lower gradient. Current Home implementation follows the screen-specific Home TZ (overlay); Catalog screen continues to follow its own title-below-poster rule. This is a source conflict, not an accidental inconsistency.

## Stage 2 source audit — implementation pass status

- **Home:** section order, recommendation snapshot policy, continue-watching, popularity threshold, 365-day release window, announcements, ongoing, random title, collections action and poster card sizing/overlay reviewed against Home TZ. Known completion inference limitation: the external WebView player cannot report playhead; sequential episode advance is used to infer completion.
- **Catalog:** 2-column grid, 50-item pages, search, filter criteria, state preservation, repeat-tab reset, filter overlay and reset/apply behavior reviewed against Catalog and filter-overlay TZ.
- **Anime detail:** metadata, actions, rating, description, frames, embedded player/trailer, related titles and comments reviewed. Preferred voice persistence restored in both player surfaces; comment avatars and own-comment overflow actions fixed. Source-specific subscription notification tracking remains unsupported by the current title-level notification model.
- **My:** favorites carousel, empty state, watch-later/subscriptions/history routing, catalog loading/offline retry reviewed; loading skeleton added.
- **News:** device-side Shikimori API, local category/search/bookmarks/cache/article rendering and manual/background refresh reviewed. Feed cache stores compact summaries; feed/article freshness separated. The list endpoint's actual payload size/body omission support is still unverified.

**Implementation pass:** code changes and source-level audit are complete for Stage 2 Android scope. **Acceptance remains pending** a fresh Actions build/test/instrumentation run and physical-device QA; current GitHub API commits did not trigger Actions. No Website/backend/Cloudflare changes. `main` and PR #10 remain untouched.

30. **Anime trailer WebView hardening (implemented)**: trailer IDs are validated before use; embed switched to privacy-enhanced YouTube host; file/content access and multiple windows disabled, mixed content blocked, Safe Browsing enabled where supported, third-party cookies disabled, navigation restricted to allowed HTTPS embed hosts, and the WebView is cleared/destroyed on release.
