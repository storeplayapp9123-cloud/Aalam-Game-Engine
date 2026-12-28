package com.aalam.engine.d2

import java.io.File
import kotlin.math.abs
import kotlin.math.floor

// Level: '.' khaali, '#' zameen, 'C' coin, 'E' dushman, 'P' player start
class Level(val cols: Int = 60, val rows: Int = 12) {
    val tiles = Array(rows) { y -> CharArray(cols) { if (y == rows - 1) '#' else '.' } }

    init { tiles[rows - 2][2] = 'P' }

    fun set(x: Int, y: Int, c: Char) {
        if (x !in 0 until cols || y !in 0 until rows) return
        if (c == 'P') for (row in tiles) for (i in row.indices) if (row[i] == 'P') row[i] = '.'
        tiles[y][x] = c
    }

    fun save(file: File) = file.writeText(tiles.joinToString("\n") { String(it) })

    fun load(file: File) {
        if (!file.exists()) return
        file.readLines().take(rows).forEachIndexed { y, line ->
            line.take(cols).forEachIndexed { x, c -> tiles[y][x] = c }
        }
    }
}

class Body(var x: Float, var y: Float, var dir: Float = 1f)

class Game(private val level: Level) {
    val player = Body(2f, 0f)
    val enemies = ArrayList<Body>()
    val coins = HashSet<Pair<Int, Int>>()
    var score = 0
    var won = false
    private var vy = 0f
    private var onGround = false

    init { reset() }

    fun reset() {
        enemies.clear(); coins.clear(); score = 0; won = false; vy = 0f
        for (y in 0 until level.rows) for (x in 0 until level.cols) {
            when (level.tiles[y][x]) {
                'P' -> { player.x = x.toFloat(); player.y = y.toFloat() }
                'E' -> enemies.add(Body(x.toFloat(), y.toFloat()))
                'C' -> coins.add(x to y)
            }
        }
    }

    private fun solid(x: Float, y: Float): Boolean {
        val cx = floor(x).toInt()
        val cy = floor(y).toInt()
        if (cx < 0 || cx >= level.cols) return true
        return cy in 0 until level.rows && level.tiles[cy][cx] == '#'
    }

    // player ka box 0.8 chauda, 0.9 ooncha
    private fun hits(x: Float, y: Float) =
        solid(x + 0.1f, y + 0.1f) || solid(x + 0.9f, y + 0.1f) ||
        solid(x + 0.1f, y + 0.999f) || solid(x + 0.9f, y + 0.999f)

    fun update(dt: Float, left: Boolean, right: Boolean, jump: Boolean) {
        if (won) return
        val dx = ((if (right) 1 else 0) - (if (left) 1 else 0)) * 6f * dt
        if (!hits(player.x + dx, player.y)) player.x += dx

        if (jump && onGround) vy = -12f
        vy = minOf(vy + 30f * dt, 18f)
        onGround = false
        val ny = player.y + vy * dt
        if (!hits(player.x, ny)) {
            player.y = ny
        } else {
            if (vy > 0) {
                onGround = true
                player.y = floor(ny + 0.999f) - 1f
            }
            vy = 0f
        }

        val cell = floor(player.x + 0.5f).toInt() to floor(player.y + 0.5f).toInt()
        if (coins.remove(cell)) {
            score++
            if (coins.isEmpty()) won = true
        }

        var dead = player.y > level.rows
        val it = enemies.iterator()
        while (it.hasNext()) {
            val e = it.next()
            val front = e.x + if (e.dir > 0) 1f else 0f
            if (solid(front, e.y + 0.5f) || !solid(front, e.y + 1.5f)) e.dir = -e.dir
            else e.x += e.dir * 2f * dt
            if (abs(e.x - player.x) < 0.7f && abs(e.y - player.y) < 0.8f) {
                // upar se kooda to dushman khatam
                if (vy > 0 && player.y < e.y - 0.3f) { it.remove(); vy = -8f }
                else dead = true
            }
        }
        if (dead) reset()
    }
}
