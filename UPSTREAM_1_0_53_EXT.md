# Upstream 1.0.53 integration

Status: [Ext.21 published as a test prerelease](https://github.com/dominiquekleeven/ds-forever-ext/releases/tag/v1.0.53-ext.21). Ext.19 and Ext.20 were not published.

| Item | Value |
| --- | --- |
| Fork baseline | `587694bed`, Ext.18 |
| Upstream snapshot | `f4f7031aa`, `v1.0.53` |
| Common source baseline | `7552e1f31`, `v1.0.38` |
| App version | `1.0.53-ext.21`, code `1541` |
| Release commit | `d752d0795` |
| Release CI | [49272841577](https://github.com/dominiquekleeven/ds-forever-ext/actions/runs/49272841577): tests, build, and release passed |
| Companion set | `533` |
| Backup and recovery | `/home/apc/infra/backups/ds-upstream53-20261213T115000Z/RECOVERY.md` |

## Included work

The review covers new changes after `v1.0.46` and earlier deferred work. Builders integrated source groups. This is not a blind Git merge.

| Area | Included changes |
| --- | --- |
| Controller | Hold and release safety, double-tap timing, trigger encoding, button modes, skill-page controls, and alerts |
| Input and rendering | Unicode text, held Shift, mouse buttons, stalled X output, frame-generation lock source changes, and display fitting |
| Chat | Per-tab history and send targets, unread indicators, typing tools, and lifecycle cleanup |
| Social | Friend requests, recent allies, and full friend and guild lists |
| Dungeons and quests | Dungeon atlas and journal, boss and item details, Questie views, quest-item status, and native focus fixes |
| Professions | LevelSmith guide integration, tracked recipes and tasks, and Make Space fixes |
| Inventory and interaction | Bags tools, disenchant recovery, trade items, vendor currency, bank slots, and native auction-house fixes |
| Home and layout | Docks, Bags widget, aura sheet, card sizes, cast-bar editing, single-screen tools, and Wings |
| Performance and storage | Lower per-frame work, bounded redraws, atomic configuration writes, safe log trimming, memory controls, and optional graphics controls |
| Optional audio | GNAudio Direct path, with Standard/PulseAudio kept as the default |
| Other tools | Legacy and Collections views, talent-spec switching, lid controls, translations, and matching tests |

## Retained Ext rules

- Keep the Ext package, signing identity, updater, and runtime archive pins.
- Keep 30 game FPS with Lossless 2x defaults and independent FPS counters.
- Keep driver choices, Questie, TomTom, native navigation, and map overlays.
- Keep native auction-house protections and menu/input ownership.
- Keep Polestar `0.4.4.2`, bottom-screen settings, manual tracking, and player Hide ownership.
- Keep logout-only SavedVariables writes. Exclude the continuous Polestar progress mirror.
- Keep Ext's QuestieDB Forever contract-4 validation. Do not replace it with upstream's contract-1 guard.

## Exclusions

The user chose to keep current authentication. Browser sign-in changes, session-helper changes, account handover, account sign-out, and China-region sign-in are excluded. `NativeLogin` has diagnostics-only hooks for existing traffic samples. They do not change sign-in, credentials, or regions.

Experimental Mesa and DD-Turnip packages are not added. Existing Ext driver choices remain. Their package-only tests skip when the corresponding binary is absent. Driver selection and fallback tests still run. Report-parser source and tests are updated. No report worker is deployed.

## Review corrections

- Restore full upstream chat behavior. Do not replace tab behavior with compatibility stubs.
- Restore Ext's native focus behavior. An explicit focus retires the old planner pin.
- Share pause cell 28 safely. A bank-prefixed request opens dungeon details. A lone cell-28 request toggles the WoW FPS counter.
- Keep one hardened add-on installer implementation after conflict resolution.
- Apply Ext's saved custom or System driver choice before upstream's optional driver selection.
- Preserve existing authentication APIs in mixed launcher and UI files.
- Keep the `Remembered` account label and diagnostics accurate for the retained helper. Do not promise account-list skipping.
- Update synthetic fixtures for the new protocol. Keep behavior assertions.
- Keep all existing translation keys in both language files.
- Parse the Questie version before the `+` dependency suffix in bundle tags.

## Validation

| Check | Result |
| --- | --- |
| Python and Lua release/feature selection | 60 scripts passed |
| Source-archive release checks | All 60 passed from a source copy with no `.git` directory, including the pinned encoder comparison |
| Bundled Lua 5.1 syntax | 31 files passed |
| Add-on manifest | Exact 63-file set passed |
| Native page-out host tests | Passed with isolated test processes |
| Native frame-generation renderer | Rebuilt from current source; all 2,696 exports and 40 renderer JNI methods preserved; 16 KB alignment checked |
| Report-worker tests | All 17 passed with Node 22.24.0; no worker deployed |
| Translation keys | No existing key lost: Spanish 2,606 to 3,181; French 2,587 to 3,161 |
| CI workflow structure | 11 tests passed |
| Release input checks | 4 tests passed, including changed renderer, audio payload, and source archive rejection |
| JVM compilation | All production and unit-test sources compiled |
| Companion JVM suite, final local run | 4,940 tests: 4,933 passed, 7 skipped, no failures or errors |
| App JVM release selection, final local run | All 428 passed; no skips, failures, or errors |
| Loading baseline comparison | All 10 tests passed for both versions in standalone and controlled Gradle runs |
| Loading release fix | All 11 normal-task tests passed, including the formula comparison; final full-suite measurement: 2.48 ms against the unchanged 6 ms budget |
| GNAudio public-source build | 72 host tests passed; payload check, ABI, and 16 KB alignment passed |
| Final source checks | Add-on manifest passed again; whitespace check passed with CRLF allowed and exact licence text excluded; no conflict markers or high-confidence secret matches |
| Signed APK | CI build and package gates passed; published receipt and existing Ext certificate verified |
| Device tests | Not run; no device connected |

Local JVM checks use the bounded test init script. Earlier runs skipped `checkSessionBridge` because its pinned executable was absent. The helper is now built from unchanged source with the pinned toolchain. Its hash matches the existing pin. Final checks keep the helper gate enabled.

Before release fixes, a normal Gradle run measured `LoadingMathTest.aFrameStaysCheap` at 7.20 ms against its unchanged 6 ms budget. An isolated run of the normal task also failed. An earlier full companion run passed with 4,932 passed and seven skipped.

Controlled comparisons used the same unchanged test for Ext.18 and the candidate. Standalone results were 4.41 ms and 4.58 ms. Temporary Gradle test tasks measured 4.73 ms and 4.68 ms. Each version passed all ten loading tests in both comparisons. The normal Gradle and independently compiled candidate had identical `javap -p -c` output for `LoadingMath`, `LoadingMathTest`, and its companion class. These checks found no introduced loading regression.

Release fixes reduce the loading cost without changing the budget. The eased rise uses `x * sqrt(x)` instead of `pow(x, 1.5)`. The band returns its exact endpoint values without `pow`. A new comparison test checks the original formulas within `1e-6`. Two normal Gradle runs passed all eleven loading tests at 2.73 ms and 4.03 ms. Host timing still varies. Device performance remains unverified.

The final release JVM XML evidence and command log are in `/tmp/opencode/ds-ext19-final-jvm/`. The complete companion suite and the 428-test app release selection passed together, with the session-helper gate enabled. A full app-suite run remains unverified. Loading comparison logs, classes, and bytecode dumps are in `/tmp/opencode/ds-loading-baseline-check/`. The release-fix logs are in `/tmp/opencode/ds-loading-release-fix/`.

The broad builder test scan found old failures outside the release selection. This document does not claim that every repository test passes.

## Release limits

The user authorized release fixes and publication on 14 December 2026. Ext.21 was published after all CI gates passed. Its receipt matches the release tag, package, native payloads, and existing Ext signing certificate. APK SHA-256: `bdaab48338f7d75af9d0049c31038f465930863696587448adcbf69f36001eca`. No device install was done. Hardware input, display behavior, performance, and battery use remain unverified.

`tools/build-vulkan-renderer.sh` rebuilds the modern renderer with pinned public dependencies. The release candidate includes the lock fixes in the rebuilt `libvulkan_renderer.so`, SHA-256 `73c1a7857999371985e069674d8e30b69fc5bebbb7b78132018d8e702a20c0b2`. Repeat builds matched. The build uses an out-of-tree source copy because the inherited CMake file also declares an unrelated `winlator` target with absent source files. Static ABI checks passed. Device behavior remains unverified.

Ext.19 CI built the signed APK and passed its JNI audits, but the renderer hash gate rejected it. Android packaging stripped the already-stripped binary again. The local debug strip task reproduced the change from `73c1a785...` to `c624f5cf...`. Ext.20 excludes only this library from that second strip step. The local Android strip task then preserved the exact reviewed bytes. All eleven workflow tests and four package-input tests passed. The exact-byte package gate remains enabled. The failed Ext.19 tag stays unchanged.

Ext.19 CI also found that the frame-budget test could not load an old Git revision in its shallow checkout. Its app and companion JVM gates passed. Ext.21 stores the exact v1.0.38 encoder baseline as a hash-checked test fixture. It keeps all encoder comparisons and frame-budget assertions. Ext.20 was cancelled as superseded. Both earlier tags stay unchanged.

The new GNAudio payload is rebuilt from public source `fae5e10ab9ca3983d982de4d0f89fe451577049e`. Host tests, 16 KB alignment, and the upstream payload check passed. The exact source archive will accompany the release. See `licenses/gnaudio/BUILD-RECEIPT.txt`. This closes the new audio source-revision gap, not unrelated inherited rights questions in [the release notices](RELEASE_NOTICES.md).

## Builder use

Usage records come from `infra/opencode-usage.py`. Some sessions exceed its two-page range. Their counters are partial, not totals. Per-correction differences are unavailable for those sessions because the sample range changes. Input and cached input are separate counters. The primary reviewed source changes and runs combined checks.

| Task | Model calls | Input | Cached input | Output | Seconds | Counter scope |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Audit | 124 | 461,135 | 3,303,168 | 31,606 | 483.5 | Complete |
| App and app tests | 186 | 345,940 | 4,923,438 | 35,292 | 3,225.0 | Partial |
| Lua and data | 185 | 381,310 | 5,137,932 | 29,529 | 2,343.4 | Partial |
| Companion core and tests | 186 | 408,281 | 5,215,324 | 32,605 | 3,385.0 | Partial |
| Companion features and host | 184 | 504,655 | 4,996,284 | 36,371 | 3,738.4 | Partial |
| Support and licences | 137 | 284,051 | 3,706,318 | 24,303 | 658.8 | Complete |
| Release loading fix | 44 | 104,789 | 1,220,096 | 10,804 | 713.3 | Complete |
| Release renderer build | 71 | 72,795 | 1,882,880 | 13,724 | 166.7 | Complete |
| Release audio build | 55 | 69,295 | 1,355,008 | 12,224 | 100.3 | Complete |

Result: the audit produced the integration groups. The five implementation builders changed source, assets, tests, and notices. Primary review corrected integration gaps. The table does not add partial counters into a total.
