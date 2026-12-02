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


## Contract detail verification — 2026-11-29

Read-only source evidence from `makellodima5-cmyk/-YUME-Website` `main`:

- `src/routes/api.mobile.catalog.ts` returns the published catalogue records directly from the website `Anime` data shape. That type has year/episode/type/status metadata but no `seasonNumber`; therefore Android cannot fill the optional title-screen season badge from the mobile catalog today.
- The authenticated `/api/telegram/library/sync` contract carries `seasonNumber` in progress payloads. The server validates the field and projects it into the viewing-history row. Android's sync DTO and worker already send and restore it. This confirms the cross-device progress path.
- The website catalog importer may create IDs in the form `wa-cinema-<WorldArt ID>` for cinema items without a Shikimori ID. The website `/api/kodik` route accepts that ID and resolves it through Kodik's `worldart_cinema_id` query parameter. Android's numeric-only guard was incompatible; it has been fixed in the Android PR branch and a regression test has been added. A fresh CI run is required before treating the fix as verified.
- The website `/api/kodik` response may carry an optional multi-season array for WorldArt-backed records, while the top-level `episodes` list remains the first season for backwards compatibility. Android currently decodes only that top-level list. The title-screen TЗ says seasons/parts are separate catalog cards and explicitly excludes an in-player season picker; until the upstream catalog has a verified per-season identity/mapping, full multi-season coverage remains NOT VERIFIED. Do not flatten repeated episode numbers across seasons.
- Website `migrations-clean/0014_yubera_episode_watch_season.sql` adds `season_number` to ephemeral website watch sessions for XP ledger uniqueness. It is not the same contract as Android's synced Room progress, which already transports `seasonNumber` through the library-sync API.

## Website scope correction — 2026-11-29

The earlier security note about `public/kodik.txt` was a false positive. The user confirmed this file is required for player/site verification and must remain present. It was restored to match the website `main` branch. Website PR #278 was closed without merge and has no file changes. Do not remove, rotate, or treat this file as a credential based on the earlier mistaken assessment.
