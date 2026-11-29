package app.gamenative.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.TypedValue
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import app.gamenative.PluviaApp
import app.gamenative.R
import app.gamenative.events.AndroidEvent
import app.gamenative.events.EventDispatcher
import com.jrees.wowcompanion.LoadingScene
import com.jrees.wowcompanion.SetupPanel
import com.jrees.wowcompanion.Theme
import com.jrees.wowcompanion.UiKit

/** The launch panel uses the same art, fonts and theme as the game menus. */
internal class BootSplashView(context: Context) : FrameLayout(context) {
    var onAbort: (() -> Unit)? = null
        set(value) {
            val changed = (field == null) != (value == null)
            field = value
            backButton.visibility = if (value == null) GONE else VISIBLE
            if (changed) { cached = null; requestLayout(); invalidate() }
        }
    var status: String = ""
        set(value) {
            if (field != value) { field = value; cached = null; describe(); invalidate() }
        }
    var progress: Float = -1f
        set(value) {
            if (field != value) { field = value; describe(); invalidate() }
        }
    internal val backButton = object : Button(context) {
        override fun setPressed(pressed: Boolean) { super.setPressed(pressed); invalidate() }
    }
    private val area = RectF()
    private var cached: Layout? = null
    private var cachedTheme: Any? = null
    private var cachedFontScale = 0f
    internal val fraction: Float?
        get() = progress.takeIf { it.isFinite() && it >= 0f }?.coerceIn(0f, 1f)

    init {
        Theme.init(context)
        setWillNotDraw(false)
        backButton.apply {
            text = context.getString(R.string.back)
            isAllCaps = false
            includeFontPadding = false
            stateListAnimator = null
            setPadding(0, 0, 0, 0)
            background = UiKit.background { canvas, rect ->
                UiKit.button(canvas, rect, "", if (isPressed) UiKit.Button.DOWN else UiKit.Button.UP)
            }
            setOnClickListener { onAbort?.invoke() }
            visibility = GONE
        }
        addView(backButton, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        describe()
    }

    private fun describe() {
        contentDescription = buildString {
            append(TITLE)
            if (status.isNotBlank()) append(". ").append(status)
            fraction?.let { append(". ").append((it * 100f).toInt()).append('%') }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cached = null
    }

    private fun sp(size: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size, resources.displayMetrics)
    private fun dp(size: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, size, resources.displayMetrics)
    private val unit: Float get() = minOf(width / 1240f, height / 1080f).coerceIn(0.2f, 2f)

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        val u = unit
        val margin = minOf(32f * u, width / 8f)
        backButton.typeface = UiKit.body
        backButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, maxOf(28f * u, sp(14f)))
        val buttonWidth = minOf(width - margin * 2f, maxOf(210f * u, backButton.paint.measureText(backButton.text.toString()) + 64f * u))
        val buttonHeight = maxOf(70f * u, dp(48f))
        backButton.layout(margin.toInt(), margin.toInt(), (margin + buttonWidth).toInt(), (margin + buttonHeight).toInt())
        cached = null
    }

    override fun onDraw(c: Canvas) {
        if (width <= 0 || height <= 0) return
        super.onDraw(c)
        area.set(0f, 0f, width.toFloat(), height.toFloat())
        c.drawColor(Theme.ink)
        UiKit.pane(c, area)
        val lay = panelLayout()
        UiKit.module(c, lay.box, scale = unit)
        c.drawText(TITLE, lay.box.centerX(), lay.titleY, lay.titlePaint)
        val share = fraction
        UiKit.progress(c, lay.bar, 0f)
        val edge = lay.bar.height() * 0.2f
        val inner = RectF(lay.bar).apply { inset(edge, edge) }
        val save = c.save()
        c.clipRect(inner)
        if (share == null) {
            val phase = (android.os.SystemClock.uptimeMillis() % 1600L) / 1600f
            val segment = inner.width() * 0.25f
            val x = inner.left - segment + (inner.width() + segment) * phase
            c.clipRect(x, inner.top, x + segment, inner.bottom)
            if (isShown && isAttachedToWindow) postInvalidateDelayed(LoadingScene.FRAME_MS)
        } else c.clipRect(inner.left, inner.top, inner.left + inner.width() * share, inner.bottom)
        if (UiKit.tex("bar_fill") != null) UiKit.progress(c, lay.bar, 1f) else c.drawColor(Theme.gold)
        c.restoreToCount(save)
        lay.status.forEachIndexed { i, line -> c.drawText(line, lay.box.centerX(), lay.statusY + i * lay.statusStep, lay.statusPaint) }
        lay.hint.forEachIndexed { i, line -> c.drawText(line, lay.box.centerX(), lay.hintY + i * lay.hintStep, lay.hintPaint) }
        if (backButton.currentTextColor != Theme.btnLabel) backButton.setTextColor(Theme.btnLabel)
    }

