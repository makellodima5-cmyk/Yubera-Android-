# Source-clause crosswalk — Splash Screen (Specification 13)

Source: `YUBERA_SplashScreen_TZ.txt` from `Архив 2.zip`. Line ranges refer to the original TXT with blank lines retained. This is a first strict clause-level pass for one document, not global 14-spec traceability.

Statuses: PASS = implementation/source behavior verified; PARTIAL = implementation exists but proof or details are incomplete; NOT VERIFIED = requires visual, runtime, device, or resource comparison.

| Source line(s) | Atomic requirement | Implementation evidence | Status | Remaining proof |
|---|---|---|---|---|
| 5–9 | Startup screen uses the supplied visual concept but adapts to real phone sizes/aspect ratios | `StartupScreen.kt`, `heightFraction`, `LocalConfiguration`; compact-height rules and `StartupScreenCompactHeightTest` added (320dp/360dp) | PARTIAL | CI #956 pending; after runtime tests pass, still need screenshot matrix for tall, cutout/safe-area, font/display scale |
| 13 | Portrait, full-screen smartphone composition | `StartupScreen.kt` fills root Box; CI runtime startup | PASS | Physical device |
| 14–17 | Dark palette, orange accent, anime/sakura mood | `yubera_splash_background`, centralized theme colors, `SplashWaves` | PARTIAL | Visual comparison of actual asset and palette |
| 18–19 | Background artwork remains behind brand and does not obscure it | Full-screen background and separate overlay/foreground column | PARTIAL | Rendered composition QA |
| 20–21 | No extra UI, text, buttons, or numeric loading progress | Startup states only; failure state has retry CTA when startup fails | PARTIAL | Confirm retry CTA is permitted by failure-state UX; normal state has no added text |
| 27–30 | Main mascot foreground/right; secondary character left, darker | Splash background asset | NOT VERIFIED | Inspect source asset/render against reference |
| 31 | Sakura branches/petals in background | Splash background asset | NOT VERIFIED | Inspect actual artwork |
| 32–35 | Background crop preserves faces/balance and does not distort | `ContentScale.Crop`, `Alignment.TopCenter` | PARTIAL | Crop behavior across aspect ratios |
| 36–38 | Optional soft overlay ensures logo/name/spinner legibility | Gradient overlay in `StartupScreen.kt` | PARTIAL | Screenshot contrast/readability |
| 42–43 | Orange brand mark centered in central zone, below character composition | Vertical Yubera logo resource in centered Column; Column top at 36% screen-height | PARTIAL | Screenshot positioning/scale |
| 44–46 | White centered YUBERA wordmark with clean geometric sans-serif | `yubera_logo_vertical` asset | NOT VERIFIED | Inspect asset text style and rendered contrast |
| 47–49 | Logo and text remain separate authentic assets; do not approximate logo | `yubera_logo_vertical` resource | PASS | Binary/resource inspection confirms resource use; visual asset QA pending |
| 50–51 | Brand mark > wordmark > spinner hierarchy | Splash Column ordering | PASS | Screenshot confirmation |
| 55–56 | Circular indicator below title with sufficient spacing | `Spacer(30.dp)`, `Canvas(42.dp)` | PARTIAL | Compare exact spacing and position on viewports |
| 57–58 | Thin dark ring plus orange arc | Canvas circle and orange arc, 2.8dp stroke | PASS | Visual comparison |
| 59–60 | Orange segment continuously rotates | Infinite transition to 360 degrees | PASS | Runtime motion observation |
| 61–62 | Rotation smooth, no jumps/stops/direction changes | Linear 1,050ms repeat transition | PASS | Long-running physical-device observation |
| 63–64 | No numeric progress; indeterminate spinner | Canvas spinner, no progress text | PASS | — |
| 68–70 | Splash stays until startup work is ready | `StartupUiState.Ready` triggers transition only | PASS | Runtime delayed/failure paths |
| 71–73 | Ready early: minimum 3 seconds from actual first display | `firstShownAtMillis` remembered on first composition; remaining duration calculated | PASS | Runtime timing assertion still absent |
| 74–76 | Slow startup: remain visible until ready, not timer-only | `LaunchedEffect(state)` transition only on Ready | PASS | Instrument slow-start path |
| 77–78 | Transition occurs only when ready and minimum time elapsed | Combined state/timing logic | PASS | Runtime timing test |
| 79–80 | No extra delay after actual load exceeds 3 seconds | Remaining delay clamped to zero | PASS | Runtime timing test |
| 81–83 | Smooth exit without blank/black frame | Navigation/startup state handoff | PARTIAL | Screenshot/video runtime transition proof |
| 84–85 | Minimum timing origin is actual splash appearance, not process creation | `SystemClock.elapsedRealtime()` inside first composition | PASS | Process recreation runtime proof |
| 89–90 | Lower orange waves are separate subtle luminous decoration | `SplashWaves` Canvas | PASS | Visual reference QA |
| 91–93 | Moving highlight travels along the curve | Current Canvas uses horizontal gradient across static Bézier curves | PARTIAL | Source code appears to move gradient across curves, but highlight is not parameterized by path-distance; visual behavior needs inspection |
| 94–96 | Highlight brightest at current area and fades on both sides | Horizontal gradient with transparent/low/high stops | PARTIAL | Verify fade shape on rendered curves |
| 97–100 | Continuous soft motion, no flashes/restarts; not whole-line blinking | 7,000ms linear infinite phase and gradient | PARTIAL | Observe loop continuity |
| 101–103 | Thin muted base line, bright passing highlight, optional glow | Dark shadow path plus 5dp/2dp gradient strokes | PARTIAL | Rendered intensity/glow QA |
| 104–105 | Slow elegant wave with low resource impact | 7-second animation, Canvas drawing | PARTIAL | Performance trace on physical device |
| 106–109 | Multiple curves may have phase/speed differences for natural motion | Two paths with phase offset `index * .34` | PASS | Visual QA |
| 110–112 | Motion independent of frame count/device performance | Compose animation clock with duration-based tween | PASS | Device frame pacing/performance trace |
| 116 | All animation smooth/subtle | Source animations use defined durations | PARTIAL | Visual and performance QA |
| 117–119 | Prefer GPU-friendly/lightweight canvas; avoid heavy recreation/layout | Canvas paths/gradients and Compose animation | PASS | Profile CPU/GPU/battery on device |
| 120–123 | Reduce-motion setting suppresses decoration but keeps functional indicator | `rememberSystemAnimationsEnabled`; waves/spinner animation disabled; spinner arc remains static | PASS | Verify system setting on real Android |
| 124–125 | Avoid flicker on startup/window size change/transition | Source uses Compose and stable background, but no targeted test | NOT VERIFIED | Rotation/resize/screenshot tests |
| 126–128 | Safe areas/cutouts/aspect ratio; phone-only design | Screen-height proportion and crop source; no tablet target-specific layout | PARTIAL | Safe-area/cutout/device matrix |
| 132–133 | Layout is smartphone-adaptive, not fixed-resolution image | Configuration-based position and full-size root | PASS | Matrix tests |
| 134–135 | Elements positioned proportionally/adaptive zones | Logo Column top uses 36% screen-height | PARTIAL | Validate on short/long phones; current fixed logo width and spacing may overflow compact view |
| 136–137 | Logo, title and spinner not clipped; safe edge spacing | Adaptive top offsets/logo sizing/spacer/spinner for ≤320dp/≤360dp; `StartupScreenCompactHeightTest` added | PARTIAL | CI #956 pending; visual/safe-area/font-scale proof remains |
| 138–139 | Extra space on tall screens; no asset distortion | Crop and proportional placement | PARTIAL | Multi-aspect screenshot tests |
| 143–144 | Overall composition/palette/atmosphere matches reference | Asset and code reviewed only | NOT VERIFIED | Visual reference comparison |
| 145–146 | Main mascot dominant; secondary character subdued | Background asset | NOT VERIFIED | Inspect source artwork |
| 147–148 | Logo/title centered/readable on supported phone sizes | Centered foreground column | PARTIAL | Screenshot matrix |
| 149 | Spinner rotates until ready | Startup state and animation source | PASS | Runtime path test |
| 150–151 | Minimum 3 seconds, otherwise waits for readiness | Startup logic | PASS | Automated timing test |
| 152–154 | Lower waves have base glow and traveling highlight/fade | Canvas wave implementation | PARTIAL | Screenshot/video QA; exact traveling-light behavior needs inspection |
| 155–156 | No lag/flicker/excess resource usage | Lightweight Canvas source only | NOT VERIFIED | Physical performance trace |
| 157–158 | Smooth transition, no empty frame | State handoff exists | PARTIAL | Runtime transition capture |
| 162–166 | Preserve reference spirit, logo, no extra elements; prioritize brand/loading/motion/adaptation | Existing resource/code and startup flow | PARTIAL | Complete visual acceptance |

## Audit findings from this source

1. The minimum splash duration origin is correctly tied to the first composition display, and readiness is the gating state. CI #949 passed, but exact elapsed-time assertions are not yet present.
2. The main remaining splash risks are adaptive layout and visual proof: the logo column uses a 36%-of-screen-height top offset, fixed logo width (190dp), 30dp gap, and 42dp spinner. These may fit typical phones but compact-height screenshots/layout tests are needed before PASS.
3. The wave effect is implemented as a moving horizontal gradient drawn over static Bézier curves. It may create the intended traveling highlight visually, but code alone does not establish path-following light behavior or quality; classify it PARTIAL pending render QA.
4. Reduce-motion source behavior is implemented and CI compilation/runtime passes; device setting validation is still required.
5. This crosswalk intentionally uses source-range IDs (`SPLASH-SRC-001...`) as interim trace IDs. It does not substitute for reconciling these clauses with the canonical criterion IDs in the main matrix.

