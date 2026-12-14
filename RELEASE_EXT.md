## DS Forever Ext — AYN Thor test build

Community fork of [DS Forever](https://github.com/Jreese702/DS-Forever). Not an official upstream release.

This version is **1.0.53-ext.21**, version code **1541**. Install the signed release over the existing Ext app without uninstalling or clearing data. The sections below retain earlier release history.

### Ext.21 upstream 1.0.53 integration

- Integrate reviewed upstream changes through `v1.0.53`. This is an Ext test release, not an official upstream release.
- Update controller hold and release handling, Unicode input, chat tabs, friend and guild views, dungeon tools, professions, Bags, and Home layout tools.
- Add performance and memory controls, safe configuration writes, log trimming, and optional Direct audio. Standard audio stays the default.
- Reduce loading-screen math cost without changing its light formulas or the 6 ms host-test budget. Rebuild the native renderer with the frame-generation lock fixes.
- Build Direct audio from pinned public source. Include its source archive and build receipt with the release.
- Preserve the already-stripped renderer bytes during APK packaging. The Ext.19 candidate failed this check and was not published. Keep its failed tag unchanged.
- Keep a pinned encoder fixture for frame-budget regression tests. These checks no longer need old Git history. Ext.20 was superseded before publication. Earlier tags stay unchanged.
- Keep current authentication. Do not add upstream account sign-out, account handover, or China-region sign-in.
- Keep imported and System GPU drivers, Questie and TomTom, native navigation, native Auction House protections, Polestar settings and manual tracking, and logout-only saves.
- Keep the 30 FPS + Lossless 2× defaults and independent measured FPS counters. Do not add experimental Mesa or DD-Turnip packages.
- Companion set 533 updates the game bridge at the next full game launch. Close WoW fully first. Do not uninstall or clear app data.
- Signed-build and automated test gates must pass before publication. Physical Thor gameplay, display, input, and battery use remain unverified. See [the integration record](UPSTREAM_1_0_53_EXT.md).
- Final local checks passed: 4,933 companion tests with seven skips, all 428 selected app tests, 60 Python/Lua checks, and native host tests. The full companion run measured loading math at 2.48 ms.
- Existing component rights questions remain in [the release notices](RELEASE_NOTICES.md). This test release is not legal clearance.

### Ext.18 selected upstream fixes

- Keep Polestar cards visible when an open goal has no focus group or waypoint. Check progress values safely before comparisons.
- Use Polestar's own Hide API to prevent target-list flashes. Restore only hides made by DS Forever. Keep the player's visibility choice and combat guards.
- Let manual quest tracking take priority over Polestar focus sync. Keep native quest focus, Questie, and abandon safeguards.
- Fix disabled mailbox controls and opening inbox letters 41–50. Keep Send Mail text when fields change.
- Preserve the player's graphics choices at launch. Keep required window, input, and frame settings.
- Offer a checked corpse-recovery Accept fallback when the native prompt is missing.
- Keep Polestar 0.4.4.2, native AH, driver choices, 30 FPS + Lossless 2× defaults, and logout-only saves. No Duo memory changes, Smart Graphics, new drivers, or Home redesign.
- Companion set 438 installs the changed bridge at the next full game launch. Close WoW fully first. Do not uninstall or clear app data.
- Local checks passed: 911 JVM tests with no failures or skips, plus 32 Lua and source-check scripts. Publication requires the signed-build and test gates to pass.
- See [the backport record](UPSTREAM_BUGFIX_BACKPORTS.md) and [validation record](UPSTREAM_EXT18_VALIDATION.md). Physical Thor gameplay remains unverified.

### Ext.17 selected fixes and Polestar update

- Bound the map's NPC kind cache. Limit an old-log replay when the game is closed. Keep the existing read path for a running or starting game.
- Sync staged add-on files before replacement. Repair damaged bundled files at Play. Check third-party files after installation and restore the old folders if the check fails.
- Fix Bags cursor jumps during fast D-pad input. Commit Send Mail text before field changes or Send. Keep voice-page cancellation separate.
- Update Polestar from 0.2.5 to official 0.4.4.2. Verify its package size and SHA-256. Keep SavedVariables and the user's installation choice. Move only recorded obsolete package folders to backup.
- Update guide progression, step cards, and look-back controls. Minimized Home cards keep one action or objective line. Keep the bottom-screen guide menu and common settings. Opening settings does not enable automation. Keep combat and missing-add-on guards.
- Keep Questie, native AH, manual waypoints, the native compass, driver choices, frame defaults, and logout-only serialization. Do not add a continuous Polestar progress mirror.
- Companion set 437 installs the changed bridge at the next full game launch. Close WoW fully before that launch. Do not uninstall or clear app data.
- Local checks passed: 872 JVM tests with no failures or skips, plus 30 Lua and source-check scripts. The Polestar package and API checks use the verified official release. The release workflow checks the signed APK before publication. Physical Thor gameplay remains unverified. See [the validation record](UPSTREAM_EXT17_VALIDATION.md).

### Ext.16 Polestar and bottom-screen settings

- Restore Polestar alongside Questie. Questie keeps its quest markers and tracker. Polestar provides guide routes and steps. Keep the upstream-pinned Polestar 0.2.5 package; this release does not update that third-party version.
- Existing installs enable Polestar once. New installs show the guide prompt. Later Off choices stay Off. Questie's installation choice remains independent. SavedVariables and disabled-storage recovery copies stay intact.
- Open Quests > Polestar to select a guide, choose a path, and manage steps. Select the Polestar row in the Map room and press X to open the same menu. Controller bindings also offer the Polestar menu and next/previous step commands.
- Open Polestar settings in that bottom menu for Auto quest, Auto vendor, Auto repair, and Top screen. Auto quest accepts and turns in guide quests. Auto vendor sells grey items and buys guide supplies. Auto repair repairs gear at a vendor. Top screen shows or hides Polestar windows.
- These controls share the existing character settings. Opening the page does not enable automation. Make changes outside combat while Polestar is connected. Advanced Polestar settings are not mirrored.
- Companion set 436 restores the game bridge. Close WoW fully and relaunch through Ext after updating. The native quest-location marker, compass, Questie, map camera fixes, drivers, frame settings, horizontal HUD, native Auction House, and logout-only serialization remain unchanged.
- Local checks cover Android 13/14 settings controls, touch selection, controller input, Back, missing add-on and combat guards, character choices, guide navigation, and exact add-on hashes. Release CI must pass before publication. Physical Thor appearance, gameplay, input, and performance remain unverified.

### Ext.15 native quest-location marker

- Enable Blizzard's native floating quest-location icon and distance through `showInGameNavigation=1` at login or UI reload. The focused quest must have a valid game destination. This is the native in-world marker, not the quest-list panel or a new add-on.
- Apply it once when the companion starts. No timer repeatedly changes the setting. A missing or refused CVar API does not stop companion startup. Questie, the DS Forever compass, native quest focus, manual waypoints and other CVar choices remain unchanged.
- Companion set 435 updates `Core.lua`. Close WoW fully and relaunch through Ext after updating. No uninstall or data clearing is needed. The startup regression runs the real Lua on Lua 5.1 and 5.4. Physical marker appearance and distance still need a Thor check.

### Ext.14 cleanup and launch screen

- New APKs require Android 13 (API 33) or newer on ARM64. Compile and target SDK stay at 36. The app is not restricted to Thor devices.
- The launch panel uses the shared WoW UI art, fonts and theme colors. The Back button supports native accessibility. Progress stays indeterminate when the caller supplies no amount. The abort chord stays Start + Select/Back + L2 + R2.
- Remove the inactive SPF decoder, painter and their route-only tests. Remove two Android classes with no live callers. Keep Questie and the native DS Forever compass. The later test-duplication audit proved no further safe removals.
- Correct nullability and structural Kotlin warnings. Keep compatibility APIs where replacement could change behavior. See the [warning review](docs/WARNING_REVIEW_EXT.md).
- Update the reviewed CI actions, select SDK CMake 3.22.1, and reuse one process for pure JVM tests. Android test classes stay isolated.
- Reuse and release the Home map test's scratch bitmap instead of allocating a surface on every simulated frame. This fixes a local test-memory failure without changing game rendering or removing checks. The final local release selection passed 765 Android/JVM cases with no skips and produced 124 screenshots.
- Keep the package name, persistent signing, in-place updates, saved settings, driver choices, native AH input ownership, horizontal HUD, independent FPS measurements, and logout-only serialization. Do not uninstall or clear data.
- No new upstream backports are included. Local checks do not prove Thor appearance, physical input, gameplay, FPS or battery use. The full native release build and CI still need to pass before publication.

### Published Ext.13 baseline

- Updated to upstream **1.0.38** (`7552e1f3`). It brings the upstream Home editor, controller situations, sticky character settings, loading and input fixes, HTTPS downloads, and memory improvements. Fork-specific integration notes: [UPSTREAM_1_0_38_EXT.md](UPSTREAM_1_0_38_EXT.md).
- This is **1.0.38-ext.13**, version code **1533**, signed with the existing Ext key. Install it over an earlier Ext build. Do not uninstall or clear data. Questie, the DS Forever compass, GPU driver selections, and independent FPS measurements remain part of this fork. Polestar is not restored.
- The existing one-time Ext migration uses a **30 FPS game cap with Lossless frame generation enabled at 2×**, targeting 60 output FPS. Ext.13 does not repeat that migration. It does not reset later manual choices. The prior settings are kept privately for recovery. Settings apply to the next game launch; the app does not force a restart of a running game.
- Supply your own licensed **Lossless.dll** if it is not already imported. Ext never bundles or downloads the DLL. Without it, frame generation stays inactive and the game keeps the 30 FPS cap. A 60 FPS target does not promise a measured output rate. The HUD keeps reporting actual measurements.
- Upstream applies extra low-memory graphics reductions on 12 GB models as well as 8 GB models, and Light 8 automatically on 8 GB devices. This can reduce spell and particle detail. It also enables a video-memory cap and native BC textures on detected Adreno devices. Physical-device results remain unverified for this merged release.
- Choose the bundled GPU driver, Android's system driver, or an imported compatible ARM64 Adrenotools driver ZIP. The package name need not contain Turnip: Qualcomm Adreno and other compatible packages are accepted too.
- Existing driver imports and saved selections remain usable across this same-key update.
- GPU driver controls belong in the existing launcher **Menu → GPU driver**, with the app's own theme and controller navigation. The separate top-screen button and Material driver dialog are removed.
- **WoW FPS counter (Ctrl+R)**: bottom-screen **Settings → Performance → Frame limit → Toggle**. The controller command chooser offers the same action. It does not change existing bindings or frame limits.
- Ext.6 fixes the silent FPS action. The local button sends Ctrl+R directly, without an add-on handshake. It shows an unavailable reason when local input is not ready. Keep WoW's default Ctrl+R FPS binding.
- The **Performance HUD** separates **Game FPS** (WoW's `GetFramerate()`, before interpolation) from **Output FPS (presents)** (measured renderer and layer output, including generated frames when active). Enable Performance HUD in the launcher's quick menu. A missing or stale measurement says **unavailable**; it is never game FPS multiplied by a configured factor. Successful renderer presents are not a physical display scanout measurement.
- Use Questie instead of the Polestar add-on. Questie supplies quest markers and objectives. It does not supply Polestar's step-by-step guide.
- Questie 12.12.0 downloads from its official release during setup. Questie settings open on the game screen, not as a mirrored bottom-screen panel.
- Ext.6 waits for Questie's initial download, repairs a missing Forever TOC, checks QuestieDB contract compatibility, and enables both add-ons at each startup. A verified official DB fallback replaces failed cached checks. Failures say **Questie not ready** instead of implying success. Replaced add-ons and AddOns.txt get recovery backups. SavedVariables remain unchanged.

### Ext.11 Blizzard native Auction House

- The Auction House now stays in Blizzard's native UI on the game screen. The bottom-screen AH mirror is disabled. Other mirrored windows are unchanged.
- Outside combat, the native AH suspends bottom-screen gamepad capture. Its confirmation dialogs keep gamepad ownership. Bottom-screen touch stays usable. Settings, AddOns, Help and Game Menu keep their existing touch blocker while open. The previous bottom room resumes gamepad control after the native windows close. Combat keeps the existing GameMenuFrame-only isolation policy. No new combat binding hooks are added.
- Native AH item and comparison tooltips remain visible while the AH is open, even with Hide game tooltips enabled. The saved setting is unchanged. Hidden-buff protection stays active, and ordinary tooltip hiding resumes when the AH closes.
- The companion no longer opens Favorites searches or publishes AH controls on this route. No real auction transaction was used for testing. Installer set 432 updates the add-ons. Close WoW completely and relaunch through Ext. Device acceptance is still needed.

### Ext.11 large-map quest selection

- The large bottom map's quest list now locates quests through the same native-first and Questie-fallback markers that it draws. Selecting a known marker centers the camera on that point, including another quest in the same zone, instead of the zone midpoint. Unknown locations keep the existing zone-name fallback. Questie and TomTom data and the Home minimap are unchanged. Device acceptance is still needed.

### Ext.13 Home expanded-map selection and SPF removal

- Selecting a tracked quest, or tapping its numbered marker on Home's expanded map, now glides to the selected objective or turn-in, centered beside the quest list. This fixes the separate Home camera path that could leave distant left or right objectives offscreen. Questie fallback and native Blizzard points use the same selection camera. At the zone zoom limit, the selected marker takes priority, so the player can remain offscreen. The compact minimap, manual camera controls and corpse priority remain unchanged.
- Shortest Path Forever is no longer downloaded, installed, enabled or offered in Settings. Its quest bridge and bottom-map walking-line export are removed. The existing DS Forever compass and native quest focus and waypoint handling remain. No replacement navigation add-on is installed. Native guidance depends on available game positions, not on a terrain route. See [navigation and migration details](NAVIGATION_EXT.md).
- With WoW fully closed, an installer-recorded SPF folder moves intact to unique disabled add-on storage. SavedVariables and unrecorded manual installs stay untouched. No uninstall, data clearing or settings reset is needed. Installer set 434 delivers the changed add-ons on the next launch through Ext.
- Focus, unfocus, untracking and guarded abandon remain supported. AH gamepad and touch separation, driver choices, independent FPS measurements and logout-only settings serialization are retained. Physical Thor gameplay and performance remain unverified.

### Retained Ext.12 large-map follow-up

- Choosing a quest in the right quest list sends an explicit focus action even if the quest is already focused. This resumes its navigation. Native quest focus alone is therefore not proof that the navigation arrow follows the quest. Repeated focus does not toggle the quest off or delete manual waypoints.
- Quest-list camera movement centers the selected numbered marker in the visible map area left of the drawer. The final clamp no longer moves that target away at the edge of the canvas. World and continent transitions keep the quest list selected, and a map without a shared canvas still receives marker centering after switching. Native point precedence, Questie turn-ins and unknown-location fallback remain unchanged. Thor acceptance is still needed.

### Historical Ext.12 Questie + SPF integration (SPF removed in Ext.13)

This section describes the Ext.12 state only. Ext.13 replaced it, as the Ext.13 section above records. It stays as
history for players who migrate from Ext.12.

- Official Shortest Path Forever 1.45.3 replaced the managed TomTom-only quest backend. Questie 12.12.0 remained pinned. The installer validated SPF's official archive and load files, exposed its add-on card, and no longer retired SPF. Previously managed TomTom moved through the protected backup path. SavedVariables and unrecorded manual add-ons stayed intact.
- The chosen quest followed verified unfinished objectives, NPC/action/talk steps and special objectives, then its turn-in NPC. A live unfinished 1/1 action was not mistaken for completion. Owner-scoped held stops remained at objectives and turn-ins until the quest state changed. Identical goals did not restart the planner, and same-coordinate phase changes used SPF's in-place resubmission.
- Focus changes from the app and from native/Questie setters updated the route. Explicit Home or minimap refocus could resume the current quest without turning automated focus into a repeated push. Unwatching the focused quest, focus clear and confirmed abandon removed its guidance. Acting on another quest did not clear the current route. Existing abandon safeguards remained intact.
- Manual destinations and pause yielded control until an explicit quest refocus. Loading, combat, missing locations, quest removal and opt-outs had dedicated regressions. Missing Questie data cleared stale guidance rather than inventing a route. SPF owned route calculation and its native arrow and marker. Both bottom maps drew its settled measured walking line, with original bends and no invented connector. Pending, failed, preview or transport legs did not masquerade as a walking path. Cross-continent segments and stale clears were validated. See [navigation contracts and validation limits](NAVIGATION_EXT.md).
- Installer set 433 updated the bundled bridge. Players had to close WoW fully and relaunch through Ext with internet access for SPF setup. Do not uninstall or clear data. Physical Thor quest-session acceptance and performance remained unverified. A working route depended on Questie locations and SPF's available walking and transport data.

### Retained Ext.10 Play startup path

- When the current game build's required art is already valid, Play reuses that result. It does not start an optional-only harvest and wait for its game-archive open. Ordinary art and icon initialization still runs. Missing or stale required art, required failures, update stops and pending rebuilds keep the normal wait path.
- An already-running art worker is not forgotten or forcibly interrupted. The existing Play hold, native-file release check and 20-second maximum wait remain unchanged. Optional background work remains available through its existing scheduling rules.
- This removes one unused installed-component scan during bundled-component setup. Both Wine-stage scans remain, so intervening installs and driver or profile changes are still seen. No drivers, native binaries, login policy, FPS choices, log polling or response time change.
- This targets Play-to-WoW startup, not character-to-world loading. No seconds-saved claim was measured on a Thor. Installer set 431 is unchanged. All Ext.9 features, saved choices and logout-only settings serialization remain intact.

### Retained Ext.9 selected upstream fixes and gathering

- The Home, map, cast, chat and host settings listeners hold their owners weakly. This addresses the selected view-retention paths, not every possible leak.
- Disconnect and character-select traffic no longer falsely reports disabled add-ons. Sustained world traffic rearms the warning when add-ons really stop responding. Authentication policy is unchanged.
- AH Sell shows refused items with reasons and bag counts. Scrollbars and controller-follow behavior improve navigation. Refused items cannot post. Existing Buy Now and tooltip safeguards remain.
- LT/RT wiring follows stance, action-bar, controller and possess changes, with safe combat deferral and cached-index invalidation.
- Professions offers explicit gathering tracking on/off controls that use actual game state. Dots appear on the native top-screen minimap, not on our bottom map. Only one tracking tap can be pending.
- Installer set 431 updates the bundled add-ons. Close WoW fully and relaunch through Ext. No log polling, response time, indoor, driver or native-renderer changes are included. Questie and TomTom, the horizontal HUD, logout-only saves and user settings remain intact. No FPS or battery gain is claimed. Thor validation is still required.

### Retained Ext.8 native submenu input outside combat

- Outside combat, the bottom screen yields gamepad input while native Settings, AddOns, Help or the Game Menu is open. Main-menu and submenu transitions and their native confirmation popups keep ownership until all relevant windows close. Held buttons and sticks must return to rest before bottom-screen control resumes.
- Existing bottom rooms, modal state and queued guests stay intact. Ordinary mirrored map, character, chat and NPC windows are not added to the native-menu block list.
- This extension is explicitly out-of-combat only. Combat keeps the existing GameMenuFrame-only policy. Arbitrary native submenu ownership during combat is not guaranteed. No insecure combat binding changes or game-protection bypasses are added.
- Physical-device behavior still needs verification. The Ext.8 submenu policy remains unchanged.

### Retained Ext.7 auction Buy Now and tooltip fixes

- Fixes the bottom-screen item-listing Buy button that reported "The game gave this no tap cell" after Browse filled the shared action row. Listing selection uses the existing quantity row to arm only. A separate reserved action confirms the purchase.
- Confirmation rechecks the auction ID, item key, quantity, buyout price, funds, expiry, combat and window ownership. A moved or changed listing is refused. Your own auctions, listings without a buyout, and insufficient funds remain blocked. No automatic purchase or live transaction was used for testing.
- Touching or selecting an item listing now requests its rich tooltip. The tooltip keeps the actual item link, suffix and level context. Loading data retries are bounded and use current-item completion events. A different auction that reuses a row cannot display stale tooltip data. Item stats come from the game, not from guessed database values.
- Close WoW fully and relaunch through Ext to update the bundled auction bridge. Device acceptance of the physical confirmation still needs testing.

### Retained Ext.6 quest markers and selected upstream fixes

- Both bottom map callers now receive Questie available-giver and objective-area exports. The full Map screen draws available givers and uses Questie objective and finisher spots when native points are missing. Saved filters and the Home minimap's proximity rules remain unchanged.
- A transient early QuestieDB-readiness failure no longer disables exports for the whole session. Recovery uses the existing 15-second heartbeat. Invalid contracts remain rejected. Marker changes and map transitions have regression coverage. Tests verify these defects, but the complete reported Thor symptom still needs an on-device check.
- Selected bugfixes from stable upstream releases through 1.0.41 cover crate and supply-box item selection, bounded transient patch-server retries with specific errors, and Java-side frame-generation freeze mitigation. This is not a full 1.0.41 merge. See [backport provenance and limits](UPSTREAM_BUGFIX_BACKPORTS.md).
- Unchanged frame-generation pushes are skipped. Shader identity checks content as well as its path, so a replaced DLL or cache still reloads. This Java mitigation does not repair the native prebuilt lock issue. Your 30 FPS + 2× defaults, independent FPS measurements, Questie and TomTom, the horizontal HUD and driver choices remain unchanged.
- Close WoW fully and relaunch through Ext to load the bundled fixes. Do not uninstall or clear data.

### Historical Ext.5 horizontal HUD and waypoint navigation (navigation superseded by Ext.12 and Ext.13)

- Performance HUD is a shallow horizontal strip. It keeps the existing metrics, graphs, size, colors and draggable position. It wraps when the available width is insufficient. A tap no longer switches back to vertical.
- **TomTom v4.4.1-release replaced Shortest Path Forever.** It downloaded unmodified from the official WoWInterface source during setup. Questie and its shared QuestieDB remained unchanged. See [navigation details and pinned source](NAVIGATION_EXT.md).
- Focusing a quest selected its nearest eligible Questie objective. Quest updates refreshed the destination. Completion pointed at the turn-in. The same goal fed TomTom's arrow, the game's floating waypoint where supported, and a diamond on both bottom maps. No walking-path generation or dotted walking route remained.
- Missing destinations, loading and logout cleared owned markers. Repeated identical destinations did not requeue. A manual destination paused following until another explicit focus choice. `/wcnav off` and `/wcnav on` changed following. `/tomtom` opened arrow settings. The native floating marker needs a physical-device check.
- With WoW closed, installer-recorded Shortest Path moved to unique disabled storage without pruning. Its SavedVariables stayed intact. An unrecorded manual install was left alone, and the new bridge stood down while it was loaded. Old SPF opt-outs stayed on disk but could not be imported when that retired add-on was not loaded. The requested replacement started enabled.
- Ext.13 supersedes this navigation. The DS Forever compass is the current navigation, and the Ext.13 section above records the change.

### Ext.4 add-on efficiency fixes

- The 30 Hz trail buffer uses circular indexing instead of shifting up to 89 entries per sample when full. It keeps the same newest 90 samples, order, timing and stop behavior.
- Aggro tint cleans inactive frames once instead of repeating cleanup every frame. Re-enabling tint and reusing nameplate slots restores normal updates. No visible update rate is reduced. Device FPS impact remains unmeasured.
- These efficiency fixes remain included. The separate HUD collection optimization is not included.

### Retained Ext.3 fixes

- The old focus-to-planner bridge is gone. Ext.13 uses the DS Forever compass and native quest focus, as described above.
- The native WoW Game Menu yields the bottom screen's shared controller capture, direct input, sticks and secure router bindings, in and out of combat. Closing it restores the existing room and modal stack. Held inputs must return to rest before bottom-screen input resumes. Physical-device verification is still required.
- Lua settings recovery copies are prepared and flushed only on clean exit, logout or `/reload`, before the logout notice. There is no periodic, login or settings-change serialization. Reset uses the following normal reload save. Native SavedVariables remain in use. A force-kill or crash can lose unsaved changes. Android preference saves are unchanged.
- CI runs the test suite and the signed-candidate build in parallel. Publication requires both to pass. Signing and release verification remain unchanged.

- Separate app: **DS Forever Ext**, package `app.dsforever.ext`. Leave the original app installed.
- Fork-only signing key and update channel. No upstream report-worker endpoint.

### Test safely

1. Download the APK and check `SHA256SUMS`.
2. Install it beside DS Forever. Do not uninstall the original app.
3. Select a **copy** of your WoW game folder. A shared folder also shares AddOns and WTF settings.
4. Test the bundled driver first. Then open the launcher's **Menu → GPU driver** to import a driver ZIP, choose an imported driver, or choose System. Do not extract the ZIP yourself. Choose Bundled default if it fails.
   For Questie and navigation setup, close WoW fully and start it through this Ext build with internet access. Wait for setup to finish. Then check `/questie`, `/tomtom` and WoW's add-on settings. Focus a quest to start automatic guidance. Do not clear app data or uninstall to repair it.
5. Report the Thor model, driver name, reproduction steps and symptoms. Never attach login files or credentials.

Driver ZIPs need Adrenotools `meta.json` and an ARM64 shared library. Ext does not support Windows or Linux installers,
arbitrary Mesa source archives, or drivers for incompatible GPUs. An accepted ZIP is not proof of hardware
compatibility. System selection does not replace or modify Android's driver.

GitHub Actions builds and signature-checks this release. It is not yet tested on a physical Thor. An imported or system
GPU driver can crash the game. Reset to the bundled default if needed.

The named `Polestar` and `Polestar_Nav` folders, plus recorded installer-managed Polestar folders, move into
`Interface/AddOns-disabled-dsforever` without deletion. SavedVariables and other user add-ons remain. To restore Polestar,
close WoW and move the reviewed folders back into `Interface/AddOns` without overwriting existing folders. Do not use
both apps against the same game folder.

Upstream runtime components and credits are retained. Upstream documents unresolved component source and notice gaps in
`RELEASE_NOTICES.md`. This test build does not assert that those gaps are resolved. Supply your own authorised game
installation and account.
