# Warning review

This review follows the published Ext.13 release at `fb53fafb`. The cleanup is not part of that APK. Local checks do not prove device behavior.

## Fixes

| Area | Change | Check |
| --- | --- | --- |
| Test fixtures | Make known non-null fixture values explicit. | The 61 targeted warnings are absent. Affected tests pass. Three Windows-junction tests do not run on Linux. |
| Source nullability | Use non-empty queue operations inside guarded loops. Preserve JSON null and empty-string behavior. Handle a missing parent folder. | The 49 targeted warnings are absent. Parser, route, camera and download tests pass. |
| CI actions | Select reviewed Node 24 releases. Keep Java warning annotations enabled. | Workflow checks pass. A new CI run is still required. |
| CMake | Select SDK CMake 3.22.1, which CI already installs. | Shell and workflow checks pass. A native build is still required. |
| Locale resources | Use `androidResources.localeFilters`. | The same 15 locales remain in the same order. Local modern-debug resource processing passes. |
| Native library packaging | Let `useLegacyPackaging = true` control extraction. Remove the duplicate source manifest attribute. | The local modern-debug merged manifest keeps `extractNativeLibs=true`. |
| Android API calls | Use WindowCompat for decor fitting and the supported long version-code API. Remove the older window and locale-context branches. New builds require Android 13 (API 33). | The final release-selected Android run passed 271 cases with no failures, errors or skips. |
| Launch screen | Use shared WoW UI art, fonts and theme colors. Keep real progress and the abort chord. Use a native Back button. | Android 13/14 layout, pixel, theme, chord and attached Back-button checks pass in the final selection. |
| Test native memory | Reuse one scratch bitmap and Canvas in the Home map frame helper. Recycle the bitmap after each test. | All 18 Home map control cases pass, including a new surface-reuse regression. The complete selection passes without removing checks. |

The modern-debug merged manifest requires API 33 and targets API 36. The 24 local Lua, add-on and workflow scripts pass. Classic, OLED, portrait and large-text fallback screenshots were reviewed. Harvested WoW art is not available locally. Its appearance and physical input still need a Thor check.

## Final validation status

- The gathering screenshot rerun passed its one case and produced six PNG files.
- The release-selected companion run passed 494 cases with no failures, errors or skips. It included `OptStringOrNullTest`.
- The first full Android rerun used all workflow screenshot paths. The kernel killed its Home map test worker for global memory exhaustion. Gradle returned exit code 137 after 316.9 seconds. Its old XML files are not a complete result.
- GPT traced the failure to `HomeMapControlsShotsTest.draw`: it allocated a new 1240×1080 ARGB bitmap on each simulated frame. The helper now reuses one surface and releases it in teardown. Production code and all existing assertions stay unchanged.
- The corrected complete run passed 271 Android cases in 352.8 seconds and 494 companion cases in 27.9 seconds. Both stages had zero failures, errors and skips. All workflow screenshot paths were set, and the run produced 124 PNG files.
- The final review changed the Android test heap override from 4 GB to 2 GB. An evaluated-task check confirmed the 2 GB heap, one worker, Android per-class isolation and companion process reuse. Java heap limits do not bound native graphics allocations. A 0.5-second process sampler measured a maximum test-worker RSS of 954,800 KiB, about 932 MiB. This is a sampled local test result, not a device-memory measurement.
- The final Android test compilation retained 15 memory-callback deprecation diagnostics and the known OpenJDK instrumentation diagnostic. No warning suppression was added. Companion compilation was up to date; this run does not prove a fresh warning-free compile.
- Protocol code blocks, upstream README text, the third-party non-Thor write-up, add-on manifest hashes and live Winlator resources remain intact. The warning report is no longer ignored by Git.

The final receipts are `release-gpt-fixed-app.log`, `release-gpt-fixed-dsforever.log` and `release-gpt-fixed-summary.json` under `/home/apc/infra/ds-ext-build-tools/logs/`. The local commands excluded `checkSessionBridge` because the ignored bridge APK was absent. CI keeps that check. The full native release build, signing and packaging checks still need CI validation before publication.

## Warnings kept for compatibility

Do not replace these APIs only to remove a compiler message. Do not add global warning suppression.

| Warning | Reason to keep the current behavior |
| --- | --- |
| `TRIM_MEMORY_*` constants | Memory callbacks and tests still cover Android 13 and 14. Removing these paths would reduce compatibility with supported devices. |
| `Thread.id` | Android 13 does not provide the newer thread-ID API. It cannot be called unconditionally. |
| `WindowManager.defaultDisplay` | Display selection must keep the current context and external-display behavior. It needs a separate device check before replacement. |
| Legacy IME calls | The keyboard paths use result callbacks and explicit fallback behavior. Replacing them can change input ownership or close a keyboard that is already open. |
| `Locale` constructors | Saved language codes use the existing parsing rules. A replacement must first prove that it preserves those rules. |

## Tool and manifest diagnostics

| Diagnostic | Decision |
| --- | --- |
| Permission removal has no matching declaration | Keep the `tools:node="remove"` guards. They prevent a library from adding unwanted permissions in a later build. |
| Generated Hilt Java uses a deprecated API | Do not edit generated source. Review this with a compatible dependency update. |
| OpenJDK class sharing is limited after bootstrap append | Keep the diagnostic. Test instrumentation can append to the bootstrap classpath. It is not an app runtime failure. |
| Gradle action cache license change | Use the reviewed MIT-licensed `gradle/actions/setup-gradle@v5.0.2`. Do not adopt the newer commercial cache terms without approval. |

The review does not claim a warning-free build. Check the complete build log after the combined test and native-build pass. Record any new diagnostic before release.
