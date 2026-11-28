# Questie + Shortest Path Forever navigation

## Pinned inputs

| Component | Version | Archive | SHA-256 |
| --- | --- | --- | --- |
| Questie | 12.12.0 | `Questie-v12.12.0+v1.1.4.zip` | `116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f` |
| Shortest Path Forever | 1.45.3 | `ShortestPathForever-v1.45.3-forever.zip` | `09a54bb8ed17d4cff74211321202b4c66de180a7e9e53f5713a7ec52ff993ef9` |

SPF's official archive is 20,019,152 bytes. Its TOC declares Interface 16001 and GPL-3.0-or-later. Its embedded ForeverCore, notices and data stay unmodified. The launcher downloads it separately; the APK does not bundle the archive. QuestieDB keeps its independent installer and contract checks. This is a tested pin, not a claim that it is the latest upstream version.

## Responsibilities

- **Questie** supplies the live quest snapshot and verified objective/finisher locations. The bridge uses `TrackerMapEligibility.RefreshAndGetCapabilities` and `DistanceUtils.GetNearestSpawnForQuest`. It supplies the latter only verified unfinished rows, without changing Questie's objects. Native completion flags take precedence over counters: an action can still be unfinished at 1/1.
- **The companion** chooses one focused quest and submits an owner-scoped held stop through SPF's public `API.NavigateRoute`. It does not implement its own pathfinder or generate straight-line walking routes.
- **SPF** calculates walking and transport routes and owns its native route, arrow, tracker and waypoint. Its search budgets and saved settings are not overwritten. There is no additional companion “fast mode.”

Both bottom maps receive the final destination and SPF's measured walking geometry through `destination/dst2`. The current leg must be a settled, measured walk, without a failed or preview plan. A contiguous window of at most 256 original points is exported from the current bend onward; no stride sampling or invented player/goal connectors cut across its bends. Transport legs and pending/unavailable searches keep the goal but clear the walking line. SPF's native arrow and maps still show its full travel guidance.

The shared bottom-map decoder validates the version, numeric coordinates, continent, point count and freshness before drawing. Cross-continent travel can show its current walk without putting the final goal on the wrong continent. Both bottom surfaces use their existing world projection and clipping. Missing/invalid/expired messages and focus clear remove stale geometry. Legacy `dst1` goal-only messages remain accepted; retired `sr1` packets remain rejected. The separate large-map selection fix centers Questie's numbered marker in the visible map area beside the quest list.

## Quest lifecycle

1. A in the right map quest list sends an explicit focus action, including when the game already reports that quest focused. Quest-menu focus uses the same Lua command. Explicit Home/minimap focus also resends the focused quest; automated default-focus requests remain idempotent. Secure post-hooks observe native/Questie focus setters, including repeated focus and focus clear, without treating SPF's delayed tracking restoration as a new choice.
2. Questie's refreshed data chooses a verified unfinished kill, collect, action/talk or special objective. Each goal uses its destination's UiMap ID.
3. The phase key records the pending objective identities, type and required count, not each partial progress count. A changed objective identity or completed step updates the goal, including when the next step shares coordinates.
4. When Questie reports the quest ready, the goal changes to its finisher and carries `handins`. The stop remains held while the player interacts; arrival alone does not finish the quest.
5. `QUEST_TURNED_IN` or `QUEST_REMOVED` clears the bridge-owned route immediately. It does not choose an unrelated next quest. A new explicit focus starts the next quest.
6. Untracking the focused quest or explicitly removing focus clears its route and both bottom-map lines. Untracking/abandoning another quest leaves the chosen route alone. The existing two-step abandon confirmation, expiry, exact abandon-slot check and server-confirmed removal remain in force.

Quest events coalesce for 0.25 seconds. An unchanged phase and destination do not resubmit the route. SPF's own public resubmission retains the route for same-location word/hand-in changes instead of rebuilding terrain paths. A missing location clears the old owned goal. The existing heartbeat can retry delayed Questie/SPF initialization; no new polling ticker scans QuestieDB.

Questie data limits still apply. A failed quest, an unverified objective or a missing spawn does not justify inventing a destination. The bridge cannot infer arbitrary server-side quest scripts or live NPC movement absent from the data.

## Ownership and recovery

- The bridge cancels only `DS Forever focus` routes. A manual SPF route/pause, a manual native waypoint or an optional real TomTom arrow pauses quest following. Progress cannot take it back; explicitly focus the quest again.
- SPF's native marker updates and arrival-marker clearing are not manual takeovers. Loading screens release the owned route and retain the selected quest. Resume can reclaim an unchanged pin restored by SPF, but not a newly chosen manual goal.
- If combat blocks submission of a changed phase, the old goal is cleared and the new phase waits for combat to end. SPF retains control of its own combat/path-search policies.
- `/wcnav off` and `/wcnav on` control the bridge through `WowCompanionDB.focusNavigation`. SPF's own disabled-journey choice is respected. There are no broad SavedVariables rewrites.
- The one-time installer migration enables SPF. A previously installer-managed default TomTom moves through the normal protected add-on backup transaction, with WoW closed; its SavedVariables remain. Unrecorded manual folders and old disabled SPF copies are not deleted. Later explicit add-on choices persist. TomTom remains optional, not a dependency of quest routing.
- Every startup checks SPF's pinned Forever TOC, load list and required embedded API files before reporting it ready. Questie/QuestieDB/SPF are enabled only when wanted, using the existing backed-up AddOns.txt updater.

## Validation and release gates

`companion/tools/test_navigation.py` runs the production bridge with actual pinned Questie eligibility/nearest-spawn code and SPF's public API, validation, ownership hub and same-owner resubmission. Tests cover partial counts, next objectives, action/talk 1/1, special objectives, same-coordinate phases, turn-ins, unwatch/unfocus, guarded abandon, deferred native focus, removals, missing locations, manual takeover, loading, combat, opt-outs and map IDs. The bottom-route suite uses the real bundled Lua JSON encoder and validates a shared fixture against the Kotlin decoder. Native-pixel Android tests cover measured bends and both bottom surfaces. Engine frames and terrain search in the local harness are doubles: these checks do not establish physical-device performance.

Run it with Lua 5.1 via `lupa`, `SPF_ZIP` and `QUESTIE_BUNDLE_ZIP`. Also run `test_bottom_route.py`, `test_focus_menu.py`, `NavigationStartupTest`, `ThirdPartyAddonsTest`, settings/card tests, the large-map final-position regressions and Lua 5.1/5.4 compilation. CI downloads and hash-verifies the pinned SPF archive before these gates. The Android build and a Thor quest session remain required before device acceptance.

Protected source recovery: `/home/apc/infra/backups/ds-ext-spf-quest-phases-20261128/RECOVERY.md` and `/home/apc/infra/backups/ds-ext-spf-installer-20261128/RECOVERY.md`. Restore only reviewed hunks; preserve the pending native-AH and map fixes and all device data.
