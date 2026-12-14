# Selected upstream bugfixes

## Unreleased 1.0.53 integration

The local tree includes a broad integration from upstream `v1.0.53` (`f4f7031aa`). Earlier feature exclusions are not a blanket limit for this task. Authentication stays unchanged on user request. Ext defaults and safeguards remain required. See [the integration record](UPSTREAM_1_0_53_EXT.md) for scope, checks, and release limits.

## Ext.18 selection

Upstream was checked again on 6 December 2026. Its latest release is `v1.0.46`, published on 3 December. Its `main` branch has no newer commits. This is a selected backport, not a full merge.

| Group | Upstream commits | Scope |
| --- | --- | --- |
| Polestar cards | `be86fd0c` | Show an open goal without a focus group or waypoint. Check plain progress values before comparisons. Log a changed blank-card reason without quest names. |
| Polestar visibility | `5d13268b` | Use Polestar's own Hide API. Record only hides made by DS Forever. Preserve player hides and defer protected work in combat. |
| Manual quest tracking | `8e14aedc`, `5315845b` | Let the player's native or bottom-screen Track choice stop automatic Polestar focus changes. Adapt the fix to this fork's older quest bridge. |
| Mailbox | Mail portions of `c1ce8877`, `30c80204` | Keep unavailable controls disabled. Open inbox letters 41–50 through the bounded tap bridge. Keep Send Mail text safety. |
| Graphics choices | Local-config portion of `e5da82e6` | Preserve player graphics settings at launch. Match setting names without case differences. Keep required window, input, and frame settings. |
| Corpse recovery | `566dc0e6` | Offer a checked Accept fallback when the native corpse-recovery prompt is missing. Keep native dialog handling. |

Keep Polestar `0.4.4.2`, Questie, native AH, driver choices, 30 FPS + Lossless 2× defaults, and logout-only saves. Exclude Duo memory changes, new drivers, Smart Graphics, streaming changes, AH mirror changes, and the Home redesign. Defer the mixed loading, Spoken, and indoor-map changes in `dc105c92`.

Protected source backup and recovery: `/home/apc/infra/backups/ds-ext18-upstream-20261206T200814Z/RECOVERY.md`. See [Ext.18 validation](UPSTREAM_EXT18_VALIDATION.md).

## Ext.17 candidate

This candidate adds selected changes from upstream v1.0.43 through v1.0.45. It is not a full upstream merge.

| Group | Upstream commits | Scope |
| --- | --- | --- |
| Start-screen memory | `dca20feb` | Bound the NPC kind cache. Limit a fresh old-log read while the local game is closed. Keep full reads for a running or starting game. |
| Add-on installation | `4b5ec6ec`, `58953133` | Sync staged files before replacement. Repair damaged bundled files at Play. Check third-party files after replacement. Keep rollback and diagnostic checks. |
| Bags cursor | `7c4430b7` | Reconcile predictions against the grid move counter, not the general report counter. Drop stale predictions after a bounded wait. |
| Send Mail text | `76c64904` | Commit typed text before field changes or Send. Keep voice-page cancellation separate. Refuse Send while a field remains open. |
| Polestar guide and cards | `645060af`, `82f79588`, `c13f7f45`, `be8193ff`, selected `6fffae33` | Advance completed guides when the next guide fits the player. Keep clear step text and look-back controls. Adapt the bridge and top-screen window handling to the new package. |

Polestar's official package is `Polestar-0.4.4.2.zip`, tag `v0.4.4.2`, 96,185,201 bytes. Its SHA-256 is `def673c031fddb5f36ef5943f252b413b8376e4a2375759114ad10c421aab9ec`. The package downloads at setup. It is not bundled in the APK.

Keep the Ext.16 bottom-screen Polestar settings and character choices. Keep Questie, native AH, manual waypoints, driver choices, frame defaults, and logout-only serialization. Do not add upstream's continuous Polestar progress mirror or its exit rewrite.

Validation passed: 872 JVM tests with no failures or skips, plus 30 Lua and source-check scripts. See [the validation record](UPSTREAM_EXT17_VALIDATION.md) for results and limits. The release workflow checks the signed APK before publication. Recovery: `/home/apc/infra/backups/ds-ext-upstream-five-20261202T161113Z/RECOVERY.md`.

## Earlier backports

This table records the upstream bugfix groups that Ext carries. The commit hashes and
scope limits are exact.

