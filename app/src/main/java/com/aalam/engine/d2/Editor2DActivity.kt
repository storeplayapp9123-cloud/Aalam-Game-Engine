package com.aalam.engine.d2

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import java.io.File

class Editor2DActivity : Activity() {
    private val level = Level()
    private lateinit var view: Game2DView
    private var playing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val file = File(filesDir, "level2d.txt")
        level.load(file)
        view = Game2DView(this, level)

        val bar = LinearLayout(this)
        fun button(label: String, action: (Button) -> Unit) {
            val b = Button(this)
            b.text = label
            b.isAllCaps = false
            b.setOnClickListener { action(b) }
            bar.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        button("3D") { finish() }
        button("Play") {
            playing = !playing
            it.text = if (playing) "Stop" else "Play"
            view.play(playing)
        }
        button("Zameen") { view.brush = '#' }
        button("Coin") { view.brush = 'C' }
        button("Dushman") { view.brush = 'E' }
        button("Player") { view.brush = 'P' }
        button("Mitao") { view.brush = '.' }
        button("<<") { view.scrollBy(-5) }
        button(">>") { view.scrollBy(5) }
        button("Save") {
            level.save(file)
            Toast.makeText(this, "Level save ho gaya", Toast.LENGTH_SHORT).show()
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.addView(bar)
        root.addView(view, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
    }
}
