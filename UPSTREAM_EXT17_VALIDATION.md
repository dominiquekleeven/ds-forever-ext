# Ext.17 validation

Candidate: `1.0.38-ext.17`, version code `1537`, companion set `437`.

This version adds the five groups in [the backport record](UPSTREAM_BUGFIX_BACKPORTS.md). It is not a full upstream merge.

## Local checks

| Check | Result |
| --- | --- |
| `dsforever` release selection | 574 tests passed. No failures or skips. |
| `app` release selection | 298 tests passed. No failures or skips. |
| Lua and source checks | 30 scripts passed. This includes Lua 5.1 compilation and exact add-on manifest hashes. |
| Official Polestar package | Version 0.4.4.2 matched its pinned size and published SHA-256. All package folders fit the installer limits. |
| Polestar API guard | All used Engine, Guides, namespace, and Compat names exist in the official package. |
| Polestar settings bridge | Passed with the official package's `ns.Get` and `ns.Set` functions and test storage. |
| Polestar controls | Guide, card, look-back, settings, touch, controller, Back, combat, and missing-add-on checks passed. Settings checks cover Android 13 and 14. |
| Installer migration | Recorded obsolete Polestar folders move to backup. Unrecorded folders and SavedVariables stay unchanged. |
| Retained behavior | Native-menu ownership and logout-only save checks passed. |
| Source formatting | `git diff --check` passed. |

## Release checks and limits

The existing release workflow builds the signed APK. It checks package identity, signing, native libraries, runtime pins, and release receipts. Publication requires both the build and test jobs to pass.

Local JVM checks excluded `checkSessionBridge` because the native login helper was absent on the local build host. The local streaming core was also absent. Local checks do not replace the full release workflow.

Physical Thor display, input, gameplay, FPS, and battery use remain unverified. Tests use generated character data. They do not migrate a real Polestar 0.2.5 SavedVariables file inside WoW. The installer preserves those files for the official add-on's own migration.

Install over the existing Ext app. Do not uninstall or clear app data. Close WoW fully before the first launch with companion set 437.
