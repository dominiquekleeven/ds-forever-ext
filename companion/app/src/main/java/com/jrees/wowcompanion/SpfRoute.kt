package com.jrees.wowcompanion

import org.json.JSONObject
import kotlin.math.abs

/** Validated final goal and a contiguous measured SPF walking segment. Legacy sr1 routes remain rejected. */
class SpfRoute {
    class Point(val x: Double, val y: Double)
    class Goal(val continent: Int, val x: Double, val y: Double, val path: List<Point> = emptyList(), val marker: Boolean = true)
    private var goal: Goal? = null
    private var walk: Goal? = null
    private var at = Long.MIN_VALUE / 2

    fun clear() { goal = null; walk = null; at = Long.MIN_VALUE / 2 }

    fun onDoc(d: JSONObject, now: Long) {
        clear()
        if (d.optString("v") !in listOf("dst1", "dst2") || d.opt("on") != true) return
        val c = (d.opt("c") as? Number)?.toDouble() ?: return
        val x = (d.opt("x") as? Number)?.toDouble() ?: return
        val y = (d.opt("y") as? Number)?.toDouble() ?: return
        if (!c.isFinite() || c % 1 != 0.0 || c !in 0.0..100000.0 ||
            !x.isFinite() || !y.isFinite() || abs(x) > WORLD_LIMIT || abs(y) > WORLD_LIMIT) return
        var pc = c.toInt()
        val path = ArrayList<Point>()
        if (d.optString("v") == "dst2" && d.has("p")) {
            val points = d.optJSONArray("p") ?: return
            val continent = (d.opt("pc") as? Number)?.toDouble() ?: return
            if (!continent.isFinite() || continent % 1 != 0.0 || continent !in 0.0..100000.0 || points.length() !in 2..MAX_POINTS) return
            pc = continent.toInt()
            for (i in 0 until points.length()) {
                val p = points.optJSONArray(i) ?: return
                if (p.length() != 2) return
                val px = (p.opt(0) as? Number)?.toDouble() ?: return
                val py = (p.opt(1) as? Number)?.toDouble() ?: return
                if (!px.isFinite() || !py.isFinite() || abs(px) > WORLD_LIMIT || abs(py) > WORLD_LIMIT) return
                path.add(Point(px, py))
            }
        }
        goal = Goal(c.toInt(), x, y, if (pc == c.toInt()) path else emptyList())
        if (pc != c.toInt() && path.isNotEmpty()) walk = Goal(pc, 0.0, 0.0, path, marker = false)
        at = now
    }

    fun current(now: Long, playerContinent: Int): Goal? {
        if (now < at || now - at > STALE_MS) return null
        return goal?.takeIf { it.continent == playerContinent } ?: walk?.takeIf { it.continent == playerContinent }
    }

    fun live(now: Long, wx: Double, wy: Double, playerContinent: Int): Goal? =
        if (wx.isFinite() && wy.isFinite()) current(now, playerContinent) else null

    companion object {
        const val STALE_MS = 8000L
        const val MAX_POINTS = 256
        const val WORLD_LIMIT = 100000.0
    }
}
