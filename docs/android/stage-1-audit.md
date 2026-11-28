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

The main CI build job has passed in the latest recorded run, including debug/release APK builds, resource processing, lint and JVM unit tests. Emulator verification is not considered complete until the corrected instrumentation code passes on both API 26 and API 36.

## CI duration findings

The workflow launches two separate emulators, one for API 26 and one for API 36. Each runner installs/validates Android SDK components, starts an AVD, compiles/packages the app and test APKs as needed, installs both packages and runs instrumentation tests. This is materially slower than JVM unit tests.

Measured in a previous API 36 run:
- Emulator cold boot took approximately 6 minutes 40 seconds.
- The connected instrumentation build/install/setup phase took several additional minutes before the three tests began.
- The tests themselves took approximately 3 minutes.

The old workflow passed `-no-snapshot`, disabling snapshot restore. The updated workflow now follows the emulator-runner AVD-cache pattern and prepares a clean snapshot on cache miss. The failed attempt did not establish a reusable cache because the API 26 instrumentation job failed before the job completed successfully. The workflow now applies the emulator-runner's documented KVM permission setup when `/dev/kvm` exists. The latest emulator logs confirmed `/dev/kvm` was present and accessible, and the command no longer included the previous `-accel off` flag. On the same run, the clean AVD snapshot was saved and successfully restored by the test emulator in 568 ms. A persistent cache hit across separate workflow runs remains to be confirmed; the latest run failed later at Android test compilation.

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

The registration UI does not currently display consent text or obtain an affirmative user action for privacy/terms acceptance. However, `NativeAuthRepository.createAuthorizationUrl("register")` automatically appends `privacy_consent=true` and `terms_accepted=true`. The website OIDC endpoint requires these flags and persists them as acceptance. This is not valid evidence of user consent. The registration screen remains visible in the internal test build, as required by the repository scope rules, but the registration flow must not be described as consent-complete or production-ready. Resolving this correctly requires approved consent content and an explicit user action; no website code was changed in this audit.

### Existing-activity notification deep link

`EpisodeNotificationWorker` opens `MainActivity` with `CLEAR_TOP | SINGLE_TOP` and sends the episode route through `onNewIntent`. `MainActivity.onNewIntent` currently updates a plain nullable property, not Compose-observable state. When the activity already exists, that property update alone does not guarantee recomposition, so the new route may not reach `AppNavHost`. This path needs a focused fix and a runtime test; it is not covered by the current Stage 1 instrumentation suite.

## Acceptance boundary

A green CI run will demonstrate the configured builds, lint, unit tests and the three instrumented behaviors above on API 26 and API 36. It will not establish live Telegram authentication, valid registration consent, notification deep-link delivery, player playback, physical-device acceptance or production readiness. Stage 2 should remain blocked until Stage 1 CI is green and the outstanding product/runtime items are reviewed.
