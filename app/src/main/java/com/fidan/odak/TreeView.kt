package com.fidan.odak

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

/** Fidanı / ağacı çizen basit özel görünüm. */
class TreeView(context: Context) : View(context) {
    private var stage = 0
    private var wilted = false
    private var growth = 1f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    fun update(stage: Int, wilted: Boolean, growth: Float) {
        this.stage = stage
        this.wilted = wilted
        this.growth = growth
        invalidate()
    }

    private fun fill(color: String) {
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor(color)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val u = min(w, h)
        val cx = w / 2f
        val gy = h * 0.88f

        // zemin
        fill("#C5E1A5")
        rect.set(cx - u * 0.42f, gy - u * 0.05f, cx + u * 0.42f, gy + u * 0.05f)
        canvas.drawOval(rect, paint)
        fill("#8D6E63")
        rect.set(cx - u * 0.18f, gy - u * 0.025f, cx + u * 0.18f, gy + u * 0.03f)
        canvas.drawOval(rect, paint)

        canvas.save()
        canvas.scale(growth, growth, cx, gy)

        val leaf = if (wilted) "#BCAA64" else "#43A047"
        val leaf2 = if (wilted) "#A1887F" else "#66BB6A"
        val trunk = if (wilted) "#8D6E63" else "#6D4C41"

        if (stage == 0) {
            // tohum
            fill("#5D4037")
            rect.set(cx - u * 0.05f, gy - u * 0.045f, cx + u * 0.05f, gy + u * 0.005f)
            canvas.drawOval(rect, paint)
        } else if (stage == 1) {
            // filiz
            val top = gy - u * 0.2f
            fill(trunk)
            rect.set(cx - u * 0.01f, top, cx + u * 0.01f, gy)
            canvas.drawRect(rect, paint)
            fill(leaf)
            canvas.save()
            canvas.rotate(-25f, cx, top)
            rect.set(cx - u * 0.15f, top - u * 0.035f, cx, top + u * 0.035f)
            canvas.drawOval(rect, paint)
            canvas.restore()
            canvas.save()
            canvas.rotate(25f, cx, top)
            rect.set(cx, top - u * 0.035f, cx + u * 0.15f, top + u * 0.035f)
            canvas.drawOval(rect, paint)
            canvas.restore()
        } else {
            val th = u * (if (stage == 2) 0.22f else if (stage == 3) 0.32f else 0.42f)
            val tw = u * (if (stage == 2) 0.04f else if (stage == 3) 0.06f else 0.08f)
            fill(trunk)
            rect.set(cx - tw / 2f, gy - th, cx + tw / 2f, gy)
            canvas.drawRect(rect, paint)
            val cy = gy - th

            fun circle(dx: Float, dy: Float, r: Float, col: String) {
                fill(col)
                canvas.drawCircle(cx + dx * u, cy + dy * u, r * u, paint)
            }

            if (stage == 2) {
                circle(0f, -0.05f, 0.14f, leaf)
            } else if (stage == 3) {
                circle(-0.12f, 0f, 0.11f, leaf2)
                circle(0.12f, 0f, 0.11f, leaf2)
                circle(0f, -0.08f, 0.15f, leaf)
            } else {
                circle(-0.17f, -0.01f, 0.14f, leaf2)
                circle(0.17f, -0.01f, 0.14f, leaf2)
                circle(0f, -0.12f, 0.19f, leaf)
                circle(-0.08f, -0.2f, 0.11f, leaf2)
                circle(0.09f, -0.19f, 0.11f, leaf2)
                if (!wilted) {
                    circle(-0.1f, -0.06f, 0.022f, "#E53935")
                    circle(0.12f, -0.1f, 0.022f, "#E53935")
                    circle(0.02f, -0.19f, 0.022f, "#E53935")
                    circle(-0.2f, 0.02f, 0.022f, "#E53935")
                }
            }
        }
        canvas.restore()
    }
}
