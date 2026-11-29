# Android player integration audit — 2026-11-29

## Scope and authority

User clarification: the anime player is embedded in the Android app as a WebView and is tied to the existing website/Kodik player. Android is the primary repository. The website repository is read-only for inspection and may only receive narrowly scoped Android-sync changes with explicit need; no website design or unrelated user-facing functionality may be modified. No physical-phone QA is permitted until all 14 original specifications and additional specifications are completed.

## Evidence inspected

Android PR branch `codex/stage-1-3-full-spec-audit`:
- `app/src/main/java/com/yubera/app/features/anime/AnimeDetailScreen.kt`
- `app/src/main/java/com/yubera/app/features/anime/EpisodeProgressPresentation.kt`
- `app/src/main/java/com/yubera/app/features/anime/AnimeDetailViewModel.kt`
- `app/src/main/java/com/yubera/app/features/player/PlayerScreen.kt`
- `app/src/main/java/com/yubera/app/features/player/PlayerViewModel.kt`
- `app/src/main/java/com/yubera/app/core/player/KodikPlaybackTelemetry.kt`
- `app/src/main/java/com/yubera/app/core/player/KodikResumeUrlPolicy.kt`
- `app/src/main/java/com/yubera/app/data/player/RemoteKodikRepository.kt`
- `app/src/main/java/com/yubera/app/data/player/KodikApi.kt`
- player-related unit tests and existing `docs/android/kodik-player-telemetry-verification.md`

Website repository `makellodima5-cmyk/-YUME-Website` on `main`, inspected read-only:
- `src/routes/api.kodik.ts`
- `src/routes/anime.$animeId.tsx`
- `src/data/kodik-playback-events.ts`
- `src/data/playback-progress.ts`
- related tests and `docs/technical/kodik-availability.md`

## Findings

1. **WebView architecture — PASS (code-level).** Android embeds the Kodik episode URL in a WebView wrapper/iframe. No native player is being introduced; this matches the original title-screen specification.
2. **Voiceover dropdown — PASS.** The title screen uses an outlined button and dropdown menu populated from available Kodik sources.
3. **Episode selector — PASS.** Actual episode entries are rendered in a horizontal LazyRow, selected state is tracked, and progress cards are used.
4. **Progress indicators — PASS (policy/code-level).** The current episode fraction, completed episodes, and future episodes are handled by presentation policy and tests.
5. **Resume — PASS (source-level).** Android restores saved unfinished progress and builds the WebView URL with `start_from` seconds. The existing website route uses the same parameter. This confirms the app-to-site/player handoff in source; actual Kodik playback/resume is reserved for the user's final physical-phone acceptance.
6. **Telemetry — PASS (protocol/code-level).** The wrapper checks iframe source and trusted HTTPS origin and parses time/duration/seek/pause/start/end events. Existing live-bundle verification documents the event protocol, but does not establish playback success on every source/device.
7. **Persistence and synchronization — PASS (code-level).** Playback snapshots are persisted locally and synced remotely with throttling and explicit completion handling. End-to-end runtime delivery and cross-client verification remain deferred.
8. **Fullscreen — PASS (code-level).** WebChromeClient custom view handling, fullscreen dialog, sensor-landscape request, orientation restoration and Back handling are implemented. Physical-device validation is deferred.
9. **WebView security — PASS (code-level).** File/content access, mixed content and multiple windows are disabled; navigation is limited by the trusted HTTPS Kodik host policy.
10. **Season metadata — PARTIAL / NOT VERIFIED.** The mobile catalogue contract currently has no `seasonNumber` field in the website `Anime` type or `/api/mobile/catalog` projection, and the Android `AnimeCatalogDto` / `AnimeCatalogItem` likewise have no season metadata. The title TЗ says to show season only when available and explicitly excludes a season selector in the player, so no season is fabricated. The cross-device library-sync contract does support `seasonNumber`: Android serializes/restores it, and the website validates/stores it and projects it into viewing history. A player bug that cleared an already-known season when changing episode has been fixed by retaining a previously stored positive value. However, Android's Kodik DTO still models only the top-level first-season `episodes` projection; the website's `/api/kodik` route may additionally return a `seasons[]` array for WorldArt-backed sources. Full multi-season/part-to-catalog-card mapping remains NOT VERIFIED until the source data model and server import contract are reconciled.

