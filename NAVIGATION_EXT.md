# Questie and the DS Forever compass

## Navigation

- Questie `12.12.0` and QuestieDB keep their own installers and contract checks. Questie archive: `Questie-v12.12.0+v1.1.4.zip`, SHA-256 `116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f`.
- Quest focus uses the game's `C_SuperTrack` API. The existing `Trail.lua` compass reads that focus. It tries these sources in order:
  1. `GetNextWaypointForMap`.
  2. A matching `GetQuestsOnMap` POI.
  3. `GetNextWaypoint`.

  It also reads manual native waypoints and corpse positions. It does not draw other-continent positions.
- The existing compass switch and native waypoint support are unchanged. Native quest tracking adds no pathfinder or transport routing. A missing native quest position produces no invented goal.
- Shortest Path Forever is no longer installed, downloaded, enabled, repaired or offered in Settings. The Lua bridge no longer uses it. Its focused-route bridge and its `destination/dst2` export are removed. The app's legacy route decoder and its painter are removed.
- TomTom stays an independent optional add-on. This build does not install it or select it as a replacement.
- TomTom 4.4.1 uses official CurseForge file `9493883`. Its bytes and SHA-256 are unchanged. The old WoWInterface CDN URL now serves 4.5.0, so it is not a version-specific source.
- Polestar 0.4.4.2 provides guide routes. Questie keeps its quest map information and tracker. Their installation choices are independent.
- Existing installs enable Polestar once after this update. New installs show the Polestar prompt. Later Off choices stay Off. Use Settings > Add-ons > Polestar to change the choice.
- Open Quests > Polestar on the bottom screen to select a guide, choose a path, or manage guide steps. In the Map room, select the Polestar row and press X to open the same menu. The controller bindings also offer Polestar menu, next step, and previous step.
- Open Polestar settings from the bottom menu for Auto quest, Auto vendor, Auto repair, and Top screen. These controls share the existing character choices. Opening the page does not enable automation. Make changes outside combat while Polestar is connected.
- Auto quest accepts and turns in guide quests. Auto vendor sells grey items and buys guide supplies. Auto repair repairs gear at a vendor. Top screen shows or hides Polestar windows. The page does not mirror advanced Polestar settings. Physical Thor controls and display remain unverified.
- Ext.15 enables Blizzard's floating in-world quest-location icon and distance at companion startup through `showInGameNavigation=1`, equivalent to `/console showInGameNavigation 1`. It runs once per login or UI reload, with no polling or additional add-on. It does not alter quest-list visibility, quest focus, manual waypoints or the separate compass switch. A valid game destination is still required.

## Quest safety

- Focus and unfocus use native quest state. A stale unfocus cannot clear a different quest.
- Unwatching another quest leaves the current focus alone. Unwatching the focused quest clears that focus after the game confirms the watch is gone.
- Abandon keeps its two-step confirmation, ten-second expiry, exact abandon-slot check and delayed server-confirmed result.
- This build does not rewrite SavedVariables, existing compass opt-outs, Questie opt-outs or optional add-on choices. The retired bridge's `focusNavigation` saved value stays intact. It no longer controls native focus or the independent compass switch.

## Installed SPF recovery

The retirement covers only an installer-recorded `shortestpath/core` install that has its exact recorded `ShortestPathForever` folder. With WoW closed, the existing rollback-capable move transaction moves the complete folder into `Interface/AddOns-disabled-dsforever`. A unique suffix prevents an overwrite of an older copy. Backup pruning does not touch this storage. SavedVariables and unrecorded manual add-ons are untouched. An invalid folder record or a linked path defers the retirement.

To recover a retired install, get user approval and close WoW. Move the reviewed unique disabled folder back into `Interface/AddOns`. Do not overwrite an existing folder. This build does not download SPF or manage its navigation.

Protected source recovery: `/home/apc/infra/backups/ds-ext13-spf-remove-20261129/RECOVERY.md`. Restore only reviewed hunks. Preserve concurrent map changes and all device data.

## Validation

`companion/tools/test_navigation.py` runs the real focus, unfocus, watch and abandon functions and the real compass target reader with game API doubles. It checks native quest POIs, next waypoints, missing locations, continent filtering, manual pins, stale focus, opt-outs and guarded abandon. It compiles the changed Lua and the existing compass with Lua 5.1 and 5.4.

`test_bottom_route.py` checks that the live SPF exporter is gone while the native collectors and waypoint support remain. `NavigationStartupTest` covers managed retirement, repeat starts, collisions, running-game deferral, manual installs, SavedVariables, unknown add-ons and invalid or linked paths. The Questie installer, settings and card, focus-menu and logout-only regression checks still apply.

Local harness checks are not a physical-device or gameplay acceptance test. Native quest positions stay limited to what the game and Questie expose. This build promises no terrain-route guidance.
