# Profile-edit specification audit — 2026-11-29

## Scope

Original source `YUBERA_Profile_Edit_TZ.txt` in `Архив 2.zip` was read directly. Android source on PR #18 was inspected. Website profile-frame backend and asset registry were inspected read-only only.

## Verified implementation

- Draft-only changes until explicit Save; profile, bio, visibility, avatar and frame state are represented locally.
- Header contains centered logo, edit title, no bell/subtitle, simple left arrow.
- Unsaved changes confirmation covers app arrow, system Back and Cancel; unchanged state exits directly.
- Account name/username are display-only; avatar upload is a separate system image picker button.
- Input is bounded at 2 MiB before decode; image preview is draft; crop/resize/compress path and cleanup are implemented.
- Bio placeholder and 250-character cap/counter are present.
- Public/private is a single switch with immediate draft label/description updates; save applies state.
- Frame categories: Support, Plus, Admin (admin-only). Horizontal categories and frame carousel, no-frame choice, lock/disabled state, selected preview, entitlement validation on save.
- Save/Cancel buttons, save loading guard, profile refresh/cache update, error retention are present.

## Frame registry cross-check (resolved)

Read-only website sources inspected:
- `src/data/yubera-community.server.ts` defines the support, Plus and admin frame IDs and entitlement rules.
- `src/components/yume/YuberaProfileHub.tsx` lists the same frame options.
- Public `/images/yubera/` assets exist for all 5 support frames, 5 Plus frames, 8 `Admin_Frame_XX.webp` frames and `Ramka_Admin_01.webp`.

Android `ProfileEditScreen.kt` frame registry/resource mapping matches these exact identifiers. `ProfileFrameRegistryTest.kt` verifies the ninth admin frame and local drawable mapping; `ProfileFrameEntitlementTest.kt` covers entitlement rules.

The previous matrix row “Hardcoded frame IDs exactly match backend IDs and remote asset names” is therefore upgraded from NOT VERIFIED to PASS. This is source/asset evidence, not live authenticated account entitlement testing.

## Deferred

- Screenshot/reference visual comparison, compact phone/font-scale layout and physical picker/back/save interaction remain NOT VERIFIED/DEFERRED_DEVICE under user instruction.
- No website files, migrations, deployments or user-facing changes were made.
