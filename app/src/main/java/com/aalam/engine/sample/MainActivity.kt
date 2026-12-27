package com.aalam.engine.sample

import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import com.aalam.engine.render.CubeRenderer

class MainActivity : Activity() {
    private lateinit var view: GLSurfaceView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        view = GLSurfaceView(this)
        view.setEGLContextClientVersion(2)
        view.setRenderer(CubeRenderer())
        setContentView(view)
    }

    override fun onResume() {
        super.onResume()
        view.onResume()
    }

    override fun onPause() {
        view.onPause()
        super.onPause()
    }
}
