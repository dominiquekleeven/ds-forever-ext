"""Questie -> SPF lifecycle regressions against pinned upstream code, without a game client.

Runs the production bridge, Questie eligibility/destination lookup and SPF public API,
validation, ownership, event hub and resubmission. Engine frames/coordinates, the
terrain search and rendered arrow are doubles; this is not a Thor performance test.
"""
import hashlib
import json
import os
from pathlib import Path
import unittest
import zipfile
from lupa.lua51 import LuaRuntime

ROOT = Path(__file__).resolve().parents[1]
ADDONS = ROOT / "app/src/main/assets/companion/addons"
SPF = Path(os.environ.get("SPF_ZIP", "/tmp/opencode/ds-ext-navigation/ShortestPathForever-v1.45.3-forever.zip"))
QUESTIE = Path(os.environ.get("QUESTIE_BUNDLE_ZIP", "/tmp/opencode/questie-12.12.0.zip"))


def source(archive, name):
    with zipfile.ZipFile(archive) as z:
        return z.read(name).decode("utf-8-sig")


def plain(t):
    if hasattr(t, "items"):
        return {str(k): plain(v) for k, v in t.items()}
    return t


def function(lua, code, signature):
    start = code.index(signature)
    lua.execute(code[start:code.index("\nend", start) + 4])


