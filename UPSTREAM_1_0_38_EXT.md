# Upstream 1.0.38 integration

This table records the upstream merge that produced Ext.1 and its baseline. It is a
historical record. The current published release is `1.0.38-ext.13`, code `1533`.

| Item | Value |
| --- | --- |
| Upstream target | `v1.0.38`, `7552e1f31086ad64c59f29434a11ec6638176534` |
| Fork baseline | Ext.9, `30121526a57f872da091265cfedb6ad2214d9607` |
| New version | `1.0.38-ext.1`, code `1521` |
| Package | `app.dsforever.ext` |
| Bundled companion set | `424` |

The table records the merge-time set. Ext.13 uses companion set `434`.

## Preserved fork behavior

> These points describe Ext.9 behavior at merge time. Ext.13 changed two of them:
> Shortest Path Forever is removed, and its walking-route drawing on the bottom
> Home map and the Map room is gone. See [RELEASE_EXT.md](RELEASE_EXT.md) and
> [NAVIGATION_EXT.md](NAVIGATION_EXT.md) for the current behavior.

- Questie and Shortest Path Forever replace Polestar installation and automation.
- QuestieDB has one installer, with Forever contract checks and a verified repair fallback.
- Navigation follows the focused quest automatically once enabled. Later opt-outs persist.
- The bottom Home map and Map room show the active walking route. Stale routes and transport gaps are not drawn as walking paths.
- Menu → GPU driver retains Bundled, System, and compatible imported Adrenotools ZIP choices.
- The FPS action sends a safe local Ctrl+R chord. It now reads upstream's queued logical key state, including held modifiers.
- Game FPS and measured output FPS remain separate. HUD sampling stays off the UI thread.
- Ext keeps its package, signing identity, update channel, and disabled upstream report-upload endpoint.

## Upstream changes retained

The merge includes these upstream changes:

- Home editing, controller situations and chooser grids.
- Sticky realm and character keys.
- Loading gates and queued X input.
- The foreground game service.
- HTTPS CDN downloads and resumable installs.
- Repair tooling.
- Memory and cache improvements.

Upstream's video-memory cap and native BC texture mode on detected Adreno devices are retained. Light 8 applies automatically on 8 GB models, including pipeline lifetime tracking and four compiler threads. Low-memory graphics cuts now include 12 GB models and can reduce particle and spell density. This release does not claim to fix the separately reported missing Mind Blast effect.

## Build and verification

CI checks the fork's driver, FPS, Questie, navigation, route-model and native map-rendering tests. It also checks selected upstream input, service, launch, Home layout, character-key, loading and memory tests.

The DNS shim is rebuilt from merged source with the pinned Android NDK. Packaging checks that the APK contains that exact CI-built binary. The runtime trim uses Python 3.13.3 and zstandard 0.25.0, matching upstream's recipe. Upstream's pinned trimmed-runtime hash remains enforced. Source provenance and license notices remain in the repository.

## Install and test

- Install over Ext.9 without clearing app data.
- Do not run original DS Forever and Ext against the same game folder at the same time.
- Test these items on the Thor before treating this merge as device-validated: gameplay, controller input, driver selection, `/questie`, automatic navigation and both bottom-screen maps.

Hardware testing on a physical Thor is still unverified.
