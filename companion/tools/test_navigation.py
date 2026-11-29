"""Native quest focus and the existing DS Forever compass, without a game client."""
from pathlib import Path
import unittest
from lupa.lua51 import LuaRuntime

ROOT = Path(__file__).resolve().parents[1]
ADDONS = ROOT / "app/src/main/assets/companion/addons"


def function(lua, code, signature):
    start = code.index(signature)
    lua.execute(code[start:code.index("\nend", start) + 4])


def rig():
    lua = LuaRuntime()
    lua.execute("""
        time=0; qid=0; timers={}; quests={[42]=true,[43]=true,[44]=true}; watched={}
        WC={}; OPS={}; WowCompanionDB={focusNavigation=false,compass=false}
        function settle() local t=timers;timers={};for _,fn in ipairs(t) do fn() end end
        GetTime=function() return time end
        TN=function(fn) return fn() end;SN=TN;S=TN;TS=TN;TB=TN
        CALL=function(fn) local ok=pcall(fn);return ok end
        ack=function(op,id,ok,why) lastAck={op=op,id=id,ok=ok,why=why} end;result=ack
        C_Timer={After=function(_,fn) timers[#timers+1]=fn end}
        C_SuperTrack={GetSuperTrackedQuestID=function() return qid end,
            SetSuperTrackedQuestID=function(id) if not refuseFocus then qid=id end;onPin=false end,
            ClearAllSuperTracked=function() qid=0;onPin=false end,
            IsSuperTrackingUserWaypoint=function() return onPin==true end}
        C_QuestLog={GetLogIndexForQuestID=function(id) return quests[id] and id end,
            AddQuestWatch=function(id) watched[id]=true end,
            RemoveQuestWatch=function(id) watched[id]=nil end,
            GetQuestWatchType=function(id) return watched[id] and 1 end,
            CanAbandonQuest=function() return true end,
            SetSelectedQuest=function(id) selected=id end,
            SetAbandonQuest=function() abandon=selected end,
            GetAbandonQuest=function() return wrongSlot and 999 or abandon end,
            GetTitleForQuestID=function(id) return 'Quest '..id end,
            AbandonQuest=function() if not serverRefuses then quests[abandon]=nil;if qid==abandon then qid=0 end end end,
            GetNextWaypointForMap=function(id) if mapGoal then return mapGoal.x,mapGoal.y end end,
            GetQuestsOnMap=function() return mapQuests or {} end,
            GetNextWaypoint=function(id) if nextGoal then return nextGoal.map,nextGoal.x,nextGoal.y end end}
        C_Map={GetUserWaypoint=function() return pin end}
        UnitIsDeadOrGhost=function() return false end
        C={world=function(m,x,y) return {cont=m,x=x,y=y} end,
            xy=function(p) return p.x,p.y end}
        num=function(n) return type(n)=='number' and n or nil end
    """)
    code = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
    for sig in ("local function superTracked(", "local function inLog("):
        start = code.index(sig)
        name = sig.split("function ")[1].split("(")[0]
        lua.execute(code[start:code.index("\nend", start) + 4] + f"\n{name}_test={name}")
        lua.globals()[name] = lua.globals()[name + "_test"]
    for op in ("track", "untrack", "unfocus", "watch", "unwatch", "abandon"):
        function(lua, code, f"function OPS.{op}(")
    start = code.index("local ARM_SECONDS =")
    lua.execute(code[start:code.index("-- ---------------------------------------------------------------- the tap pad rows", start)])
    trail = (ADDONS / "WowCompanion/Trail.lua").read_text()
    start = trail.index("    function C.targets(")
    lua.execute(trail[start:trail.index("\n    end", start) + 8])
    return lua


