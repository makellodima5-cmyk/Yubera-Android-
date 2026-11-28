# Stage 1 — Android Foundation, Startup, Navigation and Auth Entry

## Scope

Stage 1 covers the native Android foundation, approved YUBERA visual assets/theme, genuine process-start splash, five-destination navigation shell, native Telegram sign-in entry, and test-build registration entry. It does not implement the full 14-screen feature set or production/legal readiness.

## Foundation

- Kotlin + Jetpack Compose; application ID `com.yubera.app`; minimum API 26.
- Hilt dependency injection; Retrofit/OkHttp and Kotlin Serialization.
- Room local database, DataStore preferences, and WorkManager.
- Native Telegram sign-in callback through `yubera://auth/callback`.
- Native session exchange at `POST api/telegram/mobile-auth`; session inspection at `GET api/telegram/init-data`.
- Paginated catalogue API at `GET api/mobile/catalog`; local snapshot/revision storage.
- Account-bound local library and sync through existing routes.

## Stage 1 implementation

- Existing secure account/session, local persistence, theme and branded resources retained.
- Genuine startup initialization state, retryable error state, branded splash, indeterminate progress, reduced-motion handling and minimum display time are implemented.
- Startup completion and elapsed minimum-display time are held in the Activity ViewModel so Activity recreation does not restart the splash.
- Five top-level destinations: Home, Catalog, My, News and Profile; native Navigation Compose shell and bottom bar.
- Telegram native PKCE/OIDC entry and secure token handling are retained.
- Registration remains enabled in the internal/test build and the test flow automatically supplies the consent flags required by the backend, as explicitly approved. Legal documents and explicit consent UI are deferred until before public release.
- Player remains the sole WebView exception, using the existing trusted player/Kodik integration.
- Website repository is read-only during Stage 1; no website UI or behavior/backend changes are made.

## Verification

- JVM unit tests cover startup destination selection, startup completion/failure and navigation destination definitions.
- Instrumented runtime tests cover cold startup resolving to the welcome screen, opening the registration entry, and selecting all five bottom-navigation destinations. Notification route parsing is covered by JVM tests; system notification delivery and end-to-end deep-link navigation are not currently covered by instrumentation.
- CI runs resource processing, lint, debug/release builds and JVM unit tests. Room schema output uses the variant-aware Room Gradle Plugin configuration to avoid Debug/Release KSP output races.
- CI additionally runs navigation/startup instrumentation on API 26 and API 36 emulator matrix. Latest CI results must be confirmed before completion.
- Physical device and player playback runtime QA remain outside CI and are not claimed.

## Deferred

- Full visual alignment and functional completion of all 14 specifications.
- Player/WebView/Kodik playback and progress callback/device testing.
- Push notifications/FCM delivery acceptance.
- APK updater, stable test signing and release distribution.
- Production/legal release readiness.
