package com.aalam.engine.render

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector

class CubeView(context: Context) : GLSurfaceView(context) {
    private val renderer = CubeRenderer()
    private var lastX = 0f
    private var lastY = 0f
    private var pointer = -1

    fun addCube() {
        if (renderer.cubeCount < 9) renderer.cubeCount++
    }

    fun removeCube() {
        if (renderer.cubeCount > 0) renderer.cubeCount--
    }

    private val zoom = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                renderer.distance = (renderer.distance / detector.scaleFactor).coerceIn(4f, 20f)
                return true
            }
        })

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        zoom.onTouchEvent(event)
        val index = event.findPointerIndex(pointer)
        if (event.actionMasked == MotionEvent.ACTION_MOVE && index >= 0) {
            val x = event.getX(index)
            val y = event.getY(index)
            if (event.pointerCount == 1) {
                renderer.yaw += (x - lastX) * 0.3f
                renderer.pitch = (renderer.pitch + (y - lastY) * 0.3f).coerceIn(-90f, 90f)
            }
            lastX = x
            lastY = y
        } else {
            // ungli lagi ya hati: nayi position se shuru karo, taaki cube jhatka na khaye
            val lifted = if (event.actionMasked == MotionEvent.ACTION_POINTER_UP) event.actionIndex else -1
            val next = if (lifted == 0) 1 else 0
            pointer = event.getPointerId(next)
            lastX = event.getX(next)
            lastY = event.getY(next)
        }
        return true
    }
}