| Group | Upstream commits | Scope |
| --- | --- | --- |
| Crate/supply-box selection | `a6c6d975e34fda50d8074316179bc3d03dee95eb`, Bags/test portions of `9b769805a5e1e4defb89aa68d9abbb529403a393` | Keep trade goods through the whole pick; omit the crate; no duplicate consumables; kits remain gear-only. |
| Patch-server failures | `19eef43181e32450283b93855ecf0abbb415fd55`, downloader-only correction from `f8c9d480a5b6560d8a42786235b397d90a4c2042` | Three bounded direct-install attempts; reason-specific errors; setup log and es/fr display. No authentication or TLS-policy change. |
| Java frame-generation freeze mitigation | `829fcce2cbeed0f11517f2b4dc6c02194e75fab8`, `c2114eb42007d00dceead6632b46ab1e53ecd0fc` | Separate Java lock; unchanged pushes skipped; render lists deferred during shader/on-off pushes; lifecycle retains the native handle. Ext additionally fingerprints shader content because the cache writer reuses filenames. |
| Weak view/host listeners | `4319540c`, host-listener portions of `3e8acf8f` | Weak owner arguments for selected static settings listeners; preserve Ext's six host registrations. No broad lifecycle rewrite. |
| False disabled-add-on warning | `23ddf008`, warning/traffic portions of `9b769805` | Diagnostic suppression around disconnect/character select; sustained world traffic rearms genuine warnings. No authentication-policy or polling changes. |
| AH Sell | `e46b123a`, AH portions of `9b769805` | Refused-item reasons, bag counts, scrollbar and controller-follow; keep Ext auction Buy Now and tooltip protections. |
| LT/RT bar correctness | `c59b0f3c`, `b1766039`, `37538de7` | Scoped bar/stance/controller/possess rewiring, combat deferral and index invalidation; preserve Ext menu ownership and neutral gates. |
| Gathering tracking | `9170d42a`, `0d05f993`, `2bebb643` | Explicit on/off from actual native tracking state; Ext permits only one global pending tracking tap. Native minimap dots only. |

Upstream ships these fixes in stable v1.0.39, and they remain in v1.0.41 (`afefaf66a39b756f86d8dac5cba7ca8850282876`). This work is not an upstream version merge.

Ext.9 selected the additional groups from the v1.0.39–v1.0.41 review. It excludes the logpolling and response-latency work, indoor changes, driver changes, native-renderer changes and broad UI changes.

Test counts from the local harnesses:

| Harness | Tests |
| --- | --- |
| Local memory/warning | 33 |
| AH grid/translation | 13 |
| LT/RT | 35 |
| Gathering | 21 |
| Retained combat | 530 |
| Native-menu ownership | 134 |

Android view collection and screenshots are CI gates. They are not local device evidence.

Protected source backups:

- `/home/apc/infra/backups/ds-ext-weakviews-disconnect-20261126/`
- `/home/apc/infra/backups/ds-ext-ahsell-backport-20261126/`
- `/home/apc/infra/backups/ds-ext-ltrt-gather-20261126/`

Integration recovery: `/home/apc/infra/backups/ds-ext-integration-20261126/RECOVERY.md`.

## Limits

- The renderer mitigation is Java-only. Native source fix `2958b10c` is not included. The existing prebuilt library still has its native lock and critical-array behavior. The Java mitigation reduces the known trigger. It does not prove that every freeze is fixed.
- Ext keeps these settings and choices: 30 game FPS plus Lossless 2× defaults, independent FPS counters, driver selection, Questie and TomTom, map overlays, signing and runtime pins.
- The scoped tests cover crate behavior, local HTTP replies and error classification, and Java lock wiring and duplicate pushes. Hardware GPU and Android UI integration still require device or CI checks.
- Release version labels and the affected addon manifest hashes belong to the primary integration task.

Protected pre-edit files and recovery: `/home/apc/infra/backups/ds-ext-upstream-bugfixes-20261125/RECOVERY.md`.

## Historical validation at backport time

- Local tools: `tools/test_kits.py` with 98 checks, `RendererFreezeLocksTest` with 5 JVM source-wiring tests, and the existing isolated frame-default/FPS/model harness with 42 tests. All passed.
- Executable-code token comparisons matched the selected upstream downloader, Java renderer and final Bags implementation. The helper now has an Ext-specific safe dedupe adaptation: SHA-256 of up to 64 MiB on settings pushes only. Changed bytes reload even with unchanged path, size and mtime. Missing, unreadable or oversized caches always retry. No failed read is remembered as identical. Native renderer source and Ext FPS defaults and manager are unchanged.
- At backport time, CI compilation and the `WowPatchAnswerTest` and `FrameGenPushesTest` runs were pending. The local environment then had no Android SDK or JDK. That limit no longer describes the current build host.
- At that time, the 9 `FrameGenPushesTest` methods compiled against the actual Java source symbols, and the 5 Java lock-wiring tests passed. The behavioral tests use real temporary caches, including same-length and same-mtime content changes, failed reads, distinct paths and `forget()`.

Current candidate validation is recorded in the [warning review](docs/WARNING_REVIEW_EXT.md). The published Ext.13 CI run passed its release gates. That run does not validate the later uncommitted cleanup.
