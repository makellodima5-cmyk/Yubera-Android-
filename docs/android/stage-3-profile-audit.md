# Stage 3 — Profile and Profile Editing Audit

Base: `codex/stage-2-core` at `1c72a260be61c0c7664635f4b1324b6e07c8cdbd`
Branch: `codex/stage-3-profile`

## Source requirements

Reviewed the supplied `YUBERA_Android_Profile_TZ.txt` and `YUBERA_Profile_Edit_TZ.txt` from `Архив 2.zip`. Stage 3 is scoped to the personal profile and profile-editing flows. The profile TZ explicitly excludes public profiles, Friends internals, collection creation/editing, legal/about content internals, and admin UI.

## Existing implementation reviewed

- Profile screen with common header/logo, notifications, profile details, Plus label, avatar frame, compact bio sheet, edit entry, level/support card, three counters, collection carousel, destination cards, and common bottom navigation.
- Profile edit screen with avatar picker, bio limit/counter, visibility toggle, support/Plus/admin frame categories, entitlement display, unsaved-change confirmation, cancel/save actions, and save-progress state.
- Profile API model and profile update request/response.
- Existing profile navigation, tab reset nonce, profile collection/detail placeholder destinations, and profile cache.

## Stage 3 changes

- Avatar picker uses document selection and attempts to persist read access to the selected URI so the chosen image remains available during editing and save.
- Save validates the selected avatar frame entitlement before sending it: support frames require explicit entitlement, Plus frames require active Plus, and admin frames require admin status plus explicit entitlement.
- After a successful profile update, the edit flow attempts to refresh and replace the account-scoped profile cache before returning.
- Profile level/support card avoids showing fabricated level title, zero XP progress, or loading placeholders as final values while profile data is loading or unavailable.
- Collection cover selection is restricted to titles in the collection that have a catalog poster. Selection is cached locally per collection, rotated at most hourly, avoids immediate repeats when multiple choices exist, and preserves the cached ID when the catalog temporarily has no available poster data.
- Added unit tests for frame entitlement validation and collection-cover rotation policy.

## Verification limitations

- GitHub CI was green on Stage 2 (run #664, API 28 and API 36 instrumentation jobs plus build/lint/unit tests).
- Stage 3 has not yet been built or tested by CI. This environment cannot clone the repository locally because outbound GitHub DNS/network access is unavailable, and the connector does not expose a workflow-dispatch action. Trigger Android CI manually on `codex/stage-3-profile` after this draft PR is created.
- No physical-device QA has been performed; this remains deferred until the user finishes the full implementation cycle.
- No merge was performed. `main`, PR #10, and PR #11 were not modified by Stage 3.
