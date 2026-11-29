package app.gamenative.ui.components

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.app.Activity
import app.gamenative.R
import app.gamenative.events.AndroidEvent
import app.gamenative.events.EventDispatcher
import com.jrees.wowcompanion.Theme
import com.jrees.wowcompanion.UiKit
import java.io.File
import java.time.Duration
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import org.robolectric.shadows.ShadowSystemClock

/** Render the actual launch panel and drive its production input handlers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33, 34], qualifiers = "land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class BootingSplashViewTest {
    private val app get() = RuntimeEnvironment.getApplication()

    @Before fun resetTheme() {
        Theme.init(app, reread = true)
        Theme.use("classic")
        UiKit.root = UiKit.root
    }

    private fun view(w: Int = 1920, h: Int = 1080, text: String = "Launching World of Warcraft…",
                     progress: Float = -1f, abort: (() -> Unit)? = null, context: Context = app) =
        BootSplashView(context).apply {
            status = text; this.progress = progress; onAbort = abort
            measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            layout(0, 0, w, h)
        }

    private fun render(v: View): Bitmap = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        .also { v.draw(Canvas(it)) }

    private fun shot(v: View, name: String) {
        val out = System.getenv("BOOT_SPLASH_SHOTS_DIR")?.let { File(it) } ?: return
        out.mkdirs()
        val image = render(v)
        try { File(out, "$name-api${Build.VERSION.SDK_INT}.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        finally { image.recycle() }
    }

    @Test fun actualPixelsFollowTheGivenProgress() {
        for (share in listOf(0f, 0.5f, 1f)) {
            val v = view(progress = share, abort = {})
            val image = render(v)
            try {
                val bar = v.panelLayout().bar
                val edge = bar.height() * 0.2f
                val left = bar.left + edge
                val width = bar.width() - edge * 2f
                fun pixel(part: Float) = image.getPixel((left + width * part).toInt(), bar.centerY().toInt())
                assertEquals("known share stays exact", share, v.fraction)
                assertTrue(requireNotNull(v.contentDescription).contains("${(share * 100).toInt()}%"))
                if (share == 0f) assertEquals(Color.BLACK, pixel(0.25f))
                else assertNotEquals(Color.BLACK, pixel(0.25f))
                if (share < 1f) assertEquals(Color.BLACK, pixel(0.75f))
                else assertNotEquals(Color.BLACK, pixel(0.75f))
            } finally { image.recycle() }
            shot(v, "classic-${(share * 100).toInt()}")
        }
        assertEquals(1f, view(progress = 2f).fraction)
    }

    @Test fun unknownOrInvalidProgressNeverClaimsAPercentage() {
        ShadowSystemClock.advanceBy(Duration.ofMillis(720))
        for (value in listOf(-1f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            val v = view(progress = value, abort = {})
            assertNull(v.fraction)
            assertFalse(requireNotNull(v.contentDescription).contains('%'))
            val image = render(v)
            try {
                val bar = v.panelLayout().bar
                val edge = bar.height() * 0.2f
                val width = bar.width() - edge * 2f
                val empty = (1..9).count {
                    image.getPixel((bar.left + edge + width * it / 10f).toInt(), bar.centerY().toInt()) == Color.BLACK
                }
                assertTrue("unknown progress must not look full", empty >= 5)
            } finally { image.recycle() }
        }
        shot(view(w = 1240, progress = -1f, abort = {}), "bottom-unknown")
    }

    @Test fun layoutsKeepLargeTextAndTheBackButtonInsideTheScreen() {
        val text = "Preparing the game files and checking the current installation. ".repeat(16)
        for (scale in listOf(1f, 1.8f)) for ((w, h) in listOf(1920 to 1080, 1240 to 1080, 800 to 1280, 960 to 540)) {
            val config = Configuration(app.resources.configuration).apply { fontScale = scale }
            val v = view(w, h, text, 0.5f, {}, app.createConfigurationContext(config))
            val image = render(v)
            image.recycle()
            val lay = v.panelLayout()
            assertTrue("panel clears Back: $w/$h/$scale", lay.box.top >= v.backButton.bottom)
            assertTrue(lay.box.left >= 0f && lay.box.right <= w && lay.box.bottom <= h)
            assertTrue(lay.bar.left > lay.box.left && lay.bar.right < lay.box.right)
            assertTrue(lay.titlePaint.measureText("World of Warcraft") <= lay.textWidth + 1f)
            for (line in lay.status) assertTrue(lay.statusPaint.measureText(line) <= lay.textWidth + 1f)
            for (line in lay.hint) assertTrue(lay.hintPaint.measureText(line) <= lay.textWidth + 1f)
            assertTrue(lay.status.isNotEmpty())
            assertTrue(lay.statusY + (lay.status.size - 1) * lay.statusStep + lay.statusPaint.descent() <= lay.box.bottom)
            if (lay.hint.isNotEmpty()) assertTrue(lay.hintY + (lay.hint.size - 1) * lay.hintStep + lay.hintPaint.descent() <= lay.box.bottom)
            assertTrue("accessibility keeps the complete status", requireNotNull(v.contentDescription).contains(text))
            if (scale > 1f) shot(v, "large-text-$w-$h")
        }
        shot(view(800, 1280, progress = 0.5f, abort = {}), "portrait")
    }

    private fun touch(v: View, action: Int, x: Float, y: Float) {
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, action, x, y, 0)
        try { assertTrue(v.dispatchTouchEvent(event)) } finally { event.recycle() }
    }

    @Test fun backIsAnAccessibleButtonAndOutsideTouchesDoNotAbort() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup().visible()
        try {
        var count = 0
        val v = view(progress = 0.5f, abort = { count++ }, context = controller.get())
        controller.get().setContentView(v)
        v.measure(View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, 1920, 1080)
        val button = v.backButton
        assertTrue(button.isAttachedToWindow)
        val node = button.createAccessibilityNodeInfo()
        assertEquals("android.widget.Button", node.className.toString())
        assertTrue(node.isClickable)
        assertEquals(app.getString(R.string.back), node.text.toString())
        val x = (button.left + button.right) / 2f
        val y = (button.top + button.bottom) / 2f
        touch(v, MotionEvent.ACTION_DOWN, x, y)
        touch(v, MotionEvent.ACTION_UP, x, y)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertEquals(1, count)
        touch(v, MotionEvent.ACTION_DOWN, x, y)
        touch(v, MotionEvent.ACTION_MOVE, 1800f, 900f)
        touch(v, MotionEvent.ACTION_UP, 1800f, 900f)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertEquals(1, count)
        v.onAbort = null
        assertEquals(View.GONE, button.visibility)
        assertTrue(v.panelLayout().hint.isEmpty())
        touch(v, MotionEvent.ACTION_DOWN, 1800f, 900f)
        touch(v, MotionEvent.ACTION_UP, 1800f, 900f)
        assertEquals(1, count)
        } finally { controller.pause().stop().destroy() }
    }

    private fun key(code: Int, action: Int = KeyEvent.ACTION_DOWN) =
        AndroidEvent.KeyEvent(KeyEvent(0L, 0L, action, code, 0))

    private fun axes(left: Float, right: Float, alternate: Boolean = false): MotionEvent {
        val properties = MotionEvent.PointerProperties().apply { id = 0 }
        val coordinates = MotionEvent.PointerCoords().apply {
            setAxisValue(if (alternate) MotionEvent.AXIS_BRAKE else MotionEvent.AXIS_LTRIGGER, left)
            setAxisValue(if (alternate) MotionEvent.AXIS_GAS else MotionEvent.AXIS_RTRIGGER, right)
        }
        return MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_MOVE, 1, arrayOf(properties), arrayOf(coordinates),
            0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_JOYSTICK, 0)
    }

    @Test fun productionChordKeepsItsOrderThresholdAndListenerLifecycle() {
        val codes = listOf(KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_BUTTON_SELECT,
            KeyEvent.KEYCODE_BUTTON_L2, KeyEvent.KEYCODE_BUTTON_R2)
        for (order in listOf(codes, codes.reversed())) {
            var count = 0
            val dispatcher = EventDispatcher()
            val chord = AbortChord { count++ }
            chord.attach(dispatcher)
            order.dropLast(1).forEach { dispatcher.emit(key(it)) }
            assertEquals(0, count)
            dispatcher.emit(key(order.last()))
            assertEquals(1, count)
            dispatcher.emit(key(order.last()))
            assertEquals(1, count)
            chord.detach(dispatcher)
            assertTrue(dispatcher.listeners.values.all { it.isEmpty() })
        }
        for (alternate in listOf(false, true)) {
            var count = 0
            val chord = AbortChord { count++ }
            chord.key(key(KeyEvent.KEYCODE_BUTTON_START))
            chord.key(key(KeyEvent.KEYCODE_BACK))
            val low = axes(0.29f, 0.29f, alternate)
            val pressed = axes(0.3f, 0.3f, alternate)
            try {
                assertFalse(chord.motion(AndroidEvent.MotionEvent(low)))
                assertTrue(chord.motion(AndroidEvent.MotionEvent(pressed)))
                assertEquals(1, count)
            } finally { low.recycle(); pressed.recycle() }
        }
    }

    @Test fun selectedThemeControlsThePanelInsteadOfHardCodedColors() {
        Theme.use("oled_rose")
        assertEquals("oled_rose", Theme.cur.id)
        val v = view(progress = 0.5f, abort = {})
        val image = render(v)
        try { assertEquals(Theme.ink, image.getPixel(0, 0)) } finally { image.recycle() }
        assertEquals(Theme.gold, v.panelLayout().titlePaint.color)
        assertEquals(Theme.btnLabel, v.backButton.currentTextColor)
        shot(v, "oled-rose")
    }
}
