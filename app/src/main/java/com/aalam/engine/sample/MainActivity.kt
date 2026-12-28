package com.aalam.engine.sample

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.aalam.engine.core.Scene
import com.aalam.engine.core.Shape
import com.aalam.engine.render.CubeView
import java.io.File

class MainActivity : Activity() {
    private val scene = Scene()
    private lateinit var view: CubeView
    private lateinit var list: LinearLayout
    private lateinit var info: TextView

    // poori screen ko 1280dp chaudi maano (desktop layout)
    override fun attachBaseContext(base: Context) {
        val m = base.resources.displayMetrics
        val config = Configuration(base.resources.configuration)
        config.densityDpi = maxOf(m.widthPixels, m.heightPixels) * 160 / 1280
        super.attachBaseContext(base.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        view = CubeView(this, scene)

        val toolbar = panel(LinearLayout.HORIZONTAL)
        toolbar.addView(text("Aalam Engine    "))
        toolbar.addView(button("+ Cube") { scene.add(Shape.CUBE); refresh() })
        toolbar.addView(button("+ Sphere") { scene.add(Shape.SPHERE); refresh() })
        toolbar.addView(button("+ Plane") { scene.add(Shape.PLANE); refresh() })
        toolbar.addView(button("Delete") { scene.delete(); refresh() })

        toolbar.addView(button("Save") {
            scene.save(sceneFile())
            toast("Scene save ho gaya")
        })
        toolbar.addView(button("Load") {
            if (scene.load(sceneFile())) refresh() else toast("Pehle Save karo")
        })

        toolbar.addView(button("2D") {
            startActivity(android.content.Intent(this, com.aalam.engine.d2.Editor2DActivity::class.java))
        })

        list = panel(LinearLayout.VERTICAL)
        val left = ScrollView(this)
        left.setBackgroundColor(PANEL)
        left.addView(list)

        val right = panel(LinearLayout.VERTICAL)
        info = text("")
        right.addView(info)
        right.addView(moveRow("X", 0.5f, 0f, 0f))
        right.addView(moveRow("Y", 0f, 0.5f, 0f))
        right.addView(moveRow("Z", 0f, 0f, 0.5f))
        val sizes = panel(LinearLayout.HORIZONTAL)
        sizes.addView(button("Size -") { scene.resize(-0.5f); refresh() })
        sizes.addView(button("Size +") { scene.resize(0.5f); refresh() })
        right.addView(sizes)
        right.addView(button("Colour badlo") { scene.nextColor(); refresh() })

        val middle = LinearLayout(this)
        middle.addView(left, LinearLayout.LayoutParams(dp(200), -1))
        middle.addView(view, LinearLayout.LayoutParams(0, -1, 1f))
        middle.addView(right, LinearLayout.LayoutParams(dp(240), -1))

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.addView(toolbar, LinearLayout.LayoutParams(-1, dp(56)))
        root.addView(middle, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        // save kiya hua scene ho to wahi kholo
        if (!scene.load(sceneFile())) scene.add(Shape.CUBE)
        refresh()
    }

    private fun sceneFile() = File(filesDir, "scene.txt")

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    // list aur right panel ko scene ke hisaab se dobara banao
    private fun refresh() {
        list.removeAllViews()
        list.addView(text("Objects"))
        for (item in scene.objects) {
            val row = button(item.name) {
                scene.selectedId = item.id
                refresh()
            }
            if (item.id == scene.selectedId) row.setBackgroundColor(SELECTED)
            list.addView(row)
        }
        val o = scene.selected()
        info.text = if (o == null) "Koi object nahi"
            else "${o.name}\n\nX: ${o.x}\nY: ${o.y}\nZ: ${o.z}\nSize: ${o.size}"
    }

    private fun moveRow(axis: String, x: Float, y: Float, z: Float): LinearLayout {
        val row = panel(LinearLayout.HORIZONTAL)
        row.addView(button("$axis  -") { scene.move(-x, -y, -z); refresh() })
        row.addView(button("$axis  +") { scene.move(x, y, z); refresh() })
        return row
    }

    private fun panel(direction: Int): LinearLayout {
        val p = LinearLayout(this)
        p.orientation = direction
        p.gravity = if (direction == LinearLayout.HORIZONTAL) Gravity.CENTER_VERTICAL else Gravity.TOP
        p.setBackgroundColor(PANEL)
        p.setPadding(dp(4), dp(4), dp(4), dp(4))
        return p
    }

    private fun text(value: String): TextView {
        val t = TextView(this)
        t.text = value
        t.textSize = 16f
        t.setTextColor(Color.WHITE)
        t.setPadding(dp(10), dp(8), dp(10), dp(8))
        return t
    }

    private fun button(label: String, action: () -> Unit): TextView {
        val b = text(label)
        b.gravity = Gravity.CENTER
        b.setBackgroundColor(BUTTON)
        b.setOnClickListener { action() }
        val size = LinearLayout.LayoutParams(-2, dp(40))
        size.setMargins(dp(4), dp(3), dp(4), dp(3))
        b.layoutParams = size
        return b
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        view.onResume()
    }

    override fun onPause() {
        view.onPause()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    private companion object {
        val PANEL = Color.rgb(32, 33, 40)
        val BUTTON = Color.rgb(55, 57, 68)
        val SELECTED = Color.rgb(50, 100, 200)
    }
}