class NavigationTest(unittest.TestCase):
    def test_native_focus_unfocus_and_stale_choice(self):
        lua = rig()
        lua.execute("""
            WC.routeWp={active=true,clear=function() WC.routeWp.active=false end}
            OPS.track(42);assert(qid==42 and lastAck.ok and not WC.routeWp.active)
            OPS.track(43);assert(qid==43 and lastAck.ok)
            OPS.unfocus(42);assert(qid==43 and not lastAck.ok)
            OPS.unfocus(43);assert(qid==0 and lastAck.ok)
            OPS.track(42);OPS.untrack();assert(qid==0 and lastAck.ok)
            OPS.track(999);assert(qid==0 and not lastAck.ok)
            refuseFocus=true;OPS.track(42);assert(not lastAck.ok)
            assert(WowCompanionDB.focusNavigation==false and WowCompanionDB.compass==false)
        """)

    def test_unwatch_drops_only_matching_focus(self):
        lua = rig()
        lua.execute("""
            OPS.watch(42);OPS.watch(43);OPS.track(42)
            OPS.unwatch(43);assert(qid==42 and lastAck.ok)
            OPS.unwatch(42);assert(qid==0 and lastAck.ok)
        """)

    def test_abandon_two_steps_expiry_exact_slot_and_server_confirmation(self):
        lua = rig()
        lua.execute("""
            OPS.track(42);OPS.arm(43);assert(quests[43] and qid==42)
            OPS.confirm();settle();assert(not quests[43] and qid==42 and lastAck.ok)
            OPS.arm(42);time=11;OPS.confirm();assert(quests[42] and not lastAck.ok)
            wrongSlot=true;OPS.arm(42);OPS.confirm();assert(quests[42] and not lastAck.ok)
            wrongSlot=false;serverRefuses=true;OPS.arm(42);OPS.confirm();settle()
            assert(quests[42] and qid==42 and not lastAck.ok)
            serverRefuses=false;OPS.arm(42);OPS.confirm();settle()
            assert(not quests[42] and qid==0 and lastAck.ok)
        """)

    def test_compass_uses_native_current_map_poi_then_next_waypoint(self):
        lua = rig()
        lua.execute("""
            OPS.track(42);mapGoal={x=.2,y=.3}
            t=C.targets({map=99,cont=99});assert(t.quest.x==.2 and C.qid==42 and C.qsrc=='wpmap')
            mapGoal=nil;mapQuests={{questID=43,x=.9,y=.9},{questID=42,x=.4,y=.5}}
            t=C.targets({map=99,cont=99});assert(t.quest.x==.4 and C.qsrc=='onmap')
            mapQuests={};nextGoal={map=99,x=.6,y=.7}
            t=C.targets({map=99,cont=99});assert(t.quest.x==.6 and C.qsrc=='wp')
            nextGoal.map=98;t=C.targets({map=99,cont=99});assert(not t.quest)
            nextGoal=nil;t=C.targets({map=99,cont=99});assert(not t.quest)
        """)

    def test_compass_keeps_manual_pin_and_clears_quest_on_unfocus(self):
        lua = rig()
        lua.execute("""
            OPS.track(42);mapGoal={x=.2,y=.3};pin={uiMapID=99,position={x=.8,y=.9}}
            onPin=true;t=C.targets({map=99,cont=99});assert(t.pin.x==.8 and not t.quest)
            onPin=false;t=C.targets({map=99,cont=99});assert(t.pin and t.quest)
            OPS.unfocus(42);t=C.targets({map=99,cont=99});assert(t.pin and not t.quest)
            assert(pin.position.x==.8 and WC.focusNav==nil and WC.pnav==nil)
        """)

    def test_changed_lua_compiles_on_both_engines(self):
        from lupa.lua54 import LuaRuntime as Lua54
        for engine in (LuaRuntime, Lua54):
            lua = engine()
            for name in ("WowCompanionQuests/Quests.lua", "WowCompanion/Map.lua", "WowCompanion/Trail.lua"):
                lua.compile((ADDONS / name).read_text())


if __name__ == "__main__":
    unittest.main()
