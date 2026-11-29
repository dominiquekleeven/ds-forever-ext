# Questie and the DS Forever compass

## Navigation

- Questie `12.12.0` and QuestieDB retain their independent installers and contract checks. Questie archive: `Questie-v12.12.0+v1.1.4.zip`, SHA-256 `116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f`.
- Quest focus uses the game's `C_SuperTrack` API. The existing `Trail.lua` compass reads that focus. It checks `GetNextWaypointForMap`, then matching `GetQuestsOnMap` POIs, then `GetNextWaypoint`. It also reads manual native waypoints and corpse positions. Other-continent positions are not drawn.
- The existing compass switch and native waypoint support remain unchanged. No new arrow, pathfinder, transport routing, polling loop or compass setting is added. A missing native quest position produces no invented goal.
- Shortest Path Forever is no longer installed, downloaded, enabled, repaired, offered in Settings or used by the Lua bridge. Its focused-route bridge and `destination/dst2` export are removed. The app's legacy route decoder has no producer in this add-on.
- TomTom remains an independent optional add-on. It is not installed or selected as a replacement. Polestar remains retired.

## Quest safety

- Focus/unfocus use native quest state. A stale unfocus cannot clear a different quest.
- Unwatching another quest leaves the current focus alone. Unwatching the focused quest clears that focus after the game confirms the watch is gone.
- Abandon keeps its two-step confirmation, ten-second expiry, exact abandon-slot check and delayed server-confirmed result.
- SavedVariables, existing compass opt-outs, Questie opt-outs and optional add-on choices are not rewritten. The retired bridge's `focusNavigation` saved value is left intact but no longer controls native focus or the independent compass switch.

## Installed SPF recovery

Only an installer-recorded `shortestpath/core` install with its exact recorded `ShortestPathForever` folder is retired. With WoW closed, the existing rollback-capable move transaction moves the complete folder into `Interface/AddOns-disabled-dsforever`. A unique suffix prevents overwriting an older copy. This storage is not subject to backup pruning. SavedVariables and unrecorded manual add-ons are untouched. Invalid folder records or linked paths defer retirement.

To recover a retired install, obtain user approval and close WoW. Move the reviewed unique disabled folder back into `Interface/AddOns`. Do not overwrite an existing folder. This build will not download SPF or manage its navigation.

Protected source recovery: `/home/apc/infra/backups/ds-ext13-spf-remove-20261129/RECOVERY.md`. Restore only reviewed hunks. Preserve concurrent map changes and all device data.

## Validation

`companion/tools/test_navigation.py` runs real focus/unfocus/watch/abandon functions and the real compass target reader with game API doubles. It checks native quest POIs, next waypoints, missing locations, continent filtering, manual pins, stale focus, opt-outs and guarded abandon. It compiles the changed Lua and existing compass with Lua 5.1 and 5.4.

`test_bottom_route.py` checks removal of the live SPF exporter while native collectors and waypoint support remain. `NavigationStartupTest` covers managed retirement, repeat starts, collisions, running-game deferral, manual installs, SavedVariables, unknown add-ons and invalid or linked paths. Questie installer, settings/card, focus-menu and logout-only regression checks remain applicable.

Local harness checks are not a physical-device or gameplay acceptance test. Native quest positions remain limited to what the game and Questie expose. No terrain-route guidance is promised.
