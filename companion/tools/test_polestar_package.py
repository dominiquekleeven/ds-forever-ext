"""Check the pinned Polestar package and the bottom-screen settings bridge."""
import hashlib
import os
from pathlib import Path
import re
import unittest
import zipfile

from lupa import lua51

ROOT = Path(__file__).resolve().parents[2]
SOURCE = Path(os.environ["POLESTAR_SRC"])
BUNDLE = Path(os.environ["POLESTAR_BUNDLE_ZIP"])
MAP = ROOT / "companion/app/src/main/assets/companion/addons/WowCompanion/Map.lua"


class PolestarPackageTest(unittest.TestCase):
    def test_package_matches_the_registry(self):
        registry = (ROOT / "companion/app/src/main/java/com/jrees/wowcompanion/ThirdPartyAddons.kt").read_text()
        self.assertEqual(96185201, BUNDLE.stat().st_size)
        digest = hashlib.sha256(BUNDLE.read_bytes()).hexdigest()
        self.assertEqual("def673c031fddb5f36ef5943f252b413b8376e4a2375759114ad10c421aab9ec", digest)
        self.assertIn(digest, registry)
        self.assertIn("## Version: 0.4.4.2", (SOURCE / "Polestar.toc").read_text())
        with zipfile.ZipFile(BUNDLE) as archive:
            folders = {n.split('/')[0] for n in archive.namelist() if n.endswith('.toc')}
            pin = registry.split('val POLESTAR = Addon(', 1)[1].split('inUse =', 1)[0]
            pinned = set(re.findall(r'"(Polestar(?:_[A-Za-z0-9_]+)?)"', pin))
            self.assertEqual(folders, pinned)
            self.assertLessEqual(sum(n.file_size for n in archive.infolist()), BUNDLE.stat().st_size * 3 // 2 + 50000000)
            self.assertLessEqual(len(archive.infolist()), 40000)

    def test_settings_use_the_new_packages_real_get_and_set(self):
        init = (SOURCE / "Core/Init.lua").read_text()
        get = init[init.index('function ns.Get(path)'):init.index('\nend', init.index('function ns.Get(path)')) + 4]
        set_value = init[init.index('function ns.Set(path, value)'):init.index('\nend', init.index('function ns.Set(path, value)')) + 4]
        engine = (SOURCE / "Core/Engine.lua").read_text()
        qol = (SOURCE / "QoL/QoL.lua").read_text()
        for key in ('autoAccept', 'autoTurnin'):
            self.assertRegex(engine, rf'\b{key}\s*=')
        for key in ('sellJunk', 'buyGoals', 'autoRepair'):
            self.assertRegex(qol, rf'\b{key}\s*=')
        runtime = lua51.LuaRuntime()
        runtime.execute('''
            ns = { Fire = function() end }
            STORE = { settings = {} }
            function DB() return STORE end
            function keysOf(path) local out = {}; for key in path:gmatch("[^.]+") do out[#out + 1] = key end; return out end
            function lookup(node, keys) for _, key in ipairs(keys) do if type(node) ~= "table" then return nil end; node = node[key] end; return node end
            function defaultOf() return true end
            liveDepth = 0; livePaths = {}; liveOrder = {}; batched = { depth = 0 }
            Polestar = ns; WC = {}; WowCompanionDB = {}
            COMBAT = false
            function InCombatLockdown() return COMBAT end
            function UnitName() return "Test" end
            function GetRealmName() return "Realm" end
        ''')
        runtime.execute(get + '\n' + set_value)
        source = MAP.read_text()
        section = source[source.index('WC.pqol = {'):source.index('\ndo\n', source.index('WC.pqol = {'))]
        runtime.execute(section)
        runtime.execute('WC.pqol.apply()')
        self.assertEqual(0, runtime.eval('WC.pqol.now()'))
        runtime.execute('WC.pqol.choose(1)')
        self.assertTrue(runtime.eval('Polestar.Get("behavior.autoAccept")'))
        self.assertTrue(runtime.eval('Polestar.Get("behavior.autoTurnin")'))
        self.assertFalse(runtime.eval('Polestar.Get("qol.sellJunk")'))
        runtime.execute('COMBAT = true; WC.pqol.choose(7)')
        self.assertEqual(1, runtime.eval('WC.pqol.now()'))
        self.assertTrue(runtime.eval('WC.pqol.pending'))
        runtime.execute('COMBAT = false; WC.pqol.apply()')
        self.assertEqual(7, runtime.eval('WC.pqol.now()'))
        runtime.execute('WC.pqol.choose(0)')
        self.assertEqual(0, runtime.eval('WC.pqol.now()'))

    def test_navigation_and_window_names_still_exist(self):
        journey = (SOURCE / "Nav/Journey.lua").read_text()
        for name in ('Navigate', 'Cancel', 'Active'):
            self.assertIn(f'function API.{name}(', journey)
        self.assertIn('function Nav.LiveCoords(', (SOURCE / "Nav/Nav.lua").read_text())
        buttons = (SOURCE / "QoL/Buttons.lua").read_text()
        self.assertIn('PolestarTargetRow', buttons)
        self.assertIn('PolestarTargetAnchor', buttons)


if __name__ == '__main__':
    unittest.main()
