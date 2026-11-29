# Source-clause crosswalk — Vertical YUBERA logo (Specification 8)

Source: `YUBERA_Logo_Vertical_TZ.txt` from `Архив 2.zip`. This is a supplemental clause-level audit; it is not yet reconciled to every canonical criterion in the consolidated matrix.

Statuses: PASS = source evidence supports implementation; PARTIAL = implementation is present but acceptance proof is incomplete; NOT VERIFIED = asset visual/binary or runtime evidence is unavailable.

| Source section | Atomic requirement | Implementation evidence | Status | Remaining proof |
|---|---|---|---|---|
| 1 | One vertical logo composition used for Splash, Welcome, Login, Telegram auth, Registration | Shared resource path `drawable-nodpi/yubera_logo_vertical.webp`; referenced by `StartupScreen.kt` and three auth screens in `AuthNavHost.kt` (Welcome, Sign-in, Registration) | PASS | Verify actual rendered composition and screen-specific placement |
| 2 | Exact filename `yubera_logo_vertical.webp`, WebP format | Resource path ends in exact required filename and extension | PASS | Binary format inspection unavailable through current repository file reader; verify WebP header in local checkout |
| 2, 5, 8 | Fully transparent background; alpha channel; no background plate | Existing consolidated matrix records the alpha-is-used bit as verified for resource SHA `73678d4373bf2c437c11708979bcd0b0ff2037ac`; resource is placed over screen backgrounds | PASS | The connected binary reader could not decode the file in this session; re-check alpha and edge pixels in local checkout, then render over contrasting backgrounds |
| 2, 3, 4, 8 | Asset contains only orange brand mark and white YUBERA wordmark; no frame, sakura, mascot, UI, slogan, or extra text | Resource identity/path and source usage only | NOT VERIFIED | Visual inspection against original specification/reference |
| 3 | Orange symbol above white uppercase wordmark; vertical order | Shared resource and filename; image is displayed as a single asset | NOT VERIFIED | Inspect image contents and alignment |
| 3, 4 | Symbol centered over wordmark; balanced spacing; smooth minimal forms; no excessive effects | No separate geometry in code (asset-only) | NOT VERIFIED | Visual asset inspection |
| 4 | Brand orange and white wordmark, readable on dark background | Auth and Splash use dark UI/background images; logo is scaled with `ContentScale.Fit` | PARTIAL | Inspect rendered contrast and exact brand colors |
| 5 | Alpha allows overlay; no distortion/cropping; scaling preserves aspect ratio | `Image(..., ContentScale.Fit)` in Splash and Welcome/Sign-in/Registration | PASS | Screenshot edge/fit check at compact and tall phone sizes |
| 6 | Adaptive smartphone width, no fixed device-pixel size; compact sizing on auth screens | Splash uses height-based logo sizing; Welcome uses 156dp; Sign-in and Registration use 140dp; auth screens enable scroll below 360dp or at fontScale ≥1.25 | PARTIAL | Verify width ratios against 45–70% target, compact/tall and large-font screenshot QA |
| 6 | No excessive transparent padding inside the asset | Cannot establish from resource path or source code | NOT VERIFIED | Inspect intrinsic image bounds versus alpha bounds |
| 7 | A future horizontal/alternate composition must be separate and not replace vertical asset | No alternate vertical asset replacement observed in source tree; current screens reference vertical asset | PASS | Check any future alternate-logo feature separately |
| 8 | Asset is the standard vertical logo for Splash, Welcome, Sign-in, Telegram authorization, Registration | Splash, Welcome, Sign-in, Registration source references verified; Telegram authorization is part of the Sign-in/Registration CTA flow and shares the same screen logo | PASS | Runtime screenshot coverage on each screen |
| 9 | Do not redraw logo per screen; use one shared asset | Resource is referenced directly by Splash and auth screens; no per-screen recreation found in audited files | PASS | Repository-wide asset/reference search after future changes |

## Audit notes

- Code references confirm reuse of one resource rather than a screen-specific redraw.
- The image binary could not be decoded by the connected repository file reader in this session. The consolidated matrix carries prior alpha-header evidence (SHA recorded above), but exact artwork, intrinsic aspect ratio, and transparent padding remain unverified visually.
- Auth screens use `ContentScale.Fit`, preserving aspect ratio. Welcome is 156dp wide; Sign-in and Registration are 140dp wide. Splash has compact-height-specific widths after the latest change.
- This crosswalk is intentionally stricter than the matrix's earlier asset-presence checks. PASS on shared-resource reuse does not imply visual acceptance of the image itself.
