# Personal-profile specification audit — 2026-11-29

## Source and evidence

Original `YUBERA_Android_Profile_TZ.txt` was read from `Архив 2.zip`. Android files inspected: `ProfileScreen.kt`, `ProfileCounterPolicy.kt`, `ProfileCollectionCoverPolicy.kt`, `ProfileCollectionPoster.kt` and corresponding unit tests. Website `src/data/yubera-community.server.ts` was inspected read-only for the XP progress percentage contract.

## Verified implementation

- Header logo, notifications bell/unread dot, and Profile title.
- Account avatar/fallback, selected frame overlay, current name fallback, Plus badge (compact text, no crown), optional username and bio preview.
- Bio overflow detected at three lines; full bottom sheet includes close action and scroll behavior.
- Pencil-only profile edit action with 44dp touch target.
- Level/support combined card; no donation amounts; current level title and support title are data-driven.
- XP progress: website backend computes 0–100 percentage between current/next level thresholds; Android correctly converts to fraction. Maximum-level state and remaining XP are handled. Production/live authenticated response not tested.
- Three counters: all collections; sum of collection item counts, including duplicates across collections; public collection likes only. Tests cover public/private, fallback counts and empty state.
- Horizontal collection carousel; title cover selected only from IDs in that collection; empty/removed poster fallback; per-collection persisted rotation at most hourly; local selection without server job; cached selection retained for offline/error cases.
- Collection card title overlay, privacy, likes, click navigation and no three-dot menu.
- Friends, Legal Information and About destination cards. About uses BuildConfig version.
- Shared bottom navigation/Profile selection and re-tap scroll reset. Profile no admin panel or admin actions.
- Loading, empty, retry/error, cache/offline state handling is implemented in source.

## Remaining acceptance

Three supplemental criteria are NOT VERIFIED: responsive clipping/horizontal overflow across phone viewport widths, exact visual reference spacing/sizing/contrast, and touch-target/font-scale/accessibility visual validation across devices. These are intentionally deferred until the user's specified testing gate. No website changes were made.
