# Repository task-scope rules for AI contributors

These instructions apply to all work in this repository.

## Scope and user authorization

- Implement **only the task explicitly requested by the user**.
- Do not refactor, redesign, rename, remove, replace, or otherwise change unrelated functions, screens, flows, APIs, data models, assets, dependencies, or configuration.
- Do not add unsolicited improvements or "clean up" adjacent code.
- A change outside the requested scope is allowed only when it is demonstrably necessary to complete the requested task; keep it minimal and explain why in the report.
- Before editing, inspect the relevant existing implementation and preserve established behavior. Prefer the smallest focused diff.
- Do not treat a technical specification for a later stage as authorization to implement that stage early.
- If a requirement is ambiguous or would require a significant unrelated change, stop and ask the user rather than deciding on their behalf.
- Report exactly what was changed, what was tested, and any remaining limitations. Do not claim a check passed unless its result was observed.

## YUBERA Android / Website boundary

- The Android repository is the primary work area.
- The YUME Website repository may be inspected read-only to understand existing APIs, synchronization, authentication, or embedded-player integration.
- Do not change website UI, design, user-facing functionality, routes, backend logic, database schema/data, Workers, production configuration, or any other website behavior unless the user explicitly authorizes the specific website-side change.
- The Android app must remain a native Android app. The embedded anime player is the designated WebView exception and must use the existing trusted website/player integration.

## Test-build policy

- The current app is an internal/test build. Do not block or remove an explicitly requested test feature solely because legal documents or production-readiness tasks are planned for a future release.
- Do not invent consent, legal-document availability, or production compliance claims.
- Production/legal readiness is a future user-authorized task.

## Workflow

- Work on a focused branch and PR when practical; do not push directly to `main` unless explicitly requested.
- Run the relevant checks for the requested change. If CI is pending, canceled, or unavailable, clearly report that verification is incomplete.
- Avoid changing unrelated CI settings or tests merely to make a task appear complete.
