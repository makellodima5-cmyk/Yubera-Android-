# Stage 1 — Android Technical Foundation

Scope: Yubera Android only. This stage prepares the existing Android foundation and implements the agreed welcome and Telegram sign-in entry points. It does not redesign post-auth navigation or implement/test the player, push notifications, or APK updater.

## Repository boundary

- Android repository: `makellodima5-cmyk/Yubera-Android-`, branch `main`.
- Website repository: `makellodima5-cmyk/-YUME-Website`; read-only inspection only for this stage.
- The app remains native Compose except for the dedicated embedded player destination.

## Foundation retained and reviewed

- Kotlin + Jetpack Compose; application ID `com.yubera.app`; minimum API 26.
- Hilt dependency injection; Retrofit/OkHttp and Kotlin Serialization.
- Room local database, DataStore preferences, and WorkManager.
- Native Telegram sign-in callback through `yubera://auth/callback`.
- Native session exchange at `POST api/telegram/mobile-auth`; session inspection at `GET api/telegram/init-data`.
- Paginated catalogue API at `GET api/mobile/catalog`; catalogue snapshot and revision are stored locally.
- Account-bound local library data and synchronization through existing account routes.

## Stage 1 changes

- Retain the existing token/account-bound session restoration, account-race protection, secure token persistence, logout cleanup and catalogue/library consistency checks.
- Keep the app's existing centralized graphite/orange theme tokens.
- Use the existing splash screen, branded assets, native welcome screen and Telegram OIDC sign-in.
- Registration remains available in the internal test build, as requested. Legal-document and production-readiness work is deferred to a later explicitly authorized task.
- Website UI, user-facing website behavior, backend routes, migrations, D1, Workers and production configuration are not changed by this stage.

## Website integration facts established by read-only inspection

- The website already has native mobile auth exchange, account-owned library/history/subscription endpoints, public paginated mobile catalogue, and a server-side Kodik route.
- Android must use bearer session credentials, never browser cookies.
- Catalogue access must remain through the public mobile catalogue endpoint, not private R2 reader bindings or secrets.
- The player is an exception to the native UI boundary: use a dedicated WebView destination and the existing trusted server/Kodik player flow.
- Existing site integration and player details are documented in `docs/android/site-integration-audit.md` and `docs/android/player-integration.md`.

## Verification requirements

- Android CI: debug/release APK build, lint and JVM unit tests.
- CI does not prove runtime behavior on a physical Android device. Player/WebView behavior and device-specific playback need a later device test.
- No claim of complete end-user readiness is made by the foundation stage.

## Deferred

- Full visual alignment of all screens to the 14 technical specifications.
- Player/WebView/Kodik device testing.
- Push notifications/FCM and server delivery integration.
- APK updater and release distribution automation.
- UI instrumentation and physical-device runtime verification.
