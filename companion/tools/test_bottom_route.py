"""The retired SPF bridge must not export routes or wrap the native map collectors."""
import unittest
from test_navigation import ADDONS


def plain(t):
    # Shared with the logout-only save harness.
    if hasattr(t, "items"):
        return {str(k): plain(v) for k, v in t.items()}
    return t


class DestinationTest(unittest.TestCase):
    def test_spf_bridge_and_destination_export_are_removed(self):
        quests = (ADDONS / "WowCompanionQuests/Quests.lua").read_text()
        maps = (ADDONS / "WowCompanion/Map.lua").read_text()
        for marker in ("ShortestPathForever", "WC.focusNav", "FOCUSED_WAYPOINT_BEGIN", "focusNavigation("):
            self.assertNotIn(marker, quests)
        for marker in ("DESTINATION_BEGIN", "WC.destination", 'v = "dst2"', "JourneyState"):
            self.assertNotIn(marker, maps)
        self.assertIn("function WC.collectPos(", maps)
        self.assertIn("function WC.collectMap(", maps)
        self.assertIn("WC.routeWp", maps)
        toc = (ADDONS / "WowCompanionQuests/WowCompanionQuests.toc").read_text()
        self.assertIn("## OptionalDeps: QuestieDB, Questie\n", toc)
        self.assertNotIn("ShortestPathForever", toc)


if __name__ == "__main__":
    unittest.main()
