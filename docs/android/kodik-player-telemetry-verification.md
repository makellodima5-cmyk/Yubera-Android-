# Kodik player telemetry protocol verification

Verified on 2026-11-29 against the live Yubera `/api/kodik?animeId=1`
response and the live player bundle:

`https://kodikplayer.com/assets/js/app.player_single.6c65717c413f8324306a77f36515b8bff4423d51cb35621fceeaa6b6ef6dba26.js`

The bundle contains and emits these parent-message keys:
- `kodik_player_time_update` — numeric current time in seconds (rounded integer); the player source emits it while time advances.
- `kodik_player_duration_update` — numeric duration.
- `kodik_player_seek` — numeric seek position, including backwards seeks.
- `kodik_player_pause` — no numeric value.
- `kodik_player_video_started`
- `kodik_player_video_ended`

The Yubera wrapper validates that the message comes from its iframe and a
trusted HTTPS Kodik origin, tracks time/duration, forces a local save on
seek/pause/end, and marks completion on the explicit ended event or the
existing 90% duration policy. Remote sync is throttled to once per 60 seconds
except completion.

Resume URL construction uses `start_from` in seconds, but this is not
verified against an official Kodik contract or a working embed in this audit.
The sample embed URL currently returns a non-existent page, so this
verification establishes the live event protocol, not playback success for
every Kodik source or device. Phone QA remains deferred as requested.