def rig():
    lua = LuaRuntime()
    lua.globals().encode = lambda t: json.dumps(plain(t), sort_keys=True)
    lua.execute("""
        time=0; qid=0; frames={}; timers={}; docs={}; plans=0; retargets=0; relabels=0
        function emit(e,...) for _,f in ipairs(frames) do if f.events[e] and f.handler then f.handler(f,e,...) end end end
        function drain() local t=timers;timers={};for _,fn in ipairs(t) do fn() end end
        function settle() for i=1,8 do if #timers==0 then return end;drain() end;assert(#timers==0,'timer loop') end
        function CreateFrame() local f={events={}};frames[#frames+1]=f
            function f:RegisterEvent(e) self.events[e]=true end
            function f:SetScript(_,fn) self.handler=fn end;return f end
        C_Timer={After=function(_,fn) timers[#timers+1]=fn end}
        function hooksecurefunc(t,k,fn) local old=t[k];assert(type(old)=='function')
            t[k]=function(...) local out=old(...);fn(...);return out end end
        GetTime=function() return time end;InCombatLockdown=function() return combat==true end
        canaccessvalue=function() return true end
        TN=function(fn) return fn() end; TB=TN; SlashCmdList={}
        WowCompanionDB={}; WC={encode=encode,send=function(s) docs[#docs+1]=s end,push=function() end,
            collectPos=function() end,collectMap=function() end}
        CreateVector2D=function(x,y) return {x=x,y=y,GetXY=function() return x,y end} end
        UiMapPoint={CreateFromCoordinates=function(m,x,y) return {uiMapID=m,position=CreateVector2D(x,y)} end}
        C_Map={GetUserWaypoint=function() return pin end,HasUserWaypoint=function() return pin~=nil end,
            ClearUserWaypoint=function() pin=nil;onPin=false;emit('USER_WAYPOINT_UPDATED') end,
            SetUserWaypoint=function(p) pin=p;emit('USER_WAYPOINT_UPDATED') end,
            GetWorldPosFromMapPos=function(m,p) return m,CreateVector2D(p.x*100,p.y*100) end,
            GetMapPosFromWorldPos=function(m,p) return m,CreateVector2D(p.x/100,p.y/100) end}
        C_SuperTrack={GetSuperTrackedQuestID=function() return qid end,
            SetSuperTrackedQuestID=function(id) qid=id;onPin=false;emit('SUPER_TRACKING_CHANGED') end,
            ClearAllSuperTracked=function() qid=0;onPin=false;emit('SUPER_TRACKING_CHANGED') end,
            IsSuperTrackingUserWaypoint=function() return onPin end,
            SetSuperTrackedUserWaypoint=function(on) onPin=on;qid=0;emit('SUPER_TRACKING_CHANGED') end}
        quests={}; inLog=function(id) return quests[id]~=nil end
        superTracked=function() return WC.focusNav and WC.focusNav.point and WC.focusNav.qid or (qid>0 and qid or nil) end
        modules={};QuestieLoader={CreateModule=function(_,name) modules[name]={};return modules[name] end,
            ImportModule=function(_,name) return modules[name] end}
        modules.TrackerData={RefreshQuest=function(id) return quests[id] end}
        modules.DistanceUtils={}; modules.ZoneDB={GetUiMapIdByAreaId=function(_,zone) return zone end}
        function quest(id)
            local a={Index=1,Needed=3,Collected=0,spawnList={{id,25}}}
            local b={Index=2,Needed=1,Collected=0,spawnList={{id+10,75}}}
            a.enrichment=a;b.enrichment=b
            local q={Id=id,Objectives={a,b},SpecialObjectives={},Finisher={NPC={1}},
                IsComplete=function(self) return self.failed and -1 or self.done and 1 or 0 end}
            q.enrichment=q;quests[id]=q;return q
        end
        quest(42);quest(43)
        core={SafeCallFor=function() return {SafeCall=function(_,_,fn,...) return fn(...) end} end}
        host={ForeverCoreCopy={Define=function(_,fn) fn('ForeverCore',core) end}}
        ns={db={journey=true,arrivalDistance=15},charDB={},L={},Planner={},core={SafeCall=function(_,fn) return fn() end}}
        function ns.WorldPoint(m,x,y) return {map=m,x=x*100,y=y*100} end
        function ns.JourneyPosition() return 0,0,nil,99 end
        function ns.JourneyGoal() return goal end
        function ns.HasJourney() return goal~=nil end
        function ns.IsJourneyGuided() return active==true end
        function ns.ToggleJourneyGuide() active=not active;ns.GuideChanged() end
        function ns.ItineraryChanged() end
        function ns.StopKind(k) return k end
        function ns.RefreshTracker() relabels=relabels+1 end
        function ns.StartJourney(p) goal=p;active=true;plans=plans+1;ns.JourneyChanged(p);return true end
        function ns.ClearJourney() goal=nil;active=false;ns.JourneyChanged(nil);ns.GuideChanged() end
        function ns.RetargetJourney(p) goal=p;retargets=retargets+1;ns.JourneyChanged(p);return true end
        function ns.JourneyGuidance(project)
            if guidanceLoading then return nil,'loading' end
            if not goal or not active then return nil,'none' end
            local points={};for _,p in ipairs(guidePoints or {goal}) do points[#points+1]=project(p) end
            return {owner=ns.JourneyOwner(),point=project(guidePoint or goal),waypoints=points,index=guideIndex or 1,leg=guideLeg or 1}
        end
        function ns.JourneyStatus() return searchPending==true,1,walkFailure,searchPending==true,nil,false end
        function ns.JourneyPlan() return walkPlan,1 end
    """)
    lua.execute("WowCompanion=WC")
    safety = (ADDONS / "WowCompanion/Safety.lua").read_text()
    lua.execute(safety[:safety.index("-- ---------------------------------------------------------------- self-test")])
    lua.execute(source(SPF, "ShortestPathForever/Libs/ForeverCore/Core/APIKit.lua"), "ForeverCore", lua.globals().host)
    lua.execute("ForeverCore={APIKit=core.APIKit}")
    for name in ("APIInput", "APIStops", "API"):
        lua.execute(source(SPF, f"ShortestPathForever/Core/{name}.lua"), "ShortestPathForever", lua.globals().ns)
    itinerary = source(SPF, "ShortestPathForever/Journey/Itinerary.lua")
    parts = []
    for sig in ("local function SameStop(", "local function SameEntry(", "local function SameList(", "local function CopyWords(", "function ns.ResubmitRoute("):
        start = itinerary.index(sig)
        parts.append(itinerary[start:itinerary.index("\nend", start) + 4])
    lua.execute("local ns=...\n" + "\n".join(parts), lua.globals().ns)
    lua.execute(source(QUESTIE, "Questie/Modules/Tracker/TrackerMapEligibility.lua"))
    distance = source(QUESTIE, "Questie/Modules/Libs/DistanceUtils.lua")
    lua.execute("DistanceUtils=modules.DistanceUtils")
    function(lua, distance, "function DistanceUtils.GetNearestSpawnForQuest(")
    lua.execute("""
        DistanceUtils.GetNearestObjective=function(list) if not list or not list[1] then return end
            return list[1],99,'Objective '..list[1][1],list[1][1] end
        DistanceUtils.GetNearestFinisherOrStarter=function() return finisher or {90,90},turninMap or 99,'Turn in' end
    """)
    code = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
    lua.execute(code[code.index("-- FOCUSED_WAYPOINT_BEGIN"):code.index("-- FOCUSED_WAYPOINT_END")])
    code = (ADDONS / "WowCompanion/Map.lua").read_text()
    lua.execute(code[code.index("-- DESTINATION_BEGIN"):code.index("-- DESTINATION_END")])
    lua.execute("N=WC.focusNav;API=ShortestPathForever.API;emit('PLAYER_LOGIN');settle()")
    return lua


