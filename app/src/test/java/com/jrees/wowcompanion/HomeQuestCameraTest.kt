package com.jrees.wowcompanion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

/** Home's actual expanded MapView and renderer, not the WorldMapRoomView camera. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33, 34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class HomeQuestCameraTest {
    private val questId = 991
    private enum class Source(val questie: Boolean, val ready: Boolean) {
        NATIVE(false, false), QUESTIE(true, false), NATIVE_TURN_IN(false, true), QUESTIE_TURN_IN(true, true)
    }

    private fun field(v: MapView, name: String): Any? = MapView::class.java.getDeclaredField(name).let {
        it.isAccessible = true; it.get(v)
    }

    private fun set(v: MapView, name: String, value: Any) = MapView::class.java.getDeclaredField(name).let {
        it.isAccessible = true; it.set(v, value)
    }

    private fun home(width: Int, x: Double, source: Source): MapView {
        val point = JSONObject().put("m", 1429).put("x", x).put("y", 0.5)
        val entry = JSONObject().put("id", questId).put("title", "Camera regression").put("watch", 1)
            .put("focus", true).put("ready", source.ready)
            .put("qdb", JSONObject().put(if (source.ready) "turnin" else "obj", JSONArray().put(point)))
        val live = JSONObject("""{"ok":true,"mapID":1429,"zone":"Elwynn Forest","x":0.5,"y":0.5,
            "superTracked":991,"quests":[],"rect":{"c":0,"t":1000,"b":-1300,"l":2000,"r":-1500}}""")
        if (!source.questie) {
            val native = JSONObject().put("questID", questId).put("done", source.ready)
                .put("x", if (source.ready) 0.3 else x).put("y", if (source.ready) 0.3 else 0.5)
            if (source.ready) native.put("tx", x).put("ty", 0.5)
            live.put("quests", JSONArray().put(native))
        }
        return MapView(RuntimeEnvironment.getApplication()).apply {
            compact = false; showHeader = false; showTracker = true
            onFocusQuest = { fail("An already focused quest must not resend native focus") }
            update(live, 0L)
            onQuests(JSONObject().put("mapID", 1429).put("list", JSONArray().put(entry)))
            layout(0, 0, width, 1080)
        }
    }

    private fun selectTracked(v: MapView) {
        MapView::class.java.getDeclaredMethod("touchItem", MapList.Item::class.java).let {
            it.isAccessible = true; it.invoke(v, MapList.Item.Tracked(questId))
        }
    }

    private fun settle(v: MapView, canvas: Canvas) {
        // Each draw advances real shadow elapsed time; no camera fields or equations are stepped by the test.
        repeat(32) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(250))
            v.draw(canvas)
        }
    }

    private fun bubble(v: MapView): Pair<Float, Float> {
        val ids = field(v, "bubbleQ") as IntArray
        val index = (0 until (field(v, "bubbleN") as Int)).singleOrNull { ids[it] == questId }
        assertNotNull("The actual renderer must register the selected quest bubble", index)
        val xy = field(v, "bubbleXY") as FloatArray
        return xy[2 * index!!] to xy[2 * index + 1]
    }

    private fun assertCentered(v: MapView, label: String) {
        val (x, y) = bubble(v)
        val tracker = field(v, "lastTrackPx") as Float
        val width = field(v, "lastFieldW") as Float
        val height = field(v, "lastFieldH") as Float
        val top = field(v, "lastFieldTop") as Float
        assertTrue("$label: tracker must be present", tracker > 0f)
        assertTrue("$label: bubble must clear the tracker and field edges", x > tracker + 40f && x < width - 40f)
        assertTrue("$label: bubble must clear the top and bottom", y > top + 40f && y < top + height - 40f)
        assertEquals("$label: actual registered bubble is centered right of tracker", (tracker + width) / 2f, x, 2f)
        assertEquals("$label: actual registered bubble is vertically centered", top + height / 2f, y, 2f)
    }

    @Test fun trackedSelectionCentersActualNativeQuestieAndTurnInBubbles() {
        for (width in listOf(960, 1920)) {
            val bitmap = Bitmap.createBitmap(width, 1080, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                for (source in Source.values()) for (x in listOf(0.01, 0.99)) {
                    val v = home(width, x, source)
                    v.draw(canvas)
                    selectTracked(v)
                    settle(v, canvas)
                    assertCentered(v, "$width $source x=$x")
                }
            } finally {
                bitmap.recycle()
            }
        }
    }

    @Test fun tappingAnAlreadyFocusedNumberedMarkerRestoresTheCameraAfterManualPan() {
        for (width in listOf(960, 1920)) {
            val bitmap = Bitmap.createBitmap(width, 1080, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                for (source in listOf(Source.NATIVE, Source.QUESTIE)) for (x in listOf(0.01, 0.99)) {
                    val v = home(width, x, source)
                    // A stationary manual look keeps the marker visible but away from the usable center.
                    set(v, "followPlayer", false); set(v, "autoZoom", false)
                    set(v, "zoom", 2f); set(v, "panX", (x + if (x < 0.5) 0.1 else -0.1).toFloat())
                    set(v, "panY", 0.5f)
                    v.draw(canvas)
                    val (bx, by) = bubble(v)
                    val down = SystemClock.uptimeMillis()
                    for ((action, at) in listOf(MotionEvent.ACTION_DOWN to down, MotionEvent.ACTION_UP to down + 20L)) {
                        val event = MotionEvent.obtain(down, at, action, bx, by, 0)
                        try { assertTrue(v.onTouchEvent(event)) } finally { event.recycle() }
                    }
                    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(400))
                    assertTrue("The real confirmed marker tap must restore following", field(v, "followPlayer") as Boolean)
                    assertTrue("The real confirmed marker tap must restore automatic zoom", field(v, "autoZoom") as Boolean)
                    assertEquals(questId, field(v, "focusQid"))
                    settle(v, canvas)
                    assertCentered(v, "same focus: $width $source x=$x")
                }
            } finally {
                bitmap.recycle()
            }
        }
    }
}
