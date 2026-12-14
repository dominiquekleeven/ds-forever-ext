"""Ext addon regressions. Run with Python + lupa; no WoW install or network is needed."""
import hashlib
from pathlib import Path
import re
import unittest

from lupa import lua51


ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "companion/app/src/main/assets/companion"
ADDONS = ASSETS / "addons"


class QuestieReplacement(unittest.TestCase):
    def test_manifest_and_lua_compile(self):
        lines = (ASSETS / "manifest.txt").read_text().splitlines()
        self.assertEqual("set 533", lines[0])
        listed = dict(line.split("  ", 1)[::-1] for line in lines[1:])
        actual = {p.relative_to(ADDONS).as_posix(): hashlib.md5(p.read_bytes()).hexdigest()
                  for p in ADDONS.rglob("*") if p.is_file()}
        self.assertEqual(actual, listed)
        lua = lua51.LuaRuntime()
        compile_lua = lua.eval("function(src) local f, err = loadstring(src); return err end")
        for p in ADDONS.rglob("*.lua"):
            self.assertIsNone(compile_lua(p.read_text()), str(p))
        for p in ADDONS.rglob("*.toc"):
            self.assertIn("## Version: Set 533", p.read_text())

    def test_polestar_router_reads_its_public_api(self):
        source = (ADDONS / "WowCompanion/Map.lua").read_text()
        self.assertNotIn("if false then", source)
        self.assertNotIn("Retired in Ext", source)
        self.assertNotIn("retired Polestar integration", source)
        self.assertIn("QuestieDB", source)
        start = source.index("WC.pnav = {")
        end = source.index("function WC.pnav.say(", start)
        lua = lua51.LuaRuntime()
        lua.execute("""WC = {}
            Polestar = { Nav = { API = { Navigate = function() return true end } } }""")
        lua.execute(source[start:end])
        self.assertIsNotNone(lua.eval("WC.pnav.api()"))
        self.assertIsNotNone(lua.eval("WC.pnav.api().Navigate"))
        lua.execute("Polestar = {}")
        self.assertIsNone(lua.eval("WC.pnav.api()"))

    def test_polestar_and_questie_menu_choices_are_bindable(self):
        source = (ADDONS / "WowCompanionSpells/PadMap.lua").read_text()
        start = source.index("local COMMANDS = {")
        end = source.index("\n}", start) + 2
        lua = lua51.LuaRuntime()
        commands = lua.execute(source[start:end] + "\nreturn COMMANDS")
        keys = {row.key for row in commands.values()}
        self.assertTrue({"DSPSNEXT", "DSPSPREV", "DSPSMENU"} <= keys)
        self.assertIn("DSMAP", keys)
        self.assertIn("DSPTT", keys)

    def test_questie_settings_use_its_own_slash_handler(self):
        source = (ADDONS / "WowCompanionInteract/Interact.lua").read_text()
        start = source.index("function ACT.questieopen()")
        end = source.index("function ACT.qtopen()", start)
        lua = lua51.LuaRuntime()
        lua.execute("""ACT = {}; fight = false; opened = 0
            function InCombatLockdown() return fight end
            SlashCmdList = { ACECONSOLE_QUESTIE = function(input)
                assert(input == ''); opened = opened + 1 end }""")
        lua.execute(source[start:end])
        self.assertTrue(lua.globals().ACT.questieopen())
        self.assertEqual(1, lua.globals().opened)
        lua.globals().fight = True
        self.assertEqual((False, "combat"), lua.globals().ACT.questieopen())
        self.assertEqual(1, lua.globals().opened)
        self.assertIn('doc.questie = { open = slot("iact", "questieopen") }', source)

    def test_official_bundle_pin_is_separate_from_the_database(self):
        source = (ROOT / "companion/app/src/main/java/com/jrees/wowcompanion/ThirdPartyAddons.kt").read_text()
        self.assertIn('repo = "Questie/Questie", version = "12.12.0"', source)
        self.assertIn('"116eadd5833836d1b8ff30c9c8b5aaf724bc2de75eea362d6eee3d9962506b5f", listOf("Questie")', source)
        self.assertIn("var ALL: List<Addon> = PINNED", source)
        active = re.search(r"internal val PINNED: List<Addon> = listOf\((.*?)\)", source, re.S)[1]
        self.assertIn("QUESTIE", active)
        self.assertIn("POLESTAR", active)


if __name__ == "__main__":
    unittest.main()
