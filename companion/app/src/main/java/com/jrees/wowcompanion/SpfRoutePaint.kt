package com.jrees.wowcompanion

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** SPF's measured walking geometry and destination diamond. No invented connector or second arrow. */
class SpfRoutePaint {
    private val cue = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND }

    @Suppress("UNUSED_PARAMETER")
    fun draw(c: Canvas, goal: SpfRoute.Goal, field: RectF, now: Long, project: (Double, Double) -> FloatArray) {
        if (field.width() <= 28f || field.height() <= 28f) return
        val save = c.save(); c.clipRect(field)
        if (goal.path.size > 1) {
            cue.reset()
            var pen = false
            for (point in goal.path) {
                val at = project(point.x, point.y)
                if (at.size < 2 || at.any { !it.isFinite() }) { pen = false; continue }
                if (pen) cue.lineTo(at[0], at[1]) else cue.moveTo(at[0], at[1])
                pen = true
            }
            paint.color = Color.BLACK; paint.strokeWidth = 7f; c.drawPath(cue, paint)
            paint.color = MarkerArt.PIN_GOLD; paint.strokeWidth = 3f; c.drawPath(cue, paint)
        }
        if (!goal.marker) { c.restoreToCount(save); return }
        val p = project(goal.x, goal.y)
        if (p.size < 2 || p.any { !it.isFinite() }) { c.restoreToCount(save); return }
        val x = p[0].coerceIn(field.left + 14f, field.right - 14f)
        val y = p[1].coerceIn(field.top + 14f, field.bottom - 14f)
        cue.reset(); cue.moveTo(x, y - 8); cue.lineTo(x + 6, y); cue.lineTo(x, y + 8); cue.lineTo(x - 6, y); cue.close()
        paint.color = Color.BLACK; paint.strokeWidth = 7f; c.drawPath(cue, paint)
        paint.color = MarkerArt.PIN_GOLD; paint.strokeWidth = 3f; c.drawPath(cue, paint)
        c.restoreToCount(save)
    }
}
