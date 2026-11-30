# Source-clause crosswalk — Registration screen

Source: `YUBERA_RegistrationScreen_TZ.txt`, 174 lines. This screen is separate from Welcome and Telegram Login; it reuses the existing Telegram registration flow and does not add auth endpoints.

| Source lines | Atomic requirement | Android evidence | Status | Remaining |
|---|---|---|---|---|
| 3–8 | Registration entry from Welcome/Login and Telegram Authorization; existing logic reused | `AuthNavHost.kt`, `AuthViewModel.kt`; routes to registration and existing authorization URL | PASS | End-to-end Telegram OAuth on physical device |
| 10–21 | Same `yubera_login_background.webp`, adaptive cover/crop, no new background or static UI baked into image | Shared auth background asset and Compose background layer | PASS | Reference screenshot/crop proof |
| 23–33 | Smartphone-only vertical layout, dark palette, white/gray/orange, Telegram-blue CTA, no extra fields/provider actions | Registration route and shared theme/button | PASS | Visual/large-font proof |
| 35–52 | Vertical logo mark/wordmark centered, reuse existing asset | Shared vertical logo asset/component | PASS | Binary artwork/alpha verification and screenshot |
| 53–58 | Centered “Регистрация” title, no extra subtitle | Registration heading | PASS | Exact visual spacing |
| 60–75 | Single CTA label strictly “Зарегистрироваться”, blue button, white Telegram icon, icon+label centered, 56–64dp | Registration CTA and Telegram icon, adaptive button height | PASS | Pixel/reference dimensions and screenshot |
| 77–85 | “Или войти” with muted “Или”, orange underlined “войти”, enlarged touch target, navigates to Telegram Login not Welcome | Auth navigation link and route | PASS | Touch-target and runtime route proof |
| 87–102 | Welcome/Register, Telegram Login/Register, existing Telegram registration, login route, back-stack, no new endpoints | Existing auth URL `createAuthorizationUrl("register")`, auth route graph, back stack | PASS | Live OAuth/device proof |
| 104–116 | Static background; subtle press/transition only; respect Reduce/Remove animations | Shared press motion and `SystemAnimationSettings` | PASS | Physical animation preference proof |
| 118–130 | Safe areas/edge-to-edge, compact phone, CTA/link accessible, no clipping | Adaptive registration layout, safe drawing and compact-height behavior | PARTIAL | 320/360dp, large font, accessibility and physical-device screenshots |
| 131–141 | Default, pressed, existing loading/error, prevent duplicate action | Existing auth flow state and button disable/loading behavior | PASS | Registration-specific runtime state proof |
| 143–165 | Acceptance criteria 1–12 | Structural code and shared auth routes | PARTIAL | Reference screenshot, real Telegram registration, physical viewport and accessibility proof |
| 167–174 | Separate page, shared background/logo/auth flow, minimum UI | Separate registration route and reuse of assets/logic | PASS | Visual/reference acceptance |

**Evidence limit:** CI verifies compile/unit/instrumentation flows but does not complete a real Telegram OAuth session. The original TXT archive does not include the approved registration screenshot.