@unittest.skipUnless(SPF.is_file() and QUESTIE.is_file(), "provide pinned official archive inputs")
class NavigationTest(unittest.TestCase):
    def test_official_archives_and_public_api_contract(self):
        self.assertEqual(20019152, SPF.stat().st_size)
        self.assertEqual("09a54bb8ed17d4cff74211321202b4c66de180a7e9e53f5713a7ec52ff993ef9", hashlib.sha256(SPF.read_bytes()).hexdigest())
        self.assertEqual("116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f", hashlib.sha256(QUESTIE.read_bytes()).hexdigest())
        toc = source(SPF, "ShortestPathForever/ShortestPathForever.toc")
        self.assertIn("## Interface: 16001", toc)
        self.assertIn("## Version: 1.45.3", toc)
        self.assertIn("GPL-3.0-or-later", toc)

    def test_objective_counts_next_objective_and_turnin_are_distinct_phases(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle();assert(goal.x==42 and goal.hold and goal.questID==42)
            quests[42].Objectives[1].Collected=1;emit('QUEST_LOG_UPDATE');settle()
            assert(plans==1 and retargets==0,'partial counts do not restart the route')
            quests[42].Objectives[1].Collected=3;emit('QUEST_WATCH_UPDATE');settle()
            assert(goal.x==52 and retargets==1 and not goal.handins)
            quests[42].done=true;emit('QUEST_LOG_UPDATE');settle()
            assert(N.point.phase=='turnin' and goal.x==90 and goal.handins[1]==42 and goal.hold)
            before=retargets;emit('QUEST_LOG_UPDATE');settle();assert(retargets==before)
            emit('QUEST_TURNED_IN',42);settle();assert(not goal and not N.point and not N.qid)
            qid=43;emit('SUPER_TRACKING_CHANGED');settle();assert(not goal,'do not auto-select an unrelated quest after hand-in')
        """)

    def test_talk_and_special_objectives_and_same_location_turnin(self):
        lua = rig()
        lua.execute("""
            local q=quests[42];q.Objectives[1].Needed=1
            q.Objectives[1].Type='talk';q.Objectives[2].spawnList={{42,25}}
            q.SpecialObjectives[1]={Index=3,Needed=1,Collected=0,spawnList={{42,25}}}
            N.choose(42);settle();local phase=N.point.phase
            q.Objectives[1].Collected=1;emit('QUEST_LOG_UPDATE');settle()
            assert(N.point.phase~=phase and N.point.phase:find('special:3') and goal.hold)
            q.Objectives[2].Collected=1;emit('UNIT_QUEST_LOG_CHANGED','player');settle()
            assert(N.point.phase:find('special:3') and not N.point.phase:find('objective:'), 'only the special objective remains')
            finisher={42,25};q.done=true;emit('QUEST_WATCH_UPDATE');settle()
            assert(N.point.phase=='turnin' and goal.handins[1]==42)
            assert(plans==1 and retargets==0,'same-location phase changes update words without re-searching terrain')
        """)

    def test_live_action_completion_and_in_place_objective_identity_change(self):
        lua = rig()
        lua.execute("""
            local q=quests[42];q.Objectives[1].Type='talk';q.Objectives[1].Id=111
            q.Objectives[1].Needed=1;q.Objectives[1].Collected=1;q.Objectives[1].Completed=false
            N.choose(42);settle();assert(goal.x==42, '1/1 does not complete an unfinished action')
            local before=N.point.phase
            q.Objectives[1].Id=222;q.Objectives[1].spawnList={{40,20}}
            emit('QUEST_LOG_UPDATE');settle();assert(N.point.phase~=before and goal.x==40)
            q.Objectives[1].Completed=true;emit('QUEST_LOG_UPDATE');settle();assert(goal.x==52)
        """)

    def test_ready_flag_and_failed_quest_use_questies_rules(self):
        lua = rig()
        lua.execute("""
            quests[42].isComplete=true;N.choose(42);assert(N.point.phase=='turnin')
            quests[43].failed=true;quests[43].isComplete=true;N.choose(43)
            assert(not N.point or N.point.phase~='turnin','failed is not ready to hand in')
        """)

    def test_missing_location_clears_old_goal_and_recovers_on_existing_heartbeat(self):
        lua = rig()
        lua.execute("""
            N.choose(42);quests[42].Objectives[1].Collected=3;quests[42].Objectives[2].Collected=1
            emit('QUEST_LOG_UPDATE');settle();assert(not N.point and not goal)
            quests[42].done=true;N.refresh();settle();assert(goal.x==90)
            quests[44]=nil;N.choose(44);assert(not goal)
            quest(44);N.refresh();settle();assert(goal.x==44)
        """)
        lua.execute("hooksecurefunc=function(_,_,fn) snapshotHook=fn end;WC.snapshot=function() end;emitQuests=function() end;pinsBeat=function() end;areasBeat=function() end")
        code = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
        a = code.index("local RIDE = { heartbeat")
        lua.execute(code[a:code.index("-- ---------------------------------------------------------------- commands", a)])
        lua.execute("N.choose(45);quest(45);snapshotHook('heartbeat');settle();assert(goal.x==45)")

    def test_manual_spf_route_and_pause_are_not_stolen_by_progress(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle()
            assert(API.NavigateRoute('Manual',{{map=12,x=.1,y=.2,title='Manual'}}));settle()
            assert(N.paused and not N.point and API.CurrentStop('Manual')==1)
            quests[42].done=true;emit('QUEST_LOG_UPDATE');settle();assert(goal.x==10 and goal.map==12)
            N.choose(42);settle();assert(goal.x==90 and API.CurrentStop(N.owner)==1)
            API.Pause(N.owner);settle();assert(N.paused and not N.point)
        """)

    def test_native_marker_updates_are_not_manual_but_new_native_pin_is(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle()
            guidePoint={map=99,x=30,y=20}
            C_Map.SetUserWaypoint(UiMapPoint.CreateFromCoordinates(99,.3,.2));settle()
            assert(not N.paused and N.point,'SPF owns the current travel bend')
            C_Map.ClearUserWaypoint();settle();assert(N.point,'arrival clears a marker without ending quest tracking')
            C_Map.SetUserWaypoint(UiMapPoint.CreateFromCoordinates(12,.2,.3));settle()
            assert(N.paused and not N.point and pin.uiMapID==12)
            emit('QUEST_LOG_UPDATE');settle();assert(pin.uiMapID==12 and not goal)
        """)

    def test_optional_manual_tomtom_arrow_pauses_without_a_second_planner(self):
        lua = rig()
        lua.execute("""
            TomTom={RegisterCallback=function(_,event,fn) assert(event=='ArrowTargetChanged');manualArrow=fn end}
            emit('PLAYER_ENTERING_WORLD');settle();N.choose(42);settle()
            manualArrow('ArrowTargetChanged',nil);assert(N.point, 'clearing a manual arrow is not a new target')
            manualArrow('ArrowTargetChanged',{});settle();assert(N.paused and not N.point and not goal)
            quests[42].done=true;emit('QUEST_LOG_UPDATE');settle();assert(not goal)
            N.choose(42);settle();assert(goal.x==90)
        """)

    def test_manual_pin_during_first_search_is_checked_when_guidance_becomes_ready(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle();guidanceLoading=true
            C_Map.SetUserWaypoint(UiMapPoint.CreateFromCoordinates(12,.2,.3));settle()
            assert(N.nativePending and N.point)
            guidanceLoading=false;ns.GuideGuidanceChanged();settle()
            assert(N.paused and not N.point and not goal and pin.uiMapID==12)
        """)

    def test_loading_restored_pin_is_not_a_manual_takeover_but_a_new_pin_is(self):
        lua = rig()
        lua.execute("""
            pin=UiMapPoint.CreateFromCoordinates(12,.1,.2)
            N.choose(42);settle();emit('LOADING_SCREEN_ENABLED');settle()
            emit('LOADING_SCREEN_DISABLED');settle();assert(N.point and not N.paused)
            emit('LOADING_SCREEN_ENABLED');settle();pin=UiMapPoint.CreateFromCoordinates(12,.2,.3)
            emit('LOADING_SCREEN_DISABLED');settle();assert(N.paused and not N.point and pin.position.x==.2)
        """)

    def test_loading_combat_optout_and_removal(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle();emit('LOADING_SCREEN_ENABLED');settle();assert(not N.point and not goal)
            emit('LOADING_SCREEN_DISABLED');settle();assert(N.point and N.qid==42)
            combat=true;quests[42].done=true;emit('QUEST_LOG_UPDATE');settle()
            assert(not N.point and not goal,'do not keep a stale objective while combat blocks submission')
            combat=false;emit('PLAYER_REGEN_ENABLED');settle();assert(goal.x==90)
            SlashCmdList.WCNAV('off');settle();assert(not goal and WowCompanionDB.focusNavigation==false)
            emit('PLAYER_ENTERING_WORLD');settle();N.choose(43);assert(not goal)
            SlashCmdList.WCNAV('on');settle();N.choose(43);settle();assert(goal.x==43)
            emit('QUEST_REMOVED',43);settle();assert(not N.point and not goal)
        """)

    def test_actual_focus_commands_are_explicit_and_idempotent(self):
        lua = rig()
        lua.execute("OPS={};CALL=function(fn) return fn() end;result=function() end;ack=function() end")
        code = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
        start = code.index("function OPS.track(id)")
        lua.execute("local function focusNavigation(id) WC.focusNav.choose(id) end\n" + code[start:code.index("\nend", start) + 4])
        lua.execute("""
            OPS.track(42);settle();before=plans;OPS.track(42);settle();assert(plans==before)
            API.NavigateRoute('Manual',{{map=12,x=.1,y=.2}});settle()
            assert(C_SuperTrack.GetSuperTrackedQuestID()==42)
            OPS.track(42);settle();assert(not N.paused and goal.x==42 and API.CurrentStop(N.owner)==1)
        """)

    def test_native_focus_change_same_quest_refocus_and_unfocus(self):
        lua = rig()
        lua.execute("""
            C_SuperTrack.SetSuperTrackedQuestID(42);settle();assert(N.qid==42 and goal.x==42)
            C_SuperTrack.SetSuperTrackedQuestID(43);settle();assert(N.qid==43 and goal.x==43)
            API.NavigateRoute('Manual',{{map=12,x=.1,y=.2}});settle();assert(N.paused)
            C_SuperTrack.SetSuperTrackedQuestID(43);settle();assert(not N.paused and N.qid==43 and goal.x==43)
            C_SuperTrack.SetSuperTrackedQuestID(0);settle();assert(not N.point and not goal and not N.qid)
            qid=42;emit('SUPER_TRACKING_CHANGED');settle();assert(not goal,'automatic engine focus does not undo explicit unfocus')
            C_SuperTrack.SetSuperTrackedQuestID(42);settle();C_SuperTrack.ClearAllSuperTracked();settle()
            assert(not N.point and not goal)
        """)

    def test_external_unwatch_stops_only_the_focused_quest(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle();emit('QUEST_WATCH_LIST_CHANGED',43,false);settle();assert(N.point)
            emit('QUEST_WATCH_LIST_CHANGED',42,false);settle();assert(not N.point and not goal and not N.qid)
            emit('QUEST_WATCH_LIST_CHANGED',42,true);settle();assert(not goal,'tracking alone is not a navigation choice')
        """)

    def test_spf_restoring_native_focus_during_manual_replacement_does_not_start_a_loop(self):
        lua = rig()
        lua.execute("""
            C_SuperTrack.SetSuperTrackedQuestID(42);settle()
            local start=ns.StartJourney
            ns.StartJourney=function(p) C_SuperTrack.SetSuperTrackedQuestID(42);return start(p) end
            API.NavigateRoute('Manual',{{map=12,x=.1,y=.2}});settle()
            assert(N.paused and not N.point and goal.map==12 and API.CurrentStop('Manual')==1)
            C_SuperTrack.SetSuperTrackedQuestID(43);settle()
            assert(not N.paused and N.qid==43 and goal.map==99 and API.CurrentStop(N.owner)==1)
            emit('SUPER_TRACKING_CHANGED');settle();assert(N.qid==43, 'a deferred old tracking value is not a new user focus')
        """)

    def test_unverified_objective_locations_are_not_used_as_a_fallback(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle()
            quests[42].Objectives[1].Collected=3
            quests[42].Objectives[2].enrichment=nil
            emit('QUEST_LOG_UPDATE');settle()
            assert(not N.point and not goal, 'an unmatched display row cannot reuse an old Questie spawn')
        """)

    def test_abandon_confirmation_and_unwatch_use_the_actual_commands(self):
        lua = rig()
        lua.execute("""
            OPS={};SN=TN;S=TN;TS=TN;quiet=false;CALL=function(fn) fn();return true end
            ack=function(op,id,ok,why) lastAck={op=op,id=id,ok=ok,why=why} end;result=ack
            C_QuestLog={CanAbandonQuest=function() return true end,SetSelectedQuest=function(id) selected=id end,
                SetAbandonQuest=function() abandon=selected end,GetAbandonQuest=function() return wrongSlot and 999 or abandon end,
                GetTitleForQuestID=function(id) return 'Quest '..id end,
                AbandonQuest=function() quests[abandon]=nil;emit('QUEST_REMOVED',abandon) end,
                RemoveQuestWatch=function(id) emit('QUEST_WATCH_LIST_CHANGED',id,false) end,
                GetQuestWatchType=function() return nil end}
        """)
        code = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
        function(lua, code, "function OPS.unwatch(")
        function(lua, code, "function OPS.abandon(")
        start = code.index("local ARM_SECONDS =")
        end = code.index("-- ---------------------------------------------------------------- the tap pad rows", start)
        lua.execute(code[start:end])
        lua.execute("""
            N.choose(42);settle();OPS.unwatch(43);settle();assert(N.point)
            OPS.unwatch(42);settle();assert(not N.point and not goal)
            N.choose(42);settle();OPS.arm(43);OPS.confirm();settle();assert(N.point and not quests[43])
            OPS.arm(42);assert(lastAck.op=='arm' and lastAck.ok and quests[42] and N.point)
            OPS.confirm();settle();assert(not quests[42] and not N.point and not goal and lastAck.ok)
            quest(44);N.choose(44);settle();OPS.arm(44);time=time+11;OPS.confirm();settle()
            assert(quests[44] and N.point and not lastAck.ok,'expired confirmation must not abandon')
            wrongSlot=true;OPS.arm(44);OPS.confirm();settle()
            assert(quests[44] and N.point and not lastAck.ok,'a different abandon slot must never drop a quest')
        """)

    def test_backend_not_ready_or_disabled_is_not_success_and_never_rewrites_spf_settings(self):
        lua = rig()
        lua.execute("""
            ns.db.journey=false;N.choose(42);settle();assert(not N.point)
            assert(ns.db.journey==false,'respect SPF opt-out')
            ns.db.journey=true;N.choose(42);settle();assert(N.point)
            saved=ShortestPathForever;N.choose(nil);ShortestPathForever=nil;N.choose(43)
            assert(not N.point and N.status=='Shortest Path Forever not ready');ShortestPathForever=saved
            N.refresh();settle();assert(N.point)
        """)

    def test_goal_uses_its_own_map_and_export_clears_at_removal(self):
        lua = rig()
        lua.execute("N.choose(42);quests[42].done=true;turninMap=100;emit('QUEST_LOG_UPDATE');settle();assert(goal.map==100 and N.point.map==100)")
        self.assertEqual(100, json.loads(lua.globals().docs[len(lua.globals().docs)])["c"])
        lua.execute("emit('QUEST_REMOVED',42);settle()")
        self.assertFalse(json.loads(lua.globals().docs[len(lua.globals().docs)])["on"])

    def test_changed_lua_compiles_on_both_engines(self):
        from lupa.lua54 import LuaRuntime as Lua54
        for engine in (LuaRuntime, Lua54):
            lua = engine()
            for name in ("WowCompanionQuests/Quests.lua", "WowCompanion/Map.lua"):
                lua.compile((ADDONS / name).read_text())


if __name__ == "__main__":
    unittest.main()
