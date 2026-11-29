package com.jrees.wowcompanion

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33, 34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PolestarSettingsTest {
    private val app get() = RuntimeEnvironment.getApplication()
    private val saved = HashMap<Any, Any?>()

    @Before fun setup() {
        for ((owner, name) in listOf(PolestarQol to "polestar_qol", GameUi to "game_ui")) {
            val field = owner.javaClass.getDeclaredField("prefs").apply { isAccessible = true }
            saved[owner] = field.get(owner)
            val prefs = app.getSharedPreferences(name, Context.MODE_PRIVATE)
            prefs.edit().clear().commit()
            field.set(owner, prefs)
        }
        GameUi.character = "SettingsTest-Forever"
        PolestarQol.onDoc(JSONObject().put("have", true).put("m", 0).put("w", 0))
    }

    @After fun cleanup() {
        GameUi.character = null
        PolestarQol.onDoc(JSONObject().put("have", false))
        for ((owner, value) in saved) owner.javaClass.getDeclaredField("prefs").apply { isAccessible = true }.set(owner, value)
    }

    private fun menu(): PolestarMenu = PolestarMenu(app) { null }.also {
        it.onDoc(JSONObject().put("type", "pguide").put("have", true).put("none", true))
        it.cur.enter(it.rows())
        it.cur.select("settings")
        it.press("PAD1")
        assertEquals(PolestarTab.View.SETTINGS, it.cur.view)
    }

    @Test fun openingSettingsDoesNotEnableAutomationAndBackKeepsSelection() {
        val m = menu()
        assertEquals(0, PolestarQol.want(GameUi.character))
        m.press("PAD2")
        assertEquals(PolestarTab.View.LIST, m.cur.view)
        assertEquals("settings", m.cur.sel)
        m.press("PAD1")
        m.press("PADDLEFT")
        assertEquals(PolestarTab.View.LIST, m.cur.view)
    }

    @Test fun controllerAndTouchUseTheExistingCharacterChoices() {
        val m = menu()
        m.press("PAD1")
        assertEquals(PolestarQol.QUEST, PolestarQol.want(GameUi.character))
        assertEquals(listOf(38, 1), PolestarQol.taps(GameUi.character, 0))
        m.touchRow("setting:1")
        m.press("PAD1")
        assertEquals(PolestarQol.QUEST or PolestarQol.VENDOR, PolestarQol.want(GameUi.character))
        m.press("PADDDOWN")
        m.press("PAD1")
        assertEquals(7, PolestarQol.want(GameUi.character))
        m.touchRow("setting:3")
        assertTrue(GameUi.swWant(GameUi.SW_PS))
        m.press("PAD1")
        assertFalse(GameUi.swWant(GameUi.SW_PS))
        assertTrue(PolestarSettings.on(PolestarSettings.options.last()))
        GameUi.character = "Other-Forever"
        assertEquals(0, PolestarQol.want(GameUi.character))
        assertTrue(GameUi.swWant(GameUi.SW_PS))
        GameUi.character = "SettingsTest-Forever"
        assertEquals(7, PolestarQol.want(GameUi.character))
        assertFalse(GameUi.swWant(GameUi.SW_PS))
    }

    @Test fun combatAndMissingAddonRefuseChanges() {
        val m = menu()
        val notes = ArrayList<String>()
        m.note = { notes.add(it) }
        m.fight = { true }
        m.press("PAD1")
        assertEquals(0, PolestarQol.want(GameUi.character))
        assertEquals(PolestarTab.FIGHT_LINE, notes.last())
        m.press("PAD2")
        m.press("PAD1")
        assertEquals(PolestarTab.View.SETTINGS, m.cur.view)
        m.fight = { false }
        PolestarQol.onDoc(JSONObject().put("have", false))
        m.press("PAD1")
        assertEquals(0, PolestarQol.want(GameUi.character))
        assertEquals("Waiting for Polestar", notes.last())
        GameUi.character = null
        assertFalse(PolestarSettings.toggle(0))
        assertFalse(PolestarSettings.toggle(99))
    }

    @Test fun settingsDrawAllTouchRowsAndBackWithoutGuideOrArt() {
        val m = menu()
        val pane = PolestarPane {}
        for (width in listOf(960, 1240)) {
            val bitmap = Bitmap.createBitmap(width, 960, Bitmap.Config.ARGB_8888)
            try {
                pane.draw(Canvas(bitmap), width.toFloat(), 960f, 100f,
                    PolestarPane.Frame(m.book, m.cur, m.rows(), m.picks(), false, true, "", false))
                assertEquals((0..3).map { "setting:$it" }, pane.rowHits.map { it.second })
                assertTrue(pane.rowHits.all { (box, _) -> box.width() > 0 && box.top >= 100 && box.bottom <= 960 })
                assertEquals(setOf("PAD1", "PAD2"), pane.btnHits.map { it.second }.toSet())
                assertTrue(pane.btnHits.all { (box, _) -> box.width() > 0 && box.height() > 0 && box.bottom <= 960 })
            } finally { bitmap.recycle() }
        }
    }
}
