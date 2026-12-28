package com.aalam.engine.d2

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View

class Game2DView(context: Context, val level: Level) : View(context) {
    var brush = '#'
    var scroll = 0
    private var game: Game? = null
    private var left = false
    private var right = false
    private var jump = false
    private var last = 0L
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tile get() = height / level.rows.toFloat()

    fun play(on: Boolean) {
        game = if (on) Game(level) else null
        left = false; right = false; jump = false; last = 0L
        invalidate()
    }

    fun scrollBy(step: Int) {
        scroll = (scroll + step).coerceIn(0, level.cols - 10)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val g = game
        val t = tile
        if (g != null) {
            val now = System.nanoTime()
            val dt = if (last == 0L) 0f else minOf((now - last) / 1e9f, 1f / 30f)
            last = now
            g.update(dt, left, right, jump)
        }
        canvas.drawColor(Color.rgb(20, 24, 45))
        val camera = if (g == null) scroll.toFloat()
            else (g.player.x - width / t / 2).coerceIn(0f, maxOf(0f, level.cols - width / t))

        fun box(x: Float, y: Float, color: Int, round: Boolean = false) {
            paint.color = color
            val px = (x - camera) * t
            val py = y * t
            if (round) canvas.drawCircle(px + t / 2, py + t / 2, t * 0.35f, paint)
            else canvas.drawRect(px, py, px + t, py + t, paint)
        }

        for (y in 0 until level.rows) for (x in 0 until level.cols) {
            val fx = x.toFloat()
            val fy = y.toFloat()
            val c = level.tiles[y][x]
            if (c == '#') box(fx, fy, Color.rgb(90, 160, 80))
            if (g == null) {
                if (c == 'C') box(fx, fy, Color.YELLOW, true)
                if (c == 'E') box(fx, fy, Color.RED)
                if (c == 'P') box(fx, fy, Color.CYAN)
                paint.color = Color.argb(40, 255, 255, 255)
                canvas.drawLine((x - camera) * t, fy * t, (x - camera + 1) * t, fy * t, paint)
                canvas.drawLine((x - camera) * t, fy * t, (x - camera) * t, (fy + 1) * t, paint)
            }
        }

        if (g != null) {
            for ((x, y) in g.coins) box(x.toFloat(), y.toFloat(), Color.YELLOW, true)
            for (e in g.enemies) box(e.x, e.y, Color.RED)
            box(g.player.x, g.player.y, Color.CYAN)
            paint.color = Color.argb(90, 255, 255, 255)
            val r = height * 0.09f
            for (x in listOf(r * 1.5f, r * 4f, width - r * 1.5f))
                canvas.drawCircle(x, height - r * 1.3f, r, paint)
            paint.color = Color.WHITE
            paint.textSize = r * 0.7f
            val y = height - r * 1.05f
            canvas.drawText("<", r * 1.3f, y, paint)
            canvas.drawText(">", r * 3.8f, y, paint)
            canvas.drawText("^", width - r * 1.7f, y, paint)
            canvas.drawText(if (g.won) "Jeet gaye! Score ${g.score}" else "Score ${g.score}", r, r, paint)
            postInvalidateOnAnimation()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (game == null) {
            val x = (event.x / tile).toInt() + scroll
            val y = (event.y / tile).toInt()
            level.set(x, y, brush)
            invalidate()
            return true
        }
        left = false; right = false; jump = false
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) return true
        val r = height * 0.09f
        for (i in 0 until event.pointerCount) {
            if (action == MotionEvent.ACTION_POINTER_UP && i == event.actionIndex) continue
            val x = event.getX(i)
            if (x > width / 2) jump = true
            else if (x < r * 2.75f) left = true
            else right = true
        }
        return true
    }
}
