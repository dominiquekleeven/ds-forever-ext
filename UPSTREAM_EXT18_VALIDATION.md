# Ext.18 validation

Candidate: `1.0.38-ext.18`, version code `1538`, companion set `438`.

This release selects six fix groups from upstream `v1.0.46`. It is not a full merge. See [the backport record](UPSTREAM_BUGFIX_BACKPORTS.md).

## Checks

| Check | Result |
| --- | --- |
| `dsforever` release selection | 612 tests passed. No failures or skips. |
| `app` release selection | 299 tests passed. No failures or skips. |
| Lua and source release selection | 32 scripts passed after the fixture corrections below. |
| Companion manifest | Exact hashes and set 438 passed. All bundled Lua compiled under Lua 5.1. |
| Changed Lua | Map, Hub, Interact, and Dialogs checks cover Lua 5.1 and 5.4 syntax. |
| Polestar package and API | Official 0.4.4.2 package checks passed. Package pins are unchanged. |
| Polestar Hide | Ownership, player hides, combat, reset, logout, and failed-read/restore checks passed. |
| Native navigation | Focus, unwatch, stale choices, abandon, compass, and startup checks passed. |

Local JVM tests used the bounded release selections and `-x checkSessionBridge`. The native helper is absent locally. CI must build and verify native packaging, the signed APK, and the release receipt before publication. No signing check was disabled in CI.

## Review corrections

- Keep Polestar Hide ownership after a failed state read or restore. A later check can finish the restore. Tests cover failed Off and logout calls.
- Update the old planner-pin fixture to match the fork's existing retirement behavior. Add explicit Manual-watch, compatibility-fallback, app-focus, and user-waypoint checks.
- Update the mailbox cell expectation after its five reserved cells. Keep the native AH policy unchanged.
- Load the real quest tracking state in the isolated navigation harness. Update only the three quest bridge tags in the marker fixture.

## Builder use

These are complete child-session totals from the local usage report. Input and cached input are separate counters. The primary reviewed each diff and runs the combined tests.

| Task | Model calls | Input | Cached input | Output | Seconds | Result |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Polestar cards and visibility | 156 | 300,702 | 3,699,200 | 54,203 | 544.7 | Implemented. Targeted Lua checks passed. |
| Manual quest tracking | 141 | 290,617 | 3,527,168 | 57,769 | 376.3 | Implemented. Primary corrected the old planner-pin fixture. |
| Mailbox and corpse recovery | 159 | 270,597 | 4,084,096 | 52,391 | 358.6 | Implemented. Primary corrected the reserved-cell fixture. |
| Player graphics settings | 39 | 108,617 | 1,010,944 | 26,759 | 139.7 | Implemented. JVM validation left to the primary. |

The builders did not run Gradle. A builder's broad tools scan found old failures outside the release selection. This task does not claim that every repository test passes.

## Limits

No APK is installed by this task. Physical Thor display, input, gameplay, FPS, and battery use remain unverified.

Install over the existing Ext app. Do not uninstall or clear app data. Close WoW fully before the first launch with companion set 438.