    internal class Layout(
        val box: RectF, val bar: RectF, val status: List<String>, val hint: List<String>,
        val titlePaint: Paint, val statusPaint: Paint, val hintPaint: Paint,
        val titleY: Float, val statusY: Float, val hintY: Float,
        val statusStep: Float, val hintStep: Float, val textWidth: Float,
    )

    internal fun panelLayout(): Layout {
        val fontScale = resources.configuration.fontScale
        cached?.takeIf { cachedTheme === Theme.cur && cachedFontScale == fontScale }?.let { return it }
        val u = unit
        val margin = minOf(32f * u, width / 8f)
        val panelWidth = minOf(1120f * u, width - margin * 2f).coerceAtLeast(1f)
        val pad = minOf(48f * u, panelWidth / 8f)
        val textWidth = (panelWidth - pad * 2f).coerceAtLeast(1f)
        val gap = 24f * u
        val top = if (onAbort == null) margin else backButton.bottom + gap
        val available = (height - margin - top).coerceAtLeast(1f)
        val titlePaint = UiKit.titlePaint(maxOf(60f * u, sp(24f))).apply {
            textAlign = Paint.Align.CENTER
            val measured = measureText(TITLE)
            if (measured > textWidth) textSize *= textWidth / measured
        }
        val statusPaint = UiKit.bodyPaint(maxOf(30f * u, sp(14f)), Theme.text).apply { textAlign = Paint.Align.CENTER }
        val hintPaint = UiKit.bodyPaint(maxOf(22f * u, sp(12f)), Theme.textDim).apply { textAlign = Paint.Align.CENTER }
        val titleHeight = titlePaint.descent() - titlePaint.ascent()
        val statusStep = (statusPaint.descent() - statusPaint.ascent()) * 1.25f
        val hintStep = (hintPaint.descent() - hintPaint.ascent()) * 1.25f
        val barHeight = maxOf(30f * u, dp(8f))
        val textRoom = available - pad * 2f - titleHeight - gap - barHeight
        val hintCount = if (onAbort != null && textRoom > statusStep + hintStep + gap * 2f) 2 else 0
        val hint = if (hintCount > 0) wrap(HINT, hintPaint, textWidth, hintCount) else emptyList()
        val statusCount = ((textRoom - hint.size * hintStep - gap * 2f) / statusStep).toInt().coerceIn(1, 3)
        val lines = wrap(status, statusPaint, textWidth, statusCount)
        val h = pad * 2f + titleHeight + gap + barHeight +
            (if (lines.isEmpty()) 0f else gap + lines.size * statusStep) +
            (if (hint.isEmpty()) 0f else gap + hint.size * hintStep)
        val box = RectF((width - panelWidth) / 2f, top + (available - h) / 2f,
            (width + panelWidth) / 2f, top + (available + h) / 2f)
        val titleY = box.top + pad - titlePaint.ascent()
        val bar = RectF(box.left + pad, box.top + pad + titleHeight + gap, box.right - pad,
            box.top + pad + titleHeight + gap + barHeight)
        val statusY = bar.bottom + gap - statusPaint.ascent()
        val hintY = bar.bottom + gap + lines.size * statusStep + gap - hintPaint.ascent()
        return Layout(box, bar, lines, hint, titlePaint, statusPaint, hintPaint,
            titleY, statusY, hintY, statusStep, hintStep, textWidth).also {
            cached = it; cachedTheme = Theme.cur; cachedFontScale = fontScale
        }
    }

    private fun wrap(text: String, paint: Paint, width: Float, limit: Int): List<String> {
        if (text.isBlank()) return emptyList()
        val lines = SetupPanel.wrap(text, paint, width)
        return lines.take(limit).mapIndexed { index, line ->
            val rest = if (index == limit - 1 && lines.size > limit) lines.drop(index).joinToString(" ") else line
            fit(rest, paint, width)
        }
    }

