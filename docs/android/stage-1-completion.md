# Stage 1 completion record

**Repository:** `makellodima5-cmyk/Yubera-Android-`  
**Working branch:** `codex/stage-1-foundation`  
**Base:** `main`  
**Website repo:** read-only audit; unchanged

## Stage 1 scope completed

- Android foundation retained and reviewed: Kotlin, Compose, Hilt, Room, DataStore, Retrofit/OkHttp, WorkManager, MVVM/repository boundaries.
- Branded resources and graphite/orange theme are present and wired to native UI.
- Startup flow uses real initialization state and the branded splash; its 3-second minimum and completion are retained across Activity recreation through the process-scoped ViewModel.
- Five top-level destinations and their native Compose navigation shell are implemented.
- Telegram native PKCE/OIDC sign-in, secure Keystore-backed token storage, account-bound session restoration and logout are present.
- Registration remains available in the internal test build and automatically passes the backend-required consent flags as explicitly approved for testing. Legal documents and explicit consent UI are deferred until public release.
- The Android app remains native. The dedicated anime player is the only WebView feature.
- Website API contracts were audited read-only. No Website UI, route, backend, migration, D1, Worker, production config or user-facing behavior was changed.
- Added Android runtime tests for all five navigation destinations, welcome/registration entry and startup resolution. Notification route parsing is covered by JVM tests. System notification delivery/deep-link navigation still requires device/runtime QA.

## Automated verification

Previous CI run 46164711269 passed all jobs. The latest code changes are awaiting CI validation. The workflow checks:
- Debug and release variant builds.
- Resource processing and Android Lint.
- JVM unit tests.
- Instrumented navigation and startup lifecycle tests on API 26 and API 36 emulators.

## Remaining verification boundaries

- Physical-device visual/runtime acceptance is not available from this GitHub CI workflow; emulator tests are the automated runtime evidence.
- Original asset byte/hash comparison cannot be repeated in this session because the original user archive is not present in the current runtime. Existing asset inventory and resource mapping remain in the repository.
- Player playback compatibility, actual Telegram login, live sync and production deployment are outside Stage 1 acceptance and remain future QA/feature work.

## Status

Stage 1 implementation is complete for the agreed internal-test scope, but final automated verification remains pending for the latest fixes. Public-release consent/legal work and device-specific QA remain deferred.
