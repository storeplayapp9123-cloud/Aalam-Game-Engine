package com.aalam.engine.render

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.aalam.engine.core.Scene
import com.aalam.engine.core.Shape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class CubeRenderer(private val scene: Scene) : GLSurfaceView.Renderer {
    // touch se badalte hain (UI thread), draw GL thread pe hota hai
    @Volatile var yaw = 30f
    @Volatile var pitch = 25f
    @Volatile var distance = 9f

    private lateinit var grid: FloatBuffer
    private lateinit var sphere: FloatBuffer
    private lateinit var plane: FloatBuffer
    private var sphereCount = 0
    private val palette = arrayOf(
        floatArrayOf(0.9f, 0.3f, 0.3f), floatArrayOf(0.3f, 0.8f, 0.4f),
        floatArrayOf(0.3f, 0.55f, 0.95f), floatArrayOf(0.95f, 0.8f, 0.3f),
        floatArrayOf(0.75f, 0.4f, 0.9f), floatArrayOf(0.85f, 0.85f, 0.85f)
    )
    private val object3d = FloatArray(16)
    private val projection = FloatArray(16)
    private val camera = FloatArray(16)
    private val model = FloatArray(16)
    private val viewProjection = FloatArray(16)
    private val mvp = FloatArray(16)

    private var program = 0
    private lateinit var vertices: FloatBuffer

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.05f, 0.05f, 0.1f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER, VERTEX))
        GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT))
        GLES20.glLinkProgram(program)

        // 8 corners, 6 faces, har face mein 2 triangle
        val c = arrayOf(
            floatArrayOf(-1f, -1f, -1f), floatArrayOf(1f, -1f, -1f),
            floatArrayOf(1f, 1f, -1f), floatArrayOf(-1f, 1f, -1f),
            floatArrayOf(-1f, -1f, 1f), floatArrayOf(1f, -1f, 1f),
            floatArrayOf(1f, 1f, 1f), floatArrayOf(-1f, 1f, 1f)
        )
        val faces = arrayOf(
            intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7), intArrayOf(0, 4, 7, 3),
            intArrayOf(1, 5, 6, 2), intArrayOf(3, 2, 6, 7), intArrayOf(0, 1, 5, 4)
        )
        val data = ArrayList<Float>()
        for (f in faces) {
            for (i in intArrayOf(0, 1, 2, 0, 2, 3)) {
                for (v in c[f[i]]) data.add(v)
            }
        }
        vertices = ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        for (v in data) vertices.put(v)
        vertices.position(0)

        // zameen ki grid: y = 0 pe -5 se 5 tak lines
        val lines = ArrayList<Float>()
        for (i in -5..5) {
            val p = i.toFloat()
            lines.addAll(listOf(p, 0f, -5f, p, 0f, 5f, -5f, 0f, p, 5f, 0f, p))
        }
        grid = ByteBuffer.allocateDirect(lines.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        for (v in lines) grid.put(v)
        grid.position(0)

        plane = buffer(listOf(
            -1f, 0f, -1f, 1f, 0f, -1f, 1f, 0f, 1f,
            -1f, 0f, -1f, 1f, 0f, 1f, -1f, 0f, 1f
        ))

        val ball = ArrayList<Float>()
        val rings = 12
        val parts = 18
        fun point(r: Int, p: Int) {
            val a = PI * r / rings
            val b = 2 * PI * p / parts
            ball.add((sin(a) * cos(b)).toFloat())
            ball.add(cos(a).toFloat())
            ball.add((sin(a) * sin(b)).toFloat())
        }
        for (r in 0 until rings) for (p in 0 until parts) {
            point(r, p); point(r + 1, p); point(r + 1, p + 1)
            point(r, p); point(r + 1, p + 1); point(r, p + 1)
        }
        sphere = buffer(ball)
        sphereCount = ball.size / 3
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height
        Matrix.perspectiveM(projection, 0, 60f, ratio, 1f, 50f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        Matrix.setLookAtM(camera, 0, 0f, 0f, distance, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(viewProjection, 0, projection, 0, camera, 0)
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, pitch, 1f, 0f, 0f)
        Matrix.rotateM(model, 0, yaw, 0f, 1f, 0f)
        GLES20.glUseProgram(program)
        val position = GLES20.glGetAttribLocation(program, "aPosition")
        val matrix = GLES20.glGetUniformLocation(program, "uMvp")
        val color = GLES20.glGetUniformLocation(program, "uColor")
        GLES20.glEnableVertexAttribArray(position)

        // grid: ek hi grey colour
        Matrix.multiplyMM(mvp, 0, viewProjection, 0, model, 0)
        GLES20.glUniformMatrix4fv(matrix, 1, false, mvp, 0)
        GLES20.glUniform4f(color, 0.35f, 0.35f, 0.45f, 1f)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, grid)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, 44)

        // objects: selected wala halka safed
        for (item in scene.objects) {
            val c = palette[item.color]
            val glow = if (item.id == scene.selectedId) 0.45f else 0f
            GLES20.glUniform4f(color,
                c[0] + (1f - c[0]) * glow,
                c[1] + (1f - c[1]) * glow,
                c[2] + (1f - c[2]) * glow, 0f)
            val mesh = when (item.shape) {
                Shape.CUBE -> vertices
                Shape.SPHERE -> sphere
                Shape.PLANE -> plane
            }
            val count = when (item.shape) {
                Shape.CUBE -> 36
                Shape.SPHERE -> sphereCount
                Shape.PLANE -> 6
            }
            val half = item.size * 0.5f
            val lift = if (item.shape == Shape.PLANE) 0.01f else half
            Matrix.translateM(object3d, 0, model, 0, item.x, item.y + lift, item.z)
            Matrix.scaleM(object3d, 0, half, half, half)
            Matrix.multiplyMM(mvp, 0, viewProjection, 0, object3d, 0)
            GLES20.glUniformMatrix4fv(matrix, 1, false, mvp, 0)
            GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 12, mesh)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count)
        }
    }

    private fun buffer(data: List<Float>): FloatBuffer {
        val b = ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        for (v in data) b.put(v)
        b.position(0)
        return b
    }

    private fun shader(type: Int, source: String): Int {
        val id = GLES20.glCreateShader(type)
        GLES20.glShaderSource(id, source)
        GLES20.glCompileShader(id)
        return id
    }

    companion object {
        private const val VERTEX = """
            uniform mat4 uMvp;
            attribute vec4 aPosition;
            uniform vec4 uColor;
            varying vec3 vColor;
            void main() {
                gl_Position = uMvp * aPosition;
                float shade = 0.75 + 0.15 * aPosition.y + 0.08 * aPosition.x + 0.04 * aPosition.z;
                vColor = uColor.rgb * mix(shade, 1.0, uColor.a);
            }
        """
        private const val FRAGMENT = """
            precision mediump float;
            varying vec3 vColor;
            void main() {
                gl_FragColor = vec4(vColor, 1.0);
            }
        """
    }
}