    /** Measure with the same Paint that draws the line. Keep Unicode pairs intact. */
    private fun fit(text: String, paint: Paint, width: Float): String {
        if (paint.measureText(text) <= width) return text
        val dots = "…"
        if (paint.measureText(dots) > width) return ""
        var end = paint.breakText(text, true, width - paint.measureText(dots), null)
        if (end > 0 && Character.isHighSurrogate(text[end - 1])) end--
        var result = text.substring(0, end).trimEnd() + dots
        while (end > 0 && paint.measureText(result) > width) {
            end = Character.offsetByCodePoints(text, end, -1)
            result = text.substring(0, end).trimEnd() + dots
        }
        return result
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private companion object {
        const val TITLE = "World of Warcraft"
        const val HINT = "Press Start + Select + L2 + R2 to return to setup."
    }
}

/**
 * The abort chord: Start + Select + L2 + R2, any order, and the trigger axes count as pressed from 0.3.
 * It aborts once. [attach] and [detach] own the two listeners, so [off] removes exactly what [on] added.
 */
internal class AbortChord(private val onAbort: () -> Unit) {
    private var start = false
    private var select = false
    private var l2 = false
    private var r2 = false
    private var aborted = false

    private fun check(): Boolean = (!aborted && start && select && l2 && r2).also {
        if (it) {
            aborted = true
            onAbort()
        }
    }

    /** true when the key belongs to the chord */
    fun key(event: AndroidEvent.KeyEvent): Boolean {
        val down = event.event.action == KeyEvent.ACTION_DOWN
        when (event.event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_START -> start = down
            KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BACK -> select = down
            KeyEvent.KEYCODE_BUTTON_L2 -> l2 = down
            KeyEvent.KEYCODE_BUTTON_R2 -> r2 = down
            else -> return false
        }
        return check() || (down && (start || select || l2 || r2))
    }

    /** true when the motion event was read */
    fun motion(event: AndroidEvent.MotionEvent): Boolean = event.event?.let { me ->
        l2 = maxOf(me.getAxisValue(MotionEvent.AXIS_LTRIGGER), me.getAxisValue(MotionEvent.AXIS_BRAKE)) >= 0.3f
        r2 = maxOf(me.getAxisValue(MotionEvent.AXIS_RTRIGGER), me.getAxisValue(MotionEvent.AXIS_GAS)) >= 0.3f
        check()
    } ?: false

    private val keyHandler: (AndroidEvent.KeyEvent) -> Boolean = { key(it) }
    private val motionHandler: (AndroidEvent.MotionEvent) -> Boolean = { motion(it) }

    fun attach(dispatcher: EventDispatcher) {
        dispatcher.on<AndroidEvent.KeyEvent, Boolean>(keyHandler)
        dispatcher.on<AndroidEvent.MotionEvent, Boolean>(motionHandler)
    }

    fun detach(dispatcher: EventDispatcher) {
        dispatcher.off<AndroidEvent.KeyEvent, Boolean>(keyHandler)
        dispatcher.off<AndroidEvent.MotionEvent, Boolean>(motionHandler)
    }
}

@Composable
fun BootingSplash(
    visible: Boolean = true,
    text: String = "Initializing...",
    progress: Float = -1f,
    onAbort: (() -> Unit)? = null,
) {
    if (visible && onAbort != null) {
        DisposableEffect(visible) {
            val chord = AbortChord(onAbort)
            chord.attach(PluviaApp.events)
            onDispose { chord.detach(PluviaApp.events) }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 400)),
        exit = fadeOut(animationSpec = tween(durationMillis = 300)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context -> BootSplashView(context) },
                update = { view ->
                    view.status = text
                    view.progress = progress
                    view.onAbort = onAbort
                },
            )
        }
    }
}

@Preview(name = "BootingSplash - Indeterminate")
@Composable
fun BootingSplashPreview() {
    BootingSplash(visible = true)
}

@Preview(name = "BootingSplash - 50% Progress")
@Composable
fun BootingSplashProgressPreview() {
    BootingSplash(visible = true, text = "Loading game files...", progress = 0.5f)
}

@Preview(name = "BootingSplash - Dark", device = "spec:width=1920px,height=1080px,dpi=440")
@Composable
fun BootingSplashLandscapePreview() {
    BootingSplash(visible = true, text = "Preparing container...", progress = -1f)
}
