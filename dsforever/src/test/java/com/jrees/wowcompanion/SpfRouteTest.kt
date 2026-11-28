package com.jrees.wowcompanion

import org.json.JSONObject
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test

class SpfRouteTest {
    private fun doc() = JSONObject().put("type", "destination").put("v", "dst1").put("on", true)
        .put("c", 0).put("x", 100).put("y", 200)

    @Test fun validatesAndRejectsOldWalkingGeometryWithoutLeavingStaleMarker() {
        val r = SpfRoute()
        val bad = listOf(doc().put("c", -1), doc().put("c", 0.5), doc().put("c", "0"),
            doc().put("v", "sr1"), doc().put("on", false), doc().put("x", "NaN"),
            doc().put("x", 100001), doc().apply { remove("y") })
        for (d in bad) {
            r.onDoc(doc(), 100); assertNotNull(r.current(100, 0))
            r.onDoc(d, 101); assertNull(d.toString(), r.current(101, 0))
        }
    }

    @Test fun freshnessContinentAndSessionClear() {
        val r = SpfRoute(); r.onDoc(doc(), 100)
        assertNotNull(r.current(100 + SpfRoute.STALE_MS, 0))
        assertNull(r.current(101 + SpfRoute.STALE_MS, 0))
        assertNull(r.current(99, 0)); assertNull(r.current(100, 1))
        assertNull(r.live(100, Double.NaN, 0.0, 0))
        r.clear(); assertNull(r.current(100, 0))
    }

    @Test fun oneGoalNeverMovesWithPlayerOrCreatesConnector() {
        val r = SpfRoute(); r.onDoc(doc(), 100)
        assertEquals(100.0, r.live(100, 60.0, 0.9, 0)!!.x, 0.001)
        assertEquals(200.0, r.live(100, -500.0, 90.0, 0)!!.y, 0.001)
        r.onDoc(doc().put("x", 300), 200)
        assertEquals(300.0, r.current(200, 0)!!.x, 0.001)
    }

    private fun measured() = doc().put("v", "dst2").put("pc", 0)
        .put("p", JSONArray("[[10,20],[10,30],[40,30]]"))

    @Test fun actualLuaEncoderExporterFixtureReachesTheDecoder() {
        val wire = JSONObject(javaClass.getResource("/spf-route.json")!!.readText())
        val r = SpfRoute(); r.onDoc(wire, 100)
        val goal = r.current(100, 99)!!
        assertEquals(42.0, goal.x, 0.001)
        assertEquals(25.0, goal.y, 0.001)
        assertEquals(listOf(10.0 to 20.0, 15.0 to 20.0, 15.0 to 30.0), goal.path.map { it.x to it.y })
    }

    @Test fun measuredWalkingPointsStayInTheirSubmittedOrderAndAreNotConnectedToPlayer() {
        val r = SpfRoute(); r.onDoc(measured(), 100)
        val g = r.live(100, 900.0, 800.0, 0)!!
        assertTrue(g.marker)
        assertEquals(listOf(10.0 to 20.0, 10.0 to 30.0, 40.0 to 30.0), g.path.map { it.x to it.y })
        assertEquals(100.0, g.x, 0.001)
        r.onDoc(doc(), 101)
        assertTrue("a new goal-only packet clears old walking geometry", r.current(101, 0)!!.path.isEmpty())
    }

    @Test fun aCurrentWalkOnAnotherContinentNeverDrawsTheFinalGoalThere() {
        val r = SpfRoute(); r.onDoc(measured().put("pc", 1), 100)
        assertTrue(r.current(100, 0)!!.marker)
        assertTrue(r.current(100, 0)!!.path.isEmpty())
        assertFalse(r.current(100, 1)!!.marker)
        assertEquals(3, r.current(100, 1)!!.path.size)
        assertNull(r.current(100, 2))
        assertNull(r.current(100 + SpfRoute.STALE_MS + 1, 1))
    }

    @Test fun malformedOrUnboundedGeometryClearsTheWholePacketRatherThanKeepingStalePaths() {
        val bad = listOf(measured().put("pc", "0"), measured().put("pc", -1), measured().put("p", "path"),
            measured().put("p", JSONArray("[[1,2]]")), measured().put("p", JSONArray("[[1,2],[\"3\",4]]")),
            measured().put("p", JSONArray("[[1,2],[100001,4]]")), measured().put("p", JSONArray("[[1,2],[3,4,5]]")),
            measured().put("p", JSONArray().apply { repeat(SpfRoute.MAX_POINTS + 1) { put(JSONArray("[1,2]")) } }))
        val r = SpfRoute()
        for (d in bad) {
            r.onDoc(measured(), 100); assertNotNull(r.current(100, 0))
            r.onDoc(d, 101); assertNull(d.toString(), r.current(101, 0))
        }
    }
}
