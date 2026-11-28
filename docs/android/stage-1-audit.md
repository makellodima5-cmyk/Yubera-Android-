# Stage 1 Android repository audit

**Audit date:** 2026-11-28  
**Repository:** `makellodima5-cmyk/Yubera-Android-`  
**Branch:** `codex/stage-1-foundation`  
**Website repository:** read-only inspection only

## Executive result

The repeated CI failures were not evidence of the main app crashing. They came from successive defects in the instrumentation test itself:

1. The first test searched the unmerged Compose tree by icon content description, then asserted selection on an icon node. The actual selected semantics belong to the parent navigation tab.
2. The next test searched by text only. For labels such as `Каталог`, that matched both the destination screen heading and the bottom navigation item.
3. The role-based selector then used a non-existent `hasRole` matcher; a subsequent attempt called an unavailable `onNode` API in the selected Compose test surface. The final selector uses an explicit stable `testTag` on each production navigation item, then asserts selection on that same item.

The latest full CI run passed all three jobs: debug/release APK builds, resource processing, lint, JVM unit tests, and instrumentation tests on API 26 and API 36. Each emulator job ran all three tests successfully.

## CI duration findings

The workflow launches two separate emulators, one for API 26 and one for API 36. Each runner installs/validates Android SDK components, starts an AVD, compiles/packages the app and test APKs as needed, installs both packages and runs instrumentation tests. This is materially slower than JVM unit tests.

Earlier runs were slow because snapshots were disabled and emulators ran without KVM acceleration. In the successful run, snapshots restored in 1.25 seconds on API 26 and 0.77 seconds on API 36. Each instrumentation job completed in roughly 2.5 minutes, and the full workflow took about 5 minutes 7 seconds.

The workflow no longer disables snapshots, uses the emulator-runner AVD cache, and configures KVM when `/dev/kvm` is available. The successful run confirmed snapshot restore at 1.25 s (API 26) and 0.77 s (API 36), and both caches were saved with stable keys. The instrumentation jobs completed successfully on both APIs.

## Test coverage inventory

The repository currently has 27 JVM unit-test source files and 3 Android instrumentation-test source files.

Instrumented coverage in this branch:
- Cold start resolves to the welcome/registration entry.
- The registration entry can open its registration screen in the test build.
- Each of the five bottom-navigation tabs can be selected, with selection asserted against the tab's explicit stable test tag.

Not currently proven by CI:
- Actual Telegram browser/OIDC interaction and callback completion.
- Live bearer-session exchange against production backend credentials.
- Account library synchronization against the live service.
- Warm resume or Activity recreation through a dedicated instrumentation test.
- Player WebView playback on an emulator or physical device.
- Physical-device visual acceptance.

The technical foundation document was corrected so it no longer claims warm-resume and Activity-recreation test coverage that is not present.

## Additional Android findings requiring separate product/QA decisions

### Registration consent

The user explicitly confirmed that the current build is an internal/test build and that registration should proceed automatically without legal-document consent UI. The existing test flow sends the consent flags required by the Website OIDC endpoint to make registration work. This is accepted for the current test-build scope. Legal documents and explicit consent UI remain a future task before public release; no Website code was changed.

### Existing-activity notification deep link

`EpisodeNotificationWorker` opens `MainActivity` with `CLEAR_TOP | SINGLE_TOP` and sends the episode route through `onNewIntent`. The route was previously stored in a plain nullable property, which did not trigger Compose recomposition when the Activity was already running. This is fixed by making the pending route Compose-observable and extracting a pure route parser with JVM tests for valid, invalid, and optional-episode cases. Parser tests cover validation, but end-to-end notification delivery and navigation from a real system notification remain physical/runtime QA.

## Acceptance boundary

The successful CI run demonstrates configured builds, lint, unit tests and three instrumented behaviors on API 26 and API 36. The current test-build consent behavior is explicitly accepted by the user and deferred for public release. CI does not establish live Telegram authentication, system notification delivery, player playback, or physical-device acceptance. Stage 1 CI is green; these QA boundaries are documented rather than treated as blockers for the agreed test-build scope.
