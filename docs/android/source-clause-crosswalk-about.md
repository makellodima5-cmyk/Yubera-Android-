# Source-clause crosswalk — About Screen

Source: `YUBERA_About_Screen_TZ.txt` in the supplied `Архив.zip`.

Scope: Android UI and in-app update entry point only. Website sources, production release state, and store distribution are not changed by this crosswalk.

## Clause inventory and implementation evidence

| Source clause | Requirement | Current Android evidence | Status | Remaining evidence / work |
|---|---|---|---|---|
| 1. Purpose | Explain YUBERA and provide current app/version and useful project links | `features/profile/AboutScreen.kt` | PARTIAL | Text and version are wired; exact source-copy and image reference comparison remain outstanding. |
| 2. Visual language | Dark YUBERA style, consistent surfaces, orange accents and typography | `AboutScreen.kt`, shared `Color.kt` theme | PARTIAL | Reference screenshot comparison and device typography/contrast check pending. |
| 3. Header | Centered logo, back navigation and title | `AboutScreen.kt`, `AppNavHost.kt` route `profile-about` | PASS (structural) | Runtime and visual verification pending. |
| 4. Project banner | Use the supplied About banner without stretching | `R.drawable.yubera_about_project_banner`, `ContentScale.Crop` | PARTIAL | Crop focal point and reference match not verified. |
| 5. About text | Present the approved description of the platform | `AboutScreen.kt` | PARTIAL | Confirm text verbatim against full source clause; screenshot typography proof pending. |
| 6. Version | Display installed application version dynamically | `BuildConfig.VERSION_NAME` in `AboutScreen.kt` | PASS (code) | Runtime value not yet captured. |
| 7. Update check/download/install | Reuse existing Android update mechanism; do not invent a parallel updater | `SettingsViewModel.checkForUpdates/downloadUpdate/createInstallIntent`; `AppUpdateCoordinator` | PARTIAL | UI state, failure/retry, pending-user-confirmation and successful installer flow need instrumentation/manual QA; no release deployment implied. |
| 8. External links | Open only the two project Telegram destinations specified by the source | `AboutScreen.kt` | PARTIAL | Verify exact destination strings against the remaining source lines, Telegram-installed/browser fallback on device, and link safety. |
| 9. Accessibility/adaptation | Controls remain reachable and labels meaningful on supported phone viewports | Compose controls and scroll container in `AboutScreen.kt` | NOT VERIFIED | Add viewport/font-scale tests and TalkBack/large-font/device checks. |

## Acceptance boundary

No website files or Cloudflare D1 schema were changed. This crosswalk records code presence, not 100% acceptance. CI and emulator tests must pass on the final PR head; visual/device evidence is still required.
