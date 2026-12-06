package com.jrees.wowcompanion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Check the new step fields and the minimized card. Adapted from upstream ps7 and ps8 tests. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PolestarCardLineTest {
    private fun step() = JSONObject().put("type", "pstep").put("t", "Fennick Ashgrove")
        .put("g", "Accept the quest").put("a", "Accept from Fennick Ashgrove").put("qt", "A Cloak of Wolf Fur")

    @Test fun anAcceptStepKeepsItsQuestAndAction() {
        val s = PolestarStep.parse(step())!!
        assertEquals("A Cloak of Wolf Fur", s.cardTitle)
        assertEquals("Accept from Fennick Ashgrove", s.cardLine)
        assertEquals(s.cardLine, s.withUndo(2).cardLine)
        assertNotEquals(s.sig(), PolestarStep.parse(step().put("a", "Turn in to Fennick Ashgrove"))!!.sig())
        val old = PolestarStep.parse(JSONObject().put("g", "Talk to Ilsa"))!!
        assertEquals("Talk to Ilsa", old.cardTitle)
        assertNull(old.cardLine)
    }

    @Test fun lookingBackKeepsTheLiveCardAndShowsBack() {
        val s = PolestarStep.parse(step().put("lb", 12))!!
        assertTrue(s.looking)
        assertEquals(12, s.withUndo(1).lookBack)
        assertNotEquals(s.sig(), PolestarStep.parse(step())!!.sig())
        assertEquals("a" to "Back", PolestarSkip.rowHints(true, false, true, true, back = true).first())
        assertEquals("a" to "Unfocus", PolestarSkip.rowHints(true, false, true, true).first())
    }

    @Test fun theMinimizedCardKeepsOnlyItsFirstOpenLine() {
        val q = UiKit.QuestCard("Wolves", 8, Color.WHITE, listOf("Pelts: 3/3" to true, "Fangs: 1/5" to false))
        assertEquals(1, UiKit.keptLine(q))
        assertEquals(-1, UiKit.keptLine(UiKit.QuestCard("Ready", 8, Color.WHITE, emptyList(), turnIn = true)))
        assertEquals(-2, UiKit.keptLine(null))
        assertEquals(-2, UiKit.keptLine(UiKit.QuestCard("Bare", 8, Color.WHITE, emptyList())))
        val scale = UiKit.CARD_HOME_SCALE
        assertEquals(UiKit.CARD_LINE * scale,
            UiKit.questCardHeight(q, scale, collapsed = true, keepLine = true) -
                UiKit.questCardHeight(q, scale, collapsed = true), 0.01f)
    }

    @Test fun theMinimizedCardDrawsItsActionAndLookBackTag() {
        Settings.init(RuntimeEnvironment.getApplication())
        val q = UiKit.QuestCard("A Cloak of Wolf Fur", 0, Color.WHITE,
            listOf("Accept from Fennick Ashgrove" to false), tag = PolestarStep.LOOKING_BACK)
        val s = UiKit.CARD_HOME_SCALE
        val h = UiKit.questCardHeight(q, s, collapsed = true, keepLine = true)
        val image = Bitmap.createBitmap(560, h.toInt() + 4, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(image)
            canvas.drawColor(Theme.ink)
            UiKit.questCard(canvas, RectF(0f, 0f, 560f, h), q, scale = s, collapsed = true, keepLine = true)
            var ink = 0
            for (y in ((UiKit.CARD_PAD + UiKit.CARD_TITLE) * s).toInt() until h.toInt()) {
                for (x in 80 until 540) {
                    val pixel = image.getPixel(x, y)
                    if (Color.red(pixel) > 150 && Color.green(pixel) > 150 && Color.blue(pixel) > 150) ink++
                }
            }
            assertTrue("The action line must be visible.", ink > 40)
        } finally { image.recycle() }
    }

    /** ps9: the log line says why, and never a name or a title */
    @Test fun theStepDocsLogLineSaysWhyAndNoNames() {
        assertEquals("none (done) ps9", PolestarStep.diag(JSONObject().put("type", "pstep").put("v", "ps9").put("none", true).put("why", "done")))
        assertEquals("none (-) ps6", PolestarStep.diag(JSONObject().put("type", "pstep").put("v", "ps6").put("none", true)))
        val built = PolestarStep.diag(step().put("v", "ps9").put("k", "accept").put("q", 7)
            .put("m", 1429).put("x", 0.4).put("y", 0.6))
        assertEquals("step accept point quest line ps9", built)
        assertTrue("no names in the line", !built.contains("Fennick") && !built.contains("Cloak"))
        assertEquals("step turnin no spot looking back quest ps9", PolestarStep.diag(JSONObject().put("v", "ps9").put("k", "turnin")
            .put("nl", true).put("lb", 4).put("q", 7).put("t", "Some Title")))
        // a step with only its terse line still shows (never dropped as "nothing to show")
        val only = PolestarStep.parse(JSONObject().put("type", "pstep").put("v", "ps9").put("nl", true).put("a", "Turn in to Brannoc Hillgrave"))
        assertEquals("Turn in to Brannoc Hillgrave", only?.cardTitle)
    }
}
