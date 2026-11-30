# Android visual-reference inventory — 2026-11-30

The user supplied eight screenshots as layout references for Android implementation. These references are available in the conversation and are **not** repository assets. Their purpose is to inform composition, hierarchy, spacing, icon placement, and component arrangement only. The TXT specifications remain authoritative for colors, dimensions, card/title sizes, and other explicit design values.

| Reference | Screen | Relevant source specification | Visual intent / notes |
|---|---|---|---|
| 1 | Profile | `YUBERA_Android_Profile_TZ.txt` | Header/logo and notification action; profile identity/avatar/frame; level/support combined card; counters; horizontal collection previews; Friends, legal and About destination rows; bottom navigation. |
| 2 | Profile edit | `YUBERA_Profile_Edit_TZ.txt` | Avatar/name block and upload; bio/counter; public-profile toggle; frame-category selector and frame grid; Save/Cancel actions. |
| 3 | Friends | `YUBERA_Friends_Screen_TZ.txt` | Search; following/follower segmented tabs; profile rows with avatar/frame, name, username, level/Plus when the API provides it, follow state. |
| 4 | About | `YUBERA_About_Screen_TZ.txt` | Banner and project description; version/update action; useful links; Telegram channel/community links. |
| 5 | All collections | `ТЗ_Экран_Все_подборки_YUBERA.txt` | Create CTA; three-column personal-collection grid; poster/title/privacy/likes; per-card edit/delete menu; bottom navigation. |
| 6 | Editorial collections | `ТЗ_Подборки_YUBERA.txt` | Five editorial-theme rows with poster stack, title, description, count, chevron; detail screen shares pinned posters and theme. |
| 7 | Random anime | `ТЗ_Случайное_аниме_YUBERA.txt` | Random-result card with poster and metadata; Open anime and Again actions. |
| 8 | Notifications | `ТЗ_Экран_Уведомления_Внешний_вид.txt` | Bulk read/delete actions; filters; expandable notification cards; unread markers; action buttons and timestamp hierarchy. |

## Evidence boundary

- The screenshots resolve the previously missing **layout reference availability** for these eight screens.
- They do not override source-TЗ requirements for palette, sizes, typography, or spacing.
- The screenshots have not yet been captured from the Android branch at matching device sizes; pixel/visual acceptance is still **NOT VERIFIED**.
- The screenshots are user-provided conversation attachments and were not copied into the repository or treated as production assets.
- Physical-device QA remains a separate user-side gate.

