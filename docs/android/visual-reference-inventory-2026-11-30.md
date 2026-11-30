# Android visual-reference inventory — 2026-11-30

The user supplied **18 Android screenshots** as layout references. The files are conversation attachments, not repository assets. They inform composition, hierarchy, spacing, icon placement, and component arrangement only. The TXT specifications remain authoritative for palette, dimensions, typography, card/title sizes, spacing, and other explicit design values.

| # | Screen | Relevant source specification | Visual intent / notes |
|---:|---|---|---|
| 1 | Random anime | `ТЗ_Случайное_аниме_YUBERA.txt` | Result header, selected anime poster, rating/year/type/seasons/status/genres/synopsis, Open anime and Again actions. |
| 2 | Profile | `YUBERA_Android_Profile_TZ.txt` | Header/logo and notification action; identity/avatar/frame; level/support card; counters; collection previews; Friends/legal/About rows; bottom navigation. |
| 3 | Notifications | `ТЗ_Экран_Уведомления_Внешний_вид.txt` | Bulk read/delete actions; filters; expandable cards; unread markers; action buttons and timestamp hierarchy. |
| 4 | Profile edit | `YUBERA_Profile_Edit_TZ.txt` | Avatar/name/upload; bio/counter; public-profile toggle; frame categories/grid; Save/Cancel. |
| 5 | Splash / brand art | `YUBERA_SplashScreen_TZ.txt`, `YUBERA_Logo_Vertical_TZ.txt` | Mascot artwork, logo lock-up, loading indicator and dark/orange visual direction. The screenshot is not a substitute for the specified motion/timing behavior. |
| 6 | My section | `YUBERA_MySection_and_GlobalColor_TZ.txt` | Favorites and grouped personal watch lists, horizontal anime cards, bottom navigation. |
| 7 | Friends | `YUBERA_Friends_Screen_TZ.txt` | Search, following/follower tabs, profile rows, avatar/frame, username, Plus/level only where API provides the data, follow state. |
| 8 | All personal collections | `ТЗ_Экран_Все_подборки_YUBERA.txt` | Create CTA, three-column grid, poster/title/privacy/likes and per-card edit/delete menu. |
| 9 | Catalog | `ТЗ_Каталог_Yubera.txt` | Search, filter entry, poster grid, title metadata, pagination and bottom navigation. |
| 10 | Registration | `YUBERA_RegistrationScreen_TZ.txt` | Branded background, vertical logo, primary registration action and alternate sign-in link. |
| 11 | Sign-in | `YUBERA_LoginScreen_TZ.txt`, `YUBERA_TelegramLoginScreen_TZ.txt` | Branded sign-in layout, Telegram action and alternate registration navigation. |
| 12 | Home | `YUBERA_HomeScreen_TZ.txt` | Recommendation hero, continue watching, popular/new/seasonal rows and navigation. |
| 13 | News | `YUBERA_Android_News_TZ.txt` | News feed, categories, cards, metadata, bookmark action and navigation. |
| 14 | Catalog filter panel | `YUBERA_ТЗ_Панель_фильтров.txt` | Overlay panel, filter controls, range sliders, reset/apply actions and transition from filter affordance. |
| 15 | About | `YUBERA_About_Screen_TZ.txt` | Banner, project description, version/update action, useful links and Telegram destinations. |
| 16 | Anime title detail | `YUBERA_ТЗ_Экран_тайтла.txt` | Title hero, metadata/rating, description, watch action/player, episodes and related content. |
| 17 | Welcome | `YUBERA_LoginScreen_TZ.txt` | Entry screen with logo/tagline, sign-in and registration actions. |
| 18 | Editorial collections | `ТЗ_Подборки_YUBERA.txt` | Five editorial theme rows, poster stacks, titles/descriptions/counts, detail screen and pinned posters. |

## Evidence boundary

- Eighteen reference images are now accounted for. Some depict related auth/brand variants and are not eighteen distinct feature specifications.
- The screenshots do not override source-TЗ requirements for palette, sizes, typography, or spacing.
- No generated Android screenshots at matching device sizes have yet been compared against these references. Pixel/layout acceptance therefore remains **NOT VERIFIED**.
- The screenshots are user-provided references, not production assets, and were not copied into the repository.
- Physical-device QA remains a separate acceptance gate.


## Attachment filename cross-reference

The 18 uploaded reference JPEGs are inventoried below. Screen names are identified from the provided images; filenames remain conversation attachment names and are not copied into the Android repository as assets.

| Attachment filename | Identified screen/reference |
|---|---|
| `EA6356B5-20B5-43C8-A18A-5998E244169E.jpeg` | Welcome / entry screen with sign-in and registration actions |
| `3D8F5CDA-02FF-48CE-8968-E5FA63810D65.jpeg` | Profile edit |
| `3E38C8C1-0C32-43EE-9D93-A999DB9D9956.jpeg` | Splash / brand loading |
| `50F4A505-950F-45D2-B558-8B0227381ED1.jpeg` | My section |
| `5FF4A8D9-9577-4836-A631-7F39D6DC6B6B.jpeg` | Catalog |
| `53FF9F60-4137-4ED0-A680-2E4CDBEB001F.jpeg` | Friends |
| `226F2CC3-2477-489E-88D0-9FCF49299183.jpeg` | Profile |
| `D49C69E6-A4EE-4B04-8DAF-39623769C93F.jpeg` | Anime title detail |
| `AF96BFD8-01FA-4175-9BC3-E80651516E20.jpeg` | About |
| `975B173F-9323-477C-AE14-06756C963A97.jpeg` | News feed |
| `38CDB39E-6B60-400D-8F9D-2E57411B2B0A.jpeg` | Notifications |
| `9F30BA33-505B-4637-9F0B-02723777389D.jpeg` | Catalog filter panel |
| `1852EA04-CC48-4DB9-9FD1-A2531827CE19.jpeg` | Random anime |
| `5FFC1599-BF0C-4F4A-BF80-796FB87A30A9.jpeg` | Registration |
| `FD7C26FE-1308-46EB-ABEE-548B4BC65959.jpeg` | Editorial collections |
| `5831AEBF-6EE9-4169-B2AD-3B5FAE57F771.jpeg` | All personal collections |
| `77D20855-42DB-41EA-B42E-47E4487CB8F5.jpeg` | Home |
| `75AD6966-E6C8-4B04-B23C-7A50A41493B8.jpeg` | Sign-in |


## Device QA observations — 2026-11-30
- The screenshot shows default app surfaces in light mode; default new-install theme is corrected to DARK while preserving an explicit saved LIGHT choice.
- The friends and collection errors show numeric SQLite boolean values rejected by Boolean DTO fields; Android now decodes both formats.
- Avatar preview frame now remains inside the avatar size; system photo picker is already permission-scoped. HTTP 400 on profile save remains unconfirmed at the rejected-field level.
- About banner no longer crops artwork; search fields have rounded shape plus search affordance.


## Implemented from screenshot review — batch 2 (2026-11-30)
- Welcome logo/tagline/CTA group is now center-composed rather than vertically separated by SpaceBetween.
- Recommendation hero is wide, with top-left badge, bottom-left title/genres and bottom-right play action.
- News search has rounded input shape; Shikimori media in html_footer now feeds article image/video metadata.
- Home category lists are two-column catalog-style grids with 50 titles per page; announcements show a label in place of rating.
- Anime detail action row is consolidated; related poster badge placement, comment field radius and random poster scale have been adjusted.
- The catalog slider uses 0.5-point steps from 0 to 10 and a rounded custom track/thumb.
- Remaining visual pixel comparison and physical-device QA are NOT VERIFIED.