## Website boundary

Inspection was read-only. No website code, database migration, design, deployment, or user-facing behavior was changed. The website's `start_from` usage is evidence of existing cross-client parameter parity, not a guarantee from Kodik.

## Deferred acceptance

All physical-phone and playback QA remains deferred per user instruction. Code-level PASS does not mean playback has been physically validated. Resume remains PARTIAL until a reliable contract or authorized playback validation confirms it.


## Cross-repository contract follow-up — 2026-11-29

The previously connected website repository is accessible for read-only source inspection. The following exact source files were checked on its `main` branch:

| Contract | Website evidence | Android evidence | Result |
|---|---|---|---|
| Mobile catalogue season metadata | `src/data/anime.ts` (blob `a7263bf74002e7dd4e31ac20f531130834b7ee11`) defines the public `Anime` shape without `seasonNumber`; `src/routes/api.mobile.catalog.ts` (blob `71933295a5cde3ccf67a8817bef0c677c052247f`) returns the catalogue item objects directly. | `AnimeCatalogDto` blob `121226bc1891846921cfd2bc06c7281513ad638b` and `AnimeCatalogItem` blob `070dbb51d68c4c885a0dc6762e2939d5bf69d6fc` do not define it. | No catalogue season badge can be populated from this contract today. Omit rather than infer. |
| Library progress season sync | `src/data/telegram-library-sync.server.ts` (blob `8256d942f2a506af388e6031026309704a091449`) validates `seasonNumber`, stores progress payloads and projects season/episode into viewing history. | `TelegramLibrarySyncApi` blob `3627cfe43e0e0c69e7fc86f24ca9a82da5f688c1` includes the field; `LibrarySyncWorker` serializes and restores it. | Cross-device season progress contract confirmed at source level. |
| Kodik cinema IDs | `src/data/admin-catalog-import.server.ts` (blob `379522ed888d935801f115765dbb228dac544e89`) creates `wa-cinema-<WorldArt ID>` when no Shikimori ID exists; `src/routes/api.kodik.ts` (blob `847bdb1a029d7b0948ec8b23fa0c56e129d2ad76`) accepts that format and requests `worldart_cinema_id`. | `RemoteKodikRepository` previously accepted numeric IDs only. It now accepts positive numeric IDs and positive `wa-cinema-<id>` IDs, with a regression test. | Compatibility fix committed to the Android PR branch; pending fresh CI. |
| Multiple Kodik seasons | `/api/kodik` can include `seasons[]` for WorldArt-backed records and keeps the first season in the backward-compatible top-level `episodes` field. | `KodikSourceDto` currently models only top-level `episodes`, not `seasons[]`. | The app can consume the first-season projection. Full season-list consumption and mapping each season/part to its own catalog card remain NOT VERIFIED. The title TЗ excludes a season picker inside the player. |

A separate security follow-up was opened in website PR #278 to remove a credential-shaped static file from the current tree. The value is not reproduced here; it must be rotated/revoked and purged from Git history because deleting the current file alone does not invalidate it.


## Scope clarification — season labels and player resume (2026-11-29)

The user confirmed that season metadata on the anime information screen is not required and that no season picker is required inside the player. Therefore:
- Do not add season badges/labels to the anime detail screen solely to surface upstream season metadata.
- Do not add a season selector to the Android player.
- Keep any existing positive seasonNumber already stored in progress/library sync; it is part of the cross-device sync record and should not be erased or guessed when the player changes episodes.
- The Kodik response archive supplied on 2026-11-29 documents /search, with_episodes_data, with_seasons, the seasons response field and per-episode link data. It supports the existing server-side website integration; it does not create a need for an Android season selector.

Player resume is implemented at source level: Android restores the unfinished position from local progress and builds the iframe URL with start_from seconds; the website route uses the same parameter. The website source warns Kodik may ignore this parameter on some player versions. The user will perform the actual resume/playback check on a physical device during final acceptance. This is a device acceptance item, not a reason to add a speculative fallback or block source-level audit closure.