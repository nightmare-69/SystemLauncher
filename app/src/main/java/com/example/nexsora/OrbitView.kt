package com.example.nexsora

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

// Draws the orbit illustration: tilted rings, a glowing orbit path,
// small dots, dashed guide lines and corner crosshairs
class OrbitView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
    }

    private val orbitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = Color.argb(200, 255, 255, 255)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.argb(60, 255, 255, 255)
        pathEffect = DashPathEffect(floatArrayOf(2f * density, 6f * density), 0f)
    }

    private val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.argb(120, 255, 255, 255)
    }

    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) / 2f * 0.92f

        // Faint outer circles
        ringPaint.color = Color.argb(45, 255, 255, 255)
        canvas.drawCircle(cx, cy, r, ringPaint)
        canvas.drawCircle(cx, cy, r * 0.72f, ringPaint)

        // Dashed guide lines through the centre
        canvas.drawLine(cx, cy - r, cx, cy + r, guidePaint)
        canvas.drawLine(cx - r, cy, cx + r, cy, guidePaint)

        // Tilted orbit rings, tilted with a rotation
        canvas.save()
        canvas.rotate(-20f, cx, cy)

        for (i in 0 until 12) {
            val rx = r * (0.25f + i * 0.06f)
            val ry = rx * 0.38f
            ringPaint.color = Color.argb(90 - i * 4, 255, 255, 255)
            rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
            canvas.drawOval(rect, ringPaint)
        }

        // Brightest orbit path
        val orbitRx = r * 0.92f
        val orbitRy = orbitRx * 0.34f
        rect.set(cx - orbitRx, cy - orbitRy, cx + orbitRx, cy + orbitRy)
        canvas.drawOval(rect, orbitPaint)

        // Dot riding on the orbit path
        val angle = Math.toRadians(200.0)
        val dotX = cx + orbitRx * cos(angle).toFloat()
        val dotY = cy + orbitRy * sin(angle).toFloat()
        canvas.drawCircle(dotX, dotY, 4f * density, dotPaint)

        // Small dot at the far right of the orbit
        val angle2 = Math.toRadians(-10.0)
        canvas.drawCircle(
            cx + orbitRx * cos(angle2).toFloat(),
            cy + orbitRy * sin(angle2).toFloat(),
            2.5f * density,
            dotPaint
        )

        canvas.restore()

        // Centre dot
        canvas.drawCircle(cx, cy, 5f * density, dotPaint)

        // Corner crosshairs
        val arm = 7f * density
        drawCross(canvas, cx - r * 0.75f, cy - r * 0.9f, arm)
        drawCross(canvas, cx + r * 0.85f, cy + r * 0.9f, arm)
    }

    private fun drawCross(canvas: Canvas, x: Float, y: Float, arm: Float) {
        canvas.drawLine(x - arm, y, x + arm, y, crossPaint)
        canvas.drawLine(x, y - arm, x, y + arm, crossPaint)
    }
}