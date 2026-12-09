package com.lostkingdoms
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
class TouchOverlay(context: Context, private val onMove: (Float, Float) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var baseX = 0f
    private var baseY = 0f
    private var knobX = 0f
    private var knobY = 0f
    private var active = false
    private val radius = 76f
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val x = if (active) baseX else 115f
        val y = if (active) baseY else height - 125f
        paint.color = 0x55333333
        canvas.drawCircle(x, y, radius, paint)
        paint.color = 0x99FFFFFF.toInt()
        canvas.drawCircle(if (active) knobX else x, if (active) knobY else y, 34f, paint)
        paint.color = 0xAA172B45.toInt()
        canvas.drawCircle(width - 105f, height - 105f, 58f, paint)
        paint.color = 0xFFFFFFFF.toInt()
        paint.textSize = 25f
        canvas.drawText("JUMP", width - 145f, height - 96f, paint)
        canvas.drawText("حرّك يسار الشاشة", 34f, 42f, paint)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.getX(event.actionIndex) < width * 0.48f) {
                    active = true
                    baseX = event.getX(event.actionIndex); baseY = event.getY(event.actionIndex)
                    knobX = baseX; knobY = baseY
                    updateMovement(); invalidate()
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (active) {
                    val index = (0 until event.pointerCount).firstOrNull { event.getX(it) < width * 0.48f }
                    if (index != null) {
                        knobX = event.getX(index); knobY = event.getY(index)
                        updateMovement(); invalidate()
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                active = false; onMove(0f, 0f); invalidate(); return true
            }
        }
        return true
    }
    private fun updateMovement() {
        val dx = knobX - baseX; val dy = knobY - baseY
        val length = hypot(dx, dy).coerceAtLeast(1f)
        val scale = (length / radius).coerceAtMost(1f)
        onMove((dx / length) * scale, (dy / length) * scale)
    }
}
