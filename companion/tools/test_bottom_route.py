"""Goal and measured SPF walk export; never a synthesized player-to-goal line."""
import json
from pathlib import Path
import unittest
from test_navigation import rig, plain


class DestinationTest(unittest.TestCase):
    def test_same_authoritative_destination_and_prompt_clear(self):
        lua = rig()
        lua.execute("WC.focusNav.choose(42)")
        d = json.loads(lua.globals().docs[len(lua.globals().docs)])
        self.assertEqual(dict(type="destination", v="dst2", on=True, c=99, x=42, y=25), d)
        self.assertNotIn("p", d)
        lua.execute("WC.focusNav.choose(95)")
        self.assertFalse(json.loads(lua.globals().docs[len(lua.globals().docs)])["on"])

    def test_real_api_guidance_exports_only_settled_measured_walking_geometry(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle()
            walkPlan={legs={{mode='walk',measured=true}}}
            guidePoints={{map=99,x=10,y=20},{map=99,x=15,y=20},{map=99,x=15,y=30}}
            time=1;WC.collectPos()
        """)
        d = json.loads(lua.globals().docs[len(lua.globals().docs)])
        self.assertEqual(99, d["pc"])
        self.assertEqual([[10, 20], [15, 20], [15, 30]], d["p"])
        fixture = Path(__file__).resolve().parents[2] / "dsforever/src/test/resources/spf-route.json"
        self.assertEqual(json.loads(fixture.read_text()), d, "the JVM decoder fixture comes from the real Lua encoder/exporter")
        for flag in ("walkPlan.preview=true", "searchPending=true", "walkFailure='unreachable'", "walkPlan.legs[1].measured=false", "walkPlan.legs[1].mode='flight'"):
            lua.execute("walkPlan.preview=false;searchPending=false;walkFailure=nil;walkPlan.legs[1].measured=true;walkPlan.legs[1].mode='walk';" + flag + ";time=time+1;WC.collectPos()")
            self.assertNotIn("p", json.loads(lua.globals().docs[len(lua.globals().docs)]), flag)

    def test_contiguous_window_correct_continent_and_immediate_focus_clear(self):
        lua = rig()
        lua.execute("""
            N.choose(42);settle();walkPlan={legs={{mode='walk',measured=true}}}
            guidePoints={};for i=1,400 do guidePoints[i]={map=98,x=i/10,y=20} end
            guideIndex=10;time=1;WC.collectPos()
        """)
        d = json.loads(lua.globals().docs[len(lua.globals().docs)])
        self.assertEqual(98, d["pc"])
        self.assertEqual(99, d["c"])
        self.assertEqual(256, len(d["p"]))
        self.assertEqual(0.9, d["p"][0][0])
        self.assertEqual(26.4, d["p"][255][0])
        self.assertLess(len(lua.globals().docs[len(lua.globals().docs)]), 12000)
        lua.execute("N.stop();settle()")
        self.assertFalse(json.loads(lua.globals().docs[len(lua.globals().docs)])["on"])

    def test_bounded_heartbeat_and_loading_clear(self):
        lua = rig()
        lua.execute("""
            WC.focusNav.choose(42);n=#docs
            for i=1,100 do WC.collectPos() end;assert(#docs==n)
            time=5;WC.collectPos();assert(#docs==n+1)
            emit('LOADING_SCREEN_ENABLED');assert(#docs==n+2)
        """)
        self.assertFalse(json.loads(lua.globals().docs[len(lua.globals().docs)])["on"])


if __name__ == "__main__":
    unittest.main()
