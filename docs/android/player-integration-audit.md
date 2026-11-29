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
5. **Resume — PARTIAL.** Android builds `start_from` in seconds and passes saved unfinished progress into the WebView. The website uses the same parameter. However, the website code explicitly warns that Kodik may ignore `start_from` on some player versions. Parameter construction is verified; actual resume behavior is not.
6. **Telemetry — PASS (protocol/code-level).** The wrapper checks iframe source and trusted HTTPS origin and parses time/duration/seek/pause/start/end events. Existing live-bundle verification documents the event protocol, but does not establish playback success on every source/device.
7. **Persistence and synchronization — PASS (code-level).** Playback snapshots are persisted locally and synced remotely with throttling and explicit completion handling. End-to-end runtime delivery and cross-client verification remain deferred.
8. **Fullscreen — PASS (code-level).** WebChromeClient custom view handling, fullscreen dialog, sensor-landscape request, orientation restoration and Back handling are implemented. Physical-device validation is deferred.
9. **WebView security — PASS (code-level).** File/content access, mixed content and multiple windows are disabled; navigation is limited by the trusted HTTPS Kodik host policy.
10. **Season metadata — NOT VERIFIED.** Android Kodik DTO currently consumes flat source episodes. The website API returns season arrays only for its WorldArt-import branch. The source TЗ and mobile/backend contract need to be reconciled before implementation decisions; do not invent season numbers.

## Website boundary

Inspection was read-only. No website code, database migration, design, deployment, or user-facing behavior was changed. The website's `start_from` usage is evidence of existing cross-client parameter parity, not a guarantee from Kodik.

## Deferred acceptance

All physical-phone and playback QA remains deferred per user instruction. Code-level PASS does not mean playback has been physically validated. Resume remains PARTIAL until a reliable contract or authorized playback validation confirms it.
