# YUBERA Android — read-only website integration audit

**Audit date:** 2026-11-28  
**Website repository:** `makellodima5-cmyk/-YUME-Website`  
**Inspection scope:** current `main` route and data implementations; no website file, route, worker, D1 migration/data, Cloudflare setting, or production configuration was modified.

## Confirmed existing contracts

- Native Telegram session exchange: `POST /api/telegram/mobile-auth`.
- Session inspection/revocation: `GET/DELETE /api/telegram/init-data`.
- Public paginated catalogue: `GET /api/mobile/catalog`, which reads the published R2 catalogue and returns schema version, revision, update timestamp, pagination and items.
- Account library: `GET/POST /api/telegram/library` and sync route `/api/telegram/library/sync`.
- Viewing history: `GET/POST/DELETE /api/telegram/history`.
- Anime subscriptions: `GET/POST/DELETE /api/anime-subscriptions`.
- Player source resolution: `GET /api/kodik?animeId=...`; Kodik token remains server-side and response is normalized into translation/episode groups with trusted HTTPS player links.

## Android integration rules

- Treat Android as a native client of the shared account backend; never copy browser session cookies into the app.
- Use the revocable bearer session obtained through the native PKCE exchange and keep it in Android Keystore-backed storage.
- Preserve account ownership boundaries in Room and sync acknowledgements.
- Fetch the catalogue only from the public paginated mobile endpoint; do not call private reader Workers, expose internal service tokens, or access D1 directly.
- Keep the player as a dedicated WebView destination using the existing source-resolution contract and strict trusted-host navigation allowlist. Do not scrape or extract video streams.

## Boundary

This audit is read-only. Changes to website UI, user-facing behavior, backend routes, migrations, D1, Workers or production configuration were not necessary for the work in this stage and were not performed.
